package de.dlr.gitlab.fame.agent.input;

import java.util.HashMap;
import java.util.List;
import de.dlr.gitlab.fame.protobuf.Field.NestedField;

/**
 * Creates a new {@link ParameterData} by joining data from given {@link DataProvider} with given {@link ParameterTree}
 *
 * @author Christoph Schimeczek, Achraf El Ghazi
 */
public final class Joiner {
	public static final String EX_PARAM_MISSING = "Missing input data for mandatory parameter ";
	public static final String DONT_INSTANTIATE = "Do not instantiate ";
	
	private Joiner() {
		throw new IllegalStateException(DONT_INSTANTIATE + Joiner.class.getSimpleName());
	}

	static ParameterData join(ParameterTree parameter, DataProvider dataProvider) {
		HashMap<String, AttributeData<?>> data = new HashMap<>();
		List<NestedField> nestedFields = dataProvider.getFields();
		setData(null, parameter.root(), nestedFields, dataProvider, data);
		return new ParameterData(data, "");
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
	private static void setData(String parentPath, ParameterTree parameter, List<NestedField> nestedFields,
			DataProvider dataProvider, HashMap<String, AttributeData<?>> data) {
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
					setData(path, innerParameter, matchingField.getFieldList(), dataProvider, data);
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
	private static NestedField searchMatchingField(List<NestedField> nestedFields, String name) {
		for (NestedField nestedField : nestedFields) {
			if (nestedField.getFieldName().equals(name)) {
				return nestedField;
			}
		}
		return null;
	}
}
