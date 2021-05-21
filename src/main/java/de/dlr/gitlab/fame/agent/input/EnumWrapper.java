package de.dlr.gitlab.fame.agent.input;

import de.dlr.gitlab.fame.util.Util;

/**
 * Helper class to store Enum type information
 * 
 * @author Christoph Schimeczek, Achraf El Ghazi
 */
public class EnumWrapper<T extends Enum<T>> {
	public static final String EX_NOT_NULL = "Parameter must not be null.";
	public static final String EX_ENUM_WRONG_VALUE = " is not an allowed value of enum ";

	private Class<T> clas;

	public EnumWrapper(Class<T> clas) {
		this.clas = clas;
	}

	/** @return Enum whose String matches given name or Exception if this has no Enum entry matching given name */
	public T getEnum(String enumName) {
		Util.ensureNotNull(enumName, EX_NOT_NULL);
		try {
			return Enum.valueOf(clas, enumName);
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException(enumName + EX_ENUM_WRONG_VALUE + clas.getCanonicalName(), e);
		}
	}

	@Override
	public boolean equals(Object o) {
		if (o == null) {
			return false;
		}
		if (this == o) {
			return true;
		}
		if (this.getClass() != o.getClass()) {
			return false;
		}
		EnumWrapper<?> otherEnum = (EnumWrapper<?>) o;
		return this.clas.equals(otherEnum.clas);
	}
}
