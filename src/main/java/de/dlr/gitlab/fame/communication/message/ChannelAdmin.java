// SPDX-FileCopyrightText: 2024 German Aerospace Center <fame@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.communication.message;

import de.dlr.gitlab.fame.protobuf.Agent.ProtoDataItem;
import de.dlr.gitlab.fame.protobuf.Agent.ProtoDataItem.Builder;
import de.dlr.gitlab.fame.communication.Constants.MessageContext;

/** Content regarding subscriptions / closing of channels
 * 
 * @author Christoph Schimeczek */
public class ChannelAdmin extends DataItem {
	/** Available channel administrative message types */
	public static enum Topic {
		/** The sender (owner of this channel) informs the receiver that this channel has been closed. No more data will be
		 * transmitted. */
		CLOSE,
		/** The sender wants to subscribe to a message channel of type {@link MessageContext} owned by the receiver. */
		SUBSCRIBE,
		/** The sender wants to unsubscribe to a message channel of type {@link MessageContext} owned by the receiver. */
		UNSUBSCRIBE
	};

	/** The type of channel administrative message */
	public final Topic topic;
	/** The message context to which this administrative request refers to */
	public final MessageContext context;

	/** Creates new channel administrative message
	 * 
	 * @param topic the type of channel administrative message
	 * @param context the message context to which this administrative request refers to */
	public ChannelAdmin(Topic topic, MessageContext context) {
		this.topic = topic;
		this.context = context;
	}

	ChannelAdmin(ProtoDataItem protoData) {
		this.topic = Topic.values()[protoData.getIntValues(0)];
		this.context = MessageContext.values()[protoData.getIntValues(1)];
	}

	@Override
	protected void fillDataFields(Builder builder) {
		builder.addIntValues(topic.ordinal());
		builder.addIntValues(context.ordinal());
	}
}