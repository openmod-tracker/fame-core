package de.dlr.gitlab.fame.agent;

import static de.dlr.gitlab.fame.testUtils.ExceptionTesting.assertThrowsFatalMessage;
import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.apache.log4j.Logger;
import org.junit.Before;
import org.junit.Test;
import de.dlr.gitlab.fame.communication.Contract;
import de.dlr.gitlab.fame.communication.message.ContractData;
import de.dlr.gitlab.fame.communication.message.DataItem;
import de.dlr.gitlab.fame.communication.message.Message;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;
import de.dlr.gitlab.fame.time.TimeStamp;

public class MessageManagerTest {
	private enum Dummy {
		None, One, Two, Three
	};

	private Contract mockContract;
	private Contract followUpContract;

	private MessageManager messageManager;
	private HashMap<Long, Enum<?>> spyOnProductByContractId;
	private HashMap<Enum<?>, ArrayList<Message>> spyOnMessagesWithProduct;
	private HashMap<Enum<?>, List<Enum<?>>> spyOnInputNeededByTrigger;
	private Logger mockLogger;

	@SuppressWarnings("unchecked")
	@Before
	public void setup() {
		messageManager = new MessageManager();
		mockContract = setupMockContract(1L, Dummy.None);
		followUpContract = setupMockContract(2L, Dummy.One);
		spyOnProductByContractId = (HashMap<Long, Enum<?>>) AccessPrivates.getPrivateFieldOf("productByContractId",
				messageManager);
		spyOnMessagesWithProduct = (HashMap<Enum<?>, ArrayList<Message>>) AccessPrivates.getPrivateFieldOf(
				"messagesWithProduct",
				messageManager);
		mockLogger = mock(Logger.class);
		AccessPrivates.setPrivateField("logger", messageManager, mockLogger);
		spyOnInputNeededByTrigger = (HashMap<Enum<?>, List<Enum<?>>>) AccessPrivates.getPrivateFieldOf(
				"inputNeededByTrigger", messageManager);
	}

	private Contract setupMockContract(long contractId, Enum<?> product) {
		Contract contract = mock(Contract.class);
		when(contract.getContractId()).thenReturn(contractId);
		doReturn(product).when(contract).getProduct();
		return contract;
	}

	@Test
	public void testRegisterContract() {
		messageManager.registerContract(mockContract);
		assertTrue(spyOnProductByContractId.containsKey(1L));
		assertEquals(Dummy.None, spyOnProductByContractId.get(1L));
		assertTrue(spyOnMessagesWithProduct.containsKey(Dummy.None));
	}

	@Test
	public void testRegisterContractEnsureNotDeleteMessageListOnSameNameContract() {
		messageManager.registerContract(mockContract);
		ArrayList<Message> messageList = spyOnMessagesWithProduct.get(Dummy.None);
		messageManager.registerContract(mockContract);
		assertEquals(messageList, spyOnMessagesWithProduct.get(Dummy.None));
	}

	@Test
	public void testHandleMessageNoMessage() {
		Message result = messageManager.handleMessage(null);
		assertNull(result);
	}

	@Test
	public void testHandleMessageNoContractData() {
		Message input = mock(Message.class);
		doReturn(false).when(input).containsType(ContractData.class);
		doReturn(null).when(input).getDataItemOfType(ContractData.class);
		Message result = messageManager.handleMessage(input);
		assertEquals(input, result);
	}

	@Test
	public void testHandleMessageUnregisteredProduct() {
		Message input = mockContractMessage(0L, 0L);
		Message result = messageManager.handleMessage(input);
		assertNull(result);
		verify(mockLogger).error(MessageManager.IGNORE_UNREGISTERED + 0L);
	}

	/** @return mocked {@link Message} with {@link ContractData} with given contractId and deliveryTime */
	private <T extends DataItem> Message mockContractMessage(long contractId, long deliveryTime) {
		Message message = mock(Message.class);
		doReturn(true).when(message).containsType(ContractData.class);
		when(message.getDataItemOfType(ContractData.class))
				.thenReturn(new ContractData(contractId, new TimeStamp(deliveryTime)));
		return message;
	}

