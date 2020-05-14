package hu.blackbelt.judo.jql.ide.eclipse.sirius.validation;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.validation.Check;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;
import hu.blackbelt.judo.meta.jql.validation.JqlDslValidator;

public class SiriusJqlDslValidator extends JqlDslValidator {

	private JqlExpressionBuildingValidator jqlExpressionBuildingValidator = new JqlExpressionBuildingValidator();
	
	@Check
	public void collectScriptBuildingErrors(JqlExpression jqlExpression) {
		if (jqlExpression.eContainer() == null) {
			try {
				EntityType currentEntity = ResourceHelper.getSyntheticSelfType(jqlExpression.eResource().getResourceSet());
				EObject currentProperty = ResourceHelper.getCurrentProperty(jqlExpression.eResource().getResourceSet());
				jqlExpressionBuildingValidator.collectExpressionBuildingErrors(jqlExpression, currentEntity, currentProperty);
			} catch (Exception e) {
				error(e.getMessage(), jqlExpression, null);
			}
		}
	}
	
}
