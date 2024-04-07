package de.dlr.gitlab.fame.communication.stats;

import java.util.HashMap;
import de.dlr.gitlab.fame.protobuf.Agent.ProtoMessage;

/** Tracks number of messages between agents and cumulated size of their messages
 * 
 * @author Christoph Schimeczek */
public class FullTracking implements CommTracking {
	private final HashMap<Long, HashMap<Long, Long>> messageCounts = new HashMap<>();
	private final HashMap<Long, HashMap<Long, Long>> transferredBytes = new HashMap<>();

	@Override
	public void assessMessage(ProtoMessage message) {
		long senderId = message.getSenderId();
		long receiverId = message.getReceiverId();
		long sizeInBytes = message.getSerializedSize();

		messageCounts.putIfAbsent(senderId, new HashMap<>());
		HashMap<Long, Long> receiverInteractions = messageCounts.get(senderId);
		receiverInteractions.compute(receiverId, (__, v) -> v == null ? 1 : v + 1);

		transferredBytes.putIfAbsent(senderId, new HashMap<>());
		HashMap<Long, Long> bytesToReceiver = messageCounts.get(senderId);
		bytesToReceiver.compute(receiverId, (__, v) -> v == null ? sizeInBytes : v + sizeInBytes);
	}
}
