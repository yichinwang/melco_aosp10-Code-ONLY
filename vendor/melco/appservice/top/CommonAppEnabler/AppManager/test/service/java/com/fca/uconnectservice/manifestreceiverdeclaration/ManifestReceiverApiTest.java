/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.manifestreceiverdeclaration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.os.Bundle;

import com.fca.uconnectservice.ManifestReceiverEntry;
import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

@PrepareForTest({MLog.class, ManifestReceiverEntryHolder.class, ManifestReceiverCallbacks.class,
        Bundle.class, PackageManagerApi.class, ManifestReceiverApi.class,
        ManifestReceiverEntry.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "android.os.Bundle",
        "com.fca.uconnectservice.manifestreceiverdeclaration.ManifestReceiverCallbacks"})
@RunWith(PowerMockRunner.class)
public class ManifestReceiverApiTest {

    private final static String PACKAGE_NAME = "com.fca.package";
    private final static String ACTION = "TUTORIAL_REQUEST";

    private static final String TAG_PART_PACKAGE = "com.fca.uconnect.CAE.package.";
    private static final String TAG_PART_CLASS = "com.fca.uconnect.CAE.class.";

    private final static String ACTION_PACKAGE = TAG_PART_PACKAGE + ACTION;
    private final static String ACTION_CLASS = TAG_PART_CLASS + ACTION;

    private static final String PACKAGE_META_DATA_VALUE = "com.fca.uconnect.first";
    private static final String CLASS_META_DATA_VALUE = "com.fca.uconnect.first.FirstActivity";

    @Mock private ManifestReceiverEntryHolder mManifestReceiverEntryHolderMock;
    @Mock private ManifestReceiverCallbacks mManifestReceiverCallbacksMock;
    @Mock private File mFileMock;
    @Mock private PackageManagerApi mPackageManagerApiMock;
    @Mock private Bundle mBundleMock;
    @Mock private ManifestReceiverEntry mManifestReceiverEntryMock;

    private ManifestReceiverApi mManifestReceiverApi;

    @Before
    public void setup() throws Exception {
        mockStatic(MLog.class);
        mockStatic(ManifestReceiverEntryHolder.class);
        mockStatic(ManifestReceiverCallbacks.class);

        whenNew(ManifestReceiverEntry.class).withAnyArguments().
                thenReturn(mManifestReceiverEntryMock);

        when(ManifestReceiverCallbacks.getInstance()).thenReturn(mManifestReceiverCallbacksMock);
        when(ManifestReceiverEntryHolder.getInstance()).
                thenReturn(mManifestReceiverEntryHolderMock);

        mManifestReceiverApi = new ManifestReceiverApi();
    }

    @Test
    public void REF_30574_UT_001_addFromManifest_success() throws Exception {
        setupGetMetaDataFromApkFile(mBundleMock);

        mockBundleKeySet(ACTION_PACKAGE, ACTION_CLASS, ACTION);

        when(mBundleMock.getString(ACTION_PACKAGE)).thenReturn(PACKAGE_META_DATA_VALUE);
        when(mBundleMock.getString(ACTION_CLASS)).thenReturn(CLASS_META_DATA_VALUE);

        mManifestReceiverApi.addFromManifest(mFileMock, PACKAGE_NAME);

        verify(mManifestReceiverCallbacksMock).notifyEntryAdd(PACKAGE_NAME);
    }

    @Test
    public void REF_30574_UT_002_addFromManifest_invalidEntries_equalsForPackageAndClass()
            throws Exception {
        setupGetMetaDataFromApkFile(mBundleMock);

        mockBundleKeySet(ACTION_PACKAGE, ACTION_CLASS, ACTION);

        when(mBundleMock.getString(ACTION_PACKAGE)).thenReturn(ACTION);
        when(mBundleMock.getString(ACTION_CLASS)).thenReturn(ACTION);

        mManifestReceiverApi.addFromManifest(mFileMock, PACKAGE_NAME);

        verify(mManifestReceiverCallbacksMock, never()).notifyEntryAdd(PACKAGE_NAME);
    }

    @Test
    public void REF_30574_UT_003_addFromManifest_invalidEntries_classNotContainPackage()
            throws Exception {
        setupGetMetaDataFromApkFile(mBundleMock);

        mockBundleKeySet(ACTION_PACKAGE, ACTION_CLASS, ACTION);

        when(mBundleMock.getString(ACTION_PACKAGE)).thenReturn(ACTION);
        when(mBundleMock.getString(ACTION_CLASS)).thenReturn(CLASS_META_DATA_VALUE);

        mManifestReceiverApi.addFromManifest(mFileMock, PACKAGE_NAME);

        verify(mManifestReceiverCallbacksMock, never()).notifyEntryAdd(PACKAGE_NAME);
    }

