package de.dlr.gitlab.fame.agent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map.Entry;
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
	public static final String NO_MESSAGES = "No messages for action scheduled on product: ";
	public static final String IGNORE_NO_FOLLOW_UP = "Message ignore - No action uses input product: ";
	public static final String IGNORE_UNREGISTERED = "Message ignored - Contains reference to unregistered contract";
	public static final String INPUT_DOUBLE_USE = "Messages cannot serve as input for multiple actions; input: ";
	public static final String TRIGGER_UNREGISTERED = "Could not return Messages: Trigger has no associated inputs: ";
	public static final String MESSAGE_OVERFLOW = "Message limit exceeded; Possible causes are "
			+ "1) missing contract to digest incoming messages 2) many contract partners 3) a multitude of messages; "
			+ "Check incoming Product: ";

	static final int MESSAGE_OVERFLOW_LIMIT = 10000;
	private static Logger logger = Logger.getLogger(MessageManager.class);

	/** ContractId -> ProductInContract */
	private final HashMap<Long, Enum<?>> productByContractId = new HashMap<>();
	/** Trigger -> ListOfMessagesWithAssociatedInputs */
	private final HashMap<Enum<?>, ArrayList<Message>> messagesWithProduct = new HashMap<>();
	/** InputProduct -> RequiredByTrigger */
	private final HashMap<Enum<?>, Enum<?>> triggerForInput = new HashMap<>();
	/** Trigger -> ListOfRequiredInputProducts */
	private final HashMap<Enum<?>, List<Enum<?>>> inputNeededByTrigger = new HashMap<>();
	/** IfPresent: InputRequiredSinceTriggeringContractIsPresent */
	private final HashSet<Enum<?>> inputsRequiredByActiveContract = new HashSet<>();

	/**
	 * Returns a List of {@link Message}s; Messages are connected to the given trigger and have a {@link TimeStamp} of delivery less
	 * then or equal to the given current time.
	 * 
	 * @return {@link ArrayList} of Messages according to the scheduling trigger valid for times <= currentTime
	 */
	ArrayList<Message> getMessagesForTrigger(Enum<?> trigger, TimeStamp currentTime) {
		ArrayList<Message> messagesToReturn = new ArrayList<>();
		List<Enum<?>> inputProducts = inputNeededByTrigger.get(trigger);
		if (inputProducts != null) {
			for (Enum<?> inputProduct : inputProducts) {
				extractMessagesOfProductBeforeCurrentTime(inputProduct, currentTime, messagesToReturn);
			}
		} else {
			logger.error(TRIGGER_UNREGISTERED + trigger);
		}
		return messagesToReturn;
	}

	/**
	 * Retrieves all Messages for the given Product received for delivery times before given current time and moves them from
	 * {@link #messagesWithProduct} to the given target List
	 */
	private void extractMessagesOfProductBeforeCurrentTime(Enum<?> inputProduct, TimeStamp now, List<Message> target) {
		ArrayList<Message> messagesForProduct = messagesWithProduct.get(inputProduct);
		if (messagesForProduct == null || messagesForProduct.isEmpty()) {
			logger.warn(NO_MESSAGES + inputProduct);
		}
		extractMessagesBeforeCurrentTime(messagesForProduct, now, target);
	}

	/** Extracts Messages from given storedMessages for delivery times before given current time and moves them to target List */
	private void extractMessagesBeforeCurrentTime(List<Message> storedMessages, TimeStamp now, List<Message> target) {
		ListIterator<Message> iterator = storedMessages.listIterator();
		while (iterator.hasNext()) {
			Message message = iterator.next();
			TimeStamp deliveryTime = message.getDataItemOfType(ContractData.class).deliveryTime;
			if (deliveryTime.isLessEqualTo(now)) {
				target.add(message);
				iterator.remove();
			}
		}
	}

	/** Prepares this MessageManager to store arriving {@link Message}s for the given {@link Contract} */
	void registerContract(Contract contract) {
		Enum<?> product = contract.getProduct();
		productByContractId.put(contract.getContractId(), product);
		addMessageSlotIfNeccessary(product);
		activateRequiredInputsFor(product);
	}

	/**
	 * adds an empty List to hold incoming messages for given product in {@link #messagesWithProduct} if
	 * <ul>
	 * <li>given product has been registered as input</li>
	 * <li>list does not already exist</li>
	 * </ul>
	 */
	private void addMessageSlotIfNeccessary(Enum<?> product) {
		if (triggerForInput.containsKey(product) && !messagesWithProduct.containsKey(product)) {
			messagesWithProduct.put(product, new ArrayList<Message>());
		}
	}

	/** Activates all inputs which are required by the given triggering product */
	private void activateRequiredInputsFor(Enum<?> triggeringProduct) {
		for (Enum<?> inputProduct : inputNeededByTrigger.getOrDefault(triggeringProduct, Collections.emptyList())) {
			inputsRequiredByActiveContract.add(inputProduct);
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
		Enum<?> product = productByContractId.get(contractData.contractId);
		if (product == null) {
			logger.error(IGNORE_UNREGISTERED);
			return null;
		}
		if (!inputsRequiredByActiveContract.contains(product)) {
			logger.error(IGNORE_NO_FOLLOW_UP + product);
			return null;
		}
		store(message, product);
		return null;
	}

	/** Stores the given {@link ContractData contract-related} {@link Message} for later use during scheduler-induced actions */
	private void store(Message message, Enum<?> product) {
		ArrayList<Message> messageStorage = messagesWithProduct.get(product);
		messageStorage.add(message);
		if (messageStorage.size() > MESSAGE_OVERFLOW_LIMIT) {
			Util.logAndThrowFatal(logger, MESSAGE_OVERFLOW + product);
		}
	}

	/**
	 * Connects a triggering {@link Product}s of {@link Contract}s to their required input Products.<br />
	 * Any connection made previously for the given triggering product is overridden.
	 * 
	 * @throws RuntimeException
	 *           if any of the requiredInputProducts is also required by another trigger
	 */
	void connectInputsToTrigger(Enum<?> trigger, List<Enum<?>> requiredInputProducts) {
		ensureNotRequiredByOtherTrigger(requiredInputProducts, trigger);
		removePreviousBindingsInputsToTrigger(trigger);
		bindInputsToTrigger(requiredInputProducts, trigger);
	}

	/** throws RuntimeException if any of given inputProducts is required by trigger other than the specified one */
	private void ensureNotRequiredByOtherTrigger(List<Enum<?>> inputProducts, Enum<?> trigger) {
		for (Enum<?> inputProduct : inputProducts) {
			Enum<?> boundTrigger = triggerForInput.get(inputProduct);
			if (boundTrigger != null && !trigger.equals(boundTrigger)) {
				Util.logAndThrowFatal(logger, INPUT_DOUBLE_USE + inputProduct);
			}
		}
	}

	/** Removes all bindings of input products to given trigger from {@link #triggerForInput} */
	private void removePreviousBindingsInputsToTrigger(Enum<?> trigger) {
		Iterator<Entry<Enum<?>, Enum<?>>> iterator = triggerForInput.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<Enum<?>, Enum<?>> entry = iterator.next();
			if (entry.getValue().equals(trigger)) {
				iterator.remove();
			}
		}
	}

	/** Mutually binds all input products to given trigger and vice versa */
	private void bindInputsToTrigger(List<Enum<?>> requiredInputProducts, Enum<?> trigger) {
		for (Enum<?> inputProduct : requiredInputProducts) {
			triggerForInput.put(inputProduct, trigger);
		}
		inputNeededByTrigger.put(trigger, requiredInputProducts);
	}
}