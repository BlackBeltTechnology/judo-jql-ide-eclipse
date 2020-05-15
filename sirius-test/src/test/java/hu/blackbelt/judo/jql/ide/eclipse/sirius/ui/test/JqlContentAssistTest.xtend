package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.test

import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParseException
import com.google.inject.Inject
import com.google.inject.Provider
import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper
import hu.blackbelt.judo.meta.esm.namespace.Model
import hu.blackbelt.judo.meta.esm.namespace.util.builder.ModelBuilder
import hu.blackbelt.judo.meta.esm.namespace.util.builder.PackageBuilder
import hu.blackbelt.judo.meta.esm.structure.EntityType
import hu.blackbelt.judo.meta.esm.structure.util.builder.DataMemberBuilder
import hu.blackbelt.judo.meta.esm.structure.util.builder.EntityTypeBuilder
import hu.blackbelt.judo.meta.esm.type.Primitive
import hu.blackbelt.judo.meta.esm.type.util.builder.BooleanTypeBuilder
import java.io.InputStream
import java.lang.reflect.Type
import java.util.ArrayList
import java.util.HashMap
import java.util.Map
import org.eclipse.emf.common.util.URI
import org.eclipse.emf.ecore.EObject
import org.eclipse.jface.dialogs.Dialog
import org.eclipse.jface.text.contentassist.ICompletionProposal
import org.eclipse.jface.viewers.IStructuredContentProvider
import org.eclipse.jface.viewers.ListViewer
import org.eclipse.swt.SWT
import org.eclipse.swt.custom.StyledText
import org.eclipse.swt.events.KeyEvent
import org.eclipse.swt.events.KeyListener
import org.eclipse.swt.graphics.Point
import org.eclipse.swt.layout.GridData
import org.eclipse.swt.layout.GridLayout
import org.eclipse.swt.widgets.Composite
import org.eclipse.ui.PlatformUI
import org.eclipse.xtext.resource.IResourceFactory
import org.eclipse.xtext.resource.XtextResource
import org.eclipse.xtext.resource.XtextResourceSet
import org.eclipse.xtext.testing.InjectWith
import org.eclipse.xtext.testing.extensions.InjectionExtension
import org.eclipse.xtext.ui.editor.contentassist.ConfigurableCompletionProposal
import org.eclipse.xtext.ui.testing.AbstractContentAssistTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.TestInstance.Lifecycle
import org.junit.jupiter.api.condition.EnabledIfSystemProperty
import org.junit.jupiter.api.^extension.ExtendWith

/**
 * Eclipse plugin test for completion. 
 */
@ExtendWith(InjectionExtension)
@InjectWith(JqlSiriusUiInjectorProvider)
@TestInstance(Lifecycle.PER_CLASS)
class JqlContentAssistTest extends AbstractContentAssistTest {

    /*
     * We need to replace the default resource factory with the one provided by
     * the Sirius specific injector, so we need to inject resourceFactory and resourceSetProvider here.
     * Otherwise the existing implementations would just use the default parser etc. coming from the judo-meta-jcl module.
     * This way we can make it use the judo-jcl-ide-eclipse overrides.
     */
    @Inject
    Provider<XtextResourceSet> resourceSetProvider;

    @Inject
    IResourceFactory resourceFactory;

    Model model;
    EObject currentElement;

    Map<String, Primitive> dataTypes = new HashMap<String, Primitive>()

    val testModel = '''
        {
            "type Boolean": { name: "boolean" },
            "package package1": {
                "package package1_a": {
                    "entity E1": {
                        "member boolean1": { type: "boolean" }
                    },
                    "entity E2" : {
                        "member boolean2": { type: "boolean" }
                    }
                }
            },
            "package package2": {
            }
        }
    '''

    @BeforeEach
    def void createModel() {
        model = createModelFromJson(testModel);
        var entityType = model.getElementByName("demo::package1::package1_a::E1")
        currentElement = (entityType as EntityType).attributes.findFirst[it | it.name.equals("boolean1")]
    }

