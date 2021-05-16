package de.dlr.gitlab.fame.communication;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import de.dlr.gitlab.fame.communication.message.DataItem;
import de.dlr.gitlab.fame.communication.message.Message;

/**
 * Helper functions for tasks related to Messages and Contracts
 *
 * @author Christoph Schimeczek
 */
public final class CommUtils {
	public static final String NOT_ONE_ENTRY = "List has not exactly one entry!";

	private CommUtils() {
		throw new IllegalStateException(CommUtils.class.getName() + " must not be instantiated.");
	}

	/**
	 * Ensures that given List contains exactly one entry or throws
	 * 
	 * @throws RuntimeException
	 *           if not exactly one entry is is present in the given List
	 */
	public static void ensureExactlyOneEntry(List<?> list) {
		if (list.size() != 1) {
			throw new RuntimeException(NOT_ONE_ENTRY);
		}
	}

	/**
	 * Returns the one and only entry in the given list or throws Exception
	 * 
	 * @param <T>
	 *          inner type of the given List
	 * @param list
	 *          must contain exactly one entry
	 * @return the entry in the given List; ensures that list has exactly one entry with {@link #ensureExactlyOneEntry(List)}
	 */
	public static <T> T getExactlyOneEntry(List<T> list) {
		ensureExactlyOneEntry(list);
		return list.get(0);
	}

	/**
	 * Returns all Messages where the sender has the given agentId<br />
	 * <b>Important:</b> Returned Messages are removed from the provided ArrayList
	 * 
	 * @param messages
	 *          List of messages to search and filter from - will be modified
	 * @param senderId
	 *          id of the sender whose messages are to be extracted
	 * @return new ArrayList of Messages from given ArrayList where the sender has the given senderId;
	 */
	public static ArrayList<Message> extractMessagesFromId(ArrayList<Message> messages, long senderId) {
		ArrayList<Message> messagesFromContractReceiver = new ArrayList<>();
		ListIterator<Message> iterator = messages.listIterator();
		while (iterator.hasNext()) {
			Message message = iterator.next();
			if (message.senderId == senderId) {
				messagesFromContractReceiver.add(message);
				iterator.remove();
			}
		}
		return messagesFromContractReceiver;
	}

	/**
	 * Returns all Messages from given messages that contain specified type of {@link DataItem}<br />
	 * <b>Important:</b> Returned Messages are removed from the provided ArrayList
	 * 
	 * @param messages
	 *          List of messages to search and filter from - will be modified
	 * @param clas
	 *          type of DataItem to filter for
	 * @return new ArrayList of Messages from given ArrayList where each Message contains the requested DataItem
	 */
	public ArrayList<Message> extractMessagesWithDataItem(ArrayList<Message> messages, Class<? extends DataItem> clas) {
		ArrayList<Message> messagesWithRequestedDataItem = new ArrayList<>();
		ListIterator<Message> iterator = messages.listIterator();
		while (iterator.hasNext()) {
			Message message = iterator.next();
			if (message.containsType(clas)) {
				messagesWithRequestedDataItem.add(message);
				iterator.remove();
			}
		}
		return messagesWithRequestedDataItem;
	}
}
