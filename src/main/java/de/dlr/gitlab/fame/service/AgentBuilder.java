package de.dlr.gitlab.fame.service;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.log4j.Logger;
import de.dlr.gitlab.fame.agent.Agent;
import de.dlr.gitlab.fame.agent.input.InputParameters;
import de.dlr.gitlab.fame.data.TimeSeries;
import de.dlr.gitlab.fame.mpi.MpiManager;
import de.dlr.gitlab.fame.protobuf.Input.InputData.AgentDao;
import de.dlr.gitlab.fame.util.Reflection;
import de.dlr.gitlab.fame.util.Reflection.ReflectionType;

/**
 * Builds {@link Agent}s from given input
 * 
 * @author Christoph Schimeczek
 */
public final class AgentBuilder {
	static Logger logger = Logger.getLogger(AgentBuilder.class);
	private final Map<Integer, TimeSeries> mapOfTimeSeries;
	private HashMap<String, Class<?>> mapOfAgentClasses = new HashMap<>();
	private final int processCount;
	private final int processRank;
	private final LocalServices localServices;

	AgentBuilder(MpiManager mpiManager, List<String> agentPackages, Map<Integer, TimeSeries> mapOfSeries, LocalServices localServices) {
		processCount = mpiManager.getProcessCount();
		processRank = mpiManager.getRank();
		this.mapOfTimeSeries = mapOfSeries;
		this.mapOfAgentClasses = mapAgentTypesToNames(agentPackages);
		this.localServices = localServices;
	}

	/** Uses {@link Reflection} to map all detected {@link Agent}-types in the specified packages to their simple name */
	private HashMap<String, Class<?>> mapAgentTypesToNames(List<String> agentPackages) {
		Reflection reflection = new Reflection(ReflectionType.AGENT, agentPackages);
		return reflection.findAllChildsOfByName(Agent.class);
	}

	/**
	 * Builds {@link Agent agents} of this MPI process based on given {@link AgentDao} and registers them at simulation {@link Service services}
	 * 
	 * @return List of newly created, local {@link Agent}s 
	 */
	void createAgentsFromConfig(List<AgentDao> agentConfigs) {
		for (int agentCount = 0; agentCount < agentConfigs.size(); agentCount++) {
			AgentDao agentConfig = agentConfigs.get(agentCount);
			if (!buildAgentOnThisProcess(agentCount)) {
				continue;
			}
			Agent agent = createAgentFromConfig(agentConfig);
			logger.info(agent + " created.");
		}
	}

	/**
	 * Simple distribution method: Equal distribution of agents on all nodes
	 * 
	 * @return true if agent with specified ID is to be hosted on this node
	 */
	private boolean buildAgentOnThisProcess(int counter) {
		return (counter % processCount) == processRank;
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
			InputParameters inputParameters = new InputParameters(agentConfig, mapOfTimeSeries, localServices);
			return (Agent) constructor.newInstance(inputParameters);
		} catch (InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException e) {
			e.printStackTrace();
			logger.fatal("Could not create Agent! Could not instantiate class " + agentConfig.getClassName());
			throw new RuntimeException("Could not create Agent! Could not instantiate class " + agentConfig.getClassName());
		}
	}
}