package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import static hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.acceptProposals;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.jface.viewers.StyledString;
import org.eclipse.swt.graphics.Image;
import org.eclipse.xtext.Assignment;
import org.eclipse.xtext.Keyword;
import org.eclipse.xtext.RuleCall;
import org.eclipse.xtext.ui.IImageHelper;
import org.eclipse.xtext.ui.PluginImageHelper;
import org.eclipse.xtext.ui.editor.contentassist.ConfigurableCompletionProposal;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;
import org.eclipse.xtext.ui.editor.contentassist.ICompletionProposalAcceptor;

import com.google.inject.Inject;

import hu.blackbelt.judo.meta.jql.ui.contentassist.AbstractJqlDslProposalProvider;

public class SiriusJqlDslProposalProvider extends AbstractJqlDslProposalProvider implements SiriusJqlDslCompletionProposalFactory {

	private ExpressionProposalProviderContext context;

	@Inject
	PluginImageHelper imageHelper;

	private ExpressionProposalProviderContext getProposalProviderContext(ContentAssistContext contentAssistContext) {
		if (context == null) {
			context = new ExpressionProposalProviderContext(contentAssistContext);
		} else {
			context.setContentAssistContext(contentAssistContext);
		}
		return context;
	}

	@Override
	public void complete_FeatureName(EObject model, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		FeatureNameProposalProvider provider = new FeatureNameProposalProvider(model, getProposalProviderContext(context));
		acceptProposals(this, provider, context, acceptor);
	}

	@Override
	public void complete_QualifiedNameElement(EObject model, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		acceptProposals(this, new QualifiedNameElementProposalProvider(model, getProposalProviderContext(context)), context, acceptor);
	}
	
	@Override
	public void complete_EnumValue(EObject model, RuleCall ruleCall, ContentAssistContext context, ICompletionProposalAcceptor acceptor) {
		acceptProposals(this, new EnumValueProposalProvider(model, getProposalProviderContext(context)), context, acceptor);
	}

	@Override
	public void completeFunction_Name(EObject model, Assignment assignment, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		acceptProposals(this, new FunctionNameProposalProvider(model, getProposalProviderContext(context)), context, acceptor);
	}
	
	@Override
	public void completeFunction_LambdaArgument(EObject model, Assignment assignment, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		acceptProposals(this, new FunctionLambdaArgumentProposalProvider(model, getProposalProviderContext(context)), context, acceptor);
	}
	
	@Override
	public void completeFunctionParameter_Expression(EObject model, Assignment assignment, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		acceptProposals(this, new FunctionParameterExpressionProposalProvider(model, getProposalProviderContext(context)), context, acceptor);
	}

	
	/** Expanding visibility to improve code reuse */ 
	@Override
	public ConfigurableCompletionProposal createCompletionProposal(String proposal, StyledString displayString, Image image, int priority, String prefix, ContentAssistContext context) {
		return (ConfigurableCompletionProposal) super.createCompletionProposal(proposal, displayString, image, priority, prefix, context);
	}
	
	@Override
	public void completeKeyword(Keyword keyword, ContentAssistContext contentAssistContext,
			ICompletionProposalAcceptor acceptor) {
	}

	@Override
	public IImageHelper getImageHelper() {
		return imageHelper;
	}

	public void refreshModel() {
		this.context = null;
	}
}
