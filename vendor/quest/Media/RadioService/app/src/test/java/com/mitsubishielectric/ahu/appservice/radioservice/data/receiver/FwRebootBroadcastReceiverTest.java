
/**
 * @file       FwRebootBroadcastReceiverTest.java
 * @brief      This class contains the Junit test case for IpcRadioServiceManagerTest.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sreekanth R
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data.receiver;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.radioservice.data.DriverDistractionManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioExtendedServiceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * @brief Junit Test class for RadioBandManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, RadioExtendedServiceManager.class,
        ExternalInputKeyServiceManager.class,
        RadioAudioManager.class,
        DriverDistractionManager.class,
        Bundle.class})
@PowerMockListener(AnnotationEnabler.class)
public class FwRebootBroadcastReceiverTest {

    /**
     * Member variable for keeping the instance of mLogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of RadioBandManager
     */
    private FwRebootBroadcastReceiver mFwRebootBroadcastReceiver;

    /**
     * Mock variable to store the object of Context
     **/
    @Mock
    private Context mContext;

    /**
     * Mock variable to store the object of Intent
     **/
    @Mock
    private Intent mIntent;

    /**
     * Mock variable to store the object of Context
     **/
    @Mock
    private Bundle mBundle;

    /**
     * Mock variable to store the object of mBinder
     **/
    @Mock
    private IBinder mBinder;

    /**
     * Mock variable to store the object of mRadioExtendedServiceManager
     **/
    private RadioExtendedServiceManager mRadioExtendedServiceManager;

    @Mock
    private RadioAudioManager  mRadioAudioManager;

    @Mock
    private DriverDistractionManager  mDriverDistractionManager;

    private ExternalInputKeyServiceManager mExternalInputKeyServiceManager;


    @Before
    public void setUp() throws Exception {
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        mRadioExtendedServiceManager = Mockito.mock(RadioExtendedServiceManager.class);
        PowerMockito.mockStatic(RadioExtendedServiceManager.class);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(RadioAudioManager.class);
        when(RadioAudioManager.getRadioAudioManagerInstance()).thenReturn(mRadioAudioManager);
        PowerMockito.mockStatic(DriverDistractionManager.class);
        when(DriverDistractionManager.getInstance()).thenReturn(mDriverDistractionManager);
        PowerMockito.mockStatic(ExternalInputKeyServiceManager.class);
        mExternalInputKeyServiceManager = Mockito.mock(ExternalInputKeyServiceManager.class);
        when(ExternalInputKeyServiceManager.getInstance()).thenReturn(mExternalInputKeyServiceManager);
        mFwRebootBroadcastReceiver = new FwRebootBroadcastReceiver();
    }

    /**
     * @brief Method to test onReceive.
     */
    @Test
    public void test_onReceive() throws Exception {
        when(mIntent.hasExtra(Const.ESM_SERVICE)).thenReturn(true);
        when(mIntent.getExtras()).thenReturn(mBundle);
        when(mBundle.getBinder(anyString())).thenReturn(mBinder);
        when(RadioExtendedServiceManager.getInstance()).thenReturn(mRadioExtendedServiceManager);
        mFwRebootBroadcastReceiver.onReceive(mContext,mIntent);
    }

    /**
     * @brief Method to test onReceive.
     */
    @Test
    public void test_onReceive_vconfig() throws Exception {
        when(mIntent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(true);
        when(mIntent.getExtras()).thenReturn(mBundle);
        when(mBundle.getBinder(anyString())).thenReturn(mBinder);
        when(RadioExtendedServiceManager.getInstance()).thenReturn(mRadioExtendedServiceManager);
        mFwRebootBroadcastReceiver.onReceive(mContext,mIntent);
    }

    /**
     * @brief Method to test onReceive.
     */
    @Test
    public void test_onReceive_ams() throws Exception {
        when(mIntent.hasExtra(Const.AUDIO_MODE_SERVICE)).thenReturn(true);
        when(mIntent.getExtras()).thenReturn(mBundle);
        when(mBundle.getBinder(anyString())).thenReturn(mBinder);
        PowerMockito.mockStatic(RadioAudioManager.class);
        RadioAudioManager radioAudioManager = Mockito.mock(RadioAudioManager.class);
        when(RadioAudioManager.getRadioAudioManagerInstance()).thenReturn(radioAudioManager);
        mFwRebootBroadcastReceiver.onReceive(mContext,mIntent);
    }

    /**
     * @brief Method to test onReceive.
     */
    @Test
    public void test_onReceive_eik() throws Exception {
        when(mIntent.hasExtra(Const.EXTERNAL_INPUT_KEY_SERVICE)).thenReturn(true);
        when(mIntent.getExtras()).thenReturn(mBundle);
        when(mBundle.getBinder(anyString())).thenReturn(mBinder);
        mFwRebootBroadcastReceiver.onReceive(mContext,mIntent);
    }

    /**
     * @brief Method to test onReceive.
     */
    @Test
    public void test_onReceive_cpu_com() throws Exception {
        when(mIntent.hasExtra(Const.CPU_COM_SERVICE)).thenReturn(true);
        when(mIntent.getExtras()).thenReturn(mBundle);
        when(mBundle.getBinder(anyString())).thenReturn(mBinder);
        mFwRebootBroadcastReceiver.onReceive(mContext,mIntent);
    }

    /**
     * @brief Method to test onReceive.
     */
    @Test
    public void test_onReceive_dd() throws Exception {
        when(mIntent.hasExtra(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)).thenReturn(true);
        when(mIntent.getExtras()).thenReturn(mBundle);
        when(mBundle.getBinder(anyString())).thenReturn(mBinder);
        PowerMockito.mockStatic(DriverDistractionManager.class);
        DriverDistractionManager driverDistractionManager
                = Mockito.mock(DriverDistractionManager.class);
        when(DriverDistractionManager.getInstance()).thenReturn(driverDistractionManager);
        mFwRebootBroadcastReceiver.onReceive(mContext,mIntent);
    }
}