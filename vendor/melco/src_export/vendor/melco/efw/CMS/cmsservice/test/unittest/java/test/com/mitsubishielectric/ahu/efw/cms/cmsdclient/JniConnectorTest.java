/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import android.support.annotation.NonNull;

import junit.framework.TestCase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class JniConnectorTest extends TestCase {

    public void testReadWriteMessage() {
        final byte[] payload = new byte[]{0x05, 0x05, 0x05};
        final CmsSocketMessage testMessage = new CmsSocketMessage(CmsMsgType.UEVENT_MSG);
        testMessage.setPayload(payload);

        MockJniCallWrapper wrapper = spy(new MockJniCallWrapper());
        JniConnector connector = new JniConnector(wrapper);
        connector.writeMessage(testMessage);
        verify(wrapper, times(1)).writeRawMessage(any());

        List<CmsSocketMessage> messageList = connector.readMessageList();
        verify(wrapper, times(1)).readRawMessage();
        assertEquals(1, messageList.size());
        assertEquals(CmsMsgType.UEVENT_MSG, messageList.get(0).getType());
        assertTrue(Arrays.equals(messageList.get(0).getPayload(), payload));
    }

    public void testReadWriteMultipleMessage() {
        final byte[] payload1 = new byte[]{0x05, 0x05, 0x05};
        final byte[] payload3 = new byte[]{0x06, 0x06, 0x06};
        final CmsSocketMessage msg1 = new CmsSocketMessage(CmsMsgType.UEVENT_MSG);
        final CmsSocketMessage msg2 = new CmsSocketMessage(CmsMsgType.GET_AP_CHANNEL_LIST_MSG);
        final CmsSocketMessage msg3 = new CmsSocketMessage(CmsMsgType.GET_AP_RSSI_MSG);
        msg1.setPayload(payload1);
        msg3.setPayload(payload3);

        MockJniCallWrapper wrapper = spy(new MockJniCallWrapper());
        JniConnector connector = new JniConnector(wrapper);
        connector.writeMessage(msg1);
        connector.writeMessage(msg2);
        connector.writeMessage(msg3);
        verify(wrapper, times(3)).writeRawMessage(any());

        List<CmsSocketMessage> messageList = connector.readMessageList();
        verify(wrapper, times(1)).readRawMessage();
        assertEquals(3, messageList.size());
        assertEquals(CmsMsgType.UEVENT_MSG, messageList.get(0).getType());
        assertTrue(Arrays.equals(messageList.get(0).getPayload(), payload1));

        assertEquals(CmsMsgType.GET_AP_CHANNEL_LIST_MSG, messageList.get(1).getType());
        assertEquals(0, messageList.get(1).getPayload().length);

        assertEquals(CmsMsgType.GET_AP_RSSI_MSG, messageList.get(2).getType());
        assertTrue(Arrays.equals(messageList.get(2).getPayload(), payload3));
    }

    private static class MockJniCallWrapper implements IJniCallWrapper {

        private List<Byte> mBytes = new ArrayList<>();

        private static List<Byte> toList(byte[] data) {
            Byte[] bytes = new Byte[data.length];
            Arrays.setAll(bytes, n -> data[n]);
            return Arrays.asList(bytes);
        }

        private static byte[] fromList(List<Byte> data) {
            byte[] bytes = new byte[data.size()];
            for (int cnt = 0; cnt < data.size(); cnt++) {
                bytes[cnt] = data.get(cnt);
            }
            return bytes;
        }

        @Override
        public void writeRawMessage(@NonNull byte[] rawMsg) {
            mBytes.addAll(toList(rawMsg));
        }

        @NonNull
        @Override
        public byte[] readRawMessage() {
            return fromList(mBytes);
        }
    }
}
