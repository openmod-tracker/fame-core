package de.dlr.fame.service;

import java.util.List;
import de.dlr.fame.agent.Agent;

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

	public LocalServices(Scheduler scheduler, PostOffice postOffice, OutputManager outputManager, Notary notary,
			TimeSeriesProvider timeSeriesProvider, RandomNumberGeneratorProvider rngProvider) {
		super();
		this.scheduler = scheduler;
		this.postOffice = postOffice;
		this.outputManager = outputManager;
		this.notary = notary;
		this.timeSeriesProvider = timeSeriesProvider;
		this.rngProvider = rngProvider;
	}

	public Scheduler getScheduler() {
		return scheduler;
	}

	public PostOffice getPostOffice() {
		return postOffice;
	}

	public OutputManager getOutputManager() {
		return outputManager;
	}

	public Notary getNotary() {
		return notary;
	}

	public TimeSeriesProvider getTimeSeriesProvider() {
		return timeSeriesProvider;
	}

	public RandomNumberGeneratorProvider getRngProvider() {
		return rngProvider;
	}

	void registerAgents(List<Agent> localAgents) {
		for (Agent agent : localAgents) {
			registerAgent(agent);
		}
	}

	/** registers agent at {@link Scheduler}, {@link PostOffice} and {@link OutputManager} */
	private void registerAgent(Agent agent) {
		postOffice.registerAgent(agent);
		outputManager.connectAgentToOutputBuffer(agent);
		scheduler.registerAgent(agent);
		notary.registerLocalAgent(agent);
		agent.setRngProvider(rngProvider);
	}
}