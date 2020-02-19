package hu.blackbelt.judo.jql.ide.eclipse.sirius.module;

import org.eclipse.xtext.service.SingletonBinding;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.validation.SiriusJqlDslValidator;
import hu.blackbelt.judo.meta.jql.JqlDslRuntimeModule;
import hu.blackbelt.judo.meta.jql.validation.JqlDslValidator;

public class SiriusJqlDslRuntimeModule extends JqlDslRuntimeModule {

	@Override
	@SingletonBinding(eager=true)
	public Class<? extends JqlDslValidator> bindJqlDslValidator() {
		return SiriusJqlDslValidator.class;
	}
	
}
