// SPDX-FileCopyrightText: 2024 German Aerospace Center <amiris@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.setup;

import java.util.List;
import de.dlr.gitlab.fame.communication.transfer.Portable;

/** Contains setup information about packages and paths
 * 
 * @author Christoph Schimeczek */
public class Setup {
	private final int maxPortableHierarchyDepth = 100;
	private String outputPath = Constants.DEFAULT_OUTPUT_PATH;
	private String outputFilePrefix = Constants.DEFAULT_FILE_PREFIX;
	private boolean outputFileTimeStamp = Constants.DEFAULT_FILE_TIMESTAMP;
	private boolean outputComplexDisabled = Constants.DEFAULT_COMPLEX_OUTPUTS_DISABLED;
	private int outputInterval = Constants.DEFAULT_OUTPUT_INTERVAL;
	private List<String> outputActiveClassNames = Constants.DEFAULT_ACTIVE_CLASSES;
	private boolean performanceTrackingCommunication = Constants.DEFAULT_TRACK_COMMUNICATION;
	private boolean performanceTrackingRuntimes = Constants.DEFAULT_TRACK_RUNTIMES;

	public int getOutputInterval() {
		return outputInterval;
	}

	public void setOutputInterval(int outputInterval) {
		this.outputInterval = outputInterval;
	}

	public List<String> getOutputActiveClassNames() {
		return outputActiveClassNames;
	}

	public void setOutputActiveClassNames(List<String> activeClassNames) {
		this.outputActiveClassNames = activeClassNames;
	}

	public String getOutputPath() {
		return outputPath;
	}

	public void setOutputPath(String outputPath) {
		this.outputPath = outputPath;
	}

	public void setOutputFilePrefix(String outputFilePrefix) {
		this.outputFilePrefix = outputFilePrefix;
	}

	public String getOutputFilePrefix() {
		return outputFilePrefix;
	}

	public boolean getOutputFileTimeStamp() {
		return outputFileTimeStamp;
	}

	public void setOutputFileTimeStamp(boolean outputFileTimeStamp) {
		this.outputFileTimeStamp = outputFileTimeStamp;
	}

	/** @return maximum depth of hierarchy for {@link Portable} classes */
	public int getMaxPortableHierarchyDepth() {
		return maxPortableHierarchyDepth;
	}

	public boolean getPerformanceTrackingCommunication() {
		return performanceTrackingCommunication;
	}

	public void setPerformanceTrackingCommunication(boolean performanceTrackingCommunication) {
		this.performanceTrackingCommunication = performanceTrackingCommunication;
	}

	public boolean getPerformanceTrackingRuntimes() {
		return performanceTrackingRuntimes;
	}

	public void setPerformanceTrackingRuntimes(boolean performanceTrackingRuntimes) {
		this.performanceTrackingRuntimes = performanceTrackingRuntimes;
	}

	public boolean getOutputComplexDisabled() {
		return outputComplexDisabled;
	}

	public void setOutputComplexDisabled(boolean outputComplexDisabled) {
		this.outputComplexDisabled = outputComplexDisabled;
	}
}