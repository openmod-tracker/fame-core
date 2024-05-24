// SPDX-FileCopyrightText: 2024 German Aerospace Center <amiris@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.setup;

import static de.dlr.gitlab.fame.testUtils.ExceptionTesting.assertThrowsFatalMessage;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.yaml.snakeyaml.Yaml;
import com.google.protobuf.ProtocolStringList;
import de.dlr.gitlab.fame.mpi.MpiManager;
import de.dlr.gitlab.fame.protobuf.Model.ModelData.JavaPackages;
import de.dlr.gitlab.fame.testUtils.LogChecker;
import de.dlr.gitlab.fame.testUtils.MpiMock;

public class SetupManagerTest {
	static final String EMPTY_SETUP_PATH = "./src/test/resources/inputData/emptySetup.yaml";

	private MpiManager mpiManager;
	private SetupManager setupManager;
	private Yaml yaml;
	private Setup setup;
	private JavaPackages packages;
	private LogChecker logChecker = new LogChecker(SetupManager.class);

	@Before
	public void setup() {
		mpiManager = MpiMock.newMockMpi();
		when(mpiManager.isInputOutputProcess()).thenReturn(true);
		yaml = mock(Yaml.class);
		setupManager = new SetupManager(mpiManager, yaml);
		setup = mock(Setup.class);
		when(yaml.loadAs(any(InputStream.class), any())).thenReturn(setup);
		packages = mock(JavaPackages.class);
		logChecker.clear();
	}

	@Test
	public void loadSetup_notRoot_noAction() {
		when(mpiManager.isInputOutputProcess()).thenReturn(false);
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
	public void updatePackageNames_noPackages_warns() {
		setupManager.loadSetup(EMPTY_SETUP_PATH);
		setupManager.updatePackageNames(null);
		logChecker.assertLogsContain(SetupManager.WARN_FAMEIO_OLD);
	}

	@Test
	public void updatePackageNames_packagesEmpty_warns() {
		setupManager.loadSetup(EMPTY_SETUP_PATH);
		ProtocolStringList emptyList = mock(ProtocolStringList.class);
		when(emptyList.isEmpty()).thenReturn(true);

		when(packages.getAgentList()).thenReturn(emptyList);
		when(packages.getDataItemList()).thenReturn(emptyList);
		setupManager.updatePackageNames(packages);
		logChecker.assertLogsContain(SetupManager.WARN_INPUT_PACKAGES_EMPTY);
	}

	@Test
	public void updatePackageNames_packagesInSetup_warns() {
		setupManager.loadSetup(EMPTY_SETUP_PATH);
		when(setup.getAgentPackages()).thenReturn(Arrays.asList("packageA"));
		when(setup.getMessagePackages()).thenReturn(Arrays.asList("packageB"));
		when(setup.getPortablePackages()).thenReturn(Arrays.asList("packageC"));
		setupManager.updatePackageNames(null);
		logChecker.assertLogsContain(SetupManager.WARN_DEPRECATED_PACKAGES);
	}

	@Test
	public void updatePackageNames_agentPackagesExist_throwsFatal() {
		setupManager.loadSetup(EMPTY_SETUP_PATH);
		when(setup.getAgentPackages()).thenReturn(Arrays.asList("packageA"));
		ProtocolStringList notEmptyList = mock(ProtocolStringList.class);
		when(notEmptyList.isEmpty()).thenReturn(false);
		when(packages.getAgentList()).thenReturn(notEmptyList);
		assertThrowsFatalMessage(SetupManager.ERR_DOUBLE_DEFINITION, () -> setupManager.updatePackageNames(packages));
	}

	@Test
	public void updatePackageNames_agentPackagesOnly_updateSetup() {
		setupManager.loadSetup(EMPTY_SETUP_PATH);
		List<String> emptyList = new ArrayList<String>();
		when(setup.getAgentPackages()).thenReturn(emptyList);
		when(setup.getMessagePackages()).thenReturn(emptyList);
		when(setup.getPortablePackages()).thenReturn(emptyList);
		ProtocolStringList agentList = mockNonEmptyProtoList();
		ProtocolStringList messageList = mockNonEmptyProtoList();
		ProtocolStringList portableList = mockNonEmptyProtoList();
		when(packages.getAgentList()).thenReturn(agentList);
		when(packages.getDataItemList()).thenReturn(messageList);
		when(packages.getPortableList()).thenReturn(portableList);
		
		setupManager.updatePackageNames(packages);
		
		verify(setup, times(1)).setAgentPackages(agentList);
		verify(setup, times(1)).setMessagePackages(messageList);
		verify(setup, times(1)).setPortablePackages(portableList);
	}

	/** mocks a non-empty {@link ProtocolStringList} */
	private ProtocolStringList mockNonEmptyProtoList() {
		ProtocolStringList list = mock(ProtocolStringList.class);
		when(list.isEmpty()).thenReturn(false);
		return list;
	}
}
