package de.dlr.gitlab.fame.agent.input;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import de.dlr.gitlab.fame.agent.Agent;
import de.dlr.gitlab.fame.agent.input.data.AttributeData;
import de.dlr.gitlab.fame.protobuf.Field.NestedField;

/** Input parameters for {@link Agent}s organised in a hierarchical way
 * 
 * Use create()-functions to set up a new root node, add()-functions to add new Parameters but stay on the same level, or addLower()-functions to add
 * new Parameters and directly descend into them. Use up()-functions to ascend to higher levels of the hierarchy or jump back to the root node with
 * root().
 *
 * @author Achraf El Ghazi, Ulrich Frey, Christoph Schimeczek */
public final class Parameter {
	private final static String EX_NO_PARENT = "No parent exists for Parameter ";
	private final static String EX_NO_NAME = "No name specified for component Parameter ";
	private final static String EX_POSITIVE_LEVEL = "Level must be greater than 0";
	private final static String EX_NO_DETAIL = "Detail missing for leaf parameter ";
	private final static String EX_PARAM_MISSING = "Missing input data for mandatory parameter ";

	/** Name of this {@link Parameter} */
	private final String name;
	/** Parent {@link Parameter} of this Parameter, null for root Parameter nodes */
	private Parameter parent;
	/** Optionally specified {@link Detail} for this Parameter - inherited from {@link #parent} if not specified */
	private Detail detail;
	/** True if this {@link Parameter} is mandatory in the input data; derived from {@link #detail} if present, false otherwises */
	private boolean propagatedMandatory;
	/** Optionally nested {@link Parameter}s that have this Parameter as their {@link #parent} */
	private final ArrayList<Parameter> innerParameters = new ArrayList<>();

	private HashMap<String, AttributeData> data;

	/** Creates a new {@link Parameter}, to be used by public static "create" functions */
	private Parameter(String name, Parameter parent, Detail detail) {
		this.name = name;
		this.parent = parent;
		this.detail = detail;
	}

	/** Creates a new {@link Parameter} root - start with this to create a new <b>top-level</b> set of input Parameters for an {@link Agent}.
	 * 
	 * @return a new root node {@link Parameter} without any name, parent or {@link Detail} - if you want to attach Details valid for all children, use
	 *         {@link #create(Detail)} instead */
	public static Parameter create() {
		return new Parameter(null, null, null);
	}

	/** Starts a new {@link Parameter} <b>component set</b> to be later use as subset of another Parameter - if you want to create a new top-level input
	 * Parameter for one of your {@link Agent}'s use {@link #create()} instead - if you want to additionally specify {@link Detail}s use
	 * {@link #create(String, Detail)} instead.
	 * 
	 * @param name
	 *          to be assigned to the new {@link Parameter} set
	 * @return a new node of {@link Parameter} with the given name, but without parent or {@link Detail} */
	public static Parameter create(String name) {
		return new Parameter(name, null, null);
	}

	/** Creates a new {@link Parameter} root - start with this to create a new <b>top-level</b> set of input Parameters for an {@link Agent}.
	 * 
	 * @param detail
	 *          specifications for that {@link Parameter} valid for this Parameter and its sub-components
	 * @return a new root node {@link Parameter} without any name or parent but attached {@link Detail}s valid for all children - if you want no Details
	 *         attached use {@link #create()} instead. */
	public static Parameter create(Detail detail) {
		return new Parameter(null, null, detail);
	}

	/** Starts a new {@link Parameter} <b>component set</b> to be later use as subset of another Parameter - if you want to create a new top-level input
	 * Parameter for one of your {@link Agent}'s use {@link #create()} instead - if you do not want to specify {@link Detail}s use
	 * {@link #create(String)} instead.
	 * 
	 * @param name
	 *          to be assigned to the new {@link Parameter} set
	 * @param detail
	 *          specifications for that {@link Parameter} valid for this Parameter and its sub-components
	 * @return a new node of {@link Parameter} with the given name, but without parent or {@link Detail} */
	public static Parameter create(String name, Detail detail) {
		return new Parameter(name, null, detail);
	}

	/** Creates a new {@link Parameter} with the given name and adds it as component of the Parameter add() was applied to. Use this function to add
	 * Parameters while staying on the same level of the hierarchy. In order to descend to the newly created component, use {@link #addLower(String)}
	 * instead.
	 * 
	 * @param name
	 *          of the new {@link Parameter} component
	 * @return the {@link Parameter} that add() was applied to */
	public Parameter add(String name) {
		innerParameters.add(new Parameter(name, this, null));
		return this;
	}

