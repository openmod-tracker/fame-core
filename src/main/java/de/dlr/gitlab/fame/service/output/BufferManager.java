package de.dlr.gitlab.fame.service.output;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import de.dlr.gitlab.fame.agent.Agent;
import de.dlr.gitlab.fame.protobuf.Services.Output;
import de.dlr.gitlab.fame.protobuf.Services.Output.AgentType;
import de.dlr.gitlab.fame.protobuf.Services.Output.AgentType.Field;
import de.dlr.gitlab.fame.protobuf.Services.Output.Builder;
import de.dlr.gitlab.fame.protobuf.Services.Output.Series;
import de.dlr.gitlab.fame.protobuf.Services.Output.Series.Line;
import de.dlr.gitlab.fame.protobuf.Services.Output.Series.Line.Column;
import de.dlr.gitlab.fame.service.Scheduler;

/**
 * Manages all local output {@link Buffer}s and their storage operations
 * 
 * @author Christoph Schimeczek
 */
public class BufferManager {
	static Logger logger = LoggerFactory.getLogger(BufferManager.class);
	private int outputIntervall;
	private List<String> activeClasses;
	private HashMap<Class<? extends Agent>, ArrayList<Enum<?>>> outputColumnLists;
	private ArrayList<OutputBuffer> buffers = new ArrayList<>();
	private long[] timeStepOfBufferedTick;
	private HashMap<String, ArrayList<String>> channelHeaders = new HashMap<>();
	private AgentType.Builder agentBuilder = AgentType.newBuilder();
	private AgentType.Field.Builder fieldBuilder = Field.newBuilder();
	private Series.Builder seriesBuilder = Series.newBuilder();
	private Line.Builder lineBuilder = Line.newBuilder();
	private Column.Builder columnBuilder = Column.newBuilder();

	/**
	 * Set buffering parameters
	 * 
	 * @param outputInterval
	 *          number of ticks passing between synchronising {@link OutputBuffer}s and disc writing operations
	 * @param activeClasses
	 *          {@link List} of {@link String}s with class names, whose output will be written to file<br>
	 *          if <code>null</code>, <b>all</b> available {@link Buffer}s will write to disc
	 * @param outputColumnLists
	 *          map of agent classes to their respective output column {@link Enum}s 
	 */
	public void setBufferParameters(int outputInterval, List<String> activeClasses,
			HashMap<Class<? extends Agent>, ArrayList<Enum<?>>> outputColumnLists) {
		this.activeClasses = activeClasses;
		this.outputIntervall = outputInterval;
		this.timeStepOfBufferedTick = new long[outputInterval];
		this.outputColumnLists = outputColumnLists;
	}

	/**
	 * Register a class instance via class name, agentId and column enum
	 * 
	 * @param classType
	 *          type of class of the registering agent
	 * @param agentId
	 *          of the registering agent
	 * 
	 * @return an OutputBuffer which may be fed with data if the column enum is not null
	 */
	public OutputBuffer createBuffer(Class<?> classType, long agentId) {
		ArrayList<Enum<?>> columnList = outputColumnLists.get(classType);
		String className = classType.getSimpleName();
		if (columnList == null || columnList.isEmpty()) {
			logger.warn("AgentType " + className + " misses entries for output columns.");
			return null;
		}
		storeColumnNamesForClass(className, columnList);

		OutputBuffer newBuffer;
		if (isActive(className)) {
			newBuffer = new Buffer(className, agentId, outputIntervall, columnList);
		} else {
			newBuffer = new DummyBuffer(className, agentId, columnList.size());
			logger.info("Output for AgentType " + className + " suppressed by config.");
		}
		buffers.add(newBuffer);
		return newBuffer;
	}

	/** saves output columns names for the specified class */
	private void storeColumnNamesForClass(String className, ArrayList<Enum<?>> columnList) {
		if (!channelHeaders.containsKey(className)) {
			ArrayList<String> headers = new ArrayList<>();
			for (Enum<?> entry : columnList) {
				headers.add(entry.name());
			}
			channelHeaders.put(className, headers);
		}
	}

	/** @return true if the specified class is on the list of classes with activated output */
	private boolean isActive(String agentTypeName) {
		return activeClasses == null || activeClasses.size() == 0 || activeClasses.contains(agentTypeName);
	}

