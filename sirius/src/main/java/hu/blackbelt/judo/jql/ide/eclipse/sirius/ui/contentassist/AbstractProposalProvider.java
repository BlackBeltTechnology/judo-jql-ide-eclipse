package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.List;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.ui.editor.XtextSourceViewer;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ExpressionBuilderProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.TypeName;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.expression.util.builder.TypeNameBuilder;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;

public abstract class AbstractProposalProvider {

	protected EObject model;
	protected EntityType currentEntity;
	protected ContentAssistContext context;
	protected Model esmModel;
	protected ExpressionBuilderProvider expressionBuilderProvider;

	public AbstractProposalProvider(EObject model, ContentAssistContext context) {
		this.model = model;
		this.context = context;
		EObject currentProperty = getCurrentProperty(context);
		currentEntity = ResourceHelper.getSelfType(currentProperty);
		EObject esmModel = currentEntity;
		while (!(esmModel.eContainer() == null || esmModel instanceof Model)) {
			esmModel = esmModel.eContainer();
		}
		this.esmModel = (Model) esmModel;
		expressionBuilderProvider = new ExpressionBuilderProvider(currentEntity);
	}

	protected abstract List<String> getProposalStrings();

	protected Expression createExpression(JqlExpression jqlExpression) {
		return expressionBuilderProvider.createExpression(currentEntity, jqlExpression);
	}

	protected EsmModelAdapter getModelAdapter() {
		return expressionBuilderProvider.getModelAdapter();
	}

	protected TypeName getTypeName(List<String> namespaceElements) {
		TypeName typeName;
		if (namespaceElements.size() == 1) {
			typeName = TypeNameBuilder.create().withName(namespaceElements.get(0)).build();
		} else if (namespaceElements.size() > 1) {
			String lastSegment = namespaceElements.get(namespaceElements.size() - 1);
			typeName = TypeNameBuilder.create().withName(lastSegment)
					.withNamespace(String.join("::", namespaceElements.subList(0, namespaceElements.size() - 1)))
					.build();
		} else {
			throw new IllegalArgumentException("Empty namespace elements");
		}
		return typeName;
	}

	private EObject getCurrentProperty(ContentAssistContext context) {
		XtextSourceViewer viewer = (XtextSourceViewer) context.getViewer();
		if (viewer != null && viewer.getData("currentProperty") != null) {
			return (EObject) viewer.getData("currentProperty");
		} else {
			return ResourceHelper.getCurrentProperty(context.getResource().getResourceSet());
		}
	}

}
