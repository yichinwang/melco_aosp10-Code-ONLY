/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.connections;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.SecurityException;

@PrepareForTest({MLog.class, ComponentName.class, ServiceConnector.class, UtilLibraryLog.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@RunWith(PowerMockRunner.class)
public class ServiceConnectorTest {

    @Mock private Context mContextMock;
    @Mock private ComponentName mComponentNameMock;
    @Mock private IBinder mIBinderMock;
    @Mock private Intent mIntentMock;
    @Mock private IServiceConnectionHandler mIServiceConnectionHandlerMock;

    private ServiceConnector mServiceConnector;

    @Before
    public void setup() throws Exception {
        mockStatic(MLog.class);
        mockStatic(UtilLibraryLog.class);

        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);

        when(mIntentMock.getComponent()).thenReturn(mComponentNameMock);

        mServiceConnector = new ServiceConnector(mContextMock,
                ServiceConnectorTest.class.getSimpleName(),
                mIServiceConnectionHandlerMock, mComponentNameMock);
    }

    @Test
    public void REF_29941_UT_001_ServiceConnector_constructor() {
        assertNotNull(mServiceConnector);
        verifyStatic(UtilLibraryLog.class);
        UtilLibraryLog.initialize();
    }

    @Test
    public void REF_29941_UT_002_connectToService_success() {
        when(mContextMock.bindService(eq(mIntentMock), any(ServiceConnector.class),
                eq(Context.BIND_AUTO_CREATE))).thenReturn(true);

        mServiceConnector.connectToService();

        verifyServiceBinding(false);
        assertFalse(mServiceConnector.isConnectionValid());
    }

    @Test
    public void REF_29941_UT_003_connectToService_failed() {
        when(mContextMock.bindService(eq(mIntentMock), any(ServiceConnector.class),
                eq(Context.BIND_AUTO_CREATE))).thenReturn(false);

        mServiceConnector.connectToService();

        verifyServiceBinding(false);
        assertFalse(mServiceConnector.isConnectionValid());
    }

    @Test
    public void REF_29941_UT_004_connectToService_securityException() {
        doThrow(SecurityException.class).when(mContextMock).bindService(eq(mIntentMock),
                any(ServiceConnector.class), eq(Context.BIND_AUTO_CREATE));

        mServiceConnector.connectToService();

        verifyServiceBinding(true);
        assertFalse(mServiceConnector.isConnectionValid());
    }

    @Test
    public void REF_29941_UT_005_disconnectFromService() {
        mServiceConnector.disconnectFromService();

        verify(mContextMock).unbindService(any());
        assertFalse(mServiceConnector.isConnectionValid());
    }

    @Test
    public void REF_29941_UT_006_onServiceConnected_success() {
        when(mIServiceConnectionHandlerMock.initManager(any(), any())).thenReturn(true);

        mServiceConnector.onServiceConnected(mComponentNameMock, mIBinderMock);

        verify(mIServiceConnectionHandlerMock).initManager(mComponentNameMock, mIBinderMock);
        assertTrue(mServiceConnector.isConnectionValid());
    }

    @Test
    public void REF_29941_UT_007_onServiceConnected_failed() {
        when(mIServiceConnectionHandlerMock.initManager(any(), any())).thenReturn(false);

        mServiceConnector.onServiceConnected(mComponentNameMock, mIBinderMock);

        verify(mIServiceConnectionHandlerMock).initManager(mComponentNameMock, mIBinderMock);
        assertFalse(mServiceConnector.isConnectionValid());
    }

    @Test
    public void REF_29941_UT_008_onServiceDisconnected_success() {
        when(mIServiceConnectionHandlerMock.uninitManager(any())).thenReturn(true);

        mServiceConnector.onServiceDisconnected(mComponentNameMock);

        verify(mIServiceConnectionHandlerMock).uninitManager(mComponentNameMock);
        assertFalse(mServiceConnector.isConnectionValid());
    }

    @Test
    public void REF_29941_UT_009_onServiceDisconnected_failed() {
        when(mIServiceConnectionHandlerMock.uninitManager(any())).thenReturn(false);

        mServiceConnector.onServiceDisconnected(mComponentNameMock);

        verify(mIServiceConnectionHandlerMock).uninitManager(mComponentNameMock);
        assertFalse(mServiceConnector.isConnectionValid());
    }

    @Test
    public void REF_29941_UT_010_onNullBinding() {
        mServiceConnector.onNullBinding(mComponentNameMock);

        verify(mIServiceConnectionHandlerMock).uninitManager(mComponentNameMock);
        verify(mContextMock).unbindService(any());
        assertFalse(mServiceConnector.isConnectionValid());
    }

    @Test
    public void REF_29941_UT_011_onBindingDied() {
        mServiceConnector.onBindingDied(mComponentNameMock);

        verify(mIServiceConnectionHandlerMock).uninitManager(mComponentNameMock);
        verifyServiceBinding(true);
        assertFalse(mServiceConnector.isConnectionValid());
    }

    private void verifyServiceBinding(boolean isUnbindingExpected) {
        verify(mContextMock).bindService(eq(mIntentMock), any(), eq(Context.BIND_AUTO_CREATE));
        verify(mContextMock, isUnbindingExpected ? times(1) : never()).
                unbindService(any());
    }
}
