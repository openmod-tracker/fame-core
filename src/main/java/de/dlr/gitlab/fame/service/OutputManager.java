package de.dlr.gitlab.fame.service;

import java.util.ArrayList;
import java.util.HashMap;
import de.dlr.gitlab.fame.agent.Agent;
import de.dlr.gitlab.fame.mpi.Constants.Tag;
import de.dlr.gitlab.fame.mpi.MpiManager;
import de.dlr.gitlab.fame.protobuf.Input.InputData.OutputParam;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle;
import de.dlr.gitlab.fame.service.input.FileReader;
import de.dlr.gitlab.fame.service.output.Buffer;
import de.dlr.gitlab.fame.service.output.BufferManager;
import de.dlr.gitlab.fame.service.output.OutputSerializer;
import de.dlr.gitlab.fame.service.output.FileWriter;
import de.dlr.gitlab.fame.service.output.Output;
import de.dlr.gitlab.fame.service.output.OutputBuffer;
import de.dlr.gitlab.fame.setup.Setup;
import de.dlr.gitlab.fame.time.TimeStamp;
import de.dlr.gitlab.fame.util.Reflection;
import de.dlr.gitlab.fame.util.Reflection.ReflectionType;

/** Coordinates {@link BufferManager}s on all processes and the {@link OutputSerializer} for output files
 * 
 * @author Christoph Schimeczek */
public class OutputManager extends Service {
	private int centralOutputProcess;
	private OutputSerializer outputSerializer;
	private BufferManager bufferManager = new BufferManager();

	/** Constructs an {@link OutputManager} that uses the specified {@link MpiManager} */
	OutputManager(MpiManager mpi) {
		super(mpi);
	}

	/** Set relevant output parameters */
	void setOutputParameters(OutputParam outputParameters, Setup setup, String inputFileName) {
		centralOutputProcess = outputParameters.getProcess();
		if (mpi.isRank(centralOutputProcess)) {
			outputSerializer = new OutputSerializer(new FileWriter(setup));
			outputSerializer.writeInput(FileReader.read(inputFileName));
		}
		Reflection reflection = new Reflection(ReflectionType.AGENT, setup.getAgentPackages());
		HashMap<Class<? extends Agent>, ArrayList<Enum<?>>> outputColumnLists = reflection
				.findEnumHierarchyAnnotatedWithForSubtypes(Output.class, Agent.class);
		bufferManager.setBufferParameters(outputParameters.getInterval(), outputParameters.getActiveClassNameList(),
				outputColumnLists);
	}

	/** Updates the {@link TimeStamp} corresponding to "current time" */
	void updateTimeStamp(TimeStamp currentTime) {
		bufferManager.setTimeStepOfCurrentTick(currentTime.getStep());
	}

	/** tick {@link Buffer} indices and gather and write data to output files if buffers are full */
	void tickBuffersAndWriteOutData() {
		bufferManager.tick();
		if (bufferManager.isLastTickInInverval()) {
			writeAllBufferDataToFile();
		}
	}

	/** gather output from all processes and write to file at central process */
	private void writeAllBufferDataToFile() {
		Bundle bundledOutputData = gatherOutputData();
		if (mpi.isRank(centralOutputProcess)) {
			outputSerializer.writeBundledOutput(bundledOutputData);
		}
	}

	/** gather output data from all processes at central output process */
	private Bundle gatherOutputData() {
		Bundle bundle = createBundleForOutput(bufferManager.flushAllBuffersToOutputBuilder());
		return mpi.aggregateMessagesAt(bundle, centralOutputProcess, Tag.OUTPUT);
	}

	/** Closes the file output stream after flushing all data to the output file */
	public void closeAll() {
		bufferManager.tick();
		writeAllBufferDataToFile();
		if (outputSerializer != null) {
			outputSerializer.close();
		}
	}

	/** Connect a specified {@link Agent} to an {@link OutputBuffer} via the {@link #bufferManager}
	 * 
	 * @param agent {@link Agent} to set up for output */
	public void connectAgentToOutputBuffer(Agent agent) {
		agent.createOutputBuffer(bufferManager);
	}
}