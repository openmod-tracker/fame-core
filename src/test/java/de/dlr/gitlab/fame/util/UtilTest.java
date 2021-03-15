package de.dlr.gitlab.fame.util;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import org.apache.log4j.Logger;
import org.junit.Test;

public class UtilTest {
	@Test
	public void testLogFatalException() {
		Logger mockedLogger = mock(Logger.class);
		String errorMessage = "SomeErrorMessage";
		RuntimeException e = Util.logFatalException(mockedLogger, errorMessage);
		assertEquals(errorMessage, e.getMessage());
		verify(mockedLogger, times(1)).fatal(errorMessage);
	}
}