package de.dlr.gitlab.fame.communication.transfer;

import de.dlr.gitlab.fame.agent.Agent;

/** 
 * Interface for complex objects that can be transfered to other {@link Agent} 
 * 
 * @author Christoph Schimeczek
 */
public interface Portable {
	/** Adds all fields that are required for decomposition to given {@link ComponentCollector} */
	public void addComponentsTo(ComponentCollector collector);

	/** Populates all required fields with given components */
	public void populate(ComponentProvider provider);
}