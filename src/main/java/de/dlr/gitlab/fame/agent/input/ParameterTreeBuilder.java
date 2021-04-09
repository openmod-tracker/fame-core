package de.dlr.gitlab.fame.agent.input;

public class ParameterTreeBuilder {
	final static String EX_POSITIVE_LEVEL = "Level must be greater than 0";

	private ParameterTree parameterTree;

	ParameterTreeBuilder(Detail detail) {
		parameterTree = new ParameterTree(null, null, detail);
	}

	public ParameterTree build() {
		ParameterTree root = parameterTree.root();
		parameterTree.propagateDetails(root);
		parameterTree.propagateMandatory(root);
		return root;
	}

	/** Creates new {@link ParameterTree}s with the given names and adds them as component of the Parameter add() was applied to. Use this function to
	 * add Parameters while staying on the same level of the hierarchy. In order to descend to the newly created component, use
	 * {@link #addLower(String)} instead.
	 * 
	 * @param name
	 *          of the new {@link ParameterTree} component
	 * @return the {@link ParameterTree} that add() was applied to */
	public ParameterTreeBuilder add(Detail detail, String... names) {
		for (String name : names) {
			parameterTree.addLower(name, detail);
		}
		return this;
	}

	public ParameterTreeBuilder add(String... names) {
		for (String name : names) {
			parameterTree.addLower(name, null);
		}
		return this;
	}

	public ParameterTreeBuilder addLower(Detail detail, String name) {
		parameterTree = parameterTree.addLower(name, detail);
		return this;
	}

	public ParameterTreeBuilder up() {
		parameterTree = parameterTree.up();
		return this;
	}

	/** Returns the nth {@link #parent} of the Parameter that up() was applied to, where n is the specified level.
	 * 
	 * @param level
	 *          positive integer, not exceeding the current depth in the hierarchy
	 * @return nth parent of the Parameter that up(n) was applied to */
	public ParameterTreeBuilder up(int level) {
		if (level < 1) {
			throw new RuntimeException(EX_POSITIVE_LEVEL);
		}
		if (level > 0) {
			parameterTree = parameterTree.up();
			return up(level - 1);
		} else {
			return this;
		}
	}

	public ParameterTreeBuilder add(String name, ParameterTree parameterTree) {
		this.parameterTree.add(name, parameterTree);
		return this;
	}

}
