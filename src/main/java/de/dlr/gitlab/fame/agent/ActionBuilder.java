package de.dlr.gitlab.fame.agent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import org.apache.log4j.Logger;
import de.dlr.gitlab.fame.communication.Contract;
import de.dlr.gitlab.fame.communication.Product;
import de.dlr.gitlab.fame.communication.message.Message;
import de.dlr.gitlab.fame.util.Util;

/**
 * Sets up a scheduled action for an {@link Agent}
 * 
 * @author Christoph Schimeczek
 */
public class ActionBuilder {
	static final String ARGUMENT_IS_NULL = "Arguments must not be null.";
	static final String MISSING_TRIGGER = "Action cannot be activated: Missing a triggering product.";

	private static final Logger logger = Logger.getLogger(ActionBuilder.class);
	private final BiConsumer<ArrayList<Message>, List<Contract>> actionToExecute;
	private Enum<?> triggeringProduct;
	private ArrayList<Enum<?>> productsOfInputMessages = new ArrayList<>();

	/** Creates an ActionBuilder to build a scheduled Action calling the given method when the {@link #on(Enum) trigger} is met */
	ActionBuilder(BiConsumer<ArrayList<Message>, List<Contract>> actionToExecute) {
		Util.ensureNotNull(actionToExecute, ARGUMENT_IS_NULL);
		this.actionToExecute = actionToExecute;
	}

	/**
	 * Defines a trigger on which the scheduled action is {@link #call(BiConsumer) executed}. This must be the {@link Product} of
	 * either the sending or receiving {@link Agent} linked by {@link Contract}
	 */
	public ActionBuilder on(Enum<?> triggeringProduct) {
		Util.ensureNotNull(triggeringProduct, ARGUMENT_IS_NULL);
		this.triggeringProduct = triggeringProduct;
		return this;
	}

	/**
	 * Defines which {@link Message}s are handed over to the called function of this action. Messages of {@link Contract}s that
	 * match the specified {@link Product}s and correspond to times earlier or equal to the current simulation time will be
	 * selected. You can specify more than one product and can also reuse the products for other actions - both as trigger and / or
	 * input.
	 */
	public ActionBuilder use(Enum<?>... productsOfInputMessages) {
		for (Enum<?> product : productsOfInputMessages) {
			this.productsOfInputMessages.add(product);
		}
		return this;
	}

	/** Completes the definition of this scheduled action, after which the method will be called whenever its trigger is met. */
	void arm(ContractManager contractManager, ActionManager actionManager, MessageManager messageManager) {
		ensureHasTrigger();
		actionManager.configure(triggeringProduct, actionToExecute);
		contractManager.consider(triggeringProduct);
		messageManager.connectInputsToTrigger(triggeringProduct, productsOfInputMessages);
	}

	/** throws a {@link RuntimeException} if trigger of scheduled action is missing */
	private void ensureHasTrigger() {
		if (triggeringProduct == null) {
			Util.logAndThrowFatal(logger, MISSING_TRIGGER);
		}
	}
}