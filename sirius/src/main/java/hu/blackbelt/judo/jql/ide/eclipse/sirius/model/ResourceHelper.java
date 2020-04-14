package hu.blackbelt.judo.jql.ide.eclipse.sirius.model;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreUtil;

import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;

public class ResourceHelper {

	public static EObject getCurrentElem(EObject jqlElem) {
		EObject modelRoot = getModel(jqlElem);
		Resource pathResource = jqlElem.eResource().getResourceSet().getResource(URI.createURI("self_path_synthetic"), false);
		EObject wrapper = pathResource.getEObject("/");
		String path = (String) wrapper.eGet(wrapper.eClass().getEStructuralFeature("value"));
		return EcoreUtil.getEObject(modelRoot, path);
	}
	
	public static EObject getModel(EObject jqlElem) {
		Resource modelResource = jqlElem.eResource().getResourceSet().getResource(URI.createURI("model_synthetic"), false);
		return modelResource.getEObject("/");
	}
	
	
	public static EntityType getCurrentEntity(EObject jqlElem, boolean syntheticModel) {
		EObject currentElem = (syntheticModel ? getCurrentElem(jqlElem) : jqlElem).eContainer();
		EntityType currentEntity = null;
		if (currentElem instanceof TransferObjectType ) {
			currentEntity = getCurrentEntity((TransferObjectType)currentElem);
		}
		return currentEntity;
	}
	
	public static EntityType getCurrentEntity(TransferObjectType currentTo) {
		if (currentTo.getMapping() != null && currentTo.getMapping().getTarget() != null
					&& currentTo.getMapping().getTarget() instanceof EntityType) {
				return (EntityType) currentTo.getMapping().getTarget();
			}
		return null;
	}
	
}