	@Test
	public void testHandleMessageFollowUpNotConfigured() {
		messageManager.registerContract(mockContract);
		Message input = mockContractMessage(1L, 0L);

		Message result = messageManager.handleMessage(input);
		assertNull(result);
		verify(mockLogger).error(MessageManager.IGNORE_NO_FOLLOW_UP + Dummy.None);
	}

	@Test
	public void testHandleMessageStore() {
		messageManager.connectInputsToTrigger(Dummy.One, makeInputList(Dummy.None));
		messageManager.registerContract(mockContract);
		messageManager.registerContract(followUpContract);
		Message input = mockContractMessage(1L, 0L);

		Message result = messageManager.handleMessage(input);
		assertNull(result);
		assertTrue(spyOnMessagesWithProduct.get(Dummy.None).contains(input));
	}

	/** @return an ArrayList containing the given Enums */
	private ArrayList<Enum<?>> makeInputList(Enum<?>... enums) {
		ArrayList<Enum<?>> inputs = new ArrayList<>();
		for (Enum<?> input : enums) {
			inputs.add(input);
		}
		return inputs;
	}

	@Test
	public void testHandleMessageOverflow() {
		messageManager.connectInputsToTrigger(Dummy.One, makeInputList(Dummy.None));
		messageManager.registerContract(mockContract);
		messageManager.registerContract(followUpContract);
		Message input = mockContractMessage(1L, 0L);

		for (int i = 0; i < MessageManager.MESSAGE_OVERFLOW_LIMIT; i++) {
			messageManager.handleMessage(input);
		}
		assertThrowsFatalMessage(MessageManager.MESSAGE_OVERFLOW, () -> messageManager.handleMessage(input));
	}

	@Test
	public void testConnectInputToTrigger() {
		Enum<?> trigger = Dummy.None;

		ArrayList<Enum<?>> products = makeInputList(Dummy.One, Dummy.Two);
		messageManager.connectInputsToTrigger(trigger, products);
		assertThat(spyOnInputNeededByTrigger.get(trigger), hasItems(Dummy.One, Dummy.Two));

		@SuppressWarnings("unchecked")
		HashMap<Enum<?>, Enum<?>> triggerForInput = (HashMap<Enum<?>, Enum<?>>) AccessPrivates
				.getPrivateFieldOf("triggerForInput", messageManager);
		assertEquals(trigger, triggerForInput.get(Dummy.One));
		assertEquals(trigger, triggerForInput.get(Dummy.Two));
		@SuppressWarnings("unchecked")
		HashMap<Enum<?>, Boolean> inputDataWithActiveFollowUpContract = (HashMap<Enum<?>, Boolean>) AccessPrivates
				.getPrivateFieldOf("inputDataWithActiveFollowUpContract", messageManager);
		assertFalse(inputDataWithActiveFollowUpContract.get(Dummy.One));
		assertFalse(inputDataWithActiveFollowUpContract.get(Dummy.Two));
	}

	@Test
	public void testConnectInputToTriggerEmpty() {
		messageManager.connectInputsToTrigger(Dummy.None, makeInputList());
		assertThat(spyOnInputNeededByTrigger.get(Dummy.None).isEmpty(), is(true));
	}

	@Test
	public void testConnectInputToTriggerFailDoubleInputUse() {
		messageManager.connectInputsToTrigger(Dummy.None, makeInputList(Dummy.One, Dummy.Two));
		assertThrowsFatalMessage(MessageManager.INPUT_DOUBLE_USE,
				() -> messageManager.connectInputsToTrigger(Dummy.None, makeInputList(Dummy.One)));
	}

