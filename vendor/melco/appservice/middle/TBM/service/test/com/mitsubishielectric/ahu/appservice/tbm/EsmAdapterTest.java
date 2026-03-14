/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static org.mockito.ArgumentMatchers.any;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest(ExternalInputKeyManager.class)
public class EsmAdapterTest {

    private EsmAdapter mEsmAdapter;

    @Before
    public void setUp() throws Exception {
        ExtSrvManager manager = Mockito.mock(ExtSrvManager.class);
        IBinder binder = Mockito.mock(IBinder.class);
        Mockito.when(binder.queryLocalInterface(Mockito.anyString())).thenReturn(null);
        Mockito.when(manager.getService(Mockito.anyString())).thenReturn(binder);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.doNothing().when(ExternalInputKeyManager.class, "setBinder", any());
        mEsmAdapter = new EsmAdapter(manager);
    }

    @Test
    public void testInitialization() {
        IBinder binder = Mockito.mock(IBinder.class);
        mEsmAdapter.onFwServiceRestarted(Const.CMS_SERVICE, binder);
        mEsmAdapter.onFwServiceRestarted(Const.AUDIO_MIC_SERVICE, binder);
        mEsmAdapter.onFwServiceRestarted(Const.AUDIO_MODE_MANAGER, binder);
        mEsmAdapter.onFwServiceRestarted(Const.AUDIO_SIGNAL_PROCESSING_SERVICE, binder);
        mEsmAdapter.onFwServiceRestarted(Const.CPU_COM_SERVICE, binder);
        mEsmAdapter.onFwServiceRestarted(Const.EXTERNAL_INPUT_KEY_SERVICE, binder);
        mEsmAdapter.onFwServiceRestarted(Const.EXTNETWORK_SERVICE, binder);
        mEsmAdapter.onFwServiceRestarted(Const.POPUP_SERVICE, binder);
        mEsmAdapter.onFwServiceRestarted(Const.VEHICLE_CONFIG_READER_SERVICE, binder);
        mEsmAdapter.onFwServiceRestarted(Const.VEHICLE_POWER_SERVICE, binder);

        Assert.assertNotNull(mEsmAdapter);
        Assert.assertNotNull(mEsmAdapter.getAudioMicManager());
        Assert.assertNotNull(mEsmAdapter.getAudioModeManager());
        Assert.assertNotNull(mEsmAdapter.getAudioSignalProcessingService());
        Assert.assertNotNull(mEsmAdapter.getCpuComManager());
        Assert.assertNotNull(mEsmAdapter.getExtNetworkManager());
        Assert.assertNotNull(mEsmAdapter.getPopupManager());
        Assert.assertNotNull(mEsmAdapter.getVehicleConfigReaderManager());
        Assert.assertNotNull(mEsmAdapter.getVpsManger());
    }

    @Test
    public void testOnReceiveSuccessful() {
        Intent intent = Mockito.mock(Intent.class);
        Bundle bundle = Mockito.mock(Bundle.class);
        Mockito.when(intent.getExtras()).thenReturn(bundle);
        Mockito.when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(Mockito.mock(IBinder.class));
        mEsmAdapter.onReceive(Mockito.mock(Context.class), intent);
        Mockito.verify(intent, Mockito.times(1)).getExtras();
        Mockito.verify(bundle, Mockito.times(1)).getBinder(Const.ESM_SERVICE);
    }

    @Test
    public void testOnReceiveBundleIsNull() {
        Intent intent = Mockito.mock(Intent.class);
        Mockito.when(intent.getExtras()).thenReturn(null);
        mEsmAdapter.onReceive(Mockito.mock(Context.class), intent);
        Mockito.verify(intent, Mockito.times(1)).getExtras();
    }

    @Test
    public void testOnReceiveBinderIsNull() {
        Intent intent = Mockito.mock(Intent.class);
        Bundle bundle = Mockito.mock(Bundle.class);
        Mockito.when(intent.getExtras()).thenReturn(bundle);
        Mockito.when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(null);
        mEsmAdapter.onReceive(Mockito.mock(Context.class), intent);
        Mockito.verify(intent, Mockito.times(1)).getExtras();
        Mockito.verify(bundle, Mockito.times(1)).getBinder(Const.ESM_SERVICE);
    }
}
