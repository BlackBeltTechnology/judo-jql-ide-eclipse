package hu.blackbelt.judo.jql.ide.eclipse.sirius.module;

import org.eclipse.ui.plugin.AbstractUIPlugin;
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
	
}