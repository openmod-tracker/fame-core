package de.dlr.gitlab.fame.service.output;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import de.dlr.gitlab.fame.protobuf.Input.InputData;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle.Builder;
import de.dlr.gitlab.fame.protobuf.Mpi.MpiMessage;
import de.dlr.gitlab.fame.protobuf.Services.Output;
import de.dlr.gitlab.fame.protobuf.Services.Output.AgentType;
import de.dlr.gitlab.fame.protobuf.Storage.DataStorage;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;

public class FileWriterTest {
	private FileOutputStream fileStreamMock;
	private FileWriter fileWriter;
	private DataStorage.Builder dataStorageBuilderMock;
	private Output.Builder outputBuilderMock;

	@Before
	public void setUp() {
		fileStreamMock = mock(FileOutputStream.class);
		fileWriter = new FileWriter(fileStreamMock);
		
		dataStorageBuilderMock = mock(DataStorage.Builder.class);
		AccessPrivates.setPrivateFinalField("dataStorageBuilder", fileWriter, dataStorageBuilderMock);
		outputBuilderMock = mock(Output.Builder.class);
		AccessPrivates.setPrivateFinalField("outputBuilder", fileWriter, outputBuilderMock);
	}
	
	@Test
	public void testCloseFail() throws IOException {
		IOException causingException = new IOException("");  
		doThrow(causingException).when(fileStreamMock).close();
		
		Exception e = assertThrows(RuntimeException.class, () -> fileWriter.close());
		assertThat(e.getMessage(), containsString(FileWriter.CLOSE_FAILED));
		assertEquals(e.getCause(), causingException);
	}
	
	@Test
	public void testClose() throws IOException {
		fileWriter.close();
		verify(fileStreamMock, times(1)).close();
	}

	@Test
	public void testWriteInput() throws IOException {
		when(dataStorageBuilderMock.build()).thenReturn(mock(DataStorage.class));
		
		InputData mockInput = mock(InputData.class);
		fileWriter.writeInput(mockInput);
		verify(dataStorageBuilderMock).setInput(mockInput);
		verify(dataStorageBuilderMock).build();
		verify(fileStreamMock).write(any());
	}
	
	@Test
	public void testWriteFail() throws IOException {
		FileOutputStream mockedFileStream = mock(FileOutputStream.class);
		AccessPrivates.setPrivateField("fileStream", fileWriter, mockedFileStream);
		doThrow(new IOException("")).when(mockedFileStream).write(any(byte[].class));

		try {
			AccessPrivates.callPrivateMethodOn("write", fileWriter, new byte[0]);
			fail("Exception expected.");
		} catch (RuntimeException e) {
			assertEquals("Could not write to output file!", e.getMessage());
		}
	}

	@Test
	public void testWrite() throws IOException {
		FileOutputStream mockedFileStream = mock(FileOutputStream.class);
		AccessPrivates.setPrivateField("fileStream", fileWriter, mockedFileStream);
		byte[] exampleBytes = new byte[7];
		AccessPrivates.callPrivateMethodOn("write", fileWriter, exampleBytes);
		verify(mockedFileStream).write(exampleBytes);
	}

	@Test
	public void testExtractOutputList() {
		Builder builder = Bundle.newBuilder();
		Output emptyOutput = Output.newBuilder().build();
		int messageCount = 10;
		for (int i = 0; i < messageCount; i++) {
			builder.addMessage(MpiMessage.newBuilder().setOutput(emptyOutput));
		}
		@SuppressWarnings("unchecked")
		List<Output> outputList = (List<Output>) AccessPrivates.callPrivateMethodOn("extractOutputList", fileWriter,
				builder.build());
		for (int i = 0; i < messageCount; i++) {
			assertEquals(emptyOutput, outputList.get(i));
		}
	}

	@Test
	public void testUpdateAndAddNewHeadersToOutput() {
		HashMap<String, Boolean> spyHeadersWrittenForAgent = spy(new HashMap<String, Boolean>());
		AccessPrivates.setPrivateField("headersWrittenForAgent", fileWriter, spyHeadersWrittenForAgent);
		AgentType agentClassA = AgentType.newBuilder().setClassName("ClassA").build();
		AgentType agentClassB = AgentType.newBuilder().setClassName("ClassB").build();
		Output outputA = Output.newBuilder().addAgentType(agentClassA).build();
		Output outputB = Output.newBuilder().addAgentType(agentClassB).build();

		AccessPrivates.callPrivateMethodOn("updateAndAddNewHeadersToOutput", fileWriter, outputA);
		AccessPrivates.callPrivateMethodOn("updateAndAddNewHeadersToOutput", fileWriter, outputB);
		AccessPrivates.callPrivateMethodOn("updateAndAddNewHeadersToOutput", fileWriter, outputA);

		verify(spyHeadersWrittenForAgent, times(1)).put("ClassA", true);
		verify(spyHeadersWrittenForAgent, times(1)).put("ClassB", true);
		assertTrue(spyHeadersWrittenForAgent.get("ClassA"));
		assertTrue(spyHeadersWrittenForAgent.get("ClassB"));
	}
}