/**
 * @file        BtManagerTest.java
 * @brief       This file contains the Junit test cases for BTManager class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.bluetooth;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.database.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaAudioManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCommonData;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaIpcSrvManager;
import com.mitsubishielectric.ahu.lib.btserviceinterface.BtDeviceStatus;
import com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceCallBacks;
import com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * @brief Class contains the JUnit test cases for BtManager class.
 * All the test cases for methods in the BtManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({DatabaseManager.class, LogUtility.class, IBtServiceCallBacks.Stub.class, MediaIpcSrvManager.class, MediaAudioManager.class, MediaServiceManager.class, MediaConfigManager.class, ESystemState.class})
public class BtManagerTest {

    /**
     * Constant for set serial number of device
     */
    private static final String DEVICE_SERIAL_NUMBER = "123";

    /**
     * Member variable is used for instance of Btmanager class.
     */

    private BtManager mBtManager;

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
     * Member variable for keeping instance of MediaConfigManager class
     */
    MediaConfigManager mMediaConfigManager;

    /**
     * Member variable for keeping instance of mMediaIpcSrvManager class
     */
    MediaIpcSrvManager mMediaIpcSrvManager;

    /**
     * Member variable for keeping the Bluetooth device connection status
     */
    private int mConnectionStatus = Constants.ConnectionStatus.DISCONNECTED;

    /**
     * Member variable for keeping the instance of MediaBtInterface.
     */
    @Mock
    private MediaBtInterface mBtInterface;

    /**
     * Member variable for keeping the instance of BrowseContext.
     */
    @Mock
    private BrowseContext mBrowseContext;

    /**
     * Member variable for keeping the instance of IBtServiceInterface.
     */
    @Mock
    private IBtServiceInterface mIBtServiceInterface;

    /**
     * Member variable for keeping the instance of TrackInfo.
     */
    @Mock
    private TrackInfo mTrackInfo;

    /**
     * Member variable to keep seek info.
     */
    @Mock
    private SeekInfo mSeekInfo;

    /**
     * Member variable for keeping the instance of SourceStateInfo
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Member variable for keeping the instance of MediaIndexingStatus.
     */
    @Mock
    private MediaIndexingStatus mMediaIndexingStatus;

    /**
     * Member variable for keeping the instance of IServiceConnection.
     */
    @Mock
    private IServiceConnection mServiceConnection;

    /**
     * Member variable for keeping the instance of IServiceConnection.
     */
    @Mock
    private ServiceConnection mBtServiceConnection;

    /**
     * Member variable for storing instance of BrowseList.
     */
    @Mock
    BrowseList mBrowseList;

    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping ESystemState.
     */
    @Mock
    private ESystemState mESystemState;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in BtManager class
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mBtManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mBtManager, value);
    }

    /**
     * @brief This method is similar to constructor used for initializations required.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        DatabaseManager databaseManager = mock(DatabaseManager.class);
        PowerMockito.mockStatic(DatabaseManager.class);
        when(DatabaseManager.getDatabaseManager()).thenReturn(databaseManager);
        mMediaIpcSrvManager = PowerMockito.mock(MediaIpcSrvManager.class);
        PowerMockito.mockStatic(MediaIpcSrvManager.class);
        when(MediaIpcSrvManager.getInstance()).thenReturn(mMediaIpcSrvManager);
        MediaAudioManager mediaAudioManager = mock(MediaAudioManager.class);
        PowerMockito.mockStatic(MediaAudioManager.class);
        when(MediaAudioManager.getInstance()).thenReturn(mediaAudioManager);
        mMediaConfigManager = PowerMockito.mock(MediaConfigManager.class);
        PowerMockito.mockStatic(MediaConfigManager.class);
        when(MediaConfigManager.getInstance()).thenReturn(mMediaConfigManager);
        mBtManager = new BtManager();
    }

    /**
     * @brief Method to test the connection status.
     * @exception Exception: Handles unhandled exception.
     */
    @Test
    public void test_getConnectionStatus() {
        assertEquals(mConnectionStatus, mBtManager.getConnectionStatus(mContext));
    }

    /**
     * @brief Method to test init method.
     * @throws RemoteException : Handles RemoteException
     */
    @Test
    public void test_init() throws RemoteException {
        mBtManager.init(mContext, mServiceConnection);
        Whitebox.setInternalState(mBtManager, "mIBtServiceInterface", mIBtServiceInterface);
        when(mIBtServiceInterface.isBtServiceReady()).thenReturn(true);
        mBtManager.init(mContext, mServiceConnection);
        when(mIBtServiceInterface.isBtServiceReady()).thenReturn(false);
        mBtManager.init(mContext, mServiceConnection);
    }

    /**
     * @brief Method to test deviceAttached method.
     */
    @Test
    public void test_deviceAttached() {
        mConnectionStatus = Constants.ConnectionStatus.CONNECTED;
        mBtManager.deviceAttached(DEVICE_SERIAL_NUMBER);
        assertEquals(1, mConnectionStatus);
    }

    /**
     * @brief Method to test deviceDetached method.
     */
    @Test
    public void test_deviceDetached() {
        mConnectionStatus = Constants.ConnectionStatus.DISCONNECTED;
        mBtManager.deviceDetached(DEVICE_SERIAL_NUMBER);
        assertEquals(0, mConnectionStatus);
    }

    /**
     * @brief Method to test play method.
     */
    @Test
    public void test_Play() throws Exception {
        setPrivateField("mSourceStateInfo", mSourceStateInfo);
        when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        mBtManager.play();
        setPrivateField("mBtInterface", mBtInterface);
        setPrivateField("mConnectionStatus", 1);
        setPrivateField("mBtSource", true);
        Whitebox.invokeMethod(mBtManager, "startTimer");
        mBtManager.play();
        Handler mock = mock(Handler.class);
        Whitebox.setInternalState(mBtManager, "mTimerTaskHandler", mock);
        TimerTask task = Whitebox.getInternalState(mBtManager, "mTimerTask");
        task.run();
        ArgumentCaptor<Runnable> captor = ArgumentCaptor.forClass(Runnable.class);
        verify(mock).post(captor.capture());
        captor.getValue().run();
    }

    /**
     * @brief Method to test stopTimer method.
     */
    @Test
    public void test_stopTimer() throws Exception {
        Timer mTimer = mock(Timer.class);
        setPrivateField("mTimer", mTimer);
        TimerTask mTimerTask = mock(TimerTask.class);
        setPrivateField("mTimerTask", mTimerTask);
        Method stopTimer = mBtManager.getClass().getDeclaredMethod("stopTimer");
        stopTimer.setAccessible(true);
        stopTimer.invoke(mBtManager);
    }

    /**
     * @brief Method to test getErrorStatus method
     */
    @Test
    public void test_getErrorStatus() {
        assertEquals(mBtManager.getErrorStatus(), Constants.ErrorStatus.NO_ERROR);
    }

    /**
     * @brief Method to test getSourceStateInfo
     */
    @Test
    public void test_getSourceStateInfo() {
        Assert.assertNotNull(mBtManager.getSourceStateInfo());
    }

    /**
     * @brief Method to test pause method
     */
    @Test
    public void test_Pause() {
        mBtManager.pause();
    }

    /**
     * @brief Method to test deviceLanguageChanged method
     */
    @Test
    public void test_deviceLanguageChanged() {
        mBtManager.deviceLanguageChanged();
        Whitebox.setInternalState(mBtManager, "mSourceNotifications", mSourceNotifications);
        mBtManager.deviceLanguageChanged();
    }

    /**
     * @brief Method to test skip to previous case on skip method
     */
    @Test
    public void test_skip_Previous() {
        mBtManager.skip(Constants.SkipDirection.PREV, Constants.DEFAULT_INT_VALUE_ZERO);
    }

    /**
     * @brief Method to test skip to next case on skip method
     */
    @Test
    public void test_skip_Next() {
        mBtManager.skip(Constants.SkipDirection.NEXT, Constants.DEFAULT_INT_VALUE_ZERO);
        Whitebox.setInternalState(mBtManager, "mBtInterface", (Object[]) null);
        mBtManager.skip(Constants.SkipDirection.NEXT, Constants.DEFAULT_INT_VALUE_ZERO);
    }

    /**
     * @brief Method to test getPlayStatus on state paused
     */
    @Test
    public void test_getPlayStatus_State_Paused() throws Exception {

        setPrivateField("mBtInterface", mBtInterface);
        when(mBtInterface.getPlayStatus()).thenReturn(true);

        assertEquals(true, mBtManager.getPlayStatus());
    }

    /**
     * @brief Method to test getCurrentSource method.
     */
    @Test
    public void test_getCurrentSource() {

        assertEquals(Constants.SourceType.BTA, mBtManager.getCurrentSource());
    }

    /**
     * @brief Method to test destroy method.
     */
    @Test
    public void test_destroy() throws Exception {
        setPrivateField("mContext", mContext);
        mBtManager.destroy();
    }

    /**
     * @brief Method to test jumpToPosition method
     */
    @Test
    public void test_jumpToPosition() {
        mBtManager.jumpToPosition(1);
        //Here currently no method implementation hence logical testing impossible.
        Whitebox.setInternalState(mBtManager, "mBtInterface", (Object[]) null);
        mBtManager.jumpToPosition(1);
    }

    /**
     * @brief Method to test getAvailabilityStatus method
     */
    @Test
    public void test_getAvailabilityStatus() {
        mBtManager.getAvailabilityStatus();
        assertEquals(1, mBtManager.getAvailabilityStatus());
    }

    /**
     * @brief Method to test getCurrentAlbumArt method.
     */
    @Test
    public void test_getCurrentAlbumArt() throws Exception {
        setPrivateField("mBtInterface", mBtInterface);
        String testArt = "art";
        when(mBtInterface.getCurrentAlbumArt()).thenReturn(testArt);
        assertEquals(mBtManager.getCurrentAlbumArt(), testArt);
    }

    /**
     * @brief Method to test getCategoryListSize method.
     */
    @Test
    public void test_getCategoryListSize() throws Exception {
        setPrivateField("mBtInterface", mBtInterface);
        int result = 1;
        when(mBtInterface.getCategoryListSize(mBrowseContext)).thenReturn(1);
        assertEquals(mBtManager.getCategoryListSize(mBrowseContext), result);
    }

    /**
     * @brief Method to test getFolderListSize method.
     */
    @Test
    public void test_getFolderListSize() throws Exception {
        int result = 0;
        assertEquals(mBtManager.getFolderListSize(mBrowseContext), result);
    }

    /**
     * @brief Method to test getCurrentTrackListSize method.
     */
    @Test
    public void test_getCurrentTrackListSize() throws Exception {
        int result = 0;
        assertEquals(mBtManager.getCurrentTrackListSize(), result);
    }

    /**
     * @brief Method to test getFolderItems method.
     */
    @Test
    public void test_getFolderItems() {
        BrowseFilter browseFilter = mock(BrowseFilter.class);
        mBtManager.getFolderItems(browseFilter);

    }

    /**
     * @brief Method to test getCurrentTrackInfo method.
     */
    @Test
    public void test_getCurrentTrackInfo() throws Exception {
        setPrivateField("mBtInterface", mBtInterface);
        when(mBtInterface.getCurrentTrackInfo()).thenReturn(mTrackInfo);
        assertEquals(mTrackInfo, mBtManager.getCurrentTrackInfo());
    }

    /**
     * @brief Method to test getIndexingStatus.
     */
    @Test
    public void test_getIndexingStatus() throws Exception {
        setPrivateField("mBtInterface", mBtInterface);
        when(mBtInterface.getIndexingStatus()).thenReturn(mMediaIndexingStatus);
        assertEquals(mMediaIndexingStatus, mBtManager.getIndexingStatus());
    }

    /**
     * @brief Method to test getCurrentTrackListItems method.
     */
    @Test
    public void test_getCurrentTrackListItems() {
        mBtManager.getCurrentTrackListItems(Constants.DEFAULT_INT_VALUE_ZERO, Constants.DEFAULT_INT_VALUE_ZERO);
    }

    /**
     * @brief Method to test notifyCurrentTrackListItems method.
     */
    @Test
    public void notifyCurrentTrackListItems() {
        mBtManager.notifyCurrentTrackListItems(mBrowseList);
    }

    /**
     * @brief Method that tests notifyBtNowPlayingChange method.
     */
    @Test
    public void test_notifyBtNowPlayingChange() {
        mBtManager.notifyBtNowPlayingChange();
        Whitebox.setInternalState(mBtManager, "mSourceNotifications", mSourceNotifications);
        mBtManager.notifyBtNowPlayingChange();
    }

    /**
     * @brief Method that tests updateElapsedTimeToDb method.
     */
    @Test
    public void test_updateElapsedTimeToDb() throws Exception {
        mBtManager.updateElapsedTimeToDb();
        setPrivateField("mStartEpoc", 10);
        double result = mBtManager.updateElapsedTimeToDb();
    }

    /**
     * @brief Method that tests start method.
     */
    @Test
    public void test_start() throws Exception {
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mConnectionStatus", 1);
        setPrivateField("mSourceStateInfo", mSourceStateInfo);
        when(mSourceStateInfo.getSourceStatus()).thenReturn(5, 7);
        mBtManager.start(sourceNotifications);
        setPrivateField("mConnectionStatus", 2);
        mBtManager.start(sourceNotifications);
        when(mSourceStateInfo.getSourceStatus()).thenReturn(1);
        mBtManager.start(sourceNotifications);
    }

    /**
     * @brief Method that tests stop method.
     */
    @Test
    public void test_stop() throws Exception {
        setPrivateField("mStartEpoc", 1);
        Whitebox.setInternalState(mBtManager, "mSourceNotifications", mSourceNotifications);
        mBtManager.stop();
    }

    /**
     * @brief Method that tests notifyA2dpConnectionStatus method.
     */
    @Test
    public void test_notifyA2dpConnectionStatus() throws Exception {
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        mBtManager.notifyA2dpConnectionStatus("0", 1);
        setPrivateField("mSourceNotifications", sourceNotifications);
        setPrivateField("mSourceStateInfo", mSourceStateInfo);
        when(mSourceStateInfo.getSourceStatus()).thenReturn(1);
        mBtManager.notifyA2dpConnectionStatus("8", 1);
    }

    /**
     * @brief Method that tests notifyA2dpConnectionStatus method.
     */
    @Test
    public void test_notifyA2dpConnectionStatus1() throws Exception {
        when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.IpodA2DpConnectionStatus.CONNECTED);
        mBtManager.notifyA2dpConnectionStatus("8", Constants.IpodA2DpConnectionStatus.CONNECTED);
    }

    /**
     * @brief Method that tests notifyA2dpConnectionStatus method.
     */
    @Test
    public void test_notifyA2dpConnectionStatus2() throws Exception {
        when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.IpodHfpConnectionStatus.CONNECTED);
        mBtManager.notifyA2dpConnectionStatus("8", Constants.IpodHfpConnectionStatus.CONNECTED);
    }

    /**
     * @brief Method that tests notifyA2dpConnectionStatus method.
     */
    @Test
    public void test_notifyA2dpConnectionStatus3() throws Exception {
        when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        mBtManager.notifyA2dpConnectionStatus("8", Constants.SourceState.READY);
    }

    /**
     * @brief Method that tests notifyConnectionStatus method.
     */
    @Test
    public void test_notifyConnectionStatus() throws Exception {
        DeviceConnectionInfo deviceConnectionInfo = mock(DeviceConnectionInfo.class);
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        setPrivateField("mSourceStateInfo", mSourceStateInfo);
        when(mSourceStateInfo.getSourceStatus()).thenReturn(1);
        when(deviceConnectionInfo.getConnectionStatus()).thenReturn(1);
        when(mSourceStateInfo.getSourceStatus()).thenReturn(6);
        mBtManager.notifyConnectionStatus(deviceConnectionInfo);
        when(mSourceStateInfo.getSourceStatus()).thenReturn(1);
        mBtManager.notifyConnectionStatus(deviceConnectionInfo);
        when(deviceConnectionInfo.getConnectionStatus()).thenReturn(2);
        mBtManager.notifyConnectionStatus(deviceConnectionInfo);
        mBtManager.notifyConnectionStatus(null);
        when(deviceConnectionInfo.getConnectionStatus()).thenReturn(1);
        when(mSourceStateInfo.getSourceStatus()).thenReturn(0);
        Whitebox.setInternalState(mBtManager, "mSourceNotifications", (Object[]) null);
        mBtManager.notifyConnectionStatus(deviceConnectionInfo);
    }

    /**
     * @brief Method that tests onServiceConnected method.
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        Field mBtServiceConnection = mBtManager.getClass().getDeclaredField("mBtServiceConnection");
        mBtServiceConnection.setAccessible(true);
        Object obj = mBtServiceConnection.get(mBtManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        IBinder iBinder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        IBtServiceCallBacks.Stub mIBtServiceCallBacks = mock(IBtServiceCallBacks.Stub.class);
        PowerMockito.mockStatic(IBtServiceCallBacks.Stub.class);
        when(IBtServiceCallBacks.Stub.asInterface(iBinder)).thenReturn(mIBtServiceCallBacks);
        IBtServiceInterface mIBtServiceInterface = mock(IBtServiceInterface.class);
        when(mIBtServiceCallBacks.getSyncConnection()).thenReturn(mIBtServiceInterface);
        when(mIBtServiceInterface.isBtServiceReady()).thenReturn(true);
        onServiceConnected.invoke(obj, null, iBinder);

        when(mIBtServiceInterface.isBtServiceReady()).thenReturn(false);
        onServiceConnected.invoke(obj, null, iBinder);

        doThrow(RemoteException.class).when(mIBtServiceInterface).isBtServiceReady();
        onServiceConnected.invoke(obj, null, iBinder);
    }

    /**
     * @brief Method that tests onServiceDisconnected method.
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        Field mBtServiceConnection = mBtManager.getClass().getDeclaredField("mBtServiceConnection");
        mBtServiceConnection.setAccessible(true);
        Object obj = mBtServiceConnection.get(mBtManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        IBtServiceCallBacks.Stub mIBtServiceCallBacks = mock(IBtServiceCallBacks.Stub.class);
        setPrivateField("mIBtServiceCallBacks", mIBtServiceCallBacks);
        ComponentName componentName = mock(ComponentName.class);
        onServiceConnected.invoke(obj, componentName);
    }

    /**
     * @brief Method that tests notifySeekChange method.
     */
    @Test
    public void test_notifySeekChange() throws Exception {
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        setPrivateField("mSourceStateInfo", mSourceStateInfo);
        when(mSourceStateInfo.getSourceStatus()).thenReturn(1);
        when(mSourceStateInfo.getSourceStatus()).thenReturn(1);
        Whitebox.setInternalState(mBtManager, "mSourceNotifications", mSourceNotifications);
        mBtManager.notifySeekChange(1, 3);
        Whitebox.setInternalState(mBtManager, "mSourceNotifications", (Object[]) null);
        mBtManager.notifySeekChange(1, 3);
    }

    /**
     * @brief Method that tests notifyPlayStatus method.
     */
    @Test
    public void test_notifyPlayStatus() throws Exception {
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        setPrivateField("mSourceStateInfo", mSourceStateInfo);
        when(mSourceStateInfo.getSourceStatus()).thenReturn(1);
        when(mSourceStateInfo.getSourceStatus()).thenReturn(1);
        mBtManager.notifyPlayStatus(1);
    }

    /**
     * @brief Method that tests seek method.
     */
    @Test
    public void test_seek() throws Exception {
        setPrivateField("mBtInterface", mBtInterface);
        SeekInfo seekInfo = mock(SeekInfo.class);
        when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(true);
        Whitebox.setInternalState(mBtManager, "mTrackInfo", mTrackInfo);
        mBtManager.seek(seekInfo);
        when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        mBtManager.seek(seekInfo);
        mBtManager.seek(null);
    }

    /**
     * @brief Method that tests getBtInitStatus method.
     */
    @Test
    public void test_getBtInitStatus() throws Exception {

        setPrivateField("mBtInterface", mBtInterface);
        BtDeviceStatus btDeviceStatus = mock(BtDeviceStatus.class);
        when(mBtInterface.getBtDeviceStatus()).thenReturn(btDeviceStatus);
        mBtManager.getBtInitStatus();
    }

    /**
     * @brief Method that tests playUsingContext method.
     */
    @Test
    public void test_playUsingContext() throws Exception {
        mBtManager.playUsingContext(mBrowseContext);
        setPrivateField("mBtInterface", null);
        mBtManager.playUsingContext(mBrowseContext);
    }

    /**
     * @brief Method that tests forceStopService method.
     */
    @Test
    public void test_forceStopService() throws Exception {
        mBtManager.forceStopService();
    }

    /**
     * @brief Method that tests getEmergencyCallInstantStatus method.
     */
    @Test
    public void test_getEmergencyCallInstantStatus() throws Exception {
        mBtManager.getEmergencyCallInstantStatus();
    }

    /**
     * @brief Method that tests exitList method.
     */
    @Test
    public void test_exitList() throws Exception {
        mBtManager.exitList();
    }

    /**
     * @brief Method that test resume
     */
    @Test
    public void test_resume() {
        mBtManager.resume();
    }

    /**
     * @brief Method that tests exitBrowse method.
     */
    @Test
    public void test_exitBrowse() throws Exception {
        mBtManager.exitBrowse();
    }

    /**
     * @brief Method that tests getSearchItemSize method.
     */
    @Test
    public void test_getSearchItemSize() throws Exception {
        setPrivateField("mBtInterface", mBtInterface);
        when(mBtInterface.getSearchItemSize("SearchText", 1)).thenReturn(1);
        Assert.assertEquals(1, mBtManager.getSearchItemSize("SearchText", 1));
    }

    /**
     * @brief Method that tests getCategoryListItems method.
     */
    @Test
    public void test_getCategoryListItems() throws Exception {
        setPrivateField("mBtInterface", mBtInterface);
        BrowseFilter browseFilter = mock(BrowseFilter.class);
        mBtManager.getCategoryListItems(browseFilter);
    }
    /**
     * @brief Method that tests getDeviceName method.
     */
    @Test
    public void test_getDeviceName() throws Exception {
        mBtManager.getDeviceName();
        String deviceId = "AA:11:CC:22";
        DeviceConnectionInfo mDeviceConnectionInfo = mock(DeviceConnectionInfo.class);
        setPrivateField("mDeviceConnectionInfo", mDeviceConnectionInfo);
        when(mDeviceConnectionInfo.getDeviceName()).thenReturn(deviceId);
        String result = mBtManager.getDeviceName();
        Assert.assertEquals(deviceId, result);
    }

    /**
     * @brief Method that tests setShuffleStatus method.
     */
    @Test
    public void test_setShuffleStatus() throws Exception {
        setPrivateField("mBtInterface", mBtInterface);
        mBtManager.setShuffleStatus(1);
        setPrivateField("mBtInterface", null);
        mBtManager.setShuffleStatus(1);
    }

    /**
     * @brief Method that tests getShuffleStatus method.
     */
    @Test
    public void test_getShuffleStatus() throws Exception {
        setPrivateField("mBtInterface", mBtInterface);
        when(mBtInterface.getShuffleStatus()).thenReturn(1);
        int result = mBtManager.getShuffleStatus();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method that tests setRepeatStatus method.
     */
    @Test
    public void test_setRepeatStatus() throws Exception {
        setPrivateField("mBtInterface", mBtInterface);
        mBtManager.setRepeatStatus(1);
        setPrivateField("mBtInterface", null);
        mBtManager.setRepeatStatus(1);
    }

    /**
     * @brief Method that tests getRepeatStatus method.
     */
    @Test
    public void test_getRepeatStatus() throws Exception {
        setPrivateField("mBtInterface", mBtInterface);
        when(mBtInterface.getRepeatStatus()).thenReturn(1);
        int result = mBtManager.getRepeatStatus();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method that tests notifyIndexingStatus method.
     */
    @Test
    public void test_notifyIndexingStatus() throws Exception {
        MediaIndexingStatus mediaIndexingStatus = mock(MediaIndexingStatus.class);
        mBtManager.notifyIndexingStatus(mediaIndexingStatus);
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        mBtManager.notifyIndexingStatus(mediaIndexingStatus);
    }

    /**
     * @brief Method that tests notifyBtServiceReady method.
     */
    @Test
    public void test_notifyBtServiceReady() throws Exception {

        mBtManager.notifyBtServiceReady();
        IServiceConnection mServiceConnection = mock(IServiceConnection.class);
        setPrivateField("mServiceConnection", mServiceConnection);
        Whitebox.setInternalState(mBtManager, "mConnectionStatus", 1);
        Whitebox.setInternalState(mBtManager, "mIsBtSeviceInitialized", true);
        mBtManager.notifyBtServiceReady();
    }

    /**
     * @brief Method that tests notifyShuffleStatus method.
     */
    @Test
    public void test_notifyShuffleStatus() throws Exception {

        mBtManager.notifyShuffleStatus(1);
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        mBtManager.notifyShuffleStatus(1);
    }

    /**
     * @brief Method that tests notifyRepeatStatus method.
     */
    @Test
    public void test_notifyRepeatStatus() throws Exception {

        mBtManager.notifyRepeatStatus(1);
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        mBtManager.notifyRepeatStatus(1);
    }

    /**
     * @brief Method that tests notifyCategoryListItems method.
     */
    @Test
    public void test_notifyCategoryListItems() throws Exception {

        mBtManager.notifyCategoryListItems(mBrowseList);
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        mBtManager.notifyCategoryListItems(mBrowseList);
    }

    /**
     * @brief Method that tests notifyFolderListItems method.
     */
    @Test
    public void test_notifyFolderListItems() throws Exception {
        List<BrowseItem> browseItems = new ArrayList<>();
        BrowseItem browseItem = mock(BrowseItem.class);
        browseItems.add(browseItem);
        mBtManager.notifyFolderListItems(browseItems);
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        mBtManager.notifyFolderListItems(browseItems);
    }

    /**
     * @brief Method that tests notifyDbError method.
     */
    @Test
    public void test_notifyDbError() throws Exception {
        mBtManager.notifyDbError();
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        mBtManager.notifyDbError();
    }

    /**
     * @brief Method that tests cancelSeek method.
     */
    @Test
    public void test_cancelSeek() throws Exception {
        Whitebox.setInternalState(mBtManager, "mSeekInfo", mSeekInfo);
        when(mSeekInfo.getSeekStatus()).thenReturn(1);
        mBtManager.cancelSeek();
    }

    /**
     * @brief Method that tests notifyError method with parameter.
     */
    @Test
    public void test_notifyError() throws Exception {

        mBtManager.notifyError(1);
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        mBtManager.notifyError(2);
        mBtManager.notifyError(0);
    }

    /**
     * @brief Method that tests onEisStateChange.
     */
    @Test
    public void test_onEisStateChange() throws Exception {
        EISState state = EISState.Abnormal;
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        mBtManager.onEisStateChange(state);
    }

    /**
     * @brief Method that tests notifyProfileTypeConnection method.
     */
    @Test
    public void test_notifyProfileTypeConnection() throws Exception {
    }

    /**
     * @brief Method to test show ipc on start
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Start() throws Exception {
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        setPrivateField("mSourceStateInfo", mSourceStateInfo);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mBtManager, Constants.IpcNotificationType.IPC_DEFAULT, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.BLUETOOTH);
    }

    /**
     * @brief Method to test show ipc for no device
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Device_Disconnected() throws Exception {
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        setPrivateField("mSourceStateInfo", mSourceStateInfo);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.DEVICE_DISCONNECTED);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mBtManager, Constants.IpcNotificationType.IPC_DEFAULT, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce()).notifyAudioStatus(IpcManagerConstants.MediaInfoCode.BLUETOOTH);
    }

    /**
     * @brief Method to test show ipc for device disconnected for model wl mx
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Device_Disconnected_WLMX() throws Exception {
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        setPrivateField("mSourceStateInfo", mSourceStateInfo);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.DEVICE_DISCONNECTED);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(true);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mBtManager, Constants.IpcNotificationType.IPC_DEFAULT, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce()).notifyAudioStatus(IpcManagerConstants.MediaInfoCode.BLUETOOTH, "");
    }

    /**
     * @brief Method to test show ipc for track change for model wl mx
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change() throws Exception {
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        setPrivateField("mSourceStateInfo", mSourceStateInfo);
        setPrivateField("mMediaConfigManager", mMediaConfigManager);
        String trackName = "dancing";
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(false);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        mediaMetaData.setAlbumSongName(trackName);
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mBtManager, Constants.IpcNotificationType.IPC_TRACK, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce()).notifyAudioStatus(IpcManagerConstants.MediaInfoCode.BLUETOOTH, trackName);
    }

    /**
     * @brief Method to test show ipc for track change for model wl mx
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change_Wl_MX() throws Exception {
        String artistName = "AbaAba";
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        setPrivateField("mSourceStateInfo", mSourceStateInfo);
        setPrivateField("mMediaConfigManager", mMediaConfigManager);
        String trackName = "dancing";
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(true);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(false);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        mediaMetaData.setArtist(artistName);
        mediaMetaData.setAlbumSongName(trackName);
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mBtManager, Constants.IpcNotificationType.IPC_TRACK, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.BLUETOOTH, "", artistName, trackName);
    }

    /**
     * @brief Method to test show ipc for track change for model bev ducato
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change_Bev_Ducato() throws Exception {
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        setPrivateField("mSourceStateInfo", mSourceStateInfo);
        setPrivateField("mMediaConfigManager", mMediaConfigManager);
        String artistName = "AbaAba";
        String albumName = "new";
        String trackName = "dancing";
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(true);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        mediaMetaData.setArtist(artistName);
        mediaMetaData.setAlbumName(albumName);
        mediaMetaData.setAlbumSongName(trackName);
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mBtManager, Constants.IpcNotificationType.IPC_TRACK, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.BLUETOOTH, artistName, albumName, trackName);
    }

    @Test
    public void test_notifyEmergencyCallStatus() {
        mBtManager.notifyEmergencyCallStatus(Constants.EPhoneCallStatus.STARTED);
    }

    /**
     * @brief Method to test showEmergencyCallActivePopup during emergency call.
     * @throws Exception : handles exception
     */
    @Test
    public void test_showEmergencyCallActivePopup() throws Exception {
        setPrivateField("mBtInterface", mBtInterface);
        mBtManager.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
        Mockito.verify(mBtInterface, atLeastOnce()).showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
        Whitebox.setInternalState(mBtManager, "mBtInterface", (Object[]) null);
        mBtManager.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
    }

    /**
     * @brief Method to test get emergency call status.
     * @throws Exception : handles exception
     */
    @Test
    public void test_getEmergencyCallStatus() throws Exception {
        mBtManager.getEmergencyCallStatus();
        Whitebox.setInternalState(mBtManager, "mBtInterface", (Object[]) null);
        mBtManager.getEmergencyCallStatus();
    }

    /**
     * @brief Method to test getBtBrowseListCompletionStatus
     * @throws Exception : handles exception
     */
    @Test
    public void test_getBtBrowseListCompletionStatus() throws Exception {
        setPrivateField("mBtInterface", mBtInterface);
        mBtManager.getBtBrowseListCompletionStatus();
        Mockito.verify(mBtInterface, atLeastOnce()).getBtBrowseListCompletionStatus();
    }

    /**
     * @brief Method to test_isCarLifeDeviceConnected
     * @throws Exception : handles exception
     */
    @Test
    public void test_isCarLifeDeviceConnected() throws Exception {
        Whitebox.invokeMethod(mBtManager, "isCarLifeDeviceConnected");
    }

    /**
     * @brief Method to test_stopEpocTimer
     * @throws Exception : handles exception
     */
    @Test
    public void test_stopEpocTimer() throws Exception {
        Whitebox.invokeMethod(mBtManager, "stopEpocTimer");
    }

    /**
     * @brief Method to test bt paired device available
     * @throws Exception : handles exception
     */
    @Test
    public void test_isBtPairedDeviceAvailable() throws Exception {
        mBtManager.isBtPairedDeviceAvailable();
        Whitebox.setInternalState(mBtManager, "mBtInterface", (Object[]) null);
        mBtManager.isBtPairedDeviceAvailable();
    }

    /**
     * @brief Method to test isSiriActivatedForSource
     * @throws Exception : handles exception
     */
    @Test
    public void test_isSiriActivatedForSource() throws Exception {
        mBtManager.isSiriActivatedForSource();
    }

    /**
     * @brief Method to test notifyLoadInitialBrowseScreen
     * @throws Exception : handles exception
     */
    @Test
    public void test_notifyLoadInitialBrowseScreen() throws Exception {
        setPrivateField("mSourceNotifications", mSourceNotifications);
        mBtManager.notifyLoadInitialBrowseScreen();
        Whitebox.setInternalState(mBtManager, "mSourceNotifications", (Object[]) null);
        Mockito.verify(mSourceNotifications, atLeastOnce()).notifyLoadInitialBrowseScreen();
    }

    /**
     * @brief Method to test show ipc for track change for Mca Renegade
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change_Mca_Renagade() throws Exception {
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        setPrivateField("mSourceStateInfo", mSourceStateInfo);
        setPrivateField("mMediaConfigManager", mMediaConfigManager);
        String trackName = "dancing";
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(false);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        mediaMetaData.setAlbumSongName(trackName);
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mBtManager, Constants.IpcNotificationType.IPC_TRACK, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.BLUETOOTH, trackName);
    }

    /**
     * @brief Method to test show ipc for Mca Renegade track is null
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change_Mca_Renagade_null_track() throws Exception {
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setPrivateField("mSourceNotifications", sourceNotifications);
        setPrivateField("mSourceStateInfo", mSourceStateInfo);
        setPrivateField("mMediaConfigManager", mMediaConfigManager);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels())).thenReturn(true);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        mediaMetaData.setAlbumSongName(null);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mBtManager, Constants.IpcNotificationType.IPC_TRACK, null);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.BLUETOOTH, null);
    }

    /**
     * @brief Method to test clear ipc for model mca renegade
     * @throws Exception : Handles exception
     */
    @Test
    public void test_clearIpc_audio_on_error_mca_renagede() throws Exception {
        setPrivateField("mSourceNotifications", mSourceNotifications);
        setPrivateField("mMediaConfigManager", mMediaConfigManager);
        setPrivateField("mESystemState", mESystemState);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels())).thenReturn(true);
        String methodName = "clearIpcAudioOnError";
        setReflectPrivateMethod(methodName).invoke(mBtManager);
        Mockito.verify(mMediaConfigManager, atLeastOnce()).validateVehicleModel(Constants.getMcaBaseModels());
    }

    /**
     * @brief Method to test clear ipc for model for model wl mx
     * @throws Exception : Handles exception
     */
    @Test
    public void test_clearIpc_audio_on_error_wl_mx() throws Exception {
        setPrivateField("mSourceNotifications", mSourceNotifications);
        setPrivateField("mMediaConfigManager", mMediaConfigManager);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(true);
        String methodName = "clearIpcAudioOnError";
        setReflectPrivateMethod(methodName).invoke(mBtManager);
        Mockito.verify(mMediaConfigManager, atLeastOnce()).validateVehicleModel(Constants.getWlBaseModels());
    }

    /**`
     * @brief Method for reflection of private method with parameter
     * @param name : Name of method to be used reflection
     * @param parameterTypes : Types of parameter in the method
     * @return Method : reflection of the method
     * @throws Exception : Handles unhandled exception
     */
    public Method setReflectPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mBtManager.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief This method is called after the execution of test cases. Used for memory management.
     */
    @After
    public void test_releaseInstances() {
        mBtManager = null;
        mContext = null;
        mSourceNotifications = null;
    }

    /**
     * Method test launchDeviceManager.
     */
    @Test
    public void test_launchDeviceManager() throws RemoteException {
        mBtManager.launchDeviceManager("test");
        Whitebox.setInternalState(mBtManager, "mBtInterface", (Object[]) null);
        mBtManager.launchDeviceManager("test");
    }

    /**
     * Method test notifyActiveDeviceChange.
     */
    @Test
    public void test_notifyActiveDeviceChange() throws RemoteException {
        mBtManager.notifyActiveDeviceChange("test");
    }

    /**
     * Method test getPlaybackStopStatus.
     */
    @Test
    public void test_getPlaybackStopStatus() throws RemoteException {
        mBtManager.getPlaybackStopStatus();
    }

    /**
     * @brief Method to test_taskExecution
     * @throws Exception : handles exception
     */
    @Test
    public void test_taskExecution() throws Exception {
        Whitebox.invokeMethod(mBtManager, "taskExecution");
    }

    /**
     * Method test getSourceBrowse.
     */
    @Test
    public void test_getSourceBrowse() throws RemoteException {
        mBtManager.getSourceBrowse();
    }

    /**
     * Method test audioFocusGain.
     */
    @Test
    public void test_audioFocusGain() throws RemoteException {
        mBtManager.audioFocusGain();
    }

    /**
     * Method test audioFocusLoss.
     */
    @Test
    public void test_audioFocusLoss() throws RemoteException {
        mBtManager.audioFocusLoss();
    }

    /**
     * Method test getAudioFocus.
     */
    @Test
    public void test_getAudioFocus() throws RemoteException {
        mBtManager.getAudioFocus();
    }

    /**
     * Method test getLastBrowseContext.
     */
    @Test
    public void test_getLastBrowseContext() throws RemoteException {
        mBtManager.getLastBrowseContext();
    }

    /**
     * @brief Method to test onAudioModeChange
     */
    @Test
    public void test_onAudioModeChange() throws Exception {
        setReflectPrivateFinalField("mSourceNotifications").set(mBtManager, mSourceNotifications);
        EAudioMode eAudioMode = EAudioMode.On;
        mBtManager.onAudioModeChange(eAudioMode);
    }

    /**
     * @brief Method for reflection of private final variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateFinalField(String declarable)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mBtManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }

    /**
     * @brief Method for test_onSystemStateChange
     */
    @Test
    public void test_onSystemStateChange() {
        Whitebox.setInternalState(mBtManager, "mSourceNotifications", mSourceNotifications);
        Whitebox.setInternalState(mBtManager, "mMediaConfigManager", mMediaConfigManager);
        mBtManager.onSystemStateChange(mESystemState);
        mBtManager.onSystemStateChange(ESystemState.IDLE);
        mBtManager.onSystemStateChange(ESystemState.FULL);
        when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(true);
        Whitebox.setInternalState(mBtManager, "mTrackInfo", mTrackInfo);
        mBtManager.onSystemStateChange(ESystemState.IDLE);
    }

    /**
     * @brief Method to test_handleIpcSongTitleNotAvailable
     * @throws Exception : handles exception
     */
    @Test
    public void test_handleIpcSongTitleNotAvailable1() throws Exception {
        Whitebox.invokeMethod(mBtManager, "handleIpcSongTitleNotAvailable", "test");
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels())).thenReturn(true);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(false);
    }

    /**
     * @brief Method to test_handleIpcSongTitleNotAvailable
     * @throws Exception : handles exception
     */
    @Test
    public void test_handleIpcSongTitleNotAvailable2() throws Exception {
        Whitebox.invokeMethod(mBtManager, "handleIpcSongTitleNotAvailable", "test");
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels())).thenReturn(false);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(true);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(true);
    }

    /**
     * @brief Method that tests getRootFolderListSize method.
     */
    @Test
    public void test_getRootFolderListSize() throws Exception {
        mBtManager.getRootFolderListSize();
    }

    /**
     * @brief Method that test_selectRootFolderItem method.
     */
    @Test
    public void test_selectRootFolderItem() throws Exception {
        mBtManager.selectRootFolderItem(1);
    }

    /**
     * @brief Method that test_isCurrentPlayingList method.
     */
    @Test
    public void test_isCurrentPlayingList() throws Exception {
        mBtManager.isCurrentPlayingList(mBrowseContext);
    }

    /**
     * @brief Method that test_getAbcIndexTable method.
     */
    @Test
    public void test_getAbcIndexTable() throws Exception {
        mBtManager.getAbcIndexTable();
    }

    /**
     * @brief Method that test_getSearchCharacterCandidates method.
     */
    @Test
    public void test_getSearchCharacterCandidates() throws Exception {
        mBtManager.getSearchCharacterCandidates();
    }
}
