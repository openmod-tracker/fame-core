package de.dlr.gitlab.fame.util;

/** Collection of static utility methods
 * 
 * @author Christoph Schimeczek */
public final class Util {
	public static final String NO_INSTANCE = "Do not instantiate class: ";

	private Util() {
		throw new IllegalStateException(NO_INSTANCE + getClass().getCanonicalName());
	}

	/** Throws a RuntimeException with the given message in case the given Object is null
	 * 
	 * @param object to be tested
	 * @param message of the thrown Exception if test failed
	 * @throws RuntimeException if the given object is null */
	public static void ensureNotNull(Object object, String message) {
		if (object == null) {
			throw new RuntimeException(message);
		}
	}
}