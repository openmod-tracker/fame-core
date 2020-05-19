package de.dlr.fame.reflection;

import de.dlr.fame.communication.message.DataItem;
import de.dlr.fame.protobuf.Agent.ProtoDataItem;
import de.dlr.fame.protobuf.Agent.ProtoDataItem.Builder;

public class DummyDataItemB extends DataItem {
	public DummyDataItemB() {}
	public DummyDataItemB(ProtoDataItem protoData) {}
	@Override
	protected void fillDataFields(Builder builder) {}
}