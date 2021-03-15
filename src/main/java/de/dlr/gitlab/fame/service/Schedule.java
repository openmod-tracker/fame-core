package de.dlr.gitlab.fame.service;

import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;
import de.dlr.gitlab.fame.agent.Agent;
import de.dlr.gitlab.fame.time.TimeStamp;

/**
 * Schedule of all actions of local agents
 * 
 * @author Christoph Schimeczek
 */
public class Schedule {
	/**
	 * Data class to associate {@link Agent}s and reasons for their scheduling 
	 * 
	 * @author Ulrich Frey, Ben Fuchs
	 */
	class SchedulingData {
		private Agent agent;
		private ArrayList<Enum<?>> reasons;

		SchedulingData(Agent agent, ArrayList<Enum<?>> reasons) {
			this.agent = agent;
			this.reasons = reasons;
		}

		/** @return {@link Agent} */
		public Agent getAgent() {
			return agent;
		}

		/** @return reasons for scheduling */
		public ArrayList<Enum<?>> getReasons() {
			return reasons;
		}
	}

	private final TimeStamp initialTime;
	private final TimeStamp finalTime;
	private TimeStamp currentTime;
	private final TreeMap<TimeStamp, ArrayList<SchedulingData>> schedule = new TreeMap<>();

	/** creates a {@link Schedule} with specified initial and final simulation time */
	Schedule(long initialTime, long finalTime) {
		this.currentTime = new TimeStamp(initialTime - 1);
		this.finalTime = new TimeStamp(finalTime);
		this.initialTime = new TimeStamp(initialTime);
	}

	/** adds and registers a new action for the specified {@link Agent} at given {@link TimeStamp} */
	public void addSingleActionAt(Agent agent, TimeStamp scheduledTime, ArrayList<Enum<?>> reasons) {
		checkScheduleTimeIsInFuture(scheduledTime);
		ensureScheduleContainsKey(scheduledTime);
		ArrayList<SchedulingData> scheduledAgents = schedule.get(scheduledTime);
		scheduledAgents.add(new SchedulingData(agent, reasons));
	}

	/**
	 * @throws RuntimeException
	 *           if given {@link TimeStamp} is later than {@link #currentTime}
	 */
	private void checkScheduleTimeIsInFuture(TimeStamp timeStamp) {
		if (timeStamp.isLessEqualTo(currentTime)) {
			throw new RuntimeException("Actions can only be scheduled for the future.");
		}
	}

	/** Inserts new Array into {@link #schedule} if it doesn't exist already for the specified scheduled time */
	private void ensureScheduleContainsKey(TimeStamp scheduledTime) {
		if (!schedule.containsKey(scheduledTime)) {
			schedule.put(scheduledTime, new ArrayList<>());
		}
	}

	/**
	 * Returns next higher Entry in the schedule; updates {@link #currentTime}; removes this Entry from {@link #schedule}
	 * 
	 * @return next higher Entry in the schedule or, if no higher entry is present, an empty list of agents
	 */
	public ArrayList<SchedulingData> getNextScheduledEntry() {
		Map.Entry<TimeStamp, ArrayList<SchedulingData>> entry = schedule.higherEntry(currentTime);
		if (entry != null) {
			currentTime = entry.getKey();
			schedule.remove(currentTime);
			return entry.getValue();
		}
		return new ArrayList<SchedulingData>(0);
	}

	/**
	 * Returns {@link TimeStamp} of current simulation time
	 * 
	 * @return {@link TimeStamp} of current simulation time
	 */
	public TimeStamp getCurrentTime() {
		return currentTime;
	}

	/**
	 * Returns the {@link TimeStamp} of the next higher simulation time in which actions are scheduled, or of a time in a
	 * very distant future, i.e. {@link Long#MAX_VALUE}, if no tasks are scheduled
	 * 
	 * @return {@link TimeStamp} of the next higher simulation time in which actions are scheduled, or of a time in a very
	 *         distant future, i.e. {@link Long#MAX_VALUE}, if no tasks are scheduled
	 */
	public TimeStamp getNextTimeInSchedule() {
		Map.Entry<TimeStamp, ArrayList<SchedulingData>> entry = schedule.higherEntry(currentTime);
		if (entry != null) {
			return entry.getKey();
		}
		return new TimeStamp(Long.MAX_VALUE);
	}

	/**
	 * In case no actions are scheduled at the given {@link TimeStamp}, an empty event is inserted into this
	 * {@link Schedule}
	 */
	public void insertTimeWhenNecessary(TimeStamp nextScheduledTime) {
		if (nextScheduledTime.isLessEqualTo(finalTime) && !schedule.containsKey(nextScheduledTime)) {
			schedule.put(nextScheduledTime, new ArrayList<>());
		}
	}

	/**
	 * Returns true if tasks remain to be scheduled up to final time of the simulation
	 * 
	 * @return true if tasks remain to be scheduled up to final time of the simulation
	 */
	public boolean hasTasksRemaining() {
		return !schedule.isEmpty() && getNextTimeInSchedule().isLessEqualTo(finalTime);
	}

	/**
	 * Returns initial {@link TimeStamp} of simulation
	 * 
	 * @return initial {@link TimeStamp} of simulation
	 */
	public TimeStamp getInitialTime() {
		return initialTime;
	}
}