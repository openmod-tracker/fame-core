package de.dlr.gitlab.fame.service.output;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import java.util.ArrayList;
import java.util.Arrays;
import org.junit.Test;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;

public class BufferTest {
	enum Columns {ONE, TWO, THREE, FOUR, FIVE};
	
	@Test
	public void testArraySize() {
		int outputInterval = 100;
		
		ArrayList<Enum<?>> columns = new ArrayList<>();
		columns.addAll(Arrays.asList(Columns.values()));
		Buffer buffer = new Buffer("", 0L, outputInterval, columns);
		
		double[][] values = (double[][]) AccessPrivates.getPrivateFieldOf("values", buffer);
		assertEquals(outputInterval, values.length);
		assertEquals(columns.size(), values[0].length);
	}
	
	@Test
	public void testIsCleanAtStart() {
		ArrayList<Enum<?>> columns = new ArrayList<>();
		columns.addAll(Arrays.asList(Columns.values()));
		
		Buffer buffer = new Buffer("", 0L, 9, columns);
		double[][] values = (double[][]) AccessPrivates.getPrivateFieldOf("values", buffer);
		for (int i = 0; i < values.length; i++) {
			for (int j = 0; j < values[i].length; j++) {
				assertTrue(Double.isNaN(values[i][j]));
			}
		}
	}
	
	@Test
	public void testStoreToFields() {
		ArrayList<Enum<?>> columns = new ArrayList<>();
		Enum<?>[] names = new Enum<?>[] {Columns.ONE, Columns.TWO};
		columns.addAll(Arrays.asList(names));
		
		Buffer buffer = new Buffer("", 0, 1, columns);
		AccessPrivates.callPrivateMethodOn("setBufferIndex", buffer, 0);
		buffer.store(Columns.ONE, 1.0);
		buffer.store(Columns.TWO, 2.0);
		double[] values = buffer.getValues(0);
		assertEquals(1.0, values[0], 1e-13);
		assertEquals(2.0, values[1], 1e-13);
	}
	
	@Test
	public void testTimeIndex() {
		ArrayList<Enum<?>> columns = new ArrayList<>();
		Enum<?>[] names = new Enum<?>[] {Columns.ONE, Columns.TWO};
		columns.addAll(Arrays.asList(names));
		
		int outputInterval = 5;
		Buffer buffer = new Buffer("", 0, outputInterval, columns);
		for (int index = 0; index < outputInterval; index++) {
			AccessPrivates.callPrivateMethodOn("setBufferIndex", buffer, index);
			buffer.store(Columns.ONE, index);
		}
		for (int index = 0; index < outputInterval; index++) {
			assertEquals((double) index, buffer.getValues(index)[0], 1e-13);
		}
	}
}