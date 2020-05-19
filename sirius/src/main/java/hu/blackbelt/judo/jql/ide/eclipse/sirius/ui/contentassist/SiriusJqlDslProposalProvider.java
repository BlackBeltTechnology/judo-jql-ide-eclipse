package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.jface.text.contentassist.ICompletionProposal;
import org.eclipse.jface.viewers.StyledString;
import org.eclipse.xtext.Keyword;
import org.eclipse.xtext.RuleCall;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;
import org.eclipse.xtext.ui.editor.contentassist.ICompletionProposalAcceptor;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.jql.ui.contentassist.AbstractJqlDslProposalProvider;

public class SiriusJqlDslProposalProvider extends AbstractJqlDslProposalProvider {

	private ExpressionProposalProviderContext context;
	
	private ExpressionProposalProviderContext getContext(ContentAssistContext contentAssistContext) {
		if (context == null) {
			context = new ExpressionProposalProviderContext(contentAssistContext);
		}
		return context;
	}
	
	@Override
	public void complete_FeatureName(EObject model, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		FeatureNameProposalProvider provider = new FeatureNameProposalProvider(model, getContext(context));
		acceptProposals(provider, context, acceptor);
	}

	@Override
	public void complete_QualifiedNameElement(EObject model, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		acceptProposals(new QualifiedNameElementProposalProvider(model, getContext(context)), context, acceptor);
	}

	private void acceptProposals(AbstractProposalProvider<ExpressionProposalProviderContext> provider, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		for (Proposal proposal : provider.getProposals()) {
			ICompletionProposal completionProposal = createCompletionProposal(proposal.getText(),
					new StyledString(proposal.getDisplayText()), null, proposal.getPriority(),
					proposal.getPrefix() != null ? proposal.getPrefix() : context.getPrefix(), context);
			acceptor.accept(completionProposal);
		}
	}

	@Override
	public void completeKeyword(Keyword keyword, ContentAssistContext contentAssistContext,
			ICompletionProposalAcceptor acceptor) {
	}

}
