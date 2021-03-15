package de.dlr.gitlab.fame.setup;

import de.dlr.gitlab.fame.mpi.MpiFacade;
import de.dlr.gitlab.fame.service.Simulator;

/**
 * Main class to load setup and execute FAME
 * 
 * @author Christoph Schimeczek
 */
public class FameRunner {
	/**
	 * execute FAME
	 * 
	 * @param args
	 *          arguments for MPI and path/to/protobuf/input/file.pb
	 */
	public static void main(String[] args) {
		MpiFacade mpi = MpiFacade.getMpi();
		String[] programArgs = mpi.initialise(args);

		Simulator simulator = new Simulator(mpi, programArgs[0]);
		simulator.warmUp();
		simulator.run();

		mpi.finalize();
	}
}