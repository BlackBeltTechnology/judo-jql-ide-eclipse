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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.logging.Logger;

import org.eclipse.eef.EEFCustomWidgetDescription;
import org.eclipse.eef.EEFWidgetStyle;
import org.eclipse.eef.common.ui.api.IEEFFormContainer;
import org.eclipse.eef.core.api.EEFExpressionUtils;
import org.eclipse.eef.core.api.EditingContextAdapter;
import org.eclipse.eef.core.api.controllers.IEEFWidgetController;
import org.eclipse.eef.core.api.utils.EvalFactory;
import org.eclipse.eef.ide.ui.api.widgets.AbstractEEFWidgetLifecycleManager;
import org.eclipse.eef.ide.ui.api.widgets.EEFStyleHelper;
import org.eclipse.eef.ide.ui.api.widgets.EEFStyleHelper.IEEFTextStyleCallback;
import org.eclipse.eef.ide.ui.internal.widgets.EEFStyledTextStyleCallback;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.sirius.common.interpreter.api.IInterpreter;
import org.eclipse.sirius.common.interpreter.api.IVariableManager;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.xtext.ui.editor.model.IXtextModelListener;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.JqlSiriusLanguageInjector;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.runtime.eef.ui.CurrentPropertyCustomization;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.runtime.eef.ui.JqlSiriusWidget;

public class JqlSiriusEefLifecycleManager extends AbstractEEFWidgetLifecycleManager {

    private static final String SET_VALUE = "setValue";
    private final Logger log = Logger.getLogger(JqlSiriusEefLifecycleManager.class.getName());
    private static final int COMMIT_DELAY = 500;

    private EEFCustomWidgetDescription description;
    private JqlSiriusController controller;
    private JqlSiriusWidget widget;
    private CurrentPropertyCustomization currentProperty;
    private Consumer<Object> newValueConsumer;
    private IXtextModelListener modelListener;

    private final ScheduledExecutorService executorService;
    private ScheduledFuture<?> commitFuture;

    public JqlSiriusEefLifecycleManager(EEFCustomWidgetDescription controlDescription, IVariableManager variableManager,
            IInterpreter interpreter, EditingContextAdapter editingContextAdapter) {
        super(variableManager, interpreter, editingContextAdapter);
        this.description = controlDescription;
        this.currentProperty = new CurrentPropertyCustomization((EObject) variableManager.getVariables().get("self"));
        ExpressionFieldType fieldType = ExpressionFieldType.getById(description.getIdentifier());
        if (fieldType == null) {
            log.warning("Unsupported field type: " + description.getIdentifier());
        } else {
            currentProperty.setType(fieldType.getType());
            currentProperty.setLower(fieldType.getLower());
            currentProperty.setUpper(fieldType.getUpper());
        }
        executorService = Executors.newSingleThreadScheduledExecutor();
    }

    @Override
    protected IEEFWidgetController getController() {
        return controller;
    }

    @Override
    protected EEFCustomWidgetDescription getWidgetDescription() {
        return description;
    }

    @Override
    protected void createMainControl(Composite parent, IEEFFormContainer formContainer) {
        widget = new JqlSiriusWidget(currentProperty, parent, new JqlSiriusLanguageInjector().getInjector());
        controller = new JqlSiriusController(description, variableManager, interpreter, editingContextAdapter);
    }

    @Override
    public void refresh() {
        if (!widget.isDirty() || widget.isNew()) {
            controller.refresh();
        }
        setEnabled(super.isEnabled());
    }

    @Override
    public void aboutToBeShown() {
        super.aboutToBeShown();
        newValueConsumer = (newValue) -> {
            widget.setValue((String) newValue);
        };
        controller.onNewValue(newValueConsumer);
        modelListener = (resource) -> {
            if (commitFuture != null) {
                commitFuture.cancel(false);
            }
            commitFuture = executorService.schedule(() -> commit(widget.getText()), COMMIT_DELAY, TimeUnit.MILLISECONDS);
        };
        widget.getDocument().addModelListener(modelListener);
    }

    @Override
    public void aboutToBeHidden() {
        if (widget.isDirty()) {
            if (commitFuture != null) {
                commitFuture.cancel(false);
            }
            commit(widget.getText());
            widget.resetDirty();
        }
        controller.removeValueConsumer();
        newValueConsumer = null;
        super.aboutToBeHidden();
    }

    private void commit(String text) {
        editingContextAdapter.performModelChange(() -> {
            String expressionText = controller.getDescription().getCustomExpressions().stream()
                    .filter(exp -> SET_VALUE.equals(exp.getIdentifier())).findAny()
                    .map(exp -> exp.getCustomExpression()).get();
            Map<String, Object> variables = new LinkedHashMap<>();
            variables.putAll(variableManager.getVariables());
            variables.put(EEFExpressionUtils.EEFText.NEW_VALUE, text);
            EvalFactory.of(this.interpreter, variables).call(expressionText);
        });
    }

    @Override
    protected void setEnabled(boolean isEnabled) {
        widget.getControl().setEnabled(isEnabled);
    }

    @Override
    protected Control getValidationControl() {
        return widget.getControl();
    }

    @Override
    public void dispose() {
        widget.dispose();
        super.dispose();
    }

    @Override
    protected void setLabelFontStyle() {
        super.setLabelFontStyle();
        EEFStyleHelper styleHelper = this.getEEFStyleHelper();
        EEFWidgetStyle style = getWidgetDescription().getStyle();
        IEEFTextStyleCallback callback = new EEFStyledTextStyleCallback(this.label);
        if (style != null) {
            styleHelper.applyTextStyle(style.getLabelFontNameExpression(), style.getLabelFontSizeExpression(),
                    style.getLabelFontStyleExpression(), this.label.getFont(),
                    style.getLabelBackgroundColorExpression(), style.getLabelForegroundColorExpression(), callback);
        }

    }

}
