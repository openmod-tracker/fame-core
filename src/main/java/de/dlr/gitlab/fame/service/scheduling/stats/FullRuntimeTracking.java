package de.dlr.gitlab.fame.service.scheduling.stats;

import java.util.HashMap;

public class FullRuntimeTracking implements RuntimeTracking {
	static final String KEY = "\"ActionOverlapInNs\"";

	private long actionStartTime;
	private long actingAgent;

	private HashMap<Long, Long> durationTotalInTickPerAgent = new HashMap<>();
	private HashMap<Long, HashMap<Long, Long>> durationOverlapBetweenAgents = new HashMap<>();

	@Override
	public void startActionsForAgent(long agentId) {
		actingAgent = agentId;
		actionStartTime = System.nanoTime();
	}

	@Override
	public void endCurrentActions() {
		long actionDuration = System.nanoTime() - actionStartTime;
		durationTotalInTickPerAgent.compute(actingAgent, (__, v) -> (v == null) ? actionDuration : v + actionDuration);
	}

	@Override
	public void endTick() {
		for (Long agentA : durationTotalInTickPerAgent.keySet()) {
			for (Long agentB : durationTotalInTickPerAgent.keySet()) {
				long overlap = Math.min(durationTotalInTickPerAgent.get(agentA), durationTotalInTickPerAgent.get(agentB));
				durationOverlapBetweenAgents.putIfAbsent(agentA, new HashMap<>());
				HashMap<Long, Long> overlapsWithOthers = durationOverlapBetweenAgents.get(agentA);
				overlapsWithOthers.compute(agentB, (__, v) -> (v == null) ? overlap : v + overlap);
			}
		}
		durationTotalInTickPerAgent.clear();
	}

	@Override
	public String getStatsJson() {
		return "{" + KEY + ":" + durationOverlapBetweenAgents.toString().replace("=", ":") + "}";
	}
}
