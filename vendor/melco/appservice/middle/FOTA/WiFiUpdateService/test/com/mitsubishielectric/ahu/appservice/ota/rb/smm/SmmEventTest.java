/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.smm;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class SmmEventTest {
    private SmmEvent smmEvent;

    @Before()
    public void setUp() {
        final ESmmEventType INPUT = ESmmEventType.B2D_USER_SESSION_TRIGGERED;
        smmEvent = new SmmEvent(INPUT);
    }

    @Test
    public void SmmEventTest() {
        final ESmmEventType INPUT = ESmmEventType.B2D_USER_SESSION_TRIGGERED;
        smmEvent = new SmmEvent(INPUT);
        ESmmEventType output = smmEvent.getEventType();
        assertEquals(INPUT, output);
        assertEquals(smmEvent.getInt(), 0);
        assertEquals(smmEvent.getString(), null);
    }

    @Test
    public void setString() {
        final String INPUT = "SmmEvent";
        smmEvent.setString(INPUT);
        String output = smmEvent.getString();
        assertEquals(INPUT, output);
    }

    @Test
    public void setInt() {
        final int INPUT = 10;
        smmEvent.setInt(INPUT);
        int output = smmEvent.getInt();
        assertEquals(INPUT, output);
    }

    @Test
    public void setEventType() {
        final ESmmEventType INPUT = ESmmEventType.B2D_DM_ABORTED_UI;
        smmEvent.setEventType(INPUT);
        ESmmEventType output = smmEvent.getEventType();
        assertEquals(INPUT, output);
    }
}