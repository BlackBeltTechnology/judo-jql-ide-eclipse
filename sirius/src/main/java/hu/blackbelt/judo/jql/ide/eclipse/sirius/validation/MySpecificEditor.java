package hu.blackbelt.judo.jql.ide.eclipse.sirius.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IMarker;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.core.runtime.Path;
import org.eclipse.core.runtime.SubProgressMonitor;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.transaction.RecordingCommand;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.TreePath;
import org.eclipse.jface.viewers.TreeSelection;
import org.eclipse.jface.viewers.TreeViewer;
import org.eclipse.jface.viewers.Viewer;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.business.api.session.SessionManager;
import org.eclipse.sirius.diagram.ui.internal.edit.commands.DistributeCommand.GetMiddleFunction;
import org.eclipse.sirius.tree.DTree;
import org.eclipse.sirius.tree.DTreeItem;
import org.eclipse.sirius.tree.business.api.interaction.DTreeItemUserInteraction;
import org.eclipse.sirius.tree.business.api.interaction.DTreeUserInteraction;
import org.eclipse.sirius.tree.business.internal.dialect.common.tree.TreeRefreshContext;
import org.eclipse.sirius.tree.business.internal.dialect.common.viewpoint.GlobalContext;
import org.eclipse.sirius.tree.business.internal.helper.TreeHelper;
import org.eclipse.sirius.tree.business.internal.metamodel.spec.DTreeItemSpec;
import org.eclipse.sirius.tree.business.internal.metamodel.spec.DTreeSpec;
import org.eclipse.sirius.tree.description.TreeDescription;
import org.eclipse.sirius.tree.tools.internal.Messages;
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

	private class MyDTreeUserInteraction {
		private DTreeUserInteraction delegate;
		private TreeRefreshContext ctx;
		private DTree tree;

		public MyDTreeUserInteraction() {
			tree = getTreeModel();
			ctx = new TreeRefreshContext(session.getModelAccessor(), session.getInterpreter(), session.getSemanticResources(), session.getTransactionalEditingDomain());
			delegate = new DTreeUserInteraction(tree, ctx);
		}

		public void expandAll() {
			List<DTreeItem> allChildren = new ArrayList<>();
			allChildren.addAll(getTreeModel().getOwnedTreeItems());
			int i = 0;
			IProgressMonitor monitor = new NullProgressMonitor();
			try {
				monitor.beginTask(Messages.DTreeItemUserInteraction_treeItemExpanding, tree.getOwnedTreeItems().size());
				while (i < allChildren.size()) {
					DTreeItem child = allChildren.get(i);
					new DTreeItemUserInteraction(child, ctx).expand(new SubProgressMonitor(monitor, 1));
					allChildren.addAll(child.getOwnedTreeItems());
					i++;
				}
			} finally {
				monitor.done();
			}
		}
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
		final MyDTreeUserInteraction userInteraction = new MyDTreeUserInteraction();
		TransactionalEditingDomain domain = session.getTransactionalEditingDomain();
		domain.getCommandStack().execute(new RecordingCommand(domain) {
			@Override
			protected void doExecute() {
				userInteraction.expandAll();
			}
		});
		domain.getCommandStack().execute(new RecordingCommand(domain) {
			@Override
			protected void doExecute() {
				DTree markerTree = getTreeModel();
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
					getViewer().refresh();
					getViewer().expandAll();
					TreeItem contains = contains(getViewer().getTree().getItems(), representationElementToSelect);
//					 But then select the element we found
					if (contains != null) {
						TreePath treePathFromItem = getTreePathFromItem(contains);
						getViewer().setExpandedElements(new Object[] {});
						getViewer().expandToLevel(treePathFromItem, -1);
						ISelection selection = new TreeSelection(treePathFromItem);
						((TreeViewer) getViewer()).setSelection(selection, true);
					}
				}
				
			}
				
		});

	}
}
