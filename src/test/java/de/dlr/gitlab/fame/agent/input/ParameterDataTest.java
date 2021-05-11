/**
 * 
 */
package de.dlr.gitlab.fame.agent.input;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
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
import de.dlr.gitlab.fame.protobuf.Field.NestedField;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;

/** Tests of ParameterTree
 * 
 * I flow two test strategies (1) contract oriented and (2) usage oriented. For this class, when nothing specified it is usage oriented.
 * 
 * @author A. Achraf El Ghazi and Christoph Schimeczek */
public class ParameterDataTest {
	
	Map<String, AttributeData<?>> emptyData = new HashMap<>();
	
	private ParameterData parameterData;
	private ParameterTree parameterTree;
	private DataProvider mockDataProvider;
	private NestedField mockNestedField;
	private NestedField mockNestedField_2;
	private NestedField mockNestedField_2_1;
	private NestedField mockNestedField_2_2;
	private NestedField mockNestedField_3;
	private List<NestedField> mockNestedFields;
	Map<String, AttributeData<?>> data = new HashMap<>();
	AttributeData attribute_1_val;
	AttributeData attribute_2_1_val;
	AttributeData attribute_2_2_val;
	AttributeData attribute_3_val;

	@Before
	public void setUp() {
		parameterTree = ParameterTree.builder()
				.add(new Detail(DataType.STRING, true), "Attribute_1")
				.addLower(Detail.STRING, "Attribute_2")
				.add(Detail.INTEGER, "Attribute_2_1")
				.add(Detail.DOUBLE, "Attribute_2_2")
				.up()
				.add(Detail.STRING, "Attribute_3")
				.build();
		
		attribute_1_val = new AttributeData<String>("attribute_1_val");
		attribute_2_1_val = new AttributeData<Integer>(21);
		attribute_2_2_val = new AttributeData<Double>(2.2);
		attribute_3_val = new AttributeData<String>("attribute_3_val");
		
		mockNestedField = mock(NestedField.class);
		when(mockNestedField.getFieldName()).thenReturn("Attribute_1");
		when(mockNestedField.getFieldList()).thenReturn(new ArrayList<NestedField>());
		data.put("Attribute_1", attribute_1_val);
		
		
		mockNestedField_2_1 = mock(NestedField.class);
		when(mockNestedField_2_1.getFieldName()).thenReturn("Attribute_2_1");
		when(mockNestedField_2_1.getFieldList()).thenReturn(new ArrayList<NestedField>());
		data.put("Attribute_2.Attribute_2_1", attribute_2_1_val);

		mockNestedField_2_2 = mock(NestedField.class);
		when(mockNestedField_2_2.getFieldName()).thenReturn("Attribute_2_2");
		when(mockNestedField_2_2.getFieldList()).thenReturn(new ArrayList<NestedField>());
		data.put("Attribute_2.Attribute_2_2", attribute_2_2_val);

		mockNestedField_2 = mock(NestedField.class);
		when(mockNestedField_2.getFieldList()).thenReturn(Arrays.asList(mockNestedField_2_1, mockNestedField_2_2));
		when(mockNestedField_2.getFieldName()).thenReturn("Attribute_2");

		mockNestedField_3 = mock(NestedField.class);
		when(mockNestedField_3.getFieldName()).thenReturn("Attribute_3");
		when(mockNestedField_3.getFieldList()).thenReturn(new ArrayList<NestedField>());
		data.put("Attribute_3", attribute_3_val);
	}
	
	@SuppressWarnings("unchecked")
	private void setDataProviderValues() {
		when(mockDataProvider.getFields()).thenReturn(mockNestedFields);
		when(mockDataProvider.getValue(Detail.STRING, mockNestedField)).thenReturn(attribute_1_val);
		when(mockDataProvider.getValue(Detail.INTEGER, mockNestedField_2_1)).thenReturn(attribute_2_1_val);
		when(mockDataProvider.getValue(Detail.DOUBLE, mockNestedField_2_2)).thenReturn(attribute_2_2_val);
		when(mockDataProvider.getValue(Detail.STRING, mockNestedField_3)).thenReturn(attribute_3_val);
	}
	
