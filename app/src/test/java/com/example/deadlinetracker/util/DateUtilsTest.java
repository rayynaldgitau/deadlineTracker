package com.example.deadlinetracker.util;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.deadlinetracker.model.Assignment;

import org.junit.Test;

 // Unit tests for deadline status calculations in {@link DateUtils}.
public class DateUtilsTest {

    @Test
    public void isOverdue_returnsTrue_whenIncompleteAndPastDue() {
        long now = 1_000_000L;
        Assignment assignment = new Assignment(
                "uid", "Essay", "ENG101", "", now - 60_000L, Constants.PRIORITY_MEDIUM, false, now
        );
        assertTrue(DateUtils.isOverdue(assignment, now));
        assertFalse(DateUtils.isDueSoon(assignment, now));
    }

    @Test
    public void isOverdue_returnsFalse_whenDone() {
        long now = 1_000_000L;
        Assignment assignment = new Assignment(
                "uid", "Essay", "ENG101", "", now - 60_000L, Constants.PRIORITY_MEDIUM, true, now
        );
        assertFalse(DateUtils.isOverdue(assignment, now));
        assertFalse(DateUtils.isDueSoon(assignment, now));
    }

    @Test
    public void isDueSoon_returnsTrue_within48Hours() {
        long now = 1_000_000L;
        long within24h = now + (24L * 60L * 60L * 1000L);
        Assignment assignment = new Assignment(
                "uid", "Lab", "CS201", "", within24h, Constants.PRIORITY_HIGH, false, now
        );
        assertTrue(DateUtils.isDueSoon(assignment, now));
        assertFalse(DateUtils.isOverdue(assignment, now));
    }

    @Test
    public void isDueSoon_returnsFalse_beyond48Hours() {
        long now = 1_000_000L;
        long in72h = now + (72L * 60L * 60L * 1000L);
        Assignment assignment = new Assignment(
                "uid", "Project", "CS301", "", in72h, Constants.PRIORITY_LOW, false, now
        );
        assertFalse(DateUtils.isDueSoon(assignment, now));
        assertFalse(DateUtils.isOverdue(assignment, now));
    }
}
