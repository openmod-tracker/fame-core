package de.dlr.gitlab.fame.agent;

import de.dlr.gitlab.fame.agent.input.InputParameters;
import de.dlr.gitlab.fame.communication.Product;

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