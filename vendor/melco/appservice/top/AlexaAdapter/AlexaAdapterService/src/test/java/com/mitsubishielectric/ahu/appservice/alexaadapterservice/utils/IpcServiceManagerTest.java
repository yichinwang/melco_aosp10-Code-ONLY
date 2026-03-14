/**
 * @file        IpcServiceManagerTest.java
 * Class used to handle IPC manager service tests.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */
package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * Class used to handle IPC manager service tests.
 */

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class, IpcServiceManager.class,
        IpcManager.class, VehicleConfigManager.class})
public class IpcServiceManagerTest {

    /**
     * Variable to store tho object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to store tho object of AlexaAdapterLog.
     */
    @Mock
    private AlexaAdapterLog mLogUtility;

    /**
     * Variable to store tho object of AlexaVehicleConfigManager.
     */
    private AlexaVehicleConfigManager mAlexaVehicleConfigManager;

    /**
     * Variable to store tho object of IpcServiceListener.
     */
    @Mock
    private IpcServiceManager.IpcServiceListener mIpcServiceListener;

    /**
     * Variable to store tho object of IipcManagerTelematicRequestInterface.
     */
    @Mock
    private IipcManagerTelematicRequestInterface mIipcManagerTelematicRequestInterface;

    /**
     * Variable to store tho object of ServiceConnection.
     */
    private ServiceConnection mServiceConnection;

    /**
     * Variable to store tho object of ServiceConnection.
     */
    @Mock
    private VehicleConfigManager mVehicleConfigManager;

    /**
     * Variable to store tho object of IipcMangerServiceListener.
     */
    private IipcMangerServiceListener.Stub mIpcMangerServiceListener;

    /**
     * Variable to store tho object of IpcServiceManager.
     */
    private IpcServiceManager mIpcServiceManager;

    /**
     * Variable to store the object of IpcManager.
     */
    @Mock
    private IpcManager mIpcManager;

    /**
     * Method execute before the ipc service startup.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(IpcManager.class);
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        MockitoAnnotations.openMocks(this);
        Whitebox.setInternalState(AlexaAdapterLog.class, "sAlexaLogUtils",
                mLogUtility);
        mIpcServiceManager = IpcServiceManager.getInstance();
        Whitebox.setInternalState(mIpcServiceManager, "mLogUtility",
                mLogUtility);
        mAlexaVehicleConfigManager = AlexaVehicleConfigManager.getInstance();
        Whitebox.setInternalState(AlexaVehicleConfigManager.class, "sAlexaVehicleConfigManager",
                mAlexaVehicleConfigManager);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mLogUtility",
                mLogUtility);
        Whitebox.setInternalState(mIpcServiceManager, "mIpcManager",
                mIpcManager);
        Whitebox.setInternalState(mIpcServiceManager, "mIpcServiceListener",
                mIpcServiceListener);
        Whitebox.setInternalState(mIpcServiceManager, "mAlexaConfigManager",
                mAlexaVehicleConfigManager);
        mIpcMangerServiceListener = Whitebox.getInternalState(mIpcServiceManager, "mIpcMangerServiceListener");
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfigManager",
                mVehicleConfigManager);
        mServiceConnection = Whitebox.getInternalState(mIpcServiceManager, "mServiceConnection");
    }

    /**
     * Method to test getInstance.
     */
    @Test
    public void test_getInstance() {
        IpcServiceManager result = IpcServiceManager.getInstance();
        Assert.assertEquals(mIpcServiceManager, result);
    }

    /**
     * Method to test init.
     */
    @Test
    public void test_init() {
        mIpcServiceManager.init(mContext, mIpcServiceListener);
        verify(mIpcServiceListener).notifyServiceConnected();
    }

    /**
     * Method to test init ipcManagerBind.
     */
    @Test
    public void test_init_ipcManagerBind() {
        Whitebox.setInternalState(mIpcServiceManager, "mIpcManager",
                (Object) null);
        mIpcServiceManager.init(mContext, mIpcServiceListener);
        verify(mContext).bindService(any(), any(), anyInt());
    }

