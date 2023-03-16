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

public enum ExpressionFieldType {

    GETTER("getterExpression"), SETTER("setterExpression"), FILTER("filterExpression"),
    DEFAULT("defaultExpression"),
    RANGE("rangeExpression", null, null, -1), ISACTIVE("isActiveExpression", "Boolean", null, null);

    private final String id;
    private final String type;
    private final Integer lower;
    private final Integer upper;

    ExpressionFieldType(String id) {
        this(id, null, null, null);
    }

    ExpressionFieldType(String id, String type, Integer lower, Integer upper) {
        this.id = id;
        this.type = type;
        this.lower = lower;
        this.upper = upper;
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public Integer getLower() {
        return lower;
    }

    public Integer getUpper() {
        return upper;
    }

    public static ExpressionFieldType getById(String id) {
        return Arrays.stream(values()).filter(t -> id.toLowerCase().endsWith(t.id.toLowerCase())).findAny().orElse(null);
    }

}
