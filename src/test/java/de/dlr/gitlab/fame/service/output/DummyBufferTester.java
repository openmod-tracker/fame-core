package de.dlr.gitlab.fame.service.output;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class DummyBufferTester {
	@Test
	public void testArraySizeByIndex() {
		DummyBuffer dummy = new DummyBuffer("", 0L, 15);
		assertEquals(15, dummy.getValues(-5).length);
		assertEquals(15, dummy.getValues(0).length);
		assertEquals(15, dummy.getValues(5).length);
		assertEquals(15, dummy.getValues(3894598).length);
	}
	
	@Test
	public void testArraySizeByConstructor() {
		DummyBuffer dummy = new DummyBuffer("", 0L, 0);
		assertEquals(0, dummy.getValues(1).length);
		
		dummy = new DummyBuffer("", 0L, 10);
		assertEquals(10, dummy.getValues(1).length);
		
		dummy = new DummyBuffer("", 0L, 99);
		assertEquals(99, dummy.getValues(1).length);		
	}
	
	@Test
	public void testArrayContainsNaN() {
		int arraySize = 5;
		DummyBuffer dummy = new DummyBuffer("", 0L, arraySize);
		double[] values = dummy.getValues(0);
		for (int i = 0; i < arraySize; i++) {
			assertTrue(Double.isNaN(values[i]));
		}
	}
}