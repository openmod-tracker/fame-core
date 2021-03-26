package de.dlr.gitlab.fame.agent.input;

public class AttributeData<T> {
	private final T value;

	public AttributeData(T value) {
		this.value = value;
	}

	public T get() {
		return value;
	}
}