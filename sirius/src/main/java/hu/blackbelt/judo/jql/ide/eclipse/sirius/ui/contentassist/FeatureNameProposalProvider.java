package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.PrimitiveTypedElement;
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.expression.CollectionExpression;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.ObjectExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.NavigationExpression;

public class FeatureNameProposalProvider extends AbstractProposalProvider {

	public FeatureNameProposalProvider(EObject model, ContentAssistContext context) {
		super(model, context);
	}

	@Override
	protected List<Proposal> getProposals() {
		List<Proposal> result = new ArrayList<>();
		EObject featureContainer = model.eContainer();
		if (featureContainer instanceof NavigationExpression) {
			NavigationExpression copy = (NavigationExpression) EcoreUtil.copy(featureContainer);
			// the last feature will be null, as this is what we're currently completing
			copy.getFeatures().remove(copy.getFeatures().get(copy.getFeatures().size()-1));
			// Now the NavigationExpression refers to an entity, where we want to find possible completions
			Expression expression = createExpression(copy);
			if (expression instanceof ObjectExpression) {
				ObjectExpression objectExpression = (ObjectExpression) expression;
				EntityType objectType = (EntityType)objectExpression.getObjectType(getModelAdapter());
				result = getEntityCompletion(objectType);
			} else if (expression instanceof CollectionExpression) {
				CollectionExpression collectionExpression = (CollectionExpression) expression;
				result = getEntityCompletion((EntityType)collectionExpression.getObjectType(getModelAdapter()));
			}
		}
		return result;
		
	}

	private List<Proposal> getEntityCompletion(EntityType objectType) {
		return objectType.eContents().stream()
				.filter(elem -> elem instanceof PrimitiveTypedElement || elem instanceof ReferenceTypedElement)
				.map(elem -> new Proposal.Builder()
						.withText(((NamedElement) elem).getName())
						.withDisplayText(getDisplayText((NamedElement)elem))
						.build())
				.collect(Collectors.toList());
	}
	
	private String getDisplayText(NamedElement elem) {
		if (elem instanceof PrimitiveTypedElement) {
			return elem.getName() + " : " + ((PrimitiveTypedElement) elem).getDataType().getName();
		} else if (elem instanceof ReferenceTypedElement) {
			return elem.getName() + " : " + ((ReferenceTypedElement)elem).getTarget().getName();
		} else {
			return elem.getName();
		}
	}

}
