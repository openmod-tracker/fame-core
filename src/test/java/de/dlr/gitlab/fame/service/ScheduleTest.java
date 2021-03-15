package de.dlr.gitlab.fame.service;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.TreeMap;
import org.junit.Before;
import org.junit.Test;
import de.dlr.gitlab.fame.agent.Agent;
import de.dlr.gitlab.fame.service.Schedule.SchedulingData;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;
import de.dlr.gitlab.fame.time.TimeSpan;
import de.dlr.gitlab.fame.time.TimeStamp;

public class ScheduleTest {
	private Schedule schedule;
	private TimeStamp startTime = new TimeStamp(0);
	private TimeStamp endTime = new TimeStamp(10);
	private ArrayList<Agent> mockAgents = new ArrayList<>();

	@Before
	public void setup() {
		this.schedule = new Schedule(startTime.getStep(), endTime.getStep());
		mockAgents.add(mock(Agent.class));
		mockAgents.add(mock(Agent.class));
		mockAgents.add(mock(Agent.class));
	}

	@Test
	public void testGetInitialTime() {
		assertEquals(startTime.getStep(), schedule.getInitialTime().getStep());
	}

	@Test
	public void testAddSingleActionFailPast() {
		try {
			schedule.addSingleActionAt(mockAgents.get(0), startTime.earlierBy(new TimeSpan(1)), null);
			fail("Exception expected.");
		} catch (RuntimeException e) {
			assertEquals("Actions can only be scheduled for the future.", e.getMessage());
		}
	}

	@Test
	public void testAddSingleActionFailCurrent() {
		try {
			schedule.addSingleActionAt(mockAgents.get(0), schedule.getCurrentTime(), null);
			fail("Exception expected.");
		} catch (RuntimeException e) {
			assertEquals("Actions can only be scheduled for the future.", e.getMessage());
		}
	}

	@Test
	public void testAddSingleAction() {
		schedule.addSingleActionAt(mockAgents.get(0), startTime, null);
		@SuppressWarnings("unchecked")
		TreeMap<TimeStamp, ArrayList<SchedulingData>> table = (TreeMap<TimeStamp, ArrayList<SchedulingData>>) AccessPrivates
				.getPrivateFieldOf("schedule", schedule);
		assertTrue(table.containsKey(startTime));
		ArrayList<SchedulingData> scheduled = table.get(startTime);
		assertEquals(mockAgents.get(0), scheduled.get(0).getAgent());
	}

	@Test
	public void testAddSingleActions() {
		schedule.addSingleActionAt(mockAgents.get(0), startTime, null);
		schedule.addSingleActionAt(mockAgents.get(1), startTime, null);
		schedule.addSingleActionAt(mockAgents.get(2), startTime, null);
		@SuppressWarnings("unchecked")
		TreeMap<TimeStamp, ArrayList<SchedulingData>> table = (TreeMap<TimeStamp, ArrayList<SchedulingData>>) AccessPrivates
				.getPrivateFieldOf("schedule", schedule);
		assertTrue(table.containsKey(startTime));
		ArrayList<SchedulingData> scheduled = table.get(startTime);
		ArrayList<Agent> agents = new ArrayList<>();
		for (SchedulingData data : scheduled) {
			agents.add(data.getAgent());
		}
		assertTrue(agents.contains(mockAgents.get(0)));
		assertTrue(agents.contains(mockAgents.get(1)));
		assertTrue(agents.contains(mockAgents.get(2)));
	}

	@Test
	public void testGetNextScheduledEntryNoEntry() {
		ArrayList<SchedulingData> entry = schedule.getNextScheduledEntry();
		assertTrue(entry.isEmpty());
	}

	@Test
	public void testGetNextScheduledEntry() {
		TimeStamp scheduledTime = startTime.laterBy(new TimeSpan(5));
		schedule.addSingleActionAt(mockAgents.get(2), scheduledTime.laterBy(new TimeSpan(1)), null);
		schedule.addSingleActionAt(mockAgents.get(0), scheduledTime, null);
		schedule.addSingleActionAt(mockAgents.get(1), scheduledTime.laterBy(new TimeSpan(2)), null);
		ArrayList<SchedulingData> entry = schedule.getNextScheduledEntry();
		assertEquals(mockAgents.get(0), entry.get(0).getAgent());
	}

