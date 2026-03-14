/**
 * @file        MediaFileProviderTest.java
 * @brief       This file contains the implementation of MediaFileProviderTest class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Afzal T Salim
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * @brief Class contains the JUnit test cases for MediaIpcSrvManager class.
 * All the test cases for methods in the MediaIpcSrvManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})

public class MediaIpcSrvManagerTest {

    /**
     * instance of MediaIpcSrvManager
     */
    MediaIpcSrvManager mMediaIpcSrvManager;

    /**
     * Variable to store object of IpcManager.
     */
    IpcManager mIpcManager;

    /**
     * Member variable to hold the instance on IipcMangerServiceListener.
     */
    private IipcMangerServiceListener.Stub mIpcMangerServiceListener;

    /**
     * Member variable to hold the instance on IipcManagerTelematicRequestInterface.
     */
    @Mock
    IipcManagerTelematicRequestInterface mIipcManagerTelematicRequestInterface;

    /**
     * Member variable for storing context.
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the singleton instance of MediaConfigManager
     */
    @Mock
    private MediaConfigManager mMediaConfigManager;

    /**
     * Variable to store object of IMediaIpcServiceListener.
     */
    @Mock
    private MediaIpcSrvManager.IMediaIpcServiceListener mMediaIpcServiceListener;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMediaIpcSrvManager = MediaIpcSrvManager.getInstance();

        mIpcManager = Whitebox.getInternalState(mMediaIpcSrvManager, "mIpcManager");
        Whitebox.setInternalState(mMediaIpcSrvManager,
                "mIipcManagerTelematicRequestInterface", mIipcManagerTelematicRequestInterface);
        mIpcMangerServiceListener = Whitebox.getInternalState(mMediaIpcSrvManager,
                "mIpcMangerServiceListener");
        Whitebox.setInternalState(mMediaIpcSrvManager, "mContext", mContext);
        Whitebox.setInternalState(mMediaIpcSrvManager, "mMediaIpcServiceListener", mMediaIpcServiceListener);
        Whitebox.setInternalState(mMediaIpcSrvManager, "mMediaConfigManager", mMediaConfigManager);
    }

    /**
     * @brief Method to test init.
     */
    @Test
    public void test_init() throws RemoteException {
        Context context = mock(Context.class);
        IBinder iBinder = mock(IBinder.class);
        MediaIpcSrvManager.IMediaIpcServiceListener mediaIpcServiceListener
                = mock(MediaIpcSrvManager.IMediaIpcServiceListener.class);
        mMediaIpcSrvManager.init(context, mediaIpcServiceListener);
    }

    /**
     * @brief Method to test mIpcMangerServiceListener methods.
     */
    @Test
    public void test_notifyStatus() throws RemoteException {
        mIpcMangerServiceListener.notifyStatus(anyInt(), anyInt());
        TelematicSettingRequest telematicSettingRequest = mock(TelematicSettingRequest.class);
        mIpcMangerServiceListener.notifyAllStatus(telematicSettingRequest);
        when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(false);
        mIpcMangerServiceListener.notifyStatusWithRequestRes(IpcManagerConstants.Kind.AUDIO_REPETITION
                , Constants.IpcAudioRepetition.OFF, IpcManagerConstants.IpcRequestResult.SUCCESS);
    }

    /**
     * @brief Method to test onServiceConnected and onServiceDisconnected.
     */
    @Test
    public void test_onServiceConnected_onServiceDisconnected() throws RemoteException {
        ServiceConnection serviceConnection
                = Whitebox.getInternalState(mMediaIpcSrvManager, "mServiceConnection");
        IBinder iBinder = mock(IBinder.class);
        ComponentName name = mock(ComponentName.class);
        Iipcmanagerserviceinterface iipcmanagerserviceinterface = mock(Iipcmanagerserviceinterface.class);
        when(Iipcmanagerserviceinterface.Stub.asInterface(iBinder)).thenReturn(iipcmanagerserviceinterface);
        when(iipcmanagerserviceinterface.getBinderForTelematicRequest()).thenReturn(mIipcManagerTelematicRequestInterface);
        serviceConnection.onServiceConnected(name, iBinder);
        doThrow(RemoteException.class).when(mIipcManagerTelematicRequestInterface).subscribe(mIpcMangerServiceListener);
        serviceConnection.onServiceConnected(name, iBinder);
        serviceConnection.onServiceDisconnected(name);
        doThrow(RemoteException.class).when(mIipcManagerTelematicRequestInterface).unsubscribe(mIpcMangerServiceListener);
        serviceConnection.onServiceDisconnected(name);
    }

    /**
     * @brief Method to test notifyAudioStatus.
     */
    @Test
    public void test_notifyAudioStatus() throws RemoteException {
        String artistName = "AbaAba";
        String albumName = "new";
        String trackName = "dancing";
        VehicleConfig vehicleConfig = PowerMockito.mock(VehicleConfig.class);
        when(mMediaConfigManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(mMediaConfigManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(mMediaConfigManager.validateVehicleModel(Constants.getGen3BaseModels()))
                .thenReturn(true);
        when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels()))
                .thenReturn(false);
        when(mMediaConfigManager.getVehicleConfiguration().getModelYear())
                .thenReturn(24);
        when(mMediaConfigManager.getVehicleConfig().getAudioRepetition())
                .thenReturn(Constants.AudioRepetition.PRESENT);
        Whitebox.setInternalState(mMediaIpcSrvManager, "mIpcManager", IpcManager.getInstance());
        mMediaIpcSrvManager.notifyAudioStatus(IpcManagerConstants.MediaInfoCode.SEEKING,
                "", artistName, trackName);

        when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels()))
                .thenReturn(true);
        when(mMediaConfigManager.getVehicleConfiguration().getModelYear())
                .thenReturn(28);
        Whitebox.setInternalState(mMediaIpcSrvManager,
                "mVehicleSetupAudioRepetition", Constants.IpcAudioRepetition.ON);
        mMediaIpcSrvManager.notifyAudioStatus(IpcManagerConstants.MediaInfoCode.SEEKING,
                "", artistName, trackName);
        when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels()))
                .thenReturn(false);
        mMediaIpcSrvManager.notifyAudioStatus(IpcManagerConstants.MediaInfoCode.SEEKING,
                "", artistName, trackName);

        Whitebox.setInternalState(mMediaIpcSrvManager, "mIpcManager", (Object) null);
        mMediaIpcSrvManager.notifyAudioStatus(IpcManagerConstants.MediaInfoCode.SEEKING,
                "", artistName, trackName);

        when(mMediaConfigManager.getVehicleConfig().getAudioRepetition())
                .thenReturn(Constants.AudioRepetition.ABSENT);
        mMediaIpcSrvManager.notifyAudioStatus(IpcManagerConstants.MediaInfoCode.SEEKING,
                "", artistName, trackName);
        Whitebox.setInternalState(mMediaIpcSrvManager, "mVehicleSetupAudioRepetition", Constants.IpcAudioRepetition.OFF);
        mMediaIpcSrvManager.notifyAudioStatus(IpcManagerConstants.MediaInfoCode.SEEKING,
                "", artistName, trackName);
    }

    /**
     * Method to test notifyAudioStatus1.
     */
    @Test
    public void test_notifyAudioStatus1() {
        VehicleConfig vehicleConfig = PowerMockito.mock(VehicleConfig.class);
        Whitebox.setInternalState(mMediaIpcSrvManager, "mMediaConfigManager", mMediaConfigManager);
        when(mMediaConfigManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(mMediaConfigManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(mMediaConfigManager.getVehicleConfig().getAudioRepetition())
                .thenReturn(Constants.AudioRepetition.PRESENT);
        int infoCode = 1;
        String trackName = "trackName";
        Whitebox.setInternalState(mMediaIpcSrvManager, "mIpcManager", (Object) null);
        when(mMediaConfigManager.validateVehicleModel(Constants.getGen3BaseModels()))
                .thenReturn(false);
        when(mMediaConfigManager.validateVehicleModel(Constants.getGen2BaseModels()))
                .thenReturn(false);
        mMediaIpcSrvManager.notifyAudioStatus(infoCode, "");
        Whitebox.setInternalState(mMediaIpcSrvManager, "mIpcManager", IpcManager.getInstance());
        when(mMediaConfigManager.validateVehicleModel(Constants.getGen3BaseModels()))
                .thenReturn(true);
        when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels()))
                .thenReturn(false);
        when(mMediaConfigManager.getVehicleConfiguration().getModelYear())
                .thenReturn(24);
        when(mMediaConfigManager.getVehicleConfig().getAudioRepetition())
                .thenReturn(Constants.AudioRepetition.PRESENT);
        mMediaIpcSrvManager.notifyAudioStatus(infoCode, trackName);
        when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels()))
                .thenReturn(true);
        when(mMediaConfigManager.getVehicleConfiguration().getModelYear())
                .thenReturn(28);
        Whitebox.setInternalState(mMediaIpcSrvManager,
                "mVehicleSetupAudioRepetition", Constants.IpcAudioRepetition.ON);
        mMediaIpcSrvManager.notifyAudioStatus(infoCode, trackName);
        when(mMediaConfigManager.validateVehicleModel(Constants.getGen3BaseModels()))
                .thenReturn(false);
        when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels()))
                .thenReturn(true);
        when(mMediaConfigManager.getVehicleConfiguration().getModelYear())
                .thenReturn(28);
        when(mMediaConfigManager.getVehicleConfig().getAudioRepetition())
                .thenReturn(Constants.AudioRepetition.ABSENT);
        Whitebox.setInternalState(mMediaIpcSrvManager,
                "mVehicleSetupAudioRepetition", Constants.IpcAudioRepetition.ON);
        mMediaIpcSrvManager.notifyAudioStatus(infoCode, trackName);
        Whitebox.setInternalState(mMediaIpcSrvManager, "mMediaConfigManager", (Object) null);
        mMediaIpcSrvManager.notifyAudioStatus(infoCode, trackName);
    }

    /**
     * Method to test notifyAudioStatus3.
     */
    @Test
    public void test_notifyAudioStatus3() {
        VehicleConfig vehicleConfig = PowerMockito.mock(VehicleConfig.class);
        Whitebox.setInternalState(mMediaIpcSrvManager, "mMediaConfigManager", mMediaConfigManager);
        when(mMediaConfigManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(mMediaConfigManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(mMediaConfigManager.getVehicleConfig().getAudioRepetition())
                .thenReturn(Constants.AudioRepetition.PRESENT);
        int infoCode = IpcManagerConstants.MediaInfoCode.AUX;
        Whitebox.setInternalState(mMediaIpcSrvManager, "mIpcManager", IpcManager.getInstance());
        when(mMediaConfigManager.validateVehicleModel(Constants.getGen3BaseModels()))
                .thenReturn(false);
        when(mMediaConfigManager.validateVehicleModel(Constants.getGen2BaseModels()))
                .thenReturn(false);
        mMediaIpcSrvManager.notifyAudioStatus(infoCode);

        when(mMediaConfigManager.validateVehicleModel(Constants.getGen3BaseModels()))
                .thenReturn(false);
        when(mMediaConfigManager.validateVehicleModel(Constants.getGen5BaseModels()))
                .thenReturn(false);
        when(mMediaConfigManager.getVehicleConfiguration().getModelYear())
                .thenReturn(22);
        when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels()))
                .thenReturn(true);
        Whitebox.setInternalState(mMediaIpcSrvManager,
                "mVehicleSetupAudioRepetition", Constants.IpcAudioRepetition.ON);
        mMediaIpcSrvManager.notifyAudioStatus(infoCode);
        Whitebox.setInternalState(mMediaIpcSrvManager,
                "mVehicleSetupAudioRepetition", Constants.IpcAudioRepetition.OFF);
        mMediaIpcSrvManager.notifyAudioStatus(infoCode);
        Whitebox.setInternalState(mMediaIpcSrvManager, "mIpcManager", (Object) null);
        mMediaIpcSrvManager.notifyAudioStatus(infoCode);
        when(mMediaConfigManager.getVehicleConfig().getAudioRepetition())
                .thenReturn(Constants.AudioRepetition.PRESENT);
        when(mMediaConfigManager.validateVehicleModel(Constants.getGen3BaseModels()))
                .thenReturn(false);
        mMediaIpcSrvManager.notifyAudioStatus(infoCode);
        when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(true);
        Whitebox.setInternalState(mMediaIpcSrvManager, "mSeekStatus", Constants.SeekStatus.SEEK_START);
        mMediaIpcSrvManager.notifyAudioStatus(infoCode);
        Whitebox.setInternalState(mMediaIpcSrvManager, "mMediaConfigManager", (Object) null);
        mMediaIpcSrvManager.notifyAudioStatus(infoCode);
    }

    /**
     * Method to test notifyCurrentTimeMetaData.
     */
    @Test
    public void test_notifyCurrentTimeMetaData() {
        VehicleConfig vehicleConfig = PowerMockito.mock(VehicleConfig.class);
        Whitebox.setInternalState(mMediaIpcSrvManager, "mMediaConfigManager", mMediaConfigManager);
        when(mMediaConfigManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(mMediaConfigManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(true);
        Whitebox.setInternalState(mMediaIpcSrvManager, "mVehicleSetupAudioRepetition", Constants.IpcAudioRepetition.ON);
        Whitebox.setInternalState(mMediaIpcSrvManager, "mIpcManager", IpcManager.getInstance());
        when(mMediaConfigManager.getVehicleConfig().getAudioRepetition())
                .thenReturn(Constants.AudioRepetition.PRESENT);
        mMediaIpcSrvManager.notifyCurrentTimeMetaData(1, 1);
    }

    /**
     * @brief Test method to test setSeekStatus stop
     */
    @Test
    public void test_setSeekStatus_start() throws Exception {
        mMediaIpcSrvManager.setSeekStatus(0);
    }
}