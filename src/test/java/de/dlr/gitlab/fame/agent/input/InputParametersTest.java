package de.dlr.gitlab.fame.agent.input;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import de.dlr.gitlab.fame.agent.input.InputParameters.InputParameter;
import de.dlr.gitlab.fame.agent.exception.FieldNotFoundException;
import de.dlr.gitlab.fame.agent.exception.MissingSeriesException;
import de.dlr.gitlab.fame.agent.exception.WrongFieldTypeException;
import de.dlr.gitlab.fame.data.TimeSeries;
import de.dlr.gitlab.fame.protobuf.Input.InputData.AgentDao;
import de.dlr.gitlab.fame.protobuf.Field.NestedField;
import de.dlr.gitlab.fame.service.LocalServices;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;

public class InputParametersTest {
	private enum InputField implements InputParameter {
		FieldA, FieldB, FieldC, FieldD, FieldE, FieldF, FieldX, MissingField
	};
	
	private enum TestEnum {Test};

	private AgentDao agentDao;
	private Map<Integer, TimeSeries> mapOfTimeSeries;
	private List<NestedField> inputFields = new ArrayList<>();
	private List<TimeSeries> mockedSeries = new ArrayList<>();
	private LocalServices mockedServices = mock(LocalServices.class);
	private InputParameters inputParameters;

	@Before
	public void setUp() throws Exception {
		this.inputFields.add(NestedField.newBuilder().setFieldName(InputField.FieldA.name()).setSeriesId(0).build());
		this.inputFields.add(NestedField.newBuilder().setFieldName(InputField.FieldB.name()).setIntValue(9).build());
		this.inputFields.add(NestedField.newBuilder().setFieldName(InputField.FieldC.name()).setStringValue(TestEnum.Test.name()).build());
		this.inputFields.add(NestedField.newBuilder().setFieldName(InputField.FieldD.name()).addDoubleValue(42.).build());
		this.inputFields.add(NestedField.newBuilder().setFieldName(InputField.FieldE.name())
		 .addDoubleValue(1.).addDoubleValue(2.).build());
		this.inputFields.add(NestedField.newBuilder().setFieldName(InputField.FieldF.name()).setStringValue("wrongEnumName").build());
		this.inputFields.add(NestedField.newBuilder().setFieldName(InputField.FieldX.name()).setSeriesId(99).build());

		this.agentDao = AgentDao.newBuilder().setClassName("NoClass").setId(0L).addAllField(inputFields).build();
		this.mapOfTimeSeries = new HashMap<Integer, TimeSeries>();
		mockedSeries.add(mock(TimeSeries.class));
		mockedSeries.add(mock(TimeSeries.class));
		mapOfTimeSeries.put(0, mockedSeries.get(0));
		mapOfTimeSeries.put(1, mockedSeries.get(1));
		this.inputParameters = new InputParameters(agentDao, mapOfTimeSeries, mockedServices);
	}
	
	@Test
	public void testConstructor() {
		@SuppressWarnings("unchecked")
		List<NestedField> fields = (List<NestedField>) AccessPrivates.getPrivateFieldOf("inputFields", inputParameters);
		assertEquals(inputFields, fields);
	}
	
	@Test
	public void testGetId() {
		assertEquals(agentDao.getId(), inputParameters.getId());
	}

	@Test
	public void testGetTimeSeries() throws FieldNotFoundException, WrongFieldTypeException, MissingSeriesException {
		TimeSeries series0 = inputParameters.getTimeSeries(InputField.FieldA);
		assertEquals(mockedSeries.get(0), series0);
	}

	@Test
	public void testGetTimeSeriesNoField() throws WrongFieldTypeException, MissingSeriesException {
		try {
			inputParameters.getTimeSeries(InputField.MissingField);
			fail("ExceptionExpected");
		} catch (FieldNotFoundException e) {
			assertEquals("Field MissingField not found in input data of agent NoClass(0)", e.getMessage());
		}
	}

	@Test
	public void testGetTimeSeriesNoSeries() throws FieldNotFoundException, MissingSeriesException {
		try {
			inputParameters.getTimeSeries(InputField.FieldB);
			fail("Exception expected");
		} catch (WrongFieldTypeException e) {
			assertEquals("FieldB contains no time series.", e.getMessage());
		}
	}
	
	@Test
	public void testGetTimeSeriesMissingSeries() throws FieldNotFoundException, WrongFieldTypeException {
		try {
			inputParameters.getTimeSeries(InputField.FieldX);
			fail("Exception expected");
		} catch (MissingSeriesException e) {
			assertEquals("Time series referenced in FieldX not found.", e.getMessage());
		}
	}

	@Test
	public void testGetFieldWithNameNoField() {
		try {
			AccessPrivates.callPrivateMethodOn("getFieldWithName", inputParameters, "MissingField");
			fail("ExceptionExpected");
		} catch (RuntimeException e) {
			assertEquals("Field MissingField not found in input data of agent NoClass(0)", e.getMessage());
		}
	}

