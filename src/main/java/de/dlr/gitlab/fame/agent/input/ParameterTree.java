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
	private final static String EX_POSITIVE_LEVEL = "Level must be greater than 0";
	private final static String EX_NO_DETAIL = "Detail missing for leaf parameter ";

	/** Name of this {@link ParameterTree} */
	private final String name;
	/** Parent {@link ParameterTree} of this Parameter, null for root Parameter nodes */
	private ParameterTree parent;
	/** Optionally specified {@link Detail} for this Parameter - inherited from {@link #parent} if not specified */
	private Detail detail;
	/** True if this {@link ParameterTree} is mandatory in the input data; derived from {@link #detail} if present, false otherwises */
	private boolean propagatedMandatory;
	/** Optionally nested {@link ParameterTree}s that have this Parameter as their {@link #parent} */
	private final ArrayList<ParameterTree> innerParameters = new ArrayList<>();

	/** Creates a new {@link ParameterTree}, to be used by public static "create" functions */
	private ParameterTree(String name, ParameterTree parent, Detail detail) {
		this.name = name;
		this.parent = parent;
		this.detail = detail;
	}

	/**
	 * Creates a new {@link ParameterTree} root - start with this to create a new <b>top-level</b> set of input Parameters for an
	 * {@link Agent}.
	 * 
	 * @return a new root node {@link ParameterTree} without any name, parent or {@link Detail} - if you want to attach Details valid
	 *         for all children, use {@link #create(Detail)} instead
	 */
	public static ParameterTree create() {
		return new ParameterTree(null, null, null);
	}

	/**
	 * Starts a new {@link ParameterTree} <b>component set</b> to be later use as subset of another Parameter - if you want to create a
	 * new top-level input Parameter for one of your {@link Agent}'s use {@link #create()} instead - if you want to additionally
	 * specify {@link Detail}s use {@link #create(String, Detail)} instead.
	 * 
	 * @param name
	 *          to be assigned to the new {@link ParameterTree} set
	 * @return a new node of {@link ParameterTree} with the given name, but without parent or {@link Detail}
	 */
	public static ParameterTree create(String name) {
		return new ParameterTree(name, null, null);
	}

	/**
	 * Creates a new {@link ParameterTree} root - start with this to create a new <b>top-level</b> set of input Parameters for an
	 * {@link Agent}.
	 * 
	 * @param detail
	 *          specifications for that {@link ParameterTree} valid for this Parameter and its sub-components
	 * @return a new root node {@link ParameterTree} without any name or parent but attached {@link Detail}s valid for all children - if
	 *         you want no Details attached use {@link #create()} instead.
	 */
	public static ParameterTree create(Detail detail) {
		return new ParameterTree(null, null, detail);
	}

	/**
	 * Starts a new {@link ParameterTree} <b>component set</b> to be later use as subset of another Parameter - if you want to create a
	 * new top-level input Parameter for one of your {@link Agent}'s use {@link #create()} instead - if you do not want to specify
	 * {@link Detail}s use {@link #create(String)} instead.
	 * 
	 * @param name
	 *          to be assigned to the new {@link ParameterTree} set
	 * @param detail
	 *          specifications for that {@link ParameterTree} valid for this Parameter and its sub-components
	 * @return a new node of {@link ParameterTree} with the given name, but without parent or {@link Detail}
	 */
	public static ParameterTree create(String name, Detail detail) {
		return new ParameterTree(name, null, detail);
	}

	/**
	 * Creates new {@link ParameterTree}s with the given names and adds them as component of the Parameter add() was applied to. Use this
	 * function to add Parameters while staying on the same level of the hierarchy. In order to descend to the newly created
	 * component, use {@link #addLower(String)} instead.
	 * 
	 * @param name
	 *          of the new {@link ParameterTree} component
	 * @return the {@link ParameterTree} that add() was applied to
	 */
	public ParameterTree add(String... names) {
		for (String name : names) {
			innerParameters.add(new ParameterTree(name, this, null));
		}
		return this;
	}

	/**
	 * Creates a new {@link ParameterTree} with the given name and {@link Detail} and adds it as component of the Parameter add() was
	 * applied to. Use this function to add Parameters while staying on the same level of the hierarchy. In order to descend to the
	 * newly created component, use {@link #addLower(String, Detail)} instead.
	 * 
	 * @param name
	 *          of the new {@link ParameterTree} component
	 * @param detail
	 *          specifications for the newly created {@link ParameterTree} (and its components, if any)
	 * @return the {@link ParameterTree} that add() was applied to
	 */
	public ParameterTree add(String name, Detail detail) {
		innerParameters.add(new ParameterTree(name, this, detail));
		return this;
	}

	/**
	 * Adds a deep copy of the given {@link ParameterTree} as component of the Parameter add() was applied to. The supplied Parameter
	 * can be reused elsewhere without interference. Note that the given component Parameter needs to be named.
	 * 
	 * @param parameter
	 *          a named {@link ParameterTree}; its parent will be ignored; optional {@link Detail} will be reused
	 * @return the {@link ParameterTree} that add() was applied to
	 */
	public ParameterTree add(ParameterTree parameter) {
		if (parameter.name != null) {
			innerParameters.add(parameter.deepCopy(this));
		} else {
			throw new RuntimeException(EX_NO_NAME + parameter);
		}
		return this;
	}

	/**
	 * Adds deep copies of the given {@link ParameterTree} arguments as sub parameters of the {@link ParameterTree} caller. The supplied
	 * {@link ParameterTree} arguments can be reused elsewhere without interference. Note that the supplied {@link ParameterTree} arguments
	 * need to be named.
	 * 
	 * @param parameters
	 *          named {@link ParameterTree}s; their parent will be ignored; optional {@link Detail} will be reused
	 * 
	 * @return the caller {@link ParameterTree}
	 */
	public ParameterTree add(ParameterTree... parameters) {
		for (ParameterTree parameter : parameters) {
			if (parameter.name != null) {
				innerParameters.add(parameter.deepCopy(this));
			} else {
				throw new RuntimeException(EX_NO_NAME + parameter);
			}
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
	private ParameterTree deepCopy(ParameterTree parent) {
		ParameterTree copy = new ParameterTree(name, parent, detail);
		for (ParameterTree parameter : innerParameters) {
			ParameterTree subParamCopy = parameter.deepCopy(copy);
			copy.innerParameters.add(subParamCopy);
		}
		return copy;
	}

	/**
	 * Creates a new {@link ParameterTree} with the given name and adds it as component of the Parameter add() was applied to. Use this
	 * function to descend to the newly created component and add further sub-components as needed. In order to stay on the same
	 * hierarchy level and add multiple Parameters to the same parent, use {@link #add(String)} instead.
	 * 
	 * @param name
	 *          of the new {@link ParameterTree} component
	 * @return the newly created {@link ParameterTree} component
	 */
	public ParameterTree addLower(String name) {
		ParameterTree newParameter = new ParameterTree(name, this, null);
		innerParameters.add(newParameter);
		return newParameter;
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
	public ParameterTree addLower(String name, Detail detail) {
		ParameterTree newParameter = new ParameterTree(name, this, detail);
		innerParameters.add(newParameter);
		return newParameter;
	}

	/**
	 * Returns the immediate parent {@link ParameterTree} of the Parameter that up() was applied to.
	 * 
	 * @return direct {@link #parent} of the Parameter that up() was applied to
	 */
	public ParameterTree up() {
		if (parent != null) {
			return parent;
		} else {
			throw new RuntimeException(EX_NO_PARENT + this);
		}
	}

	/**
	 * Returns the nth {@link #parent} of the Parameter that up() was applied to, where n is the specified level.
	 * 
	 * @param level
	 *          positive integer, not exceeding the current depth in the hierarchy
	 * @return nth parent of the Parameter that up(n) was applied to
	 */
	public ParameterTree up(int level) {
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
	public ParameterTree root() {
		if (parent != null) {
			return parent.root();
		} else {
			return this;
		}
	}

	/**
	 * Reads input data from the given {@link DataProvider}, checks them for completeness and stores them into a
	 * {@link ParamContainer} for easy access. Throws a {@link RuntimeException} in case a Parameter is {@link #propagatedMandatory}
	 * but not present in the given DataHandler.
	 * 
	 * @param dataProvider
	 *          a {@link DataProvider} with content with matching tree structure to this {@link ParameterTree}
	 * @return {@link ParamContainer} filled with the data of the given DataHandler
	 * 
	 */
	public ParamContainer join(DataProvider dataProvider) {
		ParameterTree root = this.root();
		propagateDetails(root);
		propagateMandatory(root);
		return new ParamContainer(root, dataProvider);
	}

	/**
	 * Propagates {@link Detail}s down the parameter tree: child inherits parent's detail if the child has no detail on its own.
	 * Throws RuntimeException if any leaf node has no detail despite propagation.
	 * 
	 * @param parameter
	 *          node to be propagated from
	 */
	private void propagateDetails(ParameterTree parameter) {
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
	private boolean propagateMandatory(ParameterTree parameter) {
		boolean mandatory = parameter.detail == null ? false : parameter.detail.isMandatory();
		for (ParameterTree innerParameter : parameter.innerParameters) {
			mandatory = mandatory || propagateMandatory(innerParameter);
		}
		parameter.propagatedMandatory = mandatory;
		return mandatory;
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
	public ArrayList<ParameterTree> getInnerParameters() {
		return innerParameters;
	}

	/** @return {@link #propagatedMandatory} */
	public boolean isPropagatedMandatory() {
		return propagatedMandatory;
	}

	@Override
	public String toString() {
		return name;
	}
}