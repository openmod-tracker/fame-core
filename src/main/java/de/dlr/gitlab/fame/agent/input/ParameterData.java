package de.dlr.gitlab.fame.agent.input;

import java.util.HashMap;
import java.util.List;
import java.util.Set;
import org.apache.log4j.Logger;
import de.dlr.gitlab.fame.data.TimeSeries;
import de.dlr.gitlab.fame.util.Util;

/**
 * Handles data associated with a {@link ParameterTree}
 * 
 * @author Ulrich Frey, Achraf El Ghazi, Christoph Schimeczek
 */
public class ParameterData {
	public static final String WRONG_TYPE = " is not of type ";
	public static final String EX_UNKNOWN_PARAM = "No data or wrong path for parameter ";
	public static final String GROUP_MISSING = "Group could not be found: ";
	private static final Logger logger = Logger.getLogger(ParameterData.class);

	public final String parentPath;
	private final HashMap<String, AttributeData<?>> data;

	/** Indicates that data is missing */
	public class MissingDataException extends Exception {
		private static final long serialVersionUID = 1L;

		public MissingDataException(String parameterName) {
			super(parameterName);
		}
	}

	/** Creates a new {@link ParameterData} linking to the given data and path in the associated {@link ParameterTree} */
	ParameterData(HashMap<String, AttributeData<?>> data, String path) {
		this.data = data;
		this.parentPath = path;
	}

	/**
	 * Returns a new {@link ParameterData} linking to the subset of data available at the given path of the associated
	 * {@link ParameterTree}
	 * 
	 * @param path
	 *          of the group in the {@link ParameterTree}
	 * @return new {@link ParameterData} linking to the input data subset
	 * @throws MissingDataException
	 *           if no element address could be found to start with the given path
	 */
	public ParameterData getGroup(String path) throws MissingDataException {
		path = parentPath + path + ".";
		ensurePathHasElements(path);
		return new ParameterData(data, path);
	}

	/**
	 * @throws MissingDataException
	 *           if no element address could be found to start with the given path
	 */
	private void ensurePathHasElements(String path) throws MissingDataException {
		boolean matchFound = data.keySet().stream().anyMatch(s -> s.startsWith(path)); 
		if (!matchFound) {
			throw new MissingDataException(GROUP_MISSING + path);	
		}
	}

	/**
	 * @return the value of given class type T if an element is present at the path built from the given subPath and
	 *         the {@link #parentPath} of this {@link ParameterData} (in case this ParamContainer represents a group).
	 * 
	 * @throws MissingDataException
	 *           in case no element is present at the specified path
	 * @throws RuntimeException
	 *           in case element at the specified path cannot be cast to given class type
	 */
	private <T> T getAttributeData(String subPath, Class<T> clas) throws MissingDataException {
		String path = parentPath + subPath;
		if (!data.containsKey(path)) {
			throw new MissingDataException(EX_UNKNOWN_PARAM + path);
		}
		try {
			return clas.cast(data.get(path).get());
		} catch (ClassCastException e) {
			throw Util.logFatalException(logger, path + WRONG_TYPE + clas.getSimpleName());
		}
	}

	/**
	 * Returns {@link TimeSeries} at the given subPath of the associated {@link ParameterTree} group
	 * 
	 * @param subPath
	 *          Path within the associated {@link ParameterTree} group
	 * @return stored TimeSeries
	 * @throws MissingDataException
	 *           in case no data is stored at the given path
	 */
	public TimeSeries getTimeSeries(String subPath) throws MissingDataException {
		return getAttributeData(subPath, TimeSeries.class);
	}

	/**
	 * Returns Double at the given subPath of the associated {@link ParameterTree} group
	 * 
	 * @param subPath
	 *          Path within the associated {@link ParameterTree} group
	 * @return stored double value
	 * @throws MissingDataException
	 *           in case no data is stored at the given path
	 * 
	 */
	public Double getDouble(String subPath) throws MissingDataException {
		return getAttributeData(subPath, Double.class);
	}

	/**
	 * Returns String at the given subPath of the associated {@link ParameterTree} group
	 * 
	 * @param subPath
	 *          Path within the associated {@link ParameterTree} group
	 * @return stored String
	 * @throws MissingDataException
	 *           in case no data is stored at the given path
	 * 
	 */
	public String getString(String subPath) throws MissingDataException {
		return getAttributeData(subPath, String.class);
	}

	/**
	 * Returns Integer at the given subPath of the associated {@link ParameterTree} group
	 * 
	 * @param subPath
	 *          Path within the associated {@link ParameterTree} group
	 * @return stored Integer value
	 * @throws MissingDataException
	 *           in case no data is stored at the given path
	 * 
	 */
	public Integer getInteger(String subPath) throws MissingDataException {
		return getAttributeData(subPath, Integer.class);
	}

	/**
	 * Returns Enum<?> of the given type T at the specified subPath of the associated {@link ParameterTree} group
	 * 
	 * @param <T>
	 * @param subPath
	 *          Path within the associated {@link ParameterTree} group
	 * @param clas
	 *          type of the Enum to be retrieved
	 * @return stored Enum
	 * @throws MissingDataException
	 *           in case no data is stored at the given path
	 */
	public <T extends Enum<T>> T getEnum(String subPath, Class<T> clas) throws MissingDataException {
		return getAttributeData(subPath, clas);
	}

	/**
	 * Returns a List of Double values at the given subPath of the associated {@link ParameterTree} group
	 * 
	 * @param subPath
	 *          Path within the associated {@link ParameterTree} group
	 * @return List of stored Double values
	 * @throws MissingDataException
	 *           in case no data is stored at the given path
	 * 
	 */
	@SuppressWarnings("unchecked")
	public List<Double> getDoubleList(String subPath) throws MissingDataException {
		return (List<Double>) getAttributeData(subPath, List.class);
	}

	/**
	 * Returns a Set of all parameters (by address) that were retrieved from the input file
	 * 
	 * @return Set of available parameters by address
	 */
	public Set<String> getAvailableParameters() {
		return data.keySet();
	}
}