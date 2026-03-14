/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.content.Context;
import android.content.Intent;

import com.fca.uconnectservice.rtn.RtnExecutor;
import com.fca.uconnectservice.suspendtoram.SuspendToRamController;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest(fullyQualifiedNames = {
        "com.fca.uconnectservice.suspendtoram*",
        "com.fca.uconnectservice.receiver*",
        "android.content.Context",
        "android.content.Intent",
        "android.os.AsyncTask"})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.suspendtoram.SuspendToRamController",
        "com.fca.uconnectservice.rtn.RtnExecutor"})
@RunWith(PowerMockRunner.class)
public class AppRtnReceiverTest {

    @Mock private Context mContextMock;
    @Mock private Intent mIntentMock;
    @Mock private SuspendToRamController mSuspendToRamControllerMock;
    @Mock private RtnExecutor mRtnExecutorMock;

    @Before
    public void createInstance() throws Exception {
        mockStatic(MLog.class);
        mockStatic(SuspendToRamController.class);
        mockStatic(RtnExecutor.class);

        when(SuspendToRamController.getInstance()).thenReturn(mSuspendToRamControllerMock);
        when(RtnExecutor.getInstance()).thenReturn(mRtnExecutorMock);
    }

    @Test
    public void REF_30810_UT_001_initDebugReceivers() {
        AppRtnReceiver appRtnReceiver = new AppRtnReceiver();
        appRtnReceiver.initDebugReceivers(mContextMock);
    }

    @Test
    public void REF_30810_UT_002_initReceivers() {
        AppRtnReceiver appRtnReceiver = new AppRtnReceiver();
        appRtnReceiver.initReceivers(mContextMock);
    }

    @Test
    public void REF_30810_UT_003_termReceivers() {
        AppRtnReceiver appRtnReceiver = new AppRtnReceiver();
        appRtnReceiver.termReceivers(mContextMock);
    }

    @Test
    public void REF_30810_UT_004_onReceive() {
        when(mSuspendToRamControllerMock.isRestoreMustBeInterrupted()).thenReturn(true);

        AppRtnReceiver appRtnReceiver = new AppRtnReceiver();
        appRtnReceiver.onReceive(mContextMock, mIntentMock);

        verify(mRtnExecutorMock, never()).execute(any(), any());
    }

    @Test
    public void REF_30810_UT_005_onReceiveIsRestoreMustBeInterruptedFalse() {
        when(mSuspendToRamControllerMock.isRestoreMustBeInterrupted()).thenReturn(false);

        AppRtnReceiver appRtnReceiver = new AppRtnReceiver();
        appRtnReceiver.onReceive(mContextMock, mIntentMock);

        verify(mRtnExecutorMock).execute(mIntentMock, RtnExecutor.ERequestType.APP_RTN);
    }
}
