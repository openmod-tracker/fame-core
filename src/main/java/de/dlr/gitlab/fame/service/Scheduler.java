package de.dlr.gitlab.fame.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.apache.log4j.Logger;
import de.dlr.gitlab.fame.agent.Agent;
import de.dlr.gitlab.fame.agent.Agent.WarmUpStatus;
import de.dlr.gitlab.fame.agent.PlannedAction;
import de.dlr.gitlab.fame.mpi.Constants;
import de.dlr.gitlab.fame.mpi.Constants.Tag;
import de.dlr.gitlab.fame.mpi.MpiManager;
import de.dlr.gitlab.fame.protobuf.Input.InputData.SimulationParam;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle;
import de.dlr.gitlab.fame.protobuf.Mpi.MpiMessage;
import de.dlr.gitlab.fame.protobuf.Services.ScheduledTime;
import de.dlr.gitlab.fame.protobuf.Services.ScheduledTime.Builder;
import de.dlr.gitlab.fame.protobuf.Services.WarmUpMessage;
import de.dlr.gitlab.fame.service.scheduling.Schedule;
import de.dlr.gitlab.fame.service.scheduling.ScheduleSlot;
import de.dlr.gitlab.fame.time.TimeStamp;

/**
 * Manages the activation of all {@link Agent Agents} on its process, the synchronisation with of all agents across the
 * simulation. Keeps track of count of scheduled actions per agent and ensures agents don't "drop out of simulation" by
 * accidentally not having scheduled actions.
 * 
 * @author Christoph Schimeczek, Benjamin Fuchs
 */
public class Scheduler extends Service {
	public static final String ERR_NO_MORE_ACTIONS = " has no remaining actions."; 
	public static final String ERR_ACTION_COUNT_NEGATIVE = "Negative count of scheduled actions for agent ";
	
	private static final Logger logger = Logger.getLogger(Scheduler.class);
	private Schedule schedule;
	private HashMap<Long, Integer> scheduledActionsByAgentId = new HashMap<Long, Integer>();
	private ArrayList<Agent> agentsForWarmUp = new ArrayList<>();
	private boolean needsFurtherWarmUp = true;

	/** Constructs a {@link Scheduler} using the specified {@link MpiManager} */
	Scheduler(MpiManager mpi) {
		super(mpi);
	}

	/** Set first and last simulation step */
	void initialise(SimulationParam config) {
		schedule = new Schedule(config.getStartTime(), config.getStopTime());
	}

	/** register an {@link Agent} at this {@link Scheduler} */
	void registerAgent(Agent agent) {
		agentsForWarmUp.add(agent);
	}

	/**
	 * Task this {@link Scheduler} to call the specified {@link Agent} <b>at</b> a given {@link TimeStamp} with the given
	 * {@link ArrayList} of reasons
	 */
	public void addActionAt(Agent agent, PlannedAction action) {
		schedule.addSingleActionAt(agent, action.getTimeStamp(), action.getSchedulingReason());
		addActionToRegister(agent.getId());
	}

	/** Increase action counter of the specified {@link Agent} by ID */
	private void addActionToRegister(long agentId) {
		int newScheduledActionCount = getNumOfScheduledActions(agentId) + 1;
		scheduledActionsByAgentId.put(agentId, newScheduledActionCount);
	}

	/** @return number of pending actions for specified {@link Agent} by ID */
	private int getNumOfScheduledActions(long agentId) {
		return scheduledActionsByAgentId.getOrDefault(agentId, 0);
	}

	/**
	 * Called by {@link Simulator}; steps to next higher entry in {@link #schedule}, updates {@link #currentTime},
	 * performs all actions scheduled for currentTime, removes entry from {@link #schedule}
	 */
	void scheduleNext() {
		ScheduleSlot scheduleSlot = schedule.getNextScheduledEntry();
		for (Agent agent : scheduleSlot.getScheduleAgents()) {
			removeActionFromRegister(agent.getId()); // has to be removed before agent may ask for remaining action count
			agent.executeActions(scheduleSlot.getReasons(agent));
			checkHasActionsRemaining(agent);
		}
	}

	/** logs error if Agent runs out of actions */
	private void checkHasActionsRemaining(Agent agent) {
		if (getNumOfScheduledActions(agent.getId()) <= 0) {
			logger.error(agent + ERR_NO_MORE_ACTIONS);	
		}	
	}

	/**
	 * Returns the {@link TimeStamp} of the next timeStep - call this only after synchronisation of all {@link Scheduler
	 * schedulers}
	 * 
	 * @return {@link TimeStamp} of the next timeStep
	 */
	TimeStamp getNextTimeStep() {
		return schedule.getNextTimeInSchedule();
	}

	/** Decrease action counter of the specified {@link Agent} by ID */
	private void removeActionFromRegister(long agentId) {
		int newScheduledActionCount = getNumOfScheduledActions(agentId) - 1;
		if (newScheduledActionCount < 0) {
			logger.error(ERR_ACTION_COUNT_NEGATIVE + agentId);
		}
		scheduledActionsByAgentId.put(agentId, newScheduledActionCount);
	}

	/**
	 * Called by {@link Simulator}; synchronise with {@link Scheduler schedulers} from other processes, updates next
	 * higher entry in schedule
	 */
	void sychronise() {
		TimeStamp nextScheduledTime = schedule.getNextTimeInSchedule();
		Bundle bundle = reportNextScheduledTimeToRoot(nextScheduledTime);
		bundle = whenRootThenBundleNextTime(bundle);
		nextScheduledTime = receiveNextScheduledTimeFromRoot(bundle);
		schedule.insertTimeWhenNecessary(nextScheduledTime);
	}

