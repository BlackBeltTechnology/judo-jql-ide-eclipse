package hu.blackbelt.judo.jql.ide.eclipse.sirius.validation;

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
import org.eclipse.sirius.tree.model.business.internal.spec.DTreeItemSpec;
import org.eclipse.sirius.tree.model.business.internal.spec.DTreeSpec;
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

@SuppressWarnings("restriction")
public class ModelTreeEditor extends DTreeEditor {

    public static final String ID = "hu.blackbelt.judo.jql.ide.eclipse.sirius.validation.ModelTreeEditor";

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
            createAnOpenSession(aird);
            DRepresentationDescriptor representationDescriptor = findRepresentationDescriptor(aird);
            if (representationDescriptor != null) {
                super.init(site, new MySessionEditorInput((FileEditorInput) input, aird,
                        EcoreUtil.getURI(representationDescriptor), "Model Tree", session));
            }
        } else if (input instanceof SessionEditorInput) {
            super.init(site, input);
        }
    }

    private void createAnOpenSession(URI aird) {
        session = SessionManager.INSTANCE.getSession(aird, new NullProgressMonitor());
        session.open(new NullProgressMonitor());
    }

    private DRepresentationDescriptor findRepresentationDescriptor(URI aird) {
        DRepresentationDescriptor representationDescriptor = null;
        IFile file = ResourcesPlugin.getWorkspace().getRoot().getFile(new Path(aird.toPlatformString(true)));
        if (session.getSessionResource().getContents().size() > 0) {
            DAnalysis root = (DAnalysis) session.getSessionResource().getContents().get(0);
            if (root.getOwnedViews().size() > 0) {
                DView dView = root.getOwnedViews().get(0);
                representationDescriptor = dView.getOwnedRepresentationDescriptors().stream()
                        .filter(descriptor -> descriptor.getDescription().getName().equals("ModelTree")).findFirst().get();
            }
        }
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
        semanticElement = (NamedElement) editingDomain.getResourceSet().getEObject(uri, true);
        List<EObject> semanticElementPath = new ArrayList<>();
        do {
            semanticElementPath.add(0, semanticElement);
            semanticElement = semanticElement.eContainer();
        } while (semanticElement != null);
        setFocusOnEditor(marker, semanticElementPath);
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
    private void setFocusOnEditor(IMarker marker, List<EObject> semanticElementPath) {
        final MyDTreeUserInteraction userInteraction = new MyDTreeUserInteraction();
        TransactionalEditingDomain domain = session.getTransactionalEditingDomain();
        domain.getCommandStack().execute(new RecordingCommand(domain) {
            @Override
            protected void doExecute() {
                DTree tree = getTreeModel();
                List<DTreeItem> representationPath = new ArrayList<>();
                List<DTreeItem> representationsToCheck = new ArrayList<>();
                representationsToCheck.add(tree.getOwnedTreeItems().get(0));
                for (EObject elem : semanticElementPath) {
                    for (DTreeItem representation : representationsToCheck) {
                        if (elem.equals(representation.getTarget())) {
                            representationPath.add(representation);
                            representationsToCheck.clear();
                            representationsToCheck.addAll(representation.getOwnedTreeItems());
                            break;
                        }
                    }
                }
                for (DTreeItem treeItem : representationPath) {
                    userInteraction.expand(treeItem);
                }
                getViewer().refresh();
                ISelection selection = new TreeSelection(new TreePath(representationPath.toArray()));
                ((TreeViewer) getViewer()).setSelection(selection, true);
            }
        });
    }

    private class MyDTreeUserInteraction {
        private DTreeUserInteraction delegate;
        private TreeRefreshContext ctx;
        private DTree tree;

        public MyDTreeUserInteraction() {
            tree = getTreeModel();
            ctx = new TreeRefreshContext(session.getModelAccessor(), session.getInterpreter(),
                    session.getSemanticResources(), session.getTransactionalEditingDomain());
            delegate = new DTreeUserInteraction(tree, ctx);
        }

        public void expand(DTreeItem child) {
            IProgressMonitor monitor = new NullProgressMonitor();
            try {
                monitor.beginTask(Messages.DTreeItemUserInteraction_treeItemExpanding, tree.getOwnedTreeItems().size());
                new DTreeItemUserInteraction(child, ctx).expand(new SubProgressMonitor(monitor, 1));
            } finally {
                monitor.done();
            }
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

}
