package de.dlr.gitlab.fame.communication;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.Arrays;
import org.junit.Test;
import de.dlr.gitlab.fame.communication.message.ContractData;
import de.dlr.gitlab.fame.protobuf.Contracts.ProtoContract;
import de.dlr.gitlab.fame.protobuf.Field.NestedField;
import de.dlr.gitlab.fame.time.TimeStamp;

/** Test cases for class {@link Contract}
 * 
 * @author Christoph Schimeczek */
public class ContractTest {
	private enum Products {
		NoProduct, ProductA
	};

	private long defaultContractId = 65L;

	/** @return a mocked {@link ProtoContract} with the given parameters */
	public static ProtoContract mockProto(long senderId, long receiverId, String productName, long firstTime, long steps,
			long expiration, NestedField... fields) {
		ProtoContract proto = mock(ProtoContract.class);
		when(proto.getSenderId()).thenReturn(senderId);
		when(proto.getReceiverId()).thenReturn(receiverId);
		when(proto.getProductName()).thenReturn(productName);
		when(proto.getFirstDeliveryTime()).thenReturn(firstTime);
		when(proto.getDeliveryIntervalInSteps()).thenReturn(steps);
		when(proto.getExpirationTime()).thenReturn(expiration);
		when(proto.getFieldCount()).thenReturn(fields.length);
		when(proto.getFieldList()).thenReturn(Arrays.asList(fields));
		return proto;
	}

	@Test
	public void constructor_setsContractId() {
		ProtoContract mock = mockProto(0, 1, Products.ProductA.name(), 0, 0, 0);
		Contract contract = new Contract(mock, 21L, Products.ProductA);
		assertEquals(21L, contract.getContractId());
	}

	@Test
	public void constructor_setsProduct() {
		ProtoContract mock = mockProto(0, 1, Products.ProductA.name(), 0, 0, 0);
		Contract contract = new Contract(mock, 0, Products.ProductA);
		assertEquals(Products.ProductA, contract.getProduct());
	}

	@Test
	public void constructor_setsSenderFromProto() {
		ProtoContract mock = mockProto(14L, 1, Products.ProductA.name(), 0, 0, 0);
		Contract contract = new Contract(mock, 0, Products.ProductA);
		assertEquals(14L, contract.getSenderId());
	}

	@Test
	public void constructor_setsReceiverFromProto() {
		ProtoContract mock = mockProto(0, 23L, Products.ProductA.name(), 0, 0, 0);
		Contract contract = new Contract(mock, 0, Products.ProductA);
		assertEquals(23L, contract.getReceiverId());
	}

	@Test
	public void constructor_setsFirstDeliveryTimeFromProto() {
		ProtoContract mock = mockProto(0, 1, Products.ProductA.name(), 99L, 0, 0);
		Contract contract = new Contract(mock, 0, Products.ProductA);
		assertEquals(99L, contract.getFirstDeliveryTime().getStep());
	}

	@Test
	public void constructor_setsDeliveryIntervalFromProto() {
		ProtoContract mock = mockProto(0, 1, Products.ProductA.name(), 0, 10L, 0);
		Contract contract = new Contract(mock, 0, Products.ProductA);
		assertEquals(10L, contract.getDeliveryInterval().getSteps());
	}

	@Test
	public void constructor_setsExpirationTimeFromProto() {
		ProtoContract mock = mockProto(0, 1, Products.ProductA.name(), 0, 0, 100L);
		Contract contract = new Contract(mock, 0, Products.ProductA);
		assertEquals(100L, contract.getExpirationTime().getStep());
	}

	@Test
	public void getNextTimeOfDeliveryAfter_beforeFirstDelivery_returnsFirstDelivery() {
		Contract contract = buildContract(0L, 0L, Products.NoProduct, 10L, 100L, 1000L);
		TimeStamp nextDeliveryTime = contract.getNextTimeOfDeliveryAfter(new TimeStamp(3L));
		assertEquals(10L, nextDeliveryTime.getStep());
	}

	/** @return new Contract with {@link #defaultContractId} and parameters as specified */
	private Contract buildContract(long senderId, long receiverId, Enum<?> product, long firstTime, long steps,
			long expiration, NestedField... fields) {
		ProtoContract mock = mockProto(senderId, receiverId, product.name(), firstTime, steps, expiration, fields);
		return new Contract(mock, defaultContractId, product);
	}

	@Test
	public void getNextTimeOfDeliveryAfter_atFirstDelivery_returnsNextDelivery() {
		Contract contract = buildContract(0L, 0L, Products.NoProduct, 10L, 100L, 1000L);
		TimeStamp nextDeliveryTime = contract.getNextTimeOfDeliveryAfter(new TimeStamp(10L));
		assertEquals(110L, nextDeliveryTime.getStep());
	}

