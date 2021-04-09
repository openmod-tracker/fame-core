package de.dlr.gitlab.fame.agent.input;

import java.util.ArrayList;
import de.dlr.gitlab.fame.agent.Agent;

/**
 * Input parameters for {@link Agent}s organised in a hierarchical way
 * 
 * Use create()-functions to set up a new root node, add()-functions to add new Parameters but stay on the same level, or
 * addLower()-functions to add new Parameters and directly descend into them. Use up()-functions to ascend to higher levels of the
 * hierarchy or jump back to the root node with root().
 *
 * @author Achraf El Ghazi, Ulrich Frey, Christoph Schimeczek
 */
public final class ParameterTree {
	private final static String EX_NO_PARENT = "No parent exists for Parameter ";
	private final static String EX_NO_NAME = "No name specified for component Parameter ";
	private final static String EX_NO_DETAIL = "Detail missing for leaf parameter ";

	/** Name of this {@link ParameterTree} */
	private final String name;
	/** Parent {@link ParameterTree} of this Parameter, null for root Parameter nodes */
	final ParameterTree parent;
	/** Optionally specified {@link Detail} for this Parameter - inherited from {@link #parent} if not specified */
	private Detail detail;
	/** True if this {@link ParameterTree} is mandatory in the input data; derived from {@link #detail} if present, false otherwises */
	private boolean propagatedMandatory;
	/** Optionally nested {@link ParameterTree}s that have this Parameter as their {@link #parent} */
	private final ArrayList<ParameterTree> innerParameters = new ArrayList<>();

	/** Creates a new {@link ParameterTree}, to be used by public static "create" functions */
	ParameterTree(String name, ParameterTree parent, Detail detail) {
		this.name = name;
		this.parent = parent;
		this.detail = detail;
	}

	/** @return see {@link #create(Detail)} */
	public static ParameterTreeBuilder builder() {
		return new ParameterTreeBuilder(null);
	}


	/**
	 * Starts a new ParameterTree root by creating its builder. Optionally, one can specify a Detail.  
	 * 
	 * @param detail
	 *          specifications valid for this ParameterTree and its sub-components
	 * @return a new root node builder without any name or parent but attached Detail valid for all children - if
	 *         you want no Details attached use {@link #create()} instead.
	 */
	public static ParameterTreeBuilder builder(Detail detail) {
		return new ParameterTreeBuilder(detail);
	}

	/**
	 * Adds a deep copy of the given {@link ParameterTree} as component of the Parameter add() was applied to. The supplied Parameter
	 * can be reused elsewhere without interference. Note that the given component Parameter needs to be named.
	 * 
	 * @param parameter
	 *          a named {@link ParameterTree}; its parent will be ignored; optional {@link Detail} will be reused
	 * @return the {@link ParameterTree} that add() was applied to
	 */
	ParameterTree add(String name, ParameterTree parameter) {
		if (name != null && name.trim().length()>0) {
			innerParameters.add(parameter.deepCopy(name, this));
		} else {
			throw new RuntimeException(EX_NO_NAME + parameter);
		}
		return this;
	}

	/**
	 * Returns a deep copy of the {@link ParameterTree} it was called upon, linking it to the given Parameter as its parent.
	 * 
	 * @param parent
	 *          the {@link #parent} to be set to the newly returned copy
	 * @return deep copy of this {@link ParameterTree}
	 */
	private ParameterTree deepCopy(String name, ParameterTree parent) {
		String newName = (name == null) ? this.name : name;
		ParameterTree copy = new ParameterTree(newName, parent, detail);
		for (ParameterTree parameter : innerParameters) {
			ParameterTree subParamCopy = parameter.deepCopy(null, copy);
			copy.innerParameters.add(subParamCopy);
		}
		return copy;
	}

	/**
	 * Creates a new {@link ParameterTree} with the given name and {@link Detail} and adds it as component of the Parameter add() was
	 * applied to. Use this function to descend to the newly created component and add further sub-components as needed. In order to
	 * stay on the same hierarchy level and add multiple Parameters to the same parent, use {@link #add(String)} instead.
	 * 
	 * @param name
	 *          of the new {@link ParameterTree} component
	 * @param detail
	 *          specifications for the newly created {@link ParameterTree} (and its components, if any)
	 * @return the newly created {@link ParameterTree} component
	 */
	ParameterTree addLower(String name, Detail detail) {
		ParameterTree newParameter = new ParameterTree(name, this, detail);
		innerParameters.add(newParameter);
		return newParameter;
	}

	/**
	 * Returns the immediate parent {@link ParameterTree} of the Parameter that up() was applied to.
	 * 
	 * @return direct {@link #parent} of the Parameter that up() was applied to
	 */
	ParameterTree up() {
		if (parent != null) {
			return parent;
		} else {
			throw new RuntimeException(EX_NO_PARENT + this);
		}
	}

	/** @return the highest {@link #parent} (i.e. root Parameter) in the hierarchy of the Parameter that root() was applied to. */
	ParameterTree root() {
		if (parent != null) {
			return parent.root();
		} else {
			return this;
		}
	}

	/**
	 * Reads input data from the given {@link DataProvider}, checks them for completeness and stores them into a
	 * {@link ParameterData} for easy access. Throws a {@link RuntimeException} in case a Parameter is {@link #propagatedMandatory}
	 * but not present in the given DataHandler.
	 * 
	 * @param dataProvider
	 *          a {@link DataProvider} with content with matching tree structure to this {@link ParameterTree}
	 * @return {@link ParameterData} filled with the data of the given DataHandler
	 * 
	 */
	public ParameterData join(DataProvider dataProvider) {
		return new ParameterData(root(), dataProvider);
	}

	/**
	 * Propagates {@link Detail}s down the parameter tree: child inherits parent's detail if the child has no detail on its own.
	 * Throws RuntimeException if any leaf node has no detail despite propagation.
	 * 
	 * @param parameter
	 *          node to be propagated from
	 */
	void propagateDetails(ParameterTree parameter) {
		for (ParameterTree innerParameter : parameter.innerParameters) {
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
	boolean isLeafNode() {
		return innerParameters.size() == 0;
	}

	/**
	 * Sets {@link #propagatedMandatory} for the given {@link ParameterTree} and all children: True if any inner parameter is mandatory.
	 * Throws a {@link RuntimeException} in case a nested Parameter is {@link #propagatedMandatory} but has no matching NestedField.
	 * 
	 * @param parameter
	 *          node for which the value mandatory is set (and its children).
	 * @return True if any inner parameter is mandatory.
	 */
	boolean propagateMandatory(ParameterTree parameter) {
		boolean mandatory = parameter.detail == null ? false : parameter.detail.isMandatory();
		for (ParameterTree innerParameter : parameter.innerParameters) {
			mandatory = mandatory || propagateMandatory(innerParameter);
		}
		parameter.propagatedMandatory = mandatory;
		return mandatory;
	}

	/** @return {@link #name} */
	String getName() {
		return name;
	}

	/** @return {@link #detail} */
	Detail getDetail() {
		return detail;
	}

	/** @return {@link #innerParameters} */
	ArrayList<ParameterTree> getInnerParameters() {
		return innerParameters;
	}

	/** @return {@link #propagatedMandatory} */
	boolean isPropagatedMandatory() {
		return propagatedMandatory;
	}

	@Override
	public String toString() {
		return name;
	}
}