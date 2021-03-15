package de.dlr.gitlab.fame.agent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import org.apache.log4j.Logger;
import de.dlr.gitlab.fame.communication.Contract;
import de.dlr.gitlab.fame.communication.Product;
import de.dlr.gitlab.fame.communication.message.Message;

/**
 * Sets up a scheduled action for an {@link Agent}
 * 
 * @author Christoph Schimeczek
 */
public class ActionBuilder {
	static final String ALREADY_ACTIVATED = "ActionBuilder was already activated: No more operations allowed.";
	static final String ARGUMENT_IS_NULL = "Arguments must not be null.";
	static final String MISSING_ACTION = "Action cannot be activated: Missing an Action to execute.";
	static final String MISSING_TRIGGER = "Action cannot be activated: Missing a triggering product.";

	private static final Logger logger = Logger.getLogger(ActionBuilder.class);
	private final ContractManager contractManager;
	private final ActionManager actionManager;
	private final MessageManager messageManager;
	private BiConsumer<ArrayList<Message>, List<Contract>> actionToExecute;
	private Enum<?> triggeringProduct;
	private Enum<?>[] productsOfInputMessages;
	private boolean hasBeenActivated = false;

	/** Creates an {@link ActionBuilder} that registers a scheduled Action at the given managers */
	ActionBuilder(ContractManager contractManager, ActionManager actionManager, MessageManager messageManager) {
		this.actionManager = actionManager;
		this.contractManager = contractManager;
		this.messageManager = messageManager;
	}

	/** Defines the method to be called when once the {@link #on(Enum) trigger} is met */
	public ActionBuilder call(BiConsumer<ArrayList<Message>, List<Contract>> actionToExecute) {
		ensureNotYetActivated();
		ensureNotNull(actionToExecute);
		this.actionToExecute = actionToExecute;
		return this;
	}

	/** throws a {@link RuntimeException} if this ActionBuilder has already been activated */
	private void ensureNotYetActivated() {
		if (hasBeenActivated) {
			logger.fatal(ALREADY_ACTIVATED);
			throw new RuntimeException(ALREADY_ACTIVATED);
		}
	}

	/** throws a {@link RuntimeException} if the given {@link Object} is null */
	private void ensureNotNull(Object object) {
		if (object == null) {
			logger.fatal(ARGUMENT_IS_NULL);
			throw new RuntimeException(ARGUMENT_IS_NULL);
		}
	}

	/**
	 * Defines a trigger on which the scheduled action is {@link #call(BiConsumer) executed}. This must be the
	 * {@link Product} of either the sending or receiving {@link Agent} linked by {@link Contract}
	 */
	public ActionBuilder on(Enum<?> triggeringProduct) {
		ensureNotYetActivated();
		ensureNotNull(triggeringProduct);
		this.triggeringProduct = triggeringProduct;
		return this;
	}

	/**
	 * Defines which {@link Message}s are handed over to the called function of this action. Messages of {@link Contract}s
	 * that match the specified {@link Product} an correspond to times earlier or equal to the current simulation time
	 * will be selected.
	 */
	public ActionBuilder withInput(Enum<?>... productsOfInputMessages) {
		ensureNotYetActivated();
		this.productsOfInputMessages = productsOfInputMessages;
		return this;
	}

	/**
	 * Completes the definition of this scheduled action, after which the method will be called whenever its trigger is
	 * met.<br>
	 * Ensure to have called {@link #on(Enum)} and {@link #call(BiConsumer)} to define a trigger and subsequent executed
	 * action.
	 */
	public void arm() {
		ensureNotYetActivated();
		ensureCompleteData();
		actionManager.configure(triggeringProduct, actionToExecute);
		contractManager.consider(triggeringProduct);
		messageManager.connectInputToTrigger(triggeringProduct, productsOfInputMessages);
		hasBeenActivated = true;
	}

	/** throws a {@link RuntimeException} if necessary data to setup a scheduled action are missing */
	private void ensureCompleteData() {
		if (actionToExecute == null) {
			logger.fatal(MISSING_ACTION);
			throw new RuntimeException(MISSING_ACTION);
		}
		if (triggeringProduct == null) {
			logger.fatal(MISSING_TRIGGER);
			throw new RuntimeException(MISSING_TRIGGER);
		}
	}
}