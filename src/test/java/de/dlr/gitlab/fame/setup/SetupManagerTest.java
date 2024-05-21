// SPDX-FileCopyrightText: 2024 German Aerospace Center <amiris@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.setup;

import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.junit.Before;
import org.junit.Test;
import org.yaml.snakeyaml.Yaml;
import de.dlr.gitlab.fame.mpi.MpiManager;
import de.dlr.gitlab.fame.testUtils.LogChecker;
import de.dlr.gitlab.fame.testUtils.MpiMock;

public class SetupManagerTest {

	private MpiManager mpiManager;
	private SetupManager setupManager;
	private Yaml yaml;
	private LogChecker logChecker = new LogChecker(SetupManager.class);

	@Before
	public void setup() {
		mpiManager = MpiMock.newMockMpi();
		when(mpiManager.isInputOutputProcess()).thenReturn(true);
		yaml = mock(Yaml.class);
		setupManager = new SetupManager(mpiManager, yaml);
		logChecker.clear();
	}

	@Test
	public void loadSetup_notRoot_noAction() {
		when(mpiManager.isInputOutputProcess()).thenReturn(false);
		setupManager.loadSetup("");
		assertNull(setupManager.getSetup());
	}
}
