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
	public void printStatsJson() {
		StringBuilder builder = new StringBuilder().append("{\"MessageCountFromTo\":{");
		for (Long senderId : messageCounts.keySet()) {
			HashMap<Long, Long> receiverInteractions = messageCounts.get(senderId);
			builder.append("\"").append(senderId).append("\":{");
			for (Entry<Long, Long> entry : receiverInteractions.entrySet()) {
				builder.append("\"").append(entry.getKey()).append("\":").append(entry.getValue()).append(",");
			}
			builder.deleteCharAt(builder.length() - 1).append("},");
		}
		builder.deleteCharAt(builder.length() - 1).append("},");

		builder.append("\"TransferredDataFromToInMiB\":{");
		for (Long senderId : transferredBytes.keySet()) {
			HashMap<Long, Long> bytesToReceiver = transferredBytes.get(senderId);
			builder.append("\"").append(senderId).append("\":{");
			for (Entry<Long, Long> entry : bytesToReceiver.entrySet()) {
				double amountInMiB = entry.getValue() / 1E6d;
				builder.append("\"").append(entry.getKey()).append("\":").append(String.format(Locale.US, "%.2f", amountInMiB))
						.append(",");
			}
			builder.deleteCharAt(builder.length() - 1).append("},");
		}
		builder.deleteCharAt(builder.length() - 1).append("}}");
		System.out.println(builder.toString());
	}
}
