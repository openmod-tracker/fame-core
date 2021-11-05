package de.dlr.gitlab.fame.mpi;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import de.dlr.gitlab.fame.mpi.MpiFacade.MpiMode;
import de.dlr.gitlab.fame.util.Util;
import mpi.MPI;
import mpi.Request;

/** Serves as facade to the {@link MPI MessagePassingInterface(MPI)};<br>
 * call function {@link #getMpi(MpiMode)} to get the correct implementation of MPI depending on your system variables
 *
 * @author Christoph Schimeczek */
public abstract class MpiFacade {
	public enum MpiMode {
		/** Use MPI to run simulations one or more processes */
		PARALLEL,
		/** Use no MPI at all and run simulations on one process only */
		SINGLE_CORE,
		/** For testing purposes only */
		NOT_IMPLEMENTED
	};

	protected static final Logger logger = LoggerFactory.getLogger(MpiFacade.class);
	public static final String MPI_MODE_NAME_ERROR = "Unrecognized MPI mode argument: ";
	public static final String MPI_MODE_MISSING = "MPI mode argument not implemented: ";
	public static final String NOT_INITIALISED = "Cannot get Rank/Size - MPI not yet initialised!";

	protected int rank = Integer.MIN_VALUE;
	protected int size = Integer.MIN_VALUE;

	/** Get an abstract MPI representation matching the given {@link MpiMode}
	 * 
	 * @param mpiMode parallel or sequential simulation execution
	 * @return matching {@link MpiFacade} implementation */
	public static MpiFacade getMpi(MpiMode mpiMode) {
		switch (mpiMode) {
			case PARALLEL:
				return new MpjExpressFacade();
			case SINGLE_CORE:
				return new NoMpiFacade();
			default:
				throw Util.logFatalException(logger, MPI_MODE_MISSING + mpiMode);
		}
	}

	/** Initialises MPI
	 * 
	 * @param args Parameter for MPI and main program
	 * @return Parameters for main program */
	public final String[] initialise(String[] args) {
		String[] mainProgramArguments = init(args);
		rank = rank();
		size = size();
		return mainProgramArguments;
	}

	/** Initialises MPI, extracts MPI command line arguments and returns remaining main program arguments
	 * 
	 * @param args all command line arguments
	 * @return main program arguments */
	protected abstract String[] init(String[] args);

	/** @return Rank of this process in {@link MPI#COMM_WORLD} */
	protected abstract int rank();

	/** @return number of processes in {@link MPI#COMM_WORLD} */
	protected abstract int size();

	/** Finalises MPI */
	public abstract void finalize();

	/** Copies an array of Bytes from source process to all other processes
	 * 
	 * @param data byte array to be copied
	 * @param source processID hosting the original byte array
	 * @return On all processes: The copied byte array */
	public abstract byte[] broadcastBytes(byte[] data, int source);

	/** Sends an array of Bytes to the specified target process with given tag; <br>
	 * This method <b>blocks</b>, does not return until the receiver has accepted the message.
	 * 
	 * @param data byte array to be send
	 * @param target processID to receive the data
	 * @param tag data stream identifier */
	public abstract void sendBytesTo(byte[] data, int target, int tag);

	/** Receive an array of Bytes with a given tag
	 * 
	 * @param tag data stream identifier
	 * @return received byte array */
	public abstract byte[] receiveBytesWithTag(int tag);

	/** Sends an array of Bytes to the specified target process with given tag; <br>
	 * This method <b>does not block</b>, i.e. returns immediately after dispatching the data, not confirming its receival.
	 * 
	 * @param data byte array to be send
	 * @param target processID to receive the data
	 * @param tag data stream identifier
	 * @return Request object that allows querying the status of the transmission */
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