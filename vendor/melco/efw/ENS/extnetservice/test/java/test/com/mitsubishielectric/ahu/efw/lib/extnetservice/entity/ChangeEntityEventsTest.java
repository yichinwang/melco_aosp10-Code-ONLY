package com.mitsubishielectric.ahu.efw.lib.extnetservice.entity;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.TestUtils.checkWriteAndReadParcelable;

import junit.framework.TestCase;
import org.junit.Test;

public class ChangeEntityEventsTest extends TestCase {

    @Test
    public void testAvailable() {
        ChangeAvailableEvent availableEvent =
                checkWriteAndReadParcelable(new ChangeAvailableEvent(true));
        assertTrue(availableEvent.isAvailable());
        assertEquals("ChAvlEvt[avl: true]", availableEvent.toString());

        ChangeAvailableEvent unavailableEvent =
                checkWriteAndReadParcelable(new ChangeAvailableEvent(false));
        assertFalse(unavailableEvent.isAvailable());
        assertEquals("ChAvlEvt[avl: false]", unavailableEvent.toString());
    }

    @Test
    public void testExtraData() {
        ChangeExtraDataEvent setExtraDataEvent =
                checkWriteAndReadParcelable(new ChangeExtraDataEvent("X", "Y", null));
        assertEquals("X", setExtraDataEvent.getKey());
        assertEquals("Y", setExtraDataEvent.getNewValue());
        assertNull(setExtraDataEvent.getOldValue());
        assertEquals("ChExtDtEvt[k: X, v: Y, o: null]", setExtraDataEvent.toString());

        ChangeExtraDataEvent unsetExtraDataEvent =
                checkWriteAndReadParcelable(new ChangeExtraDataEvent("Z", null, "A"));
        assertEquals("Z", unsetExtraDataEvent.getKey());
        assertNull(unsetExtraDataEvent.getNewValue());
        assertEquals("A", unsetExtraDataEvent.getOldValue());
        assertEquals("ChExtDtEvt[k: Z, v: null, o: A]", unsetExtraDataEvent.toString());

        checkEventCreateError(() -> new ChangeExtraDataEvent(null, "", ""));
        checkEventCreateError(() -> new ChangeExtraDataEvent("", "", ""));
    }

    public void testFlag() {
        ChangeFlagEvent setFlagEvent = checkWriteAndReadParcelable(new ChangeFlagEvent("X", true));
        assertEquals("X", setFlagEvent.getFlag());
        assertTrue(setFlagEvent.isAdded());
        assertEquals("ChFlgEvt[f:X, a: true]", setFlagEvent.toString());

        ChangeFlagEvent unsetFlagEvent =
                checkWriteAndReadParcelable(new ChangeFlagEvent("D", false));
        assertEquals("D", unsetFlagEvent.getFlag());
        assertFalse(unsetFlagEvent.isAdded());
        assertEquals("ChFlgEvt[f:D, a: false]", unsetFlagEvent.toString());

        checkEventCreateError(() -> new ChangeFlagEvent(null, true));
        checkEventCreateError(() -> new ChangeFlagEvent(null, false));
        checkEventCreateError(() -> new ChangeFlagEvent("", false));
        checkEventCreateError(() -> new ChangeFlagEvent("", false));
    }

    public void testDescribeContent() {
        ChangeAvailableEvent availableEvent = new ChangeAvailableEvent(true);
        assertEquals(0, availableEvent.describeContents());

        ChangeExtraDataEvent extraDataEvent = new ChangeExtraDataEvent("X", "Y", "X");
        assertEquals(0, extraDataEvent.describeContents());

        ChangeFlagEvent flagEvent = new ChangeFlagEvent("X", true);
        assertEquals(0, flagEvent.describeContents());
    }

    public void testCreateArray() {
        assertEquals(0, ChangeAvailableEvent.CREATOR.newArray(0).length);
        assertEquals(10, ChangeAvailableEvent.CREATOR.newArray(10).length);
        assertEquals(0, ChangeAvailableEvent.CREATOR.newArray(-1).length);

        assertEquals(0, ChangeExtraDataEvent.CREATOR.newArray(0).length);
        assertEquals(10, ChangeExtraDataEvent.CREATOR.newArray(10).length);
        assertEquals(0, ChangeExtraDataEvent.CREATOR.newArray(-1).length);

        assertEquals(0, ChangeFlagEvent.CREATOR.newArray(0).length);
        assertEquals(10, ChangeFlagEvent.CREATOR.newArray(10).length);
        assertEquals(0, ChangeFlagEvent.CREATOR.newArray(-1).length);
    }

    private static void checkEventCreateError(Runnable r) {
        try {
            r.run();
            fail("Exception is expected. There are no reasons to create event with null key");
        } catch (IllegalArgumentException e) {
            // exception is expected
        }
    }
}
