package de.dlr.gitlab.fame.mpi;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import org.junit.Test;
import de.dlr.gitlab.fame.mpi.MpiFacade.MpiMode;

/**
 * Tests for {@link MpiFacade}
 *
 * @author Christoph Schimeczek
 */
public class MpiFacadeTest {
	@Test
	public void testGetMpiMPJ() {
		MpiFacade mpi = MpiFacade.getMpi(MpiMode.PARALLEL);
		assertTrue(mpi instanceof MpjExpressFacade);
	}

	@Test
	public void testGetMpiSingle() {
		MpiFacade mpi = MpiFacade.getMpi(MpiMode.SINGLE_CORE);
		assertTrue(mpi instanceof NoMpiFacade);
	}

	@Test
	public void testGetMpiCrashNotImplemented() {
		try {
			MpiFacade.getMpi(MpiMode.NOT_IMPLEMENTED);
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