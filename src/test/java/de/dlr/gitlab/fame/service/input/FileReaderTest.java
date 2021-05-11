package de.dlr.gitlab.fame.service.input;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import org.junit.Test;
import de.dlr.gitlab.fame.protobuf.Input.InputData;

public class FileReaderTest {
	public static final String inputFilePath = "./src/test/resources/inputData/InputData.bin";
	private final String corruptFilePath = "./src/test/resources/inputData/corrupt.bin";
	private final String illegalPath = "KK:/illegal/path/missing.pb";

	@Test
	public void testRead() {
		InputData data = FileReader.read(inputFilePath);
		assertNotNull(data);
	}
	
	@Test
	public void testReadFailNoFile() {
		Exception e = assertThrows(RuntimeException.class, () -> FileReader.read(illegalPath));
		assertThat(e.getMessage(), containsString(FileReader.INPUT_FILE_NOT_FOUND));
	}
	
	@Test
	public void testReadFailFileCorrupt() {
		Exception e = assertThrows(RuntimeException.class, () -> FileReader.read(corruptFilePath));
		assertThat(e.getMessage(), containsString(FileReader.PARSER_ERROR));
	}
}
