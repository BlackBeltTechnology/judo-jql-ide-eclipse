package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.test

import com.google.inject.Inject
import java.io.InputStream
import org.eclipse.emf.common.util.URI
import org.eclipse.xtext.resource.IResourceFactory
import org.eclipse.xtext.resource.XtextResource
import org.eclipse.xtext.testing.InjectWith
import org.eclipse.xtext.testing.extensions.InjectionExtension
import org.eclipse.xtext.ui.testing.AbstractContentAssistTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.^extension.ExtendWith
import org.eclipse.xtext.resource.XtextResourceSet
import com.google.inject.Provider

import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
/**
 * Eclipse plugin test for completion. 
 */
@ExtendWith(InjectionExtension)
@InjectWith(JqlSiriusUiInjectorProvider)
class JqlContentAssistTest extends AbstractContentAssistTest {

	/*
	 * We need to replace the default resource factory with the one provided by
	 * the Sirius specific injector, so we need to inject resourceFactory and resourceSetProvider here.
	 * Otherwise the existing implementations would just use the default parser etc. coming from the judo-meta-jcl module.
	 * This way we can make it use the judo-jcl-ide-eclipse overrides.
	 */
	@Inject
    Provider<XtextResourceSet> resourceSetProvider;

	@Inject
	IResourceFactory resourceFactory;
	
	@Test def void testNamespace() {
		newBuilder.assertProposal("demo")
	}
	
	override getResourceFor(InputStream stream) {
		val set = resourceSetProvider.get();
        super.initializeTypeProvider(set);
		val result = resourceFactory.createResource(URI.createURI("Test.jcl"))
		result.load(stream, null)
		set.resources.add(result)
		var resource = result as XtextResource
		var modelResource = resource.resourceSet.createResource(URI.createURI("model_synthetic"));
		modelResource.contents.add(newDataMemberBuilder().build);
		return resource
	}

}