	@Test
	public void getNextTimeOfDeliveryAfter_betweenDeliveries_returnsClosestNextDelivery() {
		Contract contract = buildContract(0L, 0L, Products.NoProduct, 10L, 100L, 1000L);
		TimeStamp nextDeliveryTime = contract.getNextTimeOfDeliveryAfter(new TimeStamp(50L));
		assertEquals(110L, nextDeliveryTime.getStep());
	}

	@Test
	public void getNextTimeOfDeliveryAfter_nextIsBeyondExpiration_returnsEndOfTime() {
		Contract contract = buildContract(0L, 0L, Products.NoProduct, 10L, 100L, 1000L);
		TimeStamp nextDeliveryTime = contract.getNextTimeOfDeliveryAfter(new TimeStamp(950L));
		assertEquals(TimeStamp.LATEST.getStep(), nextDeliveryTime.getStep());
	}

	@Test
	public void getNextTimeOfDeliveryAfter_nextIsOnExpiration_returnsExpirationTime() {
		Contract contract = buildContract(0L, 0L, Products.NoProduct, 10L, 100L, 1010L);
		TimeStamp nextDeliveryTime = contract.getNextTimeOfDeliveryAfter(new TimeStamp(950L));
		assertEquals(1010L, nextDeliveryTime.getStep());
	}

	@Test
	public void getNextTimeOfDeliveryAfter_onFirstDeliveryNextAfterExpiration_returnsEndofTime() {
		Contract contract = buildContract(0L, 0L, Products.NoProduct, 10L, 100L, 100L);
		TimeStamp nextDeliveryTime = contract.getNextTimeOfDeliveryAfter(new TimeStamp(10L));
		assertEquals(TimeStamp.LATEST.getStep(), nextDeliveryTime.getStep());
	}

	@Test
	public void isSender_matchesSenderId_returnTrue() {
		Contract contract = buildContract(42L, 1L, Products.NoProduct, 10L, 100L, 100L);
		assertTrue(contract.isSender(42L));
	}

	@Test
	public void isSender_matchesSenderIdAndReceiver_returnTrue() {
		Contract contract = buildContract(42L, 42L, Products.NoProduct, 10L, 100L, 100L);
		assertTrue(contract.isSender(42L));
	}

	@Test
	public void isSender_notMatchesSender_returnFalse() {
		Contract contract = buildContract(42L, 0L, Products.NoProduct, 10L, 100L, 100L);
		assertFalse(contract.isSender(0L));
	}

	@Test
	public void isActiveAt_beforeFirstDelivery_returnFalse() {
		Contract contract = buildContract(0L, 0L, Products.NoProduct, 10L, 1L, 1000L);
		assertFalse(contract.isActiveAt(new TimeStamp(9L)));
	}

	@Test
	public void isActiveAt_atFirstDelivery_returnTrue() {
		Contract contract = buildContract(0L, 0L, Products.NoProduct, 10L, 1L, 1000L);
		assertTrue(contract.isActiveAt(new TimeStamp(10L)));
	}

	@Test
	public void isActiveAt_beforeExpiration_returnTrue() {
		Contract contract = buildContract(0L, 0L, Products.NoProduct, 10L, 1L, 1000L);
		assertTrue(contract.isActiveAt(new TimeStamp(999L)));
	}

	@Test
	public void isActiveAt_onExpiration_returnTrue() {
		Contract contract = buildContract(0L, 0L, Products.NoProduct, 10L, 1L, 1000L);
		assertTrue(contract.isActiveAt(new TimeStamp(1000L)));
	}

	@Test
	public void isActiveAt_afterExpiration_returnFalse() {
		Contract contract = buildContract(0L, 0L, Products.NoProduct, 10L, 1L, 1000L);
		assertFalse(contract.isActiveAt(new TimeStamp(1001L)));
	}

	@Test
	public void fulfilAfter_deliveryTime_MatchesNextDeliveryTime() {
		TimeStamp now = new TimeStamp(15L);
		Contract contract = buildContract(0L, 0L, Products.NoProduct, 0L, 10L, 20L);
		ContractData result = contract.fulfilAfter(now);
		assertEquals(contract.getNextTimeOfDeliveryAfter(now).getStep(), result.deliveryTime.getStep());
	}

	@Test
	public void fulfilAfter_contractId_isOwnContractId() {
		TimeStamp now = new TimeStamp(15L);
		Contract contract = buildContract(0L, 0L, Products.NoProduct, 0L, 10L, 20L);
		ContractData result = contract.fulfilAfter(now);
		assertEquals(defaultContractId, result.contractId);
	}

	@Test
	public void toString_correctFormat() {
		Contract contract = buildContract(0L, 14L, Products.ProductA, 0L, 10L, 20L);
		assertEquals("Agent 0-->14 <ProductA> [steps 0:20 each 10]", contract.toString());
	}
}