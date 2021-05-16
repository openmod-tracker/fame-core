package de.dlr.gitlab.fame.agent.input;

import static de.dlr.gitlab.fame.testUtils.ExceptionTesting.assertThrowsFatalMessage;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;
import de.dlr.gitlab.fame.agent.input.Detail.DataType;
import de.dlr.gitlab.fame.agent.input.ParameterData.MissingDataException;
import de.dlr.gitlab.fame.data.TimeSeries;
import de.dlr.gitlab.fame.protobuf.Field.NestedField;

/**
 * Tests of ParameterTree
 * 
 * @author A. Achraf El Ghazi and Christoph Schimeczek
 */
public class ParameterTreeTest {
	private DataProvider dataProviderMock;

	@Before
	public void setup() {
		dataProviderMock = mock(DataProvider.class);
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
		assertThrowsFatalMessage(Detail.EX_ENUM_FORBIDDEN, () -> ParameterTree.builder(new Detail(DataType.ENUM)).build());
	}

	@Test
	public void testJoinCallsJoiner() {
		ParameterTree parameterTree = ParameterTree.builder().add(Detail.TIMESERIES, "SupplySeries").build();
		try (MockedStatic<Joiner> joinerMock = mockStatic(Joiner.class)) {
			parameterTree.join(dataProviderMock);
			joinerMock.verify(() -> Joiner.join(any(), eq(dataProviderMock)));
		}
	}

	@Test
	public void testJoinReturnsJoinerResult() {
		ParameterTree parameterTree = ParameterTree.builder().add(Detail.TIMESERIES, "SupplySeries").build();
		try (MockedStatic<Joiner> joinerMock = mockStatic(Joiner.class)) {
			ParameterData response = mock(ParameterData.class);
			joinerMock.when(() -> Joiner.join(any(), eq(dataProviderMock))).thenReturn(response);
			ParameterData result = parameterTree.join(dataProviderMock);
			assertEquals(response, result);
		}
	}

	@Test
	public void testJoinCorrect() throws MissingDataException {
		ParameterTree parameters = ParameterTree.builder().add(Detail.TIMESERIES, "SupplySeries").build();
		NestedField nestedField = mock(NestedField.class);
		when(nestedField.getFieldName()).thenReturn("SupplySeries");
		List<NestedField> nestedFields = new ArrayList<>();
		nestedFields.add(nestedField);
		when(dataProviderMock.getFields()).thenReturn(nestedFields);
		AttributeData<?> attributeData = mock(AttributeData.class);
		doReturn(attributeData).when(dataProviderMock).getValue(Detail.TIMESERIES, nestedField);
		TimeSeries dummyTimeSeries = mock(TimeSeries.class);
		doReturn(dummyTimeSeries).when(attributeData).get();
		ParameterData inputData = parameters.join(dataProviderMock);
		TimeSeries tsSupply = inputData.getTimeSeries("SupplySeries");

		assertEquals(dummyTimeSeries, tsSupply);
	}
}
