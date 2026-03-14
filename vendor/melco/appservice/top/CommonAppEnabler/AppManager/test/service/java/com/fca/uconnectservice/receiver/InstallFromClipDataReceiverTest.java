/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.appmanagerinstaller.installer.InstallApkFromClipDataAsyncTask;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({
        InstallFromClipDataReceiver.class,
        Context.class,
        Intent.class,
        IntentFilter.class,
        AsyncTask.class,
        AppManager.class,
        InstallApkFromClipDataAsyncTask.class})
@RunWith(PowerMockRunner.class)
public class InstallFromClipDataReceiverTest {
    private Context mContextMock = null;
    private Intent mIntentMock = null;

    @Before
    public void createInstance() throws Exception {
        mContextMock = mock(Context.class);
        mIntentMock = mock(Intent.class);

        whenNew(InstallApkFromClipDataAsyncTask.class)
                .withNoArguments().thenReturn(mock(InstallApkFromClipDataAsyncTask.class));
    }

    @Test
    public void REF_30814_UT_001_initDebugReceivers() {
        InstallFromClipDataReceiver installFromClipDataReceiver = new InstallFromClipDataReceiver();
        installFromClipDataReceiver.initDebugReceivers(mContextMock);
    }

    @Test
    public void REF_30814_UT_002_initReceivers() {
        InstallFromClipDataReceiver installFromClipDataReceiver = new InstallFromClipDataReceiver();
        installFromClipDataReceiver.initReceivers(mContextMock);
    }

    @Test
    public void REF_30814_UT_003_termReceivers() {
        InstallFromClipDataReceiver installFromClipDataReceiver = new InstallFromClipDataReceiver();
        installFromClipDataReceiver.termReceivers(mContextMock);
    }

    @Test
    public void REF_30814_UT_004_onReceive() {
        InstallFromClipDataReceiver installFromClipDataReceiver = new InstallFromClipDataReceiver();
        installFromClipDataReceiver.onReceive(mContextMock, mIntentMock);
    }
}
