package de.dlr.gitlab.fame.agent.input;

/** Builds a {@link TreeElement}
 *
 * @author Christoph Schimeczek */
public abstract class ElementBuilder extends ElementOrBuilder {
	static final String NAME_NEEDED = "Name must not be null or empty.";

	protected String name;
	private boolean isList = false;

	@Override
	protected TreeElement get() {
		return build();
	}

	/** @return {@link TreeElement} built from this builder */
	protected abstract TreeElement build();

	String getName() {
		return name;
	}

	public abstract ElementBuilder list();

	/** sets {@link #isList} to true */
	protected void setList() {
		isList = true;
	}

	/** sets {@link #name} to give value if not null or empty */
	protected ElementBuilder setName(String name) {
		ensureNotNullOrEmpty(name);
		this.name = name;
		return this;
	}

	/** @throws RuntimeException if given String is null or empty */
	protected void ensureNotNullOrEmpty(String name) {
		if (name == null || name.isEmpty()) {
			throw new RuntimeException(NAME_NEEDED);
		}
	}

	/** copies this Builder's Attributes (name, isList) to the given Element */
	protected void setAttributes(TreeElement element) {
		element.setName(name);
		element.setIsList(isList);
	}
}
