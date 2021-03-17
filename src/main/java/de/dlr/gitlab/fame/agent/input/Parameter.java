package de.dlr.gitlab.fame.agent.input;

import java.util.ArrayList;

public final class Parameter {
	private final static String EX_NO_PARENT = "No parent exists for Parameter ";

	private final String name;
	private Parameter parent;
	private Detail detail;
	private final ArrayList<Parameter> innerParameters = new ArrayList<>();

	private Parameter(String name, Parameter parent, Detail detail) {
		this.name = name;
		this.parent = parent;
		this.detail = detail;
	}

	public static Parameter create() {
		return new Parameter(null, null, null);
	}

	public static Parameter create(String name) {
		return new Parameter(name, null, null);
	}

	public static Parameter create(Detail detail) {
		return new Parameter(null, null, detail);
	}

	public static Parameter create(String name, Detail detail) {
		return new Parameter(name, null, detail);
	}

	public Parameter add(String name) {
		innerParameters.add(new Parameter(name, this, null));
		return this;
	}

	public Parameter add(String name, Detail detail) {
		innerParameters.add(new Parameter(name, this, detail));
		return this;
	}

	public Parameter add(Parameter parameter) {
		innerParameters.add(parameter.deepCopy(this));
		return this;
	}

	/** @return deep copy of this {@link Parameter}, excluding */
	private Parameter deepCopy(Parameter parent) {
		Parameter copy = new Parameter(name, parent, detail);
		for (Parameter parameter : innerParameters) {
			Parameter subParamCopy = parameter.deepCopy(copy);
			copy.innerParameters.add(subParamCopy);
		}
		return copy;
	}

	public Parameter addLower(String name) {
		Parameter newParameter = new Parameter(name, this, null);
		innerParameters.add(newParameter);
		return newParameter;
	}

	public Parameter addLower(String name, Detail detail) {
		Parameter newParameter = new Parameter(name, this, detail);
		innerParameters.add(newParameter);
		return newParameter;
	}

	public Parameter up() {
		if (parent != null) {
			return parent;
		} else {
			throw new RuntimeException(EX_NO_PARENT + this);
		}
	}

	public Parameter up(int level) {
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

	public Parameter root() {
		if (parent != null) {
			return parent.root();
		} else {
			return this;
		}
	}

	public String getName() {
		return name;
	}

	public Detail getDetail() {
		return detail;
	}

	public ArrayList<Parameter> getInnerParameters() {
		return innerParameters;
	}

	// @Override
	// public String toString() {
	// return name;
	// }
	//
	// public void checkIdentifiersOrFail(ArrayList<String> identifiers, int level) {
	// String myIdentifier = identifiers.get(level);
	// for (Parameter parameter : innerParameters) {
	// if (parameter.getName().matches(myIdentifier)) {
	// if (innerParameters == null && identifiers.size() > level + 1) {
	// throw new RuntimeException("Parameter '" + name + "' has no inner parameters");
	// } else if (identifiers.size() <= level + 1 && innerParameters != null) {
	// throw new RuntimeException("Parameter '" + name + "' is of type block and cannot be addressed.");
	// } else if (identifiers.size() > level + 1) {
	// parameter.checkIdentifiersOrFail(identifiers, level + 1);
	// return;
	// }
	// }
	// }
	// throw new RuntimeException("Parameter '" + name + "' has no inner parameter named '" + myIdentifier + "'");
	// }
}
