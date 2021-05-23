package de.dlr.gitlab.fame.agent.input;

import java.util.List;

/** One element of a parameter tree definition
 * 
 * @author Christoph Schimeczek */
public abstract class TreeElement extends ElementOrBuilder {
	static final String ADDRESS_SEPARATOR = ".";
	
	private TreeElement parent;
	private String name;
	private boolean isList;

	/** @return {@link #deepCopy()} of this TreeElement */
	@Override
	protected TreeElement get() {
		return deepCopy();
	}

	/** @return a deep copy of this TreeElement without a parent */
	abstract TreeElement deepCopy();

	/** adds this members values to the provided copy */
	protected void setAttributes(TreeElement copy) {
		copy.setName(name);
		copy.setIsList(isList);
	}

	/** @return parent element if any - or null if element {@link #isRoot()} */
	TreeElement getParent() {
		return parent;
	}

	protected void setParent(TreeElement parent) {
		this.parent = parent;
	}

	/** @return name of this element or null if {@link #isRoot()} */
	protected String getName() {
		return name;
	}

	void setName(String name) {
		this.name = name;
	}

	/** @return true if this element or its inner Elements can be repeatedly defined */
	boolean isList() {
		return isList;
	}

	void setIsList(boolean isList) {
		this.isList = isList;
	}

	/** @return root element of the parameter tree this element is part of */
	TreeElement getRoot() {
		return isRoot() ? this : parent.getRoot();
	}

	/** @return true if element has no {@link #parent} */
	boolean isRoot() {
		return parent == null;
	}

	/** @return address of this element, with all names of parent elements prepended and separated by "." */
	String getAddress() {
		if (isRoot()) {
			return "";
		} else if (parent.isRoot()) {
			return name;
		} else {
			return parent.getAddress() + ADDRESS_SEPARATOR + name;
		}
	}

	/** @return List of inner elements - or an empty List if no inner elements are present */
	abstract List<TreeElement> getInnerElements();

	/** @return true if the Element or any of its inner Parameters is mandatory */
	abstract boolean isPropagatedMandatory();
}
