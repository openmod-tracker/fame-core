package de.dlr.gitlab.fame.agent.input;

/**
 * Additional specifications for input {@link ParameterTree}s
 *
 * @author Achraf El Ghazi, Christoph Schimeczek
 */
public final class Detail {
	static final String EX_ENUM_FORBIDDEN = "Use other constructor to define 'Detail' for 'DataType.ENUM'.";
	static final String EX_ENUM_WRONG_VALUE = " is not an allowed value of corresponding enum: ";
	static final String EX_NOT_NULL = "Parameter must not be null.";

	public static final Detail DOUBLE = new Detail(DataType.DOUBLE, true);
	public static final Detail TIMESERIES = new Detail(DataType.TIMESERIES, true);
	public static final Detail INTEGER = new Detail(DataType.INTEGER, true);
	public static final Detail STRING = new Detail(DataType.STRING, true);

	public static final Detail DOUBLE_OPTIONAL = new Detail(DataType.DOUBLE, false);
	public static final Detail TIMESERIES_OPTIONAL = new Detail(DataType.TIMESERIES, false);
	public static final Detail INTEGER_OPTIONAL = new Detail(DataType.INTEGER, false);
	public static final Detail STRING_OPTIONAL = new Detail(DataType.STRING, false);

	/** Supported input data types */
	public enum DataType {
		DOUBLE, INTEGER, STRING, TIMESERIES, ENUM, DOUBLE_LIST
	}

	private DataType dataType;
	private boolean mandatory = true;
	private String defaultValue = "";
	private EnumWrapper<?> enumWrapper;
	private String comment = "";

	/** Creates a {@link Detail} of given {@link DataType}, without default value or comments */
	Detail(DataType dataType, boolean mandatory) {
		this.dataType = dataType;
		this.mandatory = mandatory;
	}

	/** sets {@link #enumWrapper} to specified value */
	void setEnum(EnumWrapper<?> enumWrapper) {
		this.enumWrapper = enumWrapper;
	}

	/** sets {@link #defaultValue} to given value */
	void setDefaultValue(String defaultValue) {
		this.defaultValue = defaultValue;
	}

	/** sets {@link #comment} to given value */
	void setComment(String comment) {
		this.comment = comment;
	}

	/** @return value for {@link #dataType} */
	DataType getDataType() {
		return dataType;
	}

	/** @return value for {@link #mandatory} */
	boolean isMandatory() {
		return mandatory;
	}

	/**
	 * Returns {@link Enum} matching the given name from the associated Enum class
	 * 
	 * @param enumName
	 *          name of the enum instance to return
	 * @return {@link Enum} matching the given name from the associated Enum class
	 */
	Enum<?> getEnumFromString(String enumName) {
		return enumWrapper.getEnum(enumName);
	}

	/** @return value for {@link #comment}, possible empty */
	String getComment() {
		return comment;
	}

	/** @return value for {@link #defaultValue}, possible empty */
	String getDefaultValue() {
		return defaultValue;
	}

	@Override
	public boolean equals(Object o) {
		if (o == null) {
			return false;
		} else if (o == this) {
			return true;
		} else if (o.getClass() != Detail.class) {
			return false;
		}
		Detail other = (Detail) o;
		return dataType.equals(other.dataType) && (mandatory == other.mandatory) && matchingEnumType(other.enumWrapper);
	}

	/** @return true if given EnumWrapper matches the one of this Detail, false otherwise */
	private boolean matchingEnumType(EnumWrapper<?> otherWrapper) {
		if (enumWrapper == null && otherWrapper == null) {
			return true;
		} else if (enumWrapper != null) {
			return enumWrapper.equals(otherWrapper);
		}
		return false;
	}

	/**
	 * Creates a new {@link DetailBuilder} setting the given {@link DataType} to be used for this {@link Detail};<br />
	 * Note that {@link DataType#ENUM} is not allowed here, call {@link #set(Class)} instead to create an {@link DataType#ENUM}
	 * 
	 * @param dataType
	 *          {@link DataType} for the parameter this Detail is applied to
	 * @return a new DetailBuilder
	 */
	public static DetailBuilder set(DataType dataType) {
		return new DetailBuilder(dataType);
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
	public static <T extends Enum<T>> DetailBuilder set(Class<T> enumType) {
		return new DetailBuilder(enumType);
	}
}
