package de.dlr.gitlab.fame.communication.transfer;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Arrays;
import org.apache.log4j.Logger;
import org.junit.Before;
import org.junit.Test;
import de.dlr.gitlab.fame.agent.exception.MissingSeriesException;
import de.dlr.gitlab.fame.communication.transfer.portablesA.DummyPortablePrimitives;
import de.dlr.gitlab.fame.communication.transfer.portablesA.DummyPortableWithSubcomponents;
import de.dlr.gitlab.fame.data.TimeSeries;
import de.dlr.gitlab.fame.protobuf.Agent.NestedItem;
import de.dlr.gitlab.fame.service.TimeSeriesProvider;
import de.dlr.gitlab.fame.setup.Setup;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;

/**
 * Tests for {@link Composer}
 *
 * @author Christoph Schimeczek
 */
public class ComposerTest {
	private static final int COUNT = 3;
	private static final int HIERARCHY_LEVEL = 2;
	private static final String DUMMY_ERROR = "DUMMY_ERROR";
	public static final TimeSeries[] timeSeries = new TimeSeries[COUNT];
	private Logger logger;
	private Composer composer;
	private DataUidManager dataUidManager;

	@Before
	public void setup() throws MissingSeriesException {
		for (int i = 0; i < COUNT; i++) {
			timeSeries[i] = mock(TimeSeries.class);
			when(timeSeries[i].getId()).thenReturn(i);
		}
		prepareComposer(HIERARCHY_LEVEL);
	}

	private void prepareComposer(int hierarchyLevel) throws MissingSeriesException {
		logger = mock(Logger.class);
		Setup setup = mock(Setup.class);
		when(setup.getPortablePackages()).thenReturn(Arrays.asList("de.dlr.gitlab.fame.communication.transfer.portablesA"));
		when(setup.getMaxPortableHierarchyDepth()).thenReturn(hierarchyLevel);
		TimeSeriesProvider tsProvider = mock(TimeSeriesProvider.class);
		when(tsProvider.getSeriesById(anyInt())).thenThrow(new MissingSeriesException(DUMMY_ERROR));
		for (int i = 0; i < COUNT; i++) {
			doReturn(timeSeries[i]).when(tsProvider).getSeriesById(i);
		}
		composer = new Composer(setup, tsProvider);
		AccessPrivates.setPrivateField("logger", composer, logger);
		dataUidManager = new DataUidManager(setup);
	}

	@Test
	public void testDecomposePrimitivesOnly() {
		DummyPortablePrimitives originalItem = new DummyPortablePrimitives(COUNT);
		NestedItem result = composer.decompose(originalItem);
		assertEquals(COUNT, result.getBoolValueCount());
		assertEquals(COUNT + 1, result.getIntValueCount()); // count-variable is transported as well
		assertEquals(COUNT, result.getLongValueCount());
		assertEquals(COUNT, result.getFloatValueCount());
		assertEquals(COUNT, result.getDoubleValueCount());
		assertEquals(COUNT, result.getStringValueCount());
		assertEquals(COUNT, result.getTimeSeriesIdCount());
	}

	@Test
	public void testDecomposeSubcomponents() {
		DummyPortableWithSubcomponents originalItem = new DummyPortableWithSubcomponents(COUNT);
		NestedItem result = composer.decompose(originalItem);
		assertEquals(2, result.getComponentCount());
	}

	@Test
	public void testDecomposeFailHierachyLevelExceeded() throws MissingSeriesException {
		prepareComposer(0);
		DummyPortableWithSubcomponents originalItem = new DummyPortableWithSubcomponents(COUNT);
		try {
			composer.decompose(originalItem);
			fail("Exception expected.");
		} catch (RuntimeException e) {
			verify(logger).fatal(Composer.MAX_DEPTH_EXCEEDED);
			assertEquals(Composer.MAX_DEPTH_EXCEEDED, e.getMessage());
		}
	}

	@Test
	public void testDecomposeHierarchyLevelExactMatch() throws MissingSeriesException {
		prepareComposer(0);
		DummyPortablePrimitives originalItem = new DummyPortablePrimitives(COUNT);
		composer.decompose(originalItem);
	}

	@Test
	public void testComposePrimitives() {
		NestedItem nestedItem = prepareNestedItemWithPrimivites(0);
		DummyPortablePrimitives result = (DummyPortablePrimitives) composer.compose(nestedItem);
		assertEquals(1, result.count);
	}

	private NestedItem prepareNestedItemWithPrimivites(int seriesId) {
		return NestedItem.newBuilder()
			.setDataTypeId(dataUidManager.getTypeIdOfClass(DummyPortablePrimitives.class))
			.addIntValue(1)
			.addBoolValue(true)
			.addIntValue(42)
			.addLongValue(420000000000000L)
			.addFloatValue(4.2f)
			.addDoubleValue(0.42d)
			.addStringValue("42")
			.addTimeSeriesId(seriesId)
			.build();
	}
	
	@Test
	public void testComposeSubcomponents() {
		NestedItem nestedItem = prepareNestedItemSubcomponents();
		DummyPortableWithSubcomponents result = (DummyPortableWithSubcomponents) composer.compose(nestedItem);
		assertTrue(result.subcomponentA.getClass() == DummyPortablePrimitives.class);
		assertTrue(result.subcomponentB.getClass() == DummyPortablePrimitives.class);
	}

	private NestedItem prepareNestedItemSubcomponents() {
		return NestedItem.newBuilder()
			.setDataTypeId(dataUidManager.getTypeIdOfClass(DummyPortableWithSubcomponents.class))
			.addComponent(prepareNestedItemWithPrimivites(0))
			.addComponent(prepareNestedItemWithPrimivites(0))
			.build();
	}

	@Test
	public void testComposeMissingSeries() {
		int seriesId = COUNT + 10;
		NestedItem nestedItem = prepareNestedItemWithPrimivites(seriesId);
		try {
			composer.compose(nestedItem);
			fail("Exception expected");
		} catch (RuntimeException e) {
			verify(logger).fatal(DUMMY_ERROR);
			assertEquals(DUMMY_ERROR, e.getMessage());
		}
	}	
}