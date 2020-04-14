package hu.blackbelt.judo.jql.ide.eclipse.sirius;

import com.google.inject.Injector;

public class JqlSiriusLanguageInjector {

    public Injector getInjector() {
        return Activator.getDefault().getInjector();
    }

}
