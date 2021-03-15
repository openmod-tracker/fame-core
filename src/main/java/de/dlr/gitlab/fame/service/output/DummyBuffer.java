package de.dlr.gitlab.fame.service.output;

import java.util.Arrays;

/**
 * An <b>inactive</b> data output buffer of a single agent; all given data is dumped directly
 * 
 * @author Christoph Schimeczek
 */
public final class DummyBuffer extends OutputBuffer {
	private double[][] values;

	/**
	 *  Constructs a {@link DummyBuffer}
	 * 
	 * @param className of the associated agent 
	 * @param agentId of the associated agent
	 * @param columnCount number of output columns for this agent class 
	 */
	public DummyBuffer(String className, long agentId, int columnCount) {
		super(className, agentId);
		values = new double[1][columnCount];
		Arrays.fill(values[0], Double.NaN);
	}

	/** dummy method; all given data is <b>not</b> stored but ignored */
	@Override
	public void store(Enum<?> type, double value) {}

	/** does nothing, as no data is stored */
	@Override
	public void clear() {}

	/**
	 * Returns an array of {@link Double#NaN}s for any specified timeIndex
	 * 
	 * @return an array of {@link Double#NaN}s for any specified timeIndex
	 */
	@Override
	public double[] getValues(int timeIndex) {
		return values[0];
	}
}