package de.dlr.gitlab.fame.agent.input;

import de.dlr.gitlab.fame.agent.input.Detail.DataType;
import de.dlr.gitlab.fame.util.Util;

/**
 * Helps building {@link Detail}
 *
 * @author Christoph Schimeczek
 */
public class DetailBuilder {
	public static final String COMMENT_ALREADY_DEFINED = "Comment has already been defined.";
	public static final String OPTIONAL_ALREADY_DEFINED = "Has already been set to optional.";
	public static final String DATA_TYPE_NULL = "DataType must not be null";
	public static final String ENUM_TYPE_NULL = "Enum class must not be null";
	public static final String ENUM_NOT_OK = "DataType Enum not allowed here - use other Builder.";

	private DataType dataType;
	private Boolean mandatory;
	private String defaultValue;
	private EnumWrapper<?> enumWrapper;
	private String comment;

	/** @return {@link Detail} built from previously set values */
	Detail build() {
		Detail detail = new Detail(dataType, getMandatoryOrTrue());
		detail.setComment(comment);
		detail.setDefaultValue(defaultValue);
		detail.setEnum(enumWrapper);
		return detail;
	}

	/** @return {@link #mandatory} if defined, true otherwise */
	private boolean getMandatoryOrTrue() {
		return mandatory != null ? mandatory : true;
	}

	/**
	 * Creates a new {@link DetailBuilder} setting the given {@link DataType} to be used for this {@link Detail};<br />
	 * Note that {@link DataType#ENUM} cannot be used, call {@link #enumType(Class)} instead
	 * 
	 * @param dataType
	 *          {@link DataType} for the parameter this Detail is applied to
	 * @return a new DetailBuilder
	 */
	DetailBuilder(DataType dataType) {
		Util.ensureNotNull(dataType, DATA_TYPE_NULL);
		ensureNotEnum(dataType);
		this.dataType = dataType;
	}

	/** throws {@link RuntimeException} if given {@link DataType} equals {@link DataType#ENUM} */
	private void ensureNotEnum(DataType dataType) {
		if (dataType == DataType.ENUM) {
			throw new RuntimeException(ENUM_NOT_OK);
		}
	}

	/**
	 * Creates a new {@link DetailBuilder} setting {@link DataType} to {@link DataType#ENUM} and of given enum type
	 * 
	 * @param <T>
	 *          any class extending java.lang.Enum
	 * @param enumType
	 *          class of enum to be associated with this parameter
	 * @return a new DetailBuilder
	 */
	<T extends Enum<T>> DetailBuilder(Class<T> enumType) {
		Util.ensureNotNull(enumType, ENUM_TYPE_NULL);
		dataType = DataType.ENUM;
		enumWrapper = new EnumWrapper<>(enumType);
	}

	/**
	 * Sets this parameter to be optional - to also define an default value string, call {@link #optional(String)} instead <br />
	 * If optional() is not called the associated parameter is assumed to be required.
	 * 
	 * @return the DetailBuilder this method was called from
	 */
	public DetailBuilder optional() {
		ensureNull(mandatory, OPTIONAL_ALREADY_DEFINED);
		mandatory = false;
		defaultValue = "";
		return this;
	}

	/** throws RuntimeException if given Object is <b>not</b> null */
	private void ensureNull(Object object, String message) {
		if (object != null) {
			throw new RuntimeException(message);
		}
	}

	/**
	 * Sets this parameter to be optional with an default value - if no default value shall be provided use {@link #optional()}
	 * <br />
	 * If optional() is not called the associated parameter is assumed to be required.
	 * 
	 * @param defaultValue
	 *          String provided to FAME-Io as default value - not type-checked here!
	 * @return the DetailBuilder this method was called from
	 */
	public DetailBuilder optional(String defaultValue) {
		ensureNull(mandatory, OPTIONAL_ALREADY_DEFINED);
		mandatory = false;
		this.defaultValue = defaultValue;
		return this;
	}

	/**
	 * Assigns a comment to the associated parameter - helping anyone to select the right input for this simulation.
	 * 
	 * @param comment
	 *          String provided to FAME-Io helping users to feed in the correct data sets
	 * @return the DetailBuilder this method was called from
	 */
	public DetailBuilder comment(String comment) {
		ensureNull(comment, COMMENT_ALREADY_DEFINED);
		this.comment = comment;
		return this;
	}
}
