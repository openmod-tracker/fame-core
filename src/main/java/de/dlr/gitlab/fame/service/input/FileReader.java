package de.dlr.gitlab.fame.service.input;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.ByteBuffer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.google.common.io.Files;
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
	static final String ERR_INPUT_FILE_NOT_FOUND = "Could not find input file at: ";
	static final String ERR_READ_ERROR = "Reading failed for file: ";
	static final String ERR_PARSER_ERROR = "Could not parse content of input file: ";
	static final String WARN_DEPRECATED = "This input file was created with an old version of FAME-Io. Consider upgrading to `fameio>=2.0.0`.";

	private static Logger logger = LoggerFactory.getLogger(InputManager.class);

	/** Reads the predefined protobuf file and returns contained input data
	 * 
	 * @param inputFileName path to input file
	 * @return InputData read from file */
	public static InputData read(String inputFileName) {
		File inputFile = new File(inputFileName);
		try {
			byte[] inputAsBytes = readFirstDataStorageInFile(inputFile);
			return parseByteInput(inputAsBytes);
		} catch (InvalidProtocolBufferException e) {
			throw Logging.logFatalException(logger, ERR_PARSER_ERROR + inputFileName);
		} catch (FileNotFoundException e) {
			throw Logging.logFatalException(logger, ERR_INPUT_FILE_NOT_FOUND + inputFileName);
		} catch (IOException e) {
			throw Logging.logFatalException(logger, ERR_READ_ERROR + inputFileName);
		}
	}

	/** Reads first (or only) DataStorage in given file. If file has no header, reads all bytes. If header is present, read only
	 * bytes of the first data storage
	 * 
	 * @param inputFile to be read
	 * @return one DataStorage read from specified file
	 * @throws IOException if an I/O error occurs
	 * @throws FileNotFoundException if file was not found */
	private static byte[] readFirstDataStorageInFile(File inputFile) throws IOException, FileNotFoundException {
		try (FileInputStream fileStream = new FileInputStream(inputFile)) {
			byte[] firstBytes = readHeaderBytes(fileStream);
			if (FileConstants.isFileHeader(firstBytes)) {
				int messageLength = readMessageLength(fileStream);
				return readMessage(messageLength, fileStream);
			}
		}
		logger.warn(WARN_DEPRECATED);
		return Files.toByteArray(inputFile);
	}

	/** @param fileStream to read the header from - reading position will be advanced
	 * @return first header bytes of given fileStream
	 * @throws IOException if an I/O error occurs */
	private static byte[] readHeaderBytes(FileInputStream fileStream) throws IOException {
		byte[] headerBytes = new byte[FileConstants.FILE_HEADER.length];
		fileStream.read(headerBytes);
		return headerBytes;
	}

	/** @param fileStream to read the message length from - reading position will be advanced
	 * @return length of the next DataStorage element in the given fileStream
	 * @throws IOException if an I/O error occurs */
	private static int readMessageLength(FileInputStream fileStream) throws IOException {
		byte[] messageLengthBytes = new byte[FileConstants.MESSAGE_LENGTH_BYTE_COUNT];
		fileStream.read(messageLengthBytes);
		return ByteBuffer.wrap(messageLengthBytes).getInt();
	}

	/** @param messageLength number of bytes to read from fileStream
	 * @param fileStream to be read and advanced by given messageLength bytes
	 * @return bytes of given length read from given fileStream
	 * @throws IOException if an I/O error occurs */
	private static byte[] readMessage(int messageLength, FileInputStream fileStream) throws IOException {
		byte[] message = new byte[messageLength];
		fileStream.read(message);
		return message;
	}

	/** @return {@link InputData} of given binary representation of {DataStorage} */
	private static InputData parseByteInput(byte[] inputAsBytes) throws InvalidProtocolBufferException {
		DataStorage dataStorage = DataStorage.parseFrom(inputAsBytes);
		return dataStorage.getInput();
	}
}
