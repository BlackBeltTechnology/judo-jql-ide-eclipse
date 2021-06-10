package hu.blackbelt.judo.jql.ide.eclipse.sirius.validation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.internal.ExpressionFieldType;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ExpressionBuilderProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.PrimitiveTypedElement;
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.expression.CollectionExpression;
import hu.blackbelt.judo.meta.expression.CustomExpression;
import hu.blackbelt.judo.meta.expression.DateExpression;
import hu.blackbelt.judo.meta.expression.DecimalExpression;
import hu.blackbelt.judo.meta.expression.EnumerationExpression;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.IntegerExpression;
import hu.blackbelt.judo.meta.expression.LogicalExpression;
import hu.blackbelt.judo.meta.expression.ObjectExpression;
import hu.blackbelt.judo.meta.expression.ReferenceExpression;
import hu.blackbelt.judo.meta.expression.StringExpression;
import hu.blackbelt.judo.meta.expression.TimestampExpression;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildException;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildingError;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;

public class JqlExpressionBuildingValidator {

	private ExpressionBuilderProvider builderProvider;

	public List<JqlExpressionBuildingError> collectExpressionBuildingErrors(JqlExpression jqlExpression,
			EntityType currentEntity, EObject currentProperty, boolean resolveDerived) {
		List<JqlExpressionBuildingError> errors = new ArrayList<>();
		try {
			if (builderProvider == null) {
				builderProvider = new ExpressionBuilderProvider(currentProperty.eContainer(), resolveDerived);
			}
			Expression expression = builderProvider.createExpression(currentEntity, jqlExpression);
			List<String> typeValidationErrors = new ArrayList<>();
			if (currentProperty instanceof PrimitiveTypedElement) {
				Primitive dataType = ((PrimitiveTypedElement) currentProperty).getDataType();
				typeValidationErrors = new PrimitiveTypeValidator(expression, dataType,
						builderProvider.getModelAdapter()).validateTypes();
			} else if (currentProperty instanceof ReferenceTypedElement) {
				ReferenceTypedElement rte = (ReferenceTypedElement) currentProperty;
				typeValidationErrors = new ReferenceTypeValidator(expression, rte, builderProvider.getModelAdapter())
						.validateType();
			} else if ("Boolean".equals(ResourceHelper.getCustomResourceValue(currentEntity.eResource().getResourceSet(), "type"))) {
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
			EntityType currentEntity, EObject currentProperty, boolean resolveDerived, ExpressionFieldType expressionType) {
		List<JqlExpressionBuildingError> errors = new ArrayList<>();
		try {
			if (builderProvider == null) {
				builderProvider = new ExpressionBuilderProvider(currentProperty.eContainer(), resolveDerived);
			}
			Expression expression = builderProvider.createExpression(currentEntity, jqlExpression);
			if (ExpressionFieldType.ISACTIVE.equals(expressionType)) {
				if (!(expression instanceof LogicalExpression)) {
					errors.add(new JqlExpressionBuildingError("Boolean expression expected", jqlExpression));
				}
			}
			errors.addAll(collectExpressionBuildingErrors(jqlExpression, currentEntity, currentProperty, resolveDerived));
		} catch (JqlExpressionBuildException e) {
			errors.addAll(e.getErrors());
		}
		return errors;
	}

	private class PrimitiveTypeValidator {
		private Expression expression;
		private Primitive dataType;
		private EsmModelAdapter modelAdapter;

		public PrimitiveTypeValidator(Expression expression, Primitive dataType, EsmModelAdapter modelAdapter) {
			this.expression = expression;
			this.dataType = dataType;
			this.modelAdapter = modelAdapter;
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
					|| expression instanceof TimestampExpression && modelAdapter.isTimestamp(dataType);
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

		public ReferenceTypeValidator(Expression expression, ReferenceTypedElement rte, EsmModelAdapter modelAdapter) {
			this.expression = expression;
			this.rte = rte;
			this.modelAdapter = modelAdapter;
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
