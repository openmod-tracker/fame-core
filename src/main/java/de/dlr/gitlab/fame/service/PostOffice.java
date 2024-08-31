// SPDX-FileCopyrightText: 2024 German Aerospace Center <fame@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import de.dlr.gitlab.fame.agent.Agent;
import de.dlr.gitlab.fame.communication.message.DataItem;
import de.dlr.gitlab.fame.communication.message.Message;
import de.dlr.gitlab.fame.communication.message.MessageBuilder;
import de.dlr.gitlab.fame.communication.stats.CommTracking;
import de.dlr.gitlab.fame.communication.transfer.Portable;
import de.dlr.gitlab.fame.mpi.Constants.Tag;
import de.dlr.gitlab.fame.mpi.MpiManager;
import de.dlr.gitlab.fame.protobuf.Agent.ProtoMessage;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle.Builder;
import de.dlr.gitlab.fame.protobuf.Mpi.MpiMessage;
import de.dlr.gitlab.fame.protobuf.Services.AddressBook;

/** Manages delivery of messages between agents on any processes
 * 
 * @author Christoph Schimeczek */
public class PostOffice extends Service {
	/** stores processID for every {@link Agent} in simulation */
	private final HashMap<Long, Integer> processIdByAgent = new HashMap<>();
	/** unsorted list of all messages from local agents to be dispatched this tick */
	private final ArrayList<ProtoMessage> messageHeap = new ArrayList<>();
	private final HashMap<Long, Agent> localAgents = new HashMap<>();
	private final List<Long> registeredAgents = new ArrayList<>();
	/** stores messages bundled by processID, ready to be built into a {@link Bundle} */
	private final ArrayList<MpiMessage.Builder> postBoxBuilders = new ArrayList<>();
	private final ArrayList<Bundle> postBoxes;
	private final MessageBuilder agentMessageBuilder;
	private final Builder bundleBuilder = Bundle.newBuilder();
	private final CommTracking commTracking;

	/** Construct a {@link PostOffice}
	 * 
	 * @param mpi MpiManager to coordinate inter-process communication
	 * @param setup information about packages and paths
	 * @param timeSeriesProvider provides timeseries available on this process
	 * @param commTracking gathers statistics of inter-agent communication */
	PostOffice(MpiManager mpi, MessageBuilder messageBuilder, CommTracking commTracking) {
		super(mpi);
		this.agentMessageBuilder = messageBuilder;
		this.commTracking = commTracking;
		prepareProcessSpecificPostBoxBuilders();
		postBoxes = new ArrayList<>(mpi.getProcessCount());
	}

	/** Creates a new {@link MpiMessage.Builder Builder} for each active process, including own process */
	private void prepareProcessSpecificPostBoxBuilders() {
		for (int processId = 0; processId < mpi.getProcessCount(); processId++) {
			postBoxBuilders.add(MpiMessage.newBuilder());
		}
	}

	/** called by {@link Simulator}; delivers messages to their respective target {@link Agent Agents} thereby synchronises across
	 * all processes */
	void deliverMessages() {
		Bundle myMessageBundle = exchangeMessagesWithOtherProcesses();
		distributeLocalMessages(myMessageBundle);
	}

	/** Exchanges messages with other processes
	 * 
	 * @return messages for local distribution from all processes */
	private Bundle exchangeMessagesWithOtherProcesses() {
		clearPostBoxesBuilders();
		sortMessagesByPostOffice();
		messageHeap.clear();
		buildPostBoxes();
		return mpi.individualAllToAll(postBoxes, Tag.POST);
	}

	/** Distribute given messages among local agents */
	private void distributeLocalMessages(Bundle myMessageBundle) {
		for (MpiMessage mpiMessage : myMessageBundle.getMessagesList()) {
			for (ProtoMessage message : mpiMessage.getMessagesList()) {
				commTracking.assessMessage(message);
				long receiverId = message.getReceiverId();
				Agent receiver = localAgents.get(receiverId);
				Message agentMessage = new Message(message);
				receiver.receive(agentMessage);
			}
		}
	}

