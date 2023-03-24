package hu.blackbelt.judo.jql.ide.eclipse.sirius.runtime.eef.ui;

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

import org.eclipse.emf.ecore.EObject;

/**
 * This class stores any supported customization for properties when the
 * validation or completion needs a different context than what is defined in
 * the relation/attribute.
 *
 */
public class CurrentPropertyCustomization {

    private final EObject currentProperty;

    public CurrentPropertyCustomization(EObject currentProperty) {
        this.currentProperty = currentProperty;
    }

    private Integer lower;
    private Integer upper;
    private String type;

    public Integer getLower() {
        return lower;
    }

    public void setLower(Integer lower) {
        this.lower = lower;
    }

    public Integer getUpper() {
        return upper;
    }

    public void setUpper(Integer upper) {
        this.upper = upper;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public EObject getCurrentProperty() {
        return currentProperty;
    }

}
