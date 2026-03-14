/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import static com.mitsubishielectric.ahu.efw.cms.cmsdclient.CmsMsgType.GET_AP_CHANNEL_LIST_MSG;
import static com.mitsubishielectric.ahu.efw.cms.cmsdclient.CmsMsgType.GET_AP_CURRENT_CHANNEL_MSG;
import static com.mitsubishielectric.ahu.efw.cms.cmsdclient.CmsMsgType.INVALID_MSG;
import static com.mitsubishielectric.ahu.efw.cms.cmsdclient.CmsMsgType.UEVENT_MSG;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verifyZeroInteractions;

import android.support.annotation.NonNull;

import junit.framework.TestCase;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class CmsSocketThreadTest extends TestCase {

    private static final byte[] CHANNELS = new byte[] { 1, 2, 3 };
    private static final byte[] CHANNEL = new byte[] { 5 };
    private static final String INTERFACE_NAME = "wlan1";

    public void testSocketThreadRoutine() {
        ICmsdListener extListener = new MockCmsdListener();
        ICmsSocket socketThread = new CmsSocketThread(new MockJniConnector(UEVENT_MSG));
        CmsdClientImpl client = new CmsdClientImpl(socketThread);
        client.registerListener(extListener);

        socketThread = new CmsSocketThread(new MockJniConnector(INVALID_MSG));
        client = new CmsdClientImpl(socketThread);
        client.registerListener(extListener);
        client.unregisterListener(extListener);

        socketThread = new CmsSocketThread(new MockJniConnector(GET_AP_CHANNEL_LIST_MSG));
        client = new CmsdClientImpl(socketThread);
        int[] channels = client.getApChannelList(INTERFACE_NAME);
        assertEquals(3, channels.length);
        for (int i = 0; i < channels.length; i++) {
            assertEquals(CHANNELS[i], channels[i]);
        }

        socketThread = new CmsSocketThread(new MockJniConnector(GET_AP_CURRENT_CHANNEL_MSG));
        client = new CmsdClientImpl(socketThread);
        int channel = client.getApCurrentChannel(INTERFACE_NAME);
        assertEquals(CHANNEL[0], channel);
    }

    public void testRequest() {
        IJniConnector connector = spy(new MockJniConnector(GET_AP_CHANNEL_LIST_MSG));
        ICmsSocket socketThread = new CmsSocketThread(connector);
        socketThread.requestPerformCmd(UEVENT_MSG, mock(ICmsdSocketListener.class));
        verifyZeroInteractions(connector);
    }

    private static class MockJniConnector implements IJniConnector {

        private static final int READ_TIMEOUT = 100;
        private CmsMsgType mType;

        private static final byte[] CHANNEL_LIST_PAYLOAD = new byte[] {
                CommandExecutionStatus.OK.toByte(), 1, 2, 3
        };
        private static final byte[] CURRENT_CHANNEL_PAYLOAD = new byte[] {
                CommandExecutionStatus.OK.toByte(), 5
        };

        MockJniConnector(CmsMsgType type) {
            mType = type;
        }

        @Override
        public void writeMessage(@NonNull CmsSocketMessage message) {

        }

        @NonNull
        @Override
        public List<CmsSocketMessage> readMessageList() {
            try {
                Thread.sleep(READ_TIMEOUT);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            CmsSocketMessage message = new CmsSocketMessage(mType);
            switch (mType) {
                case GET_AP_CHANNEL_LIST_MSG:
                    message.setPayload(CHANNEL_LIST_PAYLOAD);
                    break;
                case GET_AP_CURRENT_CHANNEL_MSG:
                    message.setPayload(CURRENT_CHANNEL_PAYLOAD);
                    break;
                default:
                    break;
            }
            return Collections.singletonList(message);
        }
    }

    private static class MockCmsdListener implements ICmsdListener {

        @Override
        public void handleUEvent(@NonNull Map<String, String> receivedEvent) {
        }
    }
}
