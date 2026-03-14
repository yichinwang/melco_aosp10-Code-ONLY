/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.manifestreceiverdeclaration;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.fca.uconnectservice.IManifestReceiverCallback;
import com.fca.uconnectservice.ManifestReceiverEntry;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@PrepareForTest({MLog.class, ManifestReceiverCallbacks.class, ManifestReceiverEntryHolder.class,
        ManifestReceiverEntry.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@RunWith(PowerMockRunner.class)
public class ManifestReceiverCallbacksTest {

    private static final String PACKAGE_NAME1 = "package";
    private static final String PACKAGE_NAME2 = "package2";

    private static final int NUM_OF_LISTENERS = 1;

    @Mock private RemoteCallbackList mRemoteCallbackListMock;
    @Mock private IManifestReceiverCallback mIManifestReceiverCallbackMock;
    @Mock private ManifestReceiverEntryHolder mManifestReceiverEntryHolderMock;
    @Mock private ManifestReceiverEntry mManifestReceiverEntryMock;

    private ManifestReceiverCallbacks mManifestReceiverCallbacks;

    @Before
    public void setup() throws Exception {
        mockStatic(MLog.class);

        whenNew(RemoteCallbackList.class).withAnyArguments().thenReturn(mRemoteCallbackListMock);

        mManifestReceiverCallbacks = ManifestReceiverCallbacks.getInstance();
        Whitebox.setInternalState(mManifestReceiverCallbacks,
                "mCallbackList", mRemoteCallbackListMock);
    }

    @Test
    public void REF_30590_UT_001_registerCallback() {
        mManifestReceiverCallbacks.registerCallback(mIManifestReceiverCallbackMock);

        verify(mRemoteCallbackListMock).register(mIManifestReceiverCallbackMock);
    }

    @Test
    public void REF_30590_UT_002_unregisterCallback() {
        mManifestReceiverCallbacks.unregisterCallback(mIManifestReceiverCallbackMock);

        verify(mRemoteCallbackListMock).unregister(mIManifestReceiverCallbackMock);
    }

    @Test
    public void REF_30590_UT_003_notifyEntriesAll() throws Exception {
        Set<ManifestReceiverEntry> entrySet = new HashSet<>();
        entrySet.add(mManifestReceiverEntryMock);

        Map<String, Set<ManifestReceiverEntry>> allData = new HashMap<>();
        allData.put(PACKAGE_NAME1, entrySet);
        allData.put(PACKAGE_NAME2, entrySet);

        mockManifestReceiverEntryHolderInstance();
        when(mManifestReceiverEntryHolderMock.getAll()).thenReturn(allData);

        setupBroadcasting();

        mManifestReceiverCallbacks.notifyEntriesAll();

        verify(mIManifestReceiverCallbackMock).onDataListUpdated(any());
    }

    @Test
    public void REF_30590_UT_004_notifyEntriesAll_throwException() throws Exception {
        Set<ManifestReceiverEntry> entrySet = new HashSet<>();
        entrySet.add(mManifestReceiverEntryMock);

        Map<String, Set<ManifestReceiverEntry>> allData = new HashMap<>();
        allData.put(PACKAGE_NAME1, entrySet);
        allData.put(PACKAGE_NAME2, entrySet);

        mockManifestReceiverEntryHolderInstance();
        when(mManifestReceiverEntryHolderMock.getAll()).thenReturn(allData);

        setupBroadcasting();
        doThrow(RemoteException.class).when(mIManifestReceiverCallbackMock).
                onDataListUpdated(any());

        mManifestReceiverCallbacks.notifyEntriesAll();
    }

    @Test
    public void REF_30590_UT_005_notifyEntriesAll_emptyEntryHolder() throws Exception {
        Map<String, Set<ManifestReceiverEntry>> allData = new HashMap<>();

        mockManifestReceiverEntryHolderInstance();
        when(mManifestReceiverEntryHolderMock.getAll()).thenReturn(allData);

        mManifestReceiverCallbacks.notifyEntriesAll();

        verify(mIManifestReceiverCallbackMock, never()).onDataListUpdated(any());
    }

    @Test
    public void REF_30590_UT_006_notifyEntryAdd() throws Exception {
        Set<ManifestReceiverEntry> entrySet = new HashSet<>();
        entrySet.add(mManifestReceiverEntryMock);

        Map<String, Set<ManifestReceiverEntry>> allData = new HashMap<>();
        allData.put(PACKAGE_NAME1, entrySet);

        mockManifestReceiverEntryHolderInstance();
        when(mManifestReceiverEntryHolderMock.getAll()).thenReturn(allData);

        setupBroadcasting();

        mManifestReceiverCallbacks.notifyEntryAdd(PACKAGE_NAME1);

        verify(mIManifestReceiverCallbackMock).onPackageDataAdded(eq(PACKAGE_NAME1), any());
    }

    @Test
    public void REF_30590_UT_007_notifyEntryAdd_throwException() throws Exception {
        Set<ManifestReceiverEntry> entrySet = new HashSet<>();
        entrySet.add(mManifestReceiverEntryMock);

        Map<String, Set<ManifestReceiverEntry>> allData = new HashMap<>();
        allData.put(PACKAGE_NAME1, entrySet);

        mockManifestReceiverEntryHolderInstance();
        when(mManifestReceiverEntryHolderMock.getAll()).thenReturn(allData);

        setupBroadcasting();
        doThrow(RemoteException.class).when(mIManifestReceiverCallbackMock).
                onPackageDataAdded(anyString(), any());

        mManifestReceiverCallbacks.notifyEntryAdd(PACKAGE_NAME1);
    }

    @Test
    public void REF_30590_UT_008_notifyEntryAdd_emptyMap() throws Exception {
        Map<String, Set<ManifestReceiverEntry>> allData = new HashMap<>();

        mockManifestReceiverEntryHolderInstance();
        when(mManifestReceiverEntryHolderMock.getAll()).thenReturn(allData);

        setupBroadcasting();

        mManifestReceiverCallbacks.notifyEntryAdd(PACKAGE_NAME1);

        verify(mIManifestReceiverCallbackMock, never()).
                onPackageDataAdded(eq(PACKAGE_NAME1), any());
    }

    @Test
    public void REF_30590_UT_009_notifyEntryAdd_emptyEntrySet() throws Exception {
        Set<ManifestReceiverEntry> entrySet = new HashSet<>();

        Map<String, Set<ManifestReceiverEntry>> allData = new HashMap<>();
        allData.put(PACKAGE_NAME1, entrySet);

        mockManifestReceiverEntryHolderInstance();
        when(mManifestReceiverEntryHolderMock.getAll()).thenReturn(allData);

        setupBroadcasting();

        mManifestReceiverCallbacks.notifyEntryAdd(PACKAGE_NAME1);

        verify(mIManifestReceiverCallbackMock, never()).
                onPackageDataAdded(eq(PACKAGE_NAME1), any());
    }

    @Test
    public void REF_30590_UT_010_noitifyEntryRemove() throws Exception {
        setupBroadcasting();

        mManifestReceiverCallbacks.noitifyEntryRemove(PACKAGE_NAME1);

        verify(mIManifestReceiverCallbackMock).onPackageDataRemoved(PACKAGE_NAME1);
    }

    @Test
    public void REF_30590_UT_011_noitifyEntryRemove_throwException() throws Exception {
        setupBroadcasting();
        doThrow(RemoteException.class).when(mIManifestReceiverCallbackMock).
                onPackageDataRemoved(anyString());

        mManifestReceiverCallbacks.noitifyEntryRemove(PACKAGE_NAME1);
    }

    private void mockManifestReceiverEntryHolderInstance() {
        mockStatic(ManifestReceiverEntryHolder.class);
        when(ManifestReceiverEntryHolder.getInstance()).
                thenReturn(mManifestReceiverEntryHolderMock);
    }

    private void setupBroadcasting() {
        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(NUM_OF_LISTENERS);
        when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).
                thenReturn(mIManifestReceiverCallbackMock);
    }
}
