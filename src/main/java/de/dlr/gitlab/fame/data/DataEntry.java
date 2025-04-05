// SPDX-FileCopyrightText: 2025 German Aerospace Center <fame@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.data;

/** A data entry of a {@link TimeSeries}; specifies a value at a time step
 * 
 * @author Christoph Schimeczek */
public class DataEntry implements Comparable<DataEntry> {
	static final String ERR_HASHED = "HashCode not designed for class DataEntry";

	final long timeStep;
	final double value;

	/** Creates a {@link DataEntry} from the specified time step and given value
	 * 
	 * @param timeStep time to which the value is associated with
	 * @param value associated to the given time */
	public DataEntry(long timeStep, double value) {
		this.timeStep = timeStep;
		this.value = value;
	}

	/** @return time step of this {@link DataEntry} */
	public long getTimeStep() {
		return timeStep;
	}

	/** @return value assigned to the associated time */
	public double getValue() {
		return value;
	}

	@Override
	public String toString() {
		return "(" + timeStep + ", " + value + ")";
	}

	/** Note: This class has a natural ordering that is inconsistent with equals. */
	@Override
	public int compareTo(DataEntry otherItem) {
		return Long.compare(this.timeStep, otherItem.timeStep);
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (other == null) {
			return false;
		}
		if (!(other instanceof DataEntry)) {
			return false;
		}
		var otherEntry = (DataEntry) other;
		return this.timeStep == otherEntry.timeStep && this.value == otherEntry.value;
	}

	@Override
	public int hashCode() {
		throw new IllegalAccessError(ERR_HASHED);
	}
}