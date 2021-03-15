package de.dlr.gitlab.fame.service;

import de.dlr.gitlab.fame.mpi.MpiManager;
import de.dlr.gitlab.fame.protobuf.Input.InputData;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle.Builder;
import de.dlr.gitlab.fame.protobuf.Mpi.MpiMessage;
import de.dlr.gitlab.fame.protobuf.Services.AddressBook;
import de.dlr.gitlab.fame.protobuf.Services.Output;
import de.dlr.gitlab.fame.protobuf.Services.ProtoSetup;
import de.dlr.gitlab.fame.protobuf.Services.ScheduledTime;
import de.dlr.gitlab.fame.protobuf.Services.WarmUpMessage;

/**
 * Abstract representation of all services, which
 * <ul>
 * <li>are coordinated by the {@link Simulator}</li>
 * <li>exist on all simulation processes</li>
 * <li>coordinate via MPI</li>
 * <li>are known by all process-local agents</li>
 * </ul>
 * 
 * @author Christoph Schimeczek
 */
public abstract class Service {
	protected MpiManager mpi;
	private Builder bundleBuilder = Bundle.newBuilder();
	private de.dlr.gitlab.fame.protobuf.Mpi.MpiMessage.Builder mpiMessageBuilder = MpiMessage.newBuilder();

	/** creates this Service connected to the specified {@link MpiManager} */
	public Service(MpiManager mpi) {
		this.mpi = mpi;
	}

	/** Returns a {@link Bundle} built from the specified inputBuilder */
	protected Bundle createBundleForInput(InputData inputData) {
		clearBuilders();
		mpiMessageBuilder.setInput(inputData);
		return buildBundleFromBuilders();
	}

	private void clearBuilders() {
		bundleBuilder.clear();
		mpiMessageBuilder.clear();
	}

	private Bundle buildBundleFromBuilders() {
		return bundleBuilder.addMessage(mpiMessageBuilder).build();
	}

	/** Returns a {@link Bundle} built from the specified scheduledTimeBuilder */
	protected Bundle createBundleForScheduledTime(ScheduledTime.Builder scheduledTimeBuilder) {
		clearBuilders();
		mpiMessageBuilder.setScheduledTime(scheduledTimeBuilder);
		return buildBundleFromBuilders();
	}

	public Bundle createBundleForWarmUpMessage(WarmUpMessage.Builder warmUpBuilder) {
		clearBuilders();
		mpiMessageBuilder.setWarmUp(warmUpBuilder);
		return buildBundleFromBuilders();
	}

	/** Returns a {@link Bundle} built from the specified addressBookBuilder */
	protected Bundle createBundleForAddressBook(AddressBook.Builder addressBookBuilder) {
		clearBuilders();
		mpiMessageBuilder.setAddressBook(addressBookBuilder);
		return buildBundleFromBuilders();
	}

	/** Returns a {@link Bundle} built from the specified outputBuilder */
	protected Bundle createBundleForOutput(Output.Builder outputBuilder) {
		clearBuilders();
		mpiMessageBuilder.setOutput(outputBuilder);
		return buildBundleFromBuilders();
	}

	/** Returns a {@link Bundle} build from the specified ProtoSetupBuilder */
	protected Bundle createBundleForSetup(ProtoSetup.Builder setupBuilder) {
		clearBuilders();
		mpiMessageBuilder.setSetup(setupBuilder);
		return buildBundleFromBuilders();
	}
}