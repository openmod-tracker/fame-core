package de.dlr.gitlab.fame.service.output;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle.Builder;
import de.dlr.gitlab.fame.protobuf.Mpi.MpiMessage;
import de.dlr.gitlab.fame.protobuf.Services.Output;
import de.dlr.gitlab.fame.protobuf.Services.Output.AgentType;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;

public class FileWriterTest {
	private final String illegalPath = "KK:/illegal/path/";
	public static final String workingPath = "./src/test/resources/toBeDeleted";
	private final String fileNamePrefix = "test";
	private FileWriter fileWriter;

	@Before
	public void setup() {
		this.fileWriter = new FileWriter(workingPath, fileNamePrefix, true);
	}

	@Test
	public void testFileWriterIllegalPath() {
		try {
			new FileWriter(illegalPath, fileNamePrefix, true);
			fail("Exception expexted.");
		} catch (RuntimeException e) {
			assertEquals("Could not create output file!", e.getMessage());
		}
	}

	@Test
	public void testFileWriterHasStream() {
		FileOutputStream fos = (FileOutputStream) AccessPrivates.getPrivateFieldOf("fileStream", fileWriter);
		assertNotNull(fos);
	}

	@Test
	public void testCloseFail() throws IOException {
		FileOutputStream mockedFileStream = mock(FileOutputStream.class);
		AccessPrivates.setPrivateField("fileStream", fileWriter, mockedFileStream);
		doThrow(new IOException("")).when(mockedFileStream).close();

		try {
			fileWriter.close();
			fail("Exception expected.");
		} catch (RuntimeException e) {
			assertEquals("Could not close output file!", e.getMessage());
		}
	}

	@Test
	public void testClose() throws IOException {
		FileOutputStream mockedFileStream = mock(FileOutputStream.class);
		AccessPrivates.setPrivateField("fileStream", fileWriter, mockedFileStream);
		fileWriter.close();
		verify(mockedFileStream).close();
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