package de.dlr.fame.agent;

import de.dlr.fame.agent.Agent;
import de.dlr.fame.agent.input.InputParameters;
import de.dlr.fame.communication.Product;

/** 
 * Dummy Agent class that is not instantiable, used in {@link ContractManagerTest} 
 * 
 * @author Christoph Schimeczek
 */
public abstract class NonInstantiableAgentDummy extends Agent {
	@Product
	public enum MyProducts{Prod1, Prod2};
	
	public NonInstantiableAgentDummy(InputParameters param) {
		super(param);
	}
}