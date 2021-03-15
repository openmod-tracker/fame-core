package de.dlr.gitlab.fame.mpi;

import mpi.Request;

/**
 * Dummy class for testing {@link MpiFacade}
 *
 * @author Christoph Schimeczek
 */
public class DummyMpiFacade extends MpiFacade {
	public static final int rank = 21;
	public static final int size = 42;
	
	@Override
	protected String[] init(String[] args) {
		return args;
	}

	@Override
	protected int rank() {
		return rank;
	}

	@Override
	protected int size() {
		return size;
	}

	@Override
	public void finalize() {}

	@Override
	public byte[] broadcastBytes(byte[] data, int source) {
		return null;
	}

	@Override
	public void sendBytesTo(byte[] data, int target, int tag) {}

	@Override
	public byte[] receiveBytesWithTag(int tag) {
		return null;
	}

	@Override
	public Request iSendBytesTo(byte[] data, int target, int tag) {
		return null;
	}
}