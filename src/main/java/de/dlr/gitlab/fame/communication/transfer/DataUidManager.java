package de.dlr.gitlab.fame.communication.transfer;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Set;
import org.apache.log4j.Logger;
import de.dlr.gitlab.fame.setup.Setup;
import de.dlr.gitlab.fame.util.Reflection;
import de.dlr.gitlab.fame.util.Reflection.ReflectionType;
import de.dlr.gitlab.fame.util.Util;

/**
 * Creates and stores unique identification numbers for all class types implementing {@link Portable}
 * 
 * @author Christoph Schimeczek, Marc Deissenroth
 */
public class DataUidManager {
	private static Logger logger = Logger.getLogger(DataUidManager.class);
	public static final String WARN_NO_PORTABLES = "No Portables found";
	public static final String NO_DEFAULT_CONSTRUCTOR = "Default constructor missing for ";
	public static final String CLASS_NOT_KNOWN = "Class not registered - ensure portablePackages cover class ";
	public static final Comparator<Class<?>> CLASS_COMPARATOR = new Comparator<Class<?>>() {
		@Override
		public int compare(Class<?> c1, Class<?> c2) {
			return c1.getName().compareTo(c2.getName());
		}
	};
	private HashMap<Class<? extends Portable>, Integer> mapClassToId;
	private ArrayList<Constructor<? extends Portable>> constructorsById;

	public DataUidManager(Setup setup) {
		Reflection reflection = new Reflection(ReflectionType.PORTABLE, setup.getPortablePackages());
		Set<Class<? extends Portable>> portableTypes = reflection.getSubTypesOf(Portable.class);
		ArrayList<Class<? extends Portable>> classList = sortClassTypesByName(portableTypes);
		if (classList.size() == 0) {
			logger.warn(WARN_NO_PORTABLES);
		}
		mapClassToId = createClassToIdMap(classList);
		constructorsById = createConstructorList(classList);
	}

	/** @return a sorted {@link ArrayList} of the given {@link Set} of {@link Class}es */
	public static <T> ArrayList<Class<? extends T>> sortClassTypesByName(Set<Class<? extends T>> dataItemClasses) {
		ArrayList<Class<? extends T>> classes = new ArrayList<>(dataItemClasses.size());
		for (Class<? extends T> item : dataItemClasses) {
			classes.add(item);
		}
		Collections.sort(classes, DataUidManager.CLASS_COMPARATOR);
		return classes;
	}

	/**
	 * @return a {@link HashMap} mapping {@link Class}es to an int &ge; 0 based on the order of the given {@link ArrayList}
	 */
	public static <T> HashMap<Class<? extends T>, Integer> createClassToIdMap(ArrayList<Class<? extends T>> classTypes) {
		HashMap<Class<? extends T>, Integer> map = new HashMap<>();
		int index = 0;
		for (Class<? extends T> type : classTypes) {
			map.put(type, index);
			index++;
		}
		return map;
	}

	/** @return an {@link ArrayList} of {@link Constructor}s for given list of {@link Class}es in matching order */
	private ArrayList<Constructor<? extends Portable>> createConstructorList(
			ArrayList<Class<? extends Portable>> classTypes) {
		ArrayList<Constructor<? extends Portable>> constructors = new ArrayList<>();
		for (Class<? extends Portable> type : classTypes) {
			try {
				constructors.add(type.getConstructor());
			} catch (NoSuchMethodException | SecurityException e) {
				throw Util.logFatalException(logger, NO_DEFAULT_CONSTRUCTOR + type.getSimpleName());
			}
		}
		return constructors;
	}

	/** @return unique dataTypeId for object of given class type */
	public int getTypeIdOfClass(Class<? extends Portable> type) {
		Integer result = mapClassToId.get(type);
		if (result == null) {
			throw new RuntimeException(CLASS_NOT_KNOWN + type.getSimpleName());
		}
		return result;
	}

	public Constructor<? extends Portable> getConstructorById(int dataTypeId) {
		return constructorsById.get(dataTypeId);
	}
}