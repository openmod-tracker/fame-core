// SPDX-FileCopyrightText: 2024 German Aerospace Center <amiris@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.setup;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;
import de.dlr.gitlab.fame.mpi.Constants;
import de.dlr.gitlab.fame.mpi.MpiManager;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle;
import de.dlr.gitlab.fame.protobuf.Services.ProtoSetup;
import de.dlr.gitlab.fame.service.Service;

/** Manages cross-process distribution of the simulation's {@link Setup}
 * 
 * @author Christoph Schimeczek */
public class SetupManager extends Service {
	static final String ERR_DEFAULT_SETUP = "No FAME setup.yaml found - proceeding with default values.";
	static final String ERR_INPUT_PACKAGES_EMPTY = "Package definitions in input file are empty. Package definitions in model schema required.";
	static final String WARN_DISABLE_PERFORMANCE_TRACKING = "Performance tracking not possible in parallel mode - disabled.";

	private static Logger logger = LoggerFactory.getLogger(SetupManager.class);
	private Setup setup;
	private final Yaml yaml;

	/** Creates a new {@link SetupManager} using the specified {@link MpiManager} and YAML loader
	 * 
	 * @param mpi {@link MpiManager} coordinating data exchange with other processes
	 * @param yaml {@link Yaml} instance that can read FAME's setup.yaml files */
	SetupManager(MpiManager mpi, Yaml yaml) {
		super(mpi);
		this.yaml = mpi.isInputOutputProcess() ? yaml : null;
	}

	/** Creates a new {@link SetupManager} using the specified {@link MpiManager} to communicate with other processes
	 * 
	 * @param mpi {@link MpiManager} coordinating data exchange with other processes */
	public SetupManager(MpiManager mpi) {
		this(mpi, new Yaml(new Constructor(Setup.class)));
	}

	/** Root process loads setup file and saves content to {@link #setup} member
	 * 
	 * @param setupFileName path to setup file */
	public void loadSetup(String setupFileName) {
		if (mpi.isInputOutputProcess()) {
			setup = loadSetupYaml(setupFileName);
		}
	}

	/** Loads {@link #FAME_SETUP_YAML} from file system; if specified file is not found, a default setup is created
	 * 
	 * @return {@link Setup} */
	private Setup loadSetupYaml(String setupFileName) {
		try {
			InputStream input = new FileInputStream(new File(setupFileName));
			return yaml.loadAs(input, Setup.class);
		} catch (FileNotFoundException e) {
			logger.error(ERR_DEFAULT_SETUP);
			return new Setup();
		}
	}

	public Setup distributeSetup() {
		if (mpi.getProcessCount() > 1) {
			if (mpi.isInputOutputProcess()) {
				ensureNoPerformanceTracking(setup);
				Bundle bundle = createSetupBundle();
				mpi.broadcast(bundle, Constants.INPUT_OUTPUT_PROCESS);
			} else {
				Bundle bundle = mpi.broadcast(null, Constants.INPUT_OUTPUT_PROCESS);
				this.setup = setupFromProto(bundle.getMessage(0).getSetup());
			}
		}
		return setup;
	}

	/** If performance tracking features are activated in given setup, deactivates them and logs */
	void ensureNoPerformanceTracking(Setup setup) {
		if (setup.getPerformanceTrackingCommunication() || setup.getPerformanceTrackingRuntimes()) {
			setup.setPerformanceTrackingCommunication(false);
			setup.setPerformanceTrackingRuntimes(false);
			logger.warn(WARN_DISABLE_PERFORMANCE_TRACKING);
		}
	}

	/** Transforms local {@link #setup} into a {@link Bundle} */
	private Bundle createSetupBundle() {
		ProtoSetup.Builder builder = ProtoSetup.newBuilder();
		builder.setOutputInterval(setup.getOutputInterval());
		builder.addAllOutputActiveClassNames(setup.getOutputActiveClassNames());
		builder.setOutputComplexDisabled(setup.getOutputComplexDisabled());
		return createBundleForSetup(builder);
	}

	/** Transforms {@link ProtoSetup} into {@link Setup} */
	private Setup setupFromProto(ProtoSetup protobuf) {
		Setup setup = new Setup();
		setup.setOutputInterval(protobuf.getOutputInterval());
		setup.setOutputActiveClassNames(protobuf.getOutputActiveClassNamesList());
		setup.setOutputComplexDisabled(protobuf.getOutputComplexDisabled());
		return setup;
	}

	/** @return current Setup */
	Setup getSetup() {
		return setup;
	}
}