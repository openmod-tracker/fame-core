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
		extractData(null, parameter.root(), dataProvider.getFields(), dataProvider, data);
		return new ParameterData(data, "");
	}

	/**
	 * Extracts data from the given dataProvider and stores it to the provided data-HashMa - for all {@link #innerParameters} (and
	 * all of their inner elements) of the given ParameterTree using the corresponding list of {@link NestedField}s.
	 * 
	 * @param parentPath
	 *          address to the parent element
	 * @param parameter
	 *          the ParameterTree that is parent to all Parameters with respect to the given nested fields
	 * @param nestedFields
	 *          List of nested fields that contain data corresponding to the {@link #innerParameters} of the given Parameter
	 * @param dataProvider
	 *          provides the actual data from the input file
	 * @param data
	 *          HashMap to store each parameter with its associated address
	 */
	private static void extractData(String parentPath, ParameterTree parameter, List<NestedField> nestedFields,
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
					extractData(path, innerParameter, matchingField.getFieldList(), dataProvider, data);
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
