package hu.blackbelt.judo.jql.ide.eclipse.sirius.validation;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.validation.Check;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ExpressionBuilderProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildingContext;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;
import hu.blackbelt.judo.meta.jql.validation.JqlDslValidator;

public class SiriusJqlDslValidator extends JqlDslValidator {

	@Check
	public void collectScriptBuildingErrors(JqlExpression jqlExpression) {
		if (jqlExpression.eContainer() == null) {
			EObject currentElem = ResourceHelper.getCurrentElem(jqlExpression).eContainer();
			try {
				new ExpressionBuilderProvider(currentElem).createExpression(currentElem, jqlExpression);
			} catch (Exception e) {
				error(e.getMessage(), jqlExpression, null);
			}
		}
	}

}
