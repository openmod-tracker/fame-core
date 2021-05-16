package de.dlr.gitlab.fame.agent.input;

import static de.dlr.gitlab.fame.testUtils.ExceptionTesting.assertThrowsFatalMessage;
import static org.hamcrest.CoreMatchers.hasItem;
import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.ArrayList;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import de.dlr.gitlab.fame.agent.input.ParameterData.MissingDataException;
import de.dlr.gitlab.fame.protobuf.Field.NestedField;

/**
 * Tests for {@link Joiner}
 * 
 * Since join is called from package only it can be safely assumed that given ParameterTree and DataProvider at not null
 *
 * @author Christoph Schimeczek
 */
public class JoinerTest {
	@Mock
	private AttributeData<Double> value1;
	@Mock
	private AttributeData<Double> value2;
	@Mock
	private AttributeData<Double> value3;
	@Mock
	private DataProvider dataProviderMock;
	@Mock
	private ParameterTree parameterTreeMock;

	private AutoCloseable closeable;

	@Before
	public void setUp() {
		closeable = MockitoAnnotations.openMocks(this);
		setDummyValues();
	}

	/** fills AttributeData mocks with some data */
	private void setDummyValues() {
		when(value1.get()).thenReturn(1.);
		when(value2.get()).thenReturn(2.);
		when(value3.get()).thenReturn(3.);
	}

	/** lets given field return the given name and any specified inner fields */
	private NestedField mockField(String name, NestedField... innerFields) {
		NestedField field = mock(NestedField.class);
		when(field.getFieldName()).thenReturn(name);
		List<NestedField> fields = new ArrayList<>();
		for (NestedField innerField : innerFields) {
			fields.add(innerField);
		}
		when(field.getFieldList()).thenReturn(fields);
		return field;
	}

	@After
	public void releaseMocks() throws Exception {
		closeable.close();
	}

	@Test
	public void testJoinNoFieldNoParam() {
		fillDataProviderFields();
		fillParameterTreeMock();
		assertTrue(callJoin().getAvailableParameters().isEmpty());
	}

	/** adds all given ParameterTrees to the main {@link #parameterTreeMock} and sets root() to self */
	private void fillParameterTreeMock(ParameterTree... innerParams) {
		when(parameterTreeMock.root()).thenReturn(parameterTreeMock);
		ArrayList<ParameterTree> params = new ArrayList<>();
		for (ParameterTree innerParam : innerParams) {
			params.add(innerParam);
		}
		when(parameterTreeMock.getInnerParameters()).thenReturn(params);
	}

	/** lets {@link #dataProviderMock} return the given top-level fields */
	private void fillDataProviderFields(NestedField... fields) {
		List<NestedField> fieldsToReturn = new ArrayList<NestedField>();
		for (NestedField field : fields) {
			fieldsToReturn.add(field);
		}
		when(dataProviderMock.getFields()).thenReturn(fieldsToReturn);
	}

	/**
	 * Shortcut to call {@link Joiner#join(ParameterTree, DataProvider)}
	 * 
	 * @return result of join operation
	 */
	private ParameterData callJoin() {
		return Joiner.join(parameterTreeMock, dataProviderMock);
	}

	@Test
	public void testJoinOneFieldNoParam() {
		fillDataProviderFields(mockField("A"));
		fillParameterTreeMock();
		assertTrue(callJoin().getAvailableParameters().isEmpty());
	}

	@Test
	public void testJoinMissingMandatoryField() {
		fillDataProviderFields();
		fillParameterTreeMock(mockParam("MissingParam", true, value1));
		assertThrowsFatalMessage(Joiner.EX_PARAM_MISSING, () -> callJoin());
	}

	/** @return a newly created ParameterTree mock with the given name, mandatoriness, value, and inner parameterTrees */
	private ParameterTree mockParam(String name, boolean mandatory, AttributeData<?> value,
			ParameterTree... innerParams) {
		ParameterTree param = mock(ParameterTree.class);
		Detail detail = mock(Detail.class);
		doReturn(value).when(dataProviderMock).getValue(eq(detail), any(NestedField.class));
		ArrayList<ParameterTree> params = new ArrayList<>();
		for (ParameterTree innerParam : innerParams) {
			params.add(innerParam);
		}
		when(param.getName()).thenReturn(name);
		when(param.getInnerParameters()).thenReturn(params);
		when(param.isPropagatedMandatory()).thenReturn(mandatory);
		when(param.isLeafNode()).thenReturn(innerParams.length == 0);
		when(param.getDetail()).thenReturn(detail);
		return param;
	}

	@Test
	public void testJoinMissingOptionalField() {
		fillDataProviderFields();
		fillParameterTreeMock(mockParam("MissingParam", false, value1));
		assertTrue(callJoin().getAvailableParameters().isEmpty());
	}

	@Test
	public void testJoinOneField() {
		fillDataProviderFields(mockField("A"));
		fillParameterTreeMock(mockParam("A", true, value1));
		assertThat(callJoin().getAvailableParameters(), hasItem("A"));
	}

	@Test
	public void testJoinMultipleFields() throws MissingDataException {
		fillDataProviderFields(mockField("A"), mockField("B"), mockField("C"));
		fillParameterTreeMock(mockParam("A", true, value1), mockParam("B", true, value2), mockParam("C", true, value3));
		ParameterData result = callJoin();
		assertThat(result.getAvailableParameters(), hasItems("A", "B", "C"));
		assertEquals(1.0, result.getDouble("A"), 1e-15);
		assertEquals(2.0, result.getDouble("B"), 1e-15);
		assertEquals(3.0, result.getDouble("C"), 1e-15);
	}

	@Test
	public void testJoinInnerField() throws MissingDataException {
		fillDataProviderFields(mockField("A", mockField("B")));
		fillParameterTreeMock(mockParam("A", true, null, mockParam("B", true, value2)));
		ParameterData result = callJoin();
		assertThat(result.getAvailableParameters(), hasItem("A.B"));
		assertEquals(2.0, result.getDouble("A.B"), 1e-15);
	}

	@Test
	public void testJoinInnerInnerField() throws MissingDataException {
		fillDataProviderFields(mockField("A", mockField("B", mockField("C"))));
		fillParameterTreeMock(mockParam("A", true, null, mockParam("B", true, null, mockParam("C", true, value3))));
		ParameterData result = callJoin();
		assertThat(result.getAvailableParameters(), hasItem("A.B.C"));
		assertEquals(3.0, result.getDouble("A.B.C"), 1e-15);
	}

	@Test
	public void testJoinMixedLevels() throws MissingDataException {
		fillDataProviderFields(mockField("A"), mockField("L0", mockField("B"), mockField("L1", mockField("C"))));
		fillParameterTreeMock(mockParam("A", true, value1), mockParam("L0", true, null, mockParam("B", true, value2),
				mockParam("L1", true, null, mockParam("C", true, value3))));
		ParameterData result = callJoin();
		assertThat(result.getAvailableParameters(), hasItems("A", "L0.B", "L0.L1.C"));
		assertEquals(1.0, result.getDouble("A"), 1e-15);
		assertEquals(2.0, result.getDouble("L0.B"), 1e-15);
		assertEquals(3.0, result.getDouble("L0.L1.C"), 1e-15);
	}
}
