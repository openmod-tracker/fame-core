package de.dlr.gitlab.fame.communication;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.ArrayList;
import org.apache.log4j.Logger;
import org.junit.Before;
import org.junit.Test;
import de.dlr.gitlab.fame.agent.Agent;
import de.dlr.gitlab.fame.communication.Constants.MessageContext;
import de.dlr.gitlab.fame.communication.message.ChannelAdmin;
import de.dlr.gitlab.fame.communication.message.DataItem;
import de.dlr.gitlab.fame.service.PostOffice;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;

public class ChannelTest {
	private Channel channel;
	private Agent mockedOwner;
	private Logger mockedLogger;
	private PostOffice mockedPostOffice;
	private final long ownerAgentId = 1701L;
	
	@Before
	public void setup() {
		this.mockedOwner = mock(Agent.class);
		when(mockedOwner.getId()).thenReturn(ownerAgentId);
		this.channel = new Channel(mockedOwner, MessageContext.NONE);
		
		this.mockedLogger =  mock(Logger.class);
		AccessPrivates.setPrivateField("logger", channel, mockedLogger);
		
		this.mockedPostOffice = mock(PostOffice.class);
		when(mockedOwner.getPostOffice()).thenReturn(mockedPostOffice);
	}
	
	@Test
	public void testSubscribe() {
		channel.subscribe(123L);
		@SuppressWarnings("unchecked")
		ArrayList<Long> subscribers = (ArrayList<Long>) AccessPrivates.getPrivateFieldOf("subscribers", channel);
		assertTrue(subscribers.contains(123L));
		
		channel.subscribe(123L);
		verify(mockedLogger).warn(anyString());
	}
	
	@Test
	public void testUnsubscribe() {
		@SuppressWarnings("unchecked")
		ArrayList<Long> subscribers = (ArrayList<Long>) AccessPrivates.getPrivateFieldOf("subscribers", channel);
		subscribers.add(123L);
		channel.unsubscribe(123L);
		assertTrue(!subscribers.contains(123L));
		
		channel.unsubscribe(123L);
		verify(mockedLogger).warn(anyString());
	}
	
	@Test
	public void testClose() {
		long[] receivers = new long[] {1, 5, 10};
		addSubscribers(receivers);
		channel.close();
		verify(mockedPostOffice).sendMessage(eq(ownerAgentId), eq(receivers[0]), eq(null), any(ChannelAdmin.class));
		verify(mockedPostOffice).sendMessage(eq(ownerAgentId), eq(receivers[1]), eq(null), any(ChannelAdmin.class));
		verify(mockedPostOffice).sendMessage(eq(ownerAgentId), eq(receivers[2]), eq(null), any(ChannelAdmin.class));
		@SuppressWarnings("unchecked")
		ArrayList<Long> subscribers = (ArrayList<Long>) AccessPrivates.getPrivateFieldOf("subscribers", channel);
		assertTrue(subscribers.isEmpty());
	}
	
	/** adds given subscribers to channel */
	private void addSubscribers(long[] receivers) {
		@SuppressWarnings("unchecked")
		ArrayList<Long> subscribers = (ArrayList<Long>) AccessPrivates.getPrivateFieldOf("subscribers", channel);
		for (long receiver: receivers) {
			subscribers.add(receiver);
		}		
	}
	
	@Test
	public void testPublish() {
		long[] receivers = new long[] {1, 5, 10};
		addSubscribers(receivers);

		DataItem[] dataItems = new DataItem[3];
		channel.publish(dataItems);
		verify(mockedPostOffice).sendMessage(ownerAgentId, receivers[0], null, dataItems);
		verify(mockedPostOffice).sendMessage(ownerAgentId, receivers[1], null, dataItems);
		verify(mockedPostOffice).sendMessage(ownerAgentId, receivers[2], null, dataItems);
	}
}