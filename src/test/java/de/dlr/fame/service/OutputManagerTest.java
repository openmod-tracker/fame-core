package de.dlr.fame.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.junit.Before;
import org.junit.Test;
import de.dlr.fame.mpi.MpiManager;
import de.dlr.fame.protobuf.Input.InputData.OutputParameters;
import de.dlr.fame.service.output.BufferManager;
import de.dlr.fame.service.output.FileWriter;
import de.dlr.fame.service.output.FileWriterTest;
import de.dlr.fame.setup.Setup;
import de.dlr.fame.testUtils.AccessPrivates;
import de.dlr.fame.time.TimeStamp;

/**
 * Tests for class {@link OutputManager}
 *
 * @author Christoph Schimeczek
 */
public class OutputManagerTest {
	private final String outputFilePrefix = "MyFilePrefix";
	private final int rank = 1;
	private final int outputInterval = 21;
	private OutputManager outputManager;
	private MpiManager mockMpi;
	private FileWriter fileWriter;
	private BufferManager bufferManager;
	private OutputParameters outputParameters;
	private Setup setup;

	@Before
	public void setup() {
		mockMpi = mock(MpiManager.class);
		when(mockMpi.isRank(anyInt())).thenReturn(true);
		outputManager = new OutputManager(mockMpi);
		bufferManager = mock(BufferManager.class);
		AccessPrivates.setPrivateField("bufferManager", outputManager, bufferManager);
		outputParameters = updateOutputParameters(rank);
		setup = mock(Setup.class);
		when(setup.getOutputPath()).thenReturn(FileWriterTest.workingPath);
		when(setup.getOutputFilePrefix()).thenReturn(outputFilePrefix);
		outputManager.setOutputParameters(outputParameters, setup);
		fileWriter = (FileWriter) AccessPrivates.getPrivateFieldOf("fileWriter", outputManager);
	}

	/** @return {@link OutputParameters} created with given central output process */
	private OutputParameters updateOutputParameters(int outputProcess) {
		OutputParameters outputParameters = OutputParameters.newBuilder()
			.setOutputProcess(outputProcess)
			.setOutputInterval(outputInterval)
			.addActiveClassName("TestClass")
			.build();
		return outputParameters;
	}

	@Test
	public void testSetOutputParametersRoot() {
		assertNotNull(fileWriter);
		assertEquals(rank, AccessPrivates.getPrivateFieldOf("centralOutputProcess", outputManager));
		verify(bufferManager).setBufferParameters(eq(outputInterval), any(), any());
	}

	@Test
	public void testSetOutputParametersNotRoot() {
		when(mockMpi.isRank(anyInt())).thenReturn(false);
		outputManager = new OutputManager(mockMpi);
		outputManager.setOutputParameters(outputParameters, setup);
		fileWriter = (FileWriter) AccessPrivates.getPrivateFieldOf("fileWriter", outputManager);
		AccessPrivates.setPrivateField("bufferManager", outputManager, bufferManager);

		assertNull(fileWriter);
		assertEquals(rank, AccessPrivates.getPrivateFieldOf("centralOutputProcess", outputManager));
		verify(bufferManager).setBufferParameters(eq(outputInterval), any(), any());
	}

	@Test
	public void testUpdateTimeStamp() {
		TimeStamp timeStamp = mock(TimeStamp.class);
		when(timeStamp.getStep()).thenReturn(22L);
		outputManager.updateTimeStamp(timeStamp);
		verify(bufferManager).setTimeStepOfCurrentTick(22L);
	}

	@Test
	public void testWriteAllBuffereDataToFile() {

	}
}