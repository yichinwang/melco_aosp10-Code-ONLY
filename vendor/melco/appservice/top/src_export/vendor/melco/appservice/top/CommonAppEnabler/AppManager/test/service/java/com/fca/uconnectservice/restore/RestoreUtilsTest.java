/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.restore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;

import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.appmanagerdrm.AppManagerDRM;
import com.fca.uconnectservice.saver.RestoreApplicationSaver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.File;

@PrepareForTest(fullyQualifiedNames = {
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.saver.RestoreApplicationSaver",
        "android.content.Context",
        "com.fca.uconnectservice.appmanagerdrm.AppManagerDRM",
        "java.io.File",
        "com.fca.uconnectservice.AppManagerService",
        "com.fca.uconnectservice.restore.RestoreUtils"})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
@RunWith(PowerMockRunner.class)
public class RestoreUtilsTest {

    @Mock private Context mContextMock = null;
    @Mock private RestoreApplicationSaver mRestoreApplicationSaverMock = null;
    @Mock private AppManagerDRM mAppManagerDRMMock = null;
    @Mock private File mFileMock = null;

    @Before
    public void createInstance() throws Exception {
        mockStatic(MLog.class);
        mockStatic(AppManagerService.class);
    }

    @Test
    public void REF_30820_UT_001_constructor() {
        assertNotNull(new RestoreUtils());
    }

    @Test
    public void REF_30820_UT_002_isDrmUpdated_DRMNotExist() throws Exception {
        when(AppManagerService.getContext()).thenReturn(mContextMock);
        whenNew(RestoreApplicationSaver.class).withArguments(mContextMock)
                .thenReturn(mRestoreApplicationSaverMock);
        when(mRestoreApplicationSaverMock.loadDrmPropertiesHash())
                .thenReturn("saved drm.properties hash");
        whenNew(AppManagerDRM.class).withArguments(mContextMock)
                .thenReturn(mAppManagerDRMMock);
        when(mAppManagerDRMMock.isDRMPropertiesExist()).thenReturn(false);
        when(mAppManagerDRMMock.getDrmHash()).thenReturn("");

        assertTrue("method should return true when DRM properties does not exist",
                RestoreUtils.isDrmUpdated());
    }

    @Test
    public void REF_30820_UT_003_isDrmUpdated_DRMUpdated() throws Exception {
        when(AppManagerService.getContext()).thenReturn(mContextMock);
        whenNew(RestoreApplicationSaver.class).withArguments(mContextMock)
                .thenReturn(mRestoreApplicationSaverMock);
        when(mRestoreApplicationSaverMock.loadDrmPropertiesHash())
                .thenReturn("saved drm.properties hash");
        whenNew(AppManagerDRM.class).withArguments(mContextMock)
                .thenReturn(mAppManagerDRMMock);
        when(mAppManagerDRMMock.isDRMPropertiesExist()).thenReturn(true);
        when(mAppManagerDRMMock.getDrmHash()).thenReturn("drmHash");
        when(mRestoreApplicationSaverMock.loadDrmHash())
                .thenReturn("another drmHash");

        assertTrue("method should return true when DRM properties are updated",
                RestoreUtils.isDrmUpdated());
    }

    @Test
    public void REF_30820_UT_004_isDrmUpdated_DRMNotUpdated() throws Exception {
        when(AppManagerService.getContext()).thenReturn(mContextMock);
        whenNew(RestoreApplicationSaver.class).withArguments(mContextMock)
                .thenReturn(mRestoreApplicationSaverMock);
        when(mRestoreApplicationSaverMock.loadDrmPropertiesHash())
                .thenReturn("saved drm.properties hash");
        whenNew(AppManagerDRM.class).withArguments(mContextMock)
                .thenReturn(mAppManagerDRMMock);

        when(mAppManagerDRMMock.isDRMPropertiesExist()).thenReturn(true);
        when(mAppManagerDRMMock.getDrmHash()).thenReturn("drmHash");
        when(mRestoreApplicationSaverMock.loadDrmHash())
                .thenReturn("drmHash");

        assertFalse("method should return false when DRM properties are not updated",
                RestoreUtils.isDrmUpdated());
    }

    @Test
    public void REF_30820_UT_005_getApkFromFolder_folder() {
        File file1Mock = mock(File.class);
        File file2Mock = mock(File.class);
        File directoryMock = mock(File.class);
        File[] fileMocks = new File[]{directoryMock, file1Mock, file2Mock};
        when(mFileMock.listFiles()).thenReturn(fileMocks);
        when(directoryMock.listFiles()).thenReturn(new File[]{});
        when(file1Mock.isDirectory()).thenReturn(false);
        when(file2Mock.isDirectory()).thenReturn(false);
        when(directoryMock.isDirectory()).thenReturn(true);
        when(file1Mock.getName()).thenReturn("filename.apk");
        when(file2Mock.getName()).thenReturn("filename");

        assertEquals("method should return ArrayList with 1 element when input is: " +
                "folder, that contains empty folder, .apk file and not .apk file",
                RestoreUtils.getApkFromFolder(mFileMock).size(), 1);
    }

    @Test
    public void REF_30820_UT_006_getApkFromFolder_notFolder() {
        when(mFileMock.listFiles()).thenReturn(null);
        assertNull("method should return null when input is not a folder",
                RestoreUtils.getApkFromFolder(mFileMock));
    }

    @Test
    public void REF_30820_UT_007_getApkFromRepository() {
        assertNull("method should return null when input is not a folder",
                RestoreUtils.getApkFromRepository());
    }
}
