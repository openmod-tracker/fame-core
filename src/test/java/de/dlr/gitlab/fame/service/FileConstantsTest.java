// SPDX-FileCopyrightText: 2024 German Aerospace Center <amiris@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.service;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import java.util.Arrays;
import org.junit.Test;

public class FileConstantsTest {

	@Test
	public void isFileHeader_notSimilar_returnsFalse() {
		assertFalse(FileConstants.isFileHeader(new byte[5]));
	}
	
	@Test
	public void isFileHeader_identic_returnsTrue() {
		assertTrue(FileConstants.isFileHeader(FileConstants.FILE_HEADER));
	}
	
	@Test
	public void isFileHeader_copy_returnsTrue() {
		byte[] copyOfHeader = Arrays.copyOf(FileConstants.FILE_HEADER, FileConstants.FILE_HEADER.length); 
		assertTrue(FileConstants.isFileHeader(copyOfHeader));
	}
}
