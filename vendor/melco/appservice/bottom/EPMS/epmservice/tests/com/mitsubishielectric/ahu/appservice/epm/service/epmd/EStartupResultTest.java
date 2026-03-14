/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.epmd;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class EStartupResultTest {
    @Test
    public void fromIntTest() {
        for (int i = 0; i < EStartupResult.values().length; i++) {
            assertEquals(EStartupResult.fromInt(i), EStartupResult.values()[i]);
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void fromIntInvalidValueTest() {
        EStartupResult.fromInt(EStartupResult.values().length);
    }

    @Test(expected = IllegalArgumentException.class)
    public void fromIntNegativeValueTest() {
        EStartupResult.fromInt(-1);
    }
}
