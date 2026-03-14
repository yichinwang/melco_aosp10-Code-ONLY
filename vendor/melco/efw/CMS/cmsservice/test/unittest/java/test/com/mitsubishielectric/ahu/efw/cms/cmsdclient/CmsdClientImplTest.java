/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import static com.mitsubishielectric.ahu.efw.cms.cmsdclient.CmsMsgType.GET_AP_CHANNEL_LIST_MSG;
import static com.mitsubishielectric.ahu.efw.cms.cmsdclient.CmsMsgType.GET_AP_CURRENT_CHANNEL_MSG;
import static com.mitsubishielectric.ahu.efw.cms.cmsdclient.CmsMsgType.UEVENT_MSG;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import android.support.annotation.NonNull;

import junit.framework.TestCase;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CmsdClientImplTest extends TestCase {

    private static final byte[] CHANNEL_LIST = new byte[] { 0, 1, 2 };
    private static final byte[] CURRENT_CHANNEL = new byte[] { 0 };
    private static final String INTERFACE_NAME = "wlan1";

    private ICmsdClient mClient;
    private MockSocketThread mSocketThread;
    private ICmsdListener mExtListener;

    public void testGetApChannelList() {
        int[] result = mClient.getApChannelList(INTERFACE_NAME);
        assertNotNull(result);
        assertEquals(3, result.length);
        for (int i = 0; i < result.length; i++) {
            assertEquals(CHANNEL_LIST[i], result[i]);
        }
    }

    public void testGetApCurrentChannel() {
        assertEquals(CURRENT_CHANNEL[0], mClient.getApCurrentChannel(INTERFACE_NAME));
    }

    public void testListenerRegisteringMechanism() {
        assertEquals(1, mSocketThread.countSubscribers());

        mClient.registerListener(mExtListener);
        verify(mSocketThread, times(1)).subscribe(
                eq(UEVENT_MSG), any(UEventListener.class));
        assertEquals(2, mSocketThread.countSubscribers());

        mClient.unregisterListener(mExtListener);
        verify(mSocketThread, times(1)).unsubscribe(eq(mExtListener));
        assertEquals(1, mSocketThread.countSubscribers());
    }

    public static class MockSocketThread extends Thread implements ICmsSocket {

        private Map<CmsMsgType, List<ICmsdSocketListener>> mSubs = new ConcurrentHashMap<>();
        private Map<CmsMsgType, List<ICmsdSocketListener>> mListeners = new ConcurrentHashMap<>();
        private CmsSocketMessage mChannelListMessage = new CmsSocketMessage(
                GET_AP_CHANNEL_LIST_MSG);
        private CmsSocketMessage mCurrentChannelMessage = new CmsSocketMessage(
                GET_AP_CURRENT_CHANNEL_MSG);

        private static final byte[] CHANNEL_LIST_PAYLOAD = new byte[] {
                CommandExecutionStatus.OK.toByte(), 0, 1, 2
        };
        private static final byte[] CURRENT_CHANNEL_PAYLOAD = new byte[] {
                CommandExecutionStatus.OK.toByte(), 0
        };

        public MockSocketThread() {
            mChannelListMessage.setPayload(CHANNEL_LIST_PAYLOAD);
            mCurrentChannelMessage.setPayload(CURRENT_CHANNEL_PAYLOAD);
        }

        @Override
        public void run() {
            // no-op
        }

        @Override
        public void launch() {
            // no-op
        }

        @Override
        public void subscribe(@NonNull CmsMsgType msgType, @NonNull ICmsdSocketListener listener) {
            mSubs.putIfAbsent(msgType, new ArrayList<>());
            mSubs.get(msgType).add(listener);
        }

        @Override
        public void unsubscribe(@NonNull ICmsdListener extListener) {
            mSubs.values()
                    .forEach(list -> list.removeIf(listener -> {
                        if (listener instanceof UEventListener) {
                            UEventListener uEventListener = (UEventListener) listener;
                            return uEventListener.getExternalListener().equals(extListener);
                        } else {
                            return false;
                        }
                    }));
        }

        @Override
        public void requestPerformCmd(@NonNull CmsMsgType msgType,
                @NonNull ICmsdSocketListener listener) {
            mListeners.putIfAbsent(msgType, new ArrayList<>());
            List<ICmsdSocketListener> callbacks = mListeners.get(msgType);
            callbacks.add(listener);
            switch (msgType) {
                case GET_AP_CHANNEL_LIST_MSG:
                    callbacks.forEach(cb -> cb.handleMessage(mChannelListMessage));
                    break;
                case GET_AP_CURRENT_CHANNEL_MSG:
                    callbacks.forEach(cb -> cb.handleMessage(mCurrentChannelMessage));
                    break;
                default:
                    break;
            }
            callbacks.remove(listener);
        }

        @Override
        public void requestPerformCmd(@NonNull CmsMsgType msgType,
                @NonNull byte[] data,
                @NonNull ICmsdSocketListener listener) {
            mListeners.putIfAbsent(msgType, new ArrayList<>());
            List<ICmsdSocketListener> callbacks = mListeners.get(msgType);
            callbacks.add(listener);
            switch (msgType) {
                case GET_AP_CHANNEL_LIST_MSG:
                    if (INTERFACE_NAME.equals(Base64.getEncoder().encodeToString(data))) {
                        mChannelListMessage.setPayload(CHANNEL_LIST);
                    }
                    callbacks.forEach(cb -> cb.handleMessage(mChannelListMessage));
                    break;
                case GET_AP_CURRENT_CHANNEL_MSG:
                    if (INTERFACE_NAME.equals(Base64.getEncoder().encodeToString(data))) {
                        mChannelListMessage.setPayload(CHANNEL_LIST);
                    }
                    callbacks.forEach(cb -> cb.handleMessage(mCurrentChannelMessage));
                    break;
                default:
                    break;
            }
            callbacks.remove(listener);
        }

        int countListeners() {
            return mListeners.values().stream().mapToInt(List::size).sum();
        }

        int countSubscribers() {
            return mSubs.values().stream().mapToInt(List::size).sum();
        }
    }

    private static class MockCmsdListener implements ICmsdListener {
        @Override
        public void handleUEvent(@NonNull Map<String, String> receivedEvent) {
        }
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mSocketThread = spy(new MockSocketThread());
        mExtListener = new MockCmsdListener();
        mClient = new CmsdClientImpl(mSocketThread);
    }
}
