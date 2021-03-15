package de.dlr.gitlab.fame.agent;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import de.dlr.gitlab.fame.communication.Contract;
import de.dlr.gitlab.fame.communication.message.Message;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;

/**
 * Tests of {@link ActionBuilder}
 * 
 * @author Christoph Schimeczek
 */
public class ActionBuilderTest {
	private enum Dummy {None, One, Two};
	private ContractManager contractManager;
	private ActionManager actionManager;
	private MessageManager messageManager;
	private ActionBuilder actionBuilder;
	private int dummyExecutionCount;
	
	@Before
	public void setup() {
		this.contractManager = mock(ContractManager.class);
		this.actionManager = mock(ActionManager.class);
		this.messageManager = mock(MessageManager.class);
		this.actionBuilder = new ActionBuilder(contractManager, actionManager, messageManager);
		this.dummyExecutionCount = 0;
	}

	@Test
	public void testExecute() {
		ActionBuilder returnValue = actionBuilder.call(this::dummyMethod);
		assertEquals(returnValue, actionBuilder);
		@SuppressWarnings("unchecked")
		BiConsumer<ArrayList<Message>, List<Contract>> savedAction = (BiConsumer<ArrayList<Message>, List<Contract>>) AccessPrivates.getPrivateFieldOf("actionToExecute", actionBuilder);
		savedAction.accept(null, null);
		assertEquals(1, dummyExecutionCount);
	}
	
	/** used to test calls of {@link BiConsumer} functions */
	private void dummyMethod(ArrayList<Message> m, List<Contract> c) {
		dummyExecutionCount++;
	};

	@Test
	public void testExecuteFailAlreadyActivated() {
		AccessPrivates.setPrivateField("hasBeenActivated", actionBuilder, true);
		try {
			actionBuilder.call(this::dummyMethod);
			fail("Exception expected");
		} catch (RuntimeException e) {
			assertEquals(ActionBuilder.ALREADY_ACTIVATED, e.getMessage());
		}
	}

	@Test
	public void testExecuteFailNull() {
		try {
			actionBuilder.call(null);
			fail("Exception expected");
		} catch (RuntimeException e) {
			assertEquals(ActionBuilder.ARGUMENT_IS_NULL, e.getMessage());
		}
	}
	
	@Test
	public void testOnFailAlreadyActivated() {
		AccessPrivates.setPrivateField("hasBeenActivated", actionBuilder, true);
		try {
			actionBuilder.on(Dummy.None);
			fail("Exception expected");
		} catch (RuntimeException e) {
			assertEquals(ActionBuilder.ALREADY_ACTIVATED, e.getMessage());
		}
	}
	
	@Test
	public void testOnFailNull() {
		try {
			actionBuilder.on(null);
			fail("Exception expected");
		} catch (RuntimeException e) {
			assertEquals(ActionBuilder.ARGUMENT_IS_NULL, e.getMessage());
		}
	}
	
	@Test
	public void testOn() {
		actionBuilder.on(Dummy.None);
		Enum<?> triggeringProduct = (Enum<?>) AccessPrivates.getPrivateFieldOf("triggeringProduct", actionBuilder);
		assertEquals(Dummy.None, triggeringProduct);
	}
	
	@Test
	public void testWithInputAlreadyActivated() {
		AccessPrivates.setPrivateField("hasBeenActivated", actionBuilder, true);
		try {
			actionBuilder.withInput();
			fail("Exception expected");
		} catch (RuntimeException e) {
			assertEquals(ActionBuilder.ALREADY_ACTIVATED, e.getMessage());
		}
	}
	
	@Test
	public void testWithInputNullOk() {
		actionBuilder.withInput();
	}
	
	@Test
	public void testWithInputOne() {
		actionBuilder.withInput(Dummy.One);
		Enum<?>[] stored = (Enum<?>[]) AccessPrivates.getPrivateFieldOf("productsOfInputMessages", actionBuilder);
		assertEquals(1, stored.length);
		assertEquals(Dummy.One, stored[0]);
	}
	
	@Test
	public void testWithInputOneTwo() {
		actionBuilder.withInput(Dummy.One, Dummy.Two);
		Enum<?>[] stored = (Enum<?>[]) AccessPrivates.getPrivateFieldOf("productsOfInputMessages", actionBuilder);
		assertEquals(2, stored.length);
		assertEquals(Dummy.One, stored[0]);
		assertEquals(Dummy.Two, stored[1]);
	}
	
	@Test
	public void testActivateFailAlreadyActivated() {
		AccessPrivates.setPrivateField("hasBeenActivated", actionBuilder, true);
		try {
			actionBuilder.arm();
			fail("Exception expected");
		} catch (RuntimeException e) {
			assertEquals(ActionBuilder.ALREADY_ACTIVATED, e.getMessage());
		}
	}
	
	@Test
	public void testActivateFailMissingAction() {
		actionBuilder.on(Dummy.None).withInput(Dummy.One);
		try {
			actionBuilder.arm();
			fail("Exception expected");
		} catch (RuntimeException e) {
			assertEquals(ActionBuilder.MISSING_ACTION, e.getMessage());
		}
	}
	
	@Test
	public void testActivateFailMissingTrigger() {
		actionBuilder.call(this::dummyMethod).withInput(Dummy.One);
		try {
			actionBuilder.arm();
			fail("Exception expected");
		} catch (RuntimeException e) {
			assertEquals(ActionBuilder.MISSING_TRIGGER, e.getMessage());
		}		
	}
		
	@Test
	public void testActivate() {
		actionBuilder.call(this::dummyMethod).on(Dummy.None).withInput(Dummy.One, Dummy.Two).arm();
		verify(actionManager).configure(any(Enum.class), Mockito.notNull());
		verify(contractManager).consider(Dummy.None);

		ArgumentCaptor<Enum<?>[]> captorEnumArr = ArgumentCaptor.forClass(Enum[].class);
		ArgumentCaptor<Enum<?>> captorEnum = ArgumentCaptor.forClass(Enum.class);
		verify(messageManager).connectInputToTrigger(captorEnum.capture(), captorEnumArr.capture());
		assertEquals(Dummy.None, captorEnum.getValue());
		Enum<?>[] inputProducts = captorEnumArr.getValue();
		assertEquals(2, inputProducts.length);
		assertEquals(Dummy.One, inputProducts[0]);
		assertEquals(Dummy.Two, inputProducts[1]);
		
		boolean wasActivated = (boolean) AccessPrivates.getPrivateFieldOf("hasBeenActivated", actionBuilder);
		assertTrue(wasActivated);
	}
	
	@Test
	public void testActivateNoInput() {
		actionBuilder.call(this::dummyMethod).on(Dummy.None).arm();
	}
}