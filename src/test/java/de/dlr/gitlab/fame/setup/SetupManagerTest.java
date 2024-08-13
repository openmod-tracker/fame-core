// SPDX-FileCopyrightText: 2024 German Aerospace Center <amiris@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.setup;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.io.InputStream;
import org.junit.Before;
import org.junit.Test;
import org.yaml.snakeyaml.Yaml;
import de.dlr.gitlab.fame.mpi.MpiManager;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle;
import de.dlr.gitlab.fame.testUtils.LogChecker;
import de.dlr.gitlab.fame.testUtils.MpiMock;

public class SetupManagerTest {
	static final String EMPTY_SETUP_PATH = "./src/test/resources/inputData/emptySetup.yaml";

	private MpiManager mpiManager;
	private SetupManager setupManager;
	private Yaml yaml;
	private Setup setup;
	private LogChecker logChecker = new LogChecker(SetupManager.class);

	@Before
	public void setup() {
		mpiManager = MpiMock.newMockMpi();
		when(mpiManager.isInputOutputProcess()).thenReturn(true);
		yaml = mock(Yaml.class);
		setupManager = new SetupManager(mpiManager, yaml);
		when(yaml.loadAs(any(InputStream.class), any())).thenReturn(mock(Setup.class));
		setupManager.loadSetup("");
		setup = setupManager.getSetup();
		logChecker.clear();
	}

	@Test
	public void loadSetup_notRoot_noAction() {
		when(mpiManager.isInputOutputProcess()).thenReturn(false);
		setupManager = new SetupManager(mpiManager, yaml);
		setupManager.loadSetup("");
		assertNull(setupManager.getSetup());
	}

	@Test
	public void loadSetup_rootButFileMissing_loggsError() {
		setupManager.loadSetup("/This/file/doesnt/exist");
		logChecker.assertLogsContain(SetupManager.ERR_DEFAULT_SETUP);
	}

	@Test
	public void loadSetup_rootButFileMissing_createsDefault() {
		setupManager.loadSetup("/This/file/doesnt/exist");
		assertNotNull(setupManager.getSetup());
	}

	@Test
	public void loadSetup_rootValidFile_callsYaml() {
		setupManager.loadSetup(EMPTY_SETUP_PATH);
		verify(yaml, times(1)).loadAs(any(InputStream.class), any());
	}

	@Test
	public void distributeSetup_parallelCommTracking_getsDisabledAndWarns() {
		setup.setPerformanceTrackingCommunication(true);
		when(mpiManager.getProcessCount()).thenReturn(2);
		setupManager.distributeSetup();
		logChecker.assertLogsContain(SetupManager.WARN_DISABLE_PERFORMANCE_TRACKING);
		assertFalse(setup.getPerformanceTrackingCommunication());
	}

	@Test
	public void distributeSetup_parallelRuntimeTracking_getsDisabledAndWarns() {
		setup.setPerformanceTrackingRuntimes(true);
		when(mpiManager.getProcessCount()).thenReturn(2);
		setupManager.distributeSetup();
		logChecker.assertLogsContain(SetupManager.WARN_DISABLE_PERFORMANCE_TRACKING);
		assertFalse(setup.getPerformanceTrackingRuntimes());
	}

	@Test
	public void distributeSetup_singleCoreCommTracking_notDisabledNoWarning() {
		setup.setPerformanceTrackingCommunication(true);
		when(mpiManager.getProcessCount()).thenReturn(1);
		setupManager.distributeSetup();
		logChecker.assertLogsDoNotContain(SetupManager.WARN_DISABLE_PERFORMANCE_TRACKING);
		assertTrue(setup.getPerformanceTrackingCommunication());
	}

	@Test
	public void distributeSetup_singleCoreRuntimeTracking_notDisabledNoWarning() {
		setup.setPerformanceTrackingRuntimes(true);
		when(mpiManager.getProcessCount()).thenReturn(1);
		setupManager.distributeSetup();
		logChecker.assertLogsDoNotContain(SetupManager.WARN_DISABLE_PERFORMANCE_TRACKING);
		assertTrue(setup.getPerformanceTrackingRuntimes());
	}

	@Test
	public void distributeSetup_singleCore_noBroadcast() {
		when(mpiManager.getProcessCount()).thenReturn(1);
		setupManager.distributeSetup();
		verify(mpiManager, times(0)).broadcast(any(Bundle.class), eq(0));
	}

	@Test
	public void distributeSetup_multiCoreSender_broadcastsData() {
		when(mpiManager.getProcessCount()).thenReturn(2);
		when(mpiManager.isInputOutputProcess()).thenReturn(true);
		setupManager.distributeSetup();
		verify(mpiManager, times(1)).broadcast(any(Bundle.class), eq(0));
	}
}
