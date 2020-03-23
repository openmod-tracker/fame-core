package de.dlr.fame.service;

import de.dlr.fame.agent.Agent;
import de.dlr.fame.agent.InputParameters;
import de.dlr.fame.protobuf.Input.InputData.AgentDao;

/** 
 * Mock-up for {@link Agent}
 * 
 * @author Christoph Schimeczek
 */
public class AgentMockUp extends Agent {
	public AgentMockUp(long id) {
		super(new InputParameters(AgentDao.newBuilder().setClassName("None").setId(id).build(), null));
	}
}