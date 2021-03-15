package de.dlr.gitlab.fame.mpi;

import de.dlr.gitlab.fame.util.Util;
import mpi.Request;

public class NoMpiFacade extends MpiFacade {
	public static final String MUST_NOT_CALL = "This method is not implemented and must not be called!";
	
	@Override
	protected String[] init(String[] args) {
		return args;
	}

	@Override
	protected int rank() {
		return 0;
	}

	@Override
	protected int size() {
		return 1;
	}

	@Override
	public void finalize() {}

	@Override
	public byte[] broadcastBytes(byte[] data, int source) {
		return data;
	}

	@Override
	public void sendBytesTo(byte[] data, int target, int tag) {
		throw Util.logFatalException(logger, MUST_NOT_CALL);
	}

	@Override
	public byte[] receiveBytesWithTag(int tag) {
		throw Util.logFatalException(logger, MUST_NOT_CALL);
	}

	@Override
	public Request iSendBytesTo(byte[] data, int target, int tag) {
		throw Util.logFatalException(logger, MUST_NOT_CALL);
	}
}