package de.dlr.gitlab.fame.time;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import org.apache.log4j.Logger;
import org.junit.Test;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;

public class TimeOfDayTest {

	@Test
	public void testConstructor() {
		TimeOfDay timeOfDay = new TimeOfDay(13, 43, 59);
		assertEquals((long) (13 * 3600 + 43 * 60 + 59), timeOfDay.getSteps());
	}

	@Test
	public void testConstructorLastSecond() {
		TimeOfDay timeOfDay = new TimeOfDay(23, 59, 59);
		assertEquals((long) (23 * 3600 + 59 * 60 + 59), timeOfDay.getSteps());
	}

	@Test
	public void testConstructorTooLarge() {
		try {
			new TimeOfDay(24, 0, 0);
			fail("Exception expected");
		} catch (IllegalArgumentException e) {
			assertEquals("Time of day can only be between 00:00:00h and 23:59:59h", e.getMessage());
		}
	}

	@Test
	public void testConstructorNegativeHourWarn() {
		TimeOfDay dummy = new TimeOfDay(0, 0, 0);
		Logger mockLogger = mock(Logger.class);
		AccessPrivates.setPrivateField("logger", dummy, mockLogger);
		new TimeOfDay(-1, 61, 1);
		verify(mockLogger).warn("Negative values for hour, minute or second are strongly discouraged.");
	}

	@Test
	public void testConstructorNegativeMinuteWarn() {
		TimeOfDay dummy = new TimeOfDay(0, 0, 0);
		Logger mockLogger = mock(Logger.class);
		AccessPrivates.setPrivateField("logger", dummy, mockLogger);
		new TimeOfDay(1, -59, 1);
		verify(mockLogger).warn("Negative values for hour, minute or second are strongly discouraged.");
	}

	@Test
	public void testConstructorNegativeSecondWarn() {
		TimeOfDay dummy = new TimeOfDay(0, 0, 0);
		Logger mockLogger = mock(Logger.class);
		AccessPrivates.setPrivateField("logger", dummy, mockLogger);
		new TimeOfDay(1, 59, -1);
		verify(mockLogger).warn("Negative values for hour, minute or second are strongly discouraged.");
	}

	@Test
	public void testConstructorTooLargeSecondWarn() {
		TimeOfDay dummy = new TimeOfDay(0, 0, 0);
		Logger mockLogger = mock(Logger.class);
		AccessPrivates.setPrivateField("logger", dummy, mockLogger);
		new TimeOfDay(1, 59, 61);
		verify(mockLogger)
				.warn("Inconsistency warning: hours should be less than 24, minutes less than 60 and seconds less than 60.");
	}

	@Test
	public void testConstructorTooLargeMinuteWarn() {
		TimeOfDay dummy = new TimeOfDay(0, 0, 0);
		Logger mockLogger = mock(Logger.class);
		AccessPrivates.setPrivateField("logger", dummy, mockLogger);
		new TimeOfDay(1, 60, 59);
		verify(mockLogger)
				.warn("Inconsistency warning: hours should be less than 24, minutes less than 60 and seconds less than 60.");
	}

	@Test
	public void testConstructorTooLargeHourWarn() {
		TimeOfDay dummy = new TimeOfDay(0, 0, 0);
		Logger mockLogger = mock(Logger.class);
		AccessPrivates.setPrivateField("logger", dummy, mockLogger);
		new TimeOfDay(24, -5, 0);
		verify(mockLogger)
				.warn("Inconsistency warning: hours should be less than 24, minutes less than 60 and seconds less than 60.");
	}

	@Test
	public void testToString() {
		TimeOfDay timeOfDay = new TimeOfDay(13, 02, 17);
		assertEquals("13:02:17h", timeOfDay.toString());
	}

	@Test
	public void testCalcHourOfDay() {
		long time = 4 * Constants.STEPS_PER_HOUR;
		assertEquals(4, TimeOfDay.calcHourOfDay(time));
		time = 2 * Constants.STEPS_PER_HOUR + 3 * Constants.STEPS_PER_DAY;
		assertEquals(2, TimeOfDay.calcHourOfDay(time));
		time = 23 * Constants.STEPS_PER_HOUR + 3 * Constants.STEPS_PER_WEEK;
		assertEquals(23, TimeOfDay.calcHourOfDay(time));
		time = 23 * Constants.STEPS_PER_HOUR + 59 * Constants.STEPS_PER_MINUTE + 59 * Constants.STEPS_PER_SECOND + 5 * Constants.STEPS_PER_DAY;
		assertEquals(23, TimeOfDay.calcHourOfDay(time));
	}
}