package hu.blackbelt.judo.jql.ide.eclipse.sirius.model;

/*-
 * #%L
 * Judo :: Jql :: Model :: JQL IDE Sirius Integration
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.xml.type.SimpleAnyType;
import org.eclipse.emf.ecore.xml.type.XMLTypeFactory;
import org.eclipse.xtext.resource.IResourceFactory;

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;

public class ResourceHelper {

    private static final String CUSTOM_RESOURCE_POSTFIX = "_synthetic";

    public static EObject getCurrentProperty(ResourceSet resourceSet) {
        EObject modelRoot = getModel(resourceSet);
        String pathValue = (String) getCustomResourceValue(resourceSet, "path");
        return EcoreUtil.getEObject(modelRoot, pathValue);
    }

    public static EObject getModel(ResourceSet resourceSet) {
        Resource modelResource = resourceSet.getResource(URI.createURI("model_synthetic"), false);
        return modelResource.getEObject("/");
    }

    public static TransferObjectType getCurrentTransferObject(EObject currentProperty) {
        if (currentProperty instanceof ActorType) {
            return ((ActorType)currentProperty).getPrincipal();
        } else {
            EObject eContainer = currentProperty.eContainer();
            if (eContainer instanceof TransferObjectType) {
                return (TransferObjectType) eContainer;
            } else if (eContainer instanceof ActorType) {
                return ((ActorType)eContainer).getPrincipal();
            } else {
                return null;
            }
        }
    }

    public static TransferObjectType getSyntheticCurrentTransferObject(ResourceSet resourceSet) {
        return getCurrentTransferObject(getCurrentProperty(resourceSet));
    }

    public static EntityType getMappedEntityType(TransferObjectType currentTo) {
        if (currentTo != null && currentTo.getMapping() != null && currentTo.getMapping().getTarget() != null
                && currentTo.getMapping().getTarget() instanceof EntityType) {
            return (EntityType) currentTo.getMapping().getTarget();
        } else if (currentTo instanceof EntityType) {
            return (EntityType) currentTo;
        }
        return null;
    }

    public static Resource createCurrentElementPathResource(EObject model, EObject currentElementInModel,
            IResourceFactory resourceFactory) {
        String fragmentPath = EcoreUtil.getRelativeURIFragmentPath(model, currentElementInModel);
        return createCustomResource("path", fragmentPath, resourceFactory);
    }

    public static Resource createCustomResource(String key, Object value, IResourceFactory resourceFactory) {
        SimpleAnyType wrapper = XMLTypeFactory.eINSTANCE.createSimpleAnyType();
        if (value instanceof String) {
            wrapper.setInstanceType(EcorePackage.eINSTANCE.getEString());
        } else if (value instanceof Integer) {
            wrapper.setInstanceType(EcorePackage.eINSTANCE.getEIntegerObject());
        }
        wrapper.setValue(value);
        Resource customResource = resourceFactory.createResource(URI.createURI(key + CUSTOM_RESOURCE_POSTFIX));
        customResource.getContents().add(wrapper);
        return customResource;
    }

    public static Object getCustomResourceValue(ResourceSet resourceSet, String key) {
        Resource customResource = resourceSet.getResource(URI.createURI(key + CUSTOM_RESOURCE_POSTFIX), false);
        if (customResource != null) {
            EObject wrapper = customResource.getEObject("/");
            if (wrapper.eClass().getEStructuralFeature("value") != null) {
                return wrapper.eGet(wrapper.eClass().getEStructuralFeature("value"));
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

}
