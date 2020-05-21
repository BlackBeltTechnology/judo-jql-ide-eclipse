package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import org.eclipse.jface.viewers.StyledString;
import org.eclipse.swt.graphics.Image;
import org.eclipse.xtext.ui.IImageHelper;
import org.eclipse.xtext.ui.editor.contentassist.ConfigurableCompletionProposal;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

public interface SiriusJqlDslCompletionProposalFactory {

	/** Expanding visibility to improve code reuse */
	ConfigurableCompletionProposal createCompletionProposal(String proposal, StyledString displayString, Image image, int priority, String prefix, ContentAssistContext context);

	IImageHelper getImageHelper();

}