	@Test
	public void testGetNextScheduledEntryRemovedAfterUsage() {
		TimeStamp scheduledTime = startTime.laterBy(new TimeSpan(5));
		schedule.addSingleActionAt(mockAgents.get(0), scheduledTime, null);
		schedule.getNextScheduledEntry();
		@SuppressWarnings("unchecked")
		TreeMap<TimeStamp, ArrayList<SchedulingData>> table = (TreeMap<TimeStamp, ArrayList<SchedulingData>>) AccessPrivates
				.getPrivateFieldOf("schedule", schedule);
		assertFalse(table.containsKey(scheduledTime));
	}

	@Test
	public void testGetNextScheduledEntryUpdateTime() {
		TimeStamp scheduledTime = startTime.laterBy(new TimeSpan(5));
		schedule.addSingleActionAt(mockAgents.get(0), scheduledTime, null);
		schedule.getNextScheduledEntry();
		TimeStamp currentTime = schedule.getCurrentTime();
		assertEquals(0, currentTime.compareTo(scheduledTime));
	}

	@Test
	public void testgetNextTimeInSchedule() {
		TimeStamp scheduledTime = startTime.laterBy(new TimeSpan(3));
		schedule.addSingleActionAt(mockAgents.get(2), scheduledTime.laterBy(new TimeSpan(1)), null);
		schedule.addSingleActionAt(mockAgents.get(0), scheduledTime, null);
		schedule.addSingleActionAt(mockAgents.get(1), scheduledTime.laterBy(new TimeSpan(2)), null);
		TimeStamp nextTime = schedule.getNextTimeInSchedule();
		assertEquals(0, nextTime.compareTo(scheduledTime));
	}

	@Test
	public void testGetNextTimeInScheduleIsFarFutured() {
		assertEquals(Long.MAX_VALUE, schedule.getNextTimeInSchedule().getStep());
	}

	@Test
	public void testHasTasksRemainingBeyondFinal() {
		schedule.addSingleActionAt(mockAgents.get(0), endTime.laterBy(new TimeSpan(1)), null);
		schedule.addSingleActionAt(mockAgents.get(1), endTime.laterBy(new TimeSpan(2)), null);
		schedule.getNextScheduledEntry();
		assertFalse(schedule.hasTasksRemaining());
	}

	@Test
	public void testHasTasksRemainingEmpty() {
		assertFalse(schedule.hasTasksRemaining());
	}

	@Test
	public void testHasTasksRemaining() {
		schedule.addSingleActionAt(mockAgents.get(0), startTime.laterBy(new TimeSpan(3)), null);
		assertTrue(schedule.hasTasksRemaining());
	}

	@SuppressWarnings("unchecked")
	@Test
	public void testInsertTimeWhenNecessary() {
		TreeMap<TimeStamp, ArrayList<SchedulingData>> scheduleTable = (TreeMap<TimeStamp, ArrayList<SchedulingData>>) AccessPrivates
				.getPrivateFieldOf("schedule", schedule);
		TreeMap<TimeStamp, ArrayList<SchedulingData>> spyOnSchedule = spy(scheduleTable);
		AccessPrivates.setPrivateField("schedule", schedule, spyOnSchedule);
		schedule.addSingleActionAt(mockAgents.get(0), startTime.laterBy(new TimeSpan(1)), null);
		TimeStamp nextScheduledTime = startTime.laterBy(new TimeSpan(2));
		schedule.insertTimeWhenNecessary(nextScheduledTime);
		schedule.insertTimeWhenNecessary(nextScheduledTime);
		verify(spyOnSchedule, times(1)).put(eq(nextScheduledTime), any(ArrayList.class));
		nextScheduledTime = endTime.laterBy(new TimeSpan(1));
		schedule.insertTimeWhenNecessary(nextScheduledTime);
		verify(spyOnSchedule, times(0)).put(eq(nextScheduledTime), any(ArrayList.class));
	}
}