package de.dlr.gitlab.fame.communication.stats;

import de.dlr.gitlab.fame.protobuf.Agent.ProtoMessage;

/** Creates communication statistics from assessed messages
 * 
 * @author Christoph Schimeczek */
public interface CommTracking {

	/** Assesses characteristics of given message
	 * 
	 * @param message to be assessed */
	public void assessMessage(ProtoMessage message);

	/** Print measures statistics to console in JSON format */
	public void printStatsJson();
}
