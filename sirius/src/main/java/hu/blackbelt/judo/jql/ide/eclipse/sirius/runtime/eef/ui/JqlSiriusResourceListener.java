package hu.blackbelt.judo.jql.ide.eclipse.sirius.runtime.eef.ui;

import java.util.Optional;

import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.transaction.NotificationFilter;
import org.eclipse.emf.transaction.ResourceSetChangeEvent;
import org.eclipse.emf.transaction.ResourceSetListener;
import org.eclipse.emf.transaction.RollbackException;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.xtext.ui.editor.contentassist.IContentProposalProvider;
import org.eclipse.xtext.ui.editor.embedded.EmbeddedEditor;

import com.google.inject.Injector;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.internal.JqlSiriusEefLifecycleManagerProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.SiriusJqlDslProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.validation.SiriusJqlDslValidator;
import hu.blackbelt.judo.meta.jql.validation.JqlDslValidator;

public class JqlSiriusResourceListener implements ResourceSetListener {

	private Injector injector;
	private EmbeddedEditor editor;
	private JqlSiriusEditedResourceProvider editedResourceProvider;

	public JqlSiriusResourceListener(Injector injector, EmbeddedEditor editor,
			JqlSiriusEditedResourceProvider editedResourceProvider) {
		this.injector = injector;
		this.editor = editor;
		this.editedResourceProvider = editedResourceProvider;
	}

	@Override
	public NotificationFilter getFilter() {
		return new NotificationFilter.Custom() {

			@Override
			public boolean matches(Notification notification) {
				// don't match events coming from editing the expression text boxes
				boolean result = !Optional.of(notification).filter(n -> n.getFeature() instanceof EAttribute)
						.map(n -> (EAttribute) n.getFeature())
						.filter(a -> JqlSiriusEefLifecycleManagerProvider.isExpressionIdentifier(a.getName()))
						.isPresent();
				return !notification.isTouch() && result;
			}

		};
	}

	@Override
	public boolean isAggregatePrecommitListener() {
		return true;
	}

	@Override
	public boolean isPostcommitOnly() {
		return false;
	}

	@Override
	public boolean isPrecommitOnly() {
		return false;
	}

	@Override
	public void resourceSetChanged(ResourceSetChangeEvent event) {
		((SiriusJqlDslValidator) injector.getInstance(JqlDslValidator.class)).refreshModel();
		((SiriusJqlDslProposalProvider) injector.getInstance(IContentProposalProvider.class)).refreshModel();

		editor.getDocument().getValidationJob().schedule();
	}

	@Override
	public Command transactionAboutToCommit(ResourceSetChangeEvent event) throws RollbackException {
		boolean isRootTransaction = event.getTransaction().getParent() == null;
		if (isRootTransaction) {
			for (Notification notification : event.getNotifications()) {
				if (notification.getEventType() == Notification.REMOVE
						&& editedResourceProvider.getCurrentProperty().equals(notification.getOldValue())) {
					event.getEditingDomain().removeResourceSetListener(this);
					return null;
				}
			}
			return editedResourceProvider.refreshModel();
		} else {
			return null;
		}
	}

}
