package de.dlr.gitlab.fame.time;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import org.junit.Test;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;
import de.dlr.gitlab.fame.time.Constants.Period;

public class TimeSpanTest {

	@Test
	public void testNegativeFail() {
		try {
			@SuppressWarnings("unused")
			TimeSpan timeStamp = new TimeSpan(-1);
			fail("Exception expected.");
		} catch (IllegalArgumentException e) {
			assertEquals("TimeSpans can only be 0 or positive.", e.getMessage());
		}
	}

	@Test
	public void testZeroA() {
		TimeSpan timeSpan = new TimeSpan(0);
		assertEquals(0, timeSpan.getSteps());
	}
	
	@Test
	public void testZeroB() {
		TimeSpan timeSpan = new TimeSpan(0, Period.SECONDS);
		assertEquals(0, timeSpan.getSteps());
	}
	
	@Test
	public void testSeconds() {
		TimeSpan timeSpan = new TimeSpan(14, Period.SECONDS);
		assertEquals(14, timeSpan.getSteps());
	}
	
	@Test
	public void testMinutes() {
		TimeSpan timeSpan = new TimeSpan(3, Period.MINUTES);
		assertEquals(3 * 60, timeSpan.getSteps());
	}
	
	@Test
	public void testHours() {
		TimeSpan timeSpan = new TimeSpan(2, Period.HOURS);
		assertEquals(2 * 3600, timeSpan.getSteps());
	}
	
	@Test
	public void testDays() {
		TimeSpan timeSpan = new TimeSpan(5, Period.DAYS);
		assertEquals(5 * 3600 * 24, timeSpan.getSteps());
	}

	@Test
	public void testWeeks() {
		TimeSpan timeSpan = new TimeSpan(99, Period.WEEKS);
		assertEquals(99 * 3600 * 168, timeSpan.getSteps());
	}

	@Test
	public void testMonths() {
		TimeSpan timeSpan = new TimeSpan(15, Period.MONTHS);
		assertEquals(15 * 3600 * 730, timeSpan.getSteps());
	}

	@Test
	public void testYears() {
		TimeSpan timeSpan = new TimeSpan(88, Period.YEARS);
		assertEquals(88L * 3600 * 24 * 365, timeSpan.getSteps());
	}
	
	@Test
	public void testCombine() {
		TimeSpan timeSpan = TimeSpan.combine(new TimeSpan(1, Period.YEARS), new TimeSpan(25, Period.DAYS), new TimeSpan(11, Period.HOURS), new TimeSpan(2, Period.SECONDS));
		assertEquals(3600 * 24 * (365 + 25) + 3600 * 11 + 2, timeSpan.getSteps());
	}
	
	@Test
	public void testEnsureNotNegative() {
		TimeSpan timeSpan = new TimeSpan(0);
		try {
			AccessPrivates.callPrivateMethodOn("ensureNotNegative", timeSpan, new Long(-1));
			fail("Negative value did not cause exeption.");
		} catch (RuntimeException e) {
			assertEquals("TimeSpans can only be 0 or positive.", e.getMessage());
		}
	}
}