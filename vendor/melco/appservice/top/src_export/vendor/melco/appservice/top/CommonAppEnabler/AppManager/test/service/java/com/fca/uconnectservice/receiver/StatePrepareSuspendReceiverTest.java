/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.Intent;

import com.fca.uconnectservice.connections.ism.InfortaimentStateManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({
        MLog.class,
        InfortaimentStateManager.class,
        StatePrepareSuspendReceiver.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
@RunWith(PowerMockRunner.class)
public class StatePrepareSuspendReceiverTest {
    private Context mContextMock = null;
    private Intent mIntentMock = null;

    @Before
    public void createInstance() throws Exception {
        mContextMock = mock(Context.class);
        mIntentMock = mock(Intent.class);

        mockStatic(MLog.class);

        whenNew(InfortaimentStateManager.class)
                .withNoArguments().thenReturn(mock(InfortaimentStateManager.class));
    }

    @Test
    public void REF_30817_UT_001_initDebugReceivers() {
        StatePrepareSuspendReceiver statePrepareSuspendReceiver = new StatePrepareSuspendReceiver();
        statePrepareSuspendReceiver.initDebugReceivers(mContextMock);
    }

    @Test
    public void REF_30817_UT_002_initReceivers() {
        StatePrepareSuspendReceiver statePrepareSuspendReceiver = new StatePrepareSuspendReceiver();
        statePrepareSuspendReceiver.initReceivers(mContextMock);
    }

    @Test
    public void REF_30817_UT_003_termReceivers() {
        StatePrepareSuspendReceiver statePrepareSuspendReceiver = new StatePrepareSuspendReceiver();
        statePrepareSuspendReceiver.termReceivers(mContextMock);
    }

    @Test
    public void REF_30817_UT_004_onReceive() {
        StatePrepareSuspendReceiver statePrepareSuspendReceiver = new StatePrepareSuspendReceiver();
        statePrepareSuspendReceiver.onReceive(mContextMock, mIntentMock);
    }
}
