// SPDX-FileCopyrightText: 2024 German Aerospace Center <fame@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import de.dlr.gitlab.fame.agent.Agent;
import de.dlr.gitlab.fame.agent.input.DataProvider;
import de.dlr.gitlab.fame.communication.message.DataItem;
import de.dlr.gitlab.fame.communication.message.Message;
import de.dlr.gitlab.fame.communication.message.MessageBuilder;
import de.dlr.gitlab.fame.communication.message.dataItemsA.DummyDataItem;
import de.dlr.gitlab.fame.communication.stats.CommTracking;
import de.dlr.gitlab.fame.communication.transfer.Portable;
import de.dlr.gitlab.fame.communication.transfer.portablesA.DummyPortableEmpty;
import de.dlr.gitlab.fame.mpi.Constants.Tag;
import de.dlr.gitlab.fame.mpi.MpiManager;
import de.dlr.gitlab.fame.protobuf.Agent.ProtoMessage;
import de.dlr.gitlab.fame.protobuf.Input.InputData.AgentDao;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle.Builder;
import de.dlr.gitlab.fame.protobuf.Mpi.MpiMessage;
import de.dlr.gitlab.fame.protobuf.Services.AddressBook;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;
import de.dlr.gitlab.fame.testUtils.MpiMock;

public class PostOfficeTest {
	private static final int MY_RANK = 0;
	private static final int PROCESS_COUNT = 2;

	private PostOffice postOffice;
	private MpiManager mockMpi;
	private MessageBuilder messageBuilder;
	private CommTracking commTracking;

	public class DummyAgent extends Agent {
		public DummyAgent(AgentDao dao) {
			super(new DataProvider(dao, null, mock(LocalServices.class)));
		}
	}

	@Before
	public void setUp() {
		mockMpi();
		messageBuilder = mock(MessageBuilder.class);
		commTracking = mock(CommTracking.class);
		postOffice = new PostOffice(mockMpi, messageBuilder, commTracking);

		when(messageBuilder.setSenderId(any(Long.class))).thenReturn(messageBuilder);
		when(messageBuilder.setReceiverId(any(Long.class))).thenReturn(messageBuilder);
		when(messageBuilder.add(any(DataItem.class))).thenReturn(messageBuilder);
		when(messageBuilder.add(any(Portable.class))).thenReturn(messageBuilder);

		Message message = mock(Message.class);
		when(messageBuilder.build()).thenReturn(message);

		AccessPrivates.callPrivateStaticMethod("setDataItemClasses", DataItem.class, new Class<?>[] {List.class},
				Arrays.asList(""));
	}

	private void mockMpi() {
		mockMpi = MpiMock.newMockMpi();
		when(mockMpi.getProcessCount()).thenReturn(PROCESS_COUNT);
		when(mockMpi.getRank()).thenReturn(MY_RANK);
	}

	@Test
	public void sendMessage_clearsMessageBuilderFirst() {
		postOffice.sendMessage(0L, 1L, null);
		InOrder inOrder = inOrder(messageBuilder);
		inOrder.verify(messageBuilder).clear();
		inOrder.verify(messageBuilder).setSenderId(any(Long.class));
	}

	@Test
	public void sendMessage_addsSenderAndReceiver() {
		postOffice.sendMessage(0L, 1L, null);
		verify(messageBuilder).setSenderId(0L);
		verify(messageBuilder).setReceiverId(1L);
	}

	@Test
	public void sendMessage_withDataItem_addsDataItem() {
		DataItem dummyItem = new DummyDataItem();
		postOffice.sendMessage(0L, 1L, null, dummyItem);
		verify(messageBuilder).add(dummyItem);
	}

	@Test
	public void sendMessage_withPortable_addsPortable() {
		Portable dummyPortable = new DummyPortableEmpty();
		postOffice.sendMessage(2L, 13L, dummyPortable);
		verify(messageBuilder).add(dummyPortable);
	}

	@Test
	public void clearPostBoxesBuilders_clearsBuilders() {
		@SuppressWarnings("unchecked") ArrayList<MpiMessage.Builder> postBoxesBuilders = (ArrayList<MpiMessage.Builder>) AccessPrivates
				.getPrivateFieldOf("postBoxBuilders", postOffice);
		postBoxesBuilders.get(0).addMessages(ProtoMessage.newBuilder().setSenderId(1L).setReceiverId(2L));
		postBoxesBuilders.get(1).addMessages(ProtoMessage.newBuilder().setSenderId(1L).setReceiverId(2L));
		AccessPrivates.callPrivateMethodOn("clearPostBoxesBuilders", postOffice);
		assertEquals(0, postBoxesBuilders.get(0).getMessagesCount());
		assertEquals(0, postBoxesBuilders.get(1).getMessagesCount());
	}

