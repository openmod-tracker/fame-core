package de.dlr.gitlab.fame.service;

import java.util.Map;
import de.dlr.gitlab.fame.agent.exception.MissingSeriesException;
import de.dlr.gitlab.fame.data.TimeSeries;

/**
 * Provides {@link TimeSeries} on this process to other components
 * 
 * @author Christoph Schimeczek, Marc Deissenroth
 */
public class TimeSeriesProvider {
	public static final String MISSING_SERIES = "TimeSeries not found for ID: ";
	private final Map<Integer, TimeSeries> mapOfSeries;

	public TimeSeriesProvider(Map<Integer, TimeSeries> mapOfSeries) {
		this.mapOfSeries = mapOfSeries;
	}

	/**
	 * Returns the {@link TimeSeries} of the given ID as specified in the configuration protobuf file
	 * 
	 * @return {@link TimeSeries} of given ID
	 * @throws MissingSeriesException
	 *           if TimeSeries is not known
	 */
	public TimeSeries getSeriesById(int timeSeriesId) throws MissingSeriesException {
		ensureSeriesExists(timeSeriesId);
		return mapOfSeries.get(timeSeriesId);
	}

	/**
	 * @throws MissingSeriesException
	 *           if specified TimeSeries by ID is not listed in {@link #mapOfSeries}
	 *           
	 */
	private void ensureSeriesExists(int timeSeriesId) throws MissingSeriesException {
		if (!mapOfSeries.containsKey(timeSeriesId)) {
			throw new MissingSeriesException(MISSING_SERIES + timeSeriesId);
		}
	}

	/** @return Map of all TimeSeries and their corresponding IDs */
	Map<Integer, TimeSeries> getMapOfTimeSeries() {
		return mapOfSeries;
	}	
}