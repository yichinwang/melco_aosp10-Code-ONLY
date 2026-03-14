/*
 * @file      FwRebootBroadcastReceiverTest.java
 * @brief     SiriusXM testing class file for FwRebootBroadcastReceiverTest.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.receiver;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmAudioManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmExtendedServiceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;

import net.bytebuddy.asm.Advice;

/**
 * @brief SiriusXM testing class file for FwRebootBroadcastReceiverTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmAudioManager.class,
        SiriusxmExtendedServiceManager.class, LogdogCyclic.class,
        LogUtility.class, ExternalInputKeyServiceManager.class})
@PowerMockListener(AnnotationEnabler.class)
public class FwRebootBroadcastReceiverTest {

    /**
     * Member variable for keeping the instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the instance of FwRebootBroadcastReceiver.
     */
    @Mock
    FwRebootBroadcastReceiver fwRebootBroadcastReceiver;

    /**
     * Member variable for keeping the instance of SiriusxmExtendedServiceManager.
     */
    @Mock
    private SiriusxmExtendedServiceManager mSiriusxmExtendedServiceManager;

    /**
     * Member variable for keeping the instance of AudioModeManager.
     */
    @Mock
    private SiriusxmAudioManager mAudioModeManager;

    @Mock
    private ExternalInputKeyServiceManager mExternalInputKeyServiceManager;

    /**
     * Member variable for keeping the instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;


    /**
     * @brief Method which initializes mocks.
     * @throws Exception Throws exception.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        PowerMockito.mockStatic(SiriusxmExtendedServiceManager.class);
        PowerMockito.mockStatic(ExternalInputKeyServiceManager.class);
        PowerMockito.whenNew(SiriusxmExtendedServiceManager.class)
                .withNoArguments()
                .thenReturn(mSiriusxmExtendedServiceManager);
        PowerMockito.when(SiriusxmExtendedServiceManager.getInstance())
                .thenReturn(mSiriusxmExtendedServiceManager);

        PowerMockito.mockStatic(SiriusxmAudioManager.class);
        PowerMockito.whenNew(SiriusxmAudioManager.class)
                .withNoArguments()
                .thenReturn(mAudioModeManager);
        PowerMockito.when(SiriusxmAudioManager.getSiriusxmAudioManagerInstance()).
                thenReturn(mAudioModeManager);
        PowerMockito.when(ExternalInputKeyServiceManager.getInstance()).
                thenReturn(mExternalInputKeyServiceManager);
        fwRebootBroadcastReceiver = new FwRebootBroadcastReceiver();
    }

    /**
     * Method to test OnReceive.
     * @throws RemoteException : Throws exception.
     */
    @Test
    public void testOnReceive() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        Bundle bundle = mock(Bundle.class);
        Intent intent = mock(Intent.class);
        when(intent.hasExtra(Const.ESM_SERVICE)).thenReturn(true);
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.ESM_SERVICE)).thenReturn(iBinder);
        bundle.putBinder(Const.ESM_SERVICE,iBinder);
        intent.putExtras(bundle);
        fwRebootBroadcastReceiver.onReceive(mContext, intent);
    }

    /**
     * Method to test OnReceive_vehicle_config_reader_service
     * @throws RemoteException : Throws exception.
     */
    @Test
    public void testOnReceive_vehicle_config_reader_service() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        Bundle bundle = mock(Bundle.class);
        Intent intent = mock(Intent.class);
        when(intent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(true);
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(iBinder);
        bundle.putBinder(Const.VEHICLE_CONFIG_READER_SERVICE,iBinder);
        intent.putExtras(bundle);
        fwRebootBroadcastReceiver.onReceive(mContext, intent);
    }

    /**
     * Method to test OnReceive_audio_mode_manager
     * @throws RemoteException : Throws exception.
     */
    @Test
    public void testOnReceive_audio_mode_manager() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        Bundle bundle = mock(Bundle.class);
        Intent intent = mock(Intent.class);
        when(intent.hasExtra(Const.AUDIO_MODE_SERVICE)).thenReturn(true);
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.AUDIO_MODE_SERVICE)).thenReturn(iBinder);
        bundle.putBinder(Const.AUDIO_MODE_SERVICE,iBinder);
        intent.putExtras(bundle);
        fwRebootBroadcastReceiver.onReceive(mContext, intent);
    }

    /**
     * Method to test OnReceive_external_input_key
     * @throws RemoteException : Throws exception.
     */
    @Test
    public void testOnReceive_external_input_key() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        Bundle bundle = mock(Bundle.class);
        Intent intent = mock(Intent.class);
        when(intent.hasExtra(Const.EXTERNAL_INPUT_KEY_SERVICE)).thenReturn(true);
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(Const.EXTERNAL_INPUT_KEY_SERVICE)).thenReturn(iBinder);
        bundle.putBinder(Const.EXTERNAL_INPUT_KEY_SERVICE,iBinder);
        intent.putExtras(bundle);
        fwRebootBroadcastReceiver.onReceive(mContext, intent);
    }
}

