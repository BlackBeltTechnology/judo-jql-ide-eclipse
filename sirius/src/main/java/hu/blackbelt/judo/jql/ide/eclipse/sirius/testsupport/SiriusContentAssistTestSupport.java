package hu.blackbelt.judo.jql.ide.eclipse.sirius.testsupport;

import static java.util.stream.Collectors.toList;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiFunction;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.text.contentassist.ICompletionProposal;
import org.eclipse.jface.text.templates.TemplateProposal;
import org.eclipse.jface.viewers.IStructuredContentProvider;
import org.eclipse.jface.viewers.ListViewer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.StyledText;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.events.KeyListener;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.ui.PlatformUI;
import org.eclipse.xtext.ui.editor.contentassist.ConfigurableCompletionProposal;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.ModelBuilder;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.PackageBuilder;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.operation.Parameter;
import hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilder;
import hu.blackbelt.judo.meta.esm.operation.util.builder.ParameterBuilder;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.util.builder.DataMemberBuilder;
import hu.blackbelt.judo.meta.esm.structure.util.builder.EntityTypeBuilder;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.esm.type.util.builder.BooleanTypeBuilder;
import hu.blackbelt.judo.meta.esm.type.util.builder.StringTypeBuilder;

public class SiriusContentAssistTestSupport {

	private Model model;
	private EObject currentElement;

	public SiriusContentAssistTestSupport(String modelJson) {
		GsonBuilder gsonBuilder = new GsonBuilder();
		gsonBuilder.registerTypeAdapter(Model.class, modelDeserializer);
		gsonBuilder.registerTypeAdapter(BooleanTypeBuilder.class, booleanTypeDeserializer);
		gsonBuilder.registerTypeAdapter(PackageBuilder.class, packageDeserializer);
		gsonBuilder.registerTypeAdapter(EntityTypeBuilder.class, entityDeserializer);
		gsonBuilder.registerTypeAdapter(DataMemberBuilder.class, dataMemberDeserializer);
		gsonBuilder.registerTypeAdapter(OperationBuilder.class, operationDeserializer);
		Gson gson = gsonBuilder.create();
		model = gson.fromJson(modelJson, Model.class);
	}
	
	public SiriusContentAssistTestSupport(Model model) {
		this.model = model;
	}

	public Model getModel() {
		return model;
	}

	public EObject getCurrentElement() {
		return currentElement;
	}

	public void setCurrentElement(EObject currentElement) {
		this.currentElement = currentElement;
	}

	public static class InteractiveDialog extends Dialog {

		private BiFunction<String, Integer, List<ICompletionProposal>> completionListSupplier;

		public InteractiveDialog(BiFunction<String, Integer, List<ICompletionProposal>> completionListSupplier) {
			super(PlatformUI.getWorkbench().getActiveWorkbenchWindow().getShell());
			this.completionListSupplier = completionListSupplier;
		}

