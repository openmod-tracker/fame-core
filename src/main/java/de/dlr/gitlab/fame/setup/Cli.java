// SPDX-FileCopyrightText: 2024 German Aerospace Center <amiris@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.setup;

import java.util.Collections;
import java.util.List;
import de.dlr.gitlab.fame.mpi.MpiFacade.MpiMode;

/** Setup constants
 * 
 * @author Christoph Schimeczek */
public final class Cli {
	public static final class Defaults {
		public static final int HIERARCHY_DEPTH = 100;
		public static final String[] MPI_ARGS = new String[0];
		public static final MpiMode MPI_MODE = MpiMode.SINGLE_CORE;
		public static final String INPUT_FILE = "input.pb";
		public static final String OUTPUT_PATH = "./";
		public static final String OUTPUT_FILE = "output";
		public static final int OUTPUT_INTERVAL = 100;
		public static final boolean ADD_TIMESTAMP = false;
		public static final boolean OUTPUT_COMPLEX = false;
		public static final List<String> OUTPUT_AGENTS = Collections.emptyList();
		public static final boolean TRACK_EXCHANGE = false;
		public static final boolean TRACK_RUNTIME = false;
	}

	public static final class Help {
		public static final String HELP = "show a help message";
		public static final String MPI_ARGS = "3 positional arguments required in PARALLEL mpi-mode only; provided by mpi starter - do not specify manually!";
		public static final String MPI_MODE = "select execution mode: [SINGLE_CORE, PARALLEL]; default: ${DEFAULT-VALUE}";
		public static final String INPUT_FILE = "path to input protobuf file; default: ${DEFAULT-VALUE}";
		public static final String HIERARCH_DEPTH = "maximum number of inner elements for Portables; default: ${DEFAULT-VALUE}";
		public static final String OUTPUT_PATH = "path to where the ouput file will be created - folders must already exist; default: ${DEFAULT-VALUE}";
		public static final String OUTPUT_FILE = "name of the output file that will be created; omit '.pb' - file ending, it will be added automatically; default: ${DEFAULT-VALUE}";
		public static final String ADD_TIMESTAMP = "enable to attach a timestamp to the output file name; default: ${DEFAULT-VALUE}";
		public static final String OUTPUT_COMPLEX = "enable to also write complex output to file; default: ${DEFAULT-VALUE}";
		public static final String OUTPUT_INTERVAL = "tick interval after which stored outputs are flushed to file; default: ${DEFAULT-VALUE}";
		public static final String OUTPUT_AGENTS = "Comma-separeted list of Agent classes whose outputs will be written to file - leave out to activate output of all agent classes; do not add spaces between list items; default: ${DEFAULT-VALUE}";
		public static final String TRACK_EXCHANGE = "enable to track exchange of message between agents; mpi-mode=SingleCore only; default: ${DEFAULT-VALUE}";
		public static final String TRACK_RUNTIME = "enable to track runtime of agent actions; mpi-mode=SingleCore only; default: ${DEFAULT-VALUE}";
	}
}