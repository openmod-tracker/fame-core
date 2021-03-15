package de.dlr.gitlab.fame.service.output;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import de.dlr.gitlab.fame.agent.Agent;
import de.dlr.gitlab.fame.agent.input.InputParameters;
import de.dlr.gitlab.fame.protobuf.Services.Output.AgentType;
import de.dlr.gitlab.fame.protobuf.Services.Output.AgentType.Field;
import de.dlr.gitlab.fame.protobuf.Services.Output.Series;
import de.dlr.gitlab.fame.protobuf.Services.Output.Series.Line;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;

public class BufferManagerTest {
	private BufferManager bufferManager;
	private List<String> activeClasses = Arrays.asList(ActiveClassA.class.getSimpleName(),
			ActiveClassB.class.getSimpleName());

	private enum Columns {
		A, B, C
	};

	private enum OtherColumns {
		X, Y, Z
	};

	private ArrayList<Enum<?>> columnList = new ArrayList<>();
	private ArrayList<Enum<?>> otherColumnList = new ArrayList<>();
	private HashMap<Class<? extends Agent>, ArrayList<Enum<?>>> outputColumnLists;
	private final int outputInterval = 2;

	public class ActiveClassA extends Agent {
		public ActiveClassA(InputParameters param) {
			super(param);
		}
	};

	public class ActiveClassB extends Agent {
		public ActiveClassB(InputParameters param) {
			super(param);
		}
	};

	public class InactiveClass extends Agent {
		public InactiveClass(InputParameters param) {
			super(param);
		}
	};

	@Before
	public void setup() {
		bufferManager = new BufferManager();
		outputColumnLists = new HashMap<>();
		bufferManager.setBufferParameters(outputInterval, activeClasses, outputColumnLists);
		columnList.clear();
		columnList.addAll(Arrays.asList(Columns.values()));
		otherColumnList.clear();
		otherColumnList.addAll(Arrays.asList(OtherColumns.values()));
	}

	@Test
	public void testBufferCreationNullColumns() {
		OutputBuffer buffer = bufferManager.createBuffer(ActiveClassA.class, 0);
		assertNull(buffer);
	}

	@Test
	public void testBufferCreationZeroColumns() {
		outputColumnLists.put(ActiveClassA.class, new ArrayList<Enum<?>>());
		OutputBuffer buffer = bufferManager.createBuffer(ActiveClassA.class, 0);
		assertNull(buffer);
	}

	@SuppressWarnings("unchecked")
	@Test
	public void testWriteToChannelHeaders() {
		outputColumnLists.put(ActiveClassA.class, columnList);
		bufferManager.createBuffer(ActiveClassA.class, 0);
		HashMap<String, ArrayList<String>> channelHeaders = (HashMap<String, ArrayList<String>>) AccessPrivates
				.getPrivateFieldOf("channelHeaders", bufferManager);
		ArrayList<String> columnNames = channelHeaders.get(ActiveClassA.class.getSimpleName());
		assertEquals("A", columnNames.get(0));
		assertEquals("B", columnNames.get(1));
		assertEquals("C", columnNames.get(2));
	}

	@Test
	public void testGetActiveBuffer() {
		outputColumnLists.put(ActiveClassA.class, columnList);
		OutputBuffer buffer = bufferManager.createBuffer(ActiveClassA.class, 0);
		assertTrue(buffer instanceof Buffer);
	}

	@Test
	public void testGetDummyBufferIfInactive() {
		outputColumnLists.put(InactiveClass.class, columnList);
		OutputBuffer buffer = bufferManager.createBuffer(InactiveClass.class, 0);
		assertTrue(buffer instanceof DummyBuffer);
	}

	@Test
	public void testEmptyActiveClassesGetBuffer() {
		bufferManager.setBufferParameters(2, null, outputColumnLists);
		outputColumnLists.put(ActiveClassA.class, columnList);
		OutputBuffer buffer = bufferManager.createBuffer(ActiveClassA.class, 0);
		assertTrue(buffer instanceof Buffer);
	}

