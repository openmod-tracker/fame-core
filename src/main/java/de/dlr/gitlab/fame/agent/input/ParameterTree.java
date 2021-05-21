package de.dlr.gitlab.fame.agent.input;

import java.util.ArrayList;
import de.dlr.gitlab.fame.agent.Agent;

/** Input parameters for {@link Agent}s; Use builder()-functions to set up a new {@link ParameterTreeBuilder} which creates a new
 * ParameterTree in turn. ParameterTrees are organised in a hierarchical way: Elements can contain multiple inner elements, each
 * possibly with its own {@link Detail} specifications.
 *
 * @author Achraf El Ghazi, Ulrich Frey, Christoph Schimeczek */
public final class ParameterTree {
	static final String EX_NO_PARENT = "No parent exists for Element ";
	static final String EX_NO_DETAIL = "Detail missing for leaf Element ";

	/** Name of this ParameterTree element */
	private final String name;
	/** Parent ParameterTree element, null for root nodes */
	final ParameterTree parent;
	/** Optionally specified {@link Detail} for this element - inherited from {@link #parent} if not specified */
	private Detail detail;
	/** True if this ParameterTree or one of its inner elements is mandatory (derived from {@link #detail}) */
	private boolean propagatedMandatory;
	/** Optional inner ParameterTree elements that have this element as their {@link #parent} */
	private final ArrayList<ParameterTree> innerParameters = new ArrayList<>();

	/** Creates a new {@link ParameterTree} */
	ParameterTree(String name, ParameterTree parent, Detail detail) {
		this.name = name;
		this.parent = parent;
		this.detail = detail;
	}

	/** Gets a new ParameterTree root group builder. To specify a default Detail for all inner elements use {@link #builder(Detail)}
	 * 
	 * @return a new root group builder without any name or parent */
	public static ParameterTreeBuilder builder() {
		return new ParameterTreeBuilder(null);
	}

	/** Gets a new ParameterTree root group builder with attached default {@link Detail} valid for all inner elements. Use
	 * {@link #builder()} in case no default {@link Detail} is required.
	 * 
	 * @param detail specifications valid for this ParameterTree and all its inner elements if not specified otherwise
	 * @return a new root group builder without any name or parent but attached {@link Detail} valid for all inner elements. */
	public static ParameterTreeBuilder builder(Detail detail) {
		return new ParameterTreeBuilder(detail);
	}

	/** Gets a new ParameterTree root group builder with attached {@link DetailBuilder} which is used to create a default
	 * {@link Detail} for all inner elements. Use {@link #builder()} in case no default {@link Detail} is required.
	 * 
	 * @param detail specifications valid for this ParameterTree and all its inner elements if not specified otherwise
	 * @return a new root group builder without any name or parent but attached {@link Detail} valid for all inner elements. */
	public static ParameterTreeBuilder builder(DetailBuilder detailBuilder) {
		return new ParameterTreeBuilder(detailBuilder.build());
	}

	/** Adds a deep copy of the given {@link ParameterTree} (and its inner elements) as inner element to the ParameterTree add() was
	 * applied to. The supplied ParameterTree can be reused elsewhere without interference. The specified name will be used to
	 * address the newly added elements - any previous name will be ignored.
	 * 
	 * @param other another ParameterTree element; its parent will be ignored; optional {@link Detail} will be reused
	 * @param newName the (new) name of the given ParameterTree element, replacing its previous name (if existent) */
	void add(String newName, ParameterTree other) {
		innerParameters.add(other.deepCopy(newName, this));
	}

	/** Returns a deep copy of the {@link ParameterTree} it was called upon, linking it to the given Parameter as its parent. If a
	 * newName is provided it will be used as new name of the returned copy, otherwise the previous name is used.
	 * 
	 * @param parent the {@link #parent} to be set to the returned copy
	 * @param newName if provided: the new name to be set to the returned copy; else: the name previously defined
	 * @return deep copy of this {@link ParameterTree} */
	private ParameterTree deepCopy(String newName, ParameterTree parent) {
		String name = (newName == null) ? this.name : newName;
		ParameterTree copy = new ParameterTree(name, parent, detail);
		for (ParameterTree parameter : innerParameters) {
			ParameterTree subParamCopy = parameter.deepCopy(null, copy);
			copy.innerParameters.add(subParamCopy);
		}
		return copy;
	}

	/** Creates a new {@link ParameterTree} element with the given name and {@link Detail} and adds it as inner element to the
	 * Parameter add() was applied to. Returns the newly created component to allow adding further inner elements as needed.
	 * 
	 * @param name of the new {@link ParameterTree} component
	 * @param detail optionally - specifications for the newly created ParameterTree element
	 * @return the created ParameterTree element */
	ParameterTree addLower(String name, Detail detail) {
		ParameterTree newParameter = new ParameterTree(name, this, detail);
		innerParameters.add(newParameter);
		return newParameter;
	}

	/** @return direct {@link #parent} of the ParameterTree that up() was applied to */
	ParameterTree up() {
		if (parent != null) {
			return parent;
		} else {
			throw new RuntimeException(EX_NO_PARENT + this);
		}
	}

	/** @return the highest {@link #parent} (i.e. root element) in the hierarchy of the ParameterTree that root() was applied to. */
	ParameterTree root() {
		if (parent != null) {
			return parent.root();
		} else {
			return this;
		}
	}

	/** Reads input data from the given {@link DataProvider}, checks them for completeness and stores them into a
	 * {@link ParameterData} for easy access. Throws a {@link RuntimeException} in case a Parameter is {@link #propagatedMandatory}
	 * but not present in the given {@link DataProvider}.
	 * 
	 * @param dataProvider a {@link DataProvider} with content with matching tree structure to this {@link ParameterTree}
	 * @return {@link ParameterData} filled with the data of the given {@link DataProvider} */
	public ParameterData join(DataProvider dataProvider) {
		return Joiner.join(root(), dataProvider);
	}

	/** Propagates {@link Detail}s down the ParameterTree: inner elements inherit parents' {@link Detail} if the inner element has
	 * no detail on its own.
	 * 
	 * @param parameter node to be propagated from
	 * @throws RuntimeException if any innermost element has no {@link Detail} despite propagation */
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

	/** Sets {@link #propagatedMandatory} for the given {@link ParameterTree} and inner elements: True if any inner element is
	 * mandatory.
	 * 
	 * @param parameter node for which the value mandatory is set (and its children).
	 * @return True if any inner parameter is mandatory */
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

	/** @return true if an inner element of that name already exists */
	boolean hasInnerElement(String name) {
		for (ParameterTree innerParameter : innerParameters) {
			if (innerParameter.name.equals(name)) {
				return true;
			}
		}
		return false;
	}

	@Override
	public String toString() {
		return name;
	}
}