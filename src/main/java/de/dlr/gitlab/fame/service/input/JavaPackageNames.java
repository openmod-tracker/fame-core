// SPDX-FileCopyrightText: 2025 German Aerospace Center <fame@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.service.input;

import java.util.List;
import de.dlr.gitlab.fame.agent.Agent;
import de.dlr.gitlab.fame.communication.message.DataItem;
import de.dlr.gitlab.fame.communication.transfer.Portable;
import de.dlr.gitlab.fame.protobuf.Model.ModelData;
import de.dlr.gitlab.fame.protobuf.Model.ModelData.JavaPackages;

/** Contains lists of Java packages names that contain {@link Agent}s, {@link DataItem}s and {@link Portable}s
 * 
 * @author Christoph Schimeczek */
public class JavaPackageNames {
	private final JavaPackages javaPackages;

	public JavaPackageNames(ModelData modelData) {
		this.javaPackages = modelData.getPackageDefinition();
	}

	/** @return Names of all packages that may contain {@link Agent}s for this simulation */
	public List<String> getAgentPackages() {
		return javaPackages.getAgentsList();
	}

	/** @return Names of all packages that may contain {@link DataItem}s for this simulation */
	public List<String> getDataItemPackages() {
		return javaPackages.getDataItemsList();
	}

	/** @return Names of all packages that may contain {@link Portable}s for this simulation */
	public List<String> getPortablePackages() {
		return javaPackages.getPortablesList();
	}
}
