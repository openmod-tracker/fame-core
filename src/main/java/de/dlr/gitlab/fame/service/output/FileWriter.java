package de.dlr.gitlab.fame.service.output;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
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
 * Manages writing operations of output data to file
 * 
 * @author Christoph Schimeczek
 */
public class FileWriter {
	public static final String ILLEGAL_PATH = "Could not create output file!";
	public static final String WRITE_FAILED = "Could not write to output file!";
	public static final String CLOSE_FAILED = "Could not close output file!";
	public static final String INPUT_READ_FAILED = "Could not parse input file!";
	
	private final String TIME_STAMP = getCurrentTimeStamp();
	private final FileOutputStream fileStream;
	private final HashMap<String, Boolean> headersWrittenForAgent = new HashMap<>();
	private final Builder dataStorageBuilder = DataStorage.newBuilder();
	private final Output.Builder outputBuilder = Output.newBuilder();

	/** @return {@link String} representing the wall-time in human readable format */
	private static String getCurrentTimeStamp() {
		SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MMM-dd_HH-mm-ss");
		return sdfDate.format(new Date());
	}

	/** Constructs a {@link FileWriter} writing to the specified path with the given file name prefix */
	public FileWriter(String outFilePath, String fileNamePrefix, boolean useTimeStamp) {
		String fileName = createFileNameWithPath(outFilePath, fileNamePrefix, useTimeStamp);
		try {
			this.fileStream = new FileOutputStream(fileName);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
			throw new RuntimeException(ILLEGAL_PATH);
		}
	}

	/** @return {@link String} representing the file name and its path based on the specified file path */
	private String createFileNameWithPath(String outFilePath, String fileNamePrefix, boolean useTimeStamp) {
		String fileName = outFilePath + "/" + fileNamePrefix;
		if (useTimeStamp) {
			fileName += "." + TIME_STAMP;
		}
		return fileName + ".pb";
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
			e.printStackTrace();
			throw new RuntimeException(WRITE_FAILED);
		}
	}

	/** Closes the associated file stream */
	public void close() {
		try {
			fileStream.close();
		} catch (IOException e) {
			e.printStackTrace();
			throw new RuntimeException(CLOSE_FAILED);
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
			throw new RuntimeException(INPUT_READ_FAILED);
		}		
		DataStorage dataStorage = dataStorageBuilder.build();
		write(dataStorage.toByteArray());
	}
}