		@Override
		protected Control createDialogArea(Composite parent) {
			Composite area = (Composite) super.createDialogArea(parent);
			Composite container = new Composite(area, SWT.NONE);
			container.setLayout(new GridLayout(1, false));
			container.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 1, 1));
			StyledText textArea = new StyledText(container, SWT.MULTI | SWT.BORDER);
			textArea.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 1, 1));
			ListViewer listViewer = new ListViewer(container);
			listViewer.getControl().setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 1, 1));
			IStructuredContentProvider contentProvider = new IStructuredContentProvider() {

				public Object[] getElements(Object inputElement) {
					List<ICompletionProposal> proposals = (List<ICompletionProposal>) inputElement;
					List<String> results = new ArrayList<>();
					for (ICompletionProposal p : proposals) {
						if (p instanceof ConfigurableCompletionProposal) {
							ConfigurableCompletionProposal proposal = (ConfigurableCompletionProposal) p;
							String replacedString = "";
							boolean empty = textArea.getText().length() == 0 || proposal.getReplacementLength() == 0;
							if (!empty) {
								replacedString = textArea.getText(proposal.getReplacementOffset(),
										proposal.getReplacementOffset() + proposal.getReplacementLength() - 1);
							}
							StringBuilder proposalStringBuilder = new StringBuilder();
							proposalStringBuilder.append(proposal.getReplacementString());
							proposalStringBuilder.insert(proposal.getCursorPosition(), "|");
							String result = proposal.getDisplayString() + " -> " + replacedString + "["
									+ proposalStringBuilder.toString() + "]";
							results.add(result);
						} else if (p instanceof TemplateProposal) {
							TemplateProposal templateProposal = (TemplateProposal) p;
							results.add(templateProposal.getDisplayString());
						}
					}
					return results.toArray();
				}

			};

			listViewer.setContentProvider(contentProvider);

			Runnable runnable = () -> listViewer
					.setInput(completionListSupplier.apply(textArea.getText(), textArea.getCaretOffset()));

			textArea.addKeyListener(new KeyListener() {

				public void keyReleased(KeyEvent e) {
					if (e.keyCode == 32 && (e.stateMask | SWT.CONTROL) != 0) {
						runnable.run();
					}
				}

				public void keyPressed(KeyEvent e) {
				};

			});

			listViewer.setInput(completionListSupplier.apply("", 0));
			return container;
		}

		@Override
		protected boolean isResizable() {
			return true;
		}

		@Override
		protected Point getInitialSize() {
			return new Point(400, 600);
		}

	}

	JsonDeserializer<Model> modelDeserializer = new JsonDeserializer<Model>() {

		@Override
		public Model deserialize(JsonElement json, Type type, JsonDeserializationContext context)
				throws JsonParseException {
			Model model = ModelBuilder.create().withName("demo").build();
			JsonObject s = json.getAsJsonObject();
			s.entrySet().stream().forEach(it -> {
				if (it.getKey().startsWith("type")) {
					Primitive newType = createType(context, s, it.getKey());
					ModelBuilder.use(model).withElements(newType).build();
				} else if (it.getKey().startsWith("package")) {
					PackageBuilder builder = context.deserialize(s.getAsJsonObject(it.getKey()), PackageBuilder.class);
					builder.withName(it.getKey().replaceAll("package ", ""));
					ModelBuilder.use(model).withElements(builder.build()).build();
				}
			});
			return ModelBuilder.use(model).build();
		}

	};
	
	private Primitive createType(JsonDeserializationContext context, JsonObject s, String typeDeclaration) {
		Primitive newType = null;
		if (typeDeclaration.endsWith("Boolean")) {
			BooleanTypeBuilder builder = context.deserialize(s.getAsJsonObject(typeDeclaration),
					BooleanTypeBuilder.class);
			newType = builder.build();
		}
		if (typeDeclaration.endsWith("String")) {
			StringTypeBuilder builder = context.deserialize(s.getAsJsonObject(typeDeclaration),
					StringTypeBuilder.class);
			newType = builder.build();
		}		
		dataTypes.put(newType.getName(), newType);
		return newType;
	}

	JsonDeserializer<BooleanTypeBuilder> booleanTypeDeserializer = new JsonDeserializer<BooleanTypeBuilder>() {

		@Override
		public BooleanTypeBuilder deserialize(JsonElement json, Type arg1, JsonDeserializationContext arg2)
				throws JsonParseException {
			return BooleanTypeBuilder.create().withName(json.getAsJsonObject().get("name").getAsString());
		}
	};

	JsonDeserializer<PackageBuilder> packageDeserializer = new JsonDeserializer<PackageBuilder>() {

		@Override
		public PackageBuilder deserialize(JsonElement json, Type type, JsonDeserializationContext context)
				throws JsonParseException {
			hu.blackbelt.judo.meta.esm.namespace.Package newPackage = PackageBuilder.create().build();
			((JsonObject) json).entrySet().stream().forEach(it -> {
				if (it.getKey().startsWith("type")) {
					Primitive newType = createType(context, (JsonObject)json, it.getKey());
					PackageBuilder.use(newPackage).withElements(newType).build();
				} else if (it.getKey().startsWith("package")) {
					PackageBuilder packageBuilder = context
							.deserialize(((JsonObject) json).getAsJsonObject(it.getKey()), PackageBuilder.class);
					packageBuilder.withName(it.getKey().replaceAll("package ", ""));
					PackageBuilder.use(newPackage).withElements(packageBuilder.build()).build();
				} else if (it.getKey().startsWith("entity")) {
					EntityTypeBuilder entityBuilder = context
							.deserialize(((JsonObject) json).getAsJsonObject(it.getKey()), EntityTypeBuilder.class);
					entityBuilder.withName(it.getKey().replaceAll("entity ", ""));
					EntityType entityType = entityBuilder.build();
					PackageBuilder.use(newPackage).withElements(entityType).build();
					entityTypes.put(entityType.getName(), entityType);
					
				}
			});
			return PackageBuilder.use(newPackage);
		}
	};

	JsonDeserializer<EntityTypeBuilder> entityDeserializer = new JsonDeserializer<EntityTypeBuilder>() {

		@Override
		public EntityTypeBuilder deserialize(JsonElement json, Type type, JsonDeserializationContext context)
				throws JsonParseException {
			EntityType newEntity = EntityTypeBuilder.create().build();
			((JsonObject) json).entrySet().stream().forEach(it -> {
				if (it.getKey().startsWith("member")) {
					DataMemberBuilder memberBuilder = context
							.deserialize(((JsonObject) json).getAsJsonObject(it.getKey()), DataMemberBuilder.class);
					memberBuilder.withName(it.getKey().replaceAll("member ", ""));
					EntityTypeBuilder.use(newEntity).withAttributes(memberBuilder.build()).build();
				} else if (it.getKey().startsWith("operation")) {
					OperationBuilder operationBuilder = context.deserialize(((JsonObject) json).getAsJsonObject(it.getKey()), OperationBuilder.class);
					operationBuilder.withName(it.getKey().replaceAll("operation ", ""));
					EntityTypeBuilder.use(newEntity).withOperations(operationBuilder.build()).build();
				}
			});
			return EntityTypeBuilder.use(newEntity);
		}
	};

	JsonDeserializer<DataMemberBuilder> dataMemberDeserializer = new JsonDeserializer<DataMemberBuilder>() {
		public DataMemberBuilder deserialize(JsonElement json, Type type, JsonDeserializationContext context)
				throws JsonParseException {
			JsonObject jsonObject = (JsonObject) json;
			return DataMemberBuilder.create().withDataType(dataTypes.get(jsonObject.get("type").getAsString()));
		}
	};

	JsonDeserializer<OperationBuilder> operationDeserializer = new JsonDeserializer<OperationBuilder>() {
		public OperationBuilder deserialize(JsonElement json, Type type, JsonDeserializationContext context)
				throws JsonParseException {
			Operation newOperation = OperationBuilder.create().build();
			JsonObject jsonObject = (JsonObject) json;
			JsonElement jsonElement = jsonObject.get("type");
			if (jsonElement != null) {
				String typeName = jsonElement.getAsString();
				Parameter outputParameter = ParameterBuilder.create().withLower(0).withUpper(1).withName("output").withTarget(entityTypes.get(typeName)).build();
				newOperation = OperationBuilder.use(newOperation).withOutput(outputParameter).build();
			}
			return OperationBuilder.use(newOperation).withOperationType(OperationType.INSTANCE).withBody(jsonObject.get("body").getAsString());
		}
	};

	private Map<String, Primitive> dataTypes = new HashMap<String, Primitive>();
	private Map<String, EntityType> entityTypes = new HashMap<String, EntityType>();

}
