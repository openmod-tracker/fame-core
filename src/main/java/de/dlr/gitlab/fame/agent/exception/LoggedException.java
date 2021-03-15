package de.dlr.gitlab.fame.agent.exception;

import org.apache.log4j.Logger;

/** 
 * Super class of logged exceptions
 * 
 * @author Christoph Schimeczek
 */
public abstract class LoggedException extends Exception {
	private static final long serialVersionUID = 1L;
	private static Logger logger = Logger.getLogger(LoggedException.class);
	
	public LoggedException(String message) {
		super(message);
		logger.error(message);
	}
}