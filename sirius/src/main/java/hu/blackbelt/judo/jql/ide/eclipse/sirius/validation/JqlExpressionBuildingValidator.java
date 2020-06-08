package hu.blackbelt.judo.jql.ide.eclipse.sirius.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ExpressionBuilderProvider;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.PrimitiveTypedElement;
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.IntegerExpression;
import hu.blackbelt.judo.meta.expression.LogicalExpression;
import hu.blackbelt.judo.meta.expression.StringExpression;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildException;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuilder;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildingError;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;

public class JqlExpressionBuildingValidator {

	public List<JqlExpressionBuildingError> collectExpressionBuildingErrors(JqlExpression jqlExpression, EntityType currentEntity,
			EObject currentProperty, boolean resolveDerived) {
		List<JqlExpressionBuildingError> errors = new ArrayList<>();
		try {
			ExpressionBuilderProvider builderProvider = new ExpressionBuilderProvider(currentProperty.eContainer(), resolveDerived);
			Expression expression = builderProvider.createExpression(currentEntity, jqlExpression);
			if (currentProperty instanceof PrimitiveTypedElement) {
				Primitive dataType = ((PrimitiveTypedElement) currentProperty).getDataType();
				List<String> typeValidationErrors = new PrimitiveTypeValidator(expression, dataType,
						builderProvider.getModelAdapter()).validateTypes();
				for (String typeValidationError : typeValidationErrors) {
					errors.add(new JqlExpressionBuildingError(typeValidationError, jqlExpression));
				}
			} else if (currentProperty instanceof ReferenceTypedElement) {

			}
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
			validatePrimitiveType(modelAdapter::isBoolean, LogicalExpression.class, errors);
			validatePrimitiveType(modelAdapter::isInteger, IntegerExpression.class, errors);
			validatePrimitiveType(modelAdapter::isString, StringExpression.class, errors);
			return errors;
		}

		private void validatePrimitiveType(Function<Primitive, Boolean> function,
				Class<? extends Expression> expressionType, List<String> errors) {
			if (function.apply(dataType)) {
				if (!(expressionType.isInstance(expression))) {
					errors.add(String.format("Bad expression type (%s expected)", expressionType.getSimpleName()));
				}
			}
		}

	}

}
