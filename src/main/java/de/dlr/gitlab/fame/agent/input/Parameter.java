package de.dlr.gitlab.fame.agent.input;

import java.util.Collections;
import java.util.List;
import de.dlr.gitlab.fame.agent.input.Make.Type;

public final class Parameter extends TreeElement {
	static final String NOT_AN_ENUM = "Cannot evaluate String since DataType is not ENUM but ";
	static final String VALUE_NOT_ALLOWED = "Cannot match given String to any allowed value of defined ENUM. String was: ";

	private boolean isOptional;
	private String defaultValue;
	private String comment;
	private Enum<?>[] allowedValues;
	private Type dataType;

	boolean isOptional() {
		return isOptional;
	}

	void setOptional(boolean isOptional) {
		this.isOptional = isOptional;
	}

	String getDefaultValue() {
		return defaultValue;
	}

	void setDefaultValue(String defaultValue) {
		this.defaultValue = defaultValue;
	}

	String getComment() {
		return comment;
	}

	void setComment(String comment) {
		this.comment = comment;
	}

	Enum<?>[] getAllowedValues() {
		return allowedValues;
	}

	void setAllowedValues(Enum<?>[] allowedValues) {
		this.allowedValues = allowedValues;
	}

	Type getDataType() {
		return dataType;
	}

	void setDataType(Type dataType) {
		this.dataType = dataType;
	}

	@Override
	Parameter deepCopy() {
		Parameter copy = new Parameter();
		super.setAttributes(copy);
		copy.setOptional(isOptional);
		copy.setDefaultValue(defaultValue);
		copy.setComment(comment);
		copy.setDataType(dataType);
		copy.setAllowedValues(allowedValues);
		return copy;
	}

	/** @return Enum entry from specified {@link #allowedValues} matching given name
	 * @throws IllegalArgumentException if dataType is not {@link Type#ENUM} or if given name matches not allowed value */
	Enum<?> getEnumFromString(String enumName) {
		if (dataType == Type.ENUM) {
			for (Enum<?> allowedValue : allowedValues) {
				if (allowedValue.toString().equals(enumName)) {
					return allowedValue;
				}
			}
			throw new IllegalArgumentException(VALUE_NOT_ALLOWED + enumName);
		} else {
			throw new IllegalArgumentException(NOT_AN_ENUM + dataType);
		}
	}

	@Override
	protected List<TreeElement> getInnerElements() {
		return Collections.emptyList();
	}

	@Override
	boolean isPropagatedMandatory() {
		return !isOptional;
	}
}
