package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.Arrays;
import java.util.List;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.jface.text.IRegion;
import org.eclipse.jface.text.ITextViewer;
import org.eclipse.jface.text.contentassist.ICompletionProposal;
import org.eclipse.jface.viewers.StyledString;
import org.eclipse.xtext.Assignment;
import org.eclipse.xtext.Keyword;
import org.eclipse.xtext.RuleCall;
import org.eclipse.xtext.ui.PluginImageHelper;
import org.eclipse.xtext.ui.editor.contentassist.ConfigurableCompletionProposal;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;
import org.eclipse.xtext.ui.editor.contentassist.ICompletionProposalAcceptor;
import org.eclipse.xtext.ui.editor.hover.IEObjectHover;

import com.google.inject.Inject;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionParameter;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlFunction;
import hu.blackbelt.judo.meta.jql.ui.contentassist.AbstractJqlDslProposalProvider;

public class SiriusJqlDslProposalProvider extends AbstractJqlDslProposalProvider {

	private ExpressionProposalProviderContext context;
	private static final String IMAGE_LOCATION = "platform:/plugin/hu.blackbelt.judo.meta.esm.designer/%s";
	@Inject
	PluginImageHelper imageHelper;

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

	@Override
	public void completeFunction_Name(EObject model, Assignment assignment, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		acceptProposals(new FunctionNameProposalProvider(model, getContext(context)), context, acceptor);
	}
	
	@Override
	public void completeFunction_LambdaArgument(EObject model, Assignment assignment, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {

		acceptProposals(new AbstractProposalProvider<ExpressionProposalProviderContext>(model, getContext(context)) {
			@Override
			public List<Proposal> getProposals() {
				Proposal proposal = new Proposal.Builder()
						.withText(context.getContentAssistContext().getPrefix().length() == 0 ? "element" : context.getContentAssistContext().getPrefix())
						.withPriority(Proposal.MAX_PRIORITY)
						.build();
				return Arrays.asList(proposal);
			}
		}, context, acceptor);
	}
	
	@Override
	public void completeFunctionParameter_Expression(EObject model, Assignment assignment, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		acceptProposals(new FunctionParameterExpressionProposalProvider(model, getContext(context)), context, acceptor);
	}

	private void acceptProposals(AbstractProposalProvider<ExpressionProposalProviderContext> provider,
			ContentAssistContext context, ICompletionProposalAcceptor acceptor) {
		ContentAssistContext newContext = context;
		for (Proposal proposal : provider.getProposals()) {
			if (proposal.getPrefixMatcher() != null) {
				newContext = context.copy().setMatcher(proposal.getPrefixMatcher()).toContext();
			}
			ConfigurableCompletionProposal completionProposal = (ConfigurableCompletionProposal) createCompletionProposal(
					proposal.getText(), new StyledString(proposal.getDisplayText()),
					proposal.getImage() != null
							? imageHelper.getImage(String.format(IMAGE_LOCATION, proposal.getImage()))
							: null,
					proposal.getPriority(), proposal.getPrefix() != null ? proposal.getPrefix() + newContext.getPrefix()
							: newContext.getPrefix(),
					newContext);
			if (completionProposal != null) {
				if (proposal.getAdditionalInfo() != null) {
					completionProposal.setAdditionalProposalInfo(proposal.getAdditionalInfo());
				}
				completionProposal.setCursorPosition(proposal.getCursorPosition());
				acceptor.accept(completionProposal);
			}
		}
	}

	@Override
	public void completeKeyword(Keyword keyword, ContentAssistContext contentAssistContext,
			ICompletionProposalAcceptor acceptor) {
	}

}
