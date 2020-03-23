package de.dlr.fame.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import org.junit.Before;
import org.junit.Test;
import de.dlr.fame.protobuf.Input.InputData.TimeSeriesDao;
import de.dlr.fame.protobuf.Input.InputData.TimeSeriesDao.Builder;
import de.dlr.fame.protobuf.Input.InputData.TimeSeriesDao.Row;

public class TimeSeriesTest {
	private Builder builder = TimeSeriesDao.newBuilder();
	private TimeSeries timeSeries;
	private String seriesName = "MySeries";
	private int seriesId = 15;

	@Before
	public void beforeEachTest() {
		builder.clear();
		builder.addRow(Row.newBuilder().setTimeStep(-10L).setValue(-20.0))
			.addRow(Row.newBuilder().setTimeStep(0L).setValue(-10.0))
			.addRow(Row.newBuilder().setTimeStep(10L).setValue(30.0));
		builder.setSeriesId(seriesId);
		builder.setSeriesName(seriesName);
	}
	
	@Test
	public void testFailOnDuplicateTime() {
		builder.addRow(Row.newBuilder().setTimeStep(0L).setValue(5.0));
		try {
			buildTimeSeries();
			fail("Exception expected");
		} catch (RuntimeException e) {
			assertEquals("Duplicate time steps found in series " + seriesName, e.getMessage());
		}
	}
	
	private void buildTimeSeries() {
		timeSeries = new TimeSeries(builder.build());
	}	
	
	@Test
	public void testToString() {
		buildTimeSeries();
		assertEquals("Series(" + seriesId + ": " + seriesName + ")", timeSeries.toString());
	}
	
	@Test
	public void testLinearInterpolation() {
		buildTimeSeries();
		assertEquals(-20.0, timeSeries.getValueLinear(-15L), 1E-12);
		assertEquals(-20.0, timeSeries.getValueLinear(-10L), 1E-12);
		assertEquals(-15.0, timeSeries.getValueLinear(-5L), 1E-12);
		assertEquals(-10.0, timeSeries.getValueLinear(0L), 1E-12);
		assertEquals(-6.0, timeSeries.getValueLinear(1L), 1E-12);
		assertEquals(30.0, timeSeries.getValueLinear(10L), 1E-12);
		assertEquals(30.0, timeSeries.getValueLinear(15L), 1E-12);
	}

	@Test
	public void testLowerEqual() {
		buildTimeSeries();
		assertEquals(-20.0, timeSeries.getValueLowerEqual(-15L), 1E-12);
		assertEquals(-20.0, timeSeries.getValueLowerEqual(-10L), 1E-12);
		assertEquals(-20.0, timeSeries.getValueLowerEqual(-5L), 1E-12);
		assertEquals(-10.0, timeSeries.getValueLowerEqual(0L), 1E-12);
		assertEquals(-10.0, timeSeries.getValueLowerEqual(1L), 1E-12);
		assertEquals(30.0, timeSeries.getValueLowerEqual(10L), 1E-12);
		assertEquals(30.0, timeSeries.getValueLowerEqual(15L), 1E-12);
	}

	@Test
	public void testHigherEqual() {
		buildTimeSeries();
		assertEquals(-20.0, timeSeries.getValueHigherEqual(-15L), 1E-12);
		assertEquals(-20.0, timeSeries.getValueHigherEqual(-10L), 1E-12);
		assertEquals(-10.0, timeSeries.getValueHigherEqual(-5L), 1E-12);
		assertEquals(-10.0, timeSeries.getValueHigherEqual(0L), 1E-12);
		assertEquals(30.0, timeSeries.getValueHigherEqual(1L), 1E-12);
		assertEquals(30.0, timeSeries.getValueHigherEqual(10L), 1E-12);
		assertEquals(30.0, timeSeries.getValueHigherEqual(15L), 1E-12);
	}
	
	@Test
	public void testGetId() {
		buildTimeSeries();
		assertEquals(seriesId, timeSeries.getId());
	}
}