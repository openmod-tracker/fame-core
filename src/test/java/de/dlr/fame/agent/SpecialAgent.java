package de.dlr.fame.agent;

import java.util.ArrayList;
import java.util.Random;
import de.dlr.fame.agent.exception.FieldNotFoundException;
import de.dlr.fame.agent.input.InputParameters;
import de.dlr.fame.agent.input.InputParameters.InputParameter;
import de.dlr.fame.agent.exception.MissingSeriesException;
import de.dlr.fame.agent.exception.WrongFieldTypeException;
import de.dlr.fame.communication.message.Message;
import de.dlr.fame.communication.message.Signal;
import de.dlr.fame.data.TimeSeries;
import de.dlr.fame.service.output.Buffer;
import de.dlr.fame.time.TimeStamp;

/**
 * Dummy implementation of an agent for testing purposes
 * 
 * @author Christoph Schimeczek
 */
public class SpecialAgent extends Agent {
	private enum InputField implements InputParameter {DummySeries};
	protected enum Columns {TestColumnA, TestColumnB};
	private TimeSeries dummySeries;

	/** total number of agents in the simulation */
	public static final int AGENT_COUNT = 4;
	/** number of messages sent per action of each agent */
	public static final int MESSAGE_COUNT = 5;
	private long targetId;
	
	public SpecialAgent(InputParameters param) {
		super(param);
		Random random = new Random(getId());
		this.targetId = random.nextInt(AGENT_COUNT);
		try {
			this.dummySeries = param.getTimeSeries(InputField.DummySeries);
		} catch (FieldNotFoundException | WrongFieldTypeException | MissingSeriesException e) {
			e.printStackTrace();
			throw new RuntimeException(e.getMessage());
		}
	}

	/** sends {@link #MESSAGE_COUNT} messages to a random target agent, stores 2 values in its {@link Buffer} */
	public void execute(TimeStamp currentTime, ArrayList<Message> incomingMessages) {
		for (int i = 0; i < MESSAGE_COUNT; i++) {
			sendMessageTo(targetId, new Signal(0));
		}
		store(Columns.TestColumnA, targetId);
		store(Columns.TestColumnB, 1);
	}
	
	public TimeSeries getDummySeries() {
		return dummySeries;
	}
}