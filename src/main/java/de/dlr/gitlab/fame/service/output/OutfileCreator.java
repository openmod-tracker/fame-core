package de.dlr.gitlab.fame.service.output;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import de.dlr.gitlab.fame.setup.Setup;

/** Creates output file
 *
 * @author Christoph Schimeczek */
public final class OutfileCreator {
	public static final String ERR_ILLEGAL_PATH = "Illegal Path to output file: ";

	private static final String OUT_FILE_ENDING = ".pb";
	private static final String PATH_SEPARATOR = "/";
	private static final String TIMESTAMP_SEPARATOR = ".";
	private static final String TIMESTAMP_FORMAT = "yyyy-MM-dd_HH-mm-ss";

	/** Get new file stream to write simulation output to based on given Setup
	 * 
	 * @param setup Setup that defines path, prefix and TimeStamp usage of output file
	 * @return new FileOutputStream */
	public static FileOutputStream getFileStream(Setup setup) {
		String fileName = fullFileName(setup.getOutputPath(), setup.getOutputFilePrefix(), setup.getOutputFileTimeStamp());
		try {
			return new FileOutputStream(fileName);
		} catch (FileNotFoundException e) {
			throw new RuntimeException(ERR_ILLEGAL_PATH + fileName);
		}
	}

	/** @return the full file name, including its path, name-prefix, an optional TimeStamp and the file ending */
	static String fullFileName(String path, String filePrefix, boolean useTimeStamp) {
		String fileName = path + PATH_SEPARATOR + filePrefix;
		if (useTimeStamp) {
			fileName += TIMESTAMP_SEPARATOR + getCurrentTimeStamp();
		}
		return fileName + OUT_FILE_ENDING;
	}

	/** @return {@link String} representing the wall-time in human readable format */
	private static String getCurrentTimeStamp() {
		SimpleDateFormat sdfDate = new SimpleDateFormat(TIMESTAMP_FORMAT);
		return sdfDate.format(new Date());
	}
}
