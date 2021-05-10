package de.dlr.gitlab.fame.service.output;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;
import com.google.common.io.Files;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle;
import de.dlr.gitlab.fame.protobuf.Mpi.MpiMessage;
import de.dlr.gitlab.fame.protobuf.Services.Output;
import de.dlr.gitlab.fame.protobuf.Services.Output.AgentType;
import de.dlr.gitlab.fame.protobuf.Storage.DataStorage;
import de.dlr.gitlab.fame.protobuf.Storage.DataStorage.Builder;

/**
 * Manages writing operations of output data to file stream
 * 
 * @author Christoph Schimeczek
 */
public class FileWriter {
	public static final String WRITE_FAILED = "Could not write to output file!";
	public static final String CLOSE_FAILED = "Could not close output file!";
	public static final String INPUT_READ_FAILED = "Could not parse input file: ";
	
	private final FileOutputStream fileStream;
	private final HashMap<String, Boolean> headersWrittenForAgent = new HashMap<>();
	private final Builder dataStorageBuilder = DataStorage.newBuilder();
	private final Output.Builder outputBuilder = Output.newBuilder();


	/** Constructs a {@link FileWriter} writing to the specified path with the given file name prefix */
	public FileWriter(FileOutputStream fileStream) {
		this.fileStream = fileStream;
	}

	/** Writes all output data from this bundle to file */
	public void writeBundledOutput(Bundle bundledOutputData) {
		dataStorageBuilder.clear();
		outputBuilder.clear();
		List<Output> outputs = extractOutputList(bundledOutputData);
		for (Output output : outputs) {
			updateAndAddNewHeadersToOutput(output);
			outputBuilder.addAllSeries(output.getSeriesList());
		}
		dataStorageBuilder.setOutput(outputBuilder);
		DataStorage dataStorage = dataStorageBuilder.build();
		write(dataStorage.toByteArray());
	}

	/** @return List of {@link Output} protobuf extracted from given {@link Bundle} of messages */
	private List<Output> extractOutputList(Bundle bundledOutputData) {
		return bundledOutputData
		 .getMessageList()
		 .stream()
		 .map(MpiMessage::getOutput)
		.collect(Collectors.toList());
	}
	
	/** adds new {@link AgentType headers} to {@link #dataStorageBuilder} and marks them as written in {@link #headersWrittenForAgent} */
	private void updateAndAddNewHeadersToOutput(Output output) {
		for (AgentType agentType : output.getAgentTypeList()) {
			String className = agentType.getClassName();
			if (!headersWrittenForAgent.containsKey(className)) {
				outputBuilder.addAgentType(agentType);
				headersWrittenForAgent.put(className, true);
			}
		}
	}

	/** Writes an array of bytes to {@link #fileStream} */
	private void write(byte[] bytes) {
		try {
			fileStream.write(bytes);
		} catch (IOException e) {
			throw new RuntimeException(WRITE_FAILED, e);
		}
	}

	/** Closes the associated file stream */
	public void close() {
		try {
			fileStream.close();
		} catch (IOException e) {
			throw new RuntimeException(CLOSE_FAILED, e);
		}
	}

	/** Reads given input file and writes its content to the output */
	public void writeInputFromFile(String inputFileName) {
		dataStorageBuilder.clear();
		try {
			byte[] inputAsBytes = Files.toByteArray(new File(inputFileName));
			DataStorage dataStorage = DataStorage.parseFrom(inputAsBytes);
			dataStorageBuilder.setInput(dataStorage.getInput());
		} catch (IOException e) {
			throw new RuntimeException(INPUT_READ_FAILED + inputFileName, e);
		}		
		DataStorage dataStorage = dataStorageBuilder.build();
		write(dataStorage.toByteArray());
	}
}