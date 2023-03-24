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

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.StreamSupport;

import org.eclipse.eef.EEFControlDescription;
import org.eclipse.eef.EEFCustomWidgetDescription;
import org.eclipse.eef.core.api.EditingContextAdapter;
import org.eclipse.eef.ide.ui.api.widgets.IEEFLifecycleManager;
import org.eclipse.eef.ide.ui.api.widgets.IEEFLifecycleManagerProvider;
import org.eclipse.sirius.common.interpreter.api.IInterpreter;
import org.eclipse.sirius.common.interpreter.api.IVariableManager;

public class JqlSiriusEefLifecycleManagerProvider implements IEEFLifecycleManagerProvider {

    @Override
    public boolean canHandle(EEFControlDescription controlDescription) {
        return controlDescription instanceof EEFCustomWidgetDescription
                && controlDescription.getIdentifier() != null
                && isExpressionIdentifier(controlDescription.getIdentifier());
    }

    public static boolean isExpressionIdentifier(String identifier) {
        return Arrays.stream(ExpressionFieldType.values()).anyMatch(type -> identifier.toLowerCase().endsWith(type.getId().toLowerCase()));
    }

    @Override
    public IEEFLifecycleManager getLifecycleManager(EEFControlDescription controlDescription,
            IVariableManager variableManager, IInterpreter interpreter, EditingContextAdapter editingContextAdapter) {
        EEFCustomWidgetDescription description = (EEFCustomWidgetDescription) controlDescription;
        return new JqlSiriusEefLifecycleManager(description, variableManager, interpreter, editingContextAdapter);
    }

}
