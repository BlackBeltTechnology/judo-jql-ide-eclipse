package hu.blackbelt.judo.jql.ide.eclipse.sirius.runtime.eef.ui;

import org.eclipse.emf.common.command.Command;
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

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.meta.esm.namespace.Model;

public class JqlSiriusEditedResourceProvider implements IEditedResourceProvider {

	@Inject
	private Provider<XtextResourceSet> resourceSetProvider;
	
	@Inject
	private IResourceFactory resourceFactory;
	
	@Inject
	@Named(Constants.FILE_EXTENSIONS)
	private String fileExtension;

	private EObject currentProperty;

	private XtextResourceSet resourceSet;

	private Resource modelCopyResource;

	private Resource selfPathResource;

	public JqlSiriusEditedResourceProvider(EObject self, Injector injector) {
		this.currentProperty = self;
		injector.injectMembers(this);
	}
	
	@Override
	public XtextResource createResource() {
		resourceSet = resourceSetProvider.get();
		resourceSet.setClasspathURIContext(getClass());
		EObject model = getCurrentModelFromCurrentProperty();		
		createModelCopyResource(model);
		createSelfPathResource(model);
		XtextResource xtextResource = createXtextResource();
		addResources(resourceSet, modelCopyResource, selfPathResource, xtextResource);		
		
		return xtextResource;
	}

	private void createSelfPathResource(EObject model) {
		selfPathResource = ResourceHelper.createCurrentElementPathResource(model, currentProperty, resourceFactory);
	}

	private EObject getCurrentModelFromCurrentProperty() {
		EObject model = currentProperty;
		while (!(model.eContainer() == null || model instanceof Model)) {
			model = model.eContainer();
		}
		return model;
	}
	
	private void createModelCopyResource(EObject model) {
		modelCopyResource = this.resourceFactory.createResource(URI.createURI("model_synthetic"));
		Copier copier = new EcoreUtil.Copier(false, false);
		EObject modelCopy = copier.copy(model);
		copier.copyReferences();
		modelCopyResource.getContents().add(modelCopy);
	}

	private XtextResource createXtextResource() {
		XtextResource xtextResource = (XtextResource) this.resourceFactory
				.createResource(URI.createURI("jql_synthetic." + this.fileExtension));
		return xtextResource;
	}

	private void addResources(XtextResourceSet resourceSet, Resource modelResource, Resource selfPathResource,
			XtextResource xtextResource) {
		TransactionalEditingDomain domain = TransactionUtil.getEditingDomain(currentProperty);
		domain.getCommandStack().execute(new RecordingCommand(domain) {
			@Override
			protected void doExecute() {
				resourceSet.getResources().add(xtextResource);
				resourceSet.getResources().add(modelResource);
				resourceSet.getResources().add(selfPathResource);
			}
		});
	}

	public Command refreshModel() {
		EObject model = getCurrentModelFromCurrentProperty();
		TransactionalEditingDomain domain = TransactionUtil.getEditingDomain(currentProperty);		
		Command command = new RecordingCommand(domain) {
			@Override
			protected void doExecute() {
				resourceSet.getResources().remove(modelCopyResource);
				resourceSet.getResources().remove(selfPathResource);
				createModelCopyResource(model);
				createSelfPathResource(model);
				resourceSet.getResources().add(modelCopyResource);
				resourceSet.getResources().add(selfPathResource);
			}
		};
		return command;		
	}

	public EObject getCurrentProperty() {
		return currentProperty;
	}

}
