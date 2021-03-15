package de.dlr.gitlab.fame.agent;

import java.util.ArrayList;
import java.util.Arrays;
import de.dlr.gitlab.fame.time.TimeStamp;

/** 
 * An action planned at a certain {@link TimeStamp} for a List of scheduling reasons
 * 
 * @author Ben Fuchs, Ulrich Frey, Christoph Schimeczek
 */
public class PlannedAction {
	private final TimeStamp timeStamp;
	private final ArrayList<Enum<?>> schedulingReasons;
	
	public PlannedAction(TimeStamp timeStamp, Enum<?>... schedulingReasons) {
		this.timeStamp = timeStamp;
		this.schedulingReasons = new ArrayList<>();
		this.schedulingReasons.addAll(Arrays.asList(schedulingReasons));
	}

	public TimeStamp getTimeStamp() {
		return timeStamp;
	}

	public ArrayList<Enum<?>> getSchedulingReasons() {
		return schedulingReasons;
	}
}