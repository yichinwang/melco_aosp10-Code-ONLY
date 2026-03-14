/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.cms.android.CmsUEventObserver;

import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.Map;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;

public class SuspendRetrieverTest extends BaseLogCompareTest {

    private static final int POLLING_PERIOD = 5;
    private SuspendRetriever mSuspendRetriever;
    private CmsUEventObserver mUEventObserver;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mSuspendRetriever = new SuspendRetriever(getContext());

        String sysFs = Objects.requireNonNull(BaseLogCompareTest.class
                .getResource("/sys/devices/virtual/android_usb/android0")).getPath();
        getContext().getSharedPreferences().edit()
                .putString(SuspendRetriever.ROLE_SWITCH_STATE, sysFs).apply();

        mUEventObserver = mock(CmsUEventObserver.class);
        doAnswer(i -> mUEventObserver).when(getContext()).getLocalService(CmsUEventObserver.class);
    }

    @Test
    public void testStartPollingFileIsNotExist() {
        getContext().getSharedPreferences().edit()
                .putString(SuspendRetriever.ROLE_SWITCH_STATE, "").apply();
        boolean result = mSuspendRetriever.startPolling(POLLING_PERIOD);
        assertFalse(result);
    }

    @Test
    public void testDoubleStartPolling() {
        mSuspendRetriever.startPolling(POLLING_PERIOD);
        boolean result = mSuspendRetriever.startPolling(POLLING_PERIOD);
        assertFalse(result);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartPolling() {
        mSuspendRetriever.startPolling(POLLING_PERIOD);

        ArgumentCaptor<Map<String, String>> captor = ArgumentCaptor.forClass(Map.class);

        String sysFs = Objects.requireNonNull(BaseLogCompareTest.class
                .getResource("/sys/devices/virtual/android_usb/android1")).getPath();
        getContext().getSharedPreferences().edit()
                .putString(SuspendRetriever.ROLE_SWITCH_STATE, sysFs).apply();

        verify(mUEventObserver, timeout(100)).handleUEvent(captor.capture());
        Map<String, String> capturedResults = captor.getValue();
        assertNotNull(capturedResults);
        assertEquals("SUSPENDED",
                capturedResults.getOrDefault("USB_STATE", ""));
        assertEquals("change",
                capturedResults.getOrDefault("ACTION", ""));
        assertEquals("/devices/virtual/android_usb/android0",
                capturedResults.getOrDefault("DEVPATH", ""));
        assertEquals("android_usb",
                capturedResults.getOrDefault("SUBSYSTEM", ""));
    }

    @Test
    public void testStopPollingInPeriod() {
        mSuspendRetriever.startPolling(5);

        TimerTask task = new TimerTask() {
            public void run() {
                mSuspendRetriever.stopPolling();
            }
        };
        new Timer().schedule(task, 1);

        verify(mUEventObserver, timeout(10).times(0)).handleUEvent(any());
    }

    @Test
    public void testStopPollingWhenStarted() {
        mSuspendRetriever.startPolling(POLLING_PERIOD);
        boolean result = mSuspendRetriever.stopPolling();
        assertTrue(result);
    }

    @Test
    public void testStopPollingWhenNotStarted() {
        boolean result = mSuspendRetriever.stopPolling();
        assertFalse(result);
    }

    @Test
    public void testPerformCheckForceConfigured() {
        boolean result = mSuspendRetriever.performCheck();
        assertFalse(result);
    }

    @Test
    public void testPerformCheckForceDisconnected() {
        String sysFs = Objects.requireNonNull(BaseLogCompareTest.class
                .getResource("/sys/devices/virtual/android_usb/android1")).getPath();
        getContext().getSharedPreferences().edit()
                .putString(SuspendRetriever.ROLE_SWITCH_STATE, sysFs).apply();

        boolean result = mSuspendRetriever.performCheck();
        assertTrue(result);
    }

}
