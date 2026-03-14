/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifipassword;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertFalse;
import static junit.framework.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(MockitoJUnitRunner.class)
public final class GetPasswordResponseParserTest {
    private final String testPassword = "0xf0d8gb#1g&ds80_";
    private final byte[] passwordBytes = testPassword.getBytes(StandardCharsets.US_ASCII);

    private GetPasswordResponseParser getPasswordResponseParser;

    @Before
    public void init() {
        getPasswordResponseParser = new GetPasswordResponseParser();
    }

    @Test
    public void incorrectHeaderTest() {
        getPasswordResponseParser.addBytes(new byte[]{0x00, 0x00, 0x01, 0x00, 0x02, 0x01, 0x15});
        assertTrue(getPasswordResponseParser.getResponseReady());
        assertNull(getPasswordResponseParser.result());
    }

    @Test
    public void incorrectMessageIdTest() {
        getPasswordResponseParser.addBytes(new byte[]{0x00, 0x00, 0x00, 0x00, 0x03, 0x01, 0x15});
        assertTrue(getPasswordResponseParser.getResponseReady());
        assertNull(getPasswordResponseParser.result());
    }

    @Test
    public void zeroDataSizeTest() {
        getPasswordResponseParser.addBytes(new byte[]{0x00, 0x00, 0x00, 0x00, 0x02, 0x00});
        assertTrue(getPasswordResponseParser.getResponseReady());
        assertNull(getPasswordResponseParser.result());
    }

    @Test
    public void correctPartedPacketTest() {

        getPasswordResponseParser.addBytes(new byte[]{0x00, 0x00});
        assertFalse(getPasswordResponseParser.getResponseReady());

        getPasswordResponseParser.addBytes(new byte[]{0x00});
        assertFalse(getPasswordResponseParser.getResponseReady());

        getPasswordResponseParser.addBytes(new byte[]{0x00});
        assertFalse(getPasswordResponseParser.getResponseReady());

        getPasswordResponseParser.addBytes(new byte[]{0x01, (byte) testPassword.length()});
        assertFalse(getPasswordResponseParser.getResponseReady());

        getPasswordResponseParser.addBytes(Arrays.copyOfRange(passwordBytes, 0, 5));
        assertFalse(getPasswordResponseParser.getResponseReady());

        getPasswordResponseParser.addBytes(Arrays.copyOfRange(passwordBytes, 5,
                passwordBytes.length));
        assertTrue(getPasswordResponseParser.getResponseReady());

        assertEquals(testPassword, getPasswordResponseParser.result());
    }

    @Test
    public void correctWholePacketTest() {

        byte[] header = {0x00, 0x00, 0x00, 0x00, 0x01, (byte) testPassword.length()};

        byte[] packet = Arrays.copyOf(header, header.length + passwordBytes.length);

        System.arraycopy(passwordBytes, 0, packet, header.length, passwordBytes.length);

        getPasswordResponseParser.addBytes(packet);
        assertTrue(getPasswordResponseParser.getResponseReady());

        assertEquals(testPassword, getPasswordResponseParser.result());
    }
}
