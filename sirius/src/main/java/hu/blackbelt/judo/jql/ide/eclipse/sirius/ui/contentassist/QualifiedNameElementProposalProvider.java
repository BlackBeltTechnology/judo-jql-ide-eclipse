package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

/*-
 * #%L
 * Judo :: Jql :: Model :: JQL IDE Sirius Integration
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Namespace;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.expression.TypeName;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildingContext;
import hu.blackbelt.judo.meta.expression.variable.Variable;
import hu.blackbelt.judo.meta.jql.jqldsl.BinaryOperation;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlFunction;
import hu.blackbelt.judo.meta.jql.jqldsl.NavigationExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.QualifiedName;

public class QualifiedNameElementProposalProvider extends AbstractProposalProvider<ExpressionProposalProviderContext> {

    private static final List<Class<? extends NamespaceElement>> DEFAULT_NAMESPACE_ELEMENTS = Arrays.asList(Package.class, EntityType.class, EnumerationType.class, Primitive.class);

    public QualifiedNameElementProposalProvider(EObject model, ExpressionProposalProviderContext context) {
        super(model, context);

    }

    @Override
    public List<Proposal> getProposals() {
        List<Proposal> result = new ArrayList<>();
        JqlExpressionBuildingContext<?> variableResolver = new JqlExpressionBuildingContext<>();
        context.addLambdaVariablesToScope(xtextModel, variableResolver);
        for (Variable variable : variableResolver.getVariables()) {
            String text = variable.getName();
            result.add(new Proposal.Builder().withText(text).withPriority(Proposal.MAX_PRIORITY).build());
        }
        if (xtextModel instanceof QualifiedName) {
            // we are completing a qualified name segment
            QualifiedName qName = (QualifiedName) xtextModel;
            result.addAll(new NamespaceElementProposalCollector(DEFAULT_NAMESPACE_ELEMENTS).getProposals(context, qName));
        } else {
            // we are at the beginning
            result.addAll(startQualifiedName());
        }
        context.popLambdaVariablesFromScope(variableResolver);
        return result;
    }

    private List<Proposal> startQualifiedName() {
        List<Proposal> topLevelElements = new ArrayList<>();
        if (context.getCurrentSelf() != null) {
            topLevelElements.add(new Proposal.Builder().withText("self").withPriority(1000).build());
        }
        topLevelElements.addAll(new NamespaceElementProposalCollector(DEFAULT_NAMESPACE_ELEMENTS).getProposals(context, null));
        topLevelElements.add(new Proposal.Builder().withText(context.getEsmModel().getName()).withPriority(0).build());
        return topLevelElements;
    }

}
