package de.dlr.fame.service;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import org.apache.log4j.Logger;
import de.dlr.fame.agent.Agent;
import de.dlr.fame.mpi.MpiFacade;
import de.dlr.fame.mpi.MpiManager;
import de.dlr.fame.setup.Setup;

/**
 * Runs the simulation ticks and coordinates all {@link Service Services}
 * 
 * @author Christoph Schimeczek
 */
public class Simulator {
	private static final int MAX_WARM_UP_TICKS = 100;
	private static final Logger logger = Logger.getLogger(Simulator.class);
	private final MpiManager mpiManager;
	private final OutputManager output;
	private final Scheduler scheduler;
	private final PostOffice postOffice;

	/** setup of simulation */
	public Simulator(MpiFacade mpi, String inputFileName) {
		mpiManager = new MpiManager(mpi);
		output = new OutputManager(mpiManager);
		scheduler = new Scheduler(mpiManager);
		
		Setup setup = loadAndDistributeSetup(mpiManager);
		InputManager inputManager = new InputManager(mpiManager);
		inputManager.read(inputFileName);
		inputManager.distribute();
		
		TimeSeriesProvider timeSeriesProvider = new TimeSeriesProvider(inputManager.getTimeSeries());
		postOffice = new PostOffice(mpiManager, setup, timeSeriesProvider);

		output.setOutputParameters(inputManager.getOutputParameters(), setup);
		scheduler.initialise(inputManager.getConfig());
		
		long randomSeed = inputManager.getConfig().getRandomSeed();
		RandomNumberGeneratorProvider rngProvider = new RandomNumberGeneratorProvider(randomSeed);

		List<String> agentPackages = setup.getAgentPackages();
		Notary notary = new Notary(mpiManager, agentPackages);
		AgentBuilder agentBuilder = new AgentBuilder(mpiManager, scheduler, postOffice, output, notary, agentPackages, timeSeriesProvider, rngProvider);

		agentBuilder.createAgentsFromConfig(inputManager.getAgentConfigs());
		notary.setInitialContracts(inputManager.getContractPrototypes());
	}

	/**
	 * Loads simulation Setup from file and distributes it among all nodes;
	 * 
	 * @return {@link Setup} loaded from file
	 */
	static Setup loadAndDistributeSetup(MpiManager mpi) {
		SetupManager setupManager = new SetupManager(mpi);
		setupManager.rootLoadSetup();
		setupManager.distributeSetup();
		return setupManager.getSetup();
	}

	/** executes initial steps of agents, until all agents report "ready to run" */
	public void warmUp() {
		int warmUpTick = 0;
		while (scheduler.needsFurtherWarmUp()) {
			postOffice.synchroniseAddressBooks();
			postOffice.deliverMessages();
			scheduler.executeWarmUp();
			scheduler.sychroniseWarmUp();

			warmUpTick++;
			if (warmUpTick > MAX_WARM_UP_TICKS) {
				for (Agent agent : scheduler.getRemainingAgentsForWarmUp()) {
					logger.fatal("Warm-up not completed for " + agent);
				}
				throw new RuntimeException("Simulation warm-up not completed after " + MAX_WARM_UP_TICKS + " steps.");
			}
		}
		scheduler.sychronise();
		if (mpiManager.isRoot()) {
			System.out.println("Warm-up completed after " + warmUpTick + " ticks.");
		}
	}

	/** executes the simulation */
	public void run() {
		long startTime = System.currentTimeMillis();

		long tick = 0;
		proceedWithSchedule();
		while (scheduler.hasTasksRemaining()) {
			postOffice.synchroniseAddressBooks();
			postOffice.deliverMessages();
			output.tickBuffersAndWriteOutData();
			proceedWithSchedule();
			tick++;
		}
		output.closeAll();

		long stopTime = System.currentTimeMillis();
		DateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
		Date date = new Date();
		if (mpiManager.isRoot()) {
			System.out.println(dateFormat.format(date) + " :: Ran " + tick + " ticks in: " + (stopTime - startTime) + " ms");
		}
	}

	/**
	 * updates timeStamp of {@link OutputManager} to match upcoming simulation time, then schedules next actions; this
	 * order of actions must be maintained in order to get correct timeStamps for the output data; afterwards synchronises
	 * schedulers, so that each scheduler knows about the time of the next simulation step.
	 */
	private void proceedWithSchedule() {
		output.updateTimeStamp(scheduler.getNextTimeStep());
		scheduler.scheduleNext();
		scheduler.sychronise();
	}
}