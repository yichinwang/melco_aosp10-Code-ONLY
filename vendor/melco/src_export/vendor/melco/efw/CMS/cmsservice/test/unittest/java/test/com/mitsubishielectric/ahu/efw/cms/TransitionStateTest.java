package com.mitsubishielectric.ahu.efw.cms;

import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState;
import junit.framework.TestCase;

public class TransitionStateTest extends TestCase {

    public void testFindStateByName() {
       assertEquals(TransitionState.DISCONNECTED_ALL, TransitionState.findStateByName("DISCONNECTED_ALL"));
    }

    public void testFindStateByNameReturnsNull() {
        assertNull(TransitionState.findStateByName("fail"));
    }

    public void testFindStateByNameIfValueIsNull() {
        assertNull(TransitionState.findStateByName(null));
    }

    public void testFindStateByOrdinal() {
        assertEquals(TransitionState.DISCONNECTED_ALL, TransitionState.findStateByOrdinal(TransitionState.DISCONNECTED_ALL.ordinal()));
    }

    public void testFindStateByOrdinalReturnsNull() {
        assertNull(TransitionState.findStateByOrdinal(-1));
        assertNull(TransitionState.findStateByOrdinal(TransitionState.values().length + 1));
    }
}
