/**
 * @file        AuxManagerTest.java
 * @brief       This file contains the Junit test cases for AuxManager class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.aux;

import android.content.Context;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryListItem;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.database.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCpuComManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaIpcSrvManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaUtils;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Class contains the JUnit test cases for AuxManager class.
 * All the test cases for methods in the AuxManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({AuxManager.class, CpuComServiceListener.class, LogUtility.class,
        MediaIpcSrvManager.class, MediaConfigManager.class})
public class AuxManagerTest {

    /**
     * Instance of CpuCommand
     */
    private CpuCommand mAuxDetectionInfoNotification;

    /**
     * Constant for set serial number of device
     */
    private static final String DEVICE_SERIAL_NUMBER = "123";

    /**
     * Member variable is used for instance of AuxManager class.
     */

    private AuxManager mAuxManager;

    /**
     * Member variable contains information about an application environment
     */
    @Mock
    private Context mContext;

    /**
     * Member variable is used for for passing notification to Media Service Manager class.
     */
    @Mock
    private ISourceNotifications mSourceNotifications;

    /**
     * Created SourceStateInfo object
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Instance of mMediaIpcSrvManager class
     */
    @Mock
    MediaIpcSrvManager mMediaIpcSrvManager;

    /**
     * Member variable for keeping instance of MediaConfigManager class
     */
    MediaConfigManager mMediaConfigManager;

    /**
     * Member variable for keeping instance of MediaConfigManager class
     */
    DatabaseManager mDatabaseManager;

    @Mock
    private LogUtility mLogUtility;

    /**
     * @brief This method is similar to constructor used for initializations required.
     * @throws Exception: Handles unhandled exception.
     */
    @Before
    public void setUp() throws Exception {
        //MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(MediaIpcSrvManager.class);
        PowerMockito.mockStatic(MediaConfigManager.class);
        mLogUtility = mock(LogUtility.class);
        mSourceStateInfo = mock(SourceStateInfo.class);
        mMediaIpcSrvManager = mock(MediaIpcSrvManager.class);
        mSourceNotifications = mock(SourceNotifications.class);
        mMediaConfigManager = mock(MediaConfigManager.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        mAuxManager = new AuxManager();
        Whitebox.setInternalState(mAuxManager, "mSourceNotifications", mSourceNotifications);
        PowerMockito.when(MediaIpcSrvManager.getInstance()).thenReturn(mMediaIpcSrvManager);
        PowerMockito.when(MediaConfigManager.getInstance()).thenReturn(mMediaConfigManager);
    }

    /**
     * test_cpuComServiceListener.
     */
    @Test
    public void test_cpuComServiceListener() throws RemoteException {
        CpuComServiceListener.ICpuComServiceListener cpuComServiceListener
                = Whitebox.getInternalState(mAuxManager, "mIcpuComServiceListener");
        cpuComServiceListener.onReceiveCmd(new CpuCommand(VCpuCommands.CMD_AUX,
                VCpuCommands.SUBCMD_AUX_DETECTION_INFO_NOTIFICATION,
                new byte[]{AuxConstants.VcpuConnectionStatus.CONNECTED}));
        Whitebox.setInternalState(mAuxManager, "mServiceConnection", mock(IServiceConnection.class));
        Whitebox.setInternalState(mAuxManager, "mIsServiceInitialized", false);
        cpuComServiceListener.onReceiveCmd(new CpuCommand(VCpuCommands.CMD_AUX,
                VCpuCommands.SUBCMD_AUX_DETECTION_INFO_RESPONSE,
                new byte[]{AuxConstants.VcpuConnectionStatus.DISCONNECTED}));
        cpuComServiceListener.onReceiveCmd(new CpuCommand(VCpuCommands.CMD_AUX,
                VCpuCommands.SUBCMD_AUX_DETECTION_INFO_RESPONSE,
                new byte[]{-1}));
        Whitebox.setInternalState(mAuxManager, "mSourceNotifications", (Object) null);
        cpuComServiceListener.onReceiveCmd(new CpuCommand(VCpuCommands.SUBCMD_CAN_MUTE_GET_REQ,
                VCpuCommands.SUBCMD_CAN_MUTE_GET_REQ,
                new byte[]{AuxConstants.VcpuConnectionStatus.DISCONNECTED}));
        cpuComServiceListener.onReceiveCmd(new CpuCommand(VCpuCommands.CMD_AUX,
                VCpuCommands.SUBCMD_CAN_MUTE_GET_REQ,
                new byte[]{AuxConstants.VcpuConnectionStatus.DISCONNECTED}));
        cpuComServiceListener.onReceiveCmd(null);
    }

    /**
     * Method to test start.
     */
    @Test
    public void test_start() {
        mAuxManager.start(mSourceNotifications);
        Whitebox.setInternalState(mAuxManager, "mSourceStateInfo", mSourceStateInfo);
        when(mSourceStateInfo.getSourceStatus())
                .thenReturn(Constants.SourceState.EIS_STATE_ABNORMAL);
        mAuxManager.start(mSourceNotifications);
        Whitebox.setInternalState(mAuxManager, "mConnectionStatus",
                Constants.ConnectionStatus.CONNECTED);
        when(mSourceStateInfo.getSourceStatus())
                .thenReturn(Constants.SourceState.READY);
        mAuxManager.start(mSourceNotifications);
    }

    /**
     * Method to test onEisStateChange.
     */
    @Test
    public void test_onEisStateChange() {
        mAuxManager.onEisStateChange(EISState.Abnormal);
        Whitebox.setInternalState(mAuxManager, "mSourceNotifications",
                (Object) null);
        mAuxManager.onEisStateChange(EISState.Abnormal);
        mAuxManager.onEisStateChange(EISState.ScreenOff);
    }

    /**
     * Method to test onAudioModeChange.
     */
    @Test
    public void test_onAudioModeChange() {
        Whitebox.setInternalState(mAuxManager, "mMediaConfigManager",
                mMediaConfigManager);
        mAuxManager.onAudioModeChange(EAudioMode.Off);
        mAuxManager.onAudioModeChange(null);
        mAuxManager.onAudioModeChange(EAudioMode.Off);
        mAuxManager.onAudioModeChange(EAudioMode.On);
        mAuxManager.onAudioModeChange(EAudioMode.OnExEnt);
        when(mMediaConfigManager.validateVehicleModel(any()))
                .thenReturn(true);
        mAuxManager.onAudioModeChange(EAudioMode.Off);
    }

    /**
     * Method to test onSystemStateChange.
     */
    @Test
    public void test_onSystemStateChange() {
        Whitebox.setInternalState(mAuxManager, "mMediaConfigManager",
                mMediaConfigManager);
        Whitebox.setInternalState(mAuxManager, "mSourceNotifications",
                mSourceNotifications);
        mAuxManager.onSystemStateChange(ESystemState.IDLE);
        mAuxManager.onSystemStateChange(ESystemState.FULL);
        mAuxManager.onSystemStateChange(ESystemState.BENCH);
        Whitebox.setInternalState(mAuxManager, "mMediaConfigManager",
                (Object) null);
        mAuxManager.onSystemStateChange(ESystemState.IDLE);
        Whitebox.setInternalState(mAuxManager, "mSourceNotifications",
                (Object) null);
        mAuxManager.onSystemStateChange(ESystemState.IDLE);
    }

    /**
     * Method to test setShuffleStatus.
     */
    @Test
    public void test_setShuffleStatus() {
        mAuxManager.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * Method to test setRepeatStatus.
     */
    @Test
    public void test_setRepeatStatus() {
        mAuxManager.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
    }

    /**
     * Method to test seek.
     */
    @Test
    public void test_seek() {
        mAuxManager.seek(new SeekInfo(Constants.SeekStatus.SEEK_START, Constants.SeekDirection.FAST_FORWARD));
    }

    /**
     * @brief Method to test init method.
     * @throws Exception: Handles unhandled exception.
     */
    @Test
    public void test_init() throws Exception {
        mAuxManager.init(mContext, mock(IServiceConnection.class));
        CpuComServiceListener cpuComServiceListener = mock(CpuComServiceListener.class);
        CpuCommand auxDetectionInfoNotification = mock(CpuCommand.class);
        CpuCommand auxDetectionInfoResponse = mock(CpuCommand.class);
        CpuCommand auxDetectionInfoRequest = mock(CpuCommand.class);
        Whitebox.setInternalState(mAuxManager, "mCpuComServiceListener",
                cpuComServiceListener);
        Whitebox.setInternalState(mAuxManager, "mAuxDetectionInfoNotification",
                auxDetectionInfoNotification);
        Whitebox.setInternalState(mAuxManager, "mAuxDetectionInfoResponse",
                auxDetectionInfoResponse);
        Whitebox.setInternalState(mAuxManager, "mAuxDetectionInfoRequest",
                auxDetectionInfoRequest);
        mAuxManager.init(mContext, mock(IServiceConnection.class));
    }

    /**
     * @brief Method to test getAvailabilityStatus method
     */
    @Test
    public void test_getAvailabilityStatus() {
        mAuxManager.getAvailabilityStatus();
        assertEquals(0, mAuxManager.getAvailabilityStatus());
    }

    /**
     * @brief Method to test getAvailabilityStatus method
     */
    @Test
    public void test_startStopEpocTimer() throws Exception {
        Whitebox.setInternalState(mAuxManager, "mStartEpoc", Constants.INVALID_VALUE_FLOAT);
        Whitebox.invokeMethod(mAuxManager, "startEpocTimer");
        Whitebox.setInternalState(mAuxManager, "mStartEpoc", 10f);
        Whitebox.invokeMethod(mAuxManager, "stopEpocTimer");
    }

    /**
     * @brief Method to test the connection status.
     * @throws Exception: Handles unhandled exception.
     */
    @Test
    public void test_getConnectionStatus() throws Exception {
        mAuxManager.getConnectionStatus(mContext);
    }

    /**
     * @brief Method to test getCurrentSource method.
     * @throws Exception: Handles unhandled exception
     */
    @Test
    public void test_getCurrentSource() throws Exception {
        assertEquals(Constants.SourceType.AUX, mAuxManager.getCurrentSource());
    }

    /**
     * @brief Method to test destroy method.
     * @throws Exception: Handles unhandled exception
     */
    @Test
    public void test_destroy() throws Exception {
        Whitebox.setInternalState(mAuxManager, "mServiceConnection",
                mock(IServiceConnection.class));
        mAuxManager.destroy();
        Whitebox.setInternalState(mAuxManager, "mServiceConnection",
                (Object) null);
        mAuxManager.destroy();
    }

    /**
     * @brief Method to test test_getCurrentAlbumArt method.
     * @throws Exception: Handles unhandled exception
     */
    @Test
    public void test_getCurrentAlbumArt() throws Exception {
        mAuxManager.getCurrentAlbumArt();
        assertNull(mAuxManager.getCurrentAlbumArt());
    }

    /**
     * @brief Method to test getCurrentTrackInfo method.
     */
    @Test
    public void test_getCurrentTrackInfo() {
        mAuxManager.getCurrentTrackInfo();
        assertNull(mAuxManager.getCurrentTrackInfo());
    }

    /**
     * @brief Method to test jumpToPosition method
     * @throws Exception: Handles unhandled exception
     */
    @Test
    public void test_jumpToPosition() throws Exception {
        mAuxManager.jumpToPosition(1);
        //Here currently no method implementation hence logical testing impossible.
    }

    /**
     * @brief Method to test play method.
     */
    @Test
    public void test_play() {
        mAuxManager.play();
        //Here currently no method implementation hence logical testing impossible.
    }

    /**
     * @brief Method to test pause method.
     */
    @Test
    public void test_pause() {
        mAuxManager.pause();
        //Here currently no method implementation hence logical testing impossible.
    }

    /**
     * @brief Method to test skip method.
     */
    @Test
    public void test_skip() {
        mAuxManager.skip(Constants.SkipDirection.PREV, Constants.DEFAULT_INT_VALUE_ZERO);
    }

    /**
     * @brief Method to test device language changed method.
     */
    @Test
    public void test_deviceLanguageChanged() {
        mAuxManager.deviceLanguageChanged();
    }

    /**
     * @brief Method to test device language changed method.
     */
    @Test
    public void test_deviceLanguageChangedElse() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mAuxManager, null);
        mAuxManager.deviceLanguageChanged();

    }

    /**
     * @brief Method to test get source browse  method.
     */
    @Test
    public void test_getSourceBrowse() {
        mAuxManager.getSourceBrowse();
    }

    /**
     * @brief Method to test resume method.
     */
    @Test
    public void test_resume() {
        mAuxManager.resume();
    }

    /**
     * @brief Method to test getRepeatStatus method.
     */
    @Test
    public void test_getRepeatStatus() {
        mAuxManager.getRepeatStatus();
    }

    /**
     * @brief Method to test getShuffleStatus method.
     */
    @Test
    public void test_getShuffleStatus() {
        mAuxManager.getShuffleStatus();
    }

    /**
     * @brief Method to test getDeviceName method.
     */
    @Test
    public void test_getDeviceName() {
        mAuxManager.getDeviceName();
    }

    /**
     * @brief Method to test forceStopService method.
     */
    @Test
    public void test_forceStopService() {
        mAuxManager.forceStopService();
        Whitebox.setInternalState(mAuxManager, "mCpuComServiceListener", mock(CpuComServiceListener.class));
        mAuxManager.forceStopService();
        Whitebox.setInternalState(mAuxManager, "mAuxDetectionInfoNotification", mock(CpuCommand.class));
        Whitebox.setInternalState(mAuxManager, "mAuxDetectionInfoResponse", mock(CpuCommand.class));
        Whitebox.setInternalState(mAuxManager, "mMediaCpuComManager", mock(MediaCpuComManager.class));
        mAuxManager.forceStopService();
    }

    /**
     * @brief Method to test stop method.
     */
    @Test
    public void test_stop() {
        mAuxManager.stop();
        Whitebox.setInternalState(mAuxManager,
                "mSourceNotifications", (Object) null);
        mAuxManager.stop();
    }

    /**
     * @brief Method to test updateElapsedTimeToDb method.
     */
    @Test
    public void test_updateElapsedTimeToDb() {
        Whitebox.setInternalState(mAuxManager, "mStartEpoc", 100f);
        mAuxManager.updateElapsedTimeToDb();
    }

    /**
     * @brief Method to test deviceAttached method.
     */
    @Test
    public void test_deviceAttached() {
        mAuxManager.deviceAttached(DEVICE_SERIAL_NUMBER);
        //Here currently no method implementation hence logical testing impossible.
    }

    /**
     * @brief Method to test deviceDetached method.
     */
    @Test
    public void test_deviceDetached() {
        mAuxManager.deviceDetached(DEVICE_SERIAL_NUMBER);
        //Here currently no method implementation hence logical testing impossible.
    }

    /**
     * @brief Method to test getAvailabilityStatus method
     */
    @Test
    public void test_getPlayStatus() {
        mAuxManager.getPlayStatus();
        assertEquals(false, mAuxManager.getPlayStatus());
    }

    /**
     * @brief Method to test getSourceStateInfo()
     */
    @Test
    public void test_getSourceStateInfo() {
        mAuxManager.getSourceStateInfo();
    }

    /**
     * @brief Method to test getErrorStatus.
     */
    @Test
    public void test_getErrorStatus() {
        //This method is not used in AUX.
        //Since there is no platform support for getting AUX error status.
        mAuxManager.getErrorStatus();
        assertEquals(-1, mAuxManager.getErrorStatus());
    }

    /**
     * @brief Method to test show ipc on start
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Start() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mAuxManager, mSourceNotifications);
        setReflectPrivateField("mSourceStateInfo").set(mAuxManager, mSourceStateInfo);
        setReflectPrivateField("mMediaConfigManager").set(mAuxManager, mMediaConfigManager);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        String methodName = "showIpcInfo";
        setReflectPrivateMethod(methodName)
                .invoke(mAuxManager);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.AUX);
    }

    /**
     * @brief Method to test show ipc on start for wl mx
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Start_Wl_Mx() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mAuxManager, mSourceNotifications);
        setReflectPrivateField("mSourceStateInfo").set(mAuxManager, mSourceStateInfo);
        setReflectPrivateField("mMediaConfigManager").set(mAuxManager, mMediaConfigManager);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(true);
        String methodName = "showIpcInfo";
        setReflectPrivateMethod(methodName).invoke(mAuxManager);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce()).notifyAudioStatus(IpcManagerConstants.MediaInfoCode.AUX, "");
    }

    /**
     * @brief Method to test show ipc for no device
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Device_Disconnected() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mAuxManager, mSourceNotifications);
        setReflectPrivateField("mSourceStateInfo").set(mAuxManager, mSourceStateInfo);
        setReflectPrivateField("mMediaConfigManager").set(mAuxManager, mMediaConfigManager);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.DEVICE_DISCONNECTED);
        String methodName = "showIpcInfo";
        setReflectPrivateMethod(methodName).invoke(mAuxManager);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce()).notifyAudioStatus(IpcManagerConstants.MediaInfoCode.AUX);
    }

    /**
     * @brief Method to test show ipc for device disconnected for model wl mx
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Device_Disconnected_WLMX() throws Exception {
        ISourceNotifications sourceNotifications = Mockito.mock(ISourceNotifications.class);
        setReflectPrivateField("mSourceNotifications").set(mAuxManager, mSourceNotifications);
        setReflectPrivateField("mSourceStateInfo").set(mAuxManager, mSourceStateInfo);
        setReflectPrivateField("mMediaConfigManager").set(mAuxManager, mMediaConfigManager);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.DEVICE_DISCONNECTED);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(true);
        String methodName = "showIpcInfo";
        setReflectPrivateMethod(methodName).invoke(mAuxManager);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce()).notifyAudioStatus(IpcManagerConstants.MediaInfoCode.AUX,
                "");
    }

    /**
     * @brief Method to test getIndexingStatus.
     */
    @Test
    public void test_getIndexingStatus() {
        //This method is not used in AUX.
        //Since there is no platform support for getting AUX error status.
        assertNull(mAuxManager.getIndexingStatus());
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mAuxManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * `
     *
     * @brief Method for reflection of private method with parameter
     * @param name : Name of method to be used reflection
     * @return Method : reflection of the method
     * @throws Exception : Handles unhandled exception
     */
    public Method setReflectPrivateMethod(String name) throws Exception {
        Method method = mAuxManager.getClass().getDeclaredMethod(name);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param classType  class type variable
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field getReflectPrivateField(Class classType, String declarable)
            throws NoSuchFieldException {
        Field field = classType.getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method for reflection of private methods.
     * @param classType  class type variable
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Method getReflectPrivateMethod(Class classType, String declarable, Class<?>... parameterTypes)
            throws NoSuchMethodException {
        Method method = classType.getDeclaredMethod(declarable, parameterTypes);
        method.setAccessible(true);
        return method;
    }
}