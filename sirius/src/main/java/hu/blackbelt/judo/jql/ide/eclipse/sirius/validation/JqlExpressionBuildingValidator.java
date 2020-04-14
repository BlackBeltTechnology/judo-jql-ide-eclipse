package hu.blackbelt.judo.jql.ide.eclipse.sirius.validation;

import java.util.function.Function;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ExpressionBuilderProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.PrimitiveTypedElement;
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.IntegerExpression;
import hu.blackbelt.judo.meta.expression.LogicalExpression;
import hu.blackbelt.judo.meta.expression.StringExpression;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;

public class JqlExpressionBuildingValidator {

	public void collectExpressionBuildingErrors(JqlExpression jqlExpression, EntityType currentEntity, EObject currentProperty) {
		try {
			ExpressionBuilderProvider builderProvider = new ExpressionBuilderProvider(currentEntity);
			Expression expression = builderProvider.createExpression(currentEntity, jqlExpression);
			if (currentProperty instanceof PrimitiveTypedElement) {
				Primitive dataType = ((PrimitiveTypedElement) currentProperty).getDataType();
				new PrimitiveTypeValidator(expression, dataType, builderProvider.getModelAdapter()).validateTypes();
			} else if (currentProperty instanceof ReferenceTypedElement) {

			}
		} catch (Exception e) {
			throw new RuntimeException(e.getMessage());
		}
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

		public void validateTypes() {
			validatePrimitiveType(modelAdapter::isBoolean, LogicalExpression.class);
			validatePrimitiveType(modelAdapter::isInteger, IntegerExpression.class);
			validatePrimitiveType(modelAdapter::isString, StringExpression.class);
		}

		private void validatePrimitiveType(Function<Primitive, Boolean> function,
				Class<? extends Expression> expressionType) {
			if (function.apply(dataType)) {
				if (!(expressionType.isInstance(expression))) {
					throw new IllegalStateException(
							String.format("Bad expression type (%s expected)", expressionType.getSimpleName()));
				}
			}
		}

	}

}
