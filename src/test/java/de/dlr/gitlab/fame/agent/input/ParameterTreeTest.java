package de.dlr.gitlab.fame.agent.input;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import de.dlr.gitlab.fame.agent.input.Detail.DataType;
import de.dlr.gitlab.fame.agent.input.ParameterData.MissingDataException;
import de.dlr.gitlab.fame.data.TimeSeries;
import de.dlr.gitlab.fame.protobuf.Field.NestedField;

/** Tests of ParameterTree
 * 
 * I flow two test strategies (1) contract oriented and (2) usage oriented. For this class, when nothing specified it is usage oriented.
 * 
 * @author A. Achraf El Ghazi and Christoph Schimeczek */
public class ParameterTreeTest {
	
	private DataProvider dataProvider;

	@Before
	public void setup() {
		this.dataProvider = mock(DataProvider.class);
	}
	
	
	@Test
	public void testBuilderWithDetailCorrect() {
		for (DataType t : DataType.values()) {

			if (t != DataType.ENUM) {
				Detail detail = new Detail(t);
				ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder(detail);
				ParameterTree parameterTree = parameterTreeBuilder.build();

				assertEquals(parameterTree.getName(), null);
				assertEquals(parameterTree.getDetail(), detail);
				assertEquals(parameterTree.parent, null);
				assertTrue(parameterTree.getInnerParameters().isEmpty());
				assertTrue(parameterTree.isPropagatedMandatory());
			}
		}
	}

	@Test
	public void testBuilderWithDetailFail() {
		RuntimeException re = assertThrows(RuntimeException.class, () -> ParameterTree.builder(new Detail(DataType.ENUM)).build());
		assertEquals(Detail.EX_ENUM_FORBIDDEN, re.getMessage());
	}

	
	
	@Test 
	public void testJoinCorrect() throws MissingDataException {
		ParameterTree parameters = ParameterTree.builder().add(Detail.TIMESERIES, "SupplySeries").build();
		NestedField nestedField = mock(NestedField.class);
		when(nestedField.getFieldName()).thenReturn("SupplySeries");
		List<NestedField> nestedFields = new ArrayList<>();
		nestedFields.add(nestedField);
		when(dataProvider.getFields()).thenReturn(nestedFields);
		AttributeData<?> attributeData = mock(AttributeData.class);
		doReturn(attributeData).when(dataProvider).getValue(Detail.TIMESERIES, nestedField);
		TimeSeries dummyTimeSeries = mock(TimeSeries.class);
		doReturn(dummyTimeSeries).when(attributeData).get();
		ParameterData inputData = parameters.join(dataProvider);
		TimeSeries tsSupply = inputData.getTimeSeries("SupplySeries");

		assertEquals(dummyTimeSeries, tsSupply);
	}
}
