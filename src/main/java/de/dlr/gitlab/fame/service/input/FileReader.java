package de.dlr.gitlab.fame.service.input;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.google.protobuf.InvalidProtocolBufferException;
import de.dlr.gitlab.fame.logging.Logging;
import de.dlr.gitlab.fame.protobuf.Input.InputData;
import de.dlr.gitlab.fame.protobuf.Storage.DataStorage;
import de.dlr.gitlab.fame.service.FileConstants;
import de.dlr.gitlab.fame.service.InputManager;

/** Reads given input file
 *
 * @author Christoph Schimeczek */
public abstract class FileReader {
	static final String INPUT_FILE_NOT_FOUND = "Could not open input file: ";
	static final String READ_ERROR = "File reading failed due to: ";
	static final String PARSER_ERROR = "Could not parse content of input file: ";

	private static Logger logger = LoggerFactory.getLogger(InputManager.class);

	/** Reads the predefined protobuf file and returns contained input data
	 * 
	 * @param inputFileName path to input file
	 * @return InputData read from file */
	public static InputData read(String inputFileName) {
		byte[] inputAsBytes;
		try (FileInputStream fileStream = new FileInputStream(new File(inputFileName))) {
			inputAsBytes = readFirstDataStorageInFile(fileStream);
		} catch (IOException e) {
			throw Logging.logFatalException(logger, INPUT_FILE_NOT_FOUND + inputFileName);
		}
		try {
			return parseByteInput(inputAsBytes);
		} catch (InvalidProtocolBufferException e) {
			throw Logging.logFatalException(logger, PARSER_ERROR + inputFileName);
		}
	}

	/** Reads first (or only) DataStorage in given file. If file has no header, reads all bytes. If header is present, read only
	 * bytes of the first data storage
	 * 
	 * @return first DataStorage read from specified file */
	private static byte[] readFirstDataStorageInFile(FileInputStream fileStream) {
		try {
			byte[] firstBytes = new byte[FileConstants.FILE_HEADER.length];
			int numberOfBytesRead = fileStream.read(firstBytes);
			if (FileConstants.isFileHeader(firstBytes)) {
				byte[] messageLengthBytes = fileStream.readNBytes(FileConstants.MESSAGE_LENGTH_BYTE_COUNT);
				int messageLength = convertToInt(messageLengthBytes);
				return fileStream.readNBytes(messageLength);
			} else {
				byte[] remainingBytes = fileStream.readAllBytes();
				byte[] firstBytesActuallyRead = Arrays.copyOfRange(firstBytes, 0, numberOfBytesRead);
				return concatenate(firstBytesActuallyRead, remainingBytes);
			}
		} catch (IOException e) {
			throw Logging.logFatalException(logger, READ_ERROR + e.getMessage());
		}
	}

	/** @return an integer read from the given four bytes */
	private static int convertToInt(byte[] bytes) {
		return ByteBuffer.wrap(bytes).getInt();
	}

	/** @return concatenated first and second byte array */
	private static byte[] concatenate(byte[] first, byte[] second) {
		byte[] result = new byte[first.length + second.length];
		System.arraycopy(first, 0, result, 0, first.length);
		System.arraycopy(second, 0, result, first.length, second.length);
		return result;
	}

	/** @return {@link InputData} of given binary representation of {DataStorage} */
	private static InputData parseByteInput(byte[] inputAsBytes) throws InvalidProtocolBufferException {
		DataStorage dataStorage = DataStorage.parseFrom(inputAsBytes);
		return dataStorage.getInput();
	}
}
