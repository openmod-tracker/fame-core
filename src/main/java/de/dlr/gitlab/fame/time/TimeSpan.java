package de.dlr.gitlab.fame.time;

import java.util.Objects;
import org.apache.log4j.Logger;
import de.dlr.gitlab.fame.time.Constants.Interval;
import de.dlr.gitlab.fame.util.Util;

/**
 * Immutable representation of a duration of simulation time
 * 
 * @author Christoph Schimeczek
 */
public class TimeSpan {
	public static final String ERR_NOT_POSITIVE = "TimeSpans can only be 0 or positive.";
	
	private static Logger logger = Logger.getLogger(TimeSpan.class);
	protected final long steps;

	/** creates {@link TimeSpan} based on specified number of simulation steps */
	public TimeSpan(long steps) {
		ensureNotNegative(steps);
		this.steps = steps;
	}

	/** creates {@link TimeSpan} based on specified simulation time {@link Interval} */
	public TimeSpan(long amount, Interval period) {
		ensureNotNegative(amount);
		this.steps = amount * Constants.calcPeriodInSteps(period);
	}

	/**
	 * @throws IllegalArgumentException
	 *           if the specified time span is not positive
	 */
	private void ensureNotNegative(long timeStep) {
		if (timeStep < 0) {
			Util.logAndThrowFatal(logger, new IllegalArgumentException(ERR_NOT_POSITIVE));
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
	
	@Override
	public boolean equals(Object obj) {
		if (obj instanceof TimeSpan) {
			final TimeSpan other = (TimeSpan) obj;
			return this.steps == other.steps;
		}
		return false;
	}
	
	@Override
	public int hashCode() {
		return Objects.hash(steps);
	}
}