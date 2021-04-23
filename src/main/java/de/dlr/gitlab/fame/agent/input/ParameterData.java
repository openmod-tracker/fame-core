package de.dlr.gitlab.fame.agent.input;

import java.util.HashMap;
import java.util.List;
import org.apache.log4j.Logger;
import de.dlr.gitlab.fame.data.TimeSeries;
import de.dlr.gitlab.fame.protobuf.Field.NestedField;
import de.dlr.gitlab.fame.util.Util;

/**
 * Handles data associated with a {@link ParameterTree}
 * 
 * @author Ulrich Frey, Achraf El Ghazi, Christoph Schimeczek
 */
public class ParameterData {
	private static final String EX_PARAM_MISSING = "Missing input data for mandatory parameter ";
	private static final Logger logger = Logger.getLogger(ParameterData.class);

	public final String parentPath;
	private final HashMap<String, AttributeData<?>> data;

	/** Indicates that data is missing */
	public class MissingDataException extends Exception {
		private static final long serialVersionUID = 1L;
		private static final String EX_UNKNOWN_PARAM = "No data or wrong path for parameter ";

		public MissingDataException(String parameterName) {
			super(EX_UNKNOWN_PARAM + parameterName);
		}
	}

	/** Creates a new {@link ParameterData} by connecting data from given {@link DataProvider} with given {@link ParameterTree} */
	ParameterData(ParameterTree parameter, DataProvider dataProvider) {
		this.parentPath = "";
		this.data = new HashMap<String, AttributeData<?>>();

		List<NestedField> nestedFields = dataProvider.getFields();
		setData(null, parameter.root(), nestedFields, dataProvider);
	}

	/**
	 * Sets data for all {@link #innerParameters} (and their descendants) of the given Parameter using the given list of
	 * {@link NestedField}s.
	 * 
	 * @param parameter
	 *          the Parameter that is parent to all Parameters corresponding to the given nested fields
	 * @param nestedFields
	 *          List of nested fields that contain data corresponding to the {@link #innerParameters} of the given Parameter
	 */
	private void setData(String parentPath, ParameterTree parameter, List<NestedField> nestedFields,
			DataProvider dataProvider) {
		for (ParameterTree innerParameter : parameter.getInnerParameters()) {
			NestedField matchingField = searchMatchingField(nestedFields, innerParameter.getName());
			if (innerParameter.isPropagatedMandatory() && matchingField == null) {
				throw new RuntimeException(EX_PARAM_MISSING + innerParameter);
			}
			if (matchingField != null) {
				String path = parentPath != null ? parentPath + "." + innerParameter.getName() : innerParameter.getName();
				if (innerParameter.isLeafNode()) {
					data.put(path, dataProvider.getValue(innerParameter.getDetail(), matchingField));
				} else {
					setData(path, innerParameter, matchingField.getFieldList(), dataProvider);
				}
			}
		}
	}

	/**
	 * Returns {@link NestedField} from given list matching the given name
	 * 
	 * @param nestedFields
	 *          list of fields to be searched
	 * @param name
	 *          FieldName searched for
	 * @return NestedField with matching name, null if no field name matches given name
	 */
	private NestedField searchMatchingField(List<NestedField> nestedFields, String name) {
		for (NestedField nestedField : nestedFields) {
			if (nestedField.getFieldName().equals(name)) {
				return nestedField;
			}
		}
		return null;
	}

	/**
	 * Returns a new {@link ParameterData} linking to the subset of data available at the given path of the associated
	 * {@link ParameterTree}
	 * 
	 * @param path
	 *          of the group in the {@link ParameterTree}
	 * @return new {@link ParameterData} linking to the input data subset
	 */
	public ParameterData getGroup(String path) {
		if (!parentPath.isEmpty()) {
			path = parentPath + path;
		}
		return new ParameterData(data, path + ".");
	}

	/** Creates a new {@link ParameterData} linking to the given data and path in the associated {@link ParameterTree} */
	private ParameterData(HashMap<String, AttributeData<?>> data, String path) {
		this.data = data;
		this.parentPath = path;
	}

	/**
	 * @return an {@link AttributeData} of given class type T if an element is present at the path built from the given subPath and
	 *         the {@link #parentPath} of this {@link ParameterData} (in case this ParamContainer represents a group).
	 * 
	 * @throws MissingDataException
	 *           in case no element is present at the specified path
	 * @throws RuntimeException
	 *           in case element at the specified path cannot be cast to given class type
	 */
	@SuppressWarnings("unchecked")
	private <T> AttributeData<T> getAttributeData(String subPath, Class<T> clas) throws MissingDataException {
		String path = parentPath + subPath;
		if (!data.containsKey(path)) {
			throw new MissingDataException(path);
		}
		try {
			return (AttributeData<T>) data.get(path);
		} catch (ClassCastException e) {
			String message = path + " is not of Type " + clas.getSimpleName();
			throw Util.logFatalException(logger, message);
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
		return getAttributeData(subPath, TimeSeries.class).get();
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
		return getAttributeData(subPath, Double.class).get();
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
		return getAttributeData(subPath, String.class).get();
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
		return getAttributeData(subPath, Integer.class).get();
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
		return getAttributeData(subPath, clas).get();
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
		return (List<Double>) getAttributeData(subPath, List.class).get();
	}
}