package de.dlr.gitlab.fame.agent.input;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import de.dlr.gitlab.fame.agent.Agent;

/**
 * Specify details for an {@link Agent}'s {@link Input} field entry 
 *
 * @author Christoph Schimeczek
 */
@Target(FIELD)
@Retention(RUNTIME)
public @interface Detail {
	public enum DataType {
		INTEGER, DOUBLE, ENUM, TIME_SERIES, DOUBLE_LIST
	}

	DataType type();
	boolean mandatory() default true;
	String associatedEnum() default "";
}