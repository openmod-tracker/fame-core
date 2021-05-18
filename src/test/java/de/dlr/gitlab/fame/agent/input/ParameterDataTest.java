package de.dlr.gitlab.fame.agent.input;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import de.dlr.gitlab.fame.agent.input.Detail.DataType;
import de.dlr.gitlab.fame.agent.input.ParameterData.MissingDataException;
import de.dlr.gitlab.fame.data.TimeSeries;
import de.dlr.gitlab.fame.protobuf.Field.NestedField;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;

/**
 * Tests of ParameterTree
 * 
 * I flow two test strategies (1) contract oriented and (2) usage oriented. For this class, when nothing specified it is usage
 * oriented.
 * 
 * @author A. Achraf El Ghazi and Christoph Schimeczek
 */
public class ParameterDataTest {
	Map<String, Object> emptyData = new HashMap<>();
	List<NestedField> emptyFieldList = new ArrayList<NestedField>();
	TimeSeries ts = mock(TimeSeries.class);

//	private ParameterData parameterData;
//	private ParameterTree parameterTree;
//	private DataProvider mockDataProvider;
//	private NestedField mockNestedField;
//	private NestedField mockNestedField_2;
//	private NestedField mockNestedField_2_1;
//	private NestedField mockNestedField_2_2;
//	private NestedField mockNestedField_3;
//	private NestedField mockNestedField_4;
//	private List<NestedField> mockNestedFields;
//	Map<String, AttributeData<?>> data = new HashMap<>();
//	AttributeData<?> attribute_1_val;
//	AttributeData<?> attribute_2_1_val;
//	AttributeData<?> attribute_2_2_val;
//	AttributeData<?> attribute_3_val;
//	AttributeData<?> attribute_4_val;
//
//	enum TestEnum {
//		ATTRIBUTE_3_VAL, OTHER_VAL
//	}
//
//	@Before
//	public void setUp() {
//		parameterTree = ParameterTree.builder()
//				.add(new Detail(DataType.STRING), "Attribute_1")
//				.addLower(Detail.STRING, "Attribute_2")
//				.add(Detail.INTEGER_OPTIONAL, "Attribute_2_1")
//				.add(Detail.DOUBLE, "Attribute_2_2")
//				.up()
//				.add(new Detail(TestEnum.class), "Attribute_3")
//				.add(Detail.TIMESERIES, "Attribute_4")
//				.build();
//
//		attribute_1_val = new AttributeData<String>("attribute_1_val");
//		attribute_2_1_val = new AttributeData<Integer>(21);
//		attribute_2_2_val = new AttributeData<Double>(2.2);
//		attribute_3_val = new AttributeData<TestEnum>(TestEnum.ATTRIBUTE_3_VAL);
//		attribute_4_val = new AttributeData<TimeSeries>(ts);
//
//		mockNestedField = mock(NestedField.class);
//		setNestedField(mockNestedField, "Attribute_1", attribute_1_val);
//
//		mockNestedField_2_1 = mock(NestedField.class);
//		setNestedField(mockNestedField_2_1, "Attribute_2.Attribute_2_1", attribute_2_1_val);
//
//		mockNestedField_2_2 = mock(NestedField.class);
//		setNestedField(mockNestedField_2_2, "Attribute_2.Attribute_2_2", attribute_2_2_val);
//
//		mockNestedField_2 = mock(NestedField.class);
//		setNestedField(mockNestedField_2, "Attribute_2", Arrays.asList(mockNestedField_2_1, mockNestedField_2_2));
//
//		mockNestedField_3 = mock(NestedField.class);
//		setNestedField(mockNestedField_3, "Attribute_3", attribute_3_val);
//
//		mockNestedField_4 = mock(NestedField.class);
//		setNestedField(mockNestedField_4, "Attribute_4", attribute_4_val);
//
//		mockNestedFields = Arrays.asList(mockNestedField, mockNestedField_2, mockNestedField_2_2, mockNestedField_2_2,
//				mockNestedField_3, mockNestedField_4);
//	}
//
//	private void setNestedField(NestedField field, String name, AttributeData<?> val) {
//		setNestedField(field, name, val, null);
//	}
//
//	private void setNestedField(NestedField field, String name, List<NestedField> innerFields) {
//		setNestedField(field, name, null, innerFields);
//	}
//
//	private void setNestedField(NestedField field, String path, AttributeData<?> val, List<NestedField> innerFields) {
//		String name = path.substring(path.lastIndexOf('.') + 1);
//		when(field.getFieldName()).thenReturn(name);
//		if (innerFields == null) {
//			when(field.getFieldList()).thenReturn(emptyFieldList);
//		} else {
//			when(field.getFieldList()).thenReturn(innerFields);
//		}
//		if (val != null) {
//			data.put(path, val);
//		}
//	}
//
//	private void setDataProviderValues() {
//		when(mockDataProvider.getFields()).thenReturn(mockNestedFields);
//		doReturn(attribute_1_val).when(mockDataProvider).getValue(Detail.STRING, mockNestedField);
//		doReturn(attribute_2_1_val).when(mockDataProvider).getValue(Detail.INTEGER_OPTIONAL, mockNestedField_2_1);
//		doReturn(attribute_2_2_val).when(mockDataProvider).getValue(Detail.DOUBLE, mockNestedField_2_2);
//		doReturn(attribute_3_val).when(mockDataProvider).getValue(new Detail(TestEnum.class), mockNestedField_3);
//		doReturn(attribute_4_val).when(mockDataProvider).getValue(Detail.TIMESERIES, mockNestedField_4);
//	}
//
////	@Test
//	@SuppressWarnings("unchecked")
//	public void testGetGroupCorrect() {
//		mockDataProvider = mock(DataProvider.class);
//		setDataProviderValues();
//
//		parameterData = new ParameterData(parameterTree, mockDataProvider);
//
//		ParameterData result = parameterData.getGroup("Attribute_2");
//		assertEquals("Attribute_2.", result.parentPath);
//		assertEquals(AccessPrivates.getPrivateFieldOf("data", parameterData),
//				AccessPrivates.getPrivateFieldOf("data", result));
//		Map<String, AttributeData<?>> currentData = (Map<String, AttributeData<?>>) AccessPrivates.getPrivateFieldOf("data",
//				result);
//		for (String key : data.keySet()) {
//			assertEquals(data.get(key), currentData.get(key));
//		}
//	}
//
//	@Test
//	public void testSetDataFail() {
//		mockNestedFields = Arrays.asList(mockNestedField_2, mockNestedField_2_2, mockNestedField_2_2, mockNestedField_3,
//				mockNestedField_4);
//
//		mockDataProvider = mock(DataProvider.class);
//		setDataProviderValues();
//
//		RuntimeException e = assertThrows(RuntimeException.class, () -> new ParameterData(parameterTree, mockDataProvider));
//		assertEquals(ParameterData.EX_PARAM_MISSING + parameterTree.getInnerParameters().get(0), e.getMessage());
//	}
//
//	@Test
//	public void testGetStringCorrect() throws MissingDataException {
//
//		mockDataProvider = mock(DataProvider.class);
//		setDataProviderValues();
//
//		parameterData = new ParameterData(parameterTree, mockDataProvider);
//		String result = parameterData.getString("Attribute_1");
//		assertEquals("attribute_1_val", result);
//	}
//
//	@Test
//	public void testGetStringFail() {
//		mockNestedFields = Arrays.asList(mockNestedField, mockNestedField_2, mockNestedField_2_2, mockNestedField_2_2,
//				mockNestedField_4);
//
//		mockDataProvider = mock(DataProvider.class);
//		setDataProviderValues();
//
//		parameterData = new ParameterData(parameterTree, mockDataProvider);
//		MissingDataException e = assertThrows(MissingDataException.class, () -> parameterData.getString("Attribute_3"));
//		assertEquals(MissingDataException.EX_UNKNOWN_PARAM + parameterTree.getInnerParameters().get(2), e.getMessage());
//	}
//
//	@Test
//	public void testGetIntegerCorrect() throws MissingDataException {
//		mockDataProvider = mock(DataProvider.class);
//		setDataProviderValues();
//
//		parameterData = new ParameterData(parameterTree, mockDataProvider);
//		int result = parameterData.getInteger("Attribute_2.Attribute_2_1");
//		assertEquals(21, result);
//	}
//
//	@Test
//	public void testGetDoubleCorrect() throws MissingDataException {
//		mockDataProvider = mock(DataProvider.class);
//		setDataProviderValues();
//
//		parameterData = new ParameterData(parameterTree, mockDataProvider);
//		double result = parameterData.getDouble("Attribute_2.Attribute_2_2");
//		assertEquals(2.2, result, 0.0);
//	}
//
//	@Test
//	public void testGetEnumCorrect() throws MissingDataException {
//		mockDataProvider = mock(DataProvider.class);
//		setDataProviderValues();
//
//		parameterData = new ParameterData(parameterTree, mockDataProvider);
//		TestEnum result = parameterData.getEnum("Attribute_3", TestEnum.class);
//		assertEquals(TestEnum.ATTRIBUTE_3_VAL, result);
//	}
//
//	@Test
//	public void testGetTimeSeriesCorrect() throws MissingDataException {
//		mockDataProvider = mock(DataProvider.class);
//		setDataProviderValues();
//
//		parameterData = new ParameterData(parameterTree, mockDataProvider);
//		TimeSeries result = parameterData.getTimeSeries("Attribute_4");
//		assertEquals(ts, result);
//	}

}