	@Test
	@SuppressWarnings("unchecked")
	public void testGetGroupCorrect() {
		mockNestedFields = Arrays.asList(mockNestedField, mockNestedField_2, mockNestedField_2_2, mockNestedField_2_2, mockNestedField_3);

		mockDataProvider = mock(DataProvider.class);
		setDataProviderValues();
		
		parameterData = new ParameterData(parameterTree, mockDataProvider);
		
		ParameterData result = parameterData.getGroup("Attribute_2");
		assertEquals("Attribute_2.", result.parentPath);		
		assertEquals(AccessPrivates.getPrivateFieldOf("data", parameterData), AccessPrivates.getPrivateFieldOf("data", result));
		Map<String, AttributeData<?>> currentData = (Map<String, AttributeData<?>>) AccessPrivates.getPrivateFieldOf("data", result);
		for(String key : data.keySet()) {
			assertEquals(data.get(key), currentData.get(key));
		}
	}
	
	@Test
	public void testSetDataFail() {
		mockNestedFields = Arrays.asList(mockNestedField_2, mockNestedField_2_2, mockNestedField_2_2, mockNestedField_3);

		mockDataProvider = mock(DataProvider.class);
		setDataProviderValues();
		
		RuntimeException e = assertThrows(RuntimeException.class, () -> new ParameterData(parameterTree, mockDataProvider));
		assertEquals(ParameterData.EX_PARAM_MISSING + parameterTree.getInnerParameters().get(0), e.getMessage());
	}
	
	@Test
	public void testGetStringCorrect() throws MissingDataException {
		mockNestedFields = Arrays.asList(mockNestedField, mockNestedField_2, mockNestedField_2_2, mockNestedField_2_2, mockNestedField_3);
		
		mockDataProvider = mock(DataProvider.class);
		setDataProviderValues();
		
		parameterData = new ParameterData(parameterTree, mockDataProvider);
		String result = parameterData.getString("Attribute_3");
		assertEquals("attribute_3_val", result);
	}

	@Test
	public void testGetStringFail() {
		mockNestedFields = Arrays.asList(mockNestedField, mockNestedField_2, mockNestedField_2_2, mockNestedField_2_2);
		
		mockDataProvider = mock(DataProvider.class);
		setDataProviderValues();
		
		parameterData = new ParameterData(parameterTree, mockDataProvider);
		MissingDataException e = assertThrows(MissingDataException.class, () -> parameterData.getString("Attribute_3"));
		assertEquals(MissingDataException.EX_UNKNOWN_PARAM + parameterTree.getInnerParameters().get(2), e.getMessage());
	}
	
	@Test
	public void testGetIntegerCorrect() throws MissingDataException {
		mockNestedFields = Arrays.asList(mockNestedField, mockNestedField_2, mockNestedField_2_2, mockNestedField_2_2, mockNestedField_3);
		
		mockDataProvider = mock(DataProvider.class);
		setDataProviderValues();
		
		parameterData = new ParameterData(parameterTree, mockDataProvider);
		int result = parameterData.getInteger("Attribute_2.Attribute_2_1");
		assertEquals(21, result);
	}
	
	@Test
	public void testGetDoubleCorrect() throws MissingDataException {
		mockNestedFields = Arrays.asList(mockNestedField, mockNestedField_2, mockNestedField_2_2, mockNestedField_2_2, mockNestedField_3);
		
		mockDataProvider = mock(DataProvider.class);
		setDataProviderValues();
		
		parameterData = new ParameterData(parameterTree, mockDataProvider);
		double result = parameterData.getDouble("Attribute_2.Attribute_2_2");
		assertEquals(2.2, result, 0.0);
	}
	
}
