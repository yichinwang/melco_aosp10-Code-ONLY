/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.packagemanagerapi;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.os.Bundle;

import com.fca.uconnectservice.AppManagerService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.File;

@PrepareForTest({
        AppManagerService.class,
        MLog.class,
        Context.class,
        ApplicationInfo.class,
        PackageInfo.class,
        PackageManager.class,
        Bundle.class})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
public class PackageManagerApiTest {
    private File mFileMock = null;
    private PackageInfo mPackageInfoMock = null;
    private Context mContextMock = null;
    private PackageManager mPmMock = null;
    private PackageManagerApi mPackageManagerApi = null;
    private ApplicationInfo mAppInfoMock = null;
    private Bundle mBundleMock = null;
    private Object mObjMock = null;
    private String mStringMock = null;

    @Before
    public void createInstance() {
        mContextMock = mock(Context.class);
        mPmMock = mock(PackageManager.class);
        mFileMock = mock(File.class);
        mPackageInfoMock = mock(PackageInfo.class);
        mAppInfoMock = mock(ApplicationInfo.class);
        mBundleMock = mock(Bundle.class);
        mObjMock = mock(Object.class);
        mStringMock = mock(String.class);
        mockStatic(AppManagerService.class);
        mockStatic(MLog.class);
        when(AppManagerService.getContext()).thenReturn(mContextMock);
        when(mContextMock.getPackageManager()).thenReturn(mPmMock);
        mPackageManagerApi = new PackageManagerApi();
    }

    @Test
    public void REF_21085_UT_001_getMetaDataFromApkFile_metaDataBundleIsNull() {
        when(mPmMock.getPackageArchiveInfo(null, PackageManager.GET_META_DATA))
                .thenReturn(mPackageInfoMock);
        mPackageInfoMock.applicationInfo = mAppInfoMock;
        assertNull("method should return null when metaDataBundle is null",
                mPackageManagerApi.getMetaDataFromApkFile(mFileMock, mStringMock));
    }

    @Test
    public void REF_21085_UT_002_getMetaDataFromApkFile_metaDataIsNull() {
        when(mPmMock.getPackageArchiveInfo(null, PackageManager.GET_META_DATA))
                .thenReturn(mPackageInfoMock);
        mPackageInfoMock.applicationInfo = mAppInfoMock;
        mPackageInfoMock.applicationInfo.metaData = mBundleMock;
        assertNull("method should return null when metaData is null",
                mPackageManagerApi.getMetaDataFromApkFile(mFileMock, mStringMock));
    }

    @Test
    public void REF_21085_UT_003_getMetaDataFromApkFile_notNull() {
        when(mPmMock.getPackageArchiveInfo(null, PackageManager.GET_META_DATA))
                .thenReturn(mPackageInfoMock);
        mPackageInfoMock.applicationInfo = mAppInfoMock;
        mPackageInfoMock.applicationInfo.metaData = mBundleMock;
        when(mBundleMock.get(mStringMock)).thenReturn(mObjMock);
        when(mBundleMock.toString()).thenReturn(mStringMock);
        assertNotNull("method should not return null when metaData is not null",
                mPackageManagerApi.getMetaDataFromApkFile(mFileMock, mStringMock));
    }

    @Test
    public void REF_21085_UT_004_getMetaDataFromApkFile_returnBundle() {
        when(mPmMock.getPackageArchiveInfo(null, PackageManager.GET_META_DATA))
                .thenReturn(mPackageInfoMock);
        mPackageInfoMock.applicationInfo = mAppInfoMock;
        mPackageInfoMock.applicationInfo.metaData = mBundleMock;
        assertNotNull("method should not return null",
                mPackageManagerApi.getMetaDataFromApkFile(mFileMock));
    }

    @Test
    public void REF_21085_UT_005_isPackageExist_excFirst() throws NameNotFoundException {
        when(mPmMock.getPackageInfo("packageName", PackageManager.GET_META_DATA))
                .thenThrow(PackageManager.NameNotFoundException.class);
        assertFalse("method should return false when exception in getPackageInfo is thrown",
                mPackageManagerApi.isPackageExist("packageName"));
    }

