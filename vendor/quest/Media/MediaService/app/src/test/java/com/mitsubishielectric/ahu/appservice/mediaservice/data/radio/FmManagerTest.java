/**
 * @file        FmManagerTest.java
 * @brief       This file contains the Junit test cases for FmManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sumesh S S
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.radio;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioMediaCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;

/**
 * @brief Class contains the JUnit test cases for FmManager class.
 * All the test cases for methods in the FmManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, IRadioServiceInterface.Stub.class})
public class FmManagerTest {

    /**
     * Instance of SourceStateInfo.
     */
    @Mock
    SourceStateInfo mSourceStateInfo;

    /**
     * Instance of ISourceNotifications.
     */
    @Mock
    ISourceNotifications mSourceNotifications;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of IServiceConnection.
     */
    IServiceConnection mServiceConnection;

    /**
     * Instance of IRadioServiceInterface.
     */
    @Mock
    IRadioServiceInterface mRadioServiceInterface;

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of ServiceConnection.
     */
    ServiceConnection mRadioSyncConnection;

    /**
     * Instance of IRadioMediaCallback.
     */
    @Mock
    IRadioMediaCallback mRadioMediaCallback;

    /**
     * Instance of FmManager.
     */
    FmManager mFmManager;

    /**
     * Instance of IRadioServiceInterface.Stub.
     */
    IRadioServiceInterface.Stub mIRadioServiceInterface;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in DatabaseManager class
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mFmManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mFmManager, value);
    }

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mFmManager = new FmManager();
        mIRadioServiceInterface = mock(IRadioServiceInterface.Stub.class);
        PowerMockito.mockStatic(IRadioServiceInterface.Stub.class);

    }

    /**
     * @brief Test case for GetConnectionStatus method
     */
    @Test
    public void testGetConnectionStatus() throws Exception {
        int result = mFmManager.getConnectionStatus(null);
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Test case for GetCurrentAlbumArt method
     */
    @Test
    public void testGetCurrentAlbumArt() throws Exception {
        String result = mFmManager.getCurrentAlbumArt();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test case for GetCurrentTrackInfo method
     */
    @Test
    public void testGetCurrentTrackInfo() throws Exception {
        TrackInfo result = mFmManager.getCurrentTrackInfo();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test case for Init method
     */
    @Test
    public void testInit() throws Exception {
        mServiceConnection = mock(IServiceConnection.class);
        mFmManager.init(mContext, mServiceConnection);
    }

    /**
     * @brief Test case for Init method
     */
    @Test
    public void testDestroy() throws Exception {
        mServiceConnection = mock(IServiceConnection.class);
        mFmManager.destroy();
        setPrivateField("mContext", mContext);
        setPrivateField("mServiceConnection", mServiceConnection);
        mFmManager.destroy();
    }

    /**
     * @brief Test case for start method
     */
    @Test
    public void teststart() throws Exception {
        mServiceConnection = mock(IServiceConnection.class);
        mFmManager.start(mSourceNotifications);
        setPrivateField("mRadioServiceInterface", mRadioServiceInterface);
        mFmManager.start(mSourceNotifications);
    }

    /**
     * @brief Test case for stop method
     */
    @Test
    public void teststop() throws Exception {
        mFmManager.stop();
        setPrivateField("mRadioServiceInterface", mRadioServiceInterface);
        mFmManager.stop();
    }

    /**
     * @brief Test case for play method
     */
    @Test
    public void testPlay() throws Exception {
        mFmManager.play();
        setPrivateField("mRadioServiceInterface", mRadioServiceInterface);
        mFmManager.play();
        when(mSourceStateInfo.getSourceStatus()).thenReturn(5);
        setPrivateField("mSourceStateInfo", mSourceStateInfo);
        mFmManager.play();
    }

    /**
     * @brief Test case for forceStopService
     */
    @Test
    public void test_forceStopService() {
        mFmManager.forceStopService();
    }

    /**
     * @brief Test case for resume action
     */
    @Test
    public void test_resume() throws Exception {
        mFmManager.resume();
        Whitebox.setInternalState(mFmManager, "mRadioServiceInterface", mRadioServiceInterface);
        mFmManager.resume();
        Whitebox.setInternalState(mFmManager, "mRadioServiceInterface", mRadioServiceInterface);
        doThrow(RemoteException.class).when(mRadioServiceInterface).setAudioState(RadioConstants.AudioState.AUDIO_STATUS_RESUME);
        mFmManager.resume();
    }

    /**
     * @brief Test case for resume action
     */
    @Test
    public void test_radioMute() throws Exception {
        mFmManager.radioMute(1);
        Whitebox.setInternalState(mFmManager, "mRadioServiceInterface", mRadioServiceInterface);
        mFmManager.radioMute(1);
        Whitebox.setInternalState(mFmManager, "mRadioServiceInterface", mRadioServiceInterface);
        doThrow(RemoteException.class).when(mRadioServiceInterface).setAudioState(RadioConstants.AudioState.AUDIO_STATUS_PAUSE_BY_MUTE);
        mFmManager.radioMute(1);
    }

    /**
     * @brief Test case for pause method
     */
    @Test
    public void test_Pause() throws Exception {
        mFmManager.pause();
        setPrivateField("mRadioServiceInterface", mRadioServiceInterface);
        mFmManager.pause();
        Whitebox.setInternalState(mFmManager, "mRadioServiceInterface", mRadioServiceInterface);
        doThrow(RemoteException.class).when(mRadioServiceInterface).setAudioState(RadioConstants.AudioState.AUDIO_STATUS_PAUSE);
        mFmManager.pause();
    }

    /**
     * @brief Test case for onServiceConnected method
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        Field mRadioSyncConnection = mFmManager.getClass().getDeclaredField("mRadioSyncConnection");
        mRadioSyncConnection.setAccessible(true);
        Object obj = mRadioSyncConnection.get(mFmManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        IBinder iBinder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        mServiceConnection = mock(IServiceConnection.class);
        setPrivateField("mServiceConnection", mServiceConnection);
        when(IRadioServiceInterface.Stub.asInterface(iBinder)).thenReturn(mIRadioServiceInterface);
        onServiceConnected.invoke(obj, null, iBinder);
    }

    /**
     * @brief Test case for onServiceDisConnected method
     */
    @Test
    public void test_onServiceDisConnected() throws Exception {
        Field mRadioSyncConnection = mFmManager.getClass().getDeclaredField("mRadioSyncConnection");
        mRadioSyncConnection.setAccessible(true);
        Object obj = mRadioSyncConnection.get(mFmManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        setPrivateField("mRadioServiceInterface", mIRadioServiceInterface);
        ComponentName componentName = mock(ComponentName.class);
        onServiceConnected.invoke(obj, componentName);
    }

    /**
     * @brief Test case for onRequestBandChange method
     */
    @Test
    public void test_onRequestBandChange() throws Exception {
        Field mRadioMediaCallback = mFmManager.getClass().getDeclaredField("mRadioMediaCallback");
        mRadioMediaCallback.setAccessible(true);
        Object obj = mRadioMediaCallback.get(mFmManager);
        Method onRequestBandChange = obj.getClass().getDeclaredMethod("onRequestBandChange", int.class);
        onRequestBandChange.setAccessible(true);
        onRequestBandChange.invoke(obj, 0);
    }

    /**
     * @brief Test case for run() in mRadioStartRunnable object
     */
    @Test
    public void testRun() throws Exception {
        Field mRadioStartRunnable = mFmManager.getClass().getDeclaredField("mRadioStartRunnable");
        mRadioStartRunnable.setAccessible(true);
        Object obj = mRadioStartRunnable.get(mFmManager);
        Method run = obj.getClass().getDeclaredMethod("run");
        run.setAccessible(true);
        run.invoke(obj);
        setPrivateField("mSourceNotifications", mSourceNotifications);
        run.invoke(obj);
        setPrivateField("mRadioServiceInterface", mRadioServiceInterface);
        run.invoke(obj);
    }

    /**
     * @brief Test case for run() in mRadioPlayRunnable object
     */
    @Test
    public void testRadioPlayRunnableRun() throws Exception {
        Field mRadioPlayRunnable = mFmManager.getClass().getDeclaredField("mRadioPlayRunnable");
        mRadioPlayRunnable.setAccessible(true);
        Object obj = mRadioPlayRunnable.get(mFmManager);
        Method run = obj.getClass().getDeclaredMethod("run");
        run.setAccessible(true);
        run.invoke(obj);
        setPrivateField("mSourceNotifications", mSourceNotifications);
        run.invoke(obj);
        setPrivateField("mRadioServiceInterface", mRadioServiceInterface);
        run.invoke(obj);
    }

    /**
     * @brief Method for getting album art
     */
    @Test
    public void getCurrentAlbumArt() {
        mFmManager.getCurrentAlbumArt();
    }

    /**
     * @brief Method to get current playing track info.
     */
    @Test
    public void getCurrentTrackInfo() {
        mFmManager.getCurrentTrackInfo();
    }

    /**
     * @brief Function to get current source state info
     */
    @Test
    public void getSourceStateInfo() {
        mFmManager.getSourceStateInfo();
    }

    /**
     * @brief Function to get current indexing status
     */
    @Test
    public void getIndexingStatus() {
        mFmManager.getIndexingStatus();
    }

    /**
     * @brief Function to get current error status
     */
    @Test
    public void test_getErrorStatus() {
        mFmManager.getErrorStatus();
    }

    /**
     * @brief Function to get shuffle status
     */
    @Test
    public void test_getShuffleStatus() {
        mFmManager.getShuffleStatus();
    }

    /**
     * @brief Function to set shuffle status
     */
    @Test
    public void test_setShuffleStatus() {
        mFmManager.setRepeatStatus(1);
    }

    /**
     * @brief Function to get repeat status
     */
    @Test
    public void test_getRepeatStatus() {
        mFmManager.getRepeatStatus();
    }

    /**
     * @brief Method to get Device name
     */
    @Test
    public void test_getDeviceName() {
        mFmManager.getDeviceName();
    }

    /**
     * @brief Function to set repeat status
     */
    @Test
    public void test_setRepeatStatus() {
        mFmManager.setRepeatStatus(1);
    }

    /**
     * @brief Function that provides seek info
     */
    @Test
    public void test_seek() {
        mFmManager.seek(null);
    }

    /**
     * @brief Method to test test_getCurrentSource
     */
    @Test
    public void test_getCurrentSource() {
        mFmManager.getCurrentSource();
    }

    /**
     * @brief Method to test test_getPlayStatus
     */
    @Test
    public void test_getPlayStatus() {
        mFmManager.getPlayStatus();
    }

    /**
     * @brief Method to test test_jumpToPosition
     */
    @Test
    public void test_jumpToPosition() {
        mFmManager.jumpToPosition(1);
    }

    /**
     * @brief Method to test test_skip
     */
    @Test
    public void test_skip() {
        mFmManager.skip(1, 1);
    }

    /**
     * @brief Method to test test_updateElapsedTimeToDb
     */
    @Test
    public void test_updateElapsedTimeToDb() {
        mFmManager.updateElapsedTimeToDb();
    }

    /**
     * @brief Method to test test_getSourceBrowse
     */
    @Test
    public void test_getSourceBrowse() {
        mFmManager.getSourceBrowse();
    }

    /**
     * @brief Method to test test_deviceDetached
     */
    @Test
    public void test_deviceDetached() {
        mFmManager.deviceDetached("");
    }

    /**
     * @brief Method to test test_deviceAttached
     */
    @Test
    public void test_deviceAttached() {
        mFmManager.deviceAttached("");
    }

    /**
     * @brief Method to test test_getAvailabilityStatus
     */
    @Test
    public void test_getAvailabilityStatus() {
        mFmManager.getAvailabilityStatus();
    }

    /**
     * @brief Method to test onEisStateChange() function
     */
    @Test
    public void test_onEisStateChange() {
        mFmManager.onEisStateChange(EISState.Abnormal);
        Whitebox.setInternalState(mFmManager, "mSourceNotifications", mSourceNotifications);
        mFmManager.onEisStateChange(EISState.Abnormal);
    }

    /**
     * @brief Method to test stop method
     */
    @Test
    public void test_stop() throws Exception {
        mFmManager.stop(1);
        setPrivateField("mSourceNotifications", mSourceNotifications);
        mFmManager.stop(1);
        Whitebox.setInternalState(mFmManager, "mRadioServiceInterface", mRadioServiceInterface);
        doThrow(RemoteException.class).when(mRadioServiceInterface).changeWaveBand(RadioConstants.Band.NONE, 1);
        mFmManager.stop(1);
    }
}