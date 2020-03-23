package de.dlr.fame.time;

import java.time.ZonedDateTime;

/**
 * Represents a time stamp of internal simulation time
 * 
 * @author Ulrich Frey, Benjamin Fuchs, Christoph Schimeczek
 */
public class TimeStamp implements Comparable<TimeStamp> {
	/** Represents the latest time that can be addressed in the simulation, i.e. July 14th 292,471,210,677 13h54m8s */
	public static final TimeStamp LATEST = new TimeStamp(Long.MAX_VALUE);
	private final long step;

	/** Constructs a {@link TimeStamp} that represents the specified number of simulation steps */
	public TimeStamp(long step) {
		this.step = step;
	}

	/**
	 * Returns the number if simulation steps equivalent to this {@link TimeStamp}
	 * 
	 * @return simulation time step
	 */
	public long getStep() {
		return this.step;
	}

	/**
	 * Return {@link ZonedDateTime} corresponding to the represented <b>real-world</b> time
	 * 
	 * @return
	 *         <ul>
	 *         <li><b>Months</b>: Real-world months have different lengths than "norm months", which are used
	 *         internally</li>
	 *         <li>In <b>leap years</b>: December 31st is missing, since years are always 365 days long</li>
	 *         <li><b>Daylight saving time</b>: Extra hours / missing hours are not accounted for -- days are always 24h
	 *         long</li>
	 *         </ul>
	 */
	private ZonedDateTime getRealTime() {
		long stepInYear = step % Constants.STEPS_PER_YEAR;
		long yearOffset = step / Constants.STEPS_PER_YEAR;
		return Constants.START_IN_REAL_TIME.plusYears(yearOffset).plusSeconds(stepInYear / Constants.STEPS_PER_SECOND);
	}

	/**
	 * Returns formatted <b>real-world</b> time correspondence of this simulation time
	 * 
	 * @return see also {@link #getRealTime()}
	 */
	public String toString() {
		return Constants.DATE_TIME_FORMATTER.format(getRealTime());
	}

	/**
	 * Returns new {@link TimeStamp} shifted towards the future by the given {@link TimeSpan}
	 * 
	 * @return a new {@link TimeStamp} shifted towards the future by the given {@link TimeSpan}; this TimeStamp is not
	 *         modified
	 */
	public TimeStamp laterBy(TimeSpan timeSpan) {
		return new TimeStamp(step + timeSpan.getSteps());
	}

	/**
	 * Returns a new {@link TimeStamp} shifted towards the future by one time unit
	 * 
	 * @return new {@link TimeStamp} shifted towards the future by one time unit
	 */
	public TimeStamp laterByOne() {
		return new TimeStamp(step + 1L);
	}

	/**
	 * Returns a new {@link TimeStamp} shifted towards the past by the given {@link TimeSpan}
	 * 
	 * @return a new {@link TimeStamp} shifted towards the past by the given {@link TimeSpan}; this TimeStamp is not
	 *         modified
	 */
	public TimeStamp earlierBy(TimeSpan timeSpan) {
		return new TimeStamp(step - timeSpan.getSteps());
	}

	/**
	 * Returns a new {@link TimeStamp} shifted towards the past by one time unit
	 * 
	 * @return new {@link TimeStamp} shifted towards the past by one time unit
	 */
	public TimeStamp earlierByOne() {
		return new TimeStamp(step - 1L);
	}

	/**
	 * Returns true if this {@link TimeStamp} represents an earlier time or time equal to the other TimeStamp
	 * 
	 * @return true if this TimeStamp represents an earlier time or time equal to the other TimeStamp
	 */
	public boolean isLessEqualTo(TimeStamp otherTimeStamp) {
		return this.step <= otherTimeStamp.step;
	}

	/**
	 * Returns true if this {@link TimeStamp} represents an earlier time to the other TimeStamp
	 * 
	 * @return true if this TimeStamp represents an earlier time to the other TimeStamp
	 */
	public boolean isLessThan(TimeStamp otherTimeStamp) {
		return this.step < otherTimeStamp.step;
	}

	/**
	 * Returns true if this {@link TimeStamp} represents a later time to the other TimeStamp
	 * 
	 * @return true if this TimeStamp represents a later time to the other TimeStamp
	 */
	public boolean isGreaterThan(TimeStamp otherTimeStamp) {
		return this.step > otherTimeStamp.step;
	}

	/**
	 * Returns true if this {@link TimeStamp} represents an equal or later time to the given TimeStamp
	 * 
	 * @return true if this {@link TimeStamp} represents an equal or later time to the given TimeStamp
	 */
	public boolean isGreaterEqualTo(TimeStamp otherTimeStamp) {
		return this.step >= otherTimeStamp.step;
	}

	@Override
	public int compareTo(TimeStamp other) {
		return Long.compare(this.step, other.step);
	}

	/**
	 * Returns the next {@link TimeStamp} matching the specified {@link TimeOfDay}; if this TimeStamp exactly matches the
	 * specified TimeOfDay, the next day's matching TimeStamp is returned
	 * 
	 * @return next {@link TimeStamp} matching the specified {@link TimeOfDay}
	 */
	public TimeStamp nextTimeOfDay(TimeOfDay timeOfDay) {
		long stepsOfToday = step % Constants.STEPS_PER_DAY;
		long beginningOfToday = step - stepsOfToday;
		long stepsOfDayTime = timeOfDay.getSteps();
		if (stepsOfToday >= stepsOfDayTime) {
			long beginningOfTomorrow = beginningOfToday + Constants.STEPS_PER_DAY;
			return new TimeStamp(beginningOfTomorrow + stepsOfDayTime);
		} else {
			return new TimeStamp(beginningOfToday + stepsOfDayTime);
		}
	}

	/**
	 * Return true if this {@link TimeStamp} represents the same simulation time as the specified one
	 * 
	 * @return true if this {@link TimeStamp} represents the same simulation time as the specified one
	 */
	public boolean matches(TimeStamp other) {
		return step == other.step;
	}
}