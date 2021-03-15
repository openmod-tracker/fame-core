package de.dlr.gitlab.fame.agent.input;

import java.util.List;
import java.util.Map;
import org.apache.log4j.Logger;
import de.dlr.gitlab.fame.agent.exception.FieldNotFoundException;
import de.dlr.gitlab.fame.agent.exception.MissingSeriesException;
import de.dlr.gitlab.fame.agent.exception.WrongFieldTypeException;
import de.dlr.gitlab.fame.data.TimeSeries;
import de.dlr.gitlab.fame.protobuf.Input.InputData.AgentDao;
import de.dlr.gitlab.fame.protobuf.Field.NestedField;
import de.dlr.gitlab.fame.service.LocalServices;

/**
 * Combines raw input data of {@link Agent agents} from protobuf
 * 
 * @author Christoph Schimeczek
 */
public class InputParameters {
	private static final String MISSING_STRING = "ENTRY_MISSING";
	private static Logger logger = Logger.getLogger(InputParameters.class);

	public interface InputParameter {
		public abstract String name();
	};

	private final AgentDao agentDao;
	private final LocalServices localServices;
	private final Map<Integer, TimeSeries> mapOfTimeSeries;
	private final List<NestedField> inputFields;

	public InputParameters(AgentDao agentDao, Map<Integer, TimeSeries> mapOfTimeSeries, LocalServices localServices) {
		this.agentDao = agentDao;
		this.mapOfTimeSeries = mapOfTimeSeries;
		this.inputFields = agentDao.getFieldList();
		this.localServices = localServices;
	}

	/**
	 * Returns the {@link TimeSeries} corresponding to the given input parameter
	 * 
	 * @param inputField
	 *          specifies which {@link InputParameter} to load
	 * 
	 * @return {@link TimeSeries} corresponding to the given input parameter
	 * 
	 * @throws FieldNotFoundException
	 *           in case no parameter is found in the input data matching the name of the given Enum constant
	 * @throws WrongFieldTypeException
	 *           in case specified parameter contains no {@link TimeSeries}
	 * @throws MissingSeriesException
	 *           in case parameter references a series not contained in TimeSeries section of input file
	 */
	public TimeSeries getTimeSeries(InputParameter inputField)
			throws FieldNotFoundException, WrongFieldTypeException, MissingSeriesException {
		Integer seriesId = getFieldWithName(inputField.name()).getSeriesId();
		if (seriesId < 0) {
			throw new WrongFieldTypeException(inputField + " contains no time series.");
		}
		if (!mapOfTimeSeries.containsKey(seriesId)) {
			throw new MissingSeriesException("Time series referenced in " + inputField + " not found.");
		}
		return mapOfTimeSeries.get(seriesId);
	}

	/**
	 * @return {@link Field} from input data matching the specified fieldName
	 * @throws FieldNotFoundException
	 *           in case no field is found in the input data matching the name of the given Enum constant
	 */
	private NestedField getFieldWithName(String fieldName) throws FieldNotFoundException {
		for (int index = 0; index < inputFields.size(); index++) {
			NestedField field = inputFields.get(index);
			if (field.getFieldName().equals(fieldName)) {
				return field;
			}
		}
		throw new FieldNotFoundException("Field " + fieldName + " not found in input data of agent "
				+ agentDao.getClassName() + "(" + agentDao.getId() + ")");
	}

	/**
	 * Returns int corresponding to the name of the given input parameter
	 * 
	 * @param inputField
	 *          specifies which {@link InputParameter} to load
	 * 
	 * @return int corresponding to the name of the given input field
	 * 
	 * @throws FieldNotFoundException
	 *           in case no parameter is found in the input data matching the name of the given Enum constant
	 * @throws WrongFieldTypeException
	 *           in case specified parameter contains int with value {@link Integer#MIN_VALUE} (invalid)
	 */
	public int getInt(InputParameter inputField) throws FieldNotFoundException, WrongFieldTypeException {
		int intValue = getFieldWithName(inputField.name()).getIntValue();
		if (intValue == Integer.MIN_VALUE) {
			throw new WrongFieldTypeException(inputField + " contains invalid int " + Integer.MIN_VALUE);
		}
		return intValue;
	}

