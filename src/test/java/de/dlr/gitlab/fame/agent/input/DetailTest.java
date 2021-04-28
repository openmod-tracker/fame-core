package de.dlr.gitlab.fame.agent.input;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import org.junit.Test;
import de.dlr.gitlab.fame.agent.input.Detail.DataType;

/** Tests of Detail
 * 
 * @author A. Achraf El Ghazi and Christoph Schimeczek */
public class DetailTest {

	@Test
	public void testDetailCorrect() {
		for (DataType t : DataType.values()) {
			if (t != DataType.ENUM) {
				Detail detail = new Detail(t);
				assertEquals(t, detail.getDataType());
				assertTrue(detail.isMandatory());
			}
		}
	}

	@Test
	public void testDetailFail() {
		RuntimeException re = assertThrows(RuntimeException.class, () -> new Detail(DataType.ENUM));
		assertEquals(Detail.EX_ENUM_FORBIDDEN, re.getMessage());
	}

	@Test
	public void testDetailWithMandatoryCorrect() {
		for (DataType t : DataType.values()) {
			if (t != DataType.ENUM) {
				Detail detail = new Detail(t, false);
				assertEquals(t, detail.getDataType());
				assertFalse(detail.isMandatory());
			}
		}
	}

	@Test
	public void testDetailWithMandatoryFail() {
		RuntimeException re = assertThrows(RuntimeException.class, () -> new Detail(DataType.ENUM, false));
		assertEquals(Detail.EX_ENUM_FORBIDDEN, re.getMessage());
	}


	enum TestEnum {
		A, B
	}
	enum OtherTestEnum {
		A, B, C
	}

	@Test
	public void testDetailWithEnumCorrect() {
		Detail detail = new Detail(TestEnum.class);
		for (TestEnum t : TestEnum.values()) {
			assertEquals(t, detail.getEnumFromString(t.name()));
		}
		assertTrue(detail.isMandatory());
	}

	@Test
	public void testDetailWithEnumAndMandatoryCorrect() {
		Detail detail = new Detail(TestEnum.class, false);
		for (TestEnum t : TestEnum.values()) {
			assertEquals(t, detail.getEnumFromString(t.name()));
		}
		assertFalse(detail.isMandatory());
	}

	@Test
	public void testGetEnumFromStringCorrect() {
		Detail detail = new Detail(TestEnum.class);
		Enum<?> e = detail.getEnumFromString("A");
		assertEquals(TestEnum.A, e);
	}
	@Test
	public void testGetEnumFromStringFail() {
		Detail detail = new Detail(TestEnum.class);
		IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> detail.getEnumFromString("C"));
		assertEquals(Detail.EX_ENUM_WRONG_VALUE, e.getMessage());
	}
	
	@SuppressWarnings({"rawtypes", "unchecked"})
	@Test
	public void testDetailAllFails() {
		assertThrows(IllegalArgumentException.class, () -> new Detail((DataType) null));
		assertThrows(IllegalArgumentException.class, () -> new Detail((Class<? extends Enum>) null));
		assertThrows(IllegalArgumentException.class, () -> new Detail((DataType) null, false));
		assertThrows(IllegalArgumentException.class, () -> new Detail((Class<? extends Enum>) null, false));
	}
	
	@Test
	public void testEqualsCorrect() {
		Detail detail11 = new Detail(DataType.DOUBLE);
		Detail detail12 = new Detail(DataType.DOUBLE);
		Detail detail13 = new Detail(DataType.DOUBLE, true);
		Detail detail14 = new Detail(DataType.DOUBLE, false);
		
		Detail detail21 = new Detail(TestEnum.class);
		Detail detail22 = new Detail(TestEnum.class);
		Detail detail23 = new Detail(OtherTestEnum.class);
		Detail detail24 = new Detail(TestEnum.class, true);
		Detail detail25 = new Detail(TestEnum.class, false);
		
		assertTrue(detail11.equals(detail11));
		assertTrue(detail11.equals(detail12));
		assertTrue(detail11.equals(detail13));
		assertFalse(detail11.equals(detail14));
		assertFalse(detail11.equals(null));
		assertFalse(detail11.equals(new Object()));
		
		assertTrue(detail21.equals(detail22));
		assertFalse(detail21.equals(detail23));
		assertTrue(detail21.equals(detail24));
		assertFalse(detail21.equals(detail25));		
	}
}
