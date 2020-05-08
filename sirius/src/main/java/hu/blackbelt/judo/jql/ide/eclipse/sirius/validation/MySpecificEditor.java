package hu.blackbelt.judo.jql.ide.eclipse.sirius.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IMarker;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.core.runtime.Path;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.TreeSelection;
import org.eclipse.jface.viewers.TreeViewer;
import org.eclipse.jface.viewers.Viewer;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.business.api.session.SessionManager;
import org.eclipse.sirius.diagram.ui.internal.edit.commands.DistributeCommand.GetMiddleFunction;
import org.eclipse.sirius.tree.DTree;
import org.eclipse.sirius.tree.DTreeItem;
import org.eclipse.sirius.tree.business.internal.helper.TreeHelper;
import org.eclipse.sirius.tree.business.internal.metamodel.spec.DTreeItemSpec;
import org.eclipse.sirius.tree.business.internal.metamodel.spec.DTreeSpec;
import org.eclipse.sirius.tree.description.TreeDescription;
import org.eclipse.sirius.tree.ui.tools.internal.editor.DTreeEditor;
import org.eclipse.sirius.ui.business.api.dialect.marker.TraceabilityMarkerNavigationProvider;
import org.eclipse.sirius.ui.business.api.session.SessionEditorInput;
import org.eclipse.sirius.viewpoint.DAnalysis;
import org.eclipse.sirius.viewpoint.DRepresentationDescriptor;
import org.eclipse.sirius.viewpoint.DRepresentationElement;
import org.eclipse.sirius.viewpoint.DView;
import org.eclipse.swt.widgets.TreeItem;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.IEditorSite;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.part.FileEditorInput;

import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.operation.impl.OperationImpl;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;

public class MySpecificEditor extends DTreeEditor {

	public static class MySessionEditorInput extends SessionEditorInput {

		private FileEditorInput originalInput;

		public MySessionEditorInput(FileEditorInput input, URI aird, URI uri, String string, Session session) {
			super(aird, uri, string, session);
			this.originalInput = input;
		}

		@Override
		public boolean equals(Object o) {
			if (o instanceof FileEditorInput) {
				return originalInput.equals(o);
			} else {
				return super.equals(o);
			}
		}

	}

	@Override
	public void init(IEditorSite site, IEditorInput input) throws PartInitException {
		if (input instanceof FileEditorInput) {
			URI aird = findAird((FileEditorInput) input);
			session = SessionManager.INSTANCE.getSession(aird, new NullProgressMonitor());
			DRepresentationDescriptor representationDescriptor = findRepresentationDescriptor(aird);
			super.init(site, new MySessionEditorInput((FileEditorInput) input, aird,
					EcoreUtil.getURI(representationDescriptor), "Model Tree", session));

		} else if (input instanceof SessionEditorInput) {
			super.init(site, input);
		}
	}

	private DRepresentationDescriptor findRepresentationDescriptor(URI aird) {
		IFile file = ResourcesPlugin.getWorkspace().getRoot().getFile(new Path(aird.toPlatformString(true)));
		DAnalysis root = (DAnalysis) session.getSessionResource().getContents().get(0);
		DView dView = root.getOwnedViews().get(0);
		DRepresentationDescriptor representationDescriptor = dView.getOwnedRepresentationDescriptors().stream()
				.filter(descriptor -> descriptor.getDescription().getName().equals("ModelTree")).findFirst().get();
		return representationDescriptor;
	}

	private URI findAird(FileEditorInput input) {
		IFile file = input.getFile().getProject().getFile("representations.aird");
		return URI.createPlatformResourceURI(file.getFullPath().toString(), true);
	}

	@Override
	public void gotoMarker(IMarker marker) {
		EditingDomain editingDomain = session.getTransactionalEditingDomain();
		EObject semanticElement = null;
		String traceabilityAttribute = marker
				.getAttribute(TraceabilityMarkerNavigationProvider.TRACEABILITY_SEMANTIC_ELEMENT_URI_ATTRIBUTE, null);
		URI uri = URI.createURI(traceabilityAttribute);
		semanticElement = editingDomain.getResourceSet().getEObject(uri, true);
		String elementName = ((NamedElement) semanticElement).getFQName();

		setFocusOnEditor(marker, elementName);
	}

