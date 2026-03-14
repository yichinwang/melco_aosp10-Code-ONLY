/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.configprovider;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EArchitectureTypeTest {

    private final Map<Byte, EArchitectureType> mValues;

    public EArchitectureTypeTest() {
        mValues = new HashMap<Byte, EArchitectureType>()
        {{
           put((byte) 0, EArchitectureType.ATL_LO);
           put((byte) 1, EArchitectureType.ATL_MI);
           put((byte) 2, EArchitectureType.ATL_HI);
           put((byte) 3, EArchitectureType.PNET);
           put((byte) 4, EArchitectureType.CUSW);
           put((byte) 255, EArchitectureType.UNKNOWN);
        }};
    }

    @Test
    public void fromByte() {
        for (Byte archPair : mValues.keySet()) {
            assertEquals(mValues.get(archPair), EArchitectureType.fromByte(archPair));
        }
    }
}
