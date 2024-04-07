package de.dlr.gitlab.fame.communication.stats;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map.Entry;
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
		HashMap<Long, Long> bytesToReceiver = transferredBytes.get(senderId);
		bytesToReceiver.compute(receiverId, (__, v) -> v == null ? sizeInBytes : v + sizeInBytes);
	}

	@Override
	public void printStats() {
		System.out.println("Message Counts::");
		for (Long senderId : messageCounts.keySet()) {
			HashMap<Long, Long> receiverInteractions = messageCounts.get(senderId);
			StringBuilder builder = new StringBuilder().append(String.format("%10s->", senderId));
			for (Entry<Long, Long> entry : receiverInteractions.entrySet()) {
				builder.append(String.format("%10s: %10s;", entry.getKey(), entry.getValue()));
			}
			System.out.println(builder.toString());
		}

		System.out.println("TransferredData MiB");
		for (Long senderId : transferredBytes.keySet()) {
			HashMap<Long, Long> bytesToReceiver = transferredBytes.get(senderId);
			StringBuilder builder = new StringBuilder().append(String.format("%10s->", senderId));
			for (Entry<Long, Long> entry : bytesToReceiver.entrySet()) {
				builder.append(String.format(Locale.UK, "%10s: %8.1f;", entry.getKey(), entry.getValue() / 1E6d));
			}
			System.out.println(builder.toString());
		}
	}
}
