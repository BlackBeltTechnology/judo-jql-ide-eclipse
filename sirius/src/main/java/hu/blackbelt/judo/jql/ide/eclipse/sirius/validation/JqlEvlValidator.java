package hu.blackbelt.judo.jql.ide.eclipse.sirius.validation;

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
	
	private String expressionIsValid(EObject element, String expression) {
		String error = null;
		try {
			JqlExpression jqlExpression = jqlParser.parseString(expression);
			List<JqlExpressionBuildingError> buildingErrors = jqlExpressionBuildingValidator
					.collectExpressionBuildingErrors(jqlExpression, 
							ResourceHelper.getMappedEntityType(ResourceHelper.getCurrentTransferObject(element)), element, true);
			if (!buildingErrors.isEmpty()) {
				error = buildingErrors.stream().map(e -> e.getDescription().replace("Errors during building expression: ", "")).collect(Collectors.joining(" "));
			}
		} catch (JqlParseException e) {
			error = e
					.getErrors().stream().map(diagnostic -> String.format("%s at %s:%s",
							diagnostic.getMessage(), diagnostic.getLine(), diagnostic.getColumn()))
					.collect(Collectors.joining(", "));
		} catch (Exception e) {
			error = e.getMessage();
		}
		return error;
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
			error = e.getMessage();
		}
		return error;
	}
	
	public String getterIsValid(DataMember attribute) {
		return expressionIsValid(attribute, attribute.getGetterExpression());
	}
	
	public String getterIsValid(OneWayRelationMember relation) {
		return expressionIsValid(relation, relation.getGetterExpression());
	}
	
	public String getterIsValid(Access access) {
		return expressionIsValid(access, access.getGetterExpression());
	}
	
	public String defaultIsValid(DataMember attribute) {
		return expressionIsValid(attribute, attribute.getDefaultExpression());
	}
	
	public String defaultIsValid(RelationFeature relation) {
		return expressionIsValid(relation, relation.getDefaultExpression());
	}

	public String rangeIsValid(RelationFeature relation) {
		return expressionIsValid(relation, relation.getRangeExpression());
	}

	public String isActiveIsValid(ActorType actor) {
		return expressionIsValid(actor, actor.getIsActiveExpression(), ExpressionFieldType.ISACTIVE);
	}
}
