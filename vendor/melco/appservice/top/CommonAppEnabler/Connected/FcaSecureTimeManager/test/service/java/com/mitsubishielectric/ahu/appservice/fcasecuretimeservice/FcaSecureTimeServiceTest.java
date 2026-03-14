/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcasecuretimeservice;

import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Binder;

import com.fca.uconnectservice.AppManagerConstants;
import com.mitsubishielectric.ahu.appservice.fcasecuretimeserviceinterface.IFcaSecureTimeService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.reflect.Whitebox;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, Binder.class, FcaSecureTimeService.class, ContextWrapper.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class FcaSecureTimeServiceTest {

    private final String SAM_STATUS_RECEIVED_FIELD_NAME = "mSamStatusReceived";
    private final String CONTEXT_FIELD_NAME = "mContext";
    private final String SAM_STATUS_FIELD_NAME = "mSamStatus";

    private FcaSecureTimeService mFcaSecureTimeService;

    @Mock private Intent mIntentMock;
    @Mock private Context mContextMock;
    @Mock private IntentFilter mIntentFilterMock;

    @Captor ArgumentCaptor<BroadcastReceiver> mBroadcastReceiverCaptor;

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
        PowerMockito.suppress(MemberMatcher.methodsDeclaredIn(ContextWrapper.class));

        mockStatic(MLog.class);

        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);
        whenNew(IntentFilter.class).withAnyArguments().thenReturn(mIntentFilterMock);

        mFcaSecureTimeService = new FcaSecureTimeService();
    }

    private void verifyOnBind(int samRequestSent) {
        verifyStatic(MLog.class);
        MLog.i(FcaSecureTimeServiceLog.FUNC_ID, FcaSecureTimeServiceLog.LOG_ID_ON_BIND);
        verifyStatic(MLog.class, times(samRequestSent));
        MLog.i(FcaSecureTimeServiceLog.FUNC_ID, FcaSecureTimeServiceLog.LOG_ID_SAM_REQUEST_SENT);
    }

    private void verifySamStatusLoging(int samEnable, int samDisable) {
        verifyStatic(MLog.class, times(samDisable));
        MLog.i(FcaSecureTimeServiceLog.FUNC_ID, FcaSecureTimeServiceLog.LOG_ID_SAM_DISABLED);
        verifyStatic(MLog.class, times(samEnable));
        MLog.i(FcaSecureTimeServiceLog.FUNC_ID, FcaSecureTimeServiceLog.LOG_ID_SAM_ENABLED);
    }

    private BroadcastReceiver captureOfBroadcastReceiver() {
        FcaSecureTimeService serviceSpy = spy(mFcaSecureTimeService);
        serviceSpy.onCreate();
        verify(serviceSpy).registerReceiver(mBroadcastReceiverCaptor.capture(),
                eq(mIntentFilterMock), eq(AppManagerConstants.PERMISSION_SAM_STATUS), eq(null));
        return mBroadcastReceiverCaptor.getValue();
    }

    private void verifyGetTimeMilli(int samDisable) {
        verifyStatic(MLog.class);
        MLog.i(eq(FcaSecureTimeServiceLog.FUNC_ID),
                eq(FcaSecureTimeServiceLog.LOG_ID_GET_TIME_MILLI), anyInt(), anyInt());
        verifyStatic(MLog.class, times(samDisable));
        MLog.i(FcaSecureTimeServiceLog.FUNC_ID,
                FcaSecureTimeServiceLog.LOG_ID_SAM_DISABLED_CHECK_PERMISSION);
    }

    @Test
    public void REF_8410_UT_001_onBind_samStatusNotReceived() {
        Whitebox.setInternalState(mFcaSecureTimeService, CONTEXT_FIELD_NAME, mContextMock);
        assertNotNull(mFcaSecureTimeService.onBind(mIntentMock));

        verifyOnBind(1);
    }

    @Test
    public void REF_8410_UT_002_onBind_samStatusReceived() {
        Whitebox.setInternalState(mFcaSecureTimeService, SAM_STATUS_RECEIVED_FIELD_NAME, true);
        assertNotNull(mFcaSecureTimeService.onBind(mIntentMock));

        verifyOnBind(0);
    }

    @Test
    public void REF_8410_UT_003_onStartCommand() {
        assertNotNull(mFcaSecureTimeService.onStartCommand(mIntentMock, Service.START_STICKY, 0));

        verifyStatic(MLog.class);
        MLog.i(FcaSecureTimeServiceLog.FUNC_ID,
                FcaSecureTimeServiceLog.LOG_ID_ON_START_COMMAND, Service.START_STICKY);
    }

    @Test
    public void REF_8410_UT_004_onCreate() {
        mFcaSecureTimeService.onCreate();

        verifyStatic(MLog.class);
        MLog.initialize(FcaSecureTimeServiceLog.FUNC_ID, FcaSecureTimeServiceLog.logMessageFormats);
        verifyStatic(MLog.class);
        MLog.i(FcaSecureTimeServiceLog.FUNC_ID, FcaSecureTimeServiceLog.LOG_ID_ON_CREATE);
    }

    @Test
    public void REF_8410_UT_005_onDestroy() {
        mFcaSecureTimeService.onDestroy();

        verifyStatic(MLog.class);
        MLog.i(FcaSecureTimeServiceLog.FUNC_ID, FcaSecureTimeServiceLog.LOG_ID_ON_DESTROY);
        verifyStatic(MLog.class);
        MLog.terminate(FcaSecureTimeServiceLog.FUNC_ID);
    }

    @Test
    public void REF_8410_UT_006_onReceive_hasExtra_samEnabled() {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(true);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLoging(1, 0);
    }

    @Test
    public void REF_8410_UT_007_onReceive_hasExtra_samDisabled() {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLoging(0, 1);
    }

    @Test
    public void REF_8410_UT_008_onReceive_onReceive_hasNotExtra() {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLoging(0, 0);
    }

    @Test
    public void REF_8410_UT_009_onReceive_intentNull() {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        receiver.onReceive(mContextMock, null);

        verifySamStatusLoging(0, 0);
    }

    @Test
    public void REF_8410_UT_010_getTimeMilli_samFalse() throws Exception {
        Whitebox.setInternalState(mFcaSecureTimeService, SAM_STATUS_RECEIVED_FIELD_NAME, true);
        IFcaSecureTimeService.Stub binder =
                (IFcaSecureTimeService.Stub)mFcaSecureTimeService.onBind(mIntentMock);

        assertNotEquals(binder.getTimeMilli(), 0);

        verifyGetTimeMilli(1);
    }

    @Test
    public void REF_8410_UT_011_getTimeMilli_samTrue() throws Exception {
        Whitebox.setInternalState(mFcaSecureTimeService, SAM_STATUS_RECEIVED_FIELD_NAME, true);
        Whitebox.setInternalState(mFcaSecureTimeService, SAM_STATUS_FIELD_NAME, true);
        IFcaSecureTimeService.Stub binder =
                (IFcaSecureTimeService.Stub)mFcaSecureTimeService.onBind(mIntentMock);

        assertNotEquals(binder.getTimeMilli(), 0);

        verifyGetTimeMilli(0);
    }
}
