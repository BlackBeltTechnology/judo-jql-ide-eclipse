package hu.blackbelt.judo.jql.ide.eclipse.sirius.validation;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.xtext.validation.Check;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildingError;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;
import hu.blackbelt.judo.meta.jql.validation.JqlDslValidator;

public class SiriusJqlDslValidator extends JqlDslValidator {

	private Map<Resource, JqlExpressionBuildingValidator> validators = new ConcurrentHashMap<>();
	
	public SiriusJqlDslValidator() {
	}
	
	@Check
	public void collectExpressionBuildingErrors(JqlExpression jqlExpression) {
		if (jqlExpression.eContainer() == null) {
			try {
				TransferObjectType currentTransferObject = ResourceHelper.getSyntheticCurrentTransferObject(jqlExpression.eResource().getResourceSet());
				EntityType currentEntity = ResourceHelper.getMappedEntityType(currentTransferObject);
				EObject currentProperty = ResourceHelper.getCurrentProperty(jqlExpression.eResource().getResourceSet());
				if (!validators.containsKey(jqlExpression.eResource())) {
					validators.put(jqlExpression.eResource(), new JqlExpressionBuildingValidator());
				}
				JqlExpressionBuildingValidator jqlExpressionBuildingValidator = validators.get(jqlExpression.eResource());
				List<JqlExpressionBuildingError> errors = jqlExpressionBuildingValidator
						.collectExpressionBuildingErrors(jqlExpression, currentEntity, currentProperty, false);
				for (JqlExpressionBuildingError error : errors) {
					error(error.getDescription(), error.getJclObject(), null);
				}
			} catch (Exception e) {
				error(e.getMessage(), jqlExpression, null);
			}
		}
	}
	
	public void refreshModel() {
		validators.clear();
	}

}