	@Test
	public void testGetFieldWithName() {
		NestedField fieldA = (NestedField) AccessPrivates.callPrivateMethodOn("getFieldWithName", inputParameters,
				InputField.FieldA.toString());
		assertEquals(inputFields.get(0), fieldA);
	}

	@Test
	public void testGetInt() throws FieldNotFoundException, WrongFieldTypeException {
		int intValue = inputParameters.getInt(InputField.FieldB);
		assertEquals(inputFields.get(1).getIntValue(), intValue);
	}

	@Test
	public void testGetIntNoInt() throws FieldNotFoundException {
		try {
			inputParameters.getInt(InputField.FieldA);
			fail("ExceptionExpected");
		} catch (WrongFieldTypeException e) {
			assertEquals("FieldA contains invalid int -2147483648", e.getMessage());
		}
	}
	
	@Test
	public void testGetString_NoString() throws FieldNotFoundException {
		try {
			inputParameters.getString(InputField.FieldA);
			fail("ExceptionExpected");
		} catch (WrongFieldTypeException e) {
			assertEquals("FieldA contains invalid String: ENTRY_MISSING", e.getMessage());
		}
	}
	
	@Test
	public void testGetString_NoField() throws WrongFieldTypeException {
		try {
			inputParameters.getString(InputField.MissingField);
			fail("ExceptionExpected");
		} catch (FieldNotFoundException e) {
			assertEquals("Field MissingField not found in input data of agent NoClass(0)", e.getMessage());
		}
	}
	
	@Test
	public void testGetString_Working() throws FieldNotFoundException, WrongFieldTypeException {
		String result = inputParameters.getString(InputField.FieldC);
		assertEquals(TestEnum.Test.name(), result);
	}

	@Test
	public void testGetEnum() throws FieldNotFoundException, WrongFieldTypeException {
		TestEnum en = inputParameters.getEnum(InputField.FieldC, TestEnum.class);
		assertEquals(TestEnum.Test, en);
	}

	@Test
	public void testGetEnumNoString() throws FieldNotFoundException {
		try {
			inputParameters.getEnum(InputField.FieldA, TestEnum.class);
			fail("ExceptionExpected");
		} catch (WrongFieldTypeException e) {
			assertEquals("FieldA contains invalid String: ENTRY_MISSING", e.getMessage());
		}
	}

	@Test
	public void testGetEnumWrongName() throws FieldNotFoundException, WrongFieldTypeException {
		try {
			inputParameters.getEnum(InputField.FieldF, TestEnum.class);
			fail("ExceptionExpected");
		} catch (RuntimeException e) {
			assertEquals("String \"wrongEnumName\" is no element in de.dlr.gitlab.fame.agent.input.InputParametersTest$TestEnum", e.getMessage());
		}		
	}

	@Test
	public void testGetDouble() throws FieldNotFoundException, WrongFieldTypeException {
		double doubleValue = inputParameters.getDouble(InputField.FieldD);
		assertEquals(inputFields.get(3).getDoubleValue(0), doubleValue, 1e-13);
	}
	
	@Test
	public void testGetDoubleNoDouble() throws FieldNotFoundException {
		try {
			inputParameters.getDouble(InputField.FieldC);
			fail("ExceptionExpected");
		} catch (WrongFieldTypeException e) {
			assertEquals("FieldC contains not exactly one double value", e.getMessage());
		}
	}
	
	@Test
	public void testGetDoubleToManyDoubles() throws FieldNotFoundException {
		try {
			inputParameters.getDouble(InputField.FieldE);
			fail("ExceptionExpected");
		} catch (WrongFieldTypeException e) {
			assertEquals("FieldE contains not exactly one double value", e.getMessage());
		}		
	}
	
	@Test
	public void testGetDoubleList() throws FieldNotFoundException, WrongFieldTypeException {
		List<Double> doubleValues = inputParameters.getDoubleList(InputField.FieldE);
		for (int i = 0; i < doubleValues.size(); i++) {
			assertEquals(inputFields.get(4).getDoubleValueList().get(i), doubleValues.get(i), 1e-13);
		}
	}
	
	@Test
	public void testGetDoubleListSingleDouble() throws FieldNotFoundException, WrongFieldTypeException {
		List<Double> doubleValues = inputParameters.getDoubleList(InputField.FieldD);
		assertEquals(1, doubleValues.size());
		assertEquals(inputFields.get(3).getDoubleValue(0), doubleValues.get(0), 1e-13);
	}
	
	@Test
	public void testGetDoubleListNoDouble() throws FieldNotFoundException {
		try {
			inputParameters.getDoubleList(InputField.FieldA);
			fail("ExceptionExpected");
		} catch (WrongFieldTypeException e) {
			assertEquals("FieldA contains no double values", e.getMessage());
		}
	}
}