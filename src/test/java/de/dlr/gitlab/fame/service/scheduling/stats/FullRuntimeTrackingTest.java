package de.dlr.gitlab.fame.service.scheduling.stats;

import static de.dlr.gitlab.fame.testUtils.ExceptionTesting.assertThrowsFatalMessage;
import org.junit.Before;
import org.junit.Test;

public class FullRuntimeTrackingTest {

	private RuntimeTracking runtimeTracking;
	private long callCounter;

	@Before
	public void setUp() {
		runtimeTracking = new FullRuntimeTracking(this::mockTimer);
		callCounter = 0L;
	}

	/** mocks calls to a time: returns values increased by one per each call */
	private long mockTimer() {
		return callCounter++;
	}

	@Test
	public void startActionsforAgent_startedTwice_raises() {
		runtimeTracking.startActionsForAgent(0L);
		assertThrowsFatalMessage(FullRuntimeTracking.ERR_NOT_ENDED, () -> runtimeTracking.startActionsForAgent(0L));
	}

	@Test
	public void endCurrentActions_endedTwice_raises() {
		runtimeTracking.startActionsForAgent(0L);
		runtimeTracking.endCurrentActions();
		assertThrowsFatalMessage(FullRuntimeTracking.ERR_NOT_STARTED, () -> runtimeTracking.endCurrentActions());
	}

	@Test
	public void oneAgent_oneCall_logged() {
		runtimeTracking.startActionsForAgent(0L);
		runtimeTracking.endCurrentActions();
		runtimeTracking.endTick();
		String result = runtimeTracking.getStatsJson();
		assert result.contains(FullRuntimeTracking.KEY + ":{0:{0:1}}");
	}

	@Test
	public void oneAgent_twoCalls_addedUp() {
		runtimeTracking.startActionsForAgent(0L);
		runtimeTracking.endCurrentActions();
		runtimeTracking.startActionsForAgent(0L);
		runtimeTracking.endCurrentActions();
		runtimeTracking.endTick();
		String result = runtimeTracking.getStatsJson();
		assert result.contains(FullRuntimeTracking.KEY + ":{0:{0:2}}");
	}

	@Test
	public void twoAgents_oneTick_oneCallEach_overlap() {
		runtimeTracking.startActionsForAgent(0L);
		runtimeTracking.endCurrentActions();
		runtimeTracking.startActionsForAgent(1L);
		runtimeTracking.endCurrentActions();
		runtimeTracking.endTick();
		String result = runtimeTracking.getStatsJson();
		assert result.contains(FullRuntimeTracking.KEY + ":{0:{0:1, 1:1}, 1:{0:1, 1:1}}");
	}

	@Test
	public void twoAgents_twoTicks_oneCallEach_noOverlap() {
		runtimeTracking.startActionsForAgent(0L);
		runtimeTracking.endCurrentActions();
		runtimeTracking.endTick();
		runtimeTracking.startActionsForAgent(1L);
		runtimeTracking.endCurrentActions();
		runtimeTracking.endTick();
		String result = runtimeTracking.getStatsJson();
		assert result.contains(FullRuntimeTracking.KEY + ":{0:{0:1}, 1:{1:1}}");
	}

	@Test
	public void twoAgents_twoTicks_twoCallsEach_addedUp() {
		runtimeTracking.startActionsForAgent(0L);
		runtimeTracking.endCurrentActions();
		runtimeTracking.startActionsForAgent(1L);
		runtimeTracking.endCurrentActions();
		runtimeTracking.endTick();
		runtimeTracking.startActionsForAgent(0L);
		runtimeTracking.endCurrentActions();
		runtimeTracking.startActionsForAgent(1L);
		runtimeTracking.endCurrentActions();
		runtimeTracking.endTick();
		String result = runtimeTracking.getStatsJson();
		assert result.contains(FullRuntimeTracking.KEY + ":{0:{0:2, 1:2}, 1:{0:2, 1:2}}");
	}
}
