/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.appmanagerinstaller.installer.InstallApkFromUriAsyncTask;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({
        InstallFromUriReceiver.class,
        AppManager.class,
        InstallApkFromUriAsyncTask.class,
        MLog.class,
        Context.class,
        Intent.class,
        IntentFilter.class,
        AsyncTask.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
@RunWith(PowerMockRunner.class)
public class InstallFromUriReceiverTest {
    private Context mContextMock = null;
    private Intent mIntentMock = null;
    private IntentFilter mIntentFilterMock = null;

    @Before
    public void createInstance() throws Exception {
        mockStatic(MLog.class);

        mContextMock = mock(Context.class);
        mIntentMock = mock(Intent.class);
        mIntentFilterMock = mock(IntentFilter.class);

        whenNew(InstallApkFromUriAsyncTask.class)
                .withNoArguments().thenReturn(mock(InstallApkFromUriAsyncTask.class));
    }

    @Test
    public void REF_30815_UT_001_initDebugReceivers() {
        InstallFromUriReceiver installFromUriReceiver = new InstallFromUriReceiver();
        installFromUriReceiver.initDebugReceivers(mContextMock);
    }

    @Test
    public void REF_30815_UT_002_initReceivers() {
        InstallFromUriReceiver installFromUriReceiver = new InstallFromUriReceiver();
        installFromUriReceiver.initReceivers(mContextMock);
    }

    @Test
    public void REF_30815_UT_003_termReceivers() {
        InstallFromUriReceiver installFromUriReceiver = new InstallFromUriReceiver();
        installFromUriReceiver.termReceivers(mContextMock);
    }

    @Test
    public void REF_30815_UT_004_onReceive() {
        InstallFromUriReceiver installFromUriReceiver = new InstallFromUriReceiver();
        installFromUriReceiver.onReceive(mContextMock, mIntentMock);
    }

    @Test
    public void REF_30815_UT_005_createFilter() throws Exception {
        whenNew(IntentFilter.class).withArguments(AppManager.ACTION_INSTALL_APPS)
                .thenReturn(mIntentFilterMock);
        doThrow(IntentFilter.MalformedMimeTypeException.class)
                .when(mIntentFilterMock).addDataType(anyString());
        InstallFromUriReceiver installFromUriReceiver = new InstallFromUriReceiver();
        installFromUriReceiver.initReceivers(mContextMock);
    }
}
