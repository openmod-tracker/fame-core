package de.dlr.gitlab.fame.communication.stats;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.junit.Before;
import org.junit.Test;
import de.dlr.gitlab.fame.protobuf.Agent.ProtoMessage;

public class FullTrackingTest {

	private FullTracking tracking;

	@Before
	public void setUp() {
		tracking = new FullTracking();
	}

	@Test
	public void getStatsJson_noData_returnsValidJson() {
		String result = tracking.getStatsJson();
		String expected = String.format("{%s:{},%s:{}}", FullTracking.KEY_COUNT, FullTracking.KEY_SIZE);
		assert expected.equals(result);
	}

	@Test
	public void assessMessage_firstMessage_inialisesSenderReceiverPairs() {
		tracking.assessMessage(createProtoMessage(1, 2, 0));
		String result = tracking.getStatsJson();
		assert result.contains(FullTracking.KEY_COUNT + ":{\"1\":{\"2\":1}}");
		assert result.contains(FullTracking.KEY_SIZE + ":{\"1\":{\"2\":0}}");
	}

	@Test
	public void assessMessage_firstMessage_addsOneMoreMessageToCounts() {
		tracking.assessMessage(createProtoMessage(1, 2, 0));
		tracking.assessMessage(createProtoMessage(1, 2, 0));
		String result = tracking.getStatsJson();
		assert result.contains(FullTracking.KEY_COUNT + ":{\"1\":{\"2\":2}}");
	}

	@Test
	public void assessMessage_firstMessage_cumulatesSizes() {
		tracking.assessMessage(createProtoMessage(1, 2, 5));
		tracking.assessMessage(createProtoMessage(1, 2, 15));
		String result = tracking.getStatsJson();
		assert result.contains(FullTracking.KEY_SIZE + ":{\"1\":{\"2\":20}}");
	}

	/** @return mocked ProtoMessage with senderId, receiverId and given SerialisedSize */
	private ProtoMessage createProtoMessage(long senderId, long receiverId, int sizeInBytes) {
		ProtoMessage message = mock(ProtoMessage.class);
		when(message.getSenderId()).thenReturn(senderId);
		when(message.getReceiverId()).thenReturn(receiverId);
		when(message.getSerializedSize()).thenReturn(sizeInBytes);
		return message;
	}
}
