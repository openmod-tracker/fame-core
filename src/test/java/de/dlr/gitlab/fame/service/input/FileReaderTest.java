// SPDX-FileCopyrightText: 2024 German Aerospace Center <amiris@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.service.input;

import static de.dlr.gitlab.fame.testUtils.ExceptionTesting.assertThrowsFatalMessage;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;
import java.io.FileInputStream;
import java.io.IOException;
import org.junit.Test;
import org.mockito.MockedConstruction;
import de.dlr.gitlab.fame.protobuf.Storage.DataStorage;

public class FileReaderTest {
	public final String inputFileNoHeaderPath = "./src/test/resources/inputData/InputDataNoHeader.bin";
	public final String inputFileHeaderPath = "./src/test/resources/inputData/InputDataHeader.bin";
	private final String corruptFilePath = "./src/test/resources/inputData/corrupt.bin";
	private final String illegalPath = "KK:/illegal/path/missing.pb";

	@Test
	public void read_fileWithoutHeaders_returnsInput() {
		DataStorage data = FileReader.read(inputFileNoHeaderPath);
		assertNotNull(data);
	}

	@Test
	public void read_fileWithHeaders_returnsInput() {
		DataStorage data = FileReader.read(inputFileHeaderPath);
		assertNotNull(data);
	}

	@Test
	public void read_noFile_throws() {
		assertThrowsFatalMessage(FileReader.ERR_INPUT_FILE_NOT_FOUND, () -> FileReader.read(illegalPath));
	}

	@Test
	public void read_fileCorrupt_throws() {
		assertThrowsFatalMessage(FileReader.ERR_PARSER_ERROR, () -> FileReader.read(corruptFilePath));
	}

	@Test
	public void read_readError_throws() {
		try (MockedConstruction<FileInputStream> mockFileInputStream = mockConstruction(FileInputStream.class,
				(mock, context) -> {
					when(mock.read(any(byte[].class))).thenThrow(new IOException());
				})) {
			assertThrowsFatalMessage(FileReader.ERR_READ_ERROR, () -> FileReader.read(inputFileHeaderPath));
		}
	}
}
