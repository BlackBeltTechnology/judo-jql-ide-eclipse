package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.Assignment;
import org.eclipse.xtext.Keyword;
import org.eclipse.xtext.RuleCall;
import org.eclipse.xtext.ui.editor.XtextSourceViewer;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;
import org.eclipse.xtext.ui.editor.contentassist.ICompletionProposalAcceptor;

import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.jql.ui.contentassist.AbstractJqlDslProposalProvider;

public class SiriusJqlDslProposalProvider extends AbstractJqlDslProposalProvider {

	@Override
	public void complete_QualifiedName(EObject model, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		acceptor.accept(createCompletionProposal("self", context));
	}
	
	@Override
	public void complete_Feature(EObject model, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		EObject currentElem = getCurrentElem(context);
		currentElem.eContainer().eContainer().eContents().forEach(elem -> {	
			if (elem instanceof NamedElement) {
				acceptor.accept(createCompletionProposal(((NamedElement)elem).getName(), context));	
			}			
		});
	}
	
	
	@Override
	public void completeAssignment(Assignment assignment, ContentAssistContext contentAssistContext,
			ICompletionProposalAcceptor acceptor) {
	}
	
	@Override
	public void completeKeyword(Keyword keyword, ContentAssistContext contentAssistContext,
			ICompletionProposalAcceptor acceptor) {
		super.completeKeyword(keyword, contentAssistContext, acceptor);
	}
	
	private EObject getCurrentElem(ContentAssistContext context) {
		XtextSourceViewer viewer = (XtextSourceViewer) context.getViewer(); 
		return (EObject) viewer.getData("self");	
	}
	


	
}
