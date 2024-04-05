package de.dlr.gitlab.fame.setup;

import de.dlr.gitlab.fame.mpi.MpiFacade;
import de.dlr.gitlab.fame.mpi.MpiFacade.MpiMode;
import de.dlr.gitlab.fame.mpi.MpiInstantiator;
import de.dlr.gitlab.fame.mpi.MpiManager;
import de.dlr.gitlab.fame.service.InputManager;
import de.dlr.gitlab.fame.service.Simulator;
import picocli.CommandLine;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

/** Main class to load setup and execute FAME
 * 
 * @author Christoph Schimeczek */
public class FameRunner implements Runnable {
	@Parameters(paramLabel = "MpiArgs",
			description = "3 positional arguments to specify when PARALLEL mode is used (<myrank> <conf_file> <device_name>)") String[] mpiArgs;

	@Option(names = {"-h", "--help"}, usageHelp = true,
			description = "show a help message") private boolean helpRequested = false;

	@Option(names = {"-m", "--mode"},
			description = "select execution mode: [SINGLE_CORE(default), PARALLEL]") private MpiMode mode = MpiMode.SINGLE_CORE;

	@Option(names = {"-s", "--setup"},
			description = "path to fame setup file") private String pathToSetup = "./fameSetup.yaml";

	@Option(names = {"-f", "--file"}, required = true,
			description = "path to input protobuf file") private String pathToInputFile;

	/** execute FAME
	 * 
	 * @param args arguments for MPI and named options */
	public static void main(String[] args) {
		int exitCode = new CommandLine(new FameRunner()).execute(args);
		System.exit(exitCode);
	}

	@Override
	public void run() {
		MpiFacade mpi = MpiInstantiator.getMpi(mode);
		mpi.initialise(mpiArgs);

		MpiManager mpiManager = new MpiManager(mpi);
		Setup setup = loadAndDistributeSetup(mpiManager, pathToSetup);
		InputManager inputManager = loadAndDistributeInputData(mpiManager, pathToInputFile);

		Simulator simulator = new Simulator(mpiManager, inputManager, setup);
		simulator.warmUp();
		simulator.run();

		mpi.finalize();
	}

	/** Loads simulation Setup from file and distributes it among all nodes
	 * 
	 * @param mpi {@link MpiManager} to organise data exchange between nodes
	 * @param pathToSetup file to be read
	 * @return {@link Setup} loaded from file */
	public static Setup loadAndDistributeSetup(MpiManager mpi, String pathToSetup) {
		SetupManager setupManager = new SetupManager(mpi);
		setupManager.rootLoadSetup(pathToSetup);
		setupManager.distributeSetup();
		return setupManager.getSetup();
	}

	/** Create InputManager that loads input data from file and distributes them among other nodes' InputManagers
	 * 
	 * @param mpi {@link MpiManager} to organise data exchange between nodes
	 * @param pathToInputFile file to be read
	 * @return {@link InputManager} created and loaded with input data */
	public static InputManager loadAndDistributeInputData(MpiManager mpi, String pathToInputFile) {
		InputManager inputManager = new InputManager(mpi);
		inputManager.read(pathToInputFile);
		inputManager.distribute();
		return inputManager;
	}
}