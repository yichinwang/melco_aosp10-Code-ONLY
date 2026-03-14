/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice;

import static org.junit.Assert.assertNotNull;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventsDispatcher.*;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FirmwareEventsManager;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.SystemLoadMonitor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.reflect.Whitebox;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.concurrent.atomic.AtomicBoolean;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, SystemLoadMonitor.class, EventsDispatcher.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class FirmwareEventsManagerTest {

    private final String STATUS_ON = "ON";
    private final String STATUS_OFF = "OFF";
    private final String ACTIVATED = "Activated";
    private final String DEACTIVATED = "Deactivated";
    private final String IS_IGNITION_STATUS_ON_FIELD_NAME = "mIsIgnitionStatusOn";

    @Mock private SystemLoadMonitor mSystemLoadMonitorMock;
    @Mock private EventsDispatcher mEventsDispatcherMock;

    private FirmwareEventsManager mFirmwareEventsManagerInstance;

    private final AtomicBoolean mIsIgnitionStatusOn = new AtomicBoolean(false);

    @Before
    public void setup() {
        mockStatic(MLog.class);
        mockStatic(SystemLoadMonitor.class);
        mockStatic(EventsDispatcher.class);

        when(SystemLoadMonitor.getInstance()).thenReturn(mSystemLoadMonitorMock);
        when(EventsDispatcher.getInstance()).thenReturn(mEventsDispatcherMock);

        mFirmwareEventsManagerInstance = FirmwareEventsManager.getInstance();
        Whitebox.setInternalState(mFirmwareEventsManagerInstance,
                IS_IGNITION_STATUS_ON_FIELD_NAME, mIsIgnitionStatusOn);
    }

    private void verifyActivationStatusChanged(String eventName, String status) {
        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_ACTIVATION_STATUS_CHANGED,
                eventName + "/" + status);
    }

    private void verifyActivationStatusNotChanged() {
        verifyStatic(MLog.class, never());
        MLog.i(eq(FcaEventNotificationServiceLog.FUNC_ID),
                eq(FcaEventNotificationServiceLog.LOG_ID_ACTIVATION_STATUS_CHANGED), anyString());
    }

    @Test
    public void REF_28719_UT_001_getInstance() {
        assertNotNull(FirmwareEventsManager.getInstance());
    }

    @Test
    public void REF_28719_UT_002_updateIgnitionStatusProperty_update() {
        mIsIgnitionStatusOn.set(false);
        mFirmwareEventsManagerInstance.updateIgnitionStatusProperty(true);

        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_IGNITION_STATUS_CHANGED, STATUS_ON);

        verifyActivationStatusNotChanged();
    }

    @Test
    public void REF_28719_UT_003_updateIgnitionStatusProperty_notUpdate() {
        mIsIgnitionStatusOn.set(true);
        mFirmwareEventsManagerInstance.updateIgnitionStatusProperty(true);

        verifyStatic(MLog.class, never());
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_IGNITION_STATUS_CHANGED, STATUS_ON);
    }

    @Test
    public void REF_28719_UT_004_updateIgnitionStatusProperty_updateAndUpdateActivationStatus() {
        mIsIgnitionStatusOn.set(true);
        mFirmwareEventsManagerInstance.updateIgnitionStatusProperty(false);

        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_IGNITION_STATUS_CHANGED, STATUS_OFF);

        verifyActivationStatusNotChanged();
    }

    @Test
    public void REF_28719_UT_005_updateActivationStatusProperty_notUpdate() {
        mIsIgnitionStatusOn.set(false);
        mFirmwareEventsManagerInstance.updateActivationStatusProperty(
                FirmwareEventsManager.KEY_EVENT, false);

        verifyActivationStatusNotChanged();
    }

    @Test
    public void REF_28719_UT_006_updateActivationStatusProperty_updateKeyEventToTrue() {
        mIsIgnitionStatusOn.set(true);

        mFirmwareEventsManagerInstance.updateActivationStatusProperty(
                FirmwareEventsManager.KEY_EVENT, true);

        verifyActivationStatusChanged(FirmwareEventsManager.KEY_EVENT, ACTIVATED);
        verify(mSystemLoadMonitorMock).startMonitoringSystemState();
        verify(mEventsDispatcherMock, never()).clearPendingEventCommands(
                FirmwareEventsManager.KEY_EVENT);
    }

    @Test
    public void REF_28719_UT_007_updateActivationStatusProperty_updateKeyEventToFalse() {
        mIsIgnitionStatusOn.set(true);

        mFirmwareEventsManagerInstance.updateActivationStatusProperty(
                FirmwareEventsManager.KEY_EVENT, false);

        verifyActivationStatusChanged(FirmwareEventsManager.KEY_EVENT, DEACTIVATED);
        verify(mSystemLoadMonitorMock).cancelMonitoringSystemState();
        verify(mEventsDispatcherMock).clearPendingEventCommands(
                FirmwareEventsManager.KEY_EVENT);
    }

    @Test
    public void REF_28719_UT_008_updateActivationStatusProperty_updateScreenEventToTrue() {
        mIsIgnitionStatusOn.set(true);

        mFirmwareEventsManagerInstance.updateActivationStatusProperty(
                FirmwareEventsManager.SCREEN_EVENT, true);

        verifyActivationStatusChanged(FirmwareEventsManager.SCREEN_EVENT, ACTIVATED);
        verify(mSystemLoadMonitorMock).startMonitoringSystemState();
        verify(mEventsDispatcherMock, never()).clearPendingEventCommands(
                FirmwareEventsManager.SCREEN_EVENT);
    }

    @Test
    public void REF_28719_UT_009_updateActivationStatusProperty_updateScreenEventToFalse() {
        mIsIgnitionStatusOn.set(true);

        mFirmwareEventsManagerInstance.updateActivationStatusProperty(
                FirmwareEventsManager.SCREEN_EVENT, false);

        verifyActivationStatusChanged(FirmwareEventsManager.SCREEN_EVENT, DEACTIVATED);
        verify(mSystemLoadMonitorMock).cancelMonitoringSystemState();
        verify(mEventsDispatcherMock).clearPendingEventCommands(
                FirmwareEventsManager.SCREEN_EVENT);
    }

    @Test
    public void REF_28719_UT_010_updateActivationStatusProperty_updateTouchEventToTrue() {
        mIsIgnitionStatusOn.set(true);

        mFirmwareEventsManagerInstance.updateActivationStatusProperty(
                FirmwareEventsManager.TOUCH_EVENT, true);

        verifyActivationStatusChanged(FirmwareEventsManager.TOUCH_EVENT, ACTIVATED);
        verify(mSystemLoadMonitorMock).startMonitoringSystemState();
        verify(mEventsDispatcherMock, never()).clearPendingEventCommands(
                FirmwareEventsManager.TOUCH_EVENT);
    }

    @Test
    public void REF_28719_UT_011_updateActivationStatusProperty_updateTouchEventToFalse() {
        mIsIgnitionStatusOn.set(true);

        mFirmwareEventsManagerInstance.updateActivationStatusProperty(
                FirmwareEventsManager.TOUCH_EVENT, false);

        verifyActivationStatusChanged(FirmwareEventsManager.TOUCH_EVENT, DEACTIVATED);
        verify(mSystemLoadMonitorMock).cancelMonitoringSystemState();
        verify(mEventsDispatcherMock).clearPendingEventCommands(
                FirmwareEventsManager.TOUCH_EVENT);
    }
}
