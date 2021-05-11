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
import org.junit.Before;
import org.junit.Test;
import de.dlr.gitlab.fame.agent.input.Detail.DataType;
import de.dlr.gitlab.fame.data.TimeSeries;
import de.dlr.gitlab.fame.protobuf.Field.NestedField;
import de.dlr.gitlab.fame.protobuf.Input.InputData.AgentDao;
import de.dlr.gitlab.fame.service.LocalServices;

/**
 * Unit tests for {@link DataProvider}
 *
 * @author Christoph Schimeczek
 */
public class DataProviderTest {
	private enum DummyEnum {
		A, B
	};

	private DataProvider dataProvider;
	private Map<Integer, TimeSeries> mapOfTimeSeries;
	private LocalServices serviceMock;
	private AgentDao mockAgentDao;
	private Detail mockDetail;
	private NestedField mockField;

	@Before
	public void setUp() {
		mapOfTimeSeries = new HashMap<>();
		mockAgentDao = mock(AgentDao.class);
		serviceMock = mock(LocalServices.class);
		dataProvider = new DataProvider(mockAgentDao, mapOfTimeSeries, serviceMock);
		mockDetail = mock(Detail.class);
		mockField = mock(NestedField.class);
	}

	@Test
	public void testGetAgentId() {
		long agentId = 42L;
		when(mockAgentDao.getId()).thenReturn(agentId);
		assertEquals(agentId, dataProvider.getAgentId());
	}

	@Test
	public void testGetFields() {
		@SuppressWarnings("unchecked")
		List<NestedField> fieldListMock = (List<NestedField>) mock(List.class);
		when(mockAgentDao.getFieldList()).thenReturn(fieldListMock);
		assertEquals(fieldListMock, dataProvider.getFields());
	}

	@Test
	public void testGetLocalServices() {
		assertEquals(serviceMock, dataProvider.getLocalServices());
	}

	@Test
	public void testGetValueDouble() {
		double value = 99.9;
		setDetail(DataType.DOUBLE);
		setupDoubleFieldMock(value);
		assertEquals(value, retrieve(Double.class), 1e-12);
	}

	/** sets {@link #mockDetail} to return given DataType */
	private void setDetail(DataType type) {
		when(mockDetail.getDataType()).thenReturn(type);
	}

	/** adds given double values to be returned by {@link #mockField} */
	private void setupDoubleFieldMock(double... values) {
		when(mockField.getDoubleValueCount()).thenReturn(values.length);
		for (int i = 0; i < values.length; i++) {
			when(mockField.getDoubleValue(i)).thenReturn(values[i]);
		}
		when(mockField.getDoubleValueList()).thenReturn(Arrays.asList(ArrayUtils.toObject(values)));
	}

	/** retrieves the given Type from the {@link #dataProvider} using {@link #mockDetail} and {@link #mockField} */
	private <T> T retrieve(Class<T> returnType) {
		@SuppressWarnings("unchecked")
		AttributeData<T> result = (AttributeData<T>) dataProvider.getValue(mockDetail, mockField);
		return result.get();
	}

	@Test
	public void testGetValueDoubleFailNoValue() {
		setDetail(DataType.DOUBLE);
		assertThrowsFatalMessage(DataProvider.NOT_ONE_DOUBLE, () -> retrieve(Double.class));
	}

	@Test
	public void testGetValueDoubleFailMultipleValues() {
		setDetail(DataType.DOUBLE);
		setupDoubleFieldMock(1.0, 2.0, 3.0);
		assertThrowsFatalMessage(DataProvider.NOT_ONE_DOUBLE, () -> retrieve(Double.class));
	}

	@Test
	public void testGetValueDoubleList() {
		setDetail(DataType.DOUBLE_LIST);
		setupDoubleFieldMock(1.0, 2.0, 3.0);
		@SuppressWarnings("unchecked")
		List<Double> result = (List<Double>) retrieve(List.class);
		assertThat(result, hasItems(1.0, 2.0, 3.0));
		assertEquals(3, result.size());
	}

