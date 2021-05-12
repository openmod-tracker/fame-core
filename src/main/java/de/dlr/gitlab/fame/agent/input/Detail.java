package de.dlr.gitlab.fame.agent.input;

/** Additional specifications for input {@link ParameterTree}s
 *
 * @author Achraf El Ghazi, Christoph Schimeczek */
public final class Detail {
	static final String EX_ENUM_FORBIDDEN = "Use other constructor to define 'Detail' for 'DataType.ENUM'.";
	static final String EX_ENUM_WRONG_VALUE = " is not an allowed value of corresponding enum: ";
	static final String EX_NOT_NULL = "Parameter must not be null.";

	public static final Detail DOUBLE = new Detail(DataType.DOUBLE);
	public static final Detail TIMESERIES = new Detail(DataType.TIMESERIES);
	public static final Detail INTEGER = new Detail(DataType.INTEGER);
	public static final Detail STRING = new Detail(DataType.STRING);

	public static final Detail DOUBLE_OPTIONAL = new Detail(DataType.DOUBLE, false);
	public static final Detail TIMESERIES_OPTIONAL = new Detail(DataType.TIMESERIES, false);
	public static final Detail INTEGER_OPTIONAL = new Detail(DataType.INTEGER, false);
	public static final Detail STRING_OPTIONAL = new Detail(DataType.STRING, false);

	/** Supported input data types */
	public enum DataType {
		DOUBLE, INTEGER, STRING, TIMESERIES, ENUM, DOUBLE_LIST
	}

	/** Helper class to store Enum type information */
	private class EnumWrapper<T extends Enum<T>> {
		Class<T> clas;

		public EnumWrapper(Class<T> clas) {
			this.clas = clas;
		}

		public T getEnum(String enumName) {
			ensureNotNull(enumName);
			try {
				return Enum.valueOf(clas, enumName);
			} catch (IllegalArgumentException e) {
				throw new IllegalArgumentException(EX_ENUM_WRONG_VALUE, e);
			}
		}

		@Override
		public boolean equals(Object o) {
			if (this == o) {
				return true;
			}
			if (o == null) {
				return false;
			}
			if (this.getClass() != o.getClass()) {
				return false;
			}
			EnumWrapper<?> otherEnum = (EnumWrapper<?>) o;
			return this.clas.equals(otherEnum.clas);
		}
	}

	private DataType dataType;
	private boolean mandatory = true;
	private EnumWrapper<?> enumWrapper;

	/** Creates a {@link Detail} of given {@link DataType}, mandatory by default; <br>
	 * <b>Do not use this to specify {@link DataType#ENUM}</b> - use {@link #Detail(Class)} instead
	 * 
	 * @param dataType
	 *          {@link DataType} of connected {@link ParameterTree} */
	public Detail(DataType dataType) {
		ensureNotNull(dataType);
		this.dataType = dataType;
		ensureNotEnum(dataType);
	}

	private void ensureNotNull(Object obj) {
		if (obj == null) {
			throw new IllegalArgumentException(EX_NOT_NULL);
		}
	}

	/** throws RuntimeException if data type is {@link DataType#ENUM} */
	private void ensureNotEnum(DataType dataType) {
		if (dataType == DataType.ENUM) {
			throw new RuntimeException(EX_ENUM_FORBIDDEN);
		}
	}

	/** Creates a {@link Detail} of given {@link DataType} with specified value for {@link #mandatory} <br>
	 * <b>Do not use this to specify {@link DataType#ENUM}</b> - use {@link #Detail(Class)} instead
	 * 
	 * @param dataType
	 *          {@link DataType} of connected {@link ParameterTree}
	 * @param mandatory
	 *          whether the connected {@link ParameterTree} must be specified */
	public Detail(DataType dataType, boolean mandatory) {
		ensureNotNull(dataType);
		this.dataType = dataType;
		this.mandatory = mandatory;
		ensureNotEnum(dataType);
	}

	/** Creates a {@link Detail} of type {@link DataType#ENUM} with a value list derived from given {@link Enum}'s class, mandatory by default
	 * 
	 * @param <T>
	 * 
	 * @param enumClass
	 *          used to set the value list for the connected {@link ParameterTree} */
	public <T extends Enum<T>> Detail(Class<T> enumClass) {
		ensureNotNull(enumClass);
		this.dataType = DataType.ENUM;
		this.enumWrapper = new EnumWrapper<T>(enumClass);
	}

	/** Creates a {@link Detail} of type {@link DataType#ENUM} with a value list derived from given {@link Enum}'s class and specified value for
	 * {@link #mandatory}
	 * 
	 * @param enumClass
	 *          sets the value list for the connected {@link ParameterTree}
	 * @param mandatory
	 *          whether the connected {@link ParameterTree} must be specified */
	public <T extends Enum<T>> Detail(Class<T> enumClass, boolean mandatory) {
		ensureNotNull(enumClass);
		this.dataType = DataType.ENUM;
		this.mandatory = mandatory;
		this.enumWrapper = new EnumWrapper<T>(enumClass);
	}

	/** @return value for {@link #dataType} */
	DataType getDataType() {
		return dataType;
	}

	/** @return value for {@link #mandatory} */
	boolean isMandatory() {
		return mandatory;
	}

	/** Returns {@link Enum} matching the given name from the associated Enum class
	 * 
	 * @param enumName
	 *          name of the enum instance to return
	 * @return {@link Enum} matching the given name from the associated Enum class */
	Enum<?> getEnumFromString(String enumName) {
		return enumWrapper.getEnum(enumName);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null) {
			return false;
		}
		if (this.getClass() != o.getClass()) {
			return false;
		}
		Detail otherDetail = (Detail) o;

		boolean matchingEnum = (enumWrapper == null) ? true : enumWrapper.equals(otherDetail.enumWrapper);

		return dataType.equals(otherDetail.dataType) && (mandatory == otherDetail.mandatory) && matchingEnum;
	}
}
