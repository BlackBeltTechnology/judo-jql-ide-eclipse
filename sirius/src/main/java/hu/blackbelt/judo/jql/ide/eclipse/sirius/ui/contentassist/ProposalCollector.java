package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.List;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;

public interface ProposalCollector<T extends EObject> {

	List<Proposal> getProposals(AbstractExpressionProposalProvider proposalProvider, T object);

}
