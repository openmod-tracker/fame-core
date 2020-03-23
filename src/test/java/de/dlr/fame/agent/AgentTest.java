package de.dlr.fame.agent;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.util.ArrayList;
import org.apache.log4j.Logger;
import org.junit.Before;
import org.junit.Test;
import de.dlr.fame.agent.Agent.WarmUpStatus;
import de.dlr.fame.communication.Constants.MessageContext;
import de.dlr.fame.communication.Contract;
import de.dlr.fame.protobuf.Input.InputData.AgentDao;
import de.dlr.fame.service.PostOffice;
import de.dlr.fame.service.Scheduler;
import de.dlr.fame.service.output.OutputBuffer;
import de.dlr.fame.testUtils.AccessPrivates;
import de.dlr.fame.time.TimeStamp;

public class AgentTest {
	private enum OutputColumns {
		DummyEntry
	};

	private enum Reason {
		None
	};

	private class DummyAgent extends Agent {
		public boolean warmedUp = false;

		public DummyAgent(AgentDao dao) {
			super(new InputParameters(dao, null));
		}

		@Override
		protected WarmUpStatus warmUp(TimeStamp t) {
			warmedUp = true;
			return WarmUpStatus.COMPLETED;
		}
	}

	private DummyAgent agent;
	private PostOffice mockPostOffice;
	private ChannelManager mockChannelManager;
	private ContractManager mockContractManager;
	private ActionManager mockActionManager;
	private MessageManager mockMessageManager;
	private long id = 12L;
	private Logger logger;

	@Before
	public void setup() {
		AgentDao agentDao = AgentDao.newBuilder().setId(id).setClassName("DummyAgent").build();
		this.agent = new DummyAgent(agentDao);
		mockPostOffice = mock(PostOffice.class);
		agent.setPostOffice(mockPostOffice);
		this.mockChannelManager = mock(ChannelManager.class);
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
	public void testSetGetPostOffice() {
		PostOffice mockPostOffice = mock(PostOffice.class);
		agent.setPostOffice(mockPostOffice);
		assertEquals(mockPostOffice, agent.getPostOffice());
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
	public void testStore() {
		OutputBuffer mockOutputBuffer = mock(OutputBuffer.class);
		AccessPrivates.setPrivateField("outputBuffer", agent, mockOutputBuffer);
		agent.store(OutputColumns.DummyEntry, 15.5);
		verify(mockOutputBuffer, times(1)).store(OutputColumns.DummyEntry, 15.5);
	}

	@Test
	public void testSetScheduler() {
		Scheduler mockScheduler = mock(Scheduler.class);
		agent.setScheduler(mockScheduler);
		Scheduler foundScheduler = (Scheduler) AccessPrivates.getPrivateFieldOf("scheduler", agent);
		assertEquals(mockScheduler, foundScheduler);
	}

	@Test
	public void testExecuteWarmUpAndReportNeed() {
		TimeStamp currentTime = new TimeStamp(0);
		assertEquals(WarmUpStatus.COMPLETED, agent.executeWarmUp(currentTime));
		assertTrue(agent.warmedUp);
	}

	@Test
	public void testTransmitPlannedActionsToSchedulerNoActions() {
		TimeStamp timeStamp = new TimeStamp(111L);
		AccessPrivates.callMethodOfClassXOnY("transmitPlannedActionsToScheduler", Agent.class, agent, timeStamp);
		verify(logger).info(timeStamp + ":: Action of " + agent + " schedules no direct subsequent action.");
	}

	@Test
	public void testTransmitPlannedActionsToScheduler() {
		@SuppressWarnings("unchecked")
		ArrayList<PlannedAction> nextPlannedActions = (ArrayList<PlannedAction>) AccessPrivates
			.getPrivateFieldOf("nextPlannedActions", agent);
		TimeStamp timeStamp = new TimeStamp(111L);
		PlannedAction action = new PlannedAction(timeStamp, Reason.None);
		nextPlannedActions.add(action);

		Scheduler mockScheduler = mock(Scheduler.class);
		agent.setScheduler(mockScheduler);
		AccessPrivates.callMethodOfClassXOnY("transmitPlannedActionsToScheduler", Agent.class, agent, timeStamp);
		verify(mockScheduler).addSingleActionAt(agent, action.getTimeStamp(), action.getSchedulingReasons());
		assertTrue(nextPlannedActions.isEmpty());
	}

	@Test
	public void testAddContract() {
		Contract contract = mock(Contract.class);
		agent.addContract(contract);
		verify(mockContractManager, times(1)).addContract(contract);
		verify(mockMessageManager, times(1)).registerContract(contract);
	}
}