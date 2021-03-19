package de.dlr.gitlab.fame.agent.input.data;

public final class SingleValue<T> implements AttributeData<T> {
	private final T value;

	public SingleValue(T value) {
		this.value = value;
	}

	public T get() {
		return value;
	}
}