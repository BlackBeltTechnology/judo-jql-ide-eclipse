package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.test

import com.google.inject.Inject
import com.google.inject.Provider
import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper
import hu.blackbelt.judo.meta.esm.namespace.Model
import hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders
import java.io.InputStream
import org.eclipse.emf.common.util.URI
import org.eclipse.emf.ecore.EObject
import org.eclipse.xtext.resource.IResourceFactory
import org.eclipse.xtext.resource.XtextResource
import org.eclipse.xtext.resource.XtextResourceSet
import org.eclipse.xtext.testing.InjectWith
import org.eclipse.xtext.testing.extensions.InjectionExtension
import org.eclipse.xtext.ui.testing.AbstractContentAssistTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.^extension.ExtendWith

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.*
import hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement
import hu.blackbelt.judo.meta.esm.namespace.util.builder.PackageBuilder
import org.junit.jupiter.api.BeforeAll
import hu.blackbelt.judo.meta.esm.namespace.util.builder.ModelBuilder
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.TestInstance.Lifecycle
import org.junit.jupiter.api.BeforeEach
import hu.blackbelt.judo.meta.esm.structure.util.builder.EntityTypeBuilder
import hu.blackbelt.judo.meta.esm.structure.util.builder.DataMemberBuilder
import hu.blackbelt.judo.meta.esm.type.util.builder.BooleanTypeBuilder
import hu.blackbelt.judo.meta.esm.type.Primitive
import org.junit.jupiter.api.Disabled
import org.eclipse.swt.widgets.Display
import org.eclipse.swt.widgets.MessageBox
import org.eclipse.swt.SWT
import org.eclipse.ui.PlatformUI
import org.junit.jupiter.api.condition.EnabledIfSystemProperty
import org.eclipse.jface.dialogs.Dialog
import org.eclipse.swt.widgets.Shell
import org.eclipse.swt.widgets.Composite
import org.eclipse.swt.widgets.Button
import org.eclipse.swt.layout.GridData
import org.eclipse.swt.events.SelectionAdapter
import org.eclipse.swt.events.SelectionEvent
import org.eclipse.swt.widgets.Text
import org.eclipse.swt.layout.GridLayout
import org.eclipse.swt.graphics.Point
import org.eclipse.jface.viewers.ListViewer
import org.eclipse.jface.viewers.IContentProvider
import org.eclipse.jface.viewers.IStructuredContentProvider
import org.eclipse.swt.events.ModifyListener
import org.eclipse.swt.events.ModifyEvent
import java.lang.reflect.Array
import org.eclipse.xtext.ui.editor.contentassist.ConfigurableCompletionProposal
import java.util.ArrayList
import org.eclipse.jface.text.contentassist.ICompletionProposal
import org.eclipse.swt.custom.StyledText
import org.eclipse.swt.custom.CaretListener
import org.eclipse.swt.custom.CaretEvent
import org.eclipse.swt.events.KeyListener
import org.eclipse.swt.events.KeyEvent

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

    private Model model;
    private EObject currentElement;

    @BeforeEach
    def void createModel() {
        model = ModelBuilder.create.withName("demo").build
        val package1 = PackageBuilder.create.withName("package1").build
        val package2 = PackageBuilder.create.withName("package2").build
        val package1_a = PackageBuilder.create.withName("package1_a").build
        PackageBuilder.use(package1).withElements(package1_a).build
        ModelBuilder.use(model).withElements(#[package1, package2]).build
        val booleanType = BooleanTypeBuilder.create.withName("boolean").build
        val boolean1 = DataMemberBuilder.create.withName("boolean1").withDataType(booleanType).build
        val boolean2 = DataMemberBuilder.create.withName("boolean2").withDataType(booleanType).build
        val e1 = EntityTypeBuilder.create.withName("E1").withAttributes(boolean1).build
        val e12 = EntityTypeBuilder.create.withName("E12").withAttributes(boolean2).build
        PackageBuilder.use(package1_a).withElements(#[e1, e12]).build
        currentElement = boolean1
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
                        if (textArea.text.length != 0 && textArea.text.length - proposal.replaceContextLength - 1 > 0) {
                            replacedString = textArea.getText(0, textArea.text.length - proposal.replaceContextLength - 1)
                        }
                        val proposalStringBuilder = new StringBuilder()
                        proposalStringBuilder.append(proposal.replacementString)
                        proposalStringBuilder.insert(proposal.cursorPosition, "|");
                        var result = proposal.displayString + " -> " + replacedString + "[" + proposalStringBuilder.toString + "]"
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
}
