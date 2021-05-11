package de.dlr.gitlab.fame.agent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;
import org.apache.log4j.Logger;
import de.dlr.gitlab.fame.communication.Contract;
import de.dlr.gitlab.fame.communication.Product;
import de.dlr.gitlab.fame.communication.message.ContractData;
import de.dlr.gitlab.fame.communication.message.Message;
import de.dlr.gitlab.fame.time.TimeStamp;
import de.dlr.gitlab.fame.util.Util;

/**
 * Sorts incoming {@link Message}s according to its configuration and provides them according to scheduling reasons
 * 
 * @author Christoph Schimeczek, Ulrich Frey
 */
public class MessageManager {
	public static final String WARN_NO_MESSAGES = "No messages for action scheduled on product: ";
	public static final String ERROR_NO_FOLLOW_UP = "Message ignore - No follow up action contracted for input product: ";
	public static final String ERROR_UNREGISTERED_CONTRACT = "Message ignored - Contains reference to unregistered contract: ";
	public static final String FATAL_INPUT_DOUBLE_USE = "Messages cannot serve as input for multiple actions; input: ";
	public static final String FATAL_MESSAGE_OVERFLOW = "Message limit exceeded; Possible causes are "
			+ "1) missing contract to digest incoming messages 2) many contract partners 3) a multitude of messages; "
			+ "Check incoming Product: ";

	static final int MESSAGE_OVERFLOW_LIMIT = 10000;
	private static Logger logger = Logger.getLogger(MessageManager.class);

	private final HashMap<Long, Enum<?>> contractToProduct = new HashMap<>();
	private final HashMap<Enum<?>, ArrayList<Message>> contractMessages = new HashMap<>();
	private final HashMap<Enum<?>, Enum<?>[]> inputDataNeededForReasons = new HashMap<>();
	private final HashMap<Enum<?>, Enum<?>> triggerForInput = new HashMap<>();
	private final HashMap<Enum<?>, Boolean> inputDataWithActiveFollowUpContract = new HashMap<>();

	/**
	 * Returns a List of {@link Message}s that are connected to the given scheduling reason and have a {@link TimeStamp time} of
	 * delivery less then or equal to the given current time.
	 * 
	 * @return {@link ArrayList} of Messages according to the scheduling reason valid for times <= currentTime
	 */
	ArrayList<Message> getMessagesForReason(Enum<?> reason, TimeStamp currentTime) {
		ArrayList<Message> matchingMessages = new ArrayList<>();
		Enum<?>[] productsForInput = inputDataNeededForReasons.get(reason);
		if (productsForInput != null) {
			for (Enum<?> inputProduct : productsForInput) {
				ArrayList<Message> foundMessages = extractMessagesOfProductBeforeCurrentTime(inputProduct, currentTime);
				matchingMessages.addAll(foundMessages);
			}
		}
		return matchingMessages;
	}

	/**
	 * @return all stored {@link Message}s for the given {@link Product} receiver for delivery times before given {@link TimeStamp}
	 */
	private ArrayList<Message> extractMessagesOfProductBeforeCurrentTime(Enum<?> inputProduct, TimeStamp currentTime) {
		ArrayList<Message> matchingMessages = new ArrayList<>();
		ArrayList<Message> messagesForProduct = contractMessages.get(inputProduct);
		if (messagesForProduct == null || messagesForProduct.isEmpty()) {
			logger.warn(WARN_NO_MESSAGES + inputProduct);
			return matchingMessages;
		}
		ListIterator<Message> iterator = messagesForProduct.listIterator();
		while (iterator.hasNext()) {
			Message message = iterator.next();
			TimeStamp deliveryTime = message.getDataItemOfType(ContractData.class).deliveryTime;
			if (deliveryTime.isLessEqualTo(currentTime)) {
				matchingMessages.add(message);
				iterator.remove();
			}
		}
		return matchingMessages;
	}

	/** Prepares this {@link MessageManager} to store {@link Message}s arriving for the given {@link Contract} */
	void registerContract(Contract contract) {
		Enum<?> product = contract.getProduct();
		contractToProduct.put(contract.getContractId(), product);
		if (!contractMessages.containsKey(product)) {
			contractMessages.put(product, new ArrayList<Message>());
		}
		updateActivateFollowUps();
	}

	/**
	 * updates {@link #inputDataWithActiveFollowUpContract}: Activates all input products which triggering products have registered
	 * contracts
	 */
	private void updateActivateFollowUps() {
		for (Enum<?> inputProduct : inputDataWithActiveFollowUpContract.keySet()) {
			Enum<?> triggeringProduct = triggerForInput.get(inputProduct);
			if (contractToProduct.containsValue(triggeringProduct)) {
				inputDataWithActiveFollowUpContract.put(inputProduct, Boolean.TRUE);
			}
		}
	}

	/**
	 * Stores given Message if it is associated with a {@link Contract} of this {@link Agent} and is needed for input of an armed
	 * action;<br />
	 * if message is not associated with any Contract, the message is returned <br/>
	 * in any other case the message is deleted
	 * 
	 * @return the given message if it is not associated with any Contract, otherwise <code>null</code>
	 */
	Message handleMessage(Message message) {
		if (message == null) {
			return null;
		}
		ContractData contractData = message.getDataItemOfType(ContractData.class);
		if (contractData == null) {
			return message;
		}
		Enum<?> product = contractToProduct.get(contractData.contractId);
		if (product == null) {
			logger.error(ERROR_UNREGISTERED_CONTRACT + contractData.contractId);
			return null;
		}
		if (!inputDataWithActiveFollowUpContract.containsKey(product)) {
			logger.error(ERROR_NO_FOLLOW_UP + product);
			return null;
		}
		store(message, product);
		return null;
	}

	/** Stores the given {@link ContractData contract-related} {@link Message} for later use during scheduler-induced actions */
	private void store(Message message, Enum<?> product) {
		ArrayList<Message> messagesWithProduct = contractMessages.get(product);
		messagesWithProduct.add(message);
		if (messagesWithProduct.size() > MESSAGE_OVERFLOW_LIMIT) {
			// TODO Possible cause: out-timed / removed contracts
			throw Util.logFatalException(logger, FATAL_MESSAGE_OVERFLOW + product);
		}
	}

	/**
	 * Connects a triggering {@link Product}s of {@link Contract}s to their required input Products.<br />
	 * Any connection made previously for the given triggering product is overridden.
	 */
	void connectInputToTrigger(Enum<?> triggeringProduct, Enum<?>[] productsOfInputMessages) {
		inputDataNeededForReasons.put(triggeringProduct, productsOfInputMessages);
		if (productsOfInputMessages != null) {
			for (Enum<?> inputProduct : productsOfInputMessages) {
				if (inputDataWithActiveFollowUpContract.containsKey(inputProduct)) {
					throw Util.logFatalException(logger, FATAL_INPUT_DOUBLE_USE + inputProduct);
				}
				inputDataWithActiveFollowUpContract.put(inputProduct, Boolean.FALSE);
				triggerForInput.put(inputProduct, triggeringProduct);
			}
		}
	}
}