	@Test
	public void testGetValueDoubleListFailNoValue() {
		setDetail(DataType.DOUBLE_LIST);
		setupDoubleFieldMock();
		assertThrowsFatalMessage(DataProvider.NO_DOUBLE_LIST, () -> retrieve(Double.class));
	}

	@Test
	public void testGetValueInt() {
		int value = 21;
		setDetail(DataType.INTEGER);
		setIntFieldMock(value);
		assertEquals(value, (int) retrieve(Integer.class));
	}

	/** sets given int value to be returned by {@link #mockField} or no value if Null is given */
	private void setIntFieldMock(Integer i) {
		when(mockField.hasIntValue()).thenReturn(i != null);
		when(mockField.getIntValue()).thenReturn(i != null ? i : 0);
	}

	@Test
	public void testGetValueIntFailMissing() {
		setDetail(DataType.INTEGER);
		setIntFieldMock(null);
		assertThrowsFatalMessage(DataProvider.MISSING_INT, () -> retrieve(Integer.class));
	}

	@Test
	public void testGetValueString() {
		String value = "MyValue";
		setDetail(DataType.STRING);
		setStringFieldMock(value);
		assertEquals(value, retrieve(String.class));
	}

	/** sets given String value to be returned by {@link #mockField} or no value if Null is given */
	private void setStringFieldMock(String i) {
		when(mockField.hasStringValue()).thenReturn(i != null);
		when(mockField.getStringValue()).thenReturn(i != null ? i : "");
	}

	@Test
	public void testGetValueStringFailMissing() {
		setDetail(DataType.STRING);
		setStringFieldMock(null);
		assertThrowsFatalMessage(DataProvider.MISSING_STRING, () -> retrieve(String.class));
	}

	@Test
	public void testGetValueTimeSeries() {
		TimeSeries timeSeriesMock = mock(TimeSeries.class);
		int seriesId = 55;
		mapOfTimeSeries.put(seriesId, timeSeriesMock);
		setDetail(DataType.TIMESERIES);
		setSeriesFieldMock(seriesId);
		assertEquals(timeSeriesMock, retrieve(TimeSeries.class));
	}

	/** sets given SeriesId value to be returned by {@link #mockField} or no value if Null is given */
	private void setSeriesFieldMock(Integer seriesId) {
		when(mockField.hasSeriesId()).thenReturn(seriesId != null);
		when(mockField.getSeriesId()).thenReturn(seriesId != null ? seriesId : 0);
	}

	@Test
	public void testGetValueTimeSeriesFailNoId() {
		setDetail(DataType.TIMESERIES);
		setSeriesFieldMock(null);
		assertThrowsFatalMessage(DataProvider.MISSING_SERIES_ID, () -> retrieve(TimeSeries.class));
	}

	@Test
	public void testGetValueTimeSeriesFailNoSeries() {
		setDetail(DataType.TIMESERIES);
		setSeriesFieldMock(84);
		assertThrowsFatalMessage(DataProvider.MISSING_SERIES, () -> retrieve(TimeSeries.class));
	}

	@Test
	public void testGetValueEnum() {
		setDetail(DataType.ENUM);
		setStringFieldMock(DummyEnum.A.toString());
		doReturn(DummyEnum.A).when(mockDetail).getEnumFromString(anyString());
		assertEquals(DummyEnum.A, retrieve(DummyEnum.class));
	}

	@Test
	public void testGetValueEnumFailNoString() {
		setDetail(DataType.ENUM);
		setStringFieldMock(null);
		assertThrowsFatalMessage(DataProvider.MISSING_ENUM, () -> retrieve(DummyEnum.class));
	}

	@Test
	public void testGetValueEnumFailInvalidEnum() {
		setDetail(DataType.ENUM);
		setStringFieldMock(DummyEnum.A.toString());
		when(mockDetail.getEnumFromString(anyString())).thenThrow(IllegalArgumentException.class);
		assertThrowsFatalMessage(DataProvider.INVALID_ENUM, () -> retrieve(DummyEnum.class));
	}
}
