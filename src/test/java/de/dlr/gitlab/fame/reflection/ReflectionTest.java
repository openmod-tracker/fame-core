package de.dlr.gitlab.fame.reflection;

import static de.dlr.gitlab.fame.testUtils.ExceptionTesting.assertThrowsFatalMessage;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import de.dlr.gitlab.fame.reflection.packA.Child;
import de.dlr.gitlab.fame.reflection.packA.GrandChild;
import de.dlr.gitlab.fame.reflection.packA.GrandChild.GrandChildEnum;
import de.dlr.gitlab.fame.reflection.packA.GrandDaughter;
import de.dlr.gitlab.fame.reflection.packA.Mother;
import de.dlr.gitlab.fame.reflection.packA.Mother.MotherEnum;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;
import de.dlr.gitlab.fame.util.Reflection;
import de.dlr.gitlab.fame.util.Reflection.ReflectionType;

/**
 * Tests for {@link Reflection}
 * 
 * @author Christoph Schimeczek, Achraf El Ghazi
 */
public class ReflectionTest {
	private List<String> packagesNames = new ArrayList<>();

	@Before
	public void setup() {
		packagesNames.clear();
	}

	@Test
	public void testConstructor() {
		packagesNames.add("de.dlr.gitlab.fame.reflection.packA");
		testReflectionCreated(packagesNames, ReflectionType.AGENT, 2); // +1 FAME standard AGENT package
		testReflectionCreated(packagesNames, ReflectionType.COMMUNICATION, 2); // +1 FAME standard COMM package
		testReflectionCreated(packagesNames, ReflectionType.PORTABLE, 1); // No FAME standard PORTABLE package
	}

	/**
	 * Creates Reflection with given packageNames of given Type and tests if length of Reflection#reflectionList matches given
	 * expectedListLength
	 */
	private void testReflectionCreated(List<String> packagesNames, ReflectionType type, int expectedListLength) {
		Reflection reflection = new Reflection(type, packagesNames);
		ArrayList<?> reflectionList = (ArrayList<?>) AccessPrivates.getPrivateFieldOf("reflectionList", reflection);
		assertEquals(expectedListLength, reflectionList.size()); // including FAME standard package
	}

	@Test
	public void testConstructorEmptyPackages() {
		testReflectionCreated(packagesNames, ReflectionType.AGENT, 1); // +1 FAME standard AGENT package
	}

	@Test
	public void testConstructorNoPackages() {
		testReflectionCreated(null, ReflectionType.AGENT, 1); // +1 FAME standard AGENT package
	}

	@Test
	public void testConstructorNoPackageName() {
		packagesNames.add(null);
		testReflectionCreated(packagesNames, ReflectionType.AGENT, 1); // +1 FAME standard AGENT package
	}

	@Test
	public void testConstructorFailOnIllegalPackage() {
		packagesNames.add("IllegalPackageName");
		assertThrowsFatalMessage(Reflection.ERR_ILLEGAL_PACKAGE, () -> new Reflection(ReflectionType.AGENT, packagesNames));
	}

	@Test
	public void testFindAllChildsOfByName() {
		packagesNames.add("de.dlr.gitlab.fame.reflection.packA");
		Reflection reflection = new Reflection(ReflectionType.AGENT, packagesNames);
		HashMap<String, Class<? extends Mother>> childrenByName = reflection.findAllChildsOfByName(Mother.class);
		assertTrue(childrenByName.containsKey("Child"));
		Class<?> classOfChild = childrenByName.get("Child");
		assertEquals(Child.class, classOfChild);
	}

	@Test
	public void testFindAllInstantiableChildClassesOf() {
		packagesNames.add("de.dlr.gitlab.fame.reflection.packA");
		Reflection reflection = new Reflection(ReflectionType.AGENT, packagesNames);
		ArrayList<Class<?>> classes = reflection.findAllInstantiableChildClassesOf(Mother.class);
		assertTrue(classes.contains(GrandChild.class));
		assertFalse(classes.contains(Child.class));
	}

