/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.appmanagerinstaller.uninstaller.UninstallerAsyncTask;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({
        UninstallReceiver.class,
        AppManager.class,
        UninstallerAsyncTask.class,
        Context.class,
        Intent.class,
        IntentFilter.class,
        AsyncTask.class})
@RunWith(PowerMockRunner.class)
public class UninstallReceiverTest {
    private Context mContextMock = null;
    private Intent mIntentMock = null;

    @Before
    public void createInstance() throws Exception {
        mContextMock = mock(Context.class);
        mIntentMock = mock(Intent.class);

        whenNew(UninstallerAsyncTask.class)
                .withNoArguments().thenReturn(mock(UninstallerAsyncTask.class));
    }

    @Test
    public void REF_30818_UT_001_initDebugReceivers() {
        UninstallReceiver uninstallReceiver = new UninstallReceiver();
        uninstallReceiver.initDebugReceivers(mContextMock);
    }

    @Test
    public void REF_30818_UT_002_initReceivers() {
        UninstallReceiver uninstallReceiver = new UninstallReceiver();
        uninstallReceiver.initReceivers(mContextMock);
    }

    @Test
    public void REF_30818_UT_003_termReceivers() {
        UninstallReceiver uninstallReceiver = new UninstallReceiver();
        uninstallReceiver.termReceivers(mContextMock);
    }

    @Test
    public void REF_30818_UT_004_onReceive() {
        UninstallReceiver uninstallReceiver = new UninstallReceiver();
        uninstallReceiver.onReceive(mContextMock, mIntentMock);
    }
}
