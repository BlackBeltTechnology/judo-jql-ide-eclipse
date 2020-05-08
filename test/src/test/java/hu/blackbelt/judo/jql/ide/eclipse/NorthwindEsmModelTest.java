package hu.blackbelt.judo.jql.ide.eclipse;

import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.validation.EsmEpsilonJqlValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

@Slf4j
public class NorthwindEsmModelTest {

    @Test
    public void testModelIsValid() throws Exception {
    	EsmModel esmModel = NorthwindEsmModel.fullDemo();
        EsmEpsilonValidator.validateEsm(new Slf4jLog(log), esmModel, EsmEpsilonValidator.calculateEsmValidationScriptURI());
        EsmEpsilonJqlValidator.validateEsmJql(new Slf4jLog(log), esmModel, EsmEpsilonJqlValidator.calculateEsmJqlValidationScriptURI());
    }
}
