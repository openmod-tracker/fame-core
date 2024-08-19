// SPDX-FileCopyrightText: 2024 German Aerospace Center <amiris@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.setup;

import java.util.Arrays;
import java.util.List;
import de.dlr.gitlab.fame.mpi.MpiFacade.MpiMode;
import de.dlr.gitlab.fame.setup.Cli.Defaults;
import de.dlr.gitlab.fame.setup.Cli.Help;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

/** Unpacks command line arguments and associates them with a parameter in this class. If a parameter is not given, its default is
 * used. Standard defaults from {@link Cli} are used but can be overridden with a .properties file.
 * 
 * @author Christoph Schimeczek */
public class Setup implements Runnable {
	@Option(names = {"-h", "--help"}, usageHelp = true, description = Help.HELP) private boolean helpRequested = false;

	@Parameters(paramLabel = "mpi-args", description = Help.MPI_ARGS, hidden = true) String[] mpiArgs = Defaults.MPI_ARGS;

	@Option(names = {"-m", "--mpi-mode"}, description = Help.MPI_MODE) private MpiMode mpiMode = Defaults.MPI_MODE;

	@Option(names = {"-f", "--input-file"}, description = Help.INPUT_FILE) private String inputFile = Defaults.INPUT_FILE;

	@Option(names = {"-d", "--hierarchy-depth"}, description = Help.HIERARCHY_DEPTH,
			hidden = true) private int hierarchyDepth = Defaults.HIERARCHY_DEPTH;

	@Option(names = {"-p", "--output-path"},
			description = Help.OUTPUT_PATH) private String outputPath = Defaults.OUTPUT_PATH;

	@Option(names = {"-o", "--output-file"},
			description = Help.OUTPUT_FILE) private String outputFile = Defaults.OUTPUT_FILE;

	@Option(names = {"-t", "--add-timestamp"},
			description = Help.ADD_TIMESTAMP) private boolean addTimeStamp = Defaults.ADD_TIMESTAMP;

	@Option(names = {"-c", "--output-complex"},
			description = Help.OUTPUT_COMPLEX) private boolean outputComplex = Defaults.OUTPUT_COMPLEX;

	@Option(names = {"-n", "--output-interval"}, description = Help.OUTPUT_INTERVAL,
			hidden = true) private int outputInterval = Defaults.OUTPUT_INTERVAL;

	@Option(names = {"-a", "--output-agents"}, split = ",",
			description = Help.OUTPUT_AGENTS) private List<String> outputAgents = Defaults.OUTPUT_AGENTS;

	@Option(names = {"-x", "--track-exchange"},
			description = Help.TRACK_EXCHANGE) private boolean trackExchange = Defaults.TRACK_EXCHANGE;

	@Option(names = {"-r", "--track-runtime"},
			description = Help.TRACK_RUNTIME) private boolean trackRuntime = Defaults.TRACK_RUNTIME;

	@Override
	public void run() {}

	public boolean isHelpRequested() {
		return helpRequested;
	}

	public String[] getMpiArgs() {
		return mpiArgs;
	}

	public MpiMode getMpiMode() {
		return mpiMode;
	}

	public String getInputFile() {
		return inputFile;
	}

	public int getHierarchyDepth() {
		return hierarchyDepth;
	}

	public String getOutputPath() {
		return outputPath;
	}

	public String getOutputFile() {
		return outputFile;
	}

	public boolean isAddTimeStamp() {
		return addTimeStamp;
	}

	public boolean isOutputComplex() {
		return outputComplex;
	}

	public int getOutputInterval() {
		return outputInterval;
	}

	public List<String> getOutputAgents() {
		return outputAgents;
	}

	public boolean isTrackExchange() {
		return trackExchange;
	}

	public boolean isTrackRuntime() {
		return trackRuntime;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("helpRequested: ").append(helpRequested).append("; ");
		builder.append("mpiArgs: ").append(Arrays.toString(mpiArgs)).append("; ");
		builder.append("mpiMode: ").append(mpiMode).append(";");
		builder.append("inputFile: ").append(inputFile).append(";");
		builder.append("hierarchyDepth: ").append(hierarchyDepth).append(";");
		builder.append("outputPath: ").append(outputPath).append(";");
		builder.append("outputFile: ").append(outputFile).append(";");
		builder.append("addTimeStamp: ").append(addTimeStamp).append(";");
		builder.append("outputComplex: ").append(outputComplex).append(";");
		builder.append("outputInterval: ").append(outputInterval).append(";");
		builder.append("outputAgents: ").append(outputAgents).append(";");
		builder.append("trackExchange: ").append(trackExchange).append(";");
		builder.append("trackRuntime: ").append(trackRuntime).append(";");
		return builder.toString();
	}
}