	@SuppressWarnings("unchecked")
	@Test
	public void sortMessagesByPostOffice() {
		ArrayList<ProtoMessage> messageHeap = (ArrayList<ProtoMessage>) AccessPrivates.getPrivateFieldOf("messageHeap",
				postOffice);
		ProtoMessage.Builder builder = ProtoMessage.newBuilder();
		messageHeap.add(builder.clear().setSenderId(99L).setReceiverId(0L).build());
		messageHeap.add(builder.clear().setSenderId(99L).setReceiverId(1L).build());
		messageHeap.add(builder.clear().setSenderId(99L).setReceiverId(2L).build());

		HashMap<Long, Integer> processIdByAgent = (HashMap<Long, Integer>) AccessPrivates
				.getPrivateFieldOf("processIdByAgent", postOffice);
		processIdByAgent.put(0L, 0);
		processIdByAgent.put(1L, 1);
		processIdByAgent.put(2L, 0);

		AccessPrivates.callPrivateMethodOn("sortMessagesByPostOffice", postOffice);
		ArrayList<MpiMessage.Builder> postBoxBuilders = (ArrayList<MpiMessage.Builder>) AccessPrivates.getPrivateFieldOf("postBoxBuilders",
				postOffice);
		assertEquals(2, postBoxBuilders.get(0).getMessagesCount());
		assertEquals(1, postBoxBuilders.get(1).getMessagesCount());
	}

	@SuppressWarnings("unchecked")
	@Test
	public void buildPostBoxes() {
		ArrayList<MpiMessage.Builder> postBoxBuilders = (ArrayList<MpiMessage.Builder>) AccessPrivates.getPrivateFieldOf(
				"postBoxBuilders", postOffice);
		for (var builder : postBoxBuilders) {
			builder.clear();
		}
		ArrayList<Bundle> postBoxes = (ArrayList<Bundle>) AccessPrivates.getPrivateFieldOf("postBoxes", postOffice);
		postBoxBuilders.get(0).addMessages(ProtoMessage.newBuilder().setSenderId(99L).setReceiverId(0L));
		postBoxBuilders.get(0).addMessages(ProtoMessage.newBuilder().setSenderId(99L).setReceiverId(2L));
		postBoxBuilders.get(1).addMessages(ProtoMessage.newBuilder().setSenderId(99L).setReceiverId(1L));

		AccessPrivates.callPrivateMethodOn("buildPostBoxes", postOffice);
		assertEquals(1, postBoxes.get(0).getMessagesCount());
		assertEquals(1, postBoxes.get(1).getMessagesCount());
		assertEquals(2, postBoxes.get(0).getMessages(0).getMessagesCount());
		assertEquals(1, postBoxes.get(1).getMessages(0).getMessagesCount());
	}

	@Test
	public void isLocalAgent_noneRegistered_returnsFalse() {
		assertFalse(postOffice.isLocalAgent(5L));
	}

	@Test
	public void isLocalAgent_agentMissing_returnsFalse() {
		registerAgents(11L);
		assertFalse(postOffice.isLocalAgent(5L));
	}

	/** registers any amount of mocked agents with given IDs */
	private void registerAgents(Long first, Long... agentIds) {
		Agent mockAgent = mock(Agent.class);
		when(mockAgent.getId()).thenReturn(first, agentIds);
		for (int i = 0; i < agentIds.length + 1; i++) {
			postOffice.registerAgent(mockAgent);
		}
	}

	@Test
	public void isLocalAgent_agentRegistered_returnsTrue() {
		registerAgents(1L, 5L, 11L);
		assertTrue(postOffice.isLocalAgent(5L));
	}

	@Test
	public void testUpdateAddressBook() {
		Bundle.Builder bundleBuilder = Bundle.newBuilder();
		AddressBook.Builder builder = AddressBook.newBuilder();
		bundleBuilder.addMessages(
				MpiMessage.newBuilder().setAddressBook(builder.addAgentIds(11L).addAgentIds(33L).setProcessId(0).build()));
		bundleBuilder
				.addMessages(MpiMessage.newBuilder().setAddressBook(builder.clear().addAgentIds(22L).setProcessId(1).build()));

		AccessPrivates.callPrivateMethodOn("updateAddressBook", postOffice, bundleBuilder.build());
		@SuppressWarnings("unchecked") HashMap<Long, Integer> processIdByAgent = (HashMap<Long, Integer>) AccessPrivates
				.getPrivateFieldOf("processIdByAgent", postOffice);

		assertEquals(0, (int) processIdByAgent.get(11L));
		assertEquals(1, (int) processIdByAgent.get(22L));
		assertEquals(0, (int) processIdByAgent.get(33L));
	}

