package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.List;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.jface.text.contentassist.ICompletionProposal;
import org.eclipse.jface.viewers.ILabelProvider;
import org.eclipse.jface.viewers.StyledString;
import org.eclipse.swt.graphics.Image;
import org.eclipse.xtext.Assignment;
import org.eclipse.xtext.CrossReference;
import org.eclipse.xtext.Keyword;
import org.eclipse.xtext.RuleCall;
import org.eclipse.xtext.conversion.IValueConverterService;
import org.eclipse.xtext.naming.IQualifiedNameConverter;
import org.eclipse.xtext.resource.IEObjectDescription;
import org.eclipse.xtext.scoping.IScopeProvider;
import org.eclipse.xtext.ui.editor.contentassist.ConfigurableCompletionProposal;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;
import org.eclipse.xtext.ui.editor.contentassist.ICompletionProposalAcceptor;
import org.eclipse.xtext.ui.editor.contentassist.IContentProposalPriorities;
import org.eclipse.xtext.ui.editor.contentassist.IFollowElementAcceptor;
import org.eclipse.xtext.ui.editor.contentassist.IProposalConflictHelper;
import org.eclipse.xtext.ui.editor.hover.IEObjectHover;

import com.google.common.base.Function;
import com.google.common.base.Predicate;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.jql.jqldsl.Feature;
import hu.blackbelt.judo.meta.jql.jqldsl.QualifiedName;
import hu.blackbelt.judo.meta.jql.ui.contentassist.AbstractJqlDslProposalProvider;

public class SiriusJqlDslProposalProvider extends AbstractJqlDslProposalProvider {

	@Override
	public void complete_FeatureName(EObject model, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		FeatureNameProposalProvider provider = new FeatureNameProposalProvider(model, context);
		acceptProposals(provider, context, acceptor);
	}
	
	@Override
	public void complete_QualifiedNameElement(EObject model, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		acceptProposals(new QualifiedNameElementProposalProvider(model, context), context, acceptor);
	}
	
	private void acceptProposals(AbstractProposalProvider provider, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		for (Proposal proposal : provider.getProposals()) {
			ICompletionProposal completionProposal = createCompletionProposal(
					proposal.getText(), new StyledString(proposal.getDisplayText()), null, proposal.getPriority(), 
					proposal.getPrefix() != null ? proposal.getPrefix() : context.getPrefix(), context);
			acceptor.accept(completionProposal);
		}
	}
	
	@Override
	public void completeKeyword(Keyword keyword, ContentAssistContext contentAssistContext,
			ICompletionProposalAcceptor acceptor) {
	}

	
}
