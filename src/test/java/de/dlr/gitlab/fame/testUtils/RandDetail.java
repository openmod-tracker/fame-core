package de.dlr.gitlab.fame.testUtils;

import java.util.Random;
import de.dlr.gitlab.fame.agent.input.Detail;
import de.dlr.gitlab.fame.agent.input.Detail.DataType;

/** @author A. Achraf El Ghazi */
public final class RandDetail {
	private static Random random = new Random();

	/** @return random Detail (but not of Type {@link DataType#ENUM}) */
	public static Detail pick() {
		DataType[] enums = Detail.DataType.values();
		DataType randDataType = RandSelect.pickOneOf(enums); 
		if (randDataType != DataType.ENUM) {
			return new Detail(randDataType, random.nextBoolean());
		}
		return pick();
	}
}
