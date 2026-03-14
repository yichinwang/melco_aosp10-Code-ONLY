/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Binder;
import android.os.RemoteException;

import com.fca.uconnectservice.IManifestReceiverCallback;
import com.fca.uconnectservice.IManifestReceiverManager;
import com.fca.uconnectservice.ManifestReceiverEntry;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventsDispatcher;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FcaEventNotificationServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.AppManagerAdapter;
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
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;
import java.util.Map;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, Binder.class, EventsDispatcher.class, ManifestReceiverEntry.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class AppManagerAdapterTest {

    private final String UCONNECT_SERVICE_PACKAGE_NAME = "com.fca.uconnectservice";
    private final String APPSERVICE_SERVICE_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice";
    private final String SOME_EVENT = "event";
    private final String SOME_CLASS = "class";
    private final String EMPTY_STRING = "";

    @Mock private IManifestReceiverManager mIManifestReceiverManagerMock;
    @Mock private ManifestReceiverEntry mManifestReceiverEntryMock;
    @Mock private EventsDispatcher mEventsDispatcherMock;

    @Captor private ArgumentCaptor<IManifestReceiverCallback> mIManifestReceiverCallbackCaptor;

    private AppManagerAdapter mAppManagerAdapterInstance;

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mockStatic(MLog.class);
        mockStatic(EventsDispatcher.class);

        when(EventsDispatcher.getInstance()).thenReturn(mEventsDispatcherMock);

        mAppManagerAdapterInstance = AppManagerAdapter.getInstance();
    }

    private void verifyPackageNotAdded() {
        verify(mEventsDispatcherMock, never()).
                addAppToSubscribers(anyString(), anyString(), anyString());
    }

    @Test
    public void REF_13813_UT_001_AppManagerAdapter_getInstance() {
        assertNotNull(AppManagerAdapter.getInstance());
    }

    @Test
    public void REF_13813_UT_002_AppManagerAdapter_initializeConnection() throws Exception {
        assertTrue(mAppManagerAdapterInstance.initializeConnection(mIManifestReceiverManagerMock));
        verify(mIManifestReceiverManagerMock).registerListener(any());
        verify(mIManifestReceiverManagerMock, never()).unregisterListener(any());

        // coverage when adapter already init
        reset(mIManifestReceiverManagerMock);
        assertTrue(mAppManagerAdapterInstance.initializeConnection(mIManifestReceiverManagerMock));
        verify(mIManifestReceiverManagerMock).registerListener(any());
        verify(mIManifestReceiverManagerMock).unregisterListener(any());
    }

    @Test
    public void REF_13813_UT_003_AppManagerAdapter_initializeConnection_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIManifestReceiverManagerMock).registerListener(any());

        assertFalse(mAppManagerAdapterInstance.initializeConnection(mIManifestReceiverManagerMock));
        verifyStatic(MLog.class);
        MLog.e(eq(FcaEventNotificationServiceLog.FUNC_ID),
                eq(FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION), anyString());
    }

    @Test
    public void REF_13813_UT_004_AppManagerAdapter_terminateConnection()
            throws Exception {
        mAppManagerAdapterInstance.initializeConnection(mIManifestReceiverManagerMock);

        assertTrue(mAppManagerAdapterInstance.terminateConnection());
        verify(mIManifestReceiverManagerMock).unregisterListener(any());

        // coverage when adapter not init
        reset(mIManifestReceiverManagerMock);
        assertTrue(mAppManagerAdapterInstance.terminateConnection());
        verify(mIManifestReceiverManagerMock, never()).unregisterListener(any());
    }

    @Test
    public void REF_13813_UT_005_AppManagerAdapter_terminateConnection_throwRemoteException()
            throws Exception {
        mAppManagerAdapterInstance.initializeConnection(mIManifestReceiverManagerMock);
        doThrow(RemoteException.class).when(mIManifestReceiverManagerMock).
                unregisterListener(any());

        assertTrue(mAppManagerAdapterInstance.terminateConnection());
        verifyStatic(MLog.class);
        MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_13813_UT_006_AppManagerAdapter_onDataListUpdated_nonNullMap() throws Exception {
        mAppManagerAdapterInstance.initializeConnection(mIManifestReceiverManagerMock);
        verify(mIManifestReceiverManagerMock).registerListener(
                mIManifestReceiverCallbackCaptor.capture());
        IManifestReceiverCallback callback = mIManifestReceiverCallbackCaptor.getValue();

        when(mManifestReceiverEntryMock.getEventName()).thenReturn(SOME_EVENT);
        when(mManifestReceiverEntryMock.getClassName()).thenReturn(SOME_CLASS);

        ManifestReceiverEntry[] entries = {mManifestReceiverEntryMock};
        Map<String, ManifestReceiverEntry[]> map = new HashMap<>();
        map.put(UCONNECT_SERVICE_PACKAGE_NAME, entries);
        map.put(null, entries);
        map.put(EMPTY_STRING, entries);

        callback.onDataListUpdated(map);

        verify(mEventsDispatcherMock).
                addAppToSubscribers(SOME_EVENT, UCONNECT_SERVICE_PACKAGE_NAME, SOME_CLASS);
    }

    @Test
    public void REF_13813_UT_007_AppManagerAdapter_onDataListUpdated_nullMap() throws Exception {
        mAppManagerAdapterInstance.initializeConnection(mIManifestReceiverManagerMock);
        verify(mIManifestReceiverManagerMock).registerListener(
                mIManifestReceiverCallbackCaptor.capture());
        IManifestReceiverCallback callback = mIManifestReceiverCallbackCaptor.getValue();

        callback.onDataListUpdated(null);

        verifyPackageNotAdded();
    }

    @Test
    public void REF_13813_UT_008_AppManagerAdapter_onPackageDataAdded_nonNullPackageName()
            throws Exception {
        mAppManagerAdapterInstance.initializeConnection(mIManifestReceiverManagerMock);
        verify(mIManifestReceiverManagerMock).registerListener(
                mIManifestReceiverCallbackCaptor.capture());
        IManifestReceiverCallback callback = mIManifestReceiverCallbackCaptor.getValue();

        when(mManifestReceiverEntryMock.getEventName()).thenReturn(SOME_EVENT);
        when(mManifestReceiverEntryMock.getClassName()).thenReturn(SOME_CLASS);

        ManifestReceiverEntry[] entries = {mManifestReceiverEntryMock};

        callback.onPackageDataAdded(APPSERVICE_SERVICE_PACKAGE_NAME, entries);

        verify(mEventsDispatcherMock).
                addAppToSubscribers(SOME_EVENT, APPSERVICE_SERVICE_PACKAGE_NAME, SOME_CLASS);
    }

    @Test
    public void REF_13813_UT_009_AppManagerAdapter_onPackageDataAdded_nullPackageName()
            throws Exception {
        mAppManagerAdapterInstance.initializeConnection(mIManifestReceiverManagerMock);
        verify(mIManifestReceiverManagerMock).registerListener(
                mIManifestReceiverCallbackCaptor.capture());
        IManifestReceiverCallback callback = mIManifestReceiverCallbackCaptor.getValue();

        callback.onPackageDataAdded(null, null);

        verifyPackageNotAdded();
    }

    @Test
    public void REF_13813_UT_010_AppManagerAdapter_onPackageDataAdded_emptyPackageName()
            throws Exception {
        mAppManagerAdapterInstance.initializeConnection(mIManifestReceiverManagerMock);
        verify(mIManifestReceiverManagerMock).registerListener(
                mIManifestReceiverCallbackCaptor.capture());
        IManifestReceiverCallback callback = mIManifestReceiverCallbackCaptor.getValue();

        callback.onPackageDataAdded(EMPTY_STRING, null);

        verifyPackageNotAdded();
    }

    @Test
    public void REF_13813_UT_011_AppManagerAdapter_onPackageDataRemoved() throws Exception {
        mAppManagerAdapterInstance.initializeConnection(mIManifestReceiverManagerMock);
        verify(mIManifestReceiverManagerMock).registerListener(
                mIManifestReceiverCallbackCaptor.capture());
        IManifestReceiverCallback callback = mIManifestReceiverCallbackCaptor.getValue();

        callback.onPackageDataRemoved(UCONNECT_SERVICE_PACKAGE_NAME);

        verify(mEventsDispatcherMock).removeAppFromSubscribers(UCONNECT_SERVICE_PACKAGE_NAME);
    }
}