    @Test
    public void REF_30574_UT_004_addFromManifest_invalidEntries_classMetaDataIsNull()
            throws Exception {
        setupGetMetaDataFromApkFile(mBundleMock);

        mockBundleKeySet(ACTION_PACKAGE, ACTION_CLASS, ACTION);

        when(mBundleMock.getString(ACTION_PACKAGE)).thenReturn(ACTION);

        mManifestReceiverApi.addFromManifest(mFileMock, PACKAGE_NAME);

        verify(mManifestReceiverCallbacksMock, never()).notifyEntryAdd(PACKAGE_NAME);
    }

    @Test
    public void REF_30574_UT_005_addFromManifest_invalidEntries_packageMetaDataIsNull()
            throws Exception {
        setupGetMetaDataFromApkFile(mBundleMock);

        mockBundleKeySet(ACTION_PACKAGE, ACTION_CLASS, ACTION);

        mManifestReceiverApi.addFromManifest(mFileMock, PACKAGE_NAME);

        verify(mManifestReceiverCallbacksMock, never()).notifyEntryAdd(PACKAGE_NAME);
    }

    @Test
    public void REF_30574_UT_006_addFromManifest_invalidEvents_presentOnlyClass() throws Exception {
        setupGetMetaDataFromApkFile(mBundleMock);

        mockBundleKeySet(ACTION_CLASS);

        mManifestReceiverApi.addFromManifest(mFileMock, PACKAGE_NAME);

        verify(mManifestReceiverCallbacksMock, never()).notifyEntryAdd(PACKAGE_NAME);
    }

    @Test
    public void REF_30574_UT_007_addFromManifest_invalidEvents_presentOnlyPackage()
            throws Exception {
        setupGetMetaDataFromApkFile(mBundleMock);

        mockBundleKeySet(ACTION_PACKAGE);

        mManifestReceiverApi.addFromManifest(mFileMock, PACKAGE_NAME);

        verify(mManifestReceiverCallbacksMock, never()).notifyEntryAdd(PACKAGE_NAME);
    }

    @Test
    public void REF_30574_UT_008_addFromManifest_invalidEvents_withoutEvents() throws Exception {
        setupGetMetaDataFromApkFile(mBundleMock);

        mockBundleKeySet(ACTION);

        mManifestReceiverApi.addFromManifest(mFileMock, PACKAGE_NAME);

        verify(mManifestReceiverCallbacksMock, never()).notifyEntryAdd(PACKAGE_NAME);
    }

    @Test
    public void REF_30574_UT_009_addFromManifest_invalidEvents_moreEventsThanPackage()
            throws Exception {
        setupGetMetaDataFromApkFile(mBundleMock);

        mockBundleKeySet(ACTION_PACKAGE, ACTION_CLASS, TAG_PART_PACKAGE, TAG_PART_CLASS);

        mManifestReceiverApi.addFromManifest(mFileMock, PACKAGE_NAME);

        verify(mManifestReceiverCallbacksMock, never()).notifyEntryAdd(PACKAGE_NAME);
    }

    @Test
    public void REF_30574_UT_010_addFromManifest_bundleIsNull() throws Exception {
        setupGetMetaDataFromApkFile(null);

        mManifestReceiverApi.addFromManifest(mFileMock, PACKAGE_NAME);

        verify(mManifestReceiverCallbacksMock, never()).notifyEntryAdd(PACKAGE_NAME);
    }

    @Test
    public void REF_30574_UT_011_removeEntry_success() {
        when(mManifestReceiverEntryHolderMock.removeEntry(anyString())).thenReturn(true);

        mManifestReceiverApi.removeEntry(PACKAGE_NAME);

        verify(mManifestReceiverCallbacksMock).noitifyEntryRemove(PACKAGE_NAME);
    }

    @Test
    public void REF_30574_UT_012_removeEntry_failed() {
        when(mManifestReceiverEntryHolderMock.removeEntry(anyString())).thenReturn(false);

        mManifestReceiverApi.removeEntry(PACKAGE_NAME);

        verify(mManifestReceiverCallbacksMock, never()).noitifyEntryRemove(PACKAGE_NAME);
    }

    private void setupGetMetaDataFromApkFile(Bundle metaBundle) throws Exception {
        whenNew(PackageManagerApi.class).withAnyArguments().thenReturn(mPackageManagerApiMock);
        when(mPackageManagerApiMock.getMetaDataFromApkFile(any())).thenReturn(metaBundle);
    }

    private void mockBundleKeySet(String... keys) {
        Set<String> metaDataKeys = new HashSet<>();

        for(String key : keys) {
            metaDataKeys.add(key);
        }

        when(mBundleMock.keySet()).thenReturn(metaDataKeys);
    }
}
