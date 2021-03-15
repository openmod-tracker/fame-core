package de.dlr.gitlab.fame.time;

import org.apache.log4j.Logger;

/**
 * Represents a time of day, i.e. a certain point of time repeated every day, i.e. a time span one has to wait for
 * starting at mid-night until that time of day is reached
 * 
 * @author Christoph Schimeczek
 */
public class TimeOfDay extends TimeSpan {
	private static Logger logger = Logger.getLogger(TimeOfDay.class);
	/** Last second of each day */
	public static final TimeOfDay END_OF_DAY = new TimeOfDay(23, 59, 59);
	
	/** Creates a {@link TimeOfDay} based on given time in hours, minutes and seconds */
	public TimeOfDay(int hour, int minute, int second) {
		super(hour * Constants.STEPS_PER_HOUR + minute * Constants.STEPS_PER_MINUTE + second * Constants.STEPS_PER_SECOND);
		if (steps >= Constants.STEPS_PER_DAY) {
			logger.fatal("Time of day can only be between 00:00:00h and 23:59:59h");
			throw new IllegalArgumentException("Time of day can only be between 00:00:00h and 23:59:59h");
		}
		if (hour < 0 || minute < 0 || second < 0) {
			logger.warn("Negative values for hour, minute or second are strongly discouraged.");
		}
		if (hour >= 24 || minute >= 60 || second >= 60) {
			logger.warn("Inconsistency warning: hours should be less than 24, minutes less than 60 and seconds less than 60.");
		}
	}
	
	/** Returns the hour of day for the given simulation time step */
	public static int calcHourOfDay(long timeStep) {
		long stepsOfToday = timeStep % Constants.STEPS_PER_DAY;
		return (int) (stepsOfToday / Constants.STEPS_PER_HOUR);
	}
		

	public String toString() {
		long hours = steps / Constants.STEPS_PER_HOUR;
		long remainder = steps - hours * Constants.STEPS_PER_HOUR;
		long minutes = remainder / Constants.SECONDS_PER_MINUTE;
		long seconds = remainder - minutes * Constants.SECONDS_PER_MINUTE;
		return String.format("%02d:%02d:%02dh", hours, minutes, seconds);
	}
}