	@Test
	public void testGetMessagesForReasonNoMessages() {
		Enum<?> schedulingReason = Dummy.None;
		List<Enum<?>> inputProducts = makeInputList(Dummy.One);
		spyOnInputNeededByTrigger.put(schedulingReason, inputProducts);

		ArrayList<Message> result = messageManager.getMessagesForTrigger(schedulingReason, new TimeStamp(0L));
		verify(mockLogger).warn(contains(MessageManager.NO_MESSAGES));
		assertTrue(result.isEmpty());
	}

	@Test
	public void testGetMessagesForReasonOneInput() {
		Enum<?> schedulingReason = Dummy.None;
		List<Enum<?>> inputProducts = makeInputList(Dummy.One);
		spyOnInputNeededByTrigger.put(schedulingReason, inputProducts);
		Message m1 = mockContractMessage(1L, 0L);
		Message m2 = mockContractMessage(1L, 1L);
		Message m3 = mockContractMessage(1L, 2L);
		ArrayList<Message> storedInputs = new ArrayList<>();
		storedInputs.add(m1);
		storedInputs.add(m2);
		storedInputs.add(m3);
		spyOnMessagesWithProduct.put(inputProducts.get(0), storedInputs);

		ArrayList<Message> result = messageManager.getMessagesForTrigger(schedulingReason, new TimeStamp(1L));
		assertTrue(result.contains(m1));
		assertTrue(result.contains(m2));
		assertFalse(result.contains(m3));
	}

	@Test
	public void testGetMessagesForReasonTwoInputs() {
		TimeStamp currentTime = new TimeStamp(1L);
		Enum<?> schedulingReason = Dummy.None;
		List<Enum<?>> inputProducts = makeInputList(Dummy.One, Dummy.Two);
		spyOnInputNeededByTrigger.put(schedulingReason, inputProducts);
		Message earlierInput1 = mockContractMessage(1L, currentTime.getStep() - 1);
		Message onTimeInput1 = mockContractMessage(1L, currentTime.getStep());
		Message notYetInput1 = mockContractMessage(1L, currentTime.getStep() + 1);
		ArrayList<Message> storedInputs1 = new ArrayList<>();
		storedInputs1.add(earlierInput1);
		storedInputs1.add(onTimeInput1);
		storedInputs1.add(notYetInput1);
		spyOnMessagesWithProduct.put(inputProducts.get(0), storedInputs1);
		Message earlierInput2 = mockContractMessage(2L, currentTime.getStep() - 1);
		Message onTimeInput2 = mockContractMessage(2L, currentTime.getStep());
		Message notYetInput2 = mockContractMessage(2L, currentTime.getStep() + 1);
		ArrayList<Message> storedInputs2 = new ArrayList<>();
		storedInputs2.add(earlierInput2);
		storedInputs2.add(onTimeInput2);
		storedInputs2.add(notYetInput2);
		spyOnMessagesWithProduct.put(inputProducts.get(1), storedInputs2);
		Message ealierButNoInput = mockContractMessage(3L, currentTime.getStep() - 1);
		ArrayList<Message> storedInputs3 = new ArrayList<>();
		storedInputs3.add(ealierButNoInput);
		spyOnMessagesWithProduct.put(Dummy.Three, storedInputs3);

		ArrayList<Message> result = messageManager.getMessagesForTrigger(schedulingReason, currentTime);
		assertTrue(result.contains(earlierInput1));
		assertTrue(result.contains(onTimeInput1));
		assertTrue(result.contains(earlierInput2));
		assertTrue(result.contains(onTimeInput2));
		assertFalse(result.contains(notYetInput1));
		assertFalse(result.contains(notYetInput2));
		assertFalse(result.contains(ealierButNoInput));
	}

	@Test
	public void testGetMessagesForReasonNoProducts() {
		ArrayList<Message> result = messageManager.getMessagesForTrigger(Dummy.None, new TimeStamp(1L));
		assertEquals(0, result.size());
		verify(mockLogger, times(1)).error(contains(MessageManager.TRIGGER_UNREGISTERED));
	}
}