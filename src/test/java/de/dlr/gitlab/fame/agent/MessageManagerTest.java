package de.dlr.gitlab.fame.agent;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.ArrayList;
import java.util.HashMap;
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

	private MessageManager messageManager;
	private Contract mockContract;
	private Contract followUpContract;
	private HashMap<Long, Enum<?>> spyOncontractProduct;
	private HashMap<Enum<?>, ArrayList<Message>> spyOncontractMessages;
	private HashMap<Enum<?>, Enum<?>[]> spyOnInputDataNeededForReasons;
	private Logger mockLogger;

	@SuppressWarnings("unchecked")
	@Before
	public void setup() {
		messageManager = new MessageManager();
		mockContract = setupMockContract(1L, Dummy.None);
		followUpContract = setupMockContract(2L, Dummy.One);
		spyOncontractProduct = (HashMap<Long, Enum<?>>) AccessPrivates.getPrivateFieldOf("contractToProduct",
				messageManager);
		spyOncontractMessages = (HashMap<Enum<?>, ArrayList<Message>>) AccessPrivates.getPrivateFieldOf("contractMessages",
				messageManager);
		mockLogger = mock(Logger.class);
		AccessPrivates.setPrivateField("logger", messageManager, mockLogger);
		spyOnInputDataNeededForReasons = (HashMap<Enum<?>, Enum<?>[]>) AccessPrivates.getPrivateFieldOf("inputDataNeededForReasons",
				messageManager);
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
		assertTrue(spyOncontractProduct.containsKey(1L));
		assertEquals(Dummy.None, spyOncontractProduct.get(1L));
		assertTrue(spyOncontractMessages.containsKey(Dummy.None));
	}

	@Test
	public void testRegisterContractEnsureNotDeleteMessageListOnSameNameContract() {
		messageManager.registerContract(mockContract);
		ArrayList<Message> messageList = spyOncontractMessages.get(Dummy.None);
		messageManager.registerContract(mockContract);
		assertEquals(messageList, spyOncontractMessages.get(Dummy.None));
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
		assertEquals(input, result);
		verify(mockLogger).error(MessageManager.ERROR_UNREGISTERED_CONTRACT + 0L);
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
		assertEquals(input, result);
		verify(mockLogger).warn(MessageManager.WARN_NO_FOLLOW_UP + Dummy.None);
	}

	@Test
	public void testHandleMessageStore() {
		messageManager.connectInputToTrigger(Dummy.One, new Enum<?>[] {Dummy.None});
		messageManager.registerContract(mockContract);
		messageManager.registerContract(followUpContract);
		Message input = mockContractMessage(1L, 0L);

		Message result = messageManager.handleMessage(input);
		assertNull(result);
		assertTrue(spyOncontractMessages.get(Dummy.None).contains(input));
	}
	
	@Test
	public void testHandleMessageOverflow() {
		messageManager.connectInputToTrigger(Dummy.One, new Enum<?>[] {Dummy.None});
		messageManager.registerContract(mockContract);
		messageManager.registerContract(followUpContract);
		Message input = mockContractMessage(1L, 0L);

		for (int i = 0; i < MessageManager.MESSAGE_OVERFLOW_LIMIT; i++) {
			messageManager.handleMessage(input);
		}
		try {
			messageManager.handleMessage(input);
			fail("Exception expected");
		} catch (RuntimeException e) {
			String expectedErrorMessage = MessageManager.FATAL_MESSAGE_OVERFLOW + Dummy.None; 
			verify(mockLogger).fatal(expectedErrorMessage);
			assertEquals(expectedErrorMessage, e.getMessage());
		}
	}
	

	@Test
	public void testConnectInputToTrigger() {
		Enum<?>[] products = new Enum<?>[] {Dummy.One, Dummy.Two};
		messageManager.connectInputToTrigger(Dummy.None, products);
		
		assertArrayEquals(products, spyOnInputDataNeededForReasons.get(Dummy.None));
		@SuppressWarnings("unchecked")
		HashMap<Enum<?>, Enum<?>> triggerForInput = (HashMap<Enum<?>, Enum<?>> ) AccessPrivates.getPrivateFieldOf("triggerForInput", messageManager);
		assertEquals(Dummy.None, triggerForInput.get(Dummy.One));
		assertEquals(Dummy.None, triggerForInput.get(Dummy.Two));
		@SuppressWarnings("unchecked")
		HashMap<Enum<?>, Boolean> inputDataWithActiveFollowUpContract = (HashMap<Enum<?>, Boolean>) AccessPrivates.getPrivateFieldOf("inputDataWithActiveFollowUpContract", messageManager); 
		assertFalse(inputDataWithActiveFollowUpContract.get(Dummy.One));
		assertFalse(inputDataWithActiveFollowUpContract.get(Dummy.Two));
	}

	@Test
	public void testConnectInputToTriggerNoInput() {
		messageManager.connectInputToTrigger(Dummy.None, null);
		assertNull(spyOnInputDataNeededForReasons.get(Dummy.None));
	}

	@Test
	public void testConnectInputToTriggerFailDoubleInputUse() {
		Enum<?>[] products = new Enum<?>[] {Dummy.One, Dummy.Two};
		messageManager.connectInputToTrigger(Dummy.None, products);
		try {
			messageManager.connectInputToTrigger(Dummy.None, new Dummy[] {Dummy.One});
			fail("Exception expected");
		} catch (RuntimeException e) {
			assertEquals(MessageManager.FATAL_INPUT_DOUBLE_USE + Dummy.One, e.getMessage());
		}
	}

	@Test
	public void testGetMessagesForReasonNoMessages() {
		Enum<?> schedulingReason = Dummy.None;
		Enum<?>[] inputProducts = new Enum<?>[] {Dummy.One};
		spyOnInputDataNeededForReasons.put(schedulingReason, inputProducts);

		ArrayList<Message> result = messageManager.getMessagesForReason(schedulingReason, new TimeStamp(0L));
		verify(mockLogger).warn(MessageManager.WARN_NO_MESSAGES + inputProducts[0]);
		assertTrue(result.isEmpty());
	}
	
	@Test
	public void testGetMessagesForReasonOneInput() {
		Enum<?> schedulingReason = Dummy.None;
		Enum<?>[] inputProducts = new Enum<?>[] {Dummy.One};
		spyOnInputDataNeededForReasons.put(schedulingReason, inputProducts);
		Message m1 = mockContractMessage(1L, 0L);
		Message m2 = mockContractMessage(1L, 1L);
		Message m3 = mockContractMessage(1L, 2L);
		ArrayList<Message> storedInputs = new ArrayList<>();
		storedInputs.add(m1);
		storedInputs.add(m2);
		storedInputs.add(m3);
		spyOncontractMessages.put(inputProducts[0], storedInputs);

		ArrayList<Message> result = messageManager.getMessagesForReason(schedulingReason, new TimeStamp(1L));
		assertTrue(result.contains(m1));
		assertTrue(result.contains(m2));
		assertFalse(result.contains(m3));
	}
	
	@Test
	public void testGetMessagesForReasonTwoInputs() {
		TimeStamp currentTime = new TimeStamp(1L);
		Enum<?> schedulingReason = Dummy.None;
		Enum<?>[] inputProducts = new Enum<?>[] {Dummy.One, Dummy.Two};
		spyOnInputDataNeededForReasons.put(schedulingReason, inputProducts);
		Message earlierInput1 = mockContractMessage(1L, currentTime.getStep() - 1);
		Message onTimeInput1 = mockContractMessage(1L, currentTime.getStep());
		Message notYetInput1 = mockContractMessage(1L, currentTime.getStep() + 1);
		ArrayList<Message> storedInputs1 = new ArrayList<>();
		storedInputs1.add(earlierInput1);
		storedInputs1.add(onTimeInput1);
		storedInputs1.add(notYetInput1);
		spyOncontractMessages.put(inputProducts[0], storedInputs1);
		Message earlierInput2 = mockContractMessage(2L, currentTime.getStep() - 1);
		Message onTimeInput2 = mockContractMessage(2L, currentTime.getStep());
		Message notYetInput2 = mockContractMessage(2L, currentTime.getStep() + 1);
		ArrayList<Message> storedInputs2 = new ArrayList<>();
		storedInputs2.add(earlierInput2);
		storedInputs2.add(onTimeInput2);
		storedInputs2.add(notYetInput2);		
		spyOncontractMessages.put(inputProducts[1], storedInputs2);
		Message ealierButNoInput = mockContractMessage(3L, currentTime.getStep() - 1);
		ArrayList<Message> storedInputs3 = new ArrayList<>();
		storedInputs3.add(ealierButNoInput);
		spyOncontractMessages.put(Dummy.Three, storedInputs3);
	
		ArrayList<Message> result = messageManager.getMessagesForReason(schedulingReason, currentTime);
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
		ArrayList<Message> result = messageManager.getMessagesForReason(Dummy.None, new TimeStamp(1L));
		assertEquals(0, result.size());
	}	
}