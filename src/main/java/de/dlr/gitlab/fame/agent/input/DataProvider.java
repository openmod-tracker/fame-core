package de.dlr.gitlab.fame.agent.input;

import java.util.List;
import java.util.Map;
import org.apache.log4j.Logger;
import de.dlr.gitlab.fame.agent.input.data.AttributeData;
import de.dlr.gitlab.fame.agent.input.data.SingleValue;
import de.dlr.gitlab.fame.agent.input.data.ValueList;
import de.dlr.gitlab.fame.data.TimeSeries;
import de.dlr.gitlab.fame.protobuf.Input.InputData.AgentDao;
import de.dlr.gitlab.fame.protobuf.Field.NestedField;
import de.dlr.gitlab.fame.service.LocalServices;
import de.dlr.gitlab.fame.util.Util;

/**
 * Combines raw input data of {@link Agent agents} from protobuf
 * 
 * @author Christoph Schimeczek
 */
public class DataProvider {
	private static final String UNIMPLEMENTED = "Reading not implemented for DataType ";
	private static final String MISSING_STRING = "ENTRY_MISSING";
	private static Logger logger = Logger.getLogger(DataProvider.class);

	private final AgentDao agentDao;
	private final LocalServices localServices;
	private final Map<Integer, TimeSeries> mapOfTimeSeries;

	public DataProvider(AgentDao agentDao, Map<Integer, TimeSeries> mapOfTimeSeries, LocalServices localServices) {
		this.agentDao = agentDao;
		this.mapOfTimeSeries = mapOfTimeSeries;
		this.localServices = localServices;
	}

	public long getId() {
		return agentDao.getId();
	}

	List<NestedField> getFields() {
		return agentDao.getFieldList();
	}

	public LocalServices getLocalServices() {
		return localServices;
	}

	AttributeData<?> getValue(Detail detail, NestedField field) {
		switch (detail.getDataType()) {
			case DOUBLE:
				return getDouble(field);
			case DOUBLE_LIST:
				return getDoubleList(field);
			case INTEGER:
				return getInteger(field);
			case STRING:
				return getString(field);
			case TIMESERIES:
				return getTimeSeries(field);
			case ENUM:
				return getEnum(field, detail);
			default:
				throw Util.logFatalException(logger, UNIMPLEMENTED + detail.getDataType());
		}
	}

	private AttributeData<Double> getDouble(NestedField field) {
		List<Double> doubleValues = field.getDoubleValueList();
		if (doubleValues.size() != 1) {
			throw Util.logFatalException(logger, field.getFieldName() + " contains not exactly one double value.");
		}
		return new SingleValue<Double>(doubleValues.get(0));
	}

	private AttributeData<Double> getDoubleList(NestedField field) {
		List<Double> doubleValues = field.getDoubleValueList();
		return new ValueList<Double>(doubleValues);
	}

	private AttributeData<Integer> getInteger(NestedField field) {
		int intValue = field.getIntValue();
		if (intValue == Integer.MIN_VALUE) {
			throw Util.logFatalException(logger, field.getFieldName() + " contains invalid int " + Integer.MIN_VALUE);
		}
		return new SingleValue<Integer>(intValue);
	}

	private AttributeData<String> getString(NestedField field) {
		String string = field.getStringValue();
		if (string.equals(MISSING_STRING)) {
			throw Util.logFatalException(logger, field.getFieldName() + " contains invalid String: " + MISSING_STRING);
		}
		return new SingleValue<String>(string);
	}

	private AttributeData<TimeSeries> getTimeSeries(NestedField field) {
		Integer seriesId = field.getSeriesId();
		if (seriesId < 0) {
			throw Util.logFatalException(logger, field.getFieldName() + " contains no time series.");
		}
		if (!mapOfTimeSeries.containsKey(seriesId)) {
			throw Util.logFatalException(logger, "Time series referenced in " + field.getFieldName() + " not found.");
		}
		return new SingleValue<TimeSeries>(mapOfTimeSeries.get(seriesId));
	}

	private AttributeData<Enum<?>> getEnum(NestedField field, Detail detail) {
		String enumName = field.getStringValue();
		Enum<?> obtainedEnum;
		try {
			obtainedEnum = detail.getEnumFromString(enumName);
		} catch (IllegalArgumentException e) {
			String errorMessage = "String \"" + enumName + "\" is no valid element in Enum of field " + field.getFieldName();
			throw Util.logFatalException(logger, errorMessage);
		}
		return new SingleValue<Enum<?>>(obtainedEnum);
	}
}