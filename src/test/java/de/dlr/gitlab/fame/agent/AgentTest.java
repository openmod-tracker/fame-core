package de.dlr.gitlab.fame.agent;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.ArrayList;
import java.util.Random;
import org.apache.log4j.Logger;
import org.junit.Before;
import org.junit.Test;
import de.dlr.gitlab.fame.agent.Agent.WarmUpStatus;
import de.dlr.gitlab.fame.agent.input.DataProvider;
import de.dlr.gitlab.fame.communication.Constants.MessageContext;
import de.dlr.gitlab.fame.communication.Contract;
import de.dlr.gitlab.fame.communication.message.DataItem;
import de.dlr.gitlab.fame.protobuf.Input.InputData.AgentDao;
import de.dlr.gitlab.fame.service.LocalServices;
import de.dlr.gitlab.fame.service.output.BufferManager;
import de.dlr.gitlab.fame.service.output.OutputBuffer;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;
import de.dlr.gitlab.fame.time.TimeStamp;

public class AgentTest {
	private enum OutputColumns {
		DummyEntry
	};

	private class DummyAgent extends Agent {
		public boolean warmedUp = false;

		public DummyAgent(AgentDao dao, LocalServices services) {
			super(new DataProvider(dao, null, services));
		}

		@Override
		protected WarmUpStatus warmUp(TimeStamp t) {
			warmedUp = true;
			return WarmUpStatus.COMPLETED;
		}
	}

	private DummyAgent agent;
	private ChannelManager mockChannelManager;
	private ContractManager mockContractManager;
	private ActionManager mockActionManager;
	private MessageManager mockMessageManager;
	private LocalServices mockLocalServices;
	private long id = 12L;
	private Logger logger;

	@Before
	public void setup() {
		AgentDao agentDaoMock = mock(AgentDao.class);
		when(agentDaoMock.getId()).thenReturn(id);
		mockLocalServices = mock(LocalServices.class);
		agent = new DummyAgent(agentDaoMock, mockLocalServices);

		mockChannelManager = mock(ChannelManager.class);
		AccessPrivates.setPrivateField("channelManager", agent, mockChannelManager);
		logger = mock(Logger.class);
		AccessPrivates.setPrivateField("logger", agent, logger);
		mockContractManager = mock(ContractManager.class);
		AccessPrivates.setPrivateField("contractManager", agent, mockContractManager);
		mockActionManager = mock(ActionManager.class);
		AccessPrivates.setPrivateField("actionManager", agent, mockActionManager);
		mockMessageManager = mock(MessageManager.class);
		AccessPrivates.setPrivateField("messageManager", agent, mockMessageManager);
	}

	@Test
	public void testToString() {
		assertEquals("Agent(DummyAgent, " + id + ")", agent.toString());
	}

	@Test
	public void testOpenChannel() {
		agent.openChannel(MessageContext.NONE);
		verify(mockChannelManager, times(1)).openChannel(MessageContext.NONE);
	}

	@Test
	public void testCloseChannel() {
		agent.closeChannel(MessageContext.NONE);
		verify(mockChannelManager, times(1)).closeChannel(MessageContext.NONE);
	}

	@Test
	public void testGetId() {
		assertEquals(id, agent.getId());
	}

	@Test
	public void testOutput() {
		BufferManager mockManager = mock(BufferManager.class);
		OutputBuffer mockBuffer = mock(OutputBuffer.class);
		when(mockManager.createBuffer(DummyAgent.class, id)).thenReturn(mockBuffer);
		agent.createOutputBuffer(mockManager);
		agent.store(OutputColumns.DummyEntry, 15.5);
		verify(mockBuffer, times(1)).store(OutputColumns.DummyEntry, 15.5);
	}

	@Test
	public void testNow() {
		TimeStamp time = new TimeStamp(76L);
		when(mockLocalServices.getCurrentTime()).thenReturn(time);
		assertEquals(time, agent.now());
	}

	@Test
	public void testGetNextRandom() {
		Random rng = mock(Random.class);
		when(mockLocalServices.getNewRandomNumberGeneratorForAgent(id)).thenReturn(rng);
		Random result = agent.getNextRandomNumberGenerator();
		assertEquals(rng, result);
	}

	@Test
	public void testExecuteWarmUpAndReportNeed() {
		TimeStamp currentTime = new TimeStamp(0);
		assertEquals(WarmUpStatus.COMPLETED, agent.executeWarmUp(currentTime));
		assertTrue(agent.warmedUp);
	}

	@Test
	public void testSendMessageToNoPayload() {
		long receiver = 88L;
		agent.sendMessageTo(receiver);
		verify(mockLocalServices).sendMessage(eq(id), eq(receiver), eq(null), any(DataItem[].class));
	}

	@Test
	public void testAddContract() {
		Contract contract = mock(Contract.class);
		agent.addContract(contract);
		verify(mockContractManager, times(1)).addContract(contract);
		verify(mockMessageManager, times(1)).registerContract(contract);
	}

	@Test
	public void executeActionsNoFollowUp() {
		TimeStamp time = new TimeStamp(666);
		when(mockLocalServices.getCurrentTime()).thenReturn(time);
		mockContractManagerReturn();
		agent.executeActions(new ArrayList<>());
		verify(logger).info(contains(Agent.INFO_NO_FOLLOW_UP));
		verify(mockLocalServices, times(0)).addActionAt(any(), any());
	}

	private void mockContractManagerReturn(PlannedAction... actions) {
		ArrayList<PlannedAction> actionList = new ArrayList<>();
		for (PlannedAction action : actions) {
			actionList.add(action);
		}
		when(mockContractManager.updateAndGetNextContractActions(any())).thenReturn(actionList);
	}

	@Test
	public void executeActionsWithFollowUp() {
		TimeStamp time = new TimeStamp(666);
		when(mockLocalServices.getCurrentTime()).thenReturn(time);
		PlannedAction mockActionA = mock(PlannedAction.class);
		PlannedAction mockActionB = mock(PlannedAction.class);
		mockContractManagerReturn(mockActionA, mockActionB);
		agent.executeActions(new ArrayList<>());
		verify(logger, times(0)).info(contains(Agent.INFO_NO_FOLLOW_UP));
		verify(mockLocalServices, times(1)).addActionAt(agent, mockActionA);
		verify(mockLocalServices, times(1)).addActionAt(agent, mockActionB);
	}
}