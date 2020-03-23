package de.dlr.fame.service.output;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import de.dlr.fame.service.output.OutputBuffer;
import de.dlr.fame.testUtils.AccessPrivates;

public class OutputBufferTest {
	class BufferTester extends OutputBuffer {

		BufferTester(String className, long agentId) {
			super(className, agentId);
		}

		@Override
		public void store(Enum<?> type, double value) {}

		@Override
		public void clear() {}

		@Override
		public double[] getValues(int timeIndex) {
			return null;
		}
	}
	
	private BufferTester buffer;

	@Before
	public void setup() {
		buffer = new BufferTester("testClass", 14L);
	}

	@Test
	public void testAgentId() {
		long agentId = (long) AccessPrivates.callMethodOfClassXOnY("getAgentId", OutputBuffer.class, buffer);
		assertEquals(14L, agentId);
	}
	
	@Test
	public void testClassName() {
		String className = (String) AccessPrivates.callMethodOfClassXOnY("getClassName", OutputBuffer.class, buffer);
		assertEquals("testClass", className);
	}
}