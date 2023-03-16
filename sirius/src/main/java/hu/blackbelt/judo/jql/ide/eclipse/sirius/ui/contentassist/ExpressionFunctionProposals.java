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

import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.expression.*;

import java.util.Arrays;
import java.util.List;

public class ExpressionFunctionProposals extends AbstractFunctionProposals {

    public ExpressionFunctionProposals(ExpressionProposalProviderContext context) {
        addProposal("LENGTH", "length()", "length()", StringExpression.class, "Returns the length of the string in characters",
                "Numeric");
        addProposal("FIRST", "first(|)", "first(<i>n</i>)", StringExpression.class,
                "Returns the first <i>n</i> characters of the original string, or the original string if its size is less than <i>n</i>.",
                "String");
        addProposal("LAST", "last(|)", "last(<i>n</i>)", StringExpression.class,
                "Returns the first <i>n</i> characters of the original string, or the original string if its size is less than <i>n</i>.",
                "String");
        addProposal("POSITION", "position(|)", "position(<i>substring</i>)", StringExpression.class,
                "Returns the position of the first occurrence of a substring in the original string, or 0 if the original string does not contain the substring. Position of the first character is 1.",
                "Numeric");
        addProposal("LOWERCASE", "lowerCase()", "lowerCase()", StringExpression.class,
                "Returns the original string with all alphabetic characters in lowercase.", "String");
        addProposal("UPPERCASE", "upperCase()", "upperCase()", StringExpression.class,
                "Returns the original string with all alphabetic characters in uppercase.", "String");
        addProposal("MATCHES", "matches(|)", "matches(<i>pattern</i>)", StringExpression.class,
                "Returns <i>true</i> if the string matches a given regular expression pattern, <b>false</b> otherwise.",
                "Boolean");
        addProposal("LIKE", "like(|)", "like(<i>pattern</i>)", StringExpression.class,
                "Returns <i>true</i> if the string matches a given pattern (according to SQL LIKE syntax), <b>false</b> otherwise.",
                "Boolean");
        addProposal("REPLACE", "replace(|)", "replace(<i>substring</i>, <i>replacement</i>)", StringExpression.class,
                "Returns a string where all substrings of the original string are replaced with a string.", "String");
        addProposal("TRIM", "trim()", "trim()", StringExpression.class,
                "Returns the original string with all leading and trailing whitespace characters removed.", "String");
        addProposal("ASSTRING", "asString()", "asString()", DataExpression.class,
                "Returns primitive value casted to String.", "String");

        addProposal("ROUND", "round()", "round()", NumericExpression.class,
                "Numeric operation that can used only on non-integer numbers and resulting the round integer value.",
                "Numeric");

        addProposal("CONTAINER", "container(|)", "container(<i>type</i>)", ObjectExpression.class,
                "Evaluates to the container of the instance when it is part of a container, which type is <i>type</i>, otherwise <b>undefined</b>.",
                "Object");
        addProposal("KINDOF", "kindof(|)", "kindof(<i>type</i>)", ObjectExpression.class,
                "Evaluates to <b>true</b> if the given instance is or a descendant of <i>type</i>.",
                "Boolean");
        addProposal("TYPEOF", "typeof(|)", "typeof(<i>type</i>)", ObjectExpression.class,
                "Evaluates to <b>true</b> if the given instance is of <i>type</i>.",
                "Boolean");
        addProposal("ASTYPE", "asType(|)", "asType(<i>type</i>)", ObjectExpression.class,
                "Evaluates to the operand if its type is the same as given, otherwise evaluates as <b>undefined</b>",
                "Object");
        addProposal("ISDEFINED", "isDefined()", "isDefined()", ObjectExpression.class,
                "Evaluates to true if the object is not undefined",
                "Boolean");
        addProposal("ISUNDEFINED", "isUndefined()", "isUndefined()", ObjectExpression.class,
                "Evaluates to true if the object is undefined",
                "Boolean");

        addProposal("ANY", "any()", "any()", CollectionExpression.class,
                "Returns an unspecified element from a collection.",
                "Object");

        addProposal("HEAD", "head(|)", "head(<i>variable</i> | <i>selector</i> [ASC|DESC])", CollectionExpression.class,
                "Returns the first element based on the given sorting.",
                "Object");
        addProposal("TAIL", "tail(|)", "tail(<i>variable</i> | <i>selector</i> [ASC|DESC])", CollectionExpression.class,
                "Returns the last element based on the given sorting.",
                "Object");
        addProposal("HEADS", "heads(|)", "heads(<i>variable</i> | <i>selector</i> [ASC|DESC])", CollectionExpression.class,
                "Returns the first elements based on the given sorting.",
                "Collection");
        addProposal("TAILS", "tails(|)", "tails(<i>variable</i> | <i>selector</i> [ASC|DESC])", CollectionExpression.class,
                "Returns the last elements based on the given sorting.",
                "Collection");
        addProposal("LIMIT", "limit(|)", "limit(<i>count</i>, <i>offset</i>)", OrderedCollectionExpression.class,
                "Returns <i>count</i> number of elements from the <i>offset</i>.",
                "Collection");
        addProposal("JOIN", "join()", "join(<i>variable</i> | <i>selector</i>, <i>delimiter</i>)", CollectionExpression.class,
                "Evaluates to a string, where the given selection is concatenated using delimiter e.g. <pre><b>self=>products!join(p | p.productName, ', ')</b></pre>.",
                "String");
        addProposal("COUNT", "count()", "count()", CollectionExpression.class,
                "Evaluates to the number of elements in the collection.",
                "Integer");
        addProposal("SORT", "sort(|)", "sort(<i>variable</i> | <i>selector</i> [ASC|DESC])", CollectionExpression.class,
                "Evaluates to a sorted collection, e.g. <pre><b>self=>products!sort(p | p.unitPrice, p.productName DESC)</b></pre>.",
                "Collection");
        addProposal("ASCOLLECTION", "asCollection(|)", "asCollection(<i>type</i>)", CollectionExpression.class,
                "Evaluates to a collection of the given type, assuming the collection elements instanceof of the given type.",
                "Collection");
        addProposal("FILTER", "filter(|)", "filter(<i>variable</i> | <i>logical expression</i>)", CollectionExpression.class,
                "Returns a collection filtered by the <i>logical expression</i> e.g. <pre><b>self.orderDetails!filter(od | od.price < 10)</b></pre>",
                "Collection");
        addProposal("MIN", "min(|)", "min(<i>variable</i> | <i>selector</i>)", CollectionExpression.class,
                "Returns the smallest number by applying the selector on the collection elements",
                "Numeric");
        addProposal("MAX", "max(|)", "max(<i>variable</i> | <i>selector</i>)", CollectionExpression.class,
                "Returns the largest number by applying the selector on the collection elements",
                "Numeric");
        addProposal("AVG", "avg(|)", "avg(<i>variable</i> | <i>selector</i>)", CollectionExpression.class,
                "Returns average of the numbers by applying the selector on the collection elements",
                "Numeric");
        addProposal("SUM", "sum(|)", "sum(<i>variable</i> | <i>selector</i>)", CollectionExpression.class,
                "Returns sum of the numbers by applying the selector on the collection elements",
                "Numeric");
        addProposal("EMPTY", "empty()", "empty()", CollectionExpression.class,
                "Returns true if the collection is empty",
                "Boolean");

        addProposal("GETVARIABLE", "getVariable(|)", "getVariable('<i>category</i>', '<i>key</i>')", TypeNameExpression.class,
                "Evaluates to an external variable value. Category and key must be constants, e.g. <pre><b>model::types::Timestamp!getVariable('ENVIRONMENT', 'HOME')</b></pre>.",
                "Primitive");
        ;

          addProposal("NOW", "now()", "now()", TypeNameExpression.class,
                    "Evaluates to an external variable value. Category and key must be constants, e.g. <pre><b>model::types::Timestamp!getVariable('ENVIRONMENT', 'HOME')</b></pre>.",
                    "Primitive", expression -> {
                        TypeNameExpression typeNameExpression = (TypeNameExpression) expression;
                        NamespaceElement namespaceElement = context.getExpressionModelAdapter().get(typeNameExpression).get();
                        return context.getExpressionModelAdapter().isPrimitiveType(namespaceElement) &&
                                (context.getExpressionModelAdapter().isTimestamp((Primitive) namespaceElement) ||
                                        context.getExpressionModelAdapter().isTime((Primitive) namespaceElement) ||
                                        context.getExpressionModelAdapter().isDate((Primitive) namespaceElement));
                    });
            ;

    }

    public List<FunctionProposal> getLambdaEnabledProposals() {
        return Arrays.asList(/* JOIN, */ byId("SORT"), byId("FILTER"), byId("MIN"), byId("MAX"), byId("AVG"), byId("SUM"), byId("HEAD"), byId("TAIL"));
    }

}
