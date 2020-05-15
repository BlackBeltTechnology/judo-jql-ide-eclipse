package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.test

import com.google.inject.Inject
import com.google.inject.Provider
import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper
//import hu.blackbelt.judo.jql.ide.eclipse.sirius.testsupport.SiriusContentAssistTestHelper
//import hu.blackbelt.judo.jql.ide.eclipse.sirius.testsupport.SiriusContentAssistTestHelper.InteractiveDialog
import hu.blackbelt.judo.meta.esm.namespace.Model
import hu.blackbelt.judo.meta.esm.structure.DataFeature
import hu.blackbelt.judo.meta.esm.structure.EntityType
import java.io.InputStream
import java.util.List
import java.util.function.BiFunction
import org.eclipse.emf.common.util.URI
import org.eclipse.jface.text.contentassist.ICompletionProposal
import org.eclipse.xtext.resource.IResourceFactory
import org.eclipse.xtext.resource.XtextResource
import org.eclipse.xtext.resource.XtextResourceSet
import org.eclipse.xtext.testing.InjectWith
import org.eclipse.xtext.testing.extensions.InjectionExtension
import org.eclipse.xtext.ui.testing.AbstractContentAssistTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.TestInstance.Lifecycle
import org.junit.jupiter.api.condition.EnabledIfSystemProperty
import org.junit.jupiter.api.^extension.ExtendWith
import hu.blackbelt.judo.jql.ide.eclipse.sirius.testsupport.SiriusContentAssistTestSupport

/**
 * Eclipse plugin test for completion. 
 */
@ExtendWith(InjectionExtension)
@InjectWith(JqlSiriusUiInjectorProvider)
@TestInstance(Lifecycle.PER_CLASS)
class JqlContentAssistTest extends AbstractContentAssistTest {

    @Inject
    IResourceFactory resourceFactory

//    SiriusContentAssistTestHelper helper = new SiriusContentAssistTestHelper()

    SiriusContentAssistTestSupport helper = new SiriusContentAssistTestSupport()

    /*
     * We need to replace the default resource factory with the one provided by
     * the Sirius specific injector, so we need to inject resourceFactory and resourceSetProvider here.
     * Otherwise the existing implementations would just use the default parser etc. coming from the judo-meta-jcl module.
     * This way we can make it use the ide-eclipse modules overrides.
     */
    @Inject
    protected Provider<XtextResourceSet> resourceSetProvider;

    val testModel = '''
        {
            "type Boolean": { name: "boolean" },
            "package package1": {
                "package package1_a": {
                    "entity E1": {
                        "member boolean1": { type: "boolean" }
                    },
                    "entity E2" : {
                        "member boolean2": { type: "boolean" }
                    }
                }
            },
            "package package2": {
            }
        }
    '''

    Model model

    DataFeature currentElement

    @BeforeEach
    def void createModel() {
//        model = helper.createModelFromJson(testModel);
        var entityType = model.getElementByName("demo::package1::package1_a::E1")
        currentElement = (entityType as EntityType).attributes.findFirst[it|it.name.equals("boolean1")]
    }

    @Test
    @EnabledIfSystemProperty(named="interactive", matches="true")
    def void interactive() {
//        val dialog = new InteractiveDialog(completionListSupplier)
//        dialog.open();
    }

    var completionListSupplier = new BiFunction<String, Integer, List<ICompletionProposal>>() {

        override apply(String text, Integer cursorPosition) {
            return newBuilder.append(text).computeCompletionProposals(cursorPosition)
        }

    }

    @Test def void namespace() {
        newBuilder.assertProposal("self")
        newBuilder.assertProposal("demo")
        newBuilder.append("de").assertText("demo")
        newBuilder.append("demo::").assertProposal("package1")
        newBuilder.append("demo::package1::").assertProposal("package1_a")
    }

    @Test def void attribute() {
        newBuilder.append("demo::package1::package1_a::E1.").assertText("boolean1")
    }

    override getResourceFor(InputStream stream) {
        val set = resourceSetProvider.get();
        super.initializeTypeProvider(set);
        val result = resourceFactory.createResource(URI.createURI("Test.jql"))
        result.load(stream, null)
        set.resources.add(result)
        var resource = result as XtextResource
        var modelResource = resource.resourceSet.createResource(URI.createURI("model_synthetic"))
        modelResource.contents.add(model)
        set.resources.add(modelResource)
        set.resources.add(ResourceHelper.createCurrentElementPathResource(model, currentElement, resourceFactory))
        return resource
    }

}
