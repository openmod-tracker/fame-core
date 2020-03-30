package de.dlr.fame.service;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.List;
import org.apache.log4j.Logger;
import de.dlr.fame.agent.Agent;
import de.dlr.fame.agent.InputParameters;
import de.dlr.fame.mpi.MpiManager;
import de.dlr.fame.protobuf.Input.InputData.AgentDao;
import de.dlr.fame.util.Reflection;
import de.dlr.fame.util.Reflection.ReflectionType;

/**
 * Builds {@link Agent}s from given input
 * 
 * @author Christoph Schimeczek
 */
public final class AgentBuilder extends Service {
	static Logger logger = Logger.getLogger(AgentBuilder.class);
	private final Scheduler scheduler;
	private final PostOffice postOffice;
	private final OutputManager outputManager;
	private final Notary notary;
	private HashMap<String, Class<?>> mapOfAgentClasses = new HashMap<>();
	private TimeSeriesProvider timeSeriesProvider;
	private RandomNumberGeneratorProvider rngProvider;

	AgentBuilder(MpiManager mpi, Scheduler scheduler, PostOffice postOffice, OutputManager outputManager,
		Notary notary, List<String> agentPackages, TimeSeriesProvider timeSeriesProvider, RandomNumberGeneratorProvider rngProvider) {
		super(mpi);
		this.scheduler = scheduler;
		this.postOffice = postOffice;
		this.outputManager = outputManager;
		this.notary = notary;
		this.mapOfAgentClasses = mapAgentTypesToNames(agentPackages);
		this.timeSeriesProvider = timeSeriesProvider;
		this.rngProvider = rngProvider;
	}

	/** Uses {@link Reflection} to map all detected {@link Agent}-types in the specified packages to their simple name */
	private HashMap<String, Class<?>> mapAgentTypesToNames(List<String> agentPackages) {
		Reflection reflection = new Reflection(ReflectionType.AGENT, agentPackages);
		return reflection.findAllChildsOfByName(Agent.class);
	}

	/**
	 * Builds {@link Agent agents} of this MPI process based on given {@link AgentDao} and registers them at simulation
	 * {@link Service services}
	 */
	void createAgentsFromConfig(List<AgentDao> agentConfigs) {
		for (int agentCount = 0; agentCount < agentConfigs.size(); agentCount++) {
			AgentDao agentConfig = agentConfigs.get(agentCount);
			notary.reportAgentClass(agentConfig.getId(), agentConfig.getClassName());
			if (!buildAgentOnThisProcess(agentCount)) {
				continue;
			}
			Agent agent = createAgentFromConfig(agentConfig);
			registerAgent(agent);
			logger.info(agent + " created.");
		}
	}

	/** registers agent at {@link Scheduler}, {@link PostOffice} and {@link OutputManager} */
	private void registerAgent(Agent agent) {
		postOffice.registerAgent(agent);
		outputManager.connectAgentToOutputBuffer(agent);
		scheduler.registerAgent(agent);
		notary.registerAgent(agent);
		agent.setRngProvider(rngProvider);
	}

	/**
	 * Simple distribution method: Equal distribution of agents on all nodes
	 * 
	 * @return true if agent with specified ID is to be hosted on this node
	 */
	private boolean buildAgentOnThisProcess(int counter) {
		return (counter % mpi.getProcessCount()) == mpi.getRank();
	}

	private Agent createAgentFromConfig(AgentDao agentConfig) {
		Class<?> clas = getClassFor(agentConfig.getClassName());
		Constructor<?> constructor = getConstructorFor(clas);
		return instantiate(constructor, agentConfig);
	}

	/** @return {@link Class} corresponding to the specified simple className in package agent */
	private Class<?> getClassFor(String className) {
		Class<?> clas = mapOfAgentClasses.get(className);
		if (clas == null) {
			logger.fatal("\"" + className + "\" is not a valid agent class name.");
			throw new RuntimeException("\"" + className + "\" is not a valid agent class name.");
		}
		return clas;
	}

	/** @return {@link Constructor} for the specified class extending {@link Agent} */
	private Constructor<?> getConstructorFor(Class<?> clas) {
		try {
			return clas.getDeclaredConstructor(InputParameters.class);
		} catch (NoSuchMethodException | SecurityException e) {
			logger.fatal("Constructor (InputParameters) not found for class " + clas.getSimpleName());
			throw new RuntimeException("Constructor (InputParameters) not found for class " + clas.getSimpleName());
		}
	}

	/** Instantiates a class using the given {@link Constructor} with the specified argument {@link AgentDao} */
	private Agent instantiate(Constructor<?> constructor, AgentDao agentConfig) {
		try {
			return (Agent) constructor.newInstance(new InputParameters(agentConfig, timeSeriesProvider.getMapOfTimeSeries()));
		} catch (InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException e) {
			e.printStackTrace();
			logger.fatal("Could not create Agent! Could not instantiate class " + agentConfig.getClassName());
			throw new RuntimeException("Could not create Agent! Could not instantiate class " + agentConfig.getClassName());
		}
	}
}