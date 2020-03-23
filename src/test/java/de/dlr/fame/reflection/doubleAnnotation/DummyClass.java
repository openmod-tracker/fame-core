package de.dlr.fame.reflection.doubleAnnotation;

import de.dlr.fame.reflection.Dummy;

public class DummyClass {
	@Dummy
	public enum FirstEnum {A, B, C}
	@Dummy
	public enum SecondEnum {X, Y, Z}
}