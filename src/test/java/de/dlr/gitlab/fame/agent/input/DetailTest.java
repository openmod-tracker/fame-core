package de.dlr.gitlab.fame.agent.input;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import org.junit.Test;
import de.dlr.gitlab.fame.agent.input.Detail.DataType;

public class DetailTest {

	@Test
	public void testDetailCorrectObjCreation() {
		for (DataType t : DataType.values()) {
			if (t != DataType.ENUM) {
				Detail detail = new Detail(t);
				assertEquals(t, detail.getDataType());
				assertTrue(detail.isMandatory());
			}
		}
	}

	@Test
	public void testDetailFailObjCreation() {
		RuntimeException re = assertThrows(RuntimeException.class, () -> new Detail(DataType.ENUM));
		assertEquals(Detail.EX_ENUM_FORBIDDEN, re.getMessage());
	}

	@Test
	public void testDetailFailObjCreationWithMandatory() {
		RuntimeException re = assertThrows(RuntimeException.class, () -> new Detail(DataType.ENUM, false));
		assertEquals(Detail.EX_ENUM_FORBIDDEN, re.getMessage());
	}

	@Test
	public void testDetailCorrectObjCreationWithMandatory() {
		for (DataType t : DataType.values()) {
			if (t != DataType.ENUM) {
				Detail detail = new Detail(t, false);
				assertEquals(t, detail.getDataType());
				assertFalse(detail.isMandatory());
			}
		}
	}

	enum TestEnum {
		A, B
	}

	@Test
	public void testDetailEnum() {
		Detail detail = new Detail(TestEnum.class);
		for (TestEnum t : TestEnum.values()) {
			assertEquals(t, detail.getEnumFromString(t.name()));
		}
		assertTrue(detail.isMandatory());
	}

	@Test
	public void testDetailEnumWithMandatory() {
		Detail detail = new Detail(TestEnum.class, false);
		for (TestEnum t : TestEnum.values()) {
			assertEquals(t, detail.getEnumFromString(t.name()));
		}
		assertFalse(detail.isMandatory());
	}

	@Test
	public void testDetailEnumWrong() {
		Detail detail = new Detail(TestEnum.class);
		IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> detail.getEnumFromString("c"));
		assertEquals(Detail.EX_ENUM_WRONG_VALUE, e.getMessage());
	}
	
	@SuppressWarnings({"rawtypes", "unchecked"})
	@Test
	public void testCreateDetailWithNull() {
		assertThrows(IllegalArgumentException.class, () -> new Detail((DataType) null));
		assertThrows(IllegalArgumentException.class, () -> new Detail((Class<? extends Enum>) null));
		assertThrows(IllegalArgumentException.class, () -> new Detail((DataType) null, false));
		assertThrows(IllegalArgumentException.class, () -> new Detail((Class<? extends Enum>) null, false));
	}
}
