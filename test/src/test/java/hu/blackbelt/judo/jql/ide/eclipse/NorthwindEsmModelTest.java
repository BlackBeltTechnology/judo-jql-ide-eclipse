package hu.blackbelt.judo.jql.ide.eclipse;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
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
        try (Log bufferedLog = new BufferedSlf4jLogger(log)) {
            EsmEpsilonValidator.validateEsm(bufferedLog, esmModel, EsmEpsilonValidator.calculateEsmValidationScriptURI());
        }
        try (Log bufferedLog = new BufferedSlf4jLogger(log)) {
            EsmEpsilonJqlValidator.validateEsmJql(bufferedLog, esmModel, EsmEpsilonJqlValidator.calculateEsmJqlValidationScriptURI());
        }
    }
}
