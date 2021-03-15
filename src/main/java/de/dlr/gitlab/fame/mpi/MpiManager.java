package de.dlr.gitlab.fame.mpi;

import java.util.ArrayList;
import org.apache.log4j.Logger;
import com.google.protobuf.InvalidProtocolBufferException;
import de.dlr.gitlab.fame.mpi.Constants.Tag;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle.Builder;
import de.dlr.gitlab.fame.protobuf.Mpi.MpiMessage;
import de.dlr.gitlab.fame.util.Util;
import mpi.Request;

/**
 * Manages all communication via MPI between processes
 * 
 * @author Christoph Schimeczek
 */
public class MpiManager {
	public static final String PARSER_ERROR = "Unable to parse message bundle - data corruption during transmission occured.";
	private final Logger logger = Logger.getLogger(MpiManager.class);
	private final MpiFacade mpi;
	protected final int rank;
	protected final int processCount;
	private Builder bundleBuilder = Bundle.newBuilder();

	/** Construct a {@link MpiManager} */
	public MpiManager(MpiFacade mpi) {
		this.mpi = mpi;
		this.rank = mpi.getRank();
		this.processCount = mpi.getSize();

		if (isRoot()) {
			System.out.println("Starting up " + processCount + " processes.");
		}
	}

	/**
	 * Returns true if the process is the MPI root process
	 * 
	 * @return true if the process is the MPI root process
	 */
	public boolean isRoot() {
		return rank == Constants.ROOT;
	}

	/**
	 * Returns true if the process has the specified MPI rank
	 * 
	 * @return true if the process has the specified MPI rank
	 */
	public boolean isRank(int rank) {
		return this.rank == rank;
	}

	/**
	 * Returns the MPI process rank
	 * 
	 * @return the MPI process rank
	 */
	public int getRank() {
		return rank;
	}

	/**
	 * Returns the total number of MPI processes
	 * 
	 * @return total number of MPI processes
	 */
	public int getProcessCount() {
		return processCount;
	}

	/**
	 * sends a {@link Bundle} of {@link MpiMessage MpiMessages} from the source process to all other processes
	 * 
	 * @return the transmitted (source) / received Bundle (other processes)
	 */
	public Bundle broadcast(Bundle bundle, int source) {
		if (processCount > 1) {
			byte[] bytes = null;
			if (rank == source) {
				bytes = bundle.toByteArray();
			}
			bytes = mpi.broadcastBytes(bytes, source);
			if (rank != source) {
				bundle = parseBundleFrom(bytes);
			}
		}
		return bundle;
	}

	/** Parses an array of bytes to it's corresponding representation as {@link Bundle} */
	private Bundle parseBundleFrom(byte[] bytes) {
		try {
			return Bundle.parseFrom(bytes);
		} catch (InvalidProtocolBufferException e) {
			e.printStackTrace();
			throw Util.logFatalException(logger, PARSER_ERROR);
		}
	}

	/**
	 * sends a {@link Bundle} of messages from all processes to a single target under a given {@link Tag}
	 * 
	 * @return bundle input + on target process: Aggregated messages from all received bundles
	 */
	public Bundle aggregateMessagesAt(Bundle bundle, int target, Tag tag) {
		if (rank != target) {
			byte[] bytes = bundle.toByteArray();
			mpi.sendBytesTo(bytes, target, tag.ordinal());
		} else {
			bundle = addBundlesFromAllOtherProcessesToMy(bundle, tag);
		}
		return bundle;
	}

	/**
	 * Receives {@link Bundle Bundles} from all other processes and adds their messages to the messages in the given Bundle
	 */
	private Bundle addBundlesFromAllOtherProcessesToMy(Bundle myBundle, Tag tag) {
		bundleBuilder.clear();
		bundleBuilder.addAllMessage(myBundle.getMessageList());
		for (int count = 0; count < processCount - 1; count++) {
			byte[] bytes = mpi.receiveBytesWithTag(tag.ordinal());
			Bundle receivedBundle = parseBundleFrom(bytes);
			bundleBuilder.addAllMessage(receivedBundle.getMessageList());
		}
		return bundleBuilder.build();
	}

	/**
	 * Send {@link Bundle bundles} <b>from all</b> processes aggregated <b>to all</b> processes
	 * 
	 * @return on all processes: identical aggregated messages from all processes
	 */
	public Bundle aggregateAll(Bundle bundle, Tag tag) {
		bundle = aggregateMessagesAt(bundle, Constants.ROOT, tag);
		return broadcast(bundle, Constants.ROOT);
	}

	/**
	 * Each process sends an <b>individual</b> {@link Bundle} <b>to each other</b> process
	 * 
	 * @param bundles
	 *          must contain one Bundle for each process including own process; position in ArrayList must correspond to MPI rank
	 * @return on all processes: individual aggregated messages from all processes
	 */
	public Bundle individualAllToAll(ArrayList<Bundle> bundles, Tag tag) {
		ArrayList<Request> sendRequests = new ArrayList<>(processCount);
		for (int offset = 1; offset < processCount; offset++) {
			int targetProcess = (rank + offset) % processCount;
			byte[] sendBuffer = bundles.get(targetProcess).toByteArray();
			Request request = mpi.iSendBytesTo(sendBuffer, targetProcess, tag.ordinal());
			sendRequests.add(request);
		}
		Bundle newBundle = addBundlesFromAllOtherProcessesToMy(bundles.get(rank), tag);
		waitForAll(sendRequests);
		return newBundle;
	}

	/** Wait for completion of a given list of requests */
	private void waitForAll(ArrayList<Request> sendRequests) {
		for (Request request : sendRequests) {
			request.Wait();
		}
	}
}