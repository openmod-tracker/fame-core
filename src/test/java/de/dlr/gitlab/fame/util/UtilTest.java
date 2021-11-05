package de.dlr.gitlab.fame.util;

import static de.dlr.gitlab.fame.testUtils.ExceptionTesting.assertThrowsFatalMessage;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;

public class UtilTest {
	private Logger mockedLogger;
	private String errorMessage = "SomeErrorMessage";

	@Before
	public void setUp() {
		mockedLogger = mock(Logger.class);
	}

	@Test
	public void testLogFatalException() {
		RuntimeException e = Util.logFatalException(mockedLogger, errorMessage);
		assertEquals(errorMessage, e.getMessage());
		verify(mockedLogger, times(1)).error(Util.LOGGER_FATAL, errorMessage);
	}

	@Test
	public void testLogAndThrowFatal() {
		assertThrowsFatalMessage(errorMessage,
				() -> Util.logAndThrowFatal(mockedLogger, new RuntimeException(errorMessage)));
		verify(mockedLogger, times(1)).error(Util.LOGGER_FATAL, errorMessage);
	}

	@Test
	public void testLogAndThrowFatalMessage() {
		assertThrowsFatalMessage(errorMessage, () -> Util.logAndThrowFatal(mockedLogger, errorMessage));
		verify(mockedLogger, times(1)).error(Util.LOGGER_FATAL, errorMessage);
	}
}
