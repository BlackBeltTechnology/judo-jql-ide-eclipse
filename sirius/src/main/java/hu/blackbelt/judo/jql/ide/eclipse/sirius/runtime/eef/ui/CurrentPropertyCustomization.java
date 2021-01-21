package hu.blackbelt.judo.jql.ide.eclipse.sirius.runtime.eef.ui;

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
