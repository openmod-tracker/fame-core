/**
 * 
 */
package de.dlr.gitlab.fame.util;

import java.util.Random;

/** @author A. Achraf El Ghazi */
public class RandSelect {

	private static Random rand = new Random();

	public static <T> T get(T... items) {
		return items[rand.nextInt(items.length)];
	}

}
