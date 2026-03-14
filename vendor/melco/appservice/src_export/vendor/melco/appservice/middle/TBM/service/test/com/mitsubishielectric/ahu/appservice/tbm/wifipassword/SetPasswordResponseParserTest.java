/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifipassword;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import static junit.framework.Assert.assertFalse;
import static junit.framework.TestCase.assertTrue;

@RunWith(MockitoJUnitRunner.class)
public class SetPasswordResponseParserTest {
    private final int SET_RESPONSE_PACKET_SIZE = 6;

    private SetPasswordResponseParser setPasswordResponseParser;

    @Before
    public void init() {
        setPasswordResponseParser = new SetPasswordResponseParser();
    }

    @Test
    public void checkReadyWholePacket() {
        setPasswordResponseParser.addBytes(new byte[SET_RESPONSE_PACKET_SIZE]);

        assertTrue(setPasswordResponseParser.setResponseReady());
    }

    @Test
    public void checkReadyBiggerPacket() {
        setPasswordResponseParser.addBytes(new byte[SET_RESPONSE_PACKET_SIZE * 2 + 1]);

        assertTrue(setPasswordResponseParser.setResponseReady());
    }

    @Test
    public void checkReadyPartedPacket() {
        setPasswordResponseParser.addBytes(new byte[1]);
        assertFalse(setPasswordResponseParser.setResponseReady());

        setPasswordResponseParser.addBytes(new byte[3]);
        assertFalse(setPasswordResponseParser.setResponseReady());

        setPasswordResponseParser.addBytes(new byte[1]);
        assertFalse(setPasswordResponseParser.setResponseReady());

        setPasswordResponseParser.addBytes(new byte[2]);
        assertTrue(setPasswordResponseParser.setResponseReady());
    }

   @Test
    public void corruptedStartFrameSequence() {
       setPasswordResponseParser.addBytes(new byte[]{0x00, 0x00, 0x01, 0x00, 0x03, 0x01});
       assertFalse(setPasswordResponseParser.result());
   }

    @Test
    public void wrongMessageId() {
        setPasswordResponseParser.addBytes(new byte[]{0x00, 0x00, 0x00, 0x00, 0x02, 0x01});
        assertFalse(setPasswordResponseParser.result());
    }

    @Test
    public void correctPacketPositiveResult() {
        setPasswordResponseParser.addBytes(new byte[]{0x00, 0x00, 0x00, 0x00, 0x03, 0x01});
        assertTrue(setPasswordResponseParser.result());
    }

    @Test
    public void correctPacketNegativeResult() {
        setPasswordResponseParser.addBytes(new byte[]{0x00, 0x00, 0x00, 0x00, 0x03, 0x00});
        assertFalse(setPasswordResponseParser.result());
    }
}