    @Test def void namespace() {
        newBuilder.assertProposal("self")
        newBuilder.assertProposal("demo")
        newBuilder.append("de").assertText("demo")
        newBuilder.append("demo::").assertText("package1", "package2")
        newBuilder.append("demo::package1::").assertText("package1_a")
    }

    @Test def void attribute() {
        newBuilder.append("demo::package1::package1_a::E1.").assertText("boolean1")
    }

    @Test
    @EnabledIfSystemProperty(named="interactive", matches="true")
    def void interactive() {
        val dialog = new InteractiveDialog(this)
        dialog.open();
    }

    override getResourceFor(InputStream stream) {
        val set = resourceSetProvider.get();
        super.initializeTypeProvider(set);
        val result = resourceFactory.createResource(URI.createURI("Test.jql"))
        result.load(stream, null)
        set.resources.add(result)
        var resource = result as XtextResource
        var modelResource = resource.resourceSet.createResource(URI.createURI("model_synthetic"))
        modelResource.contents.add(model)
        set.resources.add(modelResource)
        set.resources.add(ResourceHelper.createCurrentElementPathResource(model, currentElement, resourceFactory))
        return resource
    }

    static class InteractiveDialog extends Dialog {

        JqlContentAssistTest test

        new(JqlContentAssistTest test) {
            super(PlatformUI.getWorkbench().getActiveWorkbenchWindow().getShell())
            this.test = test
        }

