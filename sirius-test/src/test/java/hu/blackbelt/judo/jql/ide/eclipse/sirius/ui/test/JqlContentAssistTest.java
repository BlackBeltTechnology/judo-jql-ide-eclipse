package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.test;

import com.google.inject.Inject;
import com.google.inject.Provider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.testsupport.SiriusContentAssistTestSupport;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.testsupport.SiriusContentAssistTestSupport.InteractiveDialog;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.util.builder.ActorTypeBuilder;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.ModelBuilder;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.PackageBuilder;
import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.util.builder.DataMemberBuilder;
import hu.blackbelt.judo.meta.esm.structure.util.builder.EntityTypeBuilder;
import hu.blackbelt.judo.meta.esm.structure.util.builder.GeneralizationBuilder;
import hu.blackbelt.judo.meta.esm.structure.util.builder.TransferObjectTypeBuilder;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
import hu.blackbelt.judo.meta.esm.type.util.builder.*;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.jface.text.contentassist.ICompletionProposal;
import org.eclipse.xtext.resource.IResourceFactory;
import org.eclipse.xtext.resource.XtextResource;
import org.eclipse.xtext.resource.XtextResourceSet;
import org.eclipse.xtext.testing.InjectWith;
import org.eclipse.xtext.testing.extensions.InjectionExtension;
import org.eclipse.xtext.ui.testing.AbstractContentAssistTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;

@ExtendWith(InjectionExtension.class)
@InjectWith(JqlSiriusUiInjectorProvider.class)
@TestInstance(Lifecycle.PER_CLASS)
public class JqlContentAssistTest extends AbstractContentAssistTest {

    @Inject
    private IResourceFactory resourceFactory;

    private SiriusContentAssistTestSupport helper;

    /*
     * We need to replace the default resource factory with the one provided by
     * the Sirius specific injector, so we need to inject resourceFactory and resourceSetProvider here.
     * Otherwise the existing implementations would just use the default parser etc. coming from the judo-meta-jcl module.
     * This way we can make it use the ide-eclipse modules overrides.
     */
    @Inject
    protected Provider<XtextResourceSet> resourceSetProvider;

    private DataFeature currentElement;

    private Model testModel() {
        BooleanType booleanType = BooleanTypeBuilder.create().withName("Boolean").build();
        StringType stringType = StringTypeBuilder.create().withName("String").build();
        TimestampType timestampType = TimestampTypeBuilder.create().withName("Timestamp").build();
        EnumerationType countryType = EnumerationTypeBuilder.create()
            .withName("Country")
            .withMembers(EnumerationMemberBuilder.create().withName("HU").withOrdinal(1).build(),
                    EnumerationMemberBuilder.create().withName("RO").withOrdinal(3).build())
            .build();
        Package types = PackageBuilder.create().withName("types")
                .withElements(booleanType, stringType, countryType, timestampType).build();
        EntityType e1 = EntityTypeBuilder.create().withName("E1")
            .withAttributes(
                    DataMemberBuilder.create().withName("boolean1").withDataType(booleanType).build(),
                    DataMemberBuilder.create().withName("country").withDataType(countryType).build()
                    ).build();
        EntityType e2 = EntityTypeBuilder.create().withName("E2")
                .withAttributes(DataMemberBuilder.create().withName("boolean2").withDataType(booleanType).build()).build();
        EntityType e1Child = EntityTypeBuilder.create().withName("Child")
                .withGeneralizations(GeneralizationBuilder.create().withTarget(e1)).build();

        EntityType principalEntity = EntityTypeBuilder.create().withName("PrincipalEntity").build();
        TransferObjectType principalTo = TransferObjectTypeBuilder.create().withName("MTO1").withMappedEntity(principalEntity).build();
        ActorType actor =  ActorTypeBuilder.create().withName("Actor").withPrincipal(principalTo).build();

        Package package1 = PackageBuilder.create().withName("package1").withElements(
                PackageBuilder.create().withName("package1_a").withElements(e1, e2, e1Child, principalEntity, principalTo, actor).build()).build();
        Package package2 = PackageBuilder.create().withName("package2").build();

        Model model = ModelBuilder.create().withName("demo").withElements(types, package1, package2).build();
        return model;
    }

    @BeforeEach
    public void createModel() {
        helper = new SiriusContentAssistTestSupport(testModel());
        NamedElement entityType = helper.getModel().getElementByName("demo::package1::package1_a::E1");
        currentElement = ((EntityType)entityType).getAttributes().stream().filter(it -> it.getName().equals("boolean1")).findAny().get();
    }

    @Test
    @EnabledIfSystemProperty(named="interactive", matches="true")
    public void interactive() {
        InteractiveDialog dialog = new InteractiveDialog(completionListSupplier);
        dialog.open();
    }

    BiFunction<String, Integer, List<ICompletionProposal>> completionListSupplier = new BiFunction<String, Integer, List<ICompletionProposal>>() {

        @Override
        public List<ICompletionProposal> apply(String text, Integer cursorPosition) {
            ICompletionProposal[] computeCompletionProposals;
            try {
                computeCompletionProposals = newBuilder().append(text).computeCompletionProposals(cursorPosition);
                return Arrays.asList(computeCompletionProposals);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    };


    @Test public void namespace() throws Exception {
        newBuilder().assertProposal("self");
        newBuilder().assertProposal("demo");
        newBuilder().append("de").assertProposal("demo");
        newBuilder().append("demo::").assertProposal("package1");
        newBuilder().append("demo::package1::").assertProposal("package1_a");

    }

    @Test public void attribute() throws Exception {
        newBuilder().append("demo::package1::package1_a::E1!any().").assertProposal("boolean1");
        newBuilder().append("demo::package1::package1_a::Child!any().").assertText("boolean1","country");
    }

    @Override public XtextResource getResourceFor(InputStream stream) {
        XtextResourceSet set = resourceSetProvider.get();
        super.initializeTypeProvider(set);
        Resource result = resourceFactory.createResource(URI.createURI("Test.jql"));
        try {
            result.load(stream, null);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        set.getResources().add(result);
        XtextResource resource = (XtextResource) result;
        Resource modelResource = resource.getResourceSet().createResource(URI.createURI("model_synthetic"));
        modelResource.getContents().add(helper.getModel());
        set.getResources().add(modelResource);
        set.getResources().add(ResourceHelper.createCurrentElementPathResource(helper.getModel(), currentElement, resourceFactory));
        return resource;
    }


}
