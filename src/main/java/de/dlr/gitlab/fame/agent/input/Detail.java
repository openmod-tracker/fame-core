package de.dlr.gitlab.fame.agent.input;

/**
 * Additional specifications for input {@link Parameter}s
 *
 * @author Achraf El Ghazi, Christoph Schimeczek
 */
public final class Detail {
	public static final Detail DOUBLE = new Detail(DataType.DOUBLE);
	public static final Detail TIMESERIES = new Detail(DataType.TIMESERIES);
	public static final Detail INTEGER = new Detail(DataType.INTEGER);
	public static final Detail STRING = new Detail(DataType.STRING);

	/** Supported input data types */
	public enum DataType {
		DOUBLE, INTEGER, STRING, TIMESERIES, ENUM
	}

	private DataType dataType;
	private boolean mandatory = true;
	private Class<? extends Enum<?>> associatedEnum;

	/**
	 * Creates a {@link Detail} of given {@link DataType}, mandatory by default
	 * 
	 * @param dataType
	 *          {@link DataType} of connected {@link Parameter}
	 */
	public Detail(DataType dataType) {
		this.dataType = dataType;
	}

	/**
	 * Creates a {@link Detail} of given {@link DataType} with specified value for {@link #mandatory}
	 * 
	 * @param dataType
	 *          {@link DataType} of connected {@link Parameter}
	 * @param mandatory
	 *          whether the connected {@link Parameter} must be specified
	 */
	public Detail(DataType dataType, boolean mandatory) {
		this.dataType = dataType;
		this.mandatory = mandatory;
	}

	/**
	 * Creates a {@link Detail} of type {@link DataType#ENUM}, mandatory by default
	 * 
	 * @param associatedEnum
	 *          used to set the value list for the connected {@link Parameter}
	 */
	public Detail(Class<? extends Enum<?>> associatedEnum) {
		this.dataType = DataType.ENUM;
		this.associatedEnum = associatedEnum;
	}

	/**
	 * Creates a {@link Detail} of type {@link DataType#ENUM} with a value list derived from given {@link Enum} and specified value for
	 * {@link #mandatory}
	 * 
	 * @param associatedEnum
	 *          sets the value list for the connected {@link Parameter}
	 * @param mandatory
	 *          whether the connected {@link Parameter} must be specified
	 */
	public Detail(Class<? extends Enum<?>> associatedEnum, boolean mandatory) {
		this.dataType = DataType.ENUM;
		this.mandatory = mandatory;
		this.associatedEnum = associatedEnum;
	}

	/** @return value for {@link #dataType} */
	public DataType getDataType() {
		return dataType;
	}

	/** @return value for {@link #mandatory} */
	public boolean isMandatory() {
		return mandatory;
	}

	/** @return {@link Class} of associated {@link Enum} */
	public Class<? extends Enum<?>> getAssociatedEnum() {
		return associatedEnum;
	}
}