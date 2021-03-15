package de.dlr.gitlab.fame.agent.exception;

/** Indicates that no field of this name has been specified at the Agent parameters */
public class FieldNotFoundException extends LoggedException {
	private static final long serialVersionUID = 1L;

	public FieldNotFoundException(String message) {
		super(message);
	}
}
