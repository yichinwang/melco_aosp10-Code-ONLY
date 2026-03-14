/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.connections;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyNew;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledThreadPoolExecutor;

@PrepareForTest({ESMServiceConnector.class, Bundle.class, MLog.class, ExtSrvManager.class,
        ComponentName.class, UtilLibraryLog.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@RunWith(PowerMockRunner.class)
public class ESMServiceConnectorTest {

    private static final int DB_CONTROL_CONNECTION_PERIOD_MILLI_SECONDS = 210;

    @Mock private Context mContextMock;
    @Mock private ComponentName mComponentNameMock;
    @Mock private IBinder mIBinderMock;
    @Mock private Intent mIntentMock;
    @Mock private IntentFilter mIntentFilterMock;
    @Mock private Bundle mBundleMock;
    @Mock private ExtSrvManager mExtSrvManagerMock;
    @Mock private IServiceConnectionHandler mIServiceConnectionHandlerMock;
    @Mock private ServiceConnector mServiceConnectorMock;

    @Captor private ArgumentCaptor<BroadcastReceiver> mBroadcastReceiverCaptor;
    @Captor private ArgumentCaptor<IServiceConnectionHandler> mIServiceConnectionHandlerCaptor;

    private ESMServiceConnector mEsmServiceConnector;

    @Before
    public void setup() throws Exception {
        mockStatic(MLog.class);
        mockStatic(UtilLibraryLog.class);

        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);
        whenNew(ServiceConnector.class).withAnyArguments().thenReturn(mServiceConnectorMock);
        whenNew(ComponentName.class).withAnyArguments().thenReturn(mComponentNameMock);

        when(mIntentMock.getComponent()).thenReturn(mComponentNameMock);

        mEsmServiceConnector = new ESMServiceConnector(mContextMock,
                ESMServiceConnector.class.getSimpleName(),
                mIServiceConnectionHandlerMock, mComponentNameMock);
    }

    @Test
    public void REF_29941_UT_001_ESMServiceConnector_constructor() {
        assertNotNull(mEsmServiceConnector);

        verifyStatic(UtilLibraryLog.class);
        UtilLibraryLog.initialize();
    }

    @Test
    public void REF_29941_UT_002_connectToService() throws Exception {
        setupConnectToService(false);

        mEsmServiceConnector.connectToService();

        verify(mServiceConnectorMock).connectToService();
        verify(mContextMock).registerReceiver(any(BroadcastReceiver.class),
                eq(mIntentFilterMock), eq(Const.ACCESS_MELCO_SERVICES), eq(null));
        assertFalse(mEsmServiceConnector.isConnectionValid());
    }

    @Test
    public void REF_29941_UT_003_connectToService_alreadyConnected() throws Exception {
        setupConnectToService(true);

        mEsmServiceConnector.connectToService();

        verify(mServiceConnectorMock, never()).connectToService();
        verify(mContextMock, never()).registerReceiver(any(BroadcastReceiver.class),
                eq(mIntentFilterMock), eq(Const.ACCESS_MELCO_SERVICES), eq(null));
        assertFalse(mEsmServiceConnector.isConnectionValid());
    }

    @Test
    public void REF_29941_UT_004_onReceive() throws Exception {
        BroadcastReceiver receiver = captureBroadcastReceiver();

        when(mIServiceConnectionHandlerMock.initManager(any(), any())).thenReturn(true);
        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        when(mBundleMock.getBinder(any())).thenReturn(mIBinderMock);

        receiver.onReceive(mContextMock, mIntentMock);

        verifyBroadcastReceiverSuccess();
    }

    @Test
    public void REF_29941_UT_005_onReceive_inputIntentIsNull() throws Exception {
        BroadcastReceiver receiver = captureBroadcastReceiver();

        receiver.onReceive(mContextMock, null);

        verifyBroadcastReceiverFailed();
    }

    @Test
    public void REF_29941_UT_006_onReceive_BundleIsNull() throws Exception {
        BroadcastReceiver receiver = captureBroadcastReceiver();

        when(mIntentMock.getExtras()).thenReturn(null);

        receiver.onReceive(mContextMock, mIntentMock);

        verifyBroadcastReceiverFailed();
    }

    @Test
    public void REF_29941_UT_007_onReceive_BinderIsNull() throws Exception {
        BroadcastReceiver receiver = captureBroadcastReceiver();

        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        when(mBundleMock.getBinder(any())).thenReturn(null);

        receiver.onReceive(mContextMock, mIntentMock);

        verifyBroadcastReceiverFailed();
    }

    @Test
    public void REF_29941_UT_008_disconnectFromService_serviceNotConnected() throws Exception {
        mEsmServiceConnector.disconnectFromService();

        verifyDisconnectFromService(false);
    }

    @Test
    public void REF_29941_UT_009_initManager_success() throws Exception {
        IServiceConnectionHandler handler = captureServiceConnectionHandler();
        setupExtSrvManager();
        when(mServiceConnectorMock.isConnectionValid()).thenReturn(true);
        when(mIServiceConnectionHandlerMock.initManager(any(), any())).thenReturn(true);

        assertTrue(handler.initManager(mComponentNameMock, mIBinderMock));
        verifyStatic(ExtSrvManager.class);
        ExtSrvManager.setBinder(mIBinderMock);

        Thread.sleep(DB_CONTROL_CONNECTION_PERIOD_MILLI_SECONDS);
        assertTrue(mEsmServiceConnector.isConnectionValid());
        verify(mIServiceConnectionHandlerMock, times(1)).
                initManager(mComponentNameMock, mIBinderMock);
    }

    @Test
    public void REF_29941_UT_010_initManager_allFailedCases() throws Exception {
        IServiceConnectionHandler handler = captureServiceConnectionHandler();

        mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManagerMock);

        /*
         * 1st executor iteration - connection invalid
         * 2nd executor iteration - failed to get service
         * 3rd executor iteration - binder is null
         * 4th executor iteration - failed to init manager
         */

        when(mServiceConnectorMock.isConnectionValid()).thenReturn(false, true, true, true);
        when(mExtSrvManagerMock.getService(any())).
                thenThrow(new IllegalStateException()).thenReturn(null).thenReturn(mIBinderMock);
        when(mIServiceConnectionHandlerMock.initManager(any(), any())).thenReturn(false);

        assertTrue(handler.initManager(mComponentNameMock, mIBinderMock));

        Thread.sleep(DB_CONTROL_CONNECTION_PERIOD_MILLI_SECONDS * 3);
        assertFalse(mEsmServiceConnector.isConnectionValid());
        verify(mIServiceConnectionHandlerMock, times(1)).
                initManager(mComponentNameMock, mIBinderMock);

        // shutdown executor
        assertTrue(handler.uninitManager(mComponentNameMock));
    }


    @Test
    public void REF_29941_UT_011_initManager_RejectedExecutionException() throws Exception {
        IServiceConnectionHandler handler = captureServiceConnectionHandler();
        setupExtSrvManager();
        setupThrowingRejectedExecutionException();

        assertTrue(handler.initManager(mComponentNameMock, mIBinderMock));
        // coverage when exception cause is non-null
        assertTrue(handler.initManager(mComponentNameMock, mIBinderMock));

        assertFalse(mEsmServiceConnector.isConnectionValid());
        verify(mIServiceConnectionHandlerMock, never()).
                initManager(mComponentNameMock, mIBinderMock);

        handler.uninitManager(mComponentNameMock);
    }

    @Test
    public void REF_29941_UT_012_uninitManager() throws Exception {
        IServiceConnectionHandler handler = captureServiceConnectionHandler();
        setupExtSrvManager();
        handler.initManager(mComponentNameMock, mIBinderMock);

        assertTrue(handler.uninitManager(mComponentNameMock));
        assertFalse(mEsmServiceConnector.isConnectionValid());
    }

    @Test
    public void REF_29941_UT_013_disconnectFromService_serviceConnected() throws Exception {
        IServiceConnectionHandler handler = captureServiceConnectionHandler();
        setupExtSrvManager();
        handler.initManager(mComponentNameMock, mIBinderMock);
        mEsmServiceConnector.connectToService();

        mEsmServiceConnector.disconnectFromService();

        verifyDisconnectFromService(true);
    }

    private BroadcastReceiver captureBroadcastReceiver() throws Exception {
        setupConnectToService(false);
        mEsmServiceConnector.connectToService();
        verify(mContextMock).registerReceiver(mBroadcastReceiverCaptor.capture(),
                eq(mIntentFilterMock), eq(Const.ACCESS_MELCO_SERVICES), eq(null));

        return mBroadcastReceiverCaptor.getValue();
    }

    private IServiceConnectionHandler captureServiceConnectionHandler() throws Exception {
        verifyNew(ServiceConnector.class).withArguments(any(Context.class), anyString(),
                mIServiceConnectionHandlerCaptor.capture(), any(ComponentName.class));

        return mIServiceConnectionHandlerCaptor.getValue();
    }

    private void setupConnectToService(boolean expectedState) throws Exception {
        when(mServiceConnectorMock.isConnectionValid()).thenReturn(expectedState);

        whenNew(IntentFilter.class).withArguments(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT).
                thenReturn(mIntentFilterMock);
    }

    private void setupExtSrvManager() {
        mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManagerMock);
        when(mExtSrvManagerMock.getService(any())).thenReturn(mIBinderMock);
    }

    private void setupThrowingRejectedExecutionException() {
        ScheduledThreadPoolExecutor schedulerMock = mock(ScheduledThreadPoolExecutor.class);
        RejectedExecutionException exceptionMock = mock(RejectedExecutionException.class);
        when(exceptionMock.getCause()).thenReturn(new Throwable());
        mockStatic(Executors.class);
        when(Executors.newScheduledThreadPool(1)).thenReturn(schedulerMock);
        when(schedulerMock.scheduleAtFixedRate(any(), anyLong(), anyLong(), any())).
                thenThrow(new RejectedExecutionException()).
                thenThrow(exceptionMock);
        when(schedulerMock.shutdownNow()).thenThrow(new SecurityException());
    }

    private void verifyBroadcastReceiverFailed() {
        verify(mIServiceConnectionHandlerMock, never()).initManager(any(), any());
        assertFalse(mEsmServiceConnector.isConnectionValid());
    }

    private void verifyBroadcastReceiverSuccess() {
        verify(mIServiceConnectionHandlerMock).initManager(any(), any());
        assertTrue(mEsmServiceConnector.isConnectionValid());
    }

    private void verifyDisconnectFromService(boolean unregisterReceiverWasExecuted) {
        assertFalse(mEsmServiceConnector.isConnectionValid());
        verify(mServiceConnectorMock).disconnectFromService();
        verify(mContextMock, unregisterReceiverWasExecuted ? times(1) : never()).
                unregisterReceiver(any());
    }
}
