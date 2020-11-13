package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.expression.CollectionExpression;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.TypeName;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildingContext;
import hu.blackbelt.judo.meta.expression.constant.Instance;
import hu.blackbelt.judo.meta.expression.constant.util.builder.InstanceBuilder;
import hu.blackbelt.judo.meta.expression.util.builder.TypeNameBuilder;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionCall;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionedExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlFunction;
import hu.blackbelt.judo.meta.jql.jqldsl.QualifiedName;

public abstract class AbstractProposalProviderContext {

	private final EObject currentProperty;
	private final TransferObjectType currentTransferObject;
	private final EntityType currentSelf;
	private final Model esmModel;
	private ContentAssistContext contentAssistContext;

	public AbstractProposalProviderContext(ContentAssistContext contentAssistContext) {
		this.contentAssistContext = contentAssistContext;
		currentProperty = findCurrentProperty(contentAssistContext);
		currentTransferObject = ResourceHelper.getCurrentTransferObject(currentProperty);
		currentSelf = ResourceHelper.getMappedEntityType(currentTransferObject);
		EObject esmModel = currentTransferObject;
		while (!(esmModel.eContainer() == null || esmModel instanceof Model)) {
			esmModel = esmModel.eContainer();
		}
		this.esmModel = (Model) esmModel;

	}

	public TypeName getTypeName(QualifiedName qName) {
		List<String> namespaceElements = new ArrayList<>();
		namespaceElements.addAll(qName.getNamespaceElements());
		namespaceElements.add(qName.getName());
		return getTypeName(namespaceElements);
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

	public TransferObjectType getCurrentTransferObjectType() {
		return currentTransferObject;
	}
	
	public EntityType getCurrentSelf() {
		return currentSelf;
	}

	public Model getEsmModel() {
		return esmModel;
	}
	
	public abstract EsmModelAdapter getExpressionModelAdapter();

	public void setContentAssistContext(ContentAssistContext contentAssistContext) {
		this.contentAssistContext = contentAssistContext;
	}

	public ContentAssistContext getContentAssistContext() {
		return contentAssistContext;
	}
	
	/**
	 * Some proposal providers need to remove an element form the parsed tree to allow building expressions, e.g. the last invalid segment from a qualified name.
	 * However, this must be done on a copy, this method provides that.
	 * @param parent The type of the element, which will be used for building the expression.
	 * @param descendant The element that must be removed from its container
	 * @return A copy of the descendant's ancestor, with the given type, or null if the appropriate ancestor was not found.
	 */
	public static <PARENT_TYPE extends EObject> PARENT_TYPE deleteFromParentCopy(Class<? extends PARENT_TYPE> parent, EObject descendant) {
		PARENT_TYPE rootCaller = findParent(parent, descendant).get();
		String path = EcoreUtil.getRelativeURIFragmentPath(rootCaller, descendant);
		PARENT_TYPE copy = EcoreUtil.copy(rootCaller);
		EObject copiedDescendant = EcoreUtil.getEObject(copy, path);
		EcoreUtil.replace(copiedDescendant, null);
		return copy;
	}
	
	/**
	 * Replaces the given ancestor with a copy including all its children. To get the new root you can use EcoreUtil.getRootContainer().
	 * @param <DESCENDANT_TYPE>
	 * @param parent
	 * @param descendant 
	 * @return The copy of the descendant.
	 */
	public static <DESCENDANT_TYPE extends EObject> DESCENDANT_TYPE replaceAncestorWithCopy(Class<? extends EObject> parent, DESCENDANT_TYPE descendant) {
		EObject rootCaller = findParent(parent, descendant).get();
		String path = EcoreUtil.getRelativeURIFragmentPath(rootCaller, descendant);
		EObject rootCopy = EcoreUtil.copy(rootCaller);
		DESCENDANT_TYPE copiedDescendant = (DESCENDANT_TYPE) EcoreUtil.getEObject(rootCopy, path);
		return copiedDescendant;
	}
	
	public static <PARENT_TYPE extends EObject> Optional<PARENT_TYPE> findParent(Class<? extends PARENT_TYPE> parentClass, EObject descendant) {
		EObject eContainer = descendant.eContainer();
		if (parentClass.isInstance(eContainer)) {
			return Optional.of((PARENT_TYPE) eContainer);
		} else if (eContainer == null) {
			return Optional.empty();
		} else {
			return findParent(parentClass, descendant.eContainer());
		}

	}

}
