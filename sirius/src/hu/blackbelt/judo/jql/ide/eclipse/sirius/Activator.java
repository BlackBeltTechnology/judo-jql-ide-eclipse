package hu.blackbelt.judo.jql.ide.eclipse.sirius;

import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.eclipse.xtext.util.Modules2;
import org.osgi.framework.BundleContext;

import com.google.inject.Guice;
import com.google.inject.Injector;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.module.SiriusJqlDslRuntimeModule;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.module.SiriusJqlDslUiModule;
import hu.blackbelt.judo.meta.jql.JqlDslRuntimeModule;
import org.eclipse.xtext.ui.shared.SharedStateModule;


/**
 * The activator class controls the plug-in life cycle
 */
public class Activator extends AbstractUIPlugin {

	// The plug-in ID
	public static final String PLUGIN_ID = "hu.blackbelt.judo.jql.ide.eclipse.sirius"; //$NON-NLS-1$

	// The shared instance
	private static Activator plugin;

	private Injector injector;
	

	@Override
	public void start(BundleContext context) throws Exception {
		super.start(context);
		plugin = this;
		injector = createInjector();
	}

	@Override
	public void stop(BundleContext context) throws Exception {
		plugin = null;
		injector = null;
		super.stop(context);
	}
	
	/**
	 * Returns the shared instance
	 *
	 * @return the shared instance
	 */
	public static Activator getDefault() {
		return plugin;
	}
	
	public Injector getInjector() {
		return injector;
	}

	protected Injector createInjector() {
		try {
			com.google.inject.Module runtimeModule = new SiriusJqlDslRuntimeModule();
			com.google.inject.Module sharedStateModule = new SharedStateModule();
			com.google.inject.Module uiModule = new SiriusJqlDslUiModule(this);
			com.google.inject.Module mergedModule = Modules2.mixin(runtimeModule, sharedStateModule, uiModule);
			return Guice.createInjector(mergedModule);
		} catch (Exception e) {
			throw new RuntimeException("Failed to create injector", e);
		}
	}

}
