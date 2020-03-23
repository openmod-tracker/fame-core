package de.dlr.fame.service;

import de.dlr.fame.mpi.MpiManager;

/** 
 * Dummy child of {@link Service} to test its functions
 *
 * @author Christoph Schimeczek
 */
public class DummyService extends Service {

	public DummyService(MpiManager mpi) {
		super(mpi);
	}
}