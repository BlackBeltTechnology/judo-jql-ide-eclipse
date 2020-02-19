package hu.blackbelt.judo.jql.ide.eclipse.sirius.runtime.eef.ui;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.util.EcoreUtil.Copier;
import org.eclipse.emf.ecore.xml.type.SimpleAnyType;
import org.eclipse.emf.ecore.xml.type.XMLTypeFactory;
import org.eclipse.emf.transaction.RecordingCommand;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.emf.transaction.util.TransactionUtil;
import org.eclipse.xtext.Constants;
import org.eclipse.xtext.resource.IResourceFactory;
import org.eclipse.xtext.resource.XtextResource;
import org.eclipse.xtext.resource.XtextResourceSet;
import org.eclipse.xtext.ui.editor.embedded.IEditedResourceProvider;

import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Provider;
import com.google.inject.name.Named;

import hu.blackbelt.judo.meta.esm.namespace.Model;

public class JqlSiriusEditedResourceProvider implements IEditedResourceProvider {

	@Inject
	private Provider<XtextResourceSet> resourceSetProvider;
	
	@Inject
	private IResourceFactory resourceFactory;
	
	@Inject
	@Named(Constants.FILE_EXTENSIONS)
	private String fileExtension;

	private EObject self;

	public JqlSiriusEditedResourceProvider(EObject self, Injector injector) {
		this.self = self;
		injector.injectMembers(this);
	}
	
	@Override
	public XtextResource createResource() {
		XtextResourceSet resourceSet = this.resourceSetProvider.get();
		resourceSet.setClasspathURIContext(getClass());
		EObject model = self;
		while (!(model.eContainer() == null || model instanceof Model)) {
			model = model.eContainer();
		}		
		Resource modelCopyResource = createModelCopyResource(model);
		Resource selfPathResource = createSelfPathResource(model);
		XtextResource xtextResource = createXtextResource();
		addResources(resourceSet, modelCopyResource, selfPathResource, xtextResource);		
		
		return xtextResource;
	}
	
	private Resource createModelCopyResource(EObject model) {
		Resource modelResource = this.resourceFactory.createResource(URI.createURI("model_synthetic"));
		Copier copier = new EcoreUtil.Copier(false, false);
		EObject modelCopy = copier.copy(model);
		copier.copyReferences();
		modelResource.getContents().add(modelCopy);
		return modelResource;
	}

	private XtextResource createXtextResource() {
		XtextResource xtextResource = (XtextResource) this.resourceFactory
				.createResource(URI.createURI("jql_synthetic." + this.fileExtension));
		return xtextResource;
	}

	private Resource createSelfPathResource(EObject model) {
		String fragmentPath = EcoreUtil.getRelativeURIFragmentPath(model, self);
		SimpleAnyType wrapper = XMLTypeFactory.eINSTANCE.createSimpleAnyType();
		wrapper.setInstanceType(EcorePackage.eINSTANCE.getEString());
		wrapper.setValue(fragmentPath);
		Resource selfPathResource = this.resourceFactory.createResource(URI.createURI("self_path_synthetic"));
		selfPathResource.getContents().add(wrapper);
		return selfPathResource;
	}

	private void addResources(XtextResourceSet resourceSet, Resource modelResource, Resource selfPathResource,
			XtextResource xtextResource) {
		TransactionalEditingDomain domain = TransactionUtil.getEditingDomain(self);
		domain.getCommandStack().execute(new RecordingCommand(domain) {
			@Override
			protected void doExecute() {
				resourceSet.getResources().add(xtextResource);
				resourceSet.getResources().add(modelResource);
				resourceSet.getResources().add(selfPathResource);
			}
		});
	}

}
