package de.dlr.gitlab.fame.agent.input;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/** 
 * Use to annotate input enums of agents 
 * 
 * @author Christoph Schimeczek
 */
@Retention(RUNTIME)
@Target(TYPE)
public @interface Input {}