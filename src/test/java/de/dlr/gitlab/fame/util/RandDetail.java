/**
 * 
 */
package de.dlr.gitlab.fame.util;

import java.util.Random;
import de.dlr.gitlab.fame.agent.input.Detail;
import de.dlr.gitlab.fame.agent.input.Detail.DataType;

/** @author A. Achraf El Ghazi */
public class RandDetail {

	Random random = new Random();

	public Detail getInstance() {
		DataType[] enums = Detail.DataType.values();
		DataType randDataType = RandSelect.get(enums);
		if (randDataType != DataType.ENUM) {
			return new Detail(randDataType, random.nextBoolean());
		}
		return getInstance();
	}
	

}
