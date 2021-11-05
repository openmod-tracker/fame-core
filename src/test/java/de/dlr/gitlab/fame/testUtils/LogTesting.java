package de.dlr.gitlab.fame.testUtils;

import java.util.HashMap;

/** Tools to test Logging
 * 
 * @author Christoph Schimeczek */
public class LogTesting {
	private static final HashMap<Class<?>, LogChecker> CAPTORS = new HashMap<>();

	/** Prepare a LogCaptor that watches the Logging activities for the given class. If the already LogCaptor exists, it is cleared,
	 * thus contains no logs after this method is called.
	 * 
	 * @param clas for which the logging shall be watched or cleared */
	public static LogChecker prepareLogCheckerForClass(Class<?> clas) {
		if (CAPTORS.containsKey(clas)) {
			CAPTORS.get(clas).clear();
		} else {
			CAPTORS.put(clas, new LogChecker(clas));
		}
		return CAPTORS.get(clas);
	}
}
