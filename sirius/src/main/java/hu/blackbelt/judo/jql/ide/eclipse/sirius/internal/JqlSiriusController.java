package hu.blackbelt.judo.jql.ide.eclipse.sirius.internal;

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

import java.util.List;
import java.util.function.Consumer;

import org.eclipse.eef.EEFCustomWidgetDescription;
import org.eclipse.eef.core.api.EditingContextAdapter;
import org.eclipse.eef.core.api.controllers.AbstractEEFCustomWidgetController;
import org.eclipse.eef.core.api.controllers.IValidationRuleResult;
import org.eclipse.sirius.common.interpreter.api.IInterpreter;
import org.eclipse.sirius.common.interpreter.api.IVariableManager;

public class JqlSiriusController extends AbstractEEFCustomWidgetController {

    private static final String VALUE_EXPRESSION_ID = "value";
    private EEFCustomWidgetDescription description;
    private Consumer<Object> newValueConsumer;

    public JqlSiriusController(EEFCustomWidgetDescription description, IVariableManager variableManager,
            IInterpreter interpreter, EditingContextAdapter editingContextAdapter) {
        super(description, variableManager, interpreter, editingContextAdapter);
        this.description = description;
    }

    @Override
    protected EEFCustomWidgetDescription getDescription() {
        return description;
    }

    @Override
    public void refresh() {
        super.refresh();
        description.getCustomExpressions().stream()
            .filter(exp -> VALUE_EXPRESSION_ID.equals(exp.getIdentifier()))
            .findAny()
            .ifPresent(exp -> newEval().call(exp.getCustomExpression(), newValueConsumer));

    }

    public void onNewValue(Consumer<Object> newValueConsumer) {
        this.newValueConsumer = newValueConsumer;
    }

    public void removeValueConsumer() {
        this.newValueConsumer = null;
    }

    @Override
    public void onValidation(Consumer<List<IValidationRuleResult>> consumer) {
        super.onValidation(consumer);
    }

}
