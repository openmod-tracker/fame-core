package de.dlr.gitlab.fame.service.output;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A data output buffer of a single agent that buffers data for later storage to disc
 * 
 * @author Christoph Schimeczek
 */
public final class Buffer extends OutputBuffer {
	private static final HashMap<String, HashMap<String, Integer>> columnNameMap = new HashMap<>();
	private static int bufferIndex = 0;
	private final HashMap<String, Integer> columnNames;
	private double[][] values;

	/**
	 * Constructs a {@link Buffer}
	 * 
	 * @param className
	 *          of the associated agent
	 * @param agentId
	 *          of the associated agent
	 * @param outputInterval
	 *          tick count between file writing operations
	 * @param columnList
	 *          all possible output column {@link Enum}s of the associated agent
	 */
	public Buffer(String className, long agentId, int outputInterval, ArrayList<Enum<?>> columnList) {
		super(className, agentId);
		this.columnNames = getOrCreateClassSpecificMap(className);
		insertColumnNamesIfRequired(columnList);
		values = new double[outputInterval][columnList.size()];
		clear();
	}

	/**
	 * @return the output columnName to output columnId HashMap for the given class name; if the entry does not exist, a new entry is created and
	 *         returned
	 */
	private HashMap<String, Integer> getOrCreateClassSpecificMap(String className) {
		if (!columnNameMap.containsKey(className)) {
			columnNameMap.put(className, new HashMap<String, Integer>());
		}
		return columnNameMap.get(className);
	}

	/** adds the given output columns to the class specific HashMap, if no mapping exists yet */
	private void insertColumnNamesIfRequired(ArrayList<Enum<?>> columnList) {
		if (columnNames.isEmpty()) {
			for (int i = 0; i < columnList.size(); i++) {
				columnNames.put(columnList.get(i).name(), i);
			}
		}
	}

	/** stores data in a buffer for later write-out */
	@Override
	public void store(Enum<?> type, double value) {
		int columnId = columnNames.get(type.name());
		int timeIndex = bufferIndex;
		values[timeIndex][columnId] = value;
	}

	/** clears all values from data storage */
	@Override
	public void clear() {
		for (int i = 0; i < values.length; i++) {
			for (int j = 0; j < values[i].length; j++) {
				values[i][j] = Double.NaN;
			}
		}
	}

	/** @return all values in the order of this buffer of this agent at the specified output timeIndex */
	@Override
	public double[] getValues(int timeIndex) {
		return values[timeIndex];
	}

	/** the current buffering index of {@link OutputBuffer buffers} corresponding to the current simulation time */
	static void setBufferIndex(int newBufferIndex) {
		bufferIndex = newBufferIndex;
	}

	/**
	 * Returns the current buffering index corresponding to the current simulation time
	 * 
	 * @return current index to the {@link OutputBuffer} data buffer
	 */
	static int getBufferIndex() {
		return bufferIndex;
	}
}