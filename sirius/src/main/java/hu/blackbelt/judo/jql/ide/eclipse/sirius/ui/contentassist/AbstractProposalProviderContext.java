package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.List;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.expression.TypeName;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.expression.util.builder.TypeNameBuilder;

public abstract class AbstractProposalProviderContext {

	private final EObject currentProperty;
	private final EntityType currentEntity;
	private final Model esmModel;
	private final ContentAssistContext contentAssistContext;

	public AbstractProposalProviderContext(ContentAssistContext contentAssistContext) {
		this.contentAssistContext = contentAssistContext;
		currentProperty = findCurrentProperty(contentAssistContext);
		currentEntity = ResourceHelper.getSelfType(currentProperty);
		EObject esmModel = currentEntity;
		while (!(esmModel.eContainer() == null || esmModel instanceof Model)) {
			esmModel = esmModel.eContainer();
		}
		this.esmModel = (Model) esmModel;

	}

	public TypeName getTypeName(List<String> namespaceElements) {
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

	private EObject findCurrentProperty(ContentAssistContext context) {
		return ResourceHelper.getCurrentProperty(context.getResource().getResourceSet());
	}

	public EObject getCurrentProperty() {
		return currentProperty;
	}

	public EntityType getCurrentEntity() {
		return currentEntity;
	}

	public Model getEsmModel() {
		return esmModel;
	}
	
	public abstract EsmModelAdapter getExpressionModelAdapter();

	public ContentAssistContext getContentAssistContext() {
		return contentAssistContext;
	}

}
