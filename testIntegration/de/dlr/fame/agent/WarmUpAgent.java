package de.dlr.fame.agent;

import static org.mockito.Mockito.mock;
import java.util.ArrayList;
import de.dlr.fame.agent.input.InputParameters;
import de.dlr.fame.communication.message.Message;
import de.dlr.gitlab.fame.protobuf.Input.InputData.AgentDao;
import de.dlr.fame.service.LocalServices;
import de.dlr.fame.time.TimeStamp;

public class WarmUpAgent extends Agent {
	private final int neededWarmUpRounds;
	private int currentNumberOfWarmUpRounds = 0;
	
	public WarmUpAgent(AgentDao dao, int neededWarmUpRounds) {
		super(new InputParameters(dao, null, mock(LocalServices.class)));
		this.neededWarmUpRounds = neededWarmUpRounds;
	}

	protected void execute(TimeStamp currentTime, ArrayList<Message> incomingMessages) {}
	
	@Override
	protected WarmUpStatus warmUp(TimeStamp t) {
		currentNumberOfWarmUpRounds++;
		if (currentNumberOfWarmUpRounds >= neededWarmUpRounds) {
			return WarmUpStatus.COMPLETED;
		} else {
			return WarmUpStatus.INCOMPLETE;
		}
	}
	
	public boolean warmUpPerformedAsNeeded() {
		return currentNumberOfWarmUpRounds == neededWarmUpRounds;
	}
}