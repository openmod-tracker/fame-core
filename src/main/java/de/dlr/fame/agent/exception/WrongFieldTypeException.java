package de.dlr.fame.agent.exception;

/** Indicates that the field of this name has another data type */
public class WrongFieldTypeException extends LoggedException {
	private static final long serialVersionUID = 1L;

	public WrongFieldTypeException(String message) {
		super(message);
	}
}