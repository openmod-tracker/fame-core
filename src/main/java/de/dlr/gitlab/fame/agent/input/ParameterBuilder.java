package de.dlr.gitlab.fame.agent.input;

import de.dlr.gitlab.fame.agent.input.Param.Type;
import de.dlr.gitlab.fame.util.Util;

public final class ParameterBuilder extends ElementBuilder {
	static final String ENUM_REQUIRED = "It is required to call setEnum() since DataType.ENUM is selected for Parameter: ";
	static final String DATA_TYPE_NEEDED = "DataType must be defined but was null.";

	private String name;
	private boolean isList = false;
	private boolean isOptional = false;
	private String defaultValue;
	private String comment;
	private Type dataType;
	private Enum<?>[] valueList;

	ParameterBuilder setName(String name) {
		GroupBuilder.ensureNotNullOrEmpty(name);
		this.name = name;
		return this;
	}

	@Override
	String getName() {
		return name;
	}

	ParameterBuilder setType(Type dataType) {
		Util.ensureNotNull(dataType, DATA_TYPE_NEEDED);
		this.dataType = dataType;
		return this;
	}

	/** Sets this Parameter to be treated as List: Thus any number of values can be assigned to this Parameter<br />
	 * if only one value shall be assigned - simply do not call this method
	 * 
	 * @return the ParameterBuilder of which this method was call from */
	public ParameterBuilder list() {
		isList = true;
		return this;
	}

	/** Sets this Parameter to be optional. If so it needs not to be specified during configuration.<br />
	 * If this Parameter shall be mandatory, simply do not call this method.
	 * 
	 * @return the ParameterBuilder of which this method was call from */
	public ParameterBuilder optional() {
		isOptional = true;
		return this;
	}

	/** Sets this Parameter to provide a default value for configuration in e.g. FAME-Io.<br />
	 * The given String is not type-checked.<br />
	 * No default is provided if this method is not called or if given String is null or empty.
	 * 
	 * @param defaultValue String to be used as default during configuration
	 * @return the ParameterBuilder of which this method was call from */
	public ParameterBuilder def(String defaultValue) {
		this.defaultValue = defaultValue;
		return this;
	}

	/** Sets this Parameter to provide a help text for configuration e.g. in FAME-Gui.<br />
	 * No help text is provided if this method is not called or if given String is null or empty.
	 * 
	 * @param helpText to be shown during configuration
	 * @return the ParameterBuilder of which this method was call from */
	public ParameterBuilder help(String helpText) {
		comment = helpText;
		return this;
	}

	/** <b>Must</b> be called if this Parameter is of type {@link Type#ENUM} - Must <b>not</b> be called otherwise.<br />
	 * Defines which Enum values are valid for this parameter.<br />
	 * This also restricts the options during configuration with FAME-Io or FAME-Gui.
	 * 
	 * @param <T> any Enum can be used
	 * @param type the class of the Enum to be used for this Parameter
	 * @return the ParameterBuilder of which this method was call from */
	public <T extends Enum<T>> ParameterBuilder setEnum(Class<T> type) {
		valueList = type.getEnumConstants();
		return this;
	}

	@Override
	protected Parameter build() {
		Parameter parameter = new Parameter();
		parameter.setName(name);
		parameter.setIsList(isList);
		parameter.setOptional(isOptional);
		parameter.setDefaultValue(defaultValue);
		parameter.setComment(comment);
		parameter.setDataType(dataType);
		if (dataType == Type.ENUM && valueList == null) {
			throw new RuntimeException(ENUM_REQUIRED + parameter.getAddress());
		}
		parameter.setAllowedValues(valueList);
		return parameter;
	}
}
