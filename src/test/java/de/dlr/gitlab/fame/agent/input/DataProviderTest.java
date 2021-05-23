package de.dlr.gitlab.fame.agent.input;

import static de.dlr.gitlab.fame.testUtils.ExceptionTesting.assertThrowsFatalMessage;
import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.ArrayUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import de.dlr.gitlab.fame.agent.input.Make.Type;
import de.dlr.gitlab.fame.data.TimeSeries;
import de.dlr.gitlab.fame.protobuf.Field.NestedField;
import de.dlr.gitlab.fame.protobuf.Input.InputData.AgentDao;
import de.dlr.gitlab.fame.service.LocalServices;

/** Unit tests for {@link DataProvider}
 *
 * @author Christoph Schimeczek */
public class DataProviderTest {
	private enum DummyEnum {
		A, B
	};

	@Mock private LocalServices serviceMock;
	@Mock private AgentDao agentDaoMock;
	@Mock private NestedField fieldMock;
	@Mock private Parameter parameterMock;
	private AutoCloseable closeable;
	private DataProvider dataProvider;
	private Map<Integer, TimeSeries> mapOfTimeSeries;

	@Before
	public void setUp() {
		closeable = MockitoAnnotations.openMocks(this);
		mapOfTimeSeries = new HashMap<>();
		dataProvider = new DataProvider(agentDaoMock, mapOfTimeSeries, serviceMock);
	}

	@After
	public void closeMocks() throws Exception {
		closeable.close();
	}

	@Test
	public void testGetAgentId() {
		long agentId = 42L;
		when(agentDaoMock.getId()).thenReturn(agentId);
		assertEquals(agentId, dataProvider.getAgentId());
	}

	@Test
	public void testGetFields() {
		@SuppressWarnings("unchecked") List<NestedField> fieldListMock = (List<NestedField>) mock(List.class);
		when(agentDaoMock.getFieldList()).thenReturn(fieldListMock);
		assertEquals(fieldListMock, dataProvider.getFields());
	}

	@Test
	public void testGetLocalServices() {
		assertEquals(serviceMock, dataProvider.getLocalServices());
	}

	@Test
	public void testGetValueDouble() {
		double value = 99.9;
		setParameter(Type.DOUBLE, false);
		setupDoubleFieldMock(value);
		assertEquals(value, retrieve(Double.class), 1e-12);
	}

	/** sets {@link #mockDetail} to return given DataType */
	private void setParameter(Type type, boolean isList) {
		when(parameterMock.getDataType()).thenReturn(type);
		when(parameterMock.isList()).thenReturn(isList);
	}

	/** adds given double values to be returned by {@link #fieldMock} */
	private void setupDoubleFieldMock(double... values) {
		when(fieldMock.getDoubleValueCount()).thenReturn(values.length);
		for (int i = 0; i < values.length; i++) {
			when(fieldMock.getDoubleValue(i)).thenReturn(values[i]);
		}
		when(fieldMock.getDoubleValueList()).thenReturn(Arrays.asList(ArrayUtils.toObject(values)));
	}

	/** retrieves the given Type from the {@link #dataProvider} using {@link #mockDetail} and {@link #fieldMock} */
	private <T> T retrieve(Class<T> returnType) {
		return returnType.cast(dataProvider.getValue(parameterMock, fieldMock));
	}

	@Test
	public void testGetValueDoubleFailNoValue() {
		setParameter(Type.DOUBLE, false);
		assertThrowsFatalMessage(DataProvider.NOT_SINGLE_VALUE, () -> retrieve(Double.class));
	}

	@Test
	public void testGetValueDoubleFailMultipleValues() {
		setParameter(Type.DOUBLE, false);
		setupDoubleFieldMock(1.0, 2.0, 3.0);
		assertThrowsFatalMessage(DataProvider.NOT_SINGLE_VALUE, () -> retrieve(Double.class));
	}

	@Test
	public void testGetValueDoubleList() {
		setParameter(Type.DOUBLE, true);
		setupDoubleFieldMock(1.0, 2.0, 3.0);
		@SuppressWarnings("unchecked") List<Double> result = (List<Double>) retrieve(List.class);
		assertThat(result, hasItems(1.0, 2.0, 3.0));
		assertEquals(3, result.size());
	}

