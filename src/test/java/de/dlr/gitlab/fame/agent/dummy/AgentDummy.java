// SPDX-FileCopyrightText: 2025 German Aerospace Center <fame@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.agent.dummy;

import de.dlr.gitlab.fame.agent.Agent;
import de.dlr.gitlab.fame.agent.input.DataProvider;
import de.dlr.gitlab.fame.communication.Product;

public class AgentDummy extends Agent {
	@Product
	public enum MyProducts {
		ProdA, ProdB
	};

	public AgentDummy(DataProvider param) {
		super(param);
	}
}