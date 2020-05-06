package hu.blackbelt.judo.jql.ide.eclipse.sirius.validation;

import org.eclipse.core.resources.IMarker;
import org.eclipse.emf.common.util.URI;
import org.eclipse.sirius.diagram.ui.tools.api.editor.AbstractSpecificDDiagramEditor;
import org.eclipse.sirius.tree.ui.tools.internal.editor.DTreeEditor;
import org.eclipse.sirius.ui.business.api.editor.SpecificEditor;
import org.eclipse.sirius.ui.tools.internal.editor.AbstractDTreeEditor;

public class MySpecificEditor extends AbstractDTreeEditor {

//	private Session currentSession;
//	private DRepresentation representationToFocus;
//	private DialectEditor editorToFocus;
//	private DRepresentationElement representationElementToSelect;
//
	public String getDiagramDescriptionName() {
		return "ModelTree";
	}

	public URI getViewpointURI() {
		return URI.createURI("viewpoint:/hu.blackbelt.judo.meta.esm.designer/viewpointModelling");
	}

	public boolean isSessionStoredInWorkspace() {
		return false;
	}

	@Override
	public void gotoMarker(IMarker marker) {
		super.gotoMarker(marker);
	}

//	private View getTargetView(IMarker marker) {
//
//		final String representationURI = marker.getAttribute(TraceabilityMarkerNavigationProvider.REPRESENTATION_URI,
//				null);
//		final String representationElementId = marker
//				.getAttribute(TraceabilityMarkerNavigationProvider.REPRESENTATION_ELEMENT_ID, null);
//
//		if ((representationElementId != null) && (representationURI != null)) {
//			final URI markerDDiagramURI = URI.createURI(representationURI);
//			if (markerDDiagramURI != null) {
//				EObject semanticDiagram = this.getDiagram().eResource().getResourceSet().getEObject(markerDDiagramURI,
//						true);
//				if (semanticDiagram != null) {
//					final DRepresentationElement representationElement = (DRepresentationElement) semanticDiagram
//							.eResource().getEObject(representationElementId);
//					if (representationElement != null) {
//						return SiriusGMFHelper.getGmfView((DDiagramElement) representationElement);
//					}
//				}
//			}
//		}
//		return null;
//	}
//
//	@Override
//	public void gotoMarker(IMarker marker) {
////    	super.gotoMarker(marker);
////    	getSite().getSelectionProvider().setSelection(selection);
//		if (Display.getCurrent() == null) {
//			/* we are not in a UI thread */
//			Display.getDefault().asyncExec(new Runnable() {
//				@Override
//				public void run() {
//					gotoMarkerInUIThread(marker);
//				}
//			});
//		} else {
//			/* Here we are in UI Thread */
//			gotoMarkerInUIThread(marker);
//		}
//
//	}
//
//	private void gotoMarkerInUIThread(IMarker marker) {
//		currentSession = getSession();
//		String uriAttribute = marker.getAttribute("uri", null);
//		EObject semanticElement = null;
//		URI uri = URI.createURI(uriAttribute);
//		IViewPart modelExplorerView;
//		try {
//			modelExplorerView = PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage()
//					.showView("org.eclipse.sirius.ui.tools.views.model.explorer");
//			for (Object o : ((CommonNavigator) modelExplorerView).getCommonViewer().getExpandedElements()) {
//				if (o instanceof Model) {
//					ResourceSet resourceSet = ((Model) o).eResource().getResourceSet();
//					semanticElement = resourceSet.getEObject(uri, false);
//					StructuredSelection selection = new StructuredSelection(semanticElement);
//					((CommonNavigator) modelExplorerView).selectReveal(selection);
//					break;
//				}
//			}
//		} catch (PartInitException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
//		close(false);
//	}
//
//	private Set<EObject> getTargetsFromSelection(IStructuredSelection iStructuredSelection) {
//		Set<EObject> targets = new HashSet<EObject>();
//		for (Iterator<Object> iterator = iStructuredSelection.iterator(); iterator.hasNext(); /**/) {
//			Object element = iterator.next();
//			DSemanticDecorator decorator = null;
//			if (element instanceof DSemanticDecorator) {
//				decorator = (DSemanticDecorator) element;
//			} else if (element instanceof IAdaptable) {
//				decorator = ((IAdaptable) element).getAdapter(DSemanticDecorator.class);
//			}
//
//			if (decorator != null) {
//				// If the selection is the representation, we want to select the
//				// representation descriptor node and not its semantic element.
//				if (decorator instanceof DRepresentation) {
//					targets.add(new DRepresentationQuery((DRepresentation) decorator).getRepresentationDescriptor());
//				} else {
//					targets.add(decorator.getTarget());
//				}
//			}
//
//		}
//		return targets;
//	}
//
//	private boolean searchInAllOpenedEditorOnCurrentActiveSession(EObject semanticElement) {
//		boolean found = false;
//		// For all opened editors
//		final IEditorReference[] editorReferences = PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage()
//				.getEditorReferences();
//		for (int i = 0; i < editorReferences.length && !found; i++) {
//			IEditorPart openedEditor = editorReferences[i].getEditor(false);
//			// If the editor is a Dialect editor
//			if (openedEditor instanceof DialectEditor) {
//				found = searchInEditor((DialectEditor) openedEditor, semanticElement);
//			}
//		}
//		return found;
//
//	}
//
//	private boolean searchInEditor(DialectEditor editor, EObject semanticElement) {
//		boolean foundEditor = false;
//
//		// If the Representation associated to the editor references the
//		// searched
//		// semantic element
//		if (editor.getRepresentation().eCrossReferences().contains(semanticElement)) {
//			foundEditor = true;
//		} else {
//			for (final DRepresentationElement representationElement : editor.getRepresentation()
//					.getRepresentationElements()) {
//				if (representationElementReferencesSemanticElement(representationElement, semanticElement)) {
//					representationElementToSelect = representationElement;
//					foundEditor = true;
//					break;
//				}
//			}
//		}
//
//		/*
//		 * If the searched semantic element has been found in the given editor
//		 */
//		if (foundEditor) {
//			editorToFocus = editor;
//			representationToFocus = editor.getRepresentation();
//		}
//		return foundEditor;
//	}
//
//	private void searchInAllRepresentationsOfCurrentActiveSession(IMarker marker, EObject semanticElement) {
//		final Set<DRepresentation> candidateRepresentations = new LinkedHashSet<>();
//		final Map<DRepresentation, DRepresentationElement> representationToElements = new HashMap<>();
//
//		/*
//		 * step 1 : retrieve all representations that reference the searched semantic
//		 * element
//		 */
//		for (final DRepresentation representation : DialectManager.INSTANCE.getAllRepresentations(currentSession)) {
//			if (representation.eCrossReferences().contains(semanticElement)) {
//				candidateRepresentations.add(representation);
//				break;
//			}
//			for (final DRepresentationElement representationElement : representation.getRepresentationElements()) {
//				if (representationElementReferencesSemanticElement(representationElement, semanticElement)) {
//					candidateRepresentations.add(representation);
//					representationToElements.put(representation, representationElement);
//					break;
//				}
//			}
//		}
//
//		/*
//		 * Step 2 : Now that we have all representations that reference the searched
//		 * semantic element, we ask user which one(s) he would like to open in an editor
//		 */
//		askUserForRepresentationsToOpen(marker, candidateRepresentations, representationToElements, semanticElement);
//
//	}
//
//	private void askUserForRepresentationsToOpen(final IMarker initialMarker,
//			Set<DRepresentation> candidateRepresentations,
//			final Map<DRepresentation, DRepresentationElement> representationToElements, EObject semanticElement) {
//
//		if (!candidateRepresentations.isEmpty()) {
//			Object[] selectedRepresentations = new Object[0];
//			if (candidateRepresentations.size() > 1) {
//				// Create a Dialog that ask users which representations he would
//				// like to open
//				RepresentationToOpenDialog dialog = new RepresentationToOpenDialog(
//						PlatformUI.getWorkbench().getActiveWorkbenchWindow().getShell(), getSession(),
//						candidateRepresentations, semanticElement);
//				dialog.setInput(currentSession);
//				int result = dialog.open();
//				if (result == Window.OK) {
//					selectedRepresentations = dialog.getResult();
//				}
//			} else {
//				selectedRepresentations = candidateRepresentations.toArray();
//			}
//
//			if (selectedRepresentations.length > 0) {
//				final IEditingSession uiSession = SessionUIManager.INSTANCE.getOrCreateUISession(currentSession);
//
//				// For each selected representation
//				for (Object selectedRepresentation2 : selectedRepresentations) {
//					final DRepresentation selectedRepresentation = (DRepresentation) selectedRepresentation2;
//					Display.getDefault().asyncExec(new Runnable() {
//
//						@Override
//						public void run() {
//							// We create a new Dialect editor
//							final IEditorPart editor = DialectUIManager.INSTANCE.openEditor(currentSession,
//									selectedRepresentation, new NullProgressMonitor());
//							if (editor != null && uiSession != null) {
//								// That we attach to the UI Session
//								uiSession.attachEditor((DialectEditor) editor);
//							}
//							editorToFocus = (DialectEditor) editor;
//							representationToFocus = selectedRepresentation;
//							representationElementToSelect = representationToElements.get(selectedRepresentation);
//							setFocusOnEditor(initialMarker);
//						}
//					});
//				}
//			}
//		}
//	}
//
//	private void setFocusOnEditor(IMarker marker) {
//		// Step 1 : create a shadow marker, readable by any Dialect Editor
//		// This marker will be created on the resource containing the
//		// representation to focus on
//		Resource resource = representationToFocus.eResource();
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
//						EcoreUtil.getURI(this.representationToFocus).toString());
//
//				// If there is no corresponding representation element we do not
//				// set
//				// the REPRESENTATION_ELEMENT_ID.
//				if (representationElementToSelect != null) {
//					shadowMarker.setAttribute(TraceabilityMarkerNavigationProvider.REPRESENTATION_ELEMENT_ID,
//							resource.getURIFragment(representationElementToSelect).toString());
//				}
//				shadowMarker.setAttribute(TraceabilityMarkerNavigationProvider.REPRESENTATION_URI,
//						EcoreUtil.getURI(this.representationToFocus).toString());
//				shadowMarker.setAttribute("traceab_viewpoint_ghost", "active"); //$NON-NLS-1$
//
//				// Step 2 : we sets the focus on the editor and call the
//				// goToMarker
//				// method on it
//				editorToFocus.setFocus();
//				editorToFocus.gotoMarker(shadowMarker);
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
//	}
//
//	private class RepresentationToOpenDialog extends CheckedTreeSelectionDialog {
//
//		/**
//		 * Constructor.
//		 *
//		 * @param parent                   The shell to parent from.
//		 * @param candidateRepresentations the representations to show to user
//		 * @param semanticElement
//		 * @param contentProvider          the content provider to evaluate the tree
//		 *                                 structure
//		 */
//		RepresentationToOpenDialog(Shell parent, Session session, Set<DRepresentation> candidateRepresentations,
//				EObject semanticElement) {
//			super(parent, new SessionLabelProvider(ViewHelper.INSTANCE.createAdapterFactory()),
//					new CandidateRepresentationContentProvider(ViewHelper.INSTANCE.createAdapterFactory(),
//							candidateRepresentations, session));
//			SessionLabelProvider labelProvider = new SessionLabelProvider(ViewHelper.INSTANCE.createAdapterFactory());
//			String objectName = labelProvider.getText(semanticElement);
//			setTitle(MessageFormat.format(Messages.TraceabilityMarkerNavigationProvider_dialogTitle, objectName));
//			setMessage(MessageFormat.format(Messages.TraceabilityMarkerNavigationProvider_dialogMessage, objectName));
//		}
//
//	}
//
//	/**
//	 * ContentProvider for {@link RepresentationToOpenDialog}.
//	 *
//	 * @author <a href="mailto:alex.lagarde@obeo.fr">Alex Lagarde</a>
//	 */
//	private class CandidateRepresentationContentProvider implements ITreeContentProvider {
//
//		private Set<DRepresentation> candidateRepresentations;
//
//		private Session session;
//
//		CandidateRepresentationContentProvider(AdapterFactory createAdapterFactory,
//				Set<DRepresentation> representations, Session session) {
//			this.candidateRepresentations = representations;
//			this.session = session;
//		}
//
//		@Override
//		public Object[] getElements(Object inputElement) {
//			return candidateRepresentations.toArray();
//		}
//
//		@Override
//		public void dispose() {
//
//		}
//
//		@Override
//		public void inputChanged(Viewer viewer, Object oldInput, Object newInput) {
//
//		}
//
//		@Override
//		public Object[] getChildren(Object parentElement) {
//			if (parentElement instanceof Session) {
//				return candidateRepresentations.toArray();
//			}
//			return null;
//		}
//
//		@Override
//		public Object getParent(Object element) {
//			return session;
//		}
//
//		@Override
//		public boolean hasChildren(Object element) {
//			return element instanceof Session;
//		}
//
//	}
//
//	private boolean representationElementReferencesSemanticElement(DRepresentationElement representationElement,
//			EObject semanticElement) {
//		Resource eResource = representationElement.eCrossReferences().get(0).eResource();
//		String semUriFragment = semanticElement.eResource().getURIFragment(semanticElement);
//		return representationElement.eCrossReferences().stream().map(eobj -> eResource.getURIFragment(eobj))
//				.anyMatch(s -> s.equals(semUriFragment));
//	}

}
