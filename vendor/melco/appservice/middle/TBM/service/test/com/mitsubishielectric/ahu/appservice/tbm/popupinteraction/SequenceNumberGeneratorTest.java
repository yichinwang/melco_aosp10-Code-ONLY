/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import org.junit.Test;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorTest {

    private SequenceNumberGenerator sequenceNumberGenerator = new SequenceNumberGenerator(0);

    @Test
    public void getNextValue() {
        assertEquals(sequenceNumberGenerator.getNextValue(), 1);
        assertEquals(sequenceNumberGenerator.getNextValue(), 2);
        assertEquals(sequenceNumberGenerator.getNextValue(), 3);
        assertEquals(sequenceNumberGenerator.getNextValue(), 4);
    }

    @Test
    public void getNextValueMaxInt() {
        sequenceNumberGenerator = new SequenceNumberGenerator(Integer.MAX_VALUE - 1);

        assertEquals(sequenceNumberGenerator.getNextValue(), Integer.MAX_VALUE);
        assertEquals(sequenceNumberGenerator.getNextValue(), 1);
    }

    @Test
    public void getNextValueLess0() {
        sequenceNumberGenerator = new SequenceNumberGenerator(-1);

        assertEquals(sequenceNumberGenerator.getNextValue(), 1);
        assertEquals(sequenceNumberGenerator.getNextValue(), 2);
    }

}