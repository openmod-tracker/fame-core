package de.dlr.gitlab.fame.service;

import java.util.Random;
import de.dlr.gitlab.fame.agent.ActionActivator;
import de.dlr.gitlab.fame.agent.ActionBuilder;
import de.dlr.gitlab.fame.agent.Agent;
import de.dlr.gitlab.fame.agent.PlannedAction;
import de.dlr.gitlab.fame.communication.message.DataItem;
import de.dlr.gitlab.fame.communication.transfer.Portable;
import de.dlr.gitlab.fame.time.TimeStamp;

/**
 * Holds services of this computation node
 *
 * @author Christoph Schimeczek
 */
public class LocalServices {
	private final Scheduler scheduler;
	private final PostOffice postOffice;
	private final OutputManager outputManager;
	private final Notary notary;
	private final TimeSeriesProvider timeSeriesProvider;
	private final RandomNumberGeneratorProvider rngProvider;
	private static final ActionActivator actionActivator = new ActionActivator();

	public LocalServices(Scheduler scheduler, PostOffice postOffice, OutputManager outputManager, Notary notary,
			TimeSeriesProvider timeSeriesProvider, RandomNumberGeneratorProvider rngProvider) {
		this.scheduler = scheduler;
		this.postOffice = postOffice;
		this.outputManager = outputManager;
		this.notary = notary;
		this.timeSeriesProvider = timeSeriesProvider;
		this.rngProvider = rngProvider;
	}

	public PostOffice getPostOffice() {
		return postOffice;
	}

	public TimeSeriesProvider getTimeSeriesProvider() {
		return timeSeriesProvider;
	}

	/** registers agent at {@link Scheduler}, {@link PostOffice}, {@link OutputManager}, {@link Notary} */
	public void registerAgent(Agent agent) {
		postOffice.registerAgent(agent);
		outputManager.connectAgentToOutputBuffer(agent);
		scheduler.registerAgent(agent);
		notary.registerLocalAgent(agent);
	}
	
	/** @return Current simulation time*/
	public TimeStamp getCurrentTime() {
		return scheduler.getCurrentTime();
	}

	/** schedule an upcoming PlannedAction for the given Agent */
	public void addActionAt(Agent agent, PlannedAction plannedAction) {
		scheduler.addActionAt(agent, plannedAction);
	}
	
	/** send a message */
	public void sendMessage(long senderId, long receiverId, Portable portable, DataItem... dataItems) {
		postOffice.sendMessage(senderId, receiverId, portable, dataItems);
	}
	
	/** @return a new Random number generator seeded according to the Agent's ID and the simulation's random seed */
	public Random getNewRandomNumberGeneratorForAgent(Long agentId) {
		return rngProvider.getNewRandomNumberGeneratorForAgent(agentId);
	}
	
	/** registers the given ActionBuilder for the specified Agent at the node's ActionActivator */
	public void registerActionBuilder(Agent agent, ActionBuilder builder) {
		actionActivator.registerBuilder(agent, builder);
	}
	
	/** activates all actions of all Agents */
	void armActions() {
		actionActivator.armAllActions();
	}
}