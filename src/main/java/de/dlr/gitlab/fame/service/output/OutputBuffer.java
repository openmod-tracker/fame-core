package de.dlr.gitlab.fame.service.output;

/** Abstract data output buffer of a single agent
 * 
 * @author Christoph Schimeczek */
public abstract class OutputBuffer {
	private final String className;
	/** ID of the agent that writes to this {@link OutputBuffer} */
	protected final long agentId;

	/** Constructs an {@link OutputBuffer} for the specified agent with the given className
	 * 
	 * @param className name string of the agent class
	 * @param agentId UUID of the agent with the given class */
	protected OutputBuffer(String className, long agentId) {
		this.className = className;
		this.agentId = agentId;
	}

	/** Stores data in a buffer for later write-out
	 * 
	 * @param column {@link Enum} to identify the column associated with the given value
	 * @param value to be stored in the given column */
	public abstract void store(Enum<?> column, double value);

	/** Clears all values from data storage */
	public abstract void clear();

	/** Returns the ID of the associated agent
	 * 
	 * @return ID of the associated agent */
	final long getAgentId() {
		return agentId;
	};

	/** Returns all buffered values at the specified output timeIndex
	 * 
	 * @param timeIndex maps current tick count to position in the data storage arrays of all the buffers
	 * @return all values at the specified output timeIndex; order of the values reflects that of the header corresponding to the
	 *         associated agent's className */
	public abstract double[] getValues(int timeIndex);

	final String getClassName() {
		return className;
	}
}