	@Override
	public TreeViewer getViewer() {
		return (TreeViewer) super.getViewer();
	}

	/**
	 * Sets the focus on the found editor and select the representation element
	 * referencing the search opened element.
	 *
	 * @param marker       the original marker
	 * @param fragmentPath
	 */
	private void setFocusOnEditor(IMarker marker, String elementName) {
		Object[] expandedElements = getViewer().getExpandedElements();
		((TreeViewer) this.getViewer()).expandAll();
		expandedElements = getViewer().getExpandedElements();
		for (Object o : expandedElements) {
			getViewer().setExpandedState(o, true);
		}
		
		// find the Model Tree itself
		DTree markerTree = null;
		List<EObject> contents = this.getTreeModel().eResource().getContents();
		for (EObject o : contents) {
			if (o instanceof DTree) {
				TreeDescription desc = ((DTree) o).getDescription();
				if (desc.getName().equals("ModelTree")) {
					markerTree = (DTree) o;
				}
			}
		}
		DRepresentationElement representationElementToSelect = null;
		if (markerTree != null) {
			TreeIterator<EObject> allContents = markerTree.eResource().getAllContents();
			while (allContents.hasNext()) {
				EObject o = allContents.next();
				if (o instanceof DRepresentationElement) {
					EObject target = ((DRepresentationElement) o).getTarget();
					if (target instanceof NamedElement && elementName.equals(((NamedElement) target).getFQName())) {
						representationElementToSelect = (DRepresentationElement) o;
					}
				}
			}

			TreeItem contains = contains(getViewer().getTree().getItems(), representationElementToSelect);
			
			// Restore the tree the way as it was before
//			getViewer().setExpandedElements(expandedElements);

			// But then select the element we found
//            if (contains != null) {
//                ISelection selection = new TreeSelection(getTreePathFromItem(contains));
//                ((TreeViewer) this.getViewer()).setSelection(selection, true);
//            }

		}

//		// Step 1 : create a shadow marker, readable by any Dialect Editor
//		// This marker will be created on the resource containing the
//		// representation to focus on
//		Resource resource = getRepresentation().eResource();
//		URI uri = resource.getURI();
//		uri = resource.getResourceSet().getURIConverter().normalize(uri);
//		IResource res = null;
//		// If the URI is a plugin URI, we created a marker on the workspace root
//		if (uri.isPlatformPlugin()) {
//			String pluginResourceString = uri.toString();
//			if (pluginResourceString != null) {
//				res = ResourcesPlugin.getWorkspace().getRoot();
//			}
//		} else {
//			String platformResourceString = uri.toPlatformString(true);
//
//			if (platformResourceString != null) {
//				res = ResourcesPlugin.getWorkspace().getRoot().getFile(new Path(platformResourceString));
//			}
//		}
//		// If we can't retrieve the resource, there is nothing to do.
//		if (res != null) {
//			IMarker shadowMarker = null;
//			try {
//				shadowMarker = res.createMarker(marker.getType());
//				shadowMarker.setAttribute(
//						TraceabilityMarkerNavigationProvider.TRACEABILITY_SEMANTIC_ELEMENT_URI_ATTRIBUTE,
//						EcoreUtil.getURI(this.getRepresentation()).toString());
//
//				// If there is no corresponding representation element we do not
//				// set the REPRESENTATION_ELEMENT_ID.
//				if (representationElementToSelect != null) {
//					shadowMarker.setAttribute(TraceabilityMarkerNavigationProvider.REPRESENTATION_ELEMENT_ID,
//							resource.getURIFragment(representationElementToSelect).toString());
//				}
//				shadowMarker.setAttribute(TraceabilityMarkerNavigationProvider.REPRESENTATION_URI,
//						EcoreUtil.getURI(getRepresentation()).toString());
//				shadowMarker.setAttribute("judo_viewpoint_ghost", "active"); //$NON-NLS-1$
//
//				setFocus();
//				shadowMarker.setAttribute("uri", null);
//				super.gotoMarker(shadowMarker);
//
//			} catch (CoreException e) {
//				// Nothing to do, goToMarker will fail.
//			} finally {
//				if (shadowMarker != null) {
//					try {
//						shadowMarker.delete();
//					} catch (CoreException e) {
//						// Nothing to do, goToMarker will fail.
//					}
//				}
//			}
//		}
	}
}
