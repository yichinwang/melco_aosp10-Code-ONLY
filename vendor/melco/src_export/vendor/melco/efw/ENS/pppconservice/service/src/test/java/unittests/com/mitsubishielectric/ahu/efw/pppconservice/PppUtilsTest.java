package com.mitsubishielectric.ahu.efw.pppconservice;

import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_INCORRECT_ID_FOR_TESTING;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ON_CREATE;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppUtils.getLogdogMessageById;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppUtils.toStringOrNull;

import junit.framework.TestCase;

public class PppUtilsTest extends TestCase {

    public void testToStringOrNull() {
        assertEquals("null", toStringOrNull(null));
        assertEquals("1234", toStringOrNull(1234));
    }

    public void testGetLogdogMessageById() {
        assertEquals("PCS. onCreate.", getLogdogMessageById(PPP_ON_CREATE));
        assertEquals(
                "No Logdog message found with ID: " + PPP_INCORRECT_ID_FOR_TESTING,
                getLogdogMessageById(PPP_INCORRECT_ID_FOR_TESTING));
    }
}
