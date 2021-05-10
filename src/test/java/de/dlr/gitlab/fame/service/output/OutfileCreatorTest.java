package de.dlr.gitlab.fame.service.output;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.io.FileOutputStream;
import java.io.IOException;
import org.junit.Test;
import de.dlr.gitlab.fame.setup.Setup;

public class OutfileCreatorTest {
	public static final String WORKING_PATH = "./src/test/resources/keepThisFolder";
	private final String illegalPath = "KK:/illegal/path/";
	private final String fileNamePrefix = "test";

	private Setup mockSetup;

	private void initialiseSetup(String path, String prefix, boolean withTimeStamp) {
		mockSetup = mock(Setup.class);
		when(mockSetup.getOutputPath()).thenReturn(path);
		when(mockSetup.getOutputFilePrefix()).thenReturn(prefix);
		when(mockSetup.getOutputFileTimeStamp()).thenReturn(withTimeStamp);
	}

	@Test
	public void testGetFileStreamIllegalPath() {
		initialiseSetup(illegalPath, fileNamePrefix, false);
		RuntimeException e = assertThrows(RuntimeException.class, () -> OutfileCreator.getFileStream(mockSetup));
		assertThat(e.getMessage(), containsString(OutfileCreator.ERR_ILLEGAL_PATH));
	}

	@Test
	public void testGetFileStreamOverrideExistingFile() throws IOException {
		initialiseSetup(WORKING_PATH, fileNamePrefix, false);
		FileOutputStream fos = OutfileCreator.getFileStream(mockSetup);
		fos.close();
		fos = OutfileCreator.getFileStream(mockSetup);
		fos.close();
	}

	@Test
	public void testFullFileNameUseTimeStamp() {
		String result = OutfileCreator.fullFileName(WORKING_PATH, fileNamePrefix, true);
		assertTrue(result.matches(".*[0-9]{4}-[A-Za-z]{3}-[0-9]{2}_[0-9]{2}-[0-9]{2}-[0-9]{2}.pb"));
	}
}