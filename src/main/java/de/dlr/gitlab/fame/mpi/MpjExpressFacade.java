package de.dlr.gitlab.fame.mpi;

import mpi.MPI;
import mpi.Request;
import mpi.Status;

public class MpjExpressFacade extends MpiFacade {
	@Override
	public String[] init(String[] args) {
		return MPI.Init(args);
	}

	@Override
	public void finalize() {
		MPI.Finalize();
	}

	@Override
	public int rank() {
		return MPI.COMM_WORLD.Rank();
	}

	@Override
	public int size() {
		return MPI.COMM_WORLD.Size();
	}

	@Override
	public byte[] broadcastBytes(byte[] data, int source) {
		int dataLength = (rank == source) ? data.length : 0; 
		int length = broadcastInt(dataLength, source);
		if (rank != source) {
			data = new byte[length];
		}
		MPI.COMM_WORLD.Bcast(data, 0, length, MPI.BYTE, source);
		return data;
	}

	/** Copies an {@link Integer} from source to all processes
	 * 
	 * @return On all processes: the copied int */
	private int broadcastInt(int data, int source) {
		int[] buffer = new int[1];
		if (rank == source) {
			buffer[0] = data;
		}
		MPI.COMM_WORLD.Bcast(buffer, 0, 1, MPI.INT, source);
		return buffer[0];
	}

	@Override
	public void sendBytesTo(byte[] data, int target, int tag) {
		MPI.COMM_WORLD.Send(data, 0, data.length, MPI.BYTE, target, tag);
	}

	@Override
	public byte[] receiveBytesWithTag(int tag) {
		Status mpiStatus = MPI.COMM_WORLD.Probe(MPI.ANY_SOURCE, tag);
		int length = mpiStatus.Get_count(MPI.BYTE);
		int source = mpiStatus.source;
		byte[] bytes = new byte[length];
		MPI.COMM_WORLD.Recv(bytes, 0, length, MPI.BYTE, source, tag);
		return bytes;
	}

	@Override
	public Request iSendBytesTo(byte[] data, int target, int tag) {
		return MPI.COMM_WORLD.Isend(data, 0, data.length, MPI.BYTE, target, tag);
	}
}