package de.dlr.fame.agent;

import de.dlr.fame.agent.input.InputParameters;
import de.dlr.fame.communication.Product;

public class AgentDummy extends Agent {
	@Product
	public enum MyProducts{ProdA, ProdB};

	public AgentDummy(InputParameters param) {
		super(param);
	}
}