	@SuppressWarnings("unchecked")
	@Test
	public void testGetAgentTypeList() {
		outputColumnLists.put(ActiveClassA.class, columnList);
		outputColumnLists.put(ActiveClassB.class, otherColumnList);
		bufferManager.createBuffer(ActiveClassA.class, 0);
		bufferManager.createBuffer(ActiveClassB.class, 0);
		bufferManager.createBuffer(InactiveClass.class, 0);
		ArrayList<AgentType> agentTypes = (ArrayList<AgentType>) AccessPrivates.callPrivateMethodOn("getAgentTypeList",
				bufferManager);
		assertEquals(2, agentTypes.size());
		for (AgentType typeHeader : agentTypes) {
			String className = typeHeader.getClassName();
			assertTrue(activeClasses.contains(className));
		}
	}

	@Test
	public void testBuildProtobufForHeaders() {
		ArrayList<String> columnNames = new ArrayList<>();
		columnNames.add("One");
		columnNames.add("Two");
		columnNames.add("Five");
		AgentType agentType = (AgentType) AccessPrivates.callPrivateMethodOn("buildProtobufForHeaders", bufferManager,
				"ClassA", columnNames);
		assertEquals("ClassA", agentType.getClassName());
		List<Field> fields = agentType.getFieldList();
		assertEquals("One", fields.get(0).getFieldName());
		assertEquals("Two", fields.get(1).getFieldName());
		assertEquals("Five", fields.get(2).getFieldName());
	}

	@Test
	public void testClearAllBuffers() {
		@SuppressWarnings("unchecked")
		ArrayList<OutputBuffer> buffers = (ArrayList<OutputBuffer>) AccessPrivates.getPrivateFieldOf("buffers",
				bufferManager);
		buffers.add(mock(OutputBuffer.class));
		buffers.add(mock(OutputBuffer.class));
		buffers.add(mock(OutputBuffer.class));

		AccessPrivates.callPrivateMethodOn("clearAllBuffers", bufferManager);
		for (OutputBuffer buffer : buffers) {
			verify(buffer).clear();
		}
	}

	@Test
	public void testTick() {
		Buffer.setBufferIndex(0);
		bufferManager.tick();
		assertEquals(1, Buffer.getBufferIndex());
	}

	@Test
	public void testIsLastTickInInterval() {
		Buffer.setBufferIndex(outputInterval - 1);
		assertFalse(bufferManager.isLastTickInInverval());

		Buffer.setBufferIndex(outputInterval);
		assertTrue(bufferManager.isLastTickInInverval());
	}

	@Test
	public void testFlushAllBuffersToOutputBuilderEmpty() {
		try {
			bufferManager.flushAllBuffersToOutputBuilder();
		} catch (Exception e) {
			fail("Should work even when empty!");
		}
	}

	@Test
	public void testFlushAllBuffersToOutputBuilderClearsBuffers() {
		@SuppressWarnings("unchecked")
		ArrayList<OutputBuffer> buffers = (ArrayList<OutputBuffer>) AccessPrivates.getPrivateFieldOf("buffers",
				bufferManager);
		buffers.add(mock(OutputBuffer.class));
		Buffer.setBufferIndex(outputInterval - 1);
		bufferManager.flushAllBuffersToOutputBuilder();
		verify(buffers.get(0)).clear();
		assertEquals(0, Buffer.getBufferIndex());
	}

	@Test
	public void testSetTimeStepOfCurrentTick() {
		Buffer.setBufferIndex(0);
		bufferManager.setTimeStepOfCurrentTick(15L);
		Buffer.setBufferIndex(1);
		bufferManager.setTimeStepOfCurrentTick(200L);

		long[] stepOfTick = (long[]) AccessPrivates.getPrivateFieldOf("timeStepOfBufferedTick", bufferManager);
		assertEquals(15L, stepOfTick[0]);
		assertEquals(200L, stepOfTick[1]);
	}

