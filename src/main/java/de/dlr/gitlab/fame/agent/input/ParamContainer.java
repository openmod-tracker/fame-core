package de.dlr.gitlab.fame.agent.input;

import java.util.HashMap;
import java.util.List;
import de.dlr.gitlab.fame.agent.input.data.AttributeData;
import de.dlr.gitlab.fame.protobuf.Field.NestedField;

/**
 * @author Ulrich Frey, Achraf El Ghazi, Christoph Schimeczek
 */
public class ParamContainer {
	private final static String EX_PARAM_MISSING = "Missing input data for mandatory parameter ";	
	
	public final Parameter parameter;
	public final String parentPath;
	private final HashMap<String, AttributeData<?>> data;


	ParamContainer(Parameter parameter, DataProvider dataProvider) {
		this.parameter = parameter;
		parentPath = "";

		data = new HashMap<String, AttributeData<?>>();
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
	private void setData(String parentPath, Parameter parameter,
			List<NestedField> nestedFields, DataProvider dataProvider) {
		for (Parameter innerParameter : parameter.getInnerParameters()) {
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

	private ParamContainer(Parameter parameter, HashMap<String, AttributeData<?>> data, String path) {
		this.parameter = parameter;
		this.data = data;
		this.parentPath = path;
	}

	public ParamContainer getGroup(String path) {
		// TODO: also select sub-parameter node?
		return new ParamContainer(parameter, data, path + ".");
	}

	
	private AttributeData<?> getData(String subPath) {
		String path = parentPath + subPath;
		return data.get(path);
	}
}