package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.PrimitiveTypedElement;
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.expression.CollectionExpression;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.ObjectExpression;

public class FeatureProposalCollector {

	public List<Proposal> getProposals(ExpressionProposalProviderContext proposalProvider, Expression expression) {
		List<Proposal> result = new ArrayList<>();
		if (expression instanceof ObjectExpression) {
			ObjectExpression objectExpression = (ObjectExpression) expression;
			TransferObjectType objectType = (TransferObjectType)objectExpression.getObjectType(proposalProvider.getExpressionModelAdapter());
			result = getEntityCompletion(objectType);
		} else if (expression instanceof CollectionExpression) {
			CollectionExpression collectionExpression = (CollectionExpression) expression;
			result = getEntityCompletion((TransferObjectType)collectionExpression.getObjectType(proposalProvider.getExpressionModelAdapter()));
		}
		return result;
	}

	private List<Proposal> getEntityCompletion(TransferObjectType objectType) {
		return objectType.eContents().stream()
				.filter(elem -> elem instanceof PrimitiveTypedElement || elem instanceof ReferenceTypedElement)
				.map(elem -> new Proposal.Builder()
						.withText(((NamedElement) elem).getName())
						.withDisplayText(getDisplayText((NamedElement)elem))
						.withImage(getImage(elem))
						.withPriority(elem instanceof PrimitiveTypedElement ? 100 : 50)
						.build())
				.collect(Collectors.toList());
	}
	
	private String getImage(EObject elem) {
		String image = null;
		if (elem instanceof DataMember) {
			if (MemberType.DERIVED.equals(((DataMember)elem).getMemberType())) {
				image = "attribute_ro.png";
			} else {
				image = "attribute.png";
			}
		}
		return image;
	}

	private String getDisplayText(NamedElement elem) {
		if (elem instanceof PrimitiveTypedElement) {
			return elem.getDisplayLabel();
		} else if (elem instanceof ReferenceTypedElement) {
			ReferenceTypedElement rte = (ReferenceTypedElement) elem;
			return elem.getName() + " : " + rte.getTarget().getName() + " " + rte.getCardinalityLabel();
		} else {
			return elem.getName();
		}
	}

}
