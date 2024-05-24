// SPDX-FileCopyrightText: 2024 German Aerospace Center <amiris@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.service;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class FileConstants {
	public static final String FILE_HEADER_PREFIX = "famecoreprotobufstreamfile";
	public static final String FILE_HEADER_VERSION = "v001";
	public static final byte[] FILE_HEADER = (FILE_HEADER_PREFIX + FILE_HEADER_VERSION).getBytes(StandardCharsets.UTF_8);

	public static final int MESSAGE_LENGTH_BYTE_COUNT = 4;
	/** Checks whether given bytes resemble the file header
	 * 
	 * @param test to be tested if they resemble the current header
	 * @return true, if given test bytes match the header, false otherwise */
	public static boolean isFileHeader(byte[] test) {
		return Arrays.equals(FILE_HEADER, test);
	}
}
