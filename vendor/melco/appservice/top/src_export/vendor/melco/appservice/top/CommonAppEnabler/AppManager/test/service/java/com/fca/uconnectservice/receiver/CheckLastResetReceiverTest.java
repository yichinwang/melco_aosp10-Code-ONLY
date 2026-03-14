/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.rtn.RtnExecutor;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest(fullyQualifiedNames = {"android.os.AsyncTask"})
@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.rtn.RtnExecutor"})
public class CheckLastResetReceiverTest {

    @Mock private Context mContextMock;
    @Mock private Intent mIntentMock;
    @Mock private RtnExecutor mRtnExecutorMock;

    @Before
    public void createInstance() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(AsyncTask.class));
        mockStatic(RtnExecutor.class);

        when(RtnExecutor.getInstance()).thenReturn(mRtnExecutorMock);
    }

    @Test
    public void REF_30812_UT_001_initDebugReceivers() {
        CheckLastResetReceiver checkLastResetReceiver = new CheckLastResetReceiver();
        checkLastResetReceiver.initDebugReceivers(mContextMock);
    }

    @Test
    public void REF_30812_UT_002_initReceivers() {
        CheckLastResetReceiver checkLastResetReceiver = new CheckLastResetReceiver();
        checkLastResetReceiver.initReceivers(mContextMock);
    }

    @Test
    public void REF_30812_UT_003_termReceivers() {
        CheckLastResetReceiver checkLastResetReceiver = new CheckLastResetReceiver();
        checkLastResetReceiver.termReceivers(mContextMock);
    }

    @Test
    public void REF_30812_UT_004_onReceive() {
        CheckLastResetReceiver checkLastResetReceiver = new CheckLastResetReceiver();
        checkLastResetReceiver.onReceive(mContextMock, mIntentMock);

        verify(mRtnExecutorMock).execute(mIntentMock,
                RtnExecutor.ERequestType.CHECK_LAST_RTN_TIMESTAMP);
    }
}
