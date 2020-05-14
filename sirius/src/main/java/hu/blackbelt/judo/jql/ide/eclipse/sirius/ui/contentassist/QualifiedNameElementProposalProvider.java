package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.meta.esm.namespace.Namespace;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.jql.jqldsl.NavigationExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.QualifiedName;

public class QualifiedNameElementProposalProvider extends AbstractProposalProvider {

	public QualifiedNameElementProposalProvider(EObject model, ContentAssistContext context) {
		super(model, context);

	}

	@Override
	protected List<String> getProposalStrings() {
		List<String> result = new ArrayList<>();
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
				Optional<Namespace> namespace = Optional.empty();
				if (namespaceElements.size() == 1) {
					if (esmModel.getName().equals(namespaceElements.get(0))) {
						namespace = Optional.of(esmModel);
					}
				} else {
					Optional<? extends NamespaceElement> optional = getModelAdapter()
							.get(getTypeName(namespaceElements));
					namespace = optional.filter(ne -> ne instanceof Namespace).map(ne -> (Namespace) ne);
				}
				namespace.ifPresent(ns -> ns.getElements().forEach(ne -> result.add(ne.getName())));
			}
		} else if (model == null) {
			// we are at the beginning
			result.addAll(startQualifiedName());
		}
		return result;
	}

	private List<String> startQualifiedName() {
		List<String> topLevelElements = new ArrayList<>();
		topLevelElements.add("self");
		topLevelElements.add(esmModel.getName());
		return topLevelElements;
	}

}