	@Test
	public void testMapAnnotatedEnumsToEnclosingClass() {
		packagesNames.add("de.dlr.gitlab.fame.reflection.packA");
		Reflection reflection = new Reflection(ReflectionType.AGENT, packagesNames);
		@SuppressWarnings("unchecked")
		HashMap<Class<?>, ArrayList<Enum<?>>> enumMap = (HashMap<Class<?>, ArrayList<Enum<?>>>) AccessPrivates
				.callPrivateMethodOn("mapAnnotatedEnumsToEnclosingClass", reflection, Dummy.class);
		assertTrue(enumMap.containsKey(Mother.class));
		assertTrue(enumMap.containsKey(GrandChild.class));
		ArrayList<Enum<?>> enums = enumMap.get(Mother.class);
		for (Enum<?> e : MotherEnum.values()) {
			assertTrue(enums.contains(e));
		}
	}

	@Test
	public void testMapAnnotatedEnumsToEnclosingClassFail() {
		packagesNames.add("de.dlr.gitlab.fame.reflection.doubleAnnotation");
		Reflection reflection = new Reflection(ReflectionType.AGENT, packagesNames);
		try {
			AccessPrivates.callPrivateMethodOn("mapAnnotatedEnumsToEnclosingClass", reflection, Dummy.class);
			fail("Exception expected.");
		} catch (RuntimeException e) {
			assertEquals("Multiple annotations with @Dummy in class DummyClass", e.getMessage());
		}
	}

	@Test
	public void testFindEnumHierarchyAnnotatedWithMissingAnnotationInChildClass() {
		packagesNames.add("de.dlr.gitlab.fame.reflection.packA");
		Reflection reflection = new Reflection(ReflectionType.AGENT, packagesNames);
		HashMap<Class<? extends Mother>, ArrayList<Enum<?>>> result = reflection
				.findEnumHierarchyAnnotatedWithForSubtypes(Dummy.class, Mother.class);
		assertTrue(result.containsKey(GrandDaughter.class));
		ArrayList<Enum<?>> enums = result.get(GrandDaughter.class);
		assertTrue(enums.contains(MotherEnum.MotherA));
		assertTrue(result.containsKey(GrandChild.class));
		enums = result.get(GrandChild.class);
		assertTrue(enums.contains(MotherEnum.MotherA));
		assertTrue(enums.contains(GrandChildEnum.GrandChildA));
	}

	@Test
	public void testFindEnumHierarchyAnnotatedWithDoubleDeclaration() {
		packagesNames.add("de.dlr.gitlab.fame.reflection.packA");
		packagesNames.add("de.dlr.gitlab.fame.reflection.doubleEnum");
		Reflection reflection = new Reflection(ReflectionType.AGENT, packagesNames);
		try {
			reflection.findEnumHierarchyAnnotatedWithForSubtypes(Dummy.class, Mother.class);
			fail("Exception expected.");
		} catch (RuntimeException e) {
			assertEquals("Two enum-entries MotherA in class or subtypes of Mother", e.getMessage());
		}
	}

	@Test
	public void testGetEnclosingClassNotInnerClass() {
		packagesNames.add("de.dlr.gitlab.fame.reflection.packA");
		Reflection reflection = new Reflection(ReflectionType.AGENT, packagesNames);
		try {
			AccessPrivates.callPrivateMethodOn("getEnclosingClass", reflection, Mother.class, "ANNOTATION");
			fail("Exception expected!");
		} catch (RuntimeException e) {
			assertEquals("Type Mother annotated with @ANNOTATION is not an enum!", e.getMessage());
		}
	}

	@Test
	public void testGetEnclosingClassNotEnum() {
		packagesNames.add("de.dlr.gitlab.fame.reflection.packA");
		Reflection reflection = new Reflection(ReflectionType.AGENT, packagesNames);
		try {
			AccessPrivates.callPrivateMethodOn("getEnclosingClass", reflection, Mother.InnerClass.class, "ANNOTATION");
			fail("Exception expected!");
		} catch (RuntimeException e) {
			assertEquals("Type InnerClass annotated with @ANNOTATION is not an enum!", e.getMessage());
		}
	}
}