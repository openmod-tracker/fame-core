package de.dlr.gitlab.fame.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import org.apache.log4j.Logger;
import org.junit.Before;
import org.junit.Test;
import de.dlr.gitlab.fame.agent.Agent;
import de.dlr.gitlab.fame.agent.AgentDummy;
import de.dlr.gitlab.fame.agent.ChannelManager;
import de.dlr.gitlab.fame.agent.input.InputParameters;
import de.dlr.gitlab.fame.mpi.MpiManager;
import de.dlr.gitlab.fame.protobuf.Input.InputData.AgentDao;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;

public class AgentBuilderTest {
	private AgentBuilder agentBuilder;
	private MpiManager mockMpiManager;
	private Logger mockedLogger;
	private LocalServices mockedServices;

	@Before
	public void beforeEachTest() {
		this.mockMpiManager = mock(MpiManager.class);
		this.mockedServices = mock(LocalServices.class);
		this.agentBuilder = new AgentBuilder(mockMpiManager, new ArrayList<>(), null, mockedServices);
		this.mockedLogger = mock(Logger.class);
		AccessPrivates.setPrivateField("logger", agentBuilder, mockedLogger);
	}

	@Test
	public void testBuildAgentOnThisProcess() {
		when(mockMpiManager.getRank()).thenReturn(1);
		when(mockMpiManager.getProcessCount()).thenReturn(5);
		this.agentBuilder = new AgentBuilder(mockMpiManager, new ArrayList<>(), null, null);
		
		assertTrue((boolean) AccessPrivates.callPrivateMethodOn("buildAgentOnThisProcess", agentBuilder, 11));
		assertTrue((boolean) AccessPrivates.callPrivateMethodOn("buildAgentOnThisProcess", agentBuilder, 21));
		assertTrue((boolean) AccessPrivates.callPrivateMethodOn("buildAgentOnThisProcess", agentBuilder, 1));
		assertFalse((boolean) AccessPrivates.callPrivateMethodOn("buildAgentOnThisProcess", agentBuilder, 2));
		assertFalse((boolean) AccessPrivates.callPrivateMethodOn("buildAgentOnThisProcess", agentBuilder, 9));
		assertFalse((boolean) AccessPrivates.callPrivateMethodOn("buildAgentOnThisProcess", agentBuilder, 13));
	}

	@Test
	public void testGetClassFor() {
		Class<?> clas = (Class<?>) AccessPrivates.callPrivateMethodOn("getClassFor", agentBuilder, "AgentDummy");
		assertEquals(AgentDummy.class, clas);
	}

	@Test
	public void testGetClassForFailUnknown() {
		try {
			AccessPrivates.callPrivateMethodOn("getClassFor", agentBuilder, "AXAXAX");
			fail("Exception expected.");
		} catch (RuntimeException e) {
			assertEquals("\"AXAXAX\" is not a valid agent class name.", e.getMessage());
		}
	}

	@Test
	public void testGetConstructorFor() throws NoSuchMethodException, SecurityException {
		Constructor<?> constructor = (Constructor<?>) AccessPrivates.callPrivateMethodOn("getConstructorFor", agentBuilder,
				AgentDummy.class);
		assertEquals(AgentDummy.class.getConstructor(InputParameters.class), constructor);
	}

	@Test
	public void testGetConstructorForFailWrongClass() {
		try {
			AccessPrivates.callPrivateMethodOn("getConstructorFor", agentBuilder, ChannelManager.class);
			fail("Exception expected.");
		} catch (RuntimeException e) {
			assertEquals("Constructor (InputParameters) not found for class " + ChannelManager.class.getSimpleName(),
					e.getMessage());
		}
	}

	@Test
	public void testCreateAgentFromConfig() {
		AgentDao dao = AgentDao.newBuilder().setId(0L).setClassName("AgentDummy").build();
		Agent agent = (Agent) AccessPrivates.callPrivateMethodOn("createAgentFromConfig", agentBuilder, dao);
		assertTrue(agent instanceof AgentDummy);
	}

	@Test
	public void testInstantiate() throws NoSuchMethodException, SecurityException {
		Constructor<?> constructor = AgentDummy.class.getConstructor(InputParameters.class);
		AgentDao dao = AgentDao.newBuilder().setId(0L).setClassName("Irrelevant").build();
		Agent agent = (Agent) AccessPrivates.callPrivateMethodOn("instantiate", agentBuilder, constructor, dao);
		assertTrue(agent instanceof AgentDummy);
	}

	@Test
	public void testInstantiateFail() throws NoSuchMethodException, SecurityException {
		Constructor<?> constructor = AgentBuilderTest.class.getDeclaredConstructor();
		AgentDao dao = AgentDao.newBuilder().setId(0L).setClassName("Irrelevant").build();
		try {
			AccessPrivates.callPrivateMethodOn("instantiate", agentBuilder, constructor, dao);
			fail("Exception expected.");
		} catch (RuntimeException e) {
			assertEquals("Could not create Agent! Could not instantiate class Irrelevant", e.getMessage());
		}
	}

	@Test
	public void testCreateAgentsFromConfig() {
		when(mockMpiManager.getRank()).thenReturn(0);
		when(mockMpiManager.getProcessCount()).thenReturn(2);
		this.agentBuilder = new AgentBuilder(mockMpiManager, new ArrayList<>(), null, mockedServices);
		
		List<AgentDao> agentConfigs = new ArrayList<>();
		for (int i = 0; i < 10; i++) {
			AgentDao dao = AgentDao.newBuilder().setId((long) i).setClassName("AgentDummy").build();
			agentConfigs.add(dao);
		}
		agentBuilder.createAgentsFromConfig(agentConfigs);
		verify(mockedLogger, times(5)).info(anyString());
	}
}