package de.dlr.gitlab.fame.util;

import org.apache.log4j.Level;
import org.apache.log4j.Logger;

/**
 * Collection of static utility methods
 * 
 * @author Christoph Schimeczek
 */
public final class Util {
	public static final String NO_INSTANCE = "Do not instantiate class: ";

	private Util() {
		throw new IllegalStateException(NO_INSTANCE + getClass().getCanonicalName());
	}

	/**
	 * Returns a RuntimeException with given error message and logs a fatal error at given logger<br />
	 * <b>Important</b>: Remember to actually throw the returned Exception!
	 *
	 * @return {@link RuntimeException} with given error message
	 */
	public static RuntimeException logFatalException(Logger logger, String errorMessage) {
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

	/**
	 * Throws a new RuntimeException and logs its message at logging level {@link Level#FATAL}
	 * 
	 * @param logger
	 *          logger to append the exception's message to
	 * @param message
	 *          the message to be logged and put on the thrown RuntimeException
	 */
	public static void logAndThrowFatal(Logger logger, String message) {
		logAndThrowFatal(logger, new RuntimeException(message));
	}

	/**
	 * Throws a RuntimeException with the given message in case the given Object is null
	 * 
	 * @param object
	 *          to be tested
	 * @param message
	 *          of the thrown Exception if test failed
	 * @throws RuntimeException
	 *           if the given object is null
	 */
	public static void ensureNotNull(Object object, String message) {
		if (object == null) {
			throw new RuntimeException(message);
		}
	}
}