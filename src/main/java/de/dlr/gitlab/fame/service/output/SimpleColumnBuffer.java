// SPDX-FileCopyrightText: 2024 German Aerospace Center <amiris@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.service.output;

import java.util.List;

/** A data output buffer of a single agent that buffers only data for simple columns and ingores complex column data
 * 
 * @author Christoph Schimeczek */

public class SimpleColumnBuffer extends AllColumnBuffer {

	public SimpleColumnBuffer(String className, long agentId, List<Enum<?>> columnList) {
		super(className, agentId, columnList);
	}

	@Override
	public void store(ComplexIndex<?> complexField, Object value) {}
}
