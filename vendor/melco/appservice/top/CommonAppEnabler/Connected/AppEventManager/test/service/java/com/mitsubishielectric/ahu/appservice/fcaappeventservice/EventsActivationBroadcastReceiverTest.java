/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaappeventservice;

import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.HandlerThread;

import com.fca.uconnect.managers.IAppEventManager;
import com.mitsubishielectric.ahu.appservice.fcaappeventservice.FcaAppEventServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaappeventservice.EventsActivationBroadcastReceiver;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FirmwareEventsManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, FirmwareEventsManager.class,HandlerThread.class, Handler.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class EventsActivationBroadcastReceiverTest {

    @Mock private Context mContextMock;
    @Mock private HandlerThread mHandlerThreadMock;
    @Mock private Intent mIntentMock;
    @Mock private FirmwareEventsManager mFirmwareEventsManagerMock;

    private final EventsActivationBroadcastReceiver mReceiver =
            new EventsActivationBroadcastReceiver();

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Handler.class));
        mockStatic(MLog.class);
        mockStatic(FirmwareEventsManager.class);

        whenNew(HandlerThread.class).withArguments(anyString()).thenReturn(mHandlerThreadMock);

        when(FirmwareEventsManager.getInstance()).thenReturn(mFirmwareEventsManagerMock);
    }

    private void verifyOnReceiveWithValidAction(String event, boolean isActivate) {
        verifyStatic(MLog.class, never());
        MLog.w(FcaAppEventServiceLog.FUNC_ID, FcaAppEventServiceLog.LOG_ID_NULL_INTENT_ACTION);

        verify(FirmwareEventsManager.getInstance()).updateActivationStatusProperty(
                event, isActivate);
    }

    @Test
    public void REF_13956_UT_001_registerUnregisterReceiverTest() {
        mReceiver.registerReceiver(mContextMock);
        mReceiver.unregisterReceiver(mContextMock);
    }

    @Test
    public void REF_13956_UT_002_onReceiveNullActionTest() {
        when(mIntentMock.getAction()).thenReturn(null);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyStatic(MLog.class);
        MLog.w(FcaAppEventServiceLog.FUNC_ID, FcaAppEventServiceLog.LOG_ID_NULL_INTENT_ACTION);
    }

    @Test
    public void REF_13956_UT_003_onReceiveActionActivateTouchEvents() {
        when(mIntentMock.getAction()).thenReturn(IAppEventManager.ACTION_ACTIVATE_TOUCH_EVENTS);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyOnReceiveWithValidAction(FirmwareEventsManager.TOUCH_EVENT, true);
    }

    @Test
    public void REF_13956_UT_004_onReceiveActionDeactivateTouchEvents() {
        when(mIntentMock.getAction()).thenReturn(IAppEventManager.ACTION_DEACTIVATE_TOUCH_EVENTS);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyOnReceiveWithValidAction(FirmwareEventsManager.TOUCH_EVENT, false);
    }

    @Test
    public void REF_13956_UT_005_onReceiveActionActivateKeyEvents() {
        when(mIntentMock.getAction()).thenReturn(IAppEventManager.ACTION_ACTIVATE_KEY_EVENTS);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyOnReceiveWithValidAction(FirmwareEventsManager.KEY_EVENT, true);
    }

    @Test
    public void REF_13956_UT_006_onReceiveActionDeactivateKeyEvents() {
        when(mIntentMock.getAction()).thenReturn(IAppEventManager.ACTION_DEACTIVATE_KEY_EVENTS);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyOnReceiveWithValidAction(FirmwareEventsManager.KEY_EVENT, false);
    }

    @Test
    public void REF_13956_UT_007_onReceiveActionActivateScreenEvents() {
        when(mIntentMock.getAction()).thenReturn(IAppEventManager.ACTION_ACTIVATE_SCREEN_EVENTS);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyOnReceiveWithValidAction(FirmwareEventsManager.SCREEN_EVENT, true);
    }

    @Test
    public void REF_13956_UT_008_onReceiveActionDeactivateScreenEvents() {
        when(mIntentMock.getAction()).thenReturn(IAppEventManager.ACTION_DEACTIVATE_SCREEN_EVENTS);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyOnReceiveWithValidAction(FirmwareEventsManager.SCREEN_EVENT, false);
    }

    @Test
    public void REF_13956_UT_009_onReceiveNotValidAction() {
        when(mIntentMock.getAction()).thenReturn(IAppEventManager.ACTION_TOW_PAGES_SHOW_CAMERAS);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyStatic(MLog.class, never());
        MLog.w(FcaAppEventServiceLog.FUNC_ID, FcaAppEventServiceLog.LOG_ID_NULL_INTENT_ACTION);

        verifyStatic(MLog.class);
        MLog.w(FcaAppEventServiceLog.FUNC_ID, FcaAppEventServiceLog.LOG_ID_UNKNOWN_INTENT_ACTION,
                IAppEventManager.ACTION_TOW_PAGES_SHOW_CAMERAS);

    }
}