	/**
	 * Sends next scheduled time to root
	 * 
	 * @return {@link Bundle} of all (root) or own (other processes) scheduled next time(s)
	 */
	private Bundle reportNextScheduledTimeToRoot(TimeStamp nextScheduledTime) {
		Builder scheduledTimeBuilder = ScheduledTime.newBuilder().setTimeStep(nextScheduledTime.getStep());
		Bundle bundle = super.createBundleForScheduledTime(scheduledTimeBuilder);
		return mpi.aggregateMessagesAt(bundle, Constants.ROOT, Tag.SCHEDULE);
	}

	/**
	 * Root defines next TimeStamp to be addressed by schedulers
	 * 
	 * @return {@link Bundle} of next TimeStamp closest to and higher than current time (root) or own next scheduled time
	 *         (other processes)
	 */
	private Bundle whenRootThenBundleNextTime(Bundle bundle) {
		if (mpi.isRoot()) {
			long nextScheduledTimeStep = findLowestNextScheduledTime(bundle.getMessageList());
			bundle = super.createBundleForScheduledTime(ScheduledTime.newBuilder().setTimeStep(nextScheduledTimeStep));
		}
		return bundle;
	}

	/**
	 * Returns the closest {@link TimeStamp} later than {@link #currentTime} from a list of {@link MpiMessage}s
	 * 
	 * @return the lowest next scheduled time step from a list of {@link ScheduledTime} messages
	 */
	private long findLowestNextScheduledTime(List<MpiMessage> messages) {
		long nextScheduledTime = Long.MAX_VALUE;
		for (MpiMessage message : messages) {
			long time = message.getScheduledTime().getTimeStep();
			nextScheduledTime = Math.min(nextScheduledTime, time);
		}
		return nextScheduledTime;
	}

	/**
	 * Receive next scheduled time broadcasted from root
	 * 
	 * @return the next scheduled time higher than and closest to the current time from any of the schedulers
	 */
	private TimeStamp receiveNextScheduledTimeFromRoot(Bundle bundle) {
		bundle = mpi.broadcast(bundle, Constants.ROOT);
		ScheduledTime scheduledTimeMessage = bundle.getMessage(0).getScheduledTime();
		return new TimeStamp(scheduledTimeMessage.getTimeStep());
	}

	/**
	 * Returns true if any process has remaining tasks to be scheduled up to final time of the simulation
	 * 
	 * @return true if any process has remaining tasks to be scheduled up to final time of the simulation
	 */
	boolean hasTasksRemaining() {
		return schedule.hasTasksRemaining();
	}

	/**
	 * Returns current simulation time
	 * 
	 * @return current simulation time
	 */
	public TimeStamp getCurrentTime() {
		return schedule.getCurrentTime();
	}

	/**
	 * Returns true if any process needs further warm-up for its local agents
	 * 
	 * @return true, if any process needs further warm-up for its local agents
	 */
	public boolean needsFurtherWarmUp() {
		return needsFurtherWarmUp;
	}

	/** Executes warm-up for all local agents, if necessary */
	public void executeWarmUp() {
		TimeStamp initialTime = schedule.getInitialTime();
		for (int agentIndex = (agentsForWarmUp.size() - 1); agentIndex >= 0; agentIndex--) {
			WarmUpStatus warmUpStatus = agentsForWarmUp.get(agentIndex).executeWarmUp(initialTime);
			if (warmUpStatus == WarmUpStatus.COMPLETED) {
				agentsForWarmUp.remove(agentIndex);
			}
		}
	}

	/** Synchronises need for warm-up among all processes */
	public void sychroniseWarmUp() {
		WarmUpMessage.Builder warmUpBuilder = WarmUpMessage.newBuilder().setNeeded(agentsForWarmUp.size() > 0);
		Bundle bundle = super.createBundleForWarmUpMessage(warmUpBuilder);
		bundle = mpi.aggregateMessagesAt(bundle, Constants.ROOT, Tag.WARM_UP);
		if (mpi.isRoot()) {
			bundle = anyProcessNeedsWarmUp(bundle);
		}
		bundle = mpi.broadcast(bundle, Constants.ROOT);
		needsFurtherWarmUp = bundle.getMessage(0).getWarmUp().getNeeded();
	}

	/**
	 * @return a {@link Bundle} with {@link WarmUpMessage}, that equals true if any process needs another warm-up
	 *         iteration
	 */
	private Bundle anyProcessNeedsWarmUp(Bundle bundle) {
		boolean warmUpNeeded = false;
		for (MpiMessage message : bundle.getMessageList()) {
			if (message.getWarmUp().getNeeded()) {
				warmUpNeeded = true;
			}
		}
		WarmUpMessage.Builder warmUpBuilder = WarmUpMessage.newBuilder().setNeeded(warmUpNeeded);
		return super.createBundleForWarmUpMessage(warmUpBuilder);
	}

	/**
	 * Returns the set of local {@link Agent agents} that haven't yet completed their warm-up phase
	 * 
	 * @return the set of local {@link Agent agents} that haven't yet completed their warm-up phase
	 */
	public ArrayList<Agent> getRemainingAgentsForWarmUp() {
		return agentsForWarmUp;
	}
}