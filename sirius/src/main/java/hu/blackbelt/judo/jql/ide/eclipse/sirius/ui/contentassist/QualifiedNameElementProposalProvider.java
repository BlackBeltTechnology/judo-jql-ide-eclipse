package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.jface.text.contentassist.ICompletionProposal;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.namespace.Namespace;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.impl.EntityTypeImpl;
import hu.blackbelt.judo.meta.expression.TypeName;
import hu.blackbelt.judo.meta.jql.jqldsl.NavigationExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.QualifiedName;

public class QualifiedNameElementProposalProvider extends AbstractProposalProvider {

	public QualifiedNameElementProposalProvider(EObject model, ContentAssistContext context) {
		super(model, context);

	}

	@Override
	protected List<Proposal> getProposals() {
		List<Proposal> result = new ArrayList<>();
		if (model instanceof NavigationExpression) {
			// we are completing a navigation, actually beginning of a qualified name
			// the qName in the navigation expression is not yet valid, so we must ignore or
			// continue
			return startQualifiedName();
		} else if (model instanceof QualifiedName) {
			// we are completing a qualified name segment
			QualifiedName qName = (QualifiedName) model;
			EList<String> namespaceElements = qName.getNamespaceElements();
			if (namespaceElements.size() != 0) {
				Optional<Namespace> namespaceOptional = Optional.empty();
				if (namespaceElements.size() == 1) {
					// add model name to completion
					if (esmModel.getName().equals(namespaceElements.get(0))) {
						namespaceOptional = Optional.of(esmModel);
					}
				} else {
					// find the namespace
					Optional<? extends NamespaceElement> optional = getModelAdapter()
							.get(getTypeName(namespaceElements));
					namespaceOptional = optional.filter(ne -> ne instanceof Namespace).map(ne -> (Namespace) ne);
				}
				// add all elements from the namespace
				if (namespaceOptional.isPresent()) {
					Namespace namespace = namespaceOptional.get();
					List<NamespaceElement> elementsToAdd = new ArrayList<>(namespace.getElements());
					int i = 0;
					while (i < elementsToAdd.size()) {
						NamespaceElement elementToAdd = elementsToAdd.get(i);
						if (elementToAdd instanceof hu.blackbelt.judo.meta.esm.namespace.Package
								|| elementToAdd instanceof EntityType) {
							int priority;
							TypeName typeName = getModelAdapter().getTypeName(elementToAdd).get();
							priority = 100 - typeName.getNamespace().split("::").length;
							String displayText = elementToAdd.getFQName();
							String namespaceString;
							if (namespace instanceof Model) {
								namespaceString = ((Model)namespace).getName();
							} else {
								namespaceString = EsmUtils
									.getNamespaceElementFQName((NamespaceElement) namespace);
							}
							String text = displayText.replaceAll(namespaceString + "::", "");
							result.add(new Proposal.Builder().withDisplayText(displayText).withText(text)
									.withPriority(priority).build());

						}
						if (elementToAdd instanceof Namespace) {
							elementsToAdd.addAll(((Namespace) elementToAdd).getElements());
						}
						i++;
					}
				}
			}
		} else if (model == null) {
			// we are at the beginning
			result.addAll(startQualifiedName());
		}
		return result;
	}

	private List<Proposal> startQualifiedName() {
		List<Proposal> topLevelElements = new ArrayList<>();
		topLevelElements.add(new Proposal.Builder().withText("self").build());
		Stream<EntityType> allContents = EsmUtils.getAllContents(esmModel, EntityType.class);
		allContents.forEach(entity -> topLevelElements.add(new Proposal.Builder().withText(entity.getName()).build()));
		topLevelElements.add(new Proposal.Builder().withText(esmModel.getName()).build());
		return topLevelElements;
	}

}
