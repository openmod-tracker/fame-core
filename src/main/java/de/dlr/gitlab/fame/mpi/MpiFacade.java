package de.dlr.gitlab.fame.mpi;

import org.apache.log4j.Logger;
import de.dlr.gitlab.fame.util.Util;
import mpi.MPI;
import mpi.Request;

/** Serves as facade to the {@link MPI MessagePassingInterface(MPI)};<br>
 * call function {@link #getMpi()} to get the correct implementation of MPI depending on your system variables
 *
 * @author Christoph Schimeczek */
public abstract class MpiFacade {
	static enum MpiMode {
		/** Uses MPJ-Express to run one or more processes */
		MPJ,
		/** Uses no MPI at all and runs on one process only */
		SINGLE_CORE,
		/** For testing purposes*/
		NOT_IMPLEMENTED
	};

	private static final MpiMode mpiMode = getMpiMode();
	protected static final Logger logger = Logger.getLogger(MpiFacade.class);
	public static final String MPI_MODE_NAME_ERROR = "Unrecognized MPI mode argument: ";
	public static final String MPI_MODE_MISSING = "MPI mode argument not implemented: ";
	public static final String NOT_INITIALISED = "Cannot get Rank/Size - MPI not yet initialised!";

	protected int rank = Integer.MIN_VALUE;
	protected int size = Integer.MIN_VALUE;

	private static MpiMode getMpiMode() {
		String mpiModeName = System.getProperty("mpiMode");
		MpiMode myMpiMode;
		if (mpiModeName == null || mpiModeName.isEmpty()) {
			myMpiMode = MpiMode.SINGLE_CORE;
		} else {
			try {
				myMpiMode = MpiMode.valueOf(mpiModeName.toUpperCase());
			} catch (IllegalArgumentException e) {
				throw Util.logFatalException(logger, MPI_MODE_NAME_ERROR + mpiModeName);
			}
		}
		return myMpiMode;
	}

	/** Use this function to get
	 * 
	 * @return {@link MpiFacade} implementation matching system settings of {@link MpiMode} */
	public static MpiFacade getMpi() {
		switch (mpiMode) {
			case MPJ:
				return new MpjExpressFacade();
			case SINGLE_CORE:
				return new NoMpiFacade();
			default:
				throw Util.logFatalException(logger, MPI_MODE_MISSING + mpiMode);
		}
	}

	/** Initialises MPI
	 * 
	 * @param args
	 *          Parameter for MPI and main program
	 * @return Parameters for main program */
	public final String[] initialise(String[] args) {
		String[] mainProgramArguments = init(args);
		rank = rank();
		size = size();
		return mainProgramArguments;
	}

	/** Initialises MPI
	 * 
	 * @return main program arguments */
	protected abstract String[] init(String[] args);

	/** @return Rank of this process in {@link MPI#COMM_WORLD} */
	protected abstract int rank();

	/** @return number of processes in {@link MPI#COMM_WORLD} */
	protected abstract int size();

	/** Finalises MPI */
	public abstract void finalize();

	/** Copies an array of {@link Byte} from source process to all other processes
	 * 
	 * @return On all processes: The copied byte array */
	public abstract byte[] broadcastBytes(byte[] data, int source);

	/** Sends an array of {@link Byte} to the specified target process with given tag*/
	public abstract void sendBytesTo(byte[] data, int target, int tag);

	public abstract byte[] receiveBytesWithTag(int tag);
	
	public abstract Request iSendBytesTo(byte[] data, int target, int tag); 
	
	/** @return MPI rank of this process */
	public int getRank() {
		if (rank == Integer.MIN_VALUE) {
			throw Util.logFatalException(logger, NOT_INITIALISED);
		}
		return rank;
	}

	/** @return Number of MPI processes */
	public int getSize() {
		if (size == Integer.MIN_VALUE) {
			throw Util.logFatalException(logger, NOT_INITIALISED);
		}
		return size();
	}
}