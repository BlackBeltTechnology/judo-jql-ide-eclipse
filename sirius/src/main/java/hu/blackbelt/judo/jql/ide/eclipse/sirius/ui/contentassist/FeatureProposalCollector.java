package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.PrimitiveTypedElement;
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.expression.CollectionExpression;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.ObjectExpression;

public class FeatureProposalCollector {

	public List<Proposal> getProposals(AbstractExpressionProposalProvider proposalProvider, Expression expression) {
		List<Proposal> result = new ArrayList<>();
		if (expression instanceof ObjectExpression) {
			ObjectExpression objectExpression = (ObjectExpression) expression;
			EntityType objectType = (EntityType)objectExpression.getObjectType(proposalProvider.getExpressionModelAdapter());
			result = getEntityCompletion(objectType);
		} else if (expression instanceof CollectionExpression) {
			CollectionExpression collectionExpression = (CollectionExpression) expression;
			result = getEntityCompletion((EntityType)collectionExpression.getObjectType(proposalProvider.getExpressionModelAdapter()));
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