	@SuppressWarnings("unchecked")
	@Test
	public void testDeliverMessages() {
		DummyAgent dummyAgent = new DummyAgent(AgentDao.newBuilder().setClassName("Dummy").setId(99L).build());
		HashMap<Long, Agent> localAgents = (HashMap<Long, Agent>) AccessPrivates.getPrivateFieldOf("localAgents",
				postOffice);
		localAgents.put(11L, dummyAgent);
		localAgents.put(33L, dummyAgent);

		HashMap<Long, Integer> processIdByAgent = (HashMap<Long, Integer>) AccessPrivates
				.getPrivateFieldOf("processIdByAgent", postOffice);
		processIdByAgent.put(11L, 0);
		processIdByAgent.put(22L, 1);
		processIdByAgent.put(33L, 0);

		ArrayList<ProtoMessage> messageHeap = (ArrayList<ProtoMessage>) AccessPrivates.getPrivateFieldOf("messageHeap",
				postOffice);
		messageHeap.add(ProtoMessage.newBuilder().setSenderId(99L).setReceiverId(11L).build());
		messageHeap.add(ProtoMessage.newBuilder().setSenderId(99L).setReceiverId(22L).build());
		messageHeap.add(ProtoMessage.newBuilder().setSenderId(99L).setReceiverId(33L).build());

		// postOffice.deliverMessages();
		// ArrayList<Message> inBox = (ArrayList<Message>) AccessPrivates.getPrivateFieldOf("inBox", dummyAgent);
		// assertEquals(2, inBox.size());
	}

	@SuppressWarnings("unchecked")
	@Test
	public void distributeLocalMessages_handsMessageToTracking() {
		DummyAgent dummyAgent = new DummyAgent(AgentDao.newBuilder().setClassName("Dummy").setId(99L).build());
		var localAgents = (HashMap<Long, Agent>) AccessPrivates.getPrivateFieldOf("localAgents", postOffice);
		localAgents.put(11L, dummyAgent);
		localAgents.put(33L, dummyAgent);

		Bundle messageBundle = Bundle.newBuilder().addMessages(
				MpiMessage.newBuilder().addMessages(
						ProtoMessage.newBuilder().setSenderId(99L).setReceiverId(11L)))
				.build();
		AccessPrivates.callPrivateMethodOn("distributeLocalMessages", postOffice, messageBundle);
		verify(commTracking, times(1)).assessMessage(any());
	}

	@SuppressWarnings("unchecked")
	@Test
	public void synchroniseAddressBooks() {
		registerAgents(11L, 33L);
		Bundle otherProcessAddressBundle = buildAddressBookBundle(1, 22L);
		HashMap<Long, Integer> processIdByAgent = (HashMap<Long, Integer>) AccessPrivates
				.getPrivateFieldOf("processIdByAgent", postOffice);
		processIdByAgent.put(99L, MY_RANK);

		when(mockMpi.aggregateAll(any(), eq(Tag.ADDRESSES))).thenAnswer(new Answer<Bundle>() {
			@Override
			public Bundle answer(InvocationOnMock invocation) throws Throwable {
				Object[] functionArgs = invocation.getArguments();
				return joinBundles((Bundle) functionArgs[0], otherProcessAddressBundle);
			}
		});

		postOffice.synchroniseAddressBookUpdates();
		assertEquals(1, (int) processIdByAgent.get(22L));
		assertEquals(0, (int) processIdByAgent.get(11L));
		assertEquals(0, (int) processIdByAgent.get(33L));
		assertEquals(0, (int) processIdByAgent.get(99L));
	}

	/** @return Bundle with AddressBook of the given process with its agents */
	private Bundle buildAddressBookBundle(int processId, long... agentIds) {
		Bundle.Builder bundleBuilder = Bundle.newBuilder();
		AddressBook.Builder addressBuilder = AddressBook.newBuilder();
		MpiMessage.Builder messageBuilder = MpiMessage.newBuilder();
		addressBuilder.setProcessId(processId);
		for (long agentId : agentIds) {
			addressBuilder.addAgentIds(agentId);
		}
		return bundleBuilder.addMessages(messageBuilder.setAddressBook(addressBuilder)).build();
	}

	/** Joins any amount of Bundles to a single bundle
	 * 
	 * @param bundles to join
	 * @return new bundle containing all the content from given bundles */
	private static Bundle joinBundles(Bundle... bundles) {
		Builder bundleBuilder = Bundle.newBuilder();
		for (Bundle bundle : bundles) {
			bundleBuilder.addAllMessages(bundle.getMessagesList());
		}
		return bundleBuilder.build();
	}

	@Test
	public void finalise_returnsCommStats() {
		String expectedString = "abc";
		when(commTracking.getStatsJson()).thenReturn(expectedString);
		String result = postOffice.getStats();
		assert result == expectedString;
	}
}
