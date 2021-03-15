package de.dlr.gitlab.fame.service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.log4j.Logger;
import com.google.common.io.Files;
import com.google.protobuf.InvalidProtocolBufferException;
import de.dlr.gitlab.fame.data.TimeSeries;
import de.dlr.gitlab.fame.mpi.Constants;
import de.dlr.gitlab.fame.mpi.MpiManager;
import de.dlr.gitlab.fame.util.Util;
import de.dlr.gitlab.fame.protobuf.Contracts.ProtoContract;
import de.dlr.gitlab.fame.protobuf.Input.InputData;
import de.dlr.gitlab.fame.protobuf.Input.InputData.AgentDao;
import de.dlr.gitlab.fame.protobuf.Input.InputData.OutputParam;
import de.dlr.gitlab.fame.protobuf.Input.InputData.SimulationParam;
import de.dlr.gitlab.fame.protobuf.Input.InputData.TimeSeriesDao;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle;
import de.dlr.gitlab.fame.protobuf.Storage.DataStorage;

/**
 * Reads input files on root and distributes data to other processes
 * 
 * @author Christoph Schimeczek
 */
public class InputManager extends Service {
	public static final String INPUT_FILE_NOT_FOUND = "Could not open input file: ";
	public static final String PARSER_ERROR = "Could not parse input file content.";
	public static final String TIME_SERIES_INDEX_COLLISION = "TimeSeries Index already used: ";
	static Logger logger = Logger.getLogger(InputManager.class);
	private InputData inputData;

	/** Create new InputManager connected to a given {@link MpiManager} */
	InputManager(MpiManager mpi) {
		super(mpi);
	}

	/** Reads given file by name to root's {@link InputData} storage */
	void read(String inputFileName) {
		if (mpi.isRoot()) {
			byte[] inputAsBytes = readFileToByteArray(inputFileName);
			inputData = parseByteInput(inputAsBytes);
		}
	}

	/** @return All content of the specified file as byte array */
	private byte[] readFileToByteArray(String inputFileName) {
		try {
			return Files.toByteArray(new File(inputFileName));
		} catch (IOException e) {
			throw Util.logFatalException(logger, INPUT_FILE_NOT_FOUND + inputFileName);
		}
	}

	/** @return {@link InputData} of given binary representation of {DataStorage} */
	private InputData parseByteInput(byte[] inputAsBytes) {
		try {
			DataStorage dataStorage = DataStorage.parseFrom(inputAsBytes);
			return dataStorage.getInput();
		} catch (InvalidProtocolBufferException e) {
			throw Util.logFatalException(logger, PARSER_ERROR);
		}
	}

	/** Distributes {@link InputData} from root to all other processes */
	void distribute() {
		Bundle bundle = null;
		if (mpi.isRoot()) {
			bundle = createBundleForInput(inputData);
		}
		bundle = mpi.broadcast(bundle, Constants.ROOT);
		inputData = bundle.getMessage(0).getInput();
	}

	/**
	 * Returns {@link OutputParameters} read from input file
	 * 
	 * @return {@link OutputParameters} read from input file
	 */
	OutputParam getOutputParameters() {
		return inputData.getOutput();
	}

	/**
	 * Returns {@link Config} read from input file
	 * 
	 * @return {@link Config} read from input file
	 */
	public SimulationParam getConfig() {
		return inputData.getSimulation();
	}

	/**
	 * Returns an unmodifiable {@link Map} linking {@link TimeSeries} to their ID as specified in the input file
	 * 
	 * @return unmodifiable {@link Map} linking {@link TimeSeries} to their ID as specified in the input file
	 */
	public Map<Integer, TimeSeries> getTimeSeries() {
		HashMap<Integer, TimeSeries> timeSeriesMap = new HashMap<>();
		for (TimeSeriesDao series : inputData.getTimeSeriesList()) {
			TimeSeries timeSeries = new TimeSeries(series);
			Integer id = series.getSeriesId();
			if (timeSeriesMap.containsKey(id)) {
				throw Util.logFatalException(logger, TIME_SERIES_INDEX_COLLISION + id);
			}
			timeSeriesMap.put(id, timeSeries);
		}
		return Collections.unmodifiableMap(timeSeriesMap);
	}

	/**
	 * Returns List of all {@link AgentDao AgentConfigurations} read from protobuf file
	 * 
	 * @return List of all agent configurations read from protobuf file
	 */
	public List<AgentDao> getAgentConfigs() {
		return inputData.getAgentList();
	}

	/**
	 * Returns a List of all {@link ProtoContract}s read from protobuf file
	 * 
	 * @return List of all {@link ProtoContract}s read from protobuf file
	 */
	public ArrayList<ProtoContract> getContractPrototypes() {
		ArrayList<ProtoContract> prototypes = new ArrayList<>();
		prototypes.addAll(inputData.getContractList());
		return prototypes;
	}
}