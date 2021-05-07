package de.dlr.gitlab.fame.util;

import static de.dlr.gitlab.fame.testUtils.ExceptionTesting.assertThrowsFatalMessage;
import static de.dlr.gitlab.fame.testUtils.ExceptionTesting.assertThrowsMessage;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.junit.Before;
import org.junit.Test;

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
		verify(mockedLogger, times(1)).fatal(errorMessage);
	}

	@Test
	public void testLogAndThrowFatal() {
		assertThrowsFatalMessage(errorMessage,
				() -> Util.logAndThrowFatal(mockedLogger, new RuntimeException(errorMessage)));
		verify(mockedLogger, times(1)).fatal(errorMessage);
	}

	@Test
	public void testLogAndThrowRuntimeExceptionFatal() {
		Level logLevel = Level.FATAL;
		assertThrowsFatalMessage(errorMessage,
				() -> Util.logAndThrow(mockedLogger, logLevel, new RuntimeException(errorMessage)));
		verify(mockedLogger, times(1)).log(logLevel, errorMessage);
	}

	@Test
	public void testLogAndThrowExceptionWarning() {
		Level logLevel = Level.WARN;
		assertThrowsMessage(Exception.class, errorMessage,
				() -> Util.logAndThrow(mockedLogger, logLevel, new Exception(errorMessage)));
		verify(mockedLogger, times(1)).log(logLevel, errorMessage);
	}

	@Test
	public void testLogAndThrowFatalMessage() {
		assertThrowsFatalMessage(errorMessage, () -> Util.logAndThrowFatal(mockedLogger, errorMessage));
		verify(mockedLogger, times(1)).fatal(errorMessage);
	}
}