        override createDialogArea(Composite parent) {
            val area = super.createDialogArea(parent) as Composite
            val container = new Composite(area, SWT.NONE);
            container.setLayout(new GridLayout(1, false));
            container.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 1, 1))
            val textArea = new StyledText(container, SWT.MULTI.bitwiseOr(SWT.BORDER))
            textArea.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 1, 1))
            val listViewer = new ListViewer(container);
            listViewer.control.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 1, 1))
            val contentProvider = new IStructuredContentProvider() {

                override getElements(Object inputElement) {
                    val proposals = inputElement as ICompletionProposal[]
                    val results = new ArrayList<String>()
                    for (ICompletionProposal p : proposals) {
                        val proposal = p as ConfigurableCompletionProposal
                        var replacedString = "";
                        val empty = textArea.text.length == 0
                        || proposal.replacementLength == 0
                        if (!empty) {
                            replacedString = textArea.getText(proposal.replacementOffset,
                                proposal.replacementOffset + proposal.replacementLength-1)
                        }
                        val proposalStringBuilder = new StringBuilder()
                        proposalStringBuilder.append(proposal.replacementString)
                        proposalStringBuilder.insert(proposal.cursorPosition, "|");
                        var result = proposal.displayString + " -> " + replacedString + "[" +
                            proposalStringBuilder.toString + "]"
                        results.add(result)
                    }
                    return results.toArray
                }

            }

            listViewer.contentProvider = contentProvider

            val runnable = new Runnable() {
                override run() {
                    listViewer.setInput(test.getCompletionList(textArea.text, textArea.caretOffset))
                }
            }

            textArea.addKeyListener(
                new KeyListener() {

                    override keyReleased(KeyEvent e) {
                        if (e.keyCode == 32 && e.stateMask.bitwiseAnd(SWT.CONTROL) != 0) {
                            runnable.run()
                        }
                    }

                    override keyPressed(KeyEvent e) {
                    }

                }
            )

            listViewer.setInput(test.getCompletionList("", 0))
            return container;
        }

        override protected isResizable() {
            true
        }

        override protected getInitialSize() {
            return new Point(400, 600);
        }

    }

    def getCompletionList(String text, int cursorPosition) {
        newBuilder.append(text).computeCompletionProposals(cursorPosition)
    }
    
        val modelDeserializer = new JsonDeserializer<Model>() {

        override deserialize(JsonElement json, Type type,
            JsonDeserializationContext context) throws JsonParseException {
            val model = ModelBuilder.create().withName("demo").build
            val s = json.asJsonObject
            s.keySet.forEach [
                if (it.startsWith("type")) {
                    if (it.endsWith("Boolean")) {
                        var builder = context.deserialize(s.getAsJsonObject(it),
                            typeof(BooleanTypeBuilder)) as BooleanTypeBuilder
                        var newType = builder.build
                        dataTypes.put(newType.name, newType)
                        ModelBuilder.use(model).withElements(newType).build
                    }
                } else if (it.startsWith("package")) {
                    var builder = context.deserialize(s.getAsJsonObject(it), typeof(PackageBuilder)) as PackageBuilder
                    builder.withName(it.replaceAll("package ", ""))
                    ModelBuilder.use(model).withElements(builder.build).build
                }
            ]
            return ModelBuilder.use(model).build
        }

    }

    val booleanTypeDeserializer = new JsonDeserializer<BooleanTypeBuilder> {

        override deserialize(JsonElement json, Type arg1, JsonDeserializationContext arg2) throws JsonParseException {
            return BooleanTypeBuilder.create.withName((json as JsonObject).get("name").asString)
        }
    }

    val packageDeserializer = new JsonDeserializer<PackageBuilder> {

        override deserialize(JsonElement json, Type type,
            JsonDeserializationContext context) throws JsonParseException {
            val newPackage = PackageBuilder.create().build()
            (json as JsonObject).keySet.forEach [
                if (it.startsWith("package")) {
                    var packageBuilder = context.deserialize((json as JsonObject).getAsJsonObject(it),
                        typeof(PackageBuilder)) as PackageBuilder
                    packageBuilder.withName(it.replaceAll("package ", ""))
                    PackageBuilder.use(newPackage).withElements(packageBuilder.build).build
                } else if (it.startsWith("entity")) {
                    var entityBuilder = context.deserialize((json as JsonObject).getAsJsonObject(it),
                        typeof(EntityTypeBuilder)) as EntityTypeBuilder
                    entityBuilder.withName(it.replaceAll("entity ", ""))
                    PackageBuilder.use(newPackage).withElements(entityBuilder.build).build
                }
            ]
            return PackageBuilder.use(newPackage)
        }
    }

    val entityDeserializer = new JsonDeserializer<EntityTypeBuilder> {

        override deserialize(JsonElement json, Type type,
            JsonDeserializationContext context) throws JsonParseException {
            val newEntity = EntityTypeBuilder.create().build()
            (json as JsonObject).keySet.forEach [
                if (it.startsWith("member")) {
                    var memberBuilder = context.deserialize((json as JsonObject).getAsJsonObject(it),
                        typeof(DataMemberBuilder)) as DataMemberBuilder
                    memberBuilder.withName(it.replaceAll("member ", ""))
                    EntityTypeBuilder.use(newEntity).withAttributes(memberBuilder.build).build
                }
            ]
            return EntityTypeBuilder.use(newEntity)
        }
    }

    val dataMemberDeserializer = new JsonDeserializer<DataMemberBuilder> {

        override deserialize(JsonElement json, Type type,
            JsonDeserializationContext context) throws JsonParseException {
            val jsonObject = json as JsonObject
            return DataMemberBuilder.create.withDataType(dataTypes.get(jsonObject.get("type").asString))
        }
    }

    def Model createModelFromJson(String json) {
        val gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeAdapter(typeof(Model), modelDeserializer)
        gsonBuilder.registerTypeAdapter(typeof(BooleanTypeBuilder), booleanTypeDeserializer)
        gsonBuilder.registerTypeAdapter(typeof(PackageBuilder), packageDeserializer)
        gsonBuilder.registerTypeAdapter(typeof(EntityTypeBuilder), entityDeserializer)
        gsonBuilder.registerTypeAdapter(typeof(DataMemberBuilder), dataMemberDeserializer)
        val gson = gsonBuilder.create
        var result = gson.fromJson(testModel, Model)        
        return result

    }

    
}
