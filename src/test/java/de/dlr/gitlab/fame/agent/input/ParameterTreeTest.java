package de.dlr.gitlab.fame.agent.input;

import static de.dlr.gitlab.fame.testUtils.ExceptionTesting.assertThrowsFatalMessage;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;
import de.dlr.gitlab.fame.agent.input.Detail.DataType;

/** Tests of ParameterTree
 * 
 * @author A. Achraf El Ghazi */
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
				Detail detail = Detail.set(t).build();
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
		assertThrowsFatalMessage(DetailBuilder.ENUM_NOT_OK, () -> ParameterTree.builder(Detail.set(DataType.ENUM)).build());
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
}
