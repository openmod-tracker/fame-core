// SPDX-FileCopyrightText: 2024 German Aerospace Center <amiris@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.setup;

import de.dlr.gitlab.fame.mpi.MpiFacade;
import de.dlr.gitlab.fame.mpi.MpiFacade.MpiMode;
import de.dlr.gitlab.fame.mpi.MpiInstantiator;
import de.dlr.gitlab.fame.mpi.MpiManager;
import de.dlr.gitlab.fame.protobuf.Model.ModelData.JavaPackages;
import de.dlr.gitlab.fame.service.InputManager;
import de.dlr.gitlab.fame.service.Simulator;
import picocli.CommandLine;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

/** Main class to load setup and execute FAME
 * 
 * @author Christoph Schimeczek */
public class FameRunner implements Runnable {
	@Option(names = {"-h", "--help"}, usageHelp = true,
			description = "show a help message") private boolean helpRequested = false;

	@Parameters(paramLabel = "MpiArgs",
			description = "3 positional arguments to specify when PARALLEL mode is used (<myrank> <conf_file> <device_name>)") String[] mpiArgs;

	@Option(names = {"-m", "--mode"},
			description = "select execution mode: [SINGLE_CORE(default), PARALLEL]") private MpiMode mode = MpiMode.SINGLE_CORE;

	@Option(names = {"-s", "--setup"},
			description = "path to fame setup file") private String pathToSetup = "./fameSetup.yaml";

	@Option(names = {"-f", "--file"}, required = true,
			description = "path to input protobuf file") private String pathToInputFile;

	/** execute FAME
	 * 
	 * @param arguments for MPI and named options */
	public static void main(String[] arguments) {
		int exitCode = new CommandLine(new FameRunner()).execute(arguments);
		System.exit(exitCode);
	}

	@Override
	public void run() {
		MpiFacade mpi = MpiInstantiator.getMpi(mode);
		mpi.initialise(mpiArgs);

		MpiManager mpiManager = new MpiManager(mpi);
		InputManager inputManager = loadAndDistributeInputData(new InputManager(mpiManager), pathToInputFile);
		Setup setup = loadAndDistributeSetup(new SetupManager(mpiManager), pathToSetup, inputManager.getPackageNames());

		Simulator simulator = new Simulator(mpiManager, inputManager, setup);
		simulator.warmUp();
		simulator.run();

		mpi.finalize();
	}

	/** Use given setup manager to load simulation setup from file and distribute it among all nodes
	 * 
	 * @param setupManager {@link SetupManager} to load and distribute simulation setup
	 * @param pathToSetup file to be read
	 * @return {@link Setup} loaded from file */
	public static Setup loadAndDistributeSetup(SetupManager setupManager, String pathToSetup, JavaPackages packages) {
		setupManager.loadSetup(pathToSetup);
		setupManager.updatePackageNames(packages);
		return setupManager.distributeSetup();
	}

	/** Use given input manager to load input data from file and distribute them among all nodes
	 * 
	 * @param inputManager {@link InputManager} to load and distribute the data
	 * @param pathToInputFile file to be read
	 * @return {@link InputManager} created and loaded with input data */
	public static InputManager loadAndDistributeInputData(InputManager inputManager, String pathToInputFile) {
		inputManager.read(pathToInputFile);
		inputManager.distribute();
		return inputManager;
	}
}