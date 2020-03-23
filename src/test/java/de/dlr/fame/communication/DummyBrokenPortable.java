package de.dlr.fame.communication;

import de.dlr.fame.communication.transfer.ComponentCollector;
import de.dlr.fame.communication.transfer.ComponentProvider;
import de.dlr.fame.communication.transfer.Portable;

/**
 * Class to simulate a missing public Constructor 
 *
 * @author Christoph Schimeczek
 */
public class DummyBrokenPortable implements Portable {

	private DummyBrokenPortable() {}
	
	@Override
	public void addComponentsTo(ComponentCollector collector) {}

	@Override
	public void populate(ComponentProvider provider) {}
}