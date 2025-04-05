// SPDX-FileCopyrightText: 2025 German Aerospace Center <fame@dlr.de>
//
// SPDX-License-Identifier: Apache-2.0
package de.dlr.gitlab.fame.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import de.dlr.gitlab.fame.protobuf.Execution.ExecutionData.VersionData;

/** Extract version properties of runtime environment and FAME components
 * 
 * @author Christoph Schimeczek */
public class RuntimeProperties {
	static final String ERR_VERSION_NOT_FOUND = "Could not find FAME version properties - versions not logged to output.";
	static final String ERR_VERSION_MISFORMAT = "Illegal character in FAME version properties - versions not logged to output.";
	static final String ERR_IO = "Unknown error when reading FAME version properties - versions not logged to output.";

	private static final Logger logger = LoggerFactory.getLogger(RuntimeProperties.class);

	private final Properties properties;

	static final String MISSING_PLACEHOLDER = "n/a";

	/** Prevents Finalizer attacks according to CERT Rule OBJ-11 */
	protected final void finalize() throws Throwable {}

	/** Create a new RuntimeProperties object
	 * 
	 * @param properties to store FAME properties in
	 * @param classLoader to load property files with */
	RuntimeProperties(Properties properties, ClassLoader classLoader) {
		this.properties = properties;
		storeFameProperties(classLoader);
		storeSystemProperties();
	}

	/** Load "fame.properties" resource file and save its content to {@link #properties} */
	private void storeFameProperties(ClassLoader classLoader) {
		InputStream inputStream = classLoader.getResourceAsStream("fame.properties");
		if (inputStream == null) {
			logger.error(ERR_VERSION_NOT_FOUND);
		} else {
			try {
				properties.load(inputStream);
			} catch (IOException e) {
				logger.error(ERR_IO);
			} catch (IllegalArgumentException e) {
				logger.error(ERR_VERSION_MISFORMAT);
			}
		}
	}

	/** Load system properties and save them to {@link #properties} */
	private void storeSystemProperties() {
		for (String name : System.getProperties().stringPropertyNames()) {
			properties.setProperty(name, System.getProperty(name));
		}
	}

	/** Create a new RuntimeProperties object */
	RuntimeProperties() {
		this(new Properties(), RuntimeProperties.class.getClassLoader());
	}

	/** Get value for property with given name
	 * 
	 * @param name of the property requested
	 * @return value of the property, or "n/a" if property is not set */
	String getProperty(String name) {
		String value = properties.getProperty(name);
		return value != null ? value : MISSING_PLACEHOLDER;
	}

	/** @return version information about runtime environment and FAME components */
	VersionData getVersions() {
		return VersionData.newBuilder()
				.setOs(getProperty("os.name"))
				.setJvm(getProperty("java.vm.version"))
				.setFameCore(getProperty("fame.core.version"))
				.setFameProtobuf(getProperty("fame.protobuf.version"))
				.build();
	}
}