	/** Creates a new {@link Parameter} with the given name and {@link Detail} and adds it as component of the Parameter add() was applied to. Use this
	 * function to add Parameters while staying on the same level of the hierarchy. In order to descend to the newly created component, use
	 * {@link #addLower(String, Detail)} instead.
	 * 
	 * @param name
	 *          of the new {@link Parameter} component
	 * @param detail
	 *          specifications for the newly created {@link Parameter} (and its components, if any)
	 * @return the {@link Parameter} that add() was applied to */
	public Parameter add(String name, Detail detail) {
		innerParameters.add(new Parameter(name, this, detail));
		return this;
	}

	/** Adds a deep copy of the given {@link Parameter} as component of the Parameter add() was applied to. The supplied Parameter can be reused
	 * elsewhere without interference. Note that the given component Parameter needs to be named.
	 * 
	 * @param parameter
	 *          a named {@link Parameter}; its parent will be ignored; optional {@link Detail} will be reused
	 * @return the {@link Parameter} that add() was applied to */
	public Parameter add(Parameter parameter) {
		if (parameter.name != null) {
			innerParameters.add(parameter.deepCopy(this));
		} else {
			throw new RuntimeException(EX_NO_NAME + parameter);
		}
		return this;
	}

	/** Returns a deep copy of the {@link Parameter} it was called upon, linking it to the given Parameter as its parent.
	 * 
	 * @param parent
	 *          the {@link #parent} to be set to the newly returned copy
	 * @return deep copy of this {@link Parameter} */
	private Parameter deepCopy(Parameter parent) {
		Parameter copy = new Parameter(name, parent, detail);
		for (Parameter parameter : innerParameters) {
			Parameter subParamCopy = parameter.deepCopy(copy);
			copy.innerParameters.add(subParamCopy);
		}
		return copy;
	}

	/** Creates a new {@link Parameter} with the given name and adds it as component of the Parameter add() was applied to. Use this function to descend
	 * to the newly created component and add further sub-components as needed. In order to stay on the same hierarchy level and add multiple Parameters
	 * to the same parent, use {@link #add(String)} instead.
	 * 
	 * @param name
	 *          of the new {@link Parameter} component
	 * @return the newly created {@link Parameter} component */
	public Parameter addLower(String name) {
		Parameter newParameter = new Parameter(name, this, null);
		innerParameters.add(newParameter);
		return newParameter;
	}

	/** Creates a new {@link Parameter} with the given name and {@link Detail} and adds it as component of the Parameter add() was applied to. Use this
	 * function to descend to the newly created component and add further sub-components as needed. In order to stay on the same hierarchy level and add
	 * multiple Parameters to the same parent, use {@link #add(String)} instead.
	 * 
	 * @param name
	 *          of the new {@link Parameter} component
	 * @param detail
	 *          specifications for the newly created {@link Parameter} (and its components, if any)
	 * @return the newly created {@link Parameter} component */
	public Parameter addLower(String name, Detail detail) {
		Parameter newParameter = new Parameter(name, this, detail);
		innerParameters.add(newParameter);
		return newParameter;
	}

	/** Returns the immediate parent {@link Parameter} of the Parameter that up() was applied to.
	 * 
	 * @return direct {@link #parent} of the Parameter that up() was applied to */
	public Parameter up() {
		if (parent != null) {
			return parent;
		} else {
			throw new RuntimeException(EX_NO_PARENT + this);
		}
	}

	/** Returns the nth {@link #parent} of the Parameter that up() was applied to, where n is the specified level.
	 * 
	 * @param level
	 *          positive integer, not exceeding the current depth in the hierarchy
	 * @return nth parent of the Parameter that up(n) was applied to */
	public Parameter up(int level) {
		if (level < 1) {
			throw new RuntimeException(EX_POSITIVE_LEVEL);
		}
		if (parent != null) {
			if (level > 1) {
				return parent.up(level - 1);
			} else {
				return parent;
			}
		} else {
			throw new RuntimeException(EX_NO_PARENT + this);
		}
	}

	/** @return the highest {@link #parent} (i.e. root Parameter) in the hierarchy of the Parameter that root() was applied to. */
	public Parameter root() {
		if (parent != null) {
			return parent.root();
		} else {
			return this;
		}
	}

	/** Reads Input data from the given {@link DataHandler}, checks them for completeness and stores them internally for easy access. Throws a
	 * {@link RuntimeException} in case a Parameter is {@link #propagatedMandatory} but not present in the given DataHandler.
	 * 
	 * @param dataHandler
	 *          a {@link DataHandler} with content with matching tree structure to this {@link Parameter} */
	public void read(DataHandler dataHandler) {
		Parameter root = this.root();
		propagateDetails(root);
		propagateMandatory(root);

		List<NestedField> nestedFields = dataHandler.getFields();
		setData(root, nestedFields);
	}

