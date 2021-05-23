package de.dlr.gitlab.fame.agent.input;

import static de.dlr.gitlab.fame.testUtils.ExceptionTesting.assertThrowsFatalMessage;
import static de.dlr.gitlab.fame.testUtils.ExceptionTesting.assertThrowsMessage;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import de.dlr.gitlab.fame.agent.input.ParameterData.MissingDataException;
import de.dlr.gitlab.fame.data.TimeSeries;

/**
 * Tests for {@link ParameterData}
 * 
 * Since the Constructor is called only by the {@link Joiner} - it can safely be assumed that its argument are not null
 */
public class ParameterDataTest2 {
	private enum Dummy {
		A
	}
	
	private final Double dble = 4.2;
	private final String string = "LaLeLu";
	private final Integer integer = 42;
	private List<Double> doubleList = new ArrayList<>();
	@Mock
	private TimeSeries timeSeries;
	private final Enum<?> enm = Dummy.A;
	private AutoCloseable closeable;

	private ParameterData parameterData;
	private HashMap<String, Object> input;

	@Before
	public void setUp() {
		closeable = MockitoAnnotations.openMocks(this);
		input = new HashMap<>();
		parameterData = new ParameterData(input, "");
	}

	@After
	public void releaseMocks() throws Exception {
		closeable.close();
	}

	@Test
	public void testGetAvailableParametersEmpty() {
		assertTrue(parameterData.getAvailableParameters().isEmpty());
	}

	@Test
	public void testGetAvailableParametersNotEmpty() {
		String address = "An.Address";
		input.put(address, null);
		assertTrue(parameterData.getAvailableParameters().contains(address));
	}

	@Test
	public void testGetGroupFailMissing() {
		assertThrowsMessage(MissingDataException.class, ParameterData.GROUP_MISSING,
				() -> parameterData.getGroup("Missing.Group"));
	}

	@Test
	public void testGetGroupOuter() throws MissingDataException {
		input.put("Outer.Inner.Group.Item.A", null);
		ParameterData result = parameterData.getGroup("Outer");
		assertEquals("Outer.", result.parentPath);
	}

	@Test
	public void testGetGroupInner() throws MissingDataException {
		input.put("Outer.Inner.Group.Item.A", null);
		ParameterData result = parameterData.getGroup("Outer.Inner.Group");
		assertEquals("Outer.Inner.Group.", result.parentPath);
	}

	@Test
	public void testGetGroupFailIsNoGroup() {
		input.put("Outer.Group.A", null);
		assertThrowsMessage(MissingDataException.class, ParameterData.GROUP_MISSING,
				() -> parameterData.getGroup("Outer.Group.A"));
	}

	@Test
	public void testGetTimeSeriesFailMissing() {
		assertThrowsMessage(MissingDataException.class, ParameterData.EX_UNKNOWN_PARAM,
				() -> parameterData.getTimeSeries("Any.Path"));
	}

	@Test
	public void testGetStringFailMissing() {
		assertThrowsMessage(MissingDataException.class, ParameterData.EX_UNKNOWN_PARAM,
				() -> parameterData.getString("Any.Path"));
	}

	@Test
	public void testGetIntegerFailMissing() {
		assertThrowsMessage(MissingDataException.class, ParameterData.EX_UNKNOWN_PARAM,
				() -> parameterData.getInteger("Any.Path"));
	}

	@Test
	public void testGetDoubleFailMissing() {
		assertThrowsMessage(MissingDataException.class, ParameterData.EX_UNKNOWN_PARAM,
				() -> parameterData.getDouble("Any.Path"));
	}

	@Test
	public void testGetDoubleListFailMissing() {
		assertThrowsMessage(MissingDataException.class, ParameterData.EX_UNKNOWN_PARAM,
				() -> parameterData.getDoubleList("Any.Path"));
	}

	@Test
	public void testGetEnumFailMissing() {
		assertThrowsMessage(MissingDataException.class, ParameterData.EX_UNKNOWN_PARAM,
				() -> parameterData.getEnum("Any.Path", Dummy.class));
	}

