package de.dlr.gitlab.fame.agent.input;

/** Builds a {@link TreeElement}
 *
 * @author Christoph Schimeczek */
public abstract class ElementBuilder extends ElementOrBuilder {
	@Override
	protected TreeElement get() {
		return build();
	}

	/** @return {@link TreeElement} built from this builder */
	protected abstract TreeElement build();
}
