/**
 * 
 */
package de.dlr.gitlab.fame.agent.input;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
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

	@Before
	public void setUp() {
		parameterTree = ParameterTree.builder()
				.add(Detail.STRING, "String_1")
				.addLower(Detail.STRING, "String_2")
				.add(Detail.STRING, "String_2_1")
				.add(Detail.STRING, "String_2_2")
				.up()
				.add(Detail.STRING, "String_3")
				.build();
		
		AttributeData string_1_val = new AttributeData("String_1_val");
		AttributeData string_2_1_val = new AttributeData<String>("String_2_1_val");
		AttributeData string_2_2_val = new AttributeData<String>("String_2_2_val");
		AttributeData string_3_val = new AttributeData<String>("String_3_val");
		
		mockNestedField = mock(NestedField.class);
		when(mockNestedField.getFieldName()).thenReturn("String_1");
		when(mockNestedField.getFieldList()).thenReturn(new ArrayList<NestedField>());
		data.put("String_1", string_1_val);
		
		
		mockNestedField_2_1 = mock(NestedField.class);
		when(mockNestedField_2_1.getFieldName()).thenReturn("String_2_1");
		when(mockNestedField_2_1.getFieldList()).thenReturn(new ArrayList<NestedField>());
		data.put("String_2.String_2_1", string_2_1_val);

		mockNestedField_2_2 = mock(NestedField.class);
		when(mockNestedField_2_2.getFieldName()).thenReturn("String_2_2");
		when(mockNestedField_2_2.getFieldList()).thenReturn(new ArrayList<NestedField>());
		data.put("String_2.String_2_2", string_2_2_val);

		mockNestedField_2 = mock(NestedField.class);
		when(mockNestedField_2.getFieldList()).thenReturn(Arrays.asList(mockNestedField_2_1, mockNestedField_2_2));
		when(mockNestedField_2.getFieldName()).thenReturn("String_2");

		mockNestedField_3 = mock(NestedField.class);
		when(mockNestedField_3.getFieldName()).thenReturn("String_3");
		when(mockNestedField_3.getFieldList()).thenReturn(new ArrayList<NestedField>());
		data.put("String_3", string_3_val);
		
		mockNestedFields = Arrays.asList(mockNestedField, mockNestedField_2, mockNestedField_2_2, mockNestedField_2_2, mockNestedField_3);

		mockDataProvider = mock(DataProvider.class);
		when(mockDataProvider.getFields()).thenReturn(mockNestedFields);
		when(mockDataProvider.getValue(Detail.STRING, mockNestedField)).thenReturn(string_1_val);
		when(mockDataProvider.getValue(Detail.STRING, mockNestedField_2_1)).thenReturn(string_2_1_val);
		when(mockDataProvider.getValue(Detail.STRING, mockNestedField_2_2)).thenReturn(string_2_2_val);
		when(mockDataProvider.getValue(Detail.STRING, mockNestedField_3)).thenReturn(string_3_val);
		
		parameterData = new ParameterData(parameterTree, mockDataProvider);
	}

	
	@Test
	@SuppressWarnings("unchecked")
	public void testGetGroupCorrect() {
		ParameterData result = parameterData.getGroup("String_2");
		assertEquals("String_2.", result.parentPath);		
		assertEquals(AccessPrivates.getPrivateFieldOf("data", parameterData), AccessPrivates.getPrivateFieldOf("data", result));
		Map<String, AttributeData<?>> currentData = (Map<String, AttributeData<?>>) AccessPrivates.getPrivateFieldOf("data", result);
		for(String key : data.keySet()) {
			assertEquals(data.get(key), currentData.get(key));
		}
	}
}
