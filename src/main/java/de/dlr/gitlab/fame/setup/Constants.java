// SPDX-FileCopyrightText: 2024 German Aerospace Center <amiris@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.setup;

import java.util.ArrayList;
import java.util.List;

/** Setup constants
 * 
 * @author Christoph Schimeczek */
public final class Constants {
	public static final String DEFAULT_OUTPUT_PATH = "./result/";
	public static final String DEFAULT_FILE_PREFIX = "FameResult";
	public static final int DEFAULT_OUTPUT_INTERVAL = 100;
	public static final boolean DEFAULT_FILE_TIMESTAMP = true;
	public static final boolean DEFAULT_COMPLEX_OUTPUTS_DISABLED = false;
	public static final List<String> DEFAULT_ACTIVE_CLASSES = new ArrayList<>();
	public static final boolean DEFAULT_TRACK_COMMUNICATION = false;
	public static final boolean DEFAULT_TRACK_RUNTIMES = false;
}