/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.settingslib;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import android.os.Binder;
import android.os.RemoteException;

import com.fca.ahu.lib.settingslib.SettingsManager;
import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.ISettingsManager;
import com.mitsubishielectric.ahu.appservice.fcasettingsserviceinterface.IFcaSettingsService;
import com.mitsubishielectric.ahu.appservice.fcasettingsserviceinterface.IFcaISettingsManagerCallback;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Binder.class})
public class SettingsManagerTest {

    @Mock private IFcaSettingsService mIFcaSettingsServiceMock;

    @Captor ArgumentCaptor<IFcaISettingsManagerCallback> mIFcaISettingsManagerCallbackCaptor;

    private SettingsManager mSettingsManager;

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mSettingsManager = new SettingsManager(mIFcaSettingsServiceMock);
    }

    @Test
    public void REF_13963_UT_001_getManagerVersion() {
        assertEquals(mSettingsManager.getManagerVersion(), ISettingsManager.version);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13963_UT_002_getDriveModeTransitionPopups() throws Exception {
        mSettingsManager.getDriveModeTransitionPopups();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13963_UT_003_getDriveModeTransitionPopups_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaSettingsServiceMock).
                getDriveModeTransitionPopups();
        mSettingsManager.getDriveModeTransitionPopups();
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13963_UT_004_registerSettingsManagerCallback() throws Exception {
        mSettingsManager.registerSettingsManagerCallback(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13963_UT_005_registerSettingsManagerCallback_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaSettingsServiceMock).
                registerSettingsManagerCallback(any());
        mSettingsManager.registerSettingsManagerCallback(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13963_UT_006_unregisterSettingsManagerCallback() throws Exception {
        mSettingsManager.unregisterSettingsManagerCallback(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_13963_UT_007_unregisterSettingsManagerCallback_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaSettingsServiceMock).
                unregisterSettingsManagerCallback(any());
        mSettingsManager.unregisterSettingsManagerCallback(null);
    }

    @Test
    public void REF_13963_UT_008_onDriveModeTransitionPopupsChange() throws Exception {
        try {
            mSettingsManager.registerSettingsManagerCallback(null);
        } catch (PropertyNotSupported e) {}

        verify(mIFcaSettingsServiceMock).registerSettingsManagerCallback(
                mIFcaISettingsManagerCallbackCaptor.capture());
        IFcaISettingsManagerCallback callback = mIFcaISettingsManagerCallbackCaptor.getValue();
        // only for coverage
        callback.onDriveModeTransitionPopupsChange(true);
    }
}
