/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import static org.powermock.api.mockito.PowerMockito.mock;

import android.content.Context;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest(fullyQualifiedNames = {
        "com.fca.uconnectservice.receiver.*",
        "android.content.Context"})
public class AppManagerReceiverManagerTest {
    private Context mContextMock = null;

    @Before
    public void createInstance() {
        mContextMock = mock(Context.class);
    }

    @Test
    public void REF_30219_UT_001_setDebugMode() {
        AppManagerReceiverManager appManagerReceiverManager = new AppManagerReceiverManager();
        appManagerReceiverManager.setDebugMode(mContextMock);
        appManagerReceiverManager.setSecureMode(mContextMock);
        appManagerReceiverManager.resetMode(mContextMock);
    }

    @Test
    public void REF_30219_UT_002_setSecureMode() {
        AppManagerReceiverManager appManagerReceiverManager = new AppManagerReceiverManager();
        appManagerReceiverManager.setSecureMode(mContextMock);
        appManagerReceiverManager.setDebugMode(mContextMock);
        appManagerReceiverManager.resetMode(mContextMock);
    }

    @Test
    public void REF_30219_UT_003_resetMode() {
        AppManagerReceiverManager appManagerReceiverManager = new AppManagerReceiverManager();
        appManagerReceiverManager.resetMode(mContextMock);
    }
}
