package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.test;

import org.eclipse.xtext.testing.IInjectorProvider;

import com.google.inject.Injector;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.Activator;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.testsupport.SiriusContentAssistTestHelper;

public class JqlSiriusUiInjectorProvider implements IInjectorProvider {
	
	@Override
	public Injector getInjector() {
		Injector result = Activator.getDefault().getInjector();
		return result;
	}

}
