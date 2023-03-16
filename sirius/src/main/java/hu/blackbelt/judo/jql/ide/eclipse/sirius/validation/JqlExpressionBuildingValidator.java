package hu.blackbelt.judo.jql.ide.eclipse.sirius.validation;

/*-
 * #%L
 * Judo :: Jql :: Model :: JQL IDE Sirius Integration
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.jql.ide.eclipse.sirius.internal.ExpressionFieldType;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ExpressionBuilderProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.PrimitiveTypedElement;
import hu.blackbelt.judo.meta.esm.structure.QueryFeature;
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.expression.*;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildException;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuilderConfig;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildingContext;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildingError;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;
import org.eclipse.emf.ecore.EObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class JqlExpressionBuildingValidator {

    private ExpressionBuilderProvider builderProvider;

    public List<JqlExpressionBuildingError> collectExpressionBuildingErrors(JqlExpression jqlExpression,
            EntityType currentEntity, EObject currentProperty, boolean resolveDerived, ExpressionFieldType expressionType) {
        List<JqlExpressionBuildingError> errors = new ArrayList<>();
        try {
            if (builderProvider == null) {
                builderProvider = new ExpressionBuilderProvider(currentProperty.eContainer(), resolveDerived);
            }
            Expression expression = null;
            if (currentProperty instanceof QueryFeature) {
                QueryFeature queryFeature = (QueryFeature) currentProperty;
                if (queryFeature.isIsQuery() && queryFeature.getInput() != null) {
                    JqlExpressionBuildingContext<TransferObjectType> context =
                            new JqlExpressionBuildingContext<>(new JqlExpressionBuilderConfig(), queryFeature.getInput());
                    expression = builderProvider.createExpression(currentEntity, jqlExpression, context);
                }
            }
            if (expression == null) {
                expression = builderProvider.createExpression(currentEntity, jqlExpression);
            }
            List<String> typeValidationErrors = new ArrayList<>();
            if (currentProperty instanceof PrimitiveTypedElement) {
                Primitive dataType = ((PrimitiveTypedElement) currentProperty).getDataType();
                typeValidationErrors = new PrimitiveTypeValidator(expression, dataType,
                        builderProvider.getModelAdapter(), expressionType).validateTypes();
            } else if (currentProperty instanceof ReferenceTypedElement) {
                ReferenceTypedElement rte = (ReferenceTypedElement) currentProperty;
                typeValidationErrors = new ReferenceTypeValidator(expression, rte, builderProvider.getModelAdapter(), expressionType)
                        .validateType();
            } else if ("Boolean".equals(ResourceHelper.getCustomResourceValue(currentEntity.eResource().getResourceSet(), "type")) ||
                       ExpressionFieldType.ISACTIVE.equals(expressionType)) {
                if (!(expression instanceof LogicalExpression)) {
                    typeValidationErrors = Collections.singletonList("Boolean expression expected");
                }
            }
            for (String typeValidationError : typeValidationErrors) {
                errors.add(new JqlExpressionBuildingError(typeValidationError, jqlExpression));
            }
        } catch (JqlExpressionBuildException e) {
            errors.addAll(e.getErrors());
        }
        return errors;
    }

    public List<JqlExpressionBuildingError> collectExpressionBuildingErrors(JqlExpression jqlExpression,
            EntityType currentEntity, EObject currentProperty, boolean resolveDerived) {
        return collectExpressionBuildingErrors(jqlExpression, currentEntity, currentProperty, resolveDerived, null);
    }

    private class PrimitiveTypeValidator {
        private Expression expression;
        private Primitive dataType;
        private EsmModelAdapter modelAdapter;
        private ExpressionFieldType expressionType;

        public PrimitiveTypeValidator(Expression expression, Primitive dataType, EsmModelAdapter modelAdapter, ExpressionFieldType expressionType) {
            this.expression = expression;
            this.dataType = dataType;
            this.modelAdapter = modelAdapter;
            this.expressionType = expressionType;
        }

        public List<String> validateTypes() {
            List<String> errors = new ArrayList<>();
            boolean valid = expression instanceof LogicalExpression && modelAdapter.isBoolean(dataType)
                    || expression instanceof CustomExpression && modelAdapter.isCustom(dataType)
                    || expression instanceof DateExpression && modelAdapter.isDate(dataType)
                    || expression instanceof DecimalExpression && modelAdapter.isDecimal(dataType)
                    || expression instanceof EnumerationExpression && modelAdapter.isEnumeration(dataType)
                    || expression instanceof IntegerExpression && modelAdapter.isNumeric(dataType)
                    || expression instanceof StringExpression && modelAdapter.isString(dataType)
                    || expression instanceof TimestampExpression && modelAdapter.isTimestamp(dataType)
                    || expression instanceof TimeExpression && modelAdapter.isTime(dataType);

            if (!valid) {
                errors.add(String.format("Bad expression type (%s expected)",
                        modelAdapter.getName(dataType).orElse(null)));
            }
            return errors;
        }

    }

    private class ReferenceTypeValidator {

        private Expression expression;
        private ReferenceTypedElement rte;
        private EsmModelAdapter modelAdapter;
        private ExpressionFieldType expressionType;

        public ReferenceTypeValidator(Expression expression, ReferenceTypedElement rte, EsmModelAdapter modelAdapter, ExpressionFieldType expressionType) {
            this.expression = expression;
            this.rte = rte;
            this.modelAdapter = modelAdapter;
            this.expressionType = expressionType;
        }

        public List<String> validateType() {
            List<String> errors = new ArrayList<>();
            if (expression instanceof ReferenceExpression) {
                hu.blackbelt.judo.meta.esm.structure.Class target = rte.getTarget();
                if (target instanceof TransferObjectType) {
                    target = ResourceHelper.getMappedEntityType((TransferObjectType) target).getMappedEntity();
                }
                int upper = rte.getUpper();
                if (ResourceHelper.getCustomResourceValue(target.eResource().getResourceSet(), "upper") != null) {
                    upper = (Integer) ResourceHelper.getCustomResourceValue(target.eResource().getResourceSet(), "upper");
                } else if (expressionType != null && expressionType.getUpper() != null) {
                    upper = expressionType.getUpper();
                }
                if (upper != 1) {
                    if (!(expression instanceof CollectionExpression)) {
                        errors.add("Expression is not a collection expression");
                    } else {
                        Object objectType = ((CollectionExpression) expression).getObjectType(modelAdapter);
                        validateType(errors, target, objectType);
                    }
                } else {
                    if (!(expression instanceof ObjectExpression)) {
                        errors.add("Expression is not an object expression");
                    } else {
                        Object objectType = ((ObjectExpression) expression).getObjectType(modelAdapter);
                        validateType(errors, target, objectType);
                    }
                }
            } else {
                errors.add("Expression is not a reference expression");
            }
            return errors;
        }

        private void validateType(List<String> errors, hu.blackbelt.judo.meta.esm.structure.Class target,
                Object objectType) {
            if (objectType instanceof hu.blackbelt.judo.meta.esm.structure.Class) {
                hu.blackbelt.judo.meta.esm.structure.Class objectClass = (hu.blackbelt.judo.meta.esm.structure.Class) objectType;
                Collection<? extends Class> superTypes = modelAdapter.getSuperTypes(objectClass);
                String targetFqName = modelAdapter.getFqName(target);
                String objectFqName = modelAdapter.getFqName(objectType);
                if (!objectClass.equals(target) && !superTypes.contains(target)) {
                    errors.add(String.format("%s expected, got %s", targetFqName, objectFqName));
                }
            } else {
                errors.add("Object is not a Class");
            }
        }

    }

}