    @Test
    public void REF_21085_UT_006_isPackageExist_excSecond() throws NameNotFoundException {
        when(mPmMock.getApplicationInfo("packageName", 0))
                .thenThrow(PackageManager.NameNotFoundException.class);
        assertTrue("method should return true when exception in getApplicationInfo is thrown",
                mPackageManagerApi.isPackageExist("packageName"));
    }

    @Test
    public void REF_21085_UT_007_isPackageExist_false() throws NameNotFoundException {
        when(mPmMock.getApplicationInfo("packageName", 0)).thenReturn(mAppInfoMock);
        mAppInfoMock.sourceDir = " ";
        assertTrue("method should return true when conditions are false",
                mPackageManagerApi.isPackageExist("packageName"));
    }

    @Test
    public void REF_21085_UT_008_isPackageExist_trueFalse() throws NameNotFoundException {
        when(mPmMock.getApplicationInfo("packageName", 0)).thenReturn(mAppInfoMock);
        mAppInfoMock.sourceDir = "/system/priv-app/";
        mAppInfoMock.flags = ApplicationInfo.FLAG_UPDATED_SYSTEM_APP;
        assertTrue("method should return true when conditions are false",
                mPackageManagerApi.isPackageExist("packageName"));
    }

    @Test
    public void REF_21085_UT_009_isPackageExist_trueTrueFalse() throws NameNotFoundException {
        when(mPmMock.getApplicationInfo("packageName", 0)).thenReturn(mAppInfoMock);
        mAppInfoMock.sourceDir = "/system/priv-app/";
        mAppInfoMock.flags
                = ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP;
        assertTrue("method should return true when conditions are false",
                mPackageManagerApi.isPackageExist("packageName"));
    }

    @Test
    public void REF_21085_UT_010_isPackageExist_trueTrueTrue() throws NameNotFoundException {
        when(mPmMock.getApplicationInfo("packageName", 0)).thenReturn(mAppInfoMock);
        mAppInfoMock.sourceDir = "/system/priv-app/";
        mAppInfoMock.flags = ApplicationInfo.FLAG_SYSTEM;
        assertFalse("method should return false when conditions are true",
                mPackageManagerApi.isPackageExist("packageName"));
    }

    @Test
    public void REF_21085_UT_011_launchingApkPath_exc() throws NameNotFoundException {
        when(mPmMock.getApplicationInfo("packageName", PackageManager.GET_META_DATA))
                .thenThrow(PackageManager.NameNotFoundException.class);
        assertNull("method should return null when exception is thrown",
                mPackageManagerApi.launchingApkPath("packageName"));
    }

    @Test
    public void REF_21085_UT_012_launchingApkPath_notNull() throws NameNotFoundException {
        when(mPmMock.getApplicationInfo("packageName", PackageManager.GET_META_DATA))
                .thenReturn(mAppInfoMock);
        mAppInfoMock.sourceDir  = " ";
        assertNotNull("method should not return null when exception is not thrown",
                mPackageManagerApi.launchingApkPath("packageName"));
    }

    @Test
    public void REF_21085_UT_013_getPackageName_null() {
        assertNull("method should return null when info is null",
                mPackageManagerApi.getPackageName(mFileMock));
    }

    @Test
    public void REF_21085_UT_014_getPackageName_notNull() {
        when(mPmMock.getPackageArchiveInfo(null, 0)).thenReturn(mPackageInfoMock);
        mPackageInfoMock.packageName = " ";
        assertNotNull("method should not return null when info is not null",
                mPackageManagerApi.getPackageName(mFileMock));
    }

    @Test
    public void REF_21085_UT_015_getPermissionOfApkFile() {
        mPackageManagerApi.getPermissionOfApkFile("apkFilePath");
        verify(mPmMock).getPackageArchiveInfo(
            "apkFilePath", PackageManager.GET_PERMISSIONS);
    }
}