	/**
	 * Returns String corresponding to the name of the given input parameter
	 * 
	 * @param inputField
	 *          specifies which {@link InputParameter} to load
	 * 
	 * @return String corresponding to the name of the given input parameter
	 * 
	 * @throws FieldNotFoundException
	 *           in case no parameter is found in the input data matching the name of the given Enum constant
	 * @throws WrongFieldTypeException
	 *           in case specified parameter contains String with value "ENTRY_MISSING" (invalid)
	 */
	public String getString(InputParameter inputField) throws FieldNotFoundException, WrongFieldTypeException {
		String stringValue = getFieldWithName(inputField.name()).getStringValue();
		if (stringValue.equals(MISSING_STRING)) {
			throw new WrongFieldTypeException(inputField + " contains invalid String: " + MISSING_STRING);
		}
		return stringValue;
	}

	/**
	 * Returns an {@link Enum} corresponding to the given input parameter and specified Enum definition
	 * 
	 * @param inputField
	 *          specifies which {@link InputParameter} to load
	 * @param enumType
	 *          {@link Class} of Enum that contains the requested parameter element
	 * 
	 * @return Enum corresponding to the given input parameter and specified Enum definition
	 * 
	 * @throws FieldNotFoundException
	 *           in case no parameter is found in the input data matching the name of the given Enum constant
	 * @throws WrongFieldTypeException
	 *           in case specified parameter contains String with value "ENTRY_MISSING" (invalid)
	 * @throws RuntimeException
	 *           in case the found String does not match an entry in the specified definition of enumType
	 */
	public <E extends Enum<E>> E getEnum(InputParameter inputField, Class<E> enumType)
			throws FieldNotFoundException, WrongFieldTypeException {
		String enumName = getString(inputField);
		try {
			return Enum.valueOf(enumType, enumName);
		} catch (IllegalArgumentException e) {
			String errorMessage = "String \"" + enumName + "\" is no element in " + enumType.getName();
			logger.fatal(errorMessage);
			throw new RuntimeException(errorMessage);
		}
	}

	/**
	 * Returns double corresponding to the name of the given input parameter
	 * 
	 * @param inputField
	 *          specifies which {@link InputParameter} to load
	 * 
	 * @return double corresponding to the name of the given input parameter
	 * 
	 * @throws FieldNotFoundException
	 *           in case no parameter is found in the input data matching the name of the given Enum constant
	 * @throws WrongFieldTypeException
	 *           in case specified parameter contains no or more than one double value
	 */
	public double getDouble(InputParameter inputField) throws FieldNotFoundException, WrongFieldTypeException {
		List<Double> doubleValues = getFieldWithName(inputField.name()).getDoubleValueList();
		if (doubleValues.size() != 1) {
			throw new WrongFieldTypeException(inputField + " contains not exactly one double value");
		}
		return doubleValues.get(0);
	}

	/**
	 * Returns {@link List} of Doubles corresponding to the name of the given input parameter
	 * 
	 * @param inputField
	 *          specifies which {@link InputParameter} to load
	 * 
	 * @return {@link List} of Doubles corresponding to the name of the given input parameter
	 * 
	 * @throws FieldNotFoundException
	 *           in case no field is found in the input data matching the name of the given Enum constant
	 * @throws WrongFieldTypeException
	 *           in case specified field contains no double values
	 */
	public List<Double> getDoubleList(InputParameter inputField) throws FieldNotFoundException, WrongFieldTypeException {
		List<Double> doubleValues = getFieldWithName(inputField.name()).getDoubleValueList();
		if (doubleValues.size() == 0) {
			throw new WrongFieldTypeException(inputField + " contains no double values");
		}
		return getFieldWithName(inputField.name()).getDoubleValueList();
	}

	public long getId() {
		return agentDao.getId();
	}
	
	public LocalServices getLocalServices() {
		return localServices;
	}
}