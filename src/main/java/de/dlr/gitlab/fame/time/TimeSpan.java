package de.dlr.gitlab.fame.time;

import org.apache.log4j.Logger;
import de.dlr.gitlab.fame.time.Constants.Period;

/**
 * Represents a period of simulation time
 * 
 * @author Christoph Schimeczek
 */
public class TimeSpan {
	private static Logger logger = Logger.getLogger(TimeSpan.class);
	protected final long steps;

	/** creates {@link TimeSpan} based on specified number of simulation steps */
	public TimeSpan(long steps) {
		ensureNotNegative(steps);
		this.steps = steps;
	}

	/** creates {@link TimeSpan} based on specified simulation time {@link Period} */
	public TimeSpan(long amount, Period period) {
		ensureNotNegative(amount);
		this.steps = amount * Constants.calcPeriodInSteps(period);
	}

	/**
	 * @throws IllegalArgumentException
	 *           if the specified time span is not positive
	 */
	private void ensureNotNegative(long timeStep) {
		if (timeStep < 0) {
			logger.fatal("TimeSpans can only be 0 or positive.");
			throw new IllegalArgumentException("TimeSpans can only be 0 or positive.");
		}
	}

	/**
	 * Returns the number of simulations steps equivalent to this {@link TimeSpan}
	 * 
	 * @return number of simulations steps equivalent to this {@link TimeSpan}
	 */
	public long getSteps() {
		return steps;
	}

	/**
	 * Returns new {@link TimeSpan} equal to the sum of the given TimeSpans
	 * 
	 * @return new {@link TimeSpan} equal to the sum of the given TimeSpans
	 */
	public static TimeSpan combine(TimeSpan... spans) {
		long newSteps = 0;
		for (TimeSpan span : spans) {
			newSteps += span.steps;
		}
		return new TimeSpan(newSteps);
	}
}