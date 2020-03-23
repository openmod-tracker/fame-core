package de.dlr.fame.communication.message;

import de.dlr.fame.protobuf.Agent.ProtoDataItem;
import de.dlr.fame.protobuf.Agent.ProtoDataItem.Builder;

public class DummyDataItem extends DataItem {
	public DummyDataItem() {}
	public DummyDataItem(ProtoDataItem protoData) {}
	@Override
	protected void fillDataFields(Builder builder) {}
}