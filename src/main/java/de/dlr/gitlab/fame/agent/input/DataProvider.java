package de.dlr.gitlab.fame.agent.input;

import java.util.List;
import java.util.Map;
import org.apache.log4j.Logger;
import de.dlr.gitlab.fame.data.TimeSeries;
import de.dlr.gitlab.fame.protobuf.Input.InputData.AgentDao;
import de.dlr.gitlab.fame.protobuf.Field.NestedField;
import de.dlr.gitlab.fame.service.LocalServices;
import de.dlr.gitlab.fame.util.Util;

/** Combines raw input data of {@link Agent agents} from protobuffer
 * 
 * @author Christoph Schimeczek */
public class DataProvider {
	static final String UNIMPLEMENTED = "Reading not implemented for DataType ";
	static final String NOT_SINGLE_VALUE = "Field contains not exactly one value: ";
	static final String NO_DOUBLE_LIST = "Field contains no entry for double list: ";
	static final String MISSING_INT = "Missing integer value for field: ";
	static final String MISSING_SERIES_ID = "Missing TimeSeries ID for field: ";
	static final String MISSING_SERIES = "Specified TimeSeries not found for field: ";
	static final String MISSING_STRING = "Missing String value for field: ";
	static final String INVALID_ENUM = " is no valid element in Enum of field ";
	static final String MISSING_ENUM = "Missing Enum value for field: ";

	private static Logger logger = Logger.getLogger(DataProvider.class);

	private final AgentDao agentDao;
	private final LocalServices localServices;
	private final Map<Integer, TimeSeries> mapOfTimeSeries;

	public DataProvider(AgentDao agentDao, Map<Integer, TimeSeries> mapOfTimeSeries, LocalServices localServices) {
		this.agentDao = agentDao;
		this.mapOfTimeSeries = mapOfTimeSeries;
		this.localServices = localServices;
	}

	/** @return Id of the connected Agent as specified in the input file */
	public long getAgentId() {
		return agentDao.getId();
	}

	/** @return List of top-level input parameters for the connected Agent (possibly with further inner components) */
	List<NestedField> getFields() {
		return agentDao.getFieldList();
	}

	/** @return Link to the associated computation node's {@link LocalServices} */
	public LocalServices getLocalServices() {
		return localServices;
	}

	/** @return Object stored for the given field with corresponding detail */
	Object getValue(Parameter parameter, NestedField field) {
		switch (parameter.getDataType()) {
			case DOUBLE:
				return getDoubleOrList(parameter, field);
			case INTEGER:
				return getInteger(field);
			case STRING:
				return getString(field);
			case TIMESERIES:
				return getTimeSeries(field);
			case ENUM:
				return getEnum(field, parameter);
			default:
				throw Util.logFatalException(logger, UNIMPLEMENTED + parameter.getDataType());
		}
	}

	private Object getDoubleOrList(Parameter parameter, NestedField field) {
		return parameter.isList() ? getDoubleList(field) : getDouble(field);
	}

	private Double getDouble(NestedField field) {
		if (field.getDoubleValueCount() != 1) {
			throw Util.logFatalException(logger, NOT_SINGLE_VALUE + field.getFieldName());
		}
		return field.getDoubleValue(0);
	}

	private List<Double> getDoubleList(NestedField field) {
		if (field.getDoubleValueCount() == 0) {
			throw Util.logFatalException(logger, NO_DOUBLE_LIST + field.getFieldName());
		}
		return field.getDoubleValueList();
	}

	private Integer getInteger(NestedField field) {
		if (!field.hasIntValue()) {
			throw Util.logFatalException(logger, MISSING_INT + field.getFieldName());
		}
		return field.getIntValue();
	}

	private String getString(NestedField field) {
		if (!field.hasStringValue()) {
			throw Util.logFatalException(logger, MISSING_STRING + field.getFieldName());
		}
		return field.getStringValue();
	}

	private TimeSeries getTimeSeries(NestedField field) {
		if (!field.hasSeriesId()) {
			throw Util.logFatalException(logger, MISSING_SERIES_ID + field.getFieldName());
		}
		Integer seriesId = field.getSeriesId();
		if (!mapOfTimeSeries.containsKey(seriesId)) {
			throw Util.logFatalException(logger, MISSING_SERIES + field.getFieldName());
		}
		return mapOfTimeSeries.get(seriesId);
	}

	private Enum<?> getEnum(NestedField field, Parameter parameter) {
		if (!field.hasStringValue()) {
			throw Util.logFatalException(logger, MISSING_ENUM + field.getFieldName());
		}
		String enumName = field.getStringValue();
		try {
			return parameter.getEnumFromString(enumName);
		} catch (IllegalArgumentException e) {
			throw Util.logFatalException(logger, enumName + INVALID_ENUM + field.getFieldName());
		}
	}
}