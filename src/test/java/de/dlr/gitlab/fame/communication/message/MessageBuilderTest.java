// SPDX-FileCopyrightText: 2024 German Aerospace Center <amiris@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.communication.message;

import static de.dlr.gitlab.fame.testUtils.ExceptionTesting.assertThrowsFatalMessage;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import java.util.ArrayList;
import java.util.Arrays;
import org.junit.Before;
import org.junit.Test;
import de.dlr.gitlab.fame.communication.message.dataItemsA.DummyDataItem;
import de.dlr.gitlab.fame.communication.transfer.Composer;
import de.dlr.gitlab.fame.communication.transfer.Portable;
import de.dlr.gitlab.fame.communication.transfer.portablesA.DummyPortableEmpty;
import de.dlr.gitlab.fame.communication.transfer.portablesA.DummyPortablePrimitives;
import de.dlr.gitlab.fame.testUtils.LogChecker;

/** Tests for {@link MessageBuilder}
 * 
 * @author Christoph Schimeczek */
public class MessageBuilderTest {
	private long senderId = 42L;
	private long receiverId = 21L;
	private MessageBuilder builder;
	private ArrayList<DataItem> dataItems;
	private ArrayList<Portable> portables;
	private LogChecker logChecker = new LogChecker(MessageBuilder.class);
	private Composer mockComposer;

	@Before
	public void setup() {
		mockComposer = mock(Composer.class);
		var packageNames = Arrays.asList("de.dlr.gitlab.fame.communication.transfer");
		dataItems = new ArrayList<>();
		portables = new ArrayList<>();
		builder = new MessageBuilder(mockComposer, packageNames, dataItems, portables);

		builder.setReceiverId(receiverId).setSenderId(senderId);
		dataItems.add(new DummyDataItem());
		portables.add(new DummyPortableEmpty());
		logChecker.clear();
	}

	@Test
	public void add_addsDataItem() {
		Signal signal = new Signal(0);
		builder.add(signal);
		assertTrue(dataItems.contains(signal));
	}

	@Test
	public void add_addsPortable() {
		Portable dummy = new DummyPortablePrimitives();
		builder.add(dummy);
		assertTrue(portables.contains(dummy));
	}

	@Test
	public void add_duplicateDataItemType_throws() {
		assertThrowsFatalMessage(MessageBuilder.ERR_TYPE_ALREADY_EXISTS, () -> builder.add(new DummyDataItem()));
		logChecker.assertLogsContain(MessageBuilder.ERR_TYPE_ALREADY_EXISTS);
	}

	@Test
	public void build_missingSender_throws() {
		builder.clear();
		builder.setReceiverId(1L).add(new DummyDataItem());
		assertThrowsFatalMessage(MessageBuilder.ERR_INCOMPLETE, () -> builder.build());
	}

	@Test
	public void build_missingReceiver_throws() {
		builder.clear();
		builder.setSenderId(0L).add(new DummyDataItem());
		assertThrowsFatalMessage(MessageBuilder.ERR_INCOMPLETE, () -> builder.build());
	}

	@Test
	public void build_missingDataItem_throws() {
		builder.clear();
		builder.setSenderId(0L).setReceiverId(1L);
		assertThrowsFatalMessage(MessageBuilder.ERR_INCOMPLETE, () -> builder.build());
	}

	@Test
	public void build_incomplete_logsError() {
		builder.clear();
		assertThrowsFatalMessage(MessageBuilder.ERR_INCOMPLETE, () -> builder.build());
		logChecker.assertLogsContain(MessageBuilder.ERR_INCOMPLETE);
	}

	@Test
	public void build_complete_containsAllData() {
		Message message = builder.build();
		assertEquals(senderId, message.senderId);
		assertEquals(receiverId, message.receiverId);
		ArrayList<DummyPortableEmpty> portableItems = message.getAllPortableItemsOfType(DummyPortableEmpty.class);
		assertEquals(portables.size(), portableItems.size());
	}
}