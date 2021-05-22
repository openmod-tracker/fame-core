package de.dlr.gitlab.fame.agent.input;

import java.util.HashMap;
import java.util.List;
import de.dlr.gitlab.fame.protobuf.Field.NestedField;

/** Creates a new {@link ParameterData} by joining data from given {@link DataProvider} with given {@link Tree}
 *
 * @author Christoph Schimeczek, Achraf El Ghazi */
public final class Joiner {
	public static final String EX_PARAM_MISSING = "Missing input data for mandatory parameter ";
	public static final String DONT_INSTANTIATE = "Do not instantiate ";

	private Joiner() {
		throw new IllegalStateException(DONT_INSTANTIATE + Joiner.class.getSimpleName());
	}

	public static ParameterData join(Tree tree, DataProvider dataProvider) {
		HashMap<String, Object> data = new HashMap<>();
		extractData(tree, dataProvider.getFields(), dataProvider, data);
		return new ParameterData(data, "");
	}

	/** Extracts data from the given dataProvider and stores it to the provided HashMap - for all inner elements (and all of their
	 * inner elements as well) of the given TreeElement using the corresponding list of {@link NestedField}s.
	 * 
	 * @param element TreeElement that is parent to all Parameters with respect to the given nested fields
	 * @param fields List of nested fields that contain data corresponding to the {@link #innerParameters} of the given Parameter
	 * @param provider provides the actual data from the input file
	 * @param data HashMap to store each parameter with its associated address */
	private static void extractData(TreeElement element, List<NestedField> fields, DataProvider provider,
			HashMap<String, Object> data) {
		for (TreeElement innerElement : element.getInnerElements()) {
			NestedField matchingField = searchMatchingField(fields, innerElement.getName());
			if (innerElement.isPropagatedMandatory() && matchingField == null) {
				throw new RuntimeException(EX_PARAM_MISSING + innerElement);
			}
			if (matchingField != null) {
				if (innerElement instanceof Parameter) {
					data.put(innerElement.getAddress(), provider.getValue((Parameter) innerElement, matchingField));
				} else {
					extractData(innerElement, matchingField.getFieldList(), provider, data);
				}
			}
		}
	}

	/** Returns {@link NestedField} from given list matching the given name
	 * 
	 * @param nestedFields list of fields to be searched
	 * @param name FieldName searched for
	 * @return NestedField with matching name, null if no field name matches given name */
	private static NestedField searchMatchingField(List<NestedField> nestedFields, String name) {
		for (NestedField nestedField : nestedFields) {
			if (nestedField.getFieldName().equals(name)) {
				return nestedField;
			}
		}
		return null;
	}
}