    /**
     * Method to test notifyAudioStatus1.
     */
    @Test
    public void test_notifyAudioStatus1() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        AlexaVehicleConfigManager configManager = mock(AlexaVehicleConfigManager.class);
        Whitebox.setInternalState(mIpcServiceManager, "mAlexaConfigManager", configManager);
        when(configManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(configManager.validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(true);
        when(configManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(Constants.MODEL_YEAR_23);
        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verify(mIpcManager).notifyAudioStatus(infoCode, sourceName, artistName, trackName);
    }

    /**
     * Method to test notifyAudioStatus1 for vehicleModel = 24.
     */
    @Test
    public void test_not_notifyAudioStatus2() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        AlexaVehicleConfigManager configManager = mock(AlexaVehicleConfigManager.class);
        Whitebox.setInternalState(mIpcServiceManager, "mAlexaConfigManager", configManager);
        when(configManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(configManager.validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(true);
        when(configManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(24);
        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verify(mIpcManager,never()).notifyAudioStatus(infoCode, sourceName, artistName, trackName);
    }

    /**
     * Method to test notifyAudioStatus1 for vehicleModel = 22.
     */
    @Test
    public void test_not_notifyAudioStatus3() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        AlexaVehicleConfigManager configManager = mock(AlexaVehicleConfigManager.class);
        Whitebox.setInternalState(mIpcServiceManager, "mAlexaConfigManager", configManager);
        when(configManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(configManager.validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(true);
        when(configManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(22);
        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verify(mIpcManager,never()).notifyAudioStatus(infoCode, sourceName, artistName, trackName);
    }

    /**
     * Method to test notifyAudioStatus1 for vehicleModel = 23 and isGen4Model = false.
     */
    @Test
    public void test_not_notifyAudioStatus4() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        AlexaVehicleConfigManager configManager = mock(AlexaVehicleConfigManager.class);
        Whitebox.setInternalState(mIpcServiceManager, "mAlexaConfigManager", configManager);
        when(configManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(configManager.validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(false);
        when(configManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(Constants.MODEL_YEAR_23);
        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verify(mIpcManager,never()).notifyAudioStatus(infoCode, sourceName, artistName, trackName);
    }

    /**
     * Method to test notifyAudioStatus1 for vehicleModel = 24 and isGen4Model = false.
     */
    @Test
    public void test_not_notifyAudioStatus5() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        AlexaVehicleConfigManager configManager = mock(AlexaVehicleConfigManager.class);
        Whitebox.setInternalState(mIpcServiceManager, "mAlexaConfigManager", configManager);
        when(configManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(configManager.validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(false);
        when(configManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(24);
        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verify(mIpcManager,never()).notifyAudioStatus(infoCode, sourceName, artistName, trackName);
    }

    /**
     * Method to test notifyAudioStatus1 for vehicleModel = 22 and isGen4Model = false.
     */
    @Test
    public void test_not_notifyAudioStatus6() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        AlexaVehicleConfigManager configManager = mock(AlexaVehicleConfigManager.class);
        Whitebox.setInternalState(mIpcServiceManager, "mAlexaConfigManager", configManager);
        when(configManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(configManager.validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(false);
        when(configManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(22);
        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verify(mIpcManager,never()).notifyAudioStatus(infoCode, sourceName, artistName, trackName);
    }


    /**
     * Method to test gen5_notifyAudioStatus1 calling.
     */
    @Test
    public void test_gen5_notifyAudioStatus1() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        AlexaVehicleConfigManager configManager = mock(AlexaVehicleConfigManager.class);
        Whitebox.setInternalState(mIpcServiceManager, "mAlexaConfigManager", configManager);
        Whitebox.setInternalState(mIpcServiceManager, "mVehicleSetupAudioRepetition",
                Constants.AudioRepetition.PRESENT);
        when(configManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(configManager.validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(true);
        when(configManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(Constants.MODEL_YEAR_25);
        when(vehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.DT);
        when(vehicleConfig.getAudioRepetition())
                .thenReturn(Constants.AudioRepetition.PRESENT);
        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verify(mIpcManager).notifyAudioStatus(infoCode, sourceName, artistName, trackName);
    }

    /**
     * Method to test gen5_notifyAudioStatus1 not calling for vehicleModel = HDCC.
     */
    @Test
    public void test_gen5_not_notifyAudioStatus2() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        AlexaVehicleConfigManager configManager = mock(AlexaVehicleConfigManager.class);
        Whitebox.setInternalState(mIpcServiceManager, "mAlexaConfigManager", configManager);
        Whitebox.setInternalState(mIpcServiceManager, "mVehicleSetupAudioRepetition",
                Constants.AudioRepetition.PRESENT);
        when(configManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(configManager.validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(true);
        when(configManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(Constants.MODEL_YEAR_25);
        when(vehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.HDCC);
        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verify(mIpcManager,never()).notifyAudioStatus(infoCode, sourceName, artistName, trackName);
    }

    /**
     * Method to test gen5_notifyAudioStatus1 not calling for vehicleModel = RU.
     */
    @Test
    public void test_gen5_not_notifyAudioStatus3() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        AlexaVehicleConfigManager configManager = mock(AlexaVehicleConfigManager.class);
        Whitebox.setInternalState(mIpcServiceManager, "mAlexaConfigManager", configManager);
        Whitebox.setInternalState(mIpcServiceManager, "mVehicleSetupAudioRepetition",
                Constants.AudioRepetition.PRESENT);
        when(configManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(configManager.validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(true);
        when(configManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(Constants.MODEL_YEAR_25);
        when(vehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.RU);
        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verify(mIpcManager,never()).notifyAudioStatus(infoCode, sourceName, artistName, trackName);
    }

    /**
     * Method to test gen5_notifyAudioStatus1 not calling for vehicleModel = DT,AudioRepetition.ABSENT.
     */
    @Test
    public void test_gen5_not_notifyAudioStatus4() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        AlexaVehicleConfigManager configManager = mock(AlexaVehicleConfigManager.class);
        Whitebox.setInternalState(mIpcServiceManager, "mAlexaConfigManager", configManager);
        Whitebox.setInternalState(mIpcServiceManager, "mVehicleSetupAudioRepetition",
                Constants.AudioRepetition.ABSENT);
        when(configManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(configManager.validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(true);
        when(configManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(Constants.MODEL_YEAR_25);
        when(vehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.DT);
        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verify(mIpcManager,never()).notifyAudioStatus(infoCode, sourceName, artistName, trackName);
    }

    /**
     * Method to test gen5_notifyAudioStatus1 not calling for vehicleModel = HDCC,AudioRepetition.ABSENT.
     */
    @Test
    public void test_gen5_not_notifyAudioStatus5() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        AlexaVehicleConfigManager configManager = mock(AlexaVehicleConfigManager.class);
        Whitebox.setInternalState(mIpcServiceManager, "mAlexaConfigManager", configManager);
        Whitebox.setInternalState(mIpcServiceManager, "mVehicleSetupAudioRepetition",
                Constants.AudioRepetition.ABSENT);
        when(configManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(configManager.validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(true);
        when(configManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(Constants.MODEL_YEAR_25);
        when(vehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.HDCC);
        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verify(mIpcManager,never()).notifyAudioStatus(infoCode, sourceName, artistName, trackName);
    }

    /**
     * Method to test gen5_notifyAudioStatus1 not calling for vehicleModel = RU,AudioRepetition.ABSENT.
     */
    @Test
    public void test_gen5_not_notifyAudioStatus6() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        AlexaVehicleConfigManager configManager = mock(AlexaVehicleConfigManager.class);
        Whitebox.setInternalState(mIpcServiceManager, "mAlexaConfigManager", configManager);
        Whitebox.setInternalState(mIpcServiceManager, "mVehicleSetupAudioRepetition",
                Constants.AudioRepetition.ABSENT);
        when(configManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(configManager.validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(true);
        when(configManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(Constants.MODEL_YEAR_25);
        when(vehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.RU);
        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verify(mIpcManager,never()).notifyAudioStatus(infoCode, sourceName, artistName, trackName);
    }

    /**
     * Method to test gen5_notifyAudioStatus1 not calling for vehicleModel = DT,AudioRepetition.PRESENT,modelYear = 22.
     */
    @Test
    public void test_gen5_not_notifyAudioStatus7() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        AlexaVehicleConfigManager configManager = mock(AlexaVehicleConfigManager.class);
        Whitebox.setInternalState(mIpcServiceManager, "mAlexaConfigManager", configManager);
        Whitebox.setInternalState(mIpcServiceManager, "mVehicleSetupAudioRepetition",
                Constants.AudioRepetition.PRESENT);
        when(configManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(configManager.validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(true);
        when(configManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(22);
        when(vehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.DT);
        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verify(mIpcManager,never()).notifyAudioStatus(infoCode, sourceName, artistName, trackName);
    }

    /**
     * Method to test gen5_notifyAudioStatus1 not calling for vehicleModel = RU,AudioRepetition.PRESENT,modelYear = 22.
     */
    @Test
    public void test_gen5_not_notifyAudioStatus8() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        AlexaVehicleConfigManager configManager = mock(AlexaVehicleConfigManager.class);
        Whitebox.setInternalState(mIpcServiceManager, "mAlexaConfigManager", configManager);
        Whitebox.setInternalState(mIpcServiceManager, "mVehicleSetupAudioRepetition",
                Constants.AudioRepetition.PRESENT);
        when(configManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(configManager.validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(true);
        when(configManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(22);
        when(vehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.RU);
        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verify(mIpcManager,never()).notifyAudioStatus(infoCode, sourceName, artistName, trackName);
    }

    /**
     * Method to test gen5_notifyAudioStatus1 not calling for vehicleModel = HDCC,AudioRepetition.PRESENT,modelYear = 22.
     */
    @Test
    public void test_gen5_not_notifyAudioStatus9() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        AlexaVehicleConfigManager configManager = mock(AlexaVehicleConfigManager.class);
        Whitebox.setInternalState(mIpcServiceManager, "mAlexaConfigManager", configManager);
        Whitebox.setInternalState(mIpcServiceManager, "mVehicleSetupAudioRepetition",
                Constants.AudioRepetition.PRESENT);
        when(configManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(configManager.validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(true);
        when(configManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(22);
        when(vehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.HDCC);
        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verify(mIpcManager,never()).notifyAudioStatus(infoCode, sourceName, artistName, trackName);
    }

    /**
     * Method to test gen5_notifyAudioStatus1 not calling for vehicleModel = DT,AudioRepetition.PRESENT,modelYear = 26.
     */
    @Test
    public void test_gen5_not_notifyAudioStatus10() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        AlexaVehicleConfigManager configManager = mock(AlexaVehicleConfigManager.class);
        Whitebox.setInternalState(mIpcServiceManager, "mAlexaConfigManager", configManager);
        Whitebox.setInternalState(mIpcServiceManager, "mVehicleSetupAudioRepetition",
                Constants.AudioRepetition.PRESENT);
        when(configManager.getVehicleConfig()).thenReturn(vehicleConfig);
        when(configManager.validateVehicleModel(Constants.getGen4BaseModels()))
                .thenReturn(true);
        when(configManager.getVehicleConfiguration())
                .thenReturn(vehicleConfig);
        when(vehicleConfig.getModelYear()).thenReturn(26);
        when(vehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.DT);
        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verify(mIpcManager,never()).notifyAudioStatus(infoCode, sourceName, artistName, trackName);
    }

    /**
     * Method to test notifyAudioStatus1.
     */
    @Test
    public void test_notifyAudioStatus1_alexaConfigManagerNull() {
        Whitebox.setInternalState(mIpcServiceManager, "mAlexaConfigManager",
                (Object) null);
        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verify(mIpcManager, never()).notifyAudioStatus(infoCode, sourceName, artistName, trackName);
    }
    /**
     * Method to test notifyAudioStatus ipcAudioRepetitionToroModel.
     */
    @Test
    public void test_notifyAudioStatus_ipcAudioRepetitionToroModel() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        when(vehicleConfig.getVehicleModel())
                .thenReturn(Constants.VehicleModelString.TORO);
        Whitebox.setInternalState(mIpcServiceManager, "mVehicleSetupAudioRepetition",
                Constants.IpcAudioRepetition.ON);
        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verifyNoMoreInteractions(mIpcManager);
    }
    /**
     * Method to test notifyAudioStatusnull.
     */
    @Test
    public void test_notifyAudioStatusNull() {
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfigManager", (Object) null);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig", (Object) null);

        int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
        String sourceName = "sourceName";
        String artistName = "artistName";
        String trackName = "trackName";
        mIpcServiceManager.notifyAudioStatus(sourceName, artistName, trackName);
        verify(mIpcManager, never()).notifyAudioStatus(infoCode, sourceName, artistName, trackName);
    }
    /**
     * Method to test serviceConnection.
     */
    @Test
    public void test_serviceConnection() throws RemoteException {
        ComponentName componentName = mock(ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        Iipcmanagerserviceinterface iipcmanagerserviceinterface = mock(Iipcmanagerserviceinterface.class);
        when(Iipcmanagerserviceinterface.Stub
                .asInterface(iBinder)).thenReturn(iipcmanagerserviceinterface);
        when(iipcmanagerserviceinterface.getBinderForTelematicRequest())
                .thenReturn(mIipcManagerTelematicRequestInterface);
        mServiceConnection.onServiceConnected(componentName, iBinder);
        verify(mIpcServiceListener).notifyServiceConnected();
    }

    /**
     * Method to test serviceConnection_null.
     */
    @Test
    public void test_serviceConnection_null() throws RemoteException {
        ComponentName componentName = mock(ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        Iipcmanagerserviceinterface iipcmanagerserviceinterface = mock(Iipcmanagerserviceinterface.class);
        when(Iipcmanagerserviceinterface.Stub
                .asInterface(iBinder)).thenReturn(iipcmanagerserviceinterface);
        when(iipcmanagerserviceinterface.getBinderForTelematicRequest())
                .thenReturn(null);
        mServiceConnection.onServiceConnected(componentName, iBinder);
        verify(mIpcServiceListener).notifyServiceConnected();
    }

    /**
     * Method to test serviceDisconnection.
     */
    @Test
    public void test_serviceDisconnection() throws RemoteException {
        ComponentName componentName = mock(ComponentName.class);
        Whitebox.setInternalState(mIpcServiceManager, "mIipcManagerTelematicRequestInterface",
                mIipcManagerTelematicRequestInterface);
        Whitebox.setInternalState(mIpcServiceManager, "mContext", mContext);
        mServiceConnection.onServiceDisconnected(componentName);
        verify(mIipcManagerTelematicRequestInterface).unsubscribe(any());
    }

    /**
     * Method to test ipcMangerServiceListener_notifyStatus.
     */
    @Test
    public void test_ipcMangerServiceListener_notifyStatus() throws RemoteException {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        when(vehicleConfig.getVehicleModel())
                .thenReturn(Constants.VehicleModelString.BEV);
        Whitebox.setInternalState(mIpcServiceManager, "mVehicleSetupAudioRepetition",
                Constants.IpcAudioRepetition.ON);
        mIpcMangerServiceListener.notifyStatus(IpcManagerConstants.Kind.AUDIO_REPETITION,
                Constants.IpcAudioRepetition.OFF);
        verifyNoMoreInteractions(mIpcManager);
    }

    /**
     * Method to test ipcMangerServiceListener_notifyStatus_repeatOff.
     */
    @Test
    public void test_ipcMangerServiceListener_notifyStatus_repeatOff() throws RemoteException {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        when(vehicleConfig.getVehicleModel())
                .thenReturn(Constants.VehicleModelString.HDCC);
        Whitebox.setInternalState(mIpcServiceManager, "mVehicleSetupAudioRepetition",
                Constants.IpcAudioRepetition.ON);
        mIpcMangerServiceListener.notifyStatus(IpcManagerConstants.Kind.AUDIO_REPETITION,
                Constants.IpcAudioRepetition.ON);
        verify(mIpcManager, never()).notifyAudioStatus(
                IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                null, null, null);
    }

    /**
     * Method to test ipcMangerServiceListener_notifyAllStatus.
     */
    @Test
    public void test_ipcMangerServiceListener_notifyAllStatus() throws RemoteException {
        TelematicSettingRequest settingRequest = mock(TelematicSettingRequest.class);
        mIpcMangerServiceListener.notifyAllStatus(settingRequest);
        verifyNoMoreInteractions(mIpcManager);
    }

    /**
     * Method to test ipcMangerServiceListener_notifyStatusWithRequestRes.
     */
    @Test
    public void test_ipcMangerServiceListener_notifyStatusWithRequestRes() throws RemoteException {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        when(vehicleConfig.getVehicleModel())
                .thenReturn(Constants.VehicleModelString.BEV);
        Whitebox.setInternalState(mIpcServiceManager, "mVehicleSetupAudioRepetition",
                Constants.IpcAudioRepetition.ON);
        mIpcMangerServiceListener.notifyStatusWithRequestRes(IpcManagerConstants.Kind.AUDIO_REPETITION,
                Constants.IpcAudioRepetition.OFF, IpcManagerConstants.IpcRequestResult.SUCCESS);
        verifyNoMoreInteractions(mIpcManager);
    }

    /**
     * Method to test ipcMangerServiceListener_notifyStatusWithRequestResSuccess.
     */
    @Test
    public void test_ipcMangerServiceListener_notifyStatusWithRequestResSuccess() throws RemoteException {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mAlexaVehicleConfigManager, "mVehicleConfig",
                vehicleConfig);
        when(vehicleConfig.getVehicleModel())
                .thenReturn(Constants.VehicleModelString.HDCC);
        Whitebox.setInternalState(mIpcServiceManager, "mVehicleSetupAudioRepetition",
                Constants.IpcAudioRepetition.ON);
        mIpcMangerServiceListener.notifyStatusWithRequestRes(IpcManagerConstants.Kind.AUDIO_REPETITION,
                Constants.IpcAudioRepetition.OFF, IpcManagerConstants.IpcRequestResult.FAILURE);
        verify(mIpcManager, never()).notifyAudioStatus(
                IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                null, null, null);
    }
}