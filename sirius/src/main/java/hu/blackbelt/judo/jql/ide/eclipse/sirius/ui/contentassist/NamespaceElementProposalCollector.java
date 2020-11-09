package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.esm.namespace.Namespace;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.DataType;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.expression.TypeName;
import hu.blackbelt.judo.meta.jql.jqldsl.QualifiedName;

public class NamespaceElementProposalCollector {

	private List<Class<? extends NamespaceElement>> includeOnly = new ArrayList<>();
	private Map<Class<? extends NamespaceElement>, Integer> priorityOffsets = new HashMap<>();
	private Map<Predicate<NamespaceElement>, String> icons = new LinkedHashMap<>();

	public NamespaceElementProposalCollector() {
		this(Arrays.asList(hu.blackbelt.judo.meta.esm.namespace.Package.class, EntityType.class,
				TransferObjectType.class, Primitive.class));
	}

	public NamespaceElementProposalCollector(List<Class<? extends NamespaceElement>> includeOnly) {
		this.includeOnly.addAll(includeOnly);
		priorityOffsets.put(Package.class, 0);
		priorityOffsets.put(TransferObjectType.class, 10);
		priorityOffsets.put(EntityType.class, 10);
		priorityOffsets.put(Primitive.class, 5);
		icons.put(e -> e instanceof EntityType, "entity.png");
		icons.put(e -> e instanceof TransferObjectType && ((TransferObjectType) e).isMapped(),
				"mappedtransferobject.png");
		icons.put(e -> e instanceof TransferObjectType && ((TransferObjectType) e).isMapped(),
				"unmappedtransferobject.png");
		icons.put(e -> e instanceof hu.blackbelt.judo.meta.esm.namespace.Package, "package.png");
		icons.put(e -> e instanceof EnumerationType, "enum.gif");
		icons.put(e -> e instanceof DataType, "datatype.gif");
	}

	public void setPriority(Class<? extends NamespaceElement> clazz, Integer priorityOffset) {
		priorityOffsets.put(clazz, priorityOffset);
	}

	public void setIcon(Predicate<NamespaceElement> predicate, String icon) {
		icons.put(predicate, icon);
	}

	public List<Proposal> getProposals(ExpressionProposalProviderContext context, QualifiedName existingQName) {
		List<Proposal> result = new ArrayList<>();
		List<String> namespaceElements = new ArrayList<>();
		String namespaceString = "";
		if (existingQName != null && !existingQName.getNamespaceElements().isEmpty()) {
			namespaceElements.addAll(existingQName.getNamespaceElements());
			namespaceString = String.join("::", namespaceElements) + "::";
		}
		Optional<Namespace> namespaceOptional = Optional.empty();
		if (namespaceElements.size() == 1) {
			// add model name to completion
			if (context.getEsmModel().getName().equalsIgnoreCase(namespaceElements.get(0))) {
				namespaceOptional = Optional.of(context.getEsmModel());
			}
		} else if (namespaceElements.isEmpty()) {
			namespaceOptional = Optional.of(context.getEsmModel());
		} else {
			// find the namespace
			Optional<? extends NamespaceElement> optional = context.getExpressionModelAdapter()
					.get(context.getTypeName(namespaceElements));
			namespaceOptional = optional.filter(ne -> ne instanceof Namespace).map(ne -> (Namespace) ne);
		}
		// add all elements from the namespace
		if (namespaceOptional.isPresent()) {
			Namespace namespace = namespaceOptional.get();
			List<NamespaceElement> elementsToAdd = new ArrayList<>(namespace.getElements());
			int i = 0;
			while (i < elementsToAdd.size()) {
				NamespaceElement elementToAdd = elementsToAdd.get(i);
				boolean include = false;
				int priorityOffset = 0;
				for (Class<? extends NamespaceElement> type : includeOnly) {
					if (type.isInstance(elementToAdd)) {
						include = true;
						if (priorityOffsets.containsKey(type)) {
							priorityOffset = priorityOffsets.get(type);
						}
						break;
					}
				}
				if (include) {
					int priority;
					TypeName typeName = context.getExpressionModelAdapter().buildTypeName(elementToAdd).orElse(null);
					if (typeName != null) {
						priority = 100 - typeName.getNamespace().split("::").length + priorityOffset * 50;
						String displayText = elementToAdd.getFQName();
						String text = elementToAdd.getFQName().replaceAll(namespaceString, "");
						Proposal.Builder proposalBuilder = new Proposal.Builder().withDisplayText(displayText)
								.withText(text).withPriority(priority);
						for (Map.Entry<Predicate<NamespaceElement>, String> iconEntry : icons.entrySet()) {
							if (iconEntry.getKey().test(elementToAdd)) {
								proposalBuilder.withImage(iconEntry.getValue());
							}
						}
						result.add(proposalBuilder.build());
					}
				}
				if (elementToAdd instanceof Namespace) {
					elementsToAdd.addAll(((Namespace) elementToAdd).getElements());
				}
				i++;
			}
		}
		return result;
	}

}
