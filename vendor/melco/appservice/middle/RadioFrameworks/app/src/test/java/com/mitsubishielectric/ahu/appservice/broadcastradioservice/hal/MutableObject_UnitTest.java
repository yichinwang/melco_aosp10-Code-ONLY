package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;

public class MutableObject_UnitTest {

    /*
     * UnitTest_MutableObject_1
     */

    @Test
    public void UnitTest_MutableObject_1() {

        MutableObject<Object> object = new MutableObject<>();
        assertEquals(null, object.value);
    }

    /*
     * UnitTest_MutableObject_2
     */

    @Test
    public void UnitTest_MutableObject_2() {

        MutableObject<String> object = new MutableObject<>("Test");
        assertEquals("Test", object.value);
    }

}
