package de.dlr.gitlab.fame.util;

import org.apache.log4j.Level;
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
	 * Throws the given (caught) exception and logs its message at the specified logging level
	 * 
	 * @param <T>
	 *          Type of the exception
	 * @param logger
	 *          logger to append the exception's message to
	 * @param level
	 *          the logging level of logged event
	 * @param exception
	 *          the new Exception (including any specified exception message to be logged)
	 * @throws T
	 *           the (given) exception that is thrown after logging
	 */
	public static <T extends Exception> void logAndThrow(Logger logger, Level level, T exception) throws T {
		logger.log(level, exception.getMessage());
		throw exception;
	}

	/**
	 * Throws the given uncaught Exception and logs its message at logging level {@link Level#FATAL}
	 * 
	 * @param <T>
	 *          Type of the exception
	 * @param logger
	 *          logger to append the exception's message to
	 * @param exception
	 *          the new Exception (including any specified exception message to be logged)
	 */
	public static <T extends RuntimeException> void logAndThrowFatal(Logger logger, T exception) {
		logger.fatal(exception.getMessage());
		throw exception;
	}
}