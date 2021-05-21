package de.dlr.gitlab.fame.agent.input;

/** Supports in creating a {@link ParameterTree}
 *
 * @author Achraf El Ghazi, Christoph Schimeczek */
public class ParameterTreeBuilder {
	static final String EX_POSITIVE_LEVEL = "Level must be greater than 0";
	static final String EX_NO_NAME = "No name specified for component Element ";
	static final String EX_DOUBLE_USE = "Name cannot be used twice within the same Element: ";

	private ParameterTree parameterTree;

	/** Creates a {@link ParameterTreeBuilder} - to be used by ParameterTree only */
	ParameterTreeBuilder(Detail detail) {
		parameterTree = new ParameterTree(null, null, detail);
	}

	/** Returns a new {@link ParameterTree} built based upon the previously added elements
	 * 
	 * @return new {@link ParameterTree} */
	public ParameterTree build() {
		ParameterTree root = parameterTree.root();
		parameterTree.propagateDetails(root);
		parameterTree.propagateMandatory(root);
		return root;
	}

	/** Adds multiple new Parameters with the same {@link Detail} to the current {@link ParameterTree} group. Can be called multiple
	 * times to add multiple Parameters with different {@link Detail}s to the same ParameterTree group. To create a new
	 * ParameterTree group use {@link #addLower(Detail, String)} instead.
	 * 
	 * @param names one or multiple names of the {@link ParameterTree} elements to add
	 * @param detail {@link Detail} to be applied to all newly created elements
	 * @return the {@link ParameterTreeBuilder} that add() was applied to, referencing the same element as before */
	public ParameterTreeBuilder add(Detail detail, String... names) {
		for (String name : names) {
			parameterTree.addLower(sanitise(name), detail);
		}
		return this;
	}

	/** Adds multiple new Parameters with the same {@link Detail} to the current {@link ParameterTree} group. Can be called multiple
	 * times to add multiple Parameters with different {@link Detail}s to the same ParameterTree group. To create a new
	 * ParameterTree group use {@link #addLower(Detail, String)} instead.
	 * 
	 * @param names one or multiple names of the {@link ParameterTree} elements to add
	 * @param detailBuilder {@link DetailBuilder} to be applied to all newly created elements
	 * @return the {@link ParameterTreeBuilder} that add() was applied to, referencing the same element as before */
	public ParameterTreeBuilder add(DetailBuilder detailBuilder, String... names) {
		for (String name : names) {
			parameterTree.addLower(sanitise(name), detailBuilder.build());
		}
		return this;
	}

	/** returns trimmed name of throws RuntimeException if given name cannot be used here */
	private String sanitise(String name) {
		if (name == null || name.trim().length() == 0) {
			throw new RuntimeException(EX_NO_NAME);
		}
		name = name.trim();
		if (parameterTree.hasInnerElement(name)) {
			throw new RuntimeException(EX_DOUBLE_USE + name);
		}
		return name;
	}

	/** Adds multiple new Parameters to the current {@link ParameterTree} group. The {@link Detail} is inherited from the current
	 * group or its parent elements. Note: if no parent elements has any Detail specified the {@link #build()} will fail. To create
	 * a new ParameterTree group use {@link #addLower(String)} instead.
	 * 
	 * @param names one or multiple names of the {@link ParameterTree} elements to add
	 * @return the {@link ParameterTreeBuilder} that add() was applied to, referencing the same element as before */
	public ParameterTreeBuilder add(String... names) {
		for (String name : names) {
			parameterTree.addLower(sanitise(name), null);
		}
		return this;
	}

	/** Creates a new ParameterTree group with the given name that may contain inner elements. The specified {@link Detail} applies
	 * to all inner elements (if no other specifications apply to those elements). Use {@link #addLower(String)} to create a group
	 * without {@link Detail}s. Subsequent calls of any "add"-function will add {@link ParameterTree} elements inside the new group.
	 * 
	 * @param detail default for all inner elements if not further specified by the elements
	 * @param name of the ParameterTree group to be created
	 * @return the {@link ParameterTreeBuilder} that add() was applied to, referencing the newly created group */
	public ParameterTreeBuilder addLower(Detail detail, String name) {
		parameterTree = parameterTree.addLower(sanitise(name), detail);
		return this;
	}

