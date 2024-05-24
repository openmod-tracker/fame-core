// SPDX-FileCopyrightText: 2024 German Aerospace Center <amiris@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.setup;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.junit.Test;
import de.dlr.gitlab.fame.service.InputManager;

public class FameRunnerTest {

	@Test
	public void loadAndDistributeSetup_forwardsGivenPath() {
		SetupManager setupManager = mock(SetupManager.class);
		String path = "SomePath";
		FameRunner.loadAndDistributeSetup(setupManager, path, null);
		verify(setupManager, times(1)).loadSetup(path);
	}

	@Test
	public void loadAndDistributeSetup_returnsSetup() {
		SetupManager setupManager = mock(SetupManager.class);
		Setup setup = mock(Setup.class);
		when(setupManager.distributeSetup()).thenReturn(setup);
		Setup result = FameRunner.loadAndDistributeSetup(setupManager, "", null);
		assert setup == result;
	}

	@Test
	public void loadAndDistributeInputData_forwardsGivenPath() {
		InputManager inputManager = mock(InputManager.class);
		String path = "SomePath";
		FameRunner.loadAndDistributeInputData(inputManager, path);
		verify(inputManager, times(1)).read(path);
	}

	@Test
	public void loadAndDistributeInputData_callsDistribute() {
		InputManager inputManager = mock(InputManager.class);
		FameRunner.loadAndDistributeInputData(inputManager, "");
		verify(inputManager, times(1)).distribute();
	}

	@Test
	public void loadAndDistributeInputData_returnsGivenInputManager() {
		InputManager inputManager = mock(InputManager.class);
		InputManager result = FameRunner.loadAndDistributeInputData(inputManager, "");
		assert inputManager == result;
	}
}
