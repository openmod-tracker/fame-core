package de.dlr.fame.time;

import static org.junit.Assert.*;
import org.junit.Test;
import de.dlr.fame.time.Constants.Period;
import de.dlr.fame.time.TimeSpan;
import de.dlr.fame.time.TimeStamp;

public class TimeStampTest {
	TimeStamp simulationBegin = new TimeStamp(0);
	
	@Test
	public void testFirstHour() {
		assertEquals("2000-01-01 00:00:00", simulationBegin.toString());
	}
	
	@Test
	public void testFirstDay() {
		TimeStamp timeStamp = simulationBegin.laterBy(new TimeSpan(1, Period.DAYS));
		assertEquals("2000-01-02 00:00:00", timeStamp.toString());
	}
	
	@Test
	public void testFirstMonth() {
		TimeStamp timeStamp = simulationBegin.laterBy(new TimeSpan(1, Period.MONTHS));
		assertEquals("2000-01-31 10:00:00", timeStamp.toString());
	}
	
	@Test
	public void testLeapYearA() {
		TimeStamp timeStamp = simulationBegin.laterBy(new TimeSpan(1, Period.YEARS));
		assertEquals("2001-01-01 00:00:00", timeStamp.toString());
	}
	
	@Test
	public void testLeapYearLastHour() {
		TimeStamp timeStamp = simulationBegin.laterBy(new TimeSpan(1, Period.YEARS)).earlierBy(new TimeSpan(1, Period.SECONDS)); 
		assertEquals("2000-12-30 23:59:59", timeStamp.toString());
	}
	
	@Test
	public void test2018_08_14_11_55_12() {
		TimeSpan timeSpan = TimeSpan.combine(new TimeSpan(18, Period.YEARS), new TimeSpan(225, Period.DAYS), 
		 new TimeSpan(11, Period.HOURS), new TimeSpan(55, Period.MINUTES), new TimeSpan(12, Period.SECONDS));		
		TimeStamp timeStamp = simulationBegin.laterBy(timeSpan);
		assertEquals("2018-08-14 11:55:12", timeStamp.toString());
	}
	
	@Test
	public void testGreaterThan() {
		TimeStamp lesserTime = new TimeStamp(0);
		TimeStamp higherTime = new TimeStamp(1);
		assertTrue(higherTime.isGreaterThan(lesserTime));
		assertFalse(lesserTime.isGreaterThan(higherTime));
		assertFalse(higherTime.isGreaterThan(higherTime));
	}
	
	@Test
	public void testCompareTo() {
		TimeStamp lesserTime = new TimeStamp(0);
		TimeStamp higherTime = new TimeStamp(1);

		assertTrue(lesserTime.compareTo(higherTime) < 0);
		assertTrue(higherTime.compareTo(higherTime) == 0);
		assertTrue(higherTime.compareTo(lesserTime) > 0);
	}
	
	@Test
	public void testNextTimeOfDayLaterToday() {
		TimeStamp currentTime = simulationBegin.laterBy(new TimeSpan(5, Period.HOURS));
		TimeOfDay timeOfDay = new TimeOfDay(15,0,0);
		TimeStamp nextTime = currentTime.nextTimeOfDay(timeOfDay);
		assertEquals(simulationBegin.getStep() + timeOfDay.getSteps(), nextTime.getStep());
	}
	
	@Test
	public void testNextTimeOfDayTomorrow() {
		TimeStamp currentTime = simulationBegin.laterBy(new TimeSpan(15, Period.HOURS));
		TimeOfDay timeOfDay = new TimeOfDay(5,0,0);
		TimeStamp nextTime = currentTime.nextTimeOfDay(timeOfDay);
		assertEquals(simulationBegin.getStep() + timeOfDay.getSteps() + Constants.STEPS_PER_DAY, nextTime.getStep());
	}
	
	@Test
	public void testNextTimeOfDayMatchesNow() {
		TimeStamp currentTime = simulationBegin.laterBy(new TimeSpan(15, Period.HOURS));
		TimeOfDay timeOfDay = new TimeOfDay(15,0,0);
		TimeStamp nextTime = currentTime.nextTimeOfDay(timeOfDay);
		assertEquals(simulationBegin.getStep() + timeOfDay.getSteps() + Constants.STEPS_PER_DAY, nextTime.getStep());
	}
	
	@Test
	public void testIsLessThanLesser() {
		TimeStamp later = new TimeStamp(10L);
		assertFalse(later.isLessThan(new TimeStamp(0L)));
	}
	
	@Test
	public void testIsLessThanGreater() {
		TimeStamp later = new TimeStamp(0L);
		assertTrue(later.isLessThan(new TimeStamp(10L)));
	}

	@Test
	public void testIsLessThanEqual() {
		TimeStamp later = new TimeStamp(10L);
		assertFalse(later.isLessThan(new TimeStamp(10L)));
	}
	
	@Test
	public void testIsGreaterEqualThanLess() {
		TimeStamp now = new TimeStamp(10L);
		assertTrue(now.isGreaterEqualTo(now.earlierByOne()));
	}
	
	@Test
	public void testIsGreaterEqualThanEqual() {
		TimeStamp now = new TimeStamp(10L);
		assertTrue(now.isGreaterEqualTo(new TimeStamp(10L)));		
	}
	
	@Test
	public void testIsGreaterEqualThanGreater() {
		TimeStamp now = new TimeStamp(10L);
		assertFalse(now.isGreaterEqualTo(now.laterByOne()));
	}
}