	@Test
	public void testGetTimeSeries() throws MissingDataException {
		input.put("Group.A", timeSeries);
		assertEquals(timeSeries, parameterData.getTimeSeries("Group.A"));
	}

	@Test
	public void testGetDoubleList() throws MissingDataException {
		input.put("Group.A", doubleList);
		assertEquals(doubleList, parameterData.getDoubleList("Group.A"));
	}

	@Test
	public void testGetDouble() throws MissingDataException {
		input.put("Group.A", dble);
		assertEquals(4.2, parameterData.getDouble("Group.A"), 1e-14);
	}

	@Test
	public void testGetInteger() throws MissingDataException {
		input.put("Group.A", integer);
		assertEquals(42, (int) parameterData.getInteger("Group.A"));
	}

	@Test
	public void testGetString() throws MissingDataException {
		input.put("Group.A", string);
		assertEquals(string, parameterData.getString("Group.A"));
	}

	@Test
	public void testGetEnum() throws MissingDataException {
		input.put("Group.A", enm);
		assertEquals(Dummy.A, parameterData.getEnum("Group.A", Dummy.class));
	}

	@Test
	public void testGetStringWrongClass() {
		input.put("Group.A", integer);
		assertThrowsFatalMessage(ParameterData.WRONG_TYPE, () -> parameterData.getString("Group.A"));
	}

	@Test
	public void testGetTimeSeriesOrDefault_default() {
		TimeSeries value = mock(TimeSeries.class);
		assertEquals(value, parameterData.getTimeSeriesOrDefault("Missing.Item", value));
	}

	@Test
	public void testGetTimeSeriesOrDefault_defaultNull() {
		assertNull(parameterData.getTimeSeriesOrDefault("Missing.Item", null));
	}

	@Test
	public void testGetDoubleOrDefault_default() {
		Double value = 5.099;
		assertEquals(value, parameterData.getDoubleOrDefault("Missing.Item", value));
	}

	@Test
	public void testGetStringOrDefault_default() {
		String value = "ABC";
		assertEquals(value, parameterData.getStringOrDefault("Missing.Item", value));
	}

	@Test
	public void testGetIntegerOrDefault_default() {
		Integer value = 56;
		assertEquals(value, parameterData.getIntegerOrDefault("Missing.Item", value));
	}

	@Test
	public void testGetEnumOrDefault_default() {
		Dummy value = Dummy.A;
		assertEquals(value, parameterData.getEnumOrDefault("Missing.Item", Dummy.class, value));
	}

	@Test
	public void testGetDoubleListOrDefault_default() {
		List<Double> value = new ArrayList<>();
		assertEquals(value, parameterData.getDoubleListOrDefault("Missing.Item", value));
	}

	@Test
	public void testGetTimeSeriesOrDefault() throws MissingDataException {
		input.put("Group.A", timeSeries);
		assertEquals(timeSeries, parameterData.getTimeSeriesOrDefault("Group.A", null));
	}

	@Test
	public void testGetDoubleListOrDefault() throws MissingDataException {
		input.put("Group.A", doubleList);
		assertEquals(doubleList, parameterData.getDoubleListOrDefault("Group.A", null));
	}

	@Test
	public void testGetDoubleOrDefault() throws MissingDataException {
		input.put("Group.A", dble);
		assertEquals(4.2, parameterData.getDoubleOrDefault("Group.A", null), 1e-14);
	}

	@Test
	public void testGetIntegerOrDefault() throws MissingDataException {
		input.put("Group.A", integer);
		assertEquals(42, (int) parameterData.getIntegerOrDefault("Group.A", null));
	}

	@Test
	public void testGetStringOrDefault() throws MissingDataException {
		input.put("Group.A", string);
		assertEquals(string, parameterData.getStringOrDefault("Group.A", null));
	}

	@Test
	public void testGetEnumOrDefault() throws MissingDataException {
		input.put("Group.A", enm);
		assertEquals(Dummy.A, parameterData.getEnumOrDefault("Group.A", Dummy.class, null));
	}
}
