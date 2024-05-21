// SPDX-FileCopyrightText: 2024 German Aerospace Center <amiris@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.setup;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;
import de.dlr.gitlab.fame.communication.message.DataItem;
import de.dlr.gitlab.fame.logging.Logging;
import de.dlr.gitlab.fame.mpi.Constants;
import de.dlr.gitlab.fame.mpi.MpiManager;
import de.dlr.gitlab.fame.protobuf.Model.ModelData.JavaPackages;
import de.dlr.gitlab.fame.protobuf.Mpi.Bundle;
import de.dlr.gitlab.fame.protobuf.Services.ProtoSetup;
import de.dlr.gitlab.fame.service.Service;

/** Manages cross-process distribution of the simulation's {@link Setup}
 * 
 * @author Christoph Schimeczek */
public class SetupManager extends Service {
	static final String ERR_DEFAULT_SETUP = "No FAME setup.yaml found - proceeding with default values.";
	static final String ERR_DOUBLE_DEFINITION = "Package names must not be defined in model schema AND setup.yaml. Please remove latter one.";
	static final String WARN_DEPRECATED_PACKAGES = "Package name definition in setup.yaml is deprecated. Support will be removed in later versions of FAME-Core.";
	static final String WARN_FAMEIO_OLD = "The input file has no package definitions. Consider updating FAME-Io.";
	static final String WARN_INPUT_PACKAGES_EMPTY = "Package definitions in input file are empty. Consider moving package definitions to model schema.";

	private static List<String> MessagePackageNames = new ArrayList<String>();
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

	/** Replaces package lists with given values - throws an error if any package list was also defined in setup
	 * 
	 * @param agents list of package names containing Agents
	 * @param dataItems list of package names containing DataItems
	 * @param portables list of package names containing Portables */
	public void updatePackageNames(JavaPackages packages) {
		boolean hasPackagesinSetup = false;
		if (!setup.getAgentPackages().isEmpty() || !setup.getMessagePackages().isEmpty()
				|| setup.getPortablePackages().isEmpty()) {
			logger.warn(WARN_DEPRECATED_PACKAGES);
			hasPackagesinSetup = true;
		}
		if (packages == null) {
			logger.warn(WARN_FAMEIO_OLD);
			return;
		}
		if (packages.getAgentList().isEmpty() && packages.getDataItemList().isEmpty()) {
			logger.warn(WARN_INPUT_PACKAGES_EMPTY);
			return;
		}
		if (hasPackagesinSetup) {
			throw Logging.logFatalException(logger, ERR_DOUBLE_DEFINITION);
		}
		setup.setAgentPackages(packages.getAgentList());
		setup.setMessagePackages(packages.getDataItemList());
		setup.setPortablePackages(packages.getPortableList());
	}

	public Setup distributeSetup() {
		if (mpi.isInputOutputProcess()) {
			setup.ensurePackageListsAreConsistent();
			Bundle bundle = createSetupBundle();
			mpi.broadcast(bundle, Constants.INPUT_OUTPUT_PROCESS);
		} else {
			Bundle bundle = mpi.broadcast(null, Constants.INPUT_OUTPUT_PROCESS);
			this.setup = setupFromProto(bundle.getMessage(0).getSetup());
		}
		SetupManager.MessagePackageNames = setup.getMessagePackages();
		return setup;
	}

	/** Transforms local {@link #setup} into a {@link Bundle} */
	private Bundle createSetupBundle() {
		ProtoSetup.Builder builder = ProtoSetup.newBuilder();
		builder.setOutputPath(setup.getOutputPath());
		builder.setOutputFilePrefix(setup.getOutputFilePrefix());
		builder.setOutputFileTimeStamp(setup.getOutputFileTimeStamp());
		builder.addAllAgentPackageNames(setup.getAgentPackages());
		builder.addAllMessagePackageNames(setup.getMessagePackages());
		builder.addAllPortablePackageNames(setup.getPortablePackages());
		return createBundleForSetup(builder);
	}

	/** Transforms {@link ProtoSetup} into {@link Setup} */
	private Setup setupFromProto(ProtoSetup protobuf) {
		Setup setup = new Setup();
		setup.setOutputPath(protobuf.getOutputPath());
		setup.setOutputFilePrefix(protobuf.getOutputFilePrefix());
		setup.setOutputFileTimeStamp(protobuf.getOutputFileTimeStamp());
		setup.setAgentPackages(protobuf.getAgentPackageNamesList());
		setup.setMessagePackages(protobuf.getMessagePackageNamesList());
		setup.setPortablePackages(protobuf.getPortablePackageNamesList());
		return setup;
	}

	/** @return current Setup */
	Setup getSetup() {
		return setup;
	}

	/** Returns an unmodifiable List of all package names containing types derived from {@link DataItem}
	 * 
	 * @return unmodifiable {@link List} of packageName {@link String}s */
	public static List<String> getMessagePackageNames() {
		return Collections.unmodifiableList(MessagePackageNames);
	}
}