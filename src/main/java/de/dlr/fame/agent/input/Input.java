package de.dlr.fame.agent.input;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.CLASS;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/** 
 * Use to annotate input fields of agents 
 * 
 * @author Christoph Schimeczek
 */
@Retention(CLASS)
@Target(TYPE)
public @interface Input {}