package de.dlr.gitlab.fame.agent;

import de.dlr.gitlab.fame.agent.input.InputParameters;
import de.dlr.gitlab.fame.communication.Product;

public class AgentDummy extends Agent {
	@Product
	public enum MyProducts{ProdA, ProdB};

	public AgentDummy(InputParameters param) {
		super(param);
	}
}