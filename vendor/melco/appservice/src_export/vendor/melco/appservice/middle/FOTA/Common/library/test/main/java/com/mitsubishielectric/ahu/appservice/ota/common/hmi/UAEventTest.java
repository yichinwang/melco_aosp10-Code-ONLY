/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.hmi;

import org.junit.Before;
import org.junit.Test;

import java.util.NoSuchElementException;

import static junit.framework.Assert.fail;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class UAEventTest {
    private UAEvent mUAEvent;

    @Before
    public void setup() {
        try {
            mUAEvent = new UAEvent();
        } catch (NoSuchElementException e) {
            fail("setup(): UAEvent not found. Failed to start.");
        }
    }

    @Test
    public void setAndGetEventType() {
        assertNotNull(mUAEvent);

        // First event
        UAEvent event = mUAEvent.setEventType(EUAEvent.SET_BACKGROUND);
        assertEquals(mUAEvent, event);
        EUAEvent type = mUAEvent.getEventType();
        assertEquals("Event type", EUAEvent.SET_BACKGROUND, type);

        // Last event
        event = mUAEvent.setEventType(EUAEvent.SHOW_INDETERMINATE_PROGRESS);
        assertEquals(mUAEvent, event);
        type = mUAEvent.getEventType();
        assertEquals("Event type", EUAEvent.SHOW_INDETERMINATE_PROGRESS, type);
    }

    @Test
    public void setAndGetStringData() {
        String testString = "Test string";
        assertNotNull(mUAEvent);

        UAEvent event = mUAEvent.setStringData(testString);
        assertEquals(mUAEvent, event);
        String resultString = mUAEvent.getStringData();
        assertEquals("String data", testString, resultString);
    }

    @Test
    public void setAndGetFloatData() {
        float testValue = 42.0f;
        assertNotNull(mUAEvent);

        UAEvent event = mUAEvent.setFloatData(testValue);
        assertEquals(mUAEvent, event);
        float resultValue = mUAEvent.getFloatData();
        assertEquals("Float data", testValue, resultValue, 0.0f);
    }

    @Test
    public void setAndGetIntData() {
        int testValue = 42;
        assertNotNull(mUAEvent);

        UAEvent event = mUAEvent.setIntData(testValue);
        assertEquals(mUAEvent, event);
        int resultValue = mUAEvent.getIntData();
        assertEquals("Int data", testValue, resultValue);
    }
}