	/** Creates a new ParameterTree group with the given name that may contain inner elements. The specified {@link Detail} applies
	 * to all inner elements (if no other specifications apply to those elements). Use {@link #addLower(String)} to create a group
	 * without {@link Detail}s. Subsequent calls of any "add"-function will add {@link ParameterTree} elements inside the new group.
	 * 
	 * @param detailBuilder default for all inner elements if not further specified by the elements
	 * @param name of the ParameterTree group to be created
	 * @return the {@link ParameterTreeBuilder} that add() was applied to, referencing the newly created group */
	public ParameterTreeBuilder addLower(DetailBuilder detailBuilder, String name) {
		parameterTree = parameterTree.addLower(sanitise(name), detailBuilder.build());
		return this;
	}

	/** Creates a new ParameterTree group with the given name that may contain inner elements. No default {@link Detail} is used,
	 * thus all inner ParameterTree elements must specify {@link Detail}s on their own. Use {@link #addLower(Detail, String)} to
	 * specify a default Detail for all inner elements. Subsequent calls of any "add"-function will add {@link ParameterTree}
	 * elements inside the new group.
	 * 
	 * @param name of the ParameterTree group to be created
	 * @return the {@link ParameterTreeBuilder} that add() was applied to, referencing the newly created group */
	public ParameterTreeBuilder addLower(String name) {
		parameterTree = parameterTree.addLower(sanitise(name), null);
		return this;
	}

	/** Navigates to the parent {@link ParameterTree} group enclosing the current {@link ParameterTree} group. Note: If the current
	 * group is the root {@link ParameterTree} element, this operation will fail. Use this after all inner {@link ParameterTree}
	 * elements of the current group have been defined to leave this group and return to its parent group.
	 * 
	 * @return the {@link ParameterTreeBuilder} that add() was applied to, referencing its parent group
	 * @throws RuntimeException if the current referenced group is the root {@link ParameterTree} element */
	public ParameterTreeBuilder up() {
		parameterTree = parameterTree.up();
		return this;
	}

	/** Calls {@link #up()} n times, navigating to the nth parent of the current {@link ParameterTree} group.
	 * 
	 * @param level positive integer, not exceeding the current depth in the {@link ParameterTree} hierarchy
	 * @return the {@link ParameterTreeBuilder} that add() was applied to, referencing the nth parent of the current group
	 * @throws RuntimeException if level exceeds the current depth in the {@link ParameterTree} hierarchy */
	public ParameterTreeBuilder up(int level) {
		if (level < 0) {
			throw new RuntimeException(EX_POSITIVE_LEVEL);
		}
		if (level > 0) {
			parameterTree = parameterTree.up();
			return up(level - 1);
		} else {
			return this;
		}
	}

	/** Creates a deep copy of the given {@link ParameterTree} group (and all its inner elements) and places this copy inside the
	 * group currently referenced by the {@link ParameterTreeBuilder} using the specified new name. The given {@link ParameterTree}
	 * can be reused elsewhere without interference.
	 * 
	 * @param newName used for the {@link ParameterTree} group to be added; Any previous name of this group will be ignored.
	 * @param other {@link ParameterTree} group to be added as inner elements to the group currently references by this
	 *          {@link ParameterTreeBuilder}; if "other" is an inner element of another ParameterTree (i.e. it has a parent
	 *          element), the parent elements are ignored.
	 * @return the {@link ParameterTreeBuilder} that add() was applied to, referencing the same element as before
	 * @throws RuntimeException if newName is null or empty */
	public ParameterTreeBuilder add(ParameterTree other, String newName) {
		parameterTree.add(sanitise(newName), other);
		return this;
	}
}
