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

import java.util.function.Predicate;

import hu.blackbelt.judo.meta.expression.Expression;

public class FunctionProposal {

    private String completion;
    private String display;
    private String documentation;
    private String returnType;
    private String id;
    private Class<? extends Expression> expressionType;
    private Predicate<Expression> filter;

    public FunctionProposal(String id, String completion, String display, Class<? extends Expression> expressionType, String documentation, String returnType,
            Predicate<Expression> filter) {
        this.id = id;
        this.completion = completion;
        this.display = display;
        this.expressionType = expressionType;
        this.documentation = documentation;
        this.returnType = returnType;
        this.filter = filter;
    }

    public String getDocumentation() {
        return documentation;
    }

    public String getReturnType() {
        return returnType;
    }

    public String getId() {
        return id;
    }

    public String getHtmlDescription() {
        return String.format(FunctionProposalCollector.FORMAT, display, returnType, documentation);
    }

    public String getCompletion() {
        return completion;
    }

    public String getDisplay() {
        return display;
    }

    public boolean validFor(Expression expression) {
        return expressionType.isInstance(expression) && filter.test(expression);
    }

    public void setFilter(Predicate<Expression> filter) {
        this.filter = filter;
    }

}
