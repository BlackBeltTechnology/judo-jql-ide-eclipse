package hu.blackbelt.judo.jql.ide.eclipse.sirius.module;

import org.eclipse.jface.internal.text.html.HTMLTextPresenter;
import org.eclipse.jface.text.DefaultInformationControl;
import org.eclipse.jface.text.IInformationControl;
import org.eclipse.jface.text.IInformationControlCreator;
import org.eclipse.jface.text.contentassist.ContentAssistant;
import org.eclipse.jface.text.source.ISourceViewer;
import org.eclipse.jface.text.source.SourceViewerConfiguration;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.eclipse.xtext.ui.editor.contentassist.DefaultContentAssistantFactory;
import org.eclipse.xtext.ui.editor.contentassist.IContentAssistantFactory;
import org.eclipse.xtext.ui.editor.contentassist.IContentProposalProvider;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.SiriusJqlDslProposalProvider;
import hu.blackbelt.judo.meta.jql.ui.AbstractJqlDslUiModule;

/**
 * Use this class to register components to be used within the Eclipse IDE.
 */
public class SiriusJqlDslUiModule extends AbstractJqlDslUiModule {

	public SiriusJqlDslUiModule(AbstractUIPlugin plugin) {
		super(plugin);
	}

	@Override
	public Class<? extends IContentProposalProvider> bindIContentProposalProvider() {
		return SiriusJqlDslProposalProvider.class;
	}

	@Override
	public Class<? extends IContentAssistantFactory> bindIContentAssistantFactory() {
		return JudoContentAssistantFactory.class;
	}

	public static class JudoContentAssistantFactory extends DefaultContentAssistantFactory {
		@Override
		protected void configureContentAssistant(ContentAssistant assistant, SourceViewerConfiguration configuration,
				ISourceViewer sourceViewer) {
			super.configureContentAssistant(assistant, configuration, sourceViewer);
			assistant.setInformationControlCreator(new IInformationControlCreator() {

				@Override
				public IInformationControl createInformationControl(Shell parent) {
					return new DefaultInformationControl(parent, new HTMLTextPresenter(false));
				}
			});
		}
	}

}