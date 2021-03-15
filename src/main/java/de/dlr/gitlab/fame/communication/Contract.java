package de.dlr.gitlab.fame.communication;

import org.apache.log4j.Logger;
import de.dlr.gitlab.fame.protobuf.Contracts.ProtoContract;
import de.dlr.gitlab.fame.communication.message.ContractData;
import de.dlr.gitlab.fame.communication.message.Message;
import de.dlr.gitlab.fame.time.TimeSpan;
import de.dlr.gitlab.fame.time.TimeStamp;

/**
 * An information delivery contract between two agents
 * 
 * @author Christoph Schimeczek
 */
public class Contract {
	private static Logger logger = Logger.getLogger(Contract.class);
	private final long contractId;
	private final long senderId;
	private final long receiverId;
	private final Enum<?> product;
	private final TimeStamp firstDeliveryTime;
	private final TimeSpan deliveryInterval;
	private final TimeStamp expirationTime;

	public Contract(ProtoContract protoType, long contractId, Enum<?> product) {
		this.contractId = contractId;
		this.senderId = protoType.getSenderId();
		this.receiverId = protoType.getReceiverId();
		this.product = product;
		ensureEqualOrThrow(protoType.getProductName(), product.name());
		this.firstDeliveryTime = new TimeStamp(protoType.getFirstDeliveryTime());
		this.deliveryInterval = new TimeSpan(protoType.getDeliveryIntervalInSteps());
		this.expirationTime = new TimeStamp(protoType.getExpirationTime());
	}

	/**
	 * Ensures that the given two {@link String}s are identical
	 * 
	 * @throws RuntimeException
	 *           if the two strings are not identical
	 */
	private void ensureEqualOrThrow(String productName, String nameOfProduct) {
		if (!productName.equals(nameOfProduct)) {
			String errorMessage = "Product names do not match in Contract protobuffer and @Product";
			logger.fatal(errorMessage);
			throw new RuntimeException(errorMessage);
		}
	}

	public long getContractId() {
		return contractId;
	}

	public long getSenderId() {
		return senderId;
	}

	public long getReceiverId() {
		return receiverId;
	}

	/**
	 * Returns the {@link Product} of the sender agent this contract refers to
	 * 
	 * @return {@link Product} of the sender agent this contract refers to
	 */
	public Enum<?> getProduct() {
		return product;
	}

	/**
	 * Returns the {@link TimeStamp} of the first delivery, i.e. where the sender guarantees the receiver to have received
	 * the contract's information
	 * 
	 * @return {@link TimeStamp} of first delivery
	 */
	public TimeStamp getFirstDeliveryTime() {
		return firstDeliveryTime;
	}

	/**
	 * Returns the {@link TimeSpan} of the delivery interval: The sender guarantees the delivery of update informations
	 * each "delivery interval" times
	 * 
	 * @return {@link TimeStamp} delivery interval of promised information
	 */
	public TimeSpan getDeliveryInterval() {
		return deliveryInterval;
	}

	/**
	 * Returns the {@link TimeStamp} at which the contract will automatically expire and end without further notice, i.e.
	 * no further information is to be delivered <b>after</b> the expiration time.
	 * 
	 * @return expiration TimeStamp
	 */
	public TimeStamp getExpirationTime() {
		return expirationTime;
	}

	/**
	 * Returns the next {@link TimeStamp} where at this contract guarantees delivery <b>after</b> the given TimeStamp
	 * 
	 * @return next {@link TimeStamp} where at this contract guarantees delivery <b>after</b> the given TimeStamp. <br>
	 *         If the contract will be expired by then, the largest possible future time is returned<br>
	 *         If the given TimeStamp is before the first delivery time, the initial first time of delivery is returned.  
	 */
	public TimeStamp getNextTimeOfDeliveryAfter(TimeStamp currentTime) {
		long timeAfterContractBegin = currentTime.getStep() - firstDeliveryTime.getStep();
		if (timeAfterContractBegin < 0) {
			return firstDeliveryTime;
		} else if (timeAfterContractBegin == 0) {
			TimeStamp nextDelivery = firstDeliveryTime.laterBy(deliveryInterval);
			return nextDelivery.isLessEqualTo(expirationTime) ? nextDelivery : TimeStamp.LATEST;
		} else {
			long timeAfterLastDelivery = timeAfterContractBegin % deliveryInterval.getSteps();
			long remainingTimeToNextDelivery = deliveryInterval.getSteps() - timeAfterLastDelivery;
			TimeStamp nextDelivery = currentTime.laterBy(new TimeSpan(remainingTimeToNextDelivery));
			return nextDelivery.isLessEqualTo(expirationTime) ? nextDelivery : TimeStamp.LATEST;
		}
	}

	public boolean isSender(long ownAgentId) {
		return ownAgentId == senderId;
	}

	/**
	 * Returns true if this {@link Contract} is active at the given {@link TimeStamp time}, i.e. the given time is greater
	 * than or equal to the {@link #firstDeliveryTime} and lesser than or equal to {@link #expirationTime}
	 */
	public boolean isActiveAt(TimeStamp time) {
		return time.isLessEqualTo(expirationTime) && time.isGreaterEqualTo(firstDeliveryTime);
	}

	/**
	 * Returns a {@link ContractData} item that can be added to a {@link Message} to indicate that this {@link Contract}
	 * will be fulfilled for the next contracted {@link TimeStamp} after the given one.
	 * 
	 * @return {@link ContractData} matching this {@link Contract}
	 */
	public ContractData fulfilAfter(TimeStamp time) {
		return new ContractData(getContractId(), getNextTimeOfDeliveryAfter(time));
	}
}