	@Test
	public void testGetValueDoubleListFailNoValue() {
		setParameter(Type.DOUBLE, true);
		setupDoubleFieldMock();
		assertThrowsFatalMessage(DataProvider.NO_DOUBLE_LIST, () -> retrieve(Double.class));
	}

	@Test
	public void testGetValueInt() {
		int value = 21;
		setParameter(Type.INTEGER, false);
		setIntFieldMock(value);
		assertEquals(value, (int) retrieve(Integer.class));
	}

	/** sets given int value to be returned by {@link #fieldMock} or no value if Null is given */
	private void setIntFieldMock(Integer i) {
		when(fieldMock.hasIntValue()).thenReturn(i != null);
		when(fieldMock.getIntValue()).thenReturn(i != null ? i : 0);
	}

	@Test
	public void testGetValueIntFailMissing() {
		setParameter(Type.INTEGER, false);
		setIntFieldMock(null);
		assertThrowsFatalMessage(DataProvider.MISSING_INT, () -> retrieve(Integer.class));
	}

	@Test
	public void testGetValueString() {
		String value = "MyValue";
		setParameter(Type.STRING, false);
		setStringFieldMock(value);
		assertEquals(value, retrieve(String.class));
	}

	/** sets given String value to be returned by {@link #fieldMock} or no value if Null is given */
	private void setStringFieldMock(String i) {
		when(fieldMock.hasStringValue()).thenReturn(i != null);
		when(fieldMock.getStringValue()).thenReturn(i != null ? i : "");
	}

	@Test
	public void testGetValueStringFailMissing() {
		setParameter(Type.STRING, false);
		setStringFieldMock(null);
		assertThrowsFatalMessage(DataProvider.MISSING_STRING, () -> retrieve(String.class));
	}

	@Test
	public void testGetValueTimeSeries() {
		TimeSeries timeSeriesMock = mock(TimeSeries.class);
		int seriesId = 55;
		mapOfTimeSeries.put(seriesId, timeSeriesMock);
		setParameter(Type.TIMESERIES, false);
		setSeriesFieldMock(seriesId);
		assertEquals(timeSeriesMock, retrieve(TimeSeries.class));
	}

	/** sets given SeriesId value to be returned by {@link #fieldMock} or no value if Null is given */
	private void setSeriesFieldMock(Integer seriesId) {
		when(fieldMock.hasSeriesId()).thenReturn(seriesId != null);
		when(fieldMock.getSeriesId()).thenReturn(seriesId != null ? seriesId : 0);
	}

	@Test
	public void testGetValueTimeSeriesFailNoId() {
		setParameter(Type.TIMESERIES, false);
		setSeriesFieldMock(null);
		assertThrowsFatalMessage(DataProvider.MISSING_SERIES_ID, () -> retrieve(TimeSeries.class));
	}

	@Test
	public void testGetValueTimeSeriesFailNoSeries() {
		setParameter(Type.TIMESERIES, false);
		setSeriesFieldMock(84);
		assertThrowsFatalMessage(DataProvider.MISSING_SERIES, () -> retrieve(TimeSeries.class));
	}

	@Test
	public void testGetValueEnum() {
		setParameter(Type.ENUM, false);
		setStringFieldMock(DummyEnum.A.toString());
		doReturn(DummyEnum.A).when(parameterMock).getEnumFromString(anyString());
		assertEquals(DummyEnum.A, retrieve(DummyEnum.class));
	}

	@Test
	public void testGetValueEnumFailNoString() {
		setParameter(Type.ENUM, false);
		setStringFieldMock(null);
		assertThrowsFatalMessage(DataProvider.MISSING_ENUM, () -> retrieve(DummyEnum.class));
	}

	@Test
	public void testGetValueEnumFailInvalidEnum() {
		setParameter(Type.ENUM, false);
		setStringFieldMock(DummyEnum.A.toString());
		when(parameterMock.getEnumFromString(anyString())).thenThrow(IllegalArgumentException.class);
		assertThrowsFatalMessage(DataProvider.INVALID_ENUM, () -> retrieve(DummyEnum.class));
	}
}
