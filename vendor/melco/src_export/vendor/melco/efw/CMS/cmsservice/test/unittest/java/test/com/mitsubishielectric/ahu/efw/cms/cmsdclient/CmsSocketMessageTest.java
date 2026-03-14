/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import static com.mitsubishielectric.ahu.efw.cms.cmsdclient.CmsMsgType.GET_AP_CURRENT_CHANNEL_MSG;
import static com.mitsubishielectric.ahu.efw.cms.cmsdclient.CmsMsgType.INVALID_MSG;
import static com.mitsubishielectric.ahu.efw.cms.cmsdclient.CmsMsgType.UEVENT_MSG;

import junit.framework.TestCase;

public class CmsSocketMessageTest extends TestCase {

    public void testGetType() {
        CmsSocketMessage message = new CmsSocketMessage(
                new byte[]{0, 0, 0, 4, GET_AP_CURRENT_CHANNEL_MSG.toByte(), 1, 2, 3});
        assertEquals(GET_AP_CURRENT_CHANNEL_MSG, message.getType());

        message = new CmsSocketMessage(UEVENT_MSG);
        assertEquals(UEVENT_MSG, message.getType());

        message = new CmsSocketMessage(new byte[]{0, 0, 0, 4, 42, 1, 2, 3});
        assertEquals(INVALID_MSG, message.getType());
    }

    public void testGetPayload() {
        CmsSocketMessage message = new CmsSocketMessage(UEVENT_MSG);
        assertEquals(0, message.getPayload().length);

        byte[] payload = new byte[]{0, 0, 0, 3, 1, 2, 3};
        message.setPayload(payload);
        byte[] actualPayload = message.getPayload();
        assertEquals(payload.length, actualPayload.length);
        for (int i = 0; i < payload.length; i++) {
            assertEquals(payload[i], actualPayload[i]);
        }

        message = new CmsSocketMessage(payload);
        actualPayload = message.getPayload();
        assertEquals(2, actualPayload.length);
        assertEquals(2, actualPayload[0]);
        assertEquals(3, actualPayload[1]);
    }

    public void testToByteArray() {
        CmsSocketMessage uEvent = new CmsSocketMessage(UEVENT_MSG);
        byte type = uEvent.getType().toByte();
        byte[] expected = {0, 0, 0, 1, type};
        byte[] actual = uEvent.toByteArray();
        assertEquals(expected.length, actual.length);
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], actual[i]);
        }

        byte[] payload = {1, 2, 3, 4};
        uEvent.setPayload(payload);
        expected = new byte[]{0, 0, 0, 5, type, 1, 2, 3, 4};
        actual = uEvent.toByteArray();
        assertEquals(expected.length, actual.length);
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], actual[i]);
        }
    }
}
