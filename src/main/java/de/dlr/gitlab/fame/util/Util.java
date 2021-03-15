package de.dlr.gitlab.fame.util;

import java.util.ArrayList;
import java.util.List;
import org.apache.log4j.Logger;

/**
 * Collection of static methods
 * 
 * @author Christoph Schimeczek
 */
public final class Util {
	/**
	 * Returns a RuntimeException with given error message and logs a fatal error with given logger
	 * 
	 * @return {@link RuntimeException} with given error message
	 */
	public static RuntimeException logFatalException(Logger logger, String errorMessage) throws RuntimeException {
		logger.fatal(errorMessage);
		return new RuntimeException(errorMessage);
	}

	/**
	 * Returns a RuntimeException with given error message and logs a fatal error with given logger
	 * 
	 * @return {@link RuntimeException} with given error message
	 */
	public static RuntimeException logFatalException(Logger logger, Enum<?> errorEnum) {
		return logFatalException(logger, errorEnum.toString());
	}
	
	
	/**
	 * Returns the given List if it is not null; otherwise a new and empty List of that type is returned
	 * 
	 * @return non-null List
	 */
	public static <T> List<T> returnOrCreate(List<T> givenList) {
		if (givenList == null) {
			return new ArrayList<T>();
		} else {
			return givenList;
		}
	}
}