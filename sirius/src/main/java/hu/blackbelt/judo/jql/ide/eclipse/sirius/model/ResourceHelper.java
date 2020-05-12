package hu.blackbelt.judo.jql.ide.eclipse.sirius.model;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;

import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;

public class ResourceHelper {

	public static EObject getCurrentProperty(ResourceSet resourceSet) {
		EObject modelRoot = getModel(resourceSet);
		Resource pathResource = resourceSet.getResource(URI.createURI("path_synthetic"), false);
		EObject wrapper = pathResource.getEObject("/");
		String path = (String) wrapper.eGet(wrapper.eClass().getEStructuralFeature("value"));
		return EcoreUtil.getEObject(modelRoot, path);
	}
	
	public static EObject getModel(ResourceSet resourceSet) {
		Resource modelResource = resourceSet.getResource(URI.createURI("model_synthetic"), false);
		return modelResource.getEObject("/");
	}
	
	public static EntityType getSyntheticSelfType(ResourceSet resourceSet) {
		return getMappedEntityType(getCurrentProperty(resourceSet).eContainer());
	}
	
	public static EntityType getSelfType(EObject currentProperty) {
		return getMappedEntityType(currentProperty.eContainer());
	}

	private static EntityType getMappedEntityType(EObject self) {
		EntityType currentEntity = null;
		if (self instanceof TransferObjectType ) {
			currentEntity = getCurrentEntity((TransferObjectType)self);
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