	/** clears all {@link #postBoxBuilders} from messages of previous tick */
	private void clearPostBoxesBuilders() {
		for (var postBoxBuilder : postBoxBuilders) {
			postBoxBuilder.clear();
		}
	}

	/** distributes all {@link ProtoMessage}s of the {@link #messageHeap} to the postBoxBuilder of the receiver's process */
	private void sortMessagesByPostOffice() {
		for (ProtoMessage message : messageHeap) {
			long receiverId = message.getReceiverId();
			int processIdOfReceiver = processIdByAgent.get(receiverId);
			postBoxBuilders.get(processIdOfReceiver).addMessages(message);
		}
	}

	/** Builds {@link Bundle Bundles} from {@link #postBoxBuilders BundleBuilders} */
	private void buildPostBoxes() {
		postBoxes.clear();
		for (var messageBuilder : postBoxBuilders) {
			postBoxes.add(bundleBuilder.addMessages(messageBuilder).build());
			bundleBuilder.clear();
		}
	}

	/** Register an {@link Agent} at this {@link PostOffice};
	 * 
	 * @param agent to register */
	void registerAgent(Agent agent) {
		Long agentId = agent.getId();
		localAgents.put(agentId, agent);
		registeredAgents.add(agentId);
	}

	/** Return true if given agent ID is registered as a local agent
	 * 
	 * @param agentId to check if it is a local agent
	 * @return true if agent ID matches a local agent, false otherwise */
	boolean isLocalAgent(long agentId) {
		return localAgents.containsKey(agentId);
	}

	/** synchronises updates for address books from all processes */
	void synchroniseAddressBookUpdates() {
		AddressBook.Builder addressBookBuilder = AddressBook.newBuilder().setProcessId(mpi.getRank())
				.addAllAgentIds(registeredAgents);
		Bundle bundle = createBundleForAddressBook(addressBookBuilder);
		bundle = mpi.aggregateAll(bundle, Tag.ADDRESSES);
		updateAddressBook(bundle);
		registeredAgents.clear();
	}

	/** update own addressBook {@link #processIdByAgent} using the given {@link Bundle} that contains all agents and the processes
	 * they reside on */
	private void updateAddressBook(Bundle bundle) {
		for (MpiMessage mpiMessage : bundle.getMessagesList()) {
			AddressBook addresses = mpiMessage.getAddressBook();
			Integer processId = addresses.getProcessId();
			for (Long agentId : addresses.getAgentIdsList()) {
				processIdByAgent.put(agentId, processId);
			}
		}
	}

	/** Send a {@link Message} to specified receiver containing all given {@link Portable}s and {@link DataItem}s
	 * 
	 * @param senderId UUID of sending agent
	 * @param receiverId UUID of receiving agent
	 * @param portable 0..1 {@link Portable} to include in message
	 * @param dataItems 0..N {@link DataItem}s to include in message */
	public void sendMessage(long senderId, long receiverId, Portable portable, DataItem... dataItems) {
		agentMessageBuilder.clear();
		agentMessageBuilder.setSenderId(senderId).setReceiverId(receiverId);
		addItems(portable, dataItems);
		addToHeap(agentMessageBuilder.build());
	}

	/** adds {@link DataItem}s and {@link Portable}s to the {@link #agentMessageBuilder} */
	private void addItems(Portable portable, DataItem... dataItems) {
		for (DataItem dataItem : dataItems) {
			agentMessageBuilder.add(dataItem);
		}
		if (portable != null) {
			agentMessageBuilder.add(portable);
		}
	}

	/** saves given {@link Message} to {@link #messageHeap} */
	private void addToHeap(Message message) {
		messageHeap.add(message.createProtobufRepresentation());
	}

	/** @return communication statistics */
	public String getStats() {
		return commTracking.getStatsJson();
	}
}