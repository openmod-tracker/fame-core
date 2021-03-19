package de.dlr.gitlab.fame.agent.input.data;

import java.util.List;

public final class ValueList<T> implements AttributeData<T> {
	private final List<T> values;

	public ValueList(List<T> values) {
		this.values = values;
	}

	public List<T> get() {
		return values;
	}
}