	@SuppressWarnings("unchecked")
	@Test
	public void testGetSeriesListFromActiveClasses() {
		outputColumnLists.put(ActiveClassA.class, columnList);
		outputColumnLists.put(ActiveClassB.class, otherColumnList);
		outputColumnLists.put(InactiveClass.class, columnList);

		bufferManager.createBuffer(ActiveClassA.class, 0);
		bufferManager.createBuffer(ActiveClassB.class, 0);
		bufferManager.createBuffer(InactiveClass.class, 0);
		ArrayList<Series> seriesList = (ArrayList<Series>) AccessPrivates.callPrivateMethodOn("getSeriesList",
				bufferManager);
		assertEquals(2, seriesList.size());
	}

	@SuppressWarnings("unchecked")
	@Test
	public void testGetSeriesListRemovesNanEntries() {
		long agentId = 22L;

		outputColumnLists.put(ActiveClassA.class, columnList);
		bufferManager.setBufferParameters(3, activeClasses, outputColumnLists);
		ArrayList<OutputBuffer> buffers = (ArrayList<OutputBuffer>) AccessPrivates.getPrivateFieldOf("buffers",
				bufferManager);
		OutputBuffer buffer = mock(OutputBuffer.class);
		buffers.add(buffer);
		HashMap<String, ArrayList<String>> channelHeaders = (HashMap<String, ArrayList<String>>) AccessPrivates
				.getPrivateFieldOf("channelHeaders", bufferManager);
		ArrayList<String> headers = new ArrayList<>();
		headers.add(Columns.A.name());
		headers.add(Columns.B.name());
		headers.add(Columns.C.name());
		channelHeaders.put(ActiveClassA.class.getSimpleName(), headers);
		double[] valueTime0 = new double[] {1.0, Double.NaN, -2.};
		double[] valueTime1 = new double[] {Double.NaN, Double.NaN, 42.};
		double[] valueTime2 = new double[] {Double.NaN, Double.NaN, Double.NaN};
		when(buffer.getValues(0)).thenReturn(valueTime0);
		when(buffer.getValues(1)).thenReturn(valueTime1);
		when(buffer.getValues(2)).thenReturn(valueTime2);
		when(buffer.getClassName()).thenReturn(ActiveClassA.class.getSimpleName());
		when(buffer.getAgentId()).thenReturn(agentId);
		Buffer.setBufferIndex(2);

		ArrayList<Series> seriesList = (ArrayList<Series>) AccessPrivates.callPrivateMethodOn("getSeriesList",
				bufferManager);
		assertEquals(1, seriesList.size());
		Series result = seriesList.get(0);
		assertEquals(agentId, result.getAgentId());
		assertEquals(2, result.getLineCount());
		Line line = result.getLine(0);
		assertEquals(2, line.getColumnCount());
		assertEquals(1.0, line.getColumn(0).getValue(), 1E-10);
		assertEquals(-2.0, line.getColumn(1).getValue(), 1E-10);
		line = result.getLine(1);
		assertEquals(1, line.getColumnCount());
		assertEquals(42.0, line.getColumn(0).getValue(), 1E-10);
	}

	@Test
	public void testIsActiveNoList() {
		List<String> activeClasses = null;
		bufferManager.setBufferParameters(outputInterval, activeClasses, outputColumnLists);
		boolean active = (boolean) AccessPrivates.callPrivateMethodOn("isActive", bufferManager, "anyClassName");
		assertTrue(active);
	}

	@Test
	public void testIsActiveEmptyList() {
		List<String> activeClasses = new ArrayList<>();
		bufferManager.setBufferParameters(outputInterval, activeClasses, outputColumnLists);
		boolean active = (boolean) AccessPrivates.callPrivateMethodOn("isActive", bufferManager, "anyClassName");
		assertTrue(active);
	}

	@Test
	public void testIsActiveEmptyOnList() {
		boolean active = (boolean) AccessPrivates.callPrivateMethodOn("isActive", bufferManager,
				ActiveClassA.class.getSimpleName());
		assertTrue(active);
	}

	@Test
	public void testIsActiveEmptyNotOnList() {
		boolean active = (boolean) AccessPrivates.callPrivateMethodOn("isActive", bufferManager, "ClassNotOnList");
		assertFalse(active);
	}
}