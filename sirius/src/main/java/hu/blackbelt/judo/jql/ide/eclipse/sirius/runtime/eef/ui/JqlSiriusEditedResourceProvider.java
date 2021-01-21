package hu.blackbelt.judo.jql.ide.eclipse.sirius.runtime.eef.ui;

import java.util.HashSet;
import java.util.Set;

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

	private CurrentPropertyCustomization currentPropertyCustomization;

	private XtextResourceSet resourceSet;

	private Resource modelCopyResource;

	
	private Resource selfPathResource;
	private Set<Resource> customResources = new HashSet<>();

	public JqlSiriusEditedResourceProvider(CurrentPropertyCustomization currentProperty, Injector injector) {
		this.currentPropertyCustomization = currentProperty;
		injector.injectMembers(this);
	}
	
	@Override
	public XtextResource createResource() {
		resourceSet = resourceSetProvider.get();
		resourceSet.setClasspathURIContext(getClass());
		EObject model = getCurrentModelFromCurrentProperty();		
		createModelCopyResource(model);
		createSelfPathResource(model);
		createCustomResources(model);
		XtextResource xtextResource = createXtextResource();
		addResources(resourceSet, xtextResource);		
		
		return xtextResource;
	}

	private void createSelfPathResource(EObject model) {
		selfPathResource = ResourceHelper.createCurrentElementPathResource(model, currentPropertyCustomization.getCurrentProperty(), resourceFactory);
	}

	private EObject getCurrentModelFromCurrentProperty() {
		EObject model = currentPropertyCustomization.getCurrentProperty();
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
	
	private void createCustomResources(EObject model) {
		customResources.clear();
		if (currentPropertyCustomization.getLower() != null) {
			customResources.add(ResourceHelper.createCustomResource("lower", currentPropertyCustomization.getLower(), resourceFactory));
		}
		if (currentPropertyCustomization.getUpper() != null) {
			customResources.add(ResourceHelper.createCustomResource("upper", currentPropertyCustomization.getUpper(), resourceFactory));
		}
		if (currentPropertyCustomization.getType() != null) {
			customResources.add(ResourceHelper.createCustomResource("type", currentPropertyCustomization.getType(), resourceFactory));
		}
	}

	private XtextResource createXtextResource() {
		XtextResource xtextResource = (XtextResource) this.resourceFactory
				.createResource(URI.createURI("jql_synthetic." + this.fileExtension));
		return xtextResource;
	}

	private void addResources(XtextResourceSet resourceSet, 
			XtextResource xtextResource) {
		TransactionalEditingDomain domain = TransactionUtil.getEditingDomain(currentPropertyCustomization.getCurrentProperty());
		domain.getCommandStack().execute(new RecordingCommand(domain) {
			@Override
			protected void doExecute() {
				resourceSet.getResources().add(xtextResource);
				resourceSet.getResources().add(modelCopyResource);
				resourceSet.getResources().add(selfPathResource);
				resourceSet.getResources().addAll(customResources);
			}
		});
	}

	public Command refreshModel() {
		EObject model = getCurrentModelFromCurrentProperty();
		TransactionalEditingDomain domain = TransactionUtil.getEditingDomain(currentPropertyCustomization.getCurrentProperty());		
		Command command = new RecordingCommand(domain) {
			@Override
			protected void doExecute() {
				resourceSet.getResources().remove(modelCopyResource);
				resourceSet.getResources().remove(selfPathResource);
				resourceSet.getResources().removeAll(customResources);
				createModelCopyResource(model);
				createSelfPathResource(model);
				createCustomResources(model);
				resourceSet.getResources().add(modelCopyResource);
				resourceSet.getResources().add(selfPathResource);
				resourceSet.getResources().addAll(customResources);
			}

		};
		return command;		
	}

	public EObject getCurrentProperty() {
		return currentPropertyCustomization.getCurrentProperty();
	}

}
