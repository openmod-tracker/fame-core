package de.dlr.gitlab.fame.mpi;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import org.junit.Test;
import de.dlr.gitlab.fame.mpi.MpiFacade.MpiMode;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;

/**
 * Tests for {@link MpiFacade}
 *
 * @author Christoph Schimeczek
 */
public class MpiFacadeTest {

	@Test
	public void testGetMpiModeNullToSingleCore() {
		System.clearProperty("mpiMode");
		MpiFacade mpi = new DummyMpiFacade();
		MpiMode mode = (MpiMode) AccessPrivates.callMethodOfClassXOnY("getMpiMode", MpiFacade.class, mpi);
		assertEquals(MpiMode.SINGLE_CORE, mode);
	}

	@Test
	public void testGetMpiModeEmptyToSingleCore() {
		System.setProperty("mpiMode", "");
		MpiFacade mpi = new DummyMpiFacade();
		MpiMode mode = (MpiMode) AccessPrivates.callMethodOfClassXOnY("getMpiMode", MpiFacade.class, mpi);
		assertEquals(MpiMode.SINGLE_CORE, mode);
	}

	@Test
	public void testGetMpiModeSingleToSingleCore() {
		System.setProperty("mpiMode", "SINGLE_CORE");
		MpiFacade mpi = new DummyMpiFacade();
		MpiMode mode = (MpiMode) AccessPrivates.callMethodOfClassXOnY("getMpiMode", MpiFacade.class, mpi);
		assertEquals(MpiMode.SINGLE_CORE, mode);
	}

	@Test
	public void testGetMpiModeLowerToUpper() {
		System.setProperty("mpiMode", "siNgLE_CorE");
		MpiFacade mpi = new DummyMpiFacade();
		MpiMode mode = (MpiMode) AccessPrivates.callMethodOfClassXOnY("getMpiMode", MpiFacade.class, mpi);
		assertEquals(MpiMode.SINGLE_CORE, mode);
	}

	@Test
	public void testGetMpiModeMPJ() {
		System.setProperty("mpiMode", "mpJ");
		MpiFacade mpi = new DummyMpiFacade();
		MpiMode mode = (MpiMode) AccessPrivates.callMethodOfClassXOnY("getMpiMode", MpiFacade.class, mpi);
		assertEquals(MpiMode.MPJ, mode);
	}

	@Test
	public void testGetMpiMPJ() {
		MpiFacade mpi = new DummyMpiFacade();
		AccessPrivates.setPrivateFinalField("mpiMode", mpi, MpiMode.MPJ);
		mpi = MpiFacade.getMpi();
		assertTrue(mpi instanceof MpjExpressFacade);
	}

	@Test
	public void testGetMpiSingle() {
		MpiFacade mpi = new DummyMpiFacade();
		AccessPrivates.setPrivateFinalField("mpiMode", mpi, MpiMode.SINGLE_CORE);
		mpi = MpiFacade.getMpi();
		assertTrue(mpi instanceof NoMpiFacade);
	}

	@Test
	public void testGetMpiCrashNotImplemented() {
		MpiFacade mpi = new DummyMpiFacade();
		AccessPrivates.setPrivateFinalField("mpiMode", mpi, MpiMode.NOT_IMPLEMENTED);
		try {
			mpi = MpiFacade.getMpi();
			fail("Exception expected!");
		} catch (RuntimeException e) {
			assertEquals(MpiFacade.MPI_MODE_MISSING + MpiMode.NOT_IMPLEMENTED, e.getMessage());
		}
	}

	@Test
	public void testInitialiseAndGetters() {
		MpiFacade mpi = new DummyMpiFacade();
		String[] args = new String[2];

		String[] result = mpi.initialise(args);
		assertArrayEquals(args, result);
		assertEquals(DummyMpiFacade.rank, mpi.getRank());
		assertEquals(DummyMpiFacade.size, mpi.getSize());
	}

	@Test
	public void testGetRankFailNotInitialised() {
		MpiFacade mpi = new DummyMpiFacade();
		try {
			mpi.getRank();
			fail("Exception expected!");
		} catch (RuntimeException e) {
			assertEquals(MpiFacade.NOT_INITIALISED, e.getMessage());
		}
	}

	@Test
	public void testGetSizeFailNotInitialised() {
		MpiFacade mpi = new DummyMpiFacade();
		try {
			mpi.getSize();
			fail("Exception expected!");
		} catch (RuntimeException e) {
			assertEquals(MpiFacade.NOT_INITIALISED, e.getMessage());
		}
	}
}