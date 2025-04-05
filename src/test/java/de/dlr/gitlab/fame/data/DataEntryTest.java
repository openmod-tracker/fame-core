// SPDX-FileCopyrightText: 2025 German Aerospace Center <fame@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class DataEntryTest {

	@Test
	public void testZero() {
		DataEntry item = new DataEntry(0L, 0.0);
		assertEqualsTimeAndValue(item, 0L, 0.0);
	}

	/** tests given {@link DataEntry} for equality to specified timeIndex & double value */
	private void assertEqualsTimeAndValue(DataEntry item, long l, double d) {
		assertEquals(l, item.getTimeStep());
		assertEquals(d, item.getValue(), 1E-15);
	}

	@Test
	public void testNegative() {
		DataEntry item = new DataEntry(-1L, -1.0);
		assertEqualsTimeAndValue(item, -1L, -1.0);
	}

	@Test
	public void testPositive() {
		DataEntry item = new DataEntry(2L, 10.0);
		assertEqualsTimeAndValue(item, 2L, 10.0);
	}

	@Test
	public void toString_returnsCorrectString() {
		DataEntry item = new DataEntry(9L, 27.0);
		assertEquals("(9, 27.0)", item.toString());
	}

	@Test
	public void compareTo_lowerTime_returnsNegative() {
		DataEntry lowerItem = new DataEntry(-1L, 0);
		DataEntry higherItem = new DataEntry(2L, 1);
		assertTrue(lowerItem.compareTo(higherItem) < 0);
	}

	@Test
	public void compareTo_higherTime_returnsPositive() {
		DataEntry lowerItem = new DataEntry(-1L, 0);
		DataEntry higherItem = new DataEntry(2L, 1);
		assertTrue(higherItem.compareTo(lowerItem) > 0);
	}

	@Test
	public void compareTo_EqualTime_returnsZero() {
		DataEntry item = new DataEntry(2L, 0);
		DataEntry otherItem = new DataEntry(2L, 1);
		assertEquals(0, item.compareTo(otherItem));
	}

	@Test
	public void equals_self_returnsTrue() {
		DataEntry dataEntry = new DataEntry(-21L, 42);
		assertTrue(dataEntry.equals(dataEntry));
	}

	@Test
	public void equals_null_returnsFalse() {
		DataEntry dataEntry = new DataEntry(-21L, 42);
		assertFalse(dataEntry.equals(null));
	}

	@SuppressWarnings("unlikely-arg-type")
	@Test
	public void equals_otherType_returnsFalse() {
		DataEntry dataEntry = new DataEntry(-21L, 42);
		Long other = -21l;
		assertFalse(dataEntry.equals(other));
	}

	@Test
	public void equals_otherTime_returnsFalse() {
		DataEntry dataEntry = new DataEntry(-21L, 42);
		DataEntry otherEntry = new DataEntry(21L, 42);
		assertFalse(dataEntry.equals(otherEntry));
	}

	@Test
	public void equals_otherValue_returnsFalse() {
		DataEntry dataEntry = new DataEntry(-21L, 42);
		DataEntry otherEntry = new DataEntry(-21L, 55);
		assertFalse(dataEntry.equals(otherEntry));
	}

	@Test
	public void equals_sameTimeSameValue_returnsTrue() {
		DataEntry dataEntry = new DataEntry(-21L, 42);
		DataEntry otherEntry = new DataEntry(-21L, 42);
		assertTrue(dataEntry.equals(otherEntry));
	}

	@Test
	public void hashCode_throws() {
		DataEntry dataEntry = new DataEntry(-21L, 42);
		assertThrows(DataEntry.ERR_HASHED, IllegalAccessError.class, () -> dataEntry.hashCode());
	}
}