	/**
	 * to be called by {@link Scheduler} immediately before scheduling the agent actions: saves time step of simulation associated with current
	 * bufferIndex
	 * 
	 * @param timeStep
	 *          the current time step of the simulation
	 */
	public void setTimeStepOfCurrentTick(long timeStep) {
		timeStepOfBufferedTick[Buffer.getBufferIndex()] = timeStep;
	}

	/**
	 * Returns content of all connected buffers, clears all buffers, resets buffer index to 0
	 * 
	 * @return content of all connected buffers as {@link Builder} for a {@link Output}-Protobuf
	 */
	public Builder flushAllBuffersToOutputBuilder() {
		Builder outputBuilder = Output.newBuilder();
		outputBuilder.addAllAgentType(getAgentTypeList());
		outputBuilder.addAllSeries(getSeriesList());

		clearAllBuffers();
		Buffer.setBufferIndex(0);
		return outputBuilder;
	}

	/** @return ArrayList of {@link AgentType} containing the column names for all local agent types with active output */
	private ArrayList<AgentType> getAgentTypeList() {
		ArrayList<AgentType> agentTypes = new ArrayList<>();
		for (Entry<String, ArrayList<String>> entry : channelHeaders.entrySet()) {
			String className = entry.getKey();
			if (isActive(className)) {
				agentTypes.add(buildProtobufForHeaders(className, entry.getValue()));
			}
		}
		return agentTypes;
	}

	/**
	 * @return {@link AgentType} header definition based on given className and columnNames using {@link #agentBuilder} & {@link #fieldBuilder}
	 */
	private AgentType buildProtobufForHeaders(String className, ArrayList<String> columnNames) {
		agentBuilder.clear().setClassName(className);
		for (int fieldId = 0; fieldId < columnNames.size(); fieldId++) {
			fieldBuilder.clear().setFieldId(fieldId).setFieldName(columnNames.get(fieldId));
			agentBuilder.addField(fieldBuilder.build());
		}
		return agentBuilder.build();
	}

	/** creates an ArrayList of {@link Series} containing the data of all active buffers */
	private ArrayList<Series> getSeriesList() {
		ArrayList<Series> seriesList = new ArrayList<>();
		int bufferIndex = Buffer.getBufferIndex();
		for (OutputBuffer buffer : buffers) {
			if (isActive(buffer.getClassName())) {
				seriesList.add(buildSeries(buffer, bufferIndex));
			}
		}
		return seriesList;
	}

	/** @return {@link Series} of output data from the specified buffer and given number of data rows */
	private Series buildSeries(OutputBuffer buffer, int storedElementCount) {
		String className = buffer.getClassName();
		seriesBuilder.clear().setClassName(className).setAgentId(buffer.getAgentId());

		int columnCount = channelHeaders.get(className).size();
		for (int index = 0; index < storedElementCount; index++) {
			lineBuilder.clear().setTimeStep(timeStepOfBufferedTick[index]);
			double[] fieldValues = buffer.getValues(index);
			boolean lineHasEntry = false;
			for (int fieldId = 0; fieldId < columnCount; fieldId++) {
				double fieldValue = fieldValues[fieldId];
				if (!Double.isNaN(fieldValue)) {
					columnBuilder.clear().setFieldId(fieldId).setValue(fieldValues[fieldId]);
					lineBuilder.addColumn(columnBuilder);
					lineHasEntry = true;
				}
			}
			if (lineHasEntry) {
				seriesBuilder.addLine(lineBuilder);
			}
		}
		return seriesBuilder.build();
	}

	/** clears all associated buffers */
	private void clearAllBuffers() {
		for (OutputBuffer buffer : buffers) {
			buffer.clear();
		}
	}

	/** increases {@link Buffer#bufferIndex} by one */
	public void tick() {
		Buffer.setBufferIndex(Buffer.getBufferIndex() + 1);
	}

	/**
	 * Returns true if the managed buffers are filled after this tick
	 * 
	 * @return true if {@link #outputIntervall} ticks have passed since the last {@link #flushAllBuffersToOutputBuilder() flush}
	 */
	public boolean isLastTickInInverval() {
		return Buffer.getBufferIndex() == outputIntervall;
	}
}