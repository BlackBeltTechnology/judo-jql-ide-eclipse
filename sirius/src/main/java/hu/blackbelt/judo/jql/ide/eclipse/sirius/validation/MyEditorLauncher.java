package hu.blackbelt.judo.jql.ide.eclipse.sirius.validation;

import org.eclipse.core.runtime.IPath;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.emf.common.util.URI;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.business.api.session.SessionManager;
import org.eclipse.sirius.ui.business.api.dialect.DialectUIManager;
import org.eclipse.sirius.viewpoint.DAnalysis;
import org.eclipse.sirius.viewpoint.DRepresentationDescriptor;
import org.eclipse.sirius.viewpoint.DView;
import org.eclipse.ui.IEditorLauncher;
import org.eclipse.ui.IEditorPart;

public class MyEditorLauncher implements IEditorLauncher {

	@Override
	public void open(IPath file) {
		URI aird = URI.createURI("platform:/resource/Gradebook/representations.aird");
		Session siriusSession = SessionManager.INSTANCE.getSession(aird, new NullProgressMonitor());
		DAnalysis root = (DAnalysis) siriusSession.getSessionResource().getContents().get(0);
		DView dView = root.getOwnedViews().get(0);
		DRepresentationDescriptor representationDescriptor = dView.getOwnedRepresentationDescriptors().get(7);
		IEditorPart editor = DialectUIManager.INSTANCE.openEditor(siriusSession, representationDescriptor.getRepresentation(), new NullProgressMonitor());
	}

}