	/** Propagates {@link Detail}s down the parameter tree: child inherits parent's detail if the child has no detail on its own. Throws
	 * RuntimeException if any leaf node has no detail despite propagation.
	 * 
	 * @param parameter
	 *          node to be propagated from */
	private void propagateDetails(Parameter parameter) {
		for (Parameter innerParameter : parameter.innerParameters) {
			if (innerParameter.detail == null) {
				innerParameter.detail = parameter.detail;
			}
			propagateDetails(innerParameter);
		}
		if (parameter.isLeafNode() && parameter.detail == null) {
			throw new RuntimeException(EX_NO_DETAIL + parameter);
		}
	}

	/** @return true if no {@link #innerParameters} are present, otherwise false */
	private boolean isLeafNode() {
		return innerParameters.size() == 0;
	}

	/** Sets {@link #propagatedMandatory} for the given {@link Parameter} and all children: True if any inner parameter is mandatory. Throws a
	 * {@link RuntimeException} in case a nested Parameter is {@link #propagatedMandatory} but has no matching NestedField.
	 * 
	 * @param parameter
	 *          node for which the value mandatory is set (and its children).
	 * @return True if any inner parameter is mandatory. */
	private boolean propagateMandatory(Parameter parameter) {
		boolean mandatory = parameter.detail == null ? false : parameter.detail.isMandatory();
		for (Parameter innerParameter : parameter.innerParameters) {
			mandatory = mandatory || propagateMandatory(innerParameter);
		}
		parameter.propagatedMandatory = mandatory;
		return mandatory;
	}

	/** Sets data for all {@link #innerParameters} (and their descendants) of the given Parameter using the given list of {@link NestedField}s.
	 * 
	 * @param parameter
	 *          the Parameter that is parent to all Parameters corresponding to the given nested fields
	 * @param nestedFields
	 *          List of nested fields that contain data corresponding to the {@link #innerParameters} of the given Parameter */
	private void setData(Parameter parameter, List<NestedField> nestedFields) {
		for (Parameter innerParameter : parameter.innerParameters) {
			String parameterName = innerParameter.name;
			NestedField matchingField = searchMatchingField(nestedFields, parameterName);
			if (innerParameter.propagatedMandatory && matchingField == null) {
				throw new RuntimeException(EX_PARAM_MISSING + innerParameter);
			}
			if (matchingField != null) {
				if (innerParameter.isLeafNode()) {
					// TODO: read & set data in Parameter
				} else {
					setData(innerParameter, matchingField.getFieldList());
				}
			}
		}
	}

	/** Returns {@link NestedField} from given list matching the given name
	 * 
	 * @param nestedFields
	 *          list of fields to be searched
	 * @param name
	 *          FieldName searched for
	 * @return NestedField with matching name, null if no field name matches given name */
	private NestedField searchMatchingField(List<NestedField> nestedFields, String name) {
		for (NestedField nestedField : nestedFields) {
			if (nestedField.getFieldName().equals(name)) {
				return nestedField;
			}
		}
		return null;
	}

	/** @return {@link #name} */
	public String getName() {
		return name;
	}

	/** @return {@link #detail} */
	public Detail getDetail() {
		return detail;
	}

	/** @return {@link #innerParameters} */
	public ArrayList<Parameter> getInnerParameters() {
		return innerParameters;
	}

	@Override
	public String toString() {
		return name;
	}

	// public void checkIdentifiersOrFail(ArrayList<String> identifiers, int level)
	// {
	// String myIdentifier = identifiers.get(level);
	// for (Parameter parameter : innerParameters) {
	// if (parameter.getName().matches(myIdentifier)) {
	// if (innerParameters == null && identifiers.size() > level + 1) {
	// throw new RuntimeException("Parameter '" + name + "' has no inner
	// parameters");
	// } else if (identifiers.size() <= level + 1 && innerParameters != null) {
	// throw new RuntimeException("Parameter '" + name + "' is of type block and
	// cannot be addressed.");
	// } else if (identifiers.size() > level + 1) {
	// parameter.checkIdentifiersOrFail(identifiers, level + 1);
	// return;
	// }
	// }
	// }
	// throw new RuntimeException("Parameter '" + name + "' has no inner parameter
	// named '" + myIdentifier + "'");
	// }
}
