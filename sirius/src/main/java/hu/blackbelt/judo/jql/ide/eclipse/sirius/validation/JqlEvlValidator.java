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

import java.util.List;
import java.util.stream.Collectors;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.internal.ExpressionFieldType;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildingError;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;
import hu.blackbelt.judo.meta.jql.runtime.JqlParseException;
import hu.blackbelt.judo.meta.jql.runtime.JqlParser;

public class JqlEvlValidator {

    private final JqlParser jqlParser = new JqlParser();

    private JqlExpressionBuildingValidator jqlExpressionBuildingValidator = new JqlExpressionBuildingValidator();

    public JqlEvlValidator() {

    }

    private String expressionIsValid(EObject element, String expression, ExpressionFieldType expressionType) {
        String error = null;
        try {
            JqlExpression jqlExpression = jqlParser.parseString(expression);
            List<JqlExpressionBuildingError> buildingErrors = jqlExpressionBuildingValidator
                    .collectExpressionBuildingErrors(jqlExpression,
                            ResourceHelper.getMappedEntityType(ResourceHelper.getCurrentTransferObject(element)), element, true, expressionType);
            if (!buildingErrors.isEmpty()) {
                error = buildingErrors.stream().map(e -> e.getDescription().replace("Errors during building expression: ", "")).collect(Collectors.joining(" "));
            }
        } catch (JqlParseException e) {
            error = e
                    .getErrors().stream().map(diagnostic -> String.format("%s at %s:%s",
                            diagnostic.getMessage(), diagnostic.getLine(), diagnostic.getColumn()))
                    .collect(Collectors.joining(", "));
        } catch (Exception e) {
            e.printStackTrace(System.out);
            error = e.getMessage();
        }
        return error;
    }

    public String getterIsValid(DataMember attribute) {
        // TODO: https://blackbelt.atlassian.net/browse/JNG-2688 - Add check for parametered query,
        if (attribute.isIsQuery()) {
            return null;
        }
        return expressionIsValid(attribute, attribute.getGetterExpression(), ExpressionFieldType.GETTER);
    }

    public String getterIsValid(OneWayRelationMember relation) {
        // TODO: https://blackbelt.atlassian.net/browse/JNG-2688 - Add check for parametered query,
        if (relation.isIsQuery()) {
            return null;
        }
        return expressionIsValid(relation, relation.getGetterExpression(), ExpressionFieldType.GETTER);
    }

    public String getterIsValid(Access access) {
        return expressionIsValid(access, access.getGetterExpression(), ExpressionFieldType.GETTER);
    }

    public String defaultIsValid(DataMember attribute) {
        return expressionIsValid(attribute, attribute.getDefaultExpression(), ExpressionFieldType.DEFAULT);
    }

    public String defaultIsValid(RelationFeature relation) {
        return expressionIsValid(relation, relation.getDefaultExpression(), ExpressionFieldType.DEFAULT);
    }

    public String rangeIsValid(RelationFeature relation) {
        return expressionIsValid(relation, relation.getRangeExpression(), ExpressionFieldType.RANGE);
    }

    public String isActiveIsValid(ActorType actor) {
        return expressionIsValid(actor, actor.getIsActiveExpression(), ExpressionFieldType.ISACTIVE);
    }
}
