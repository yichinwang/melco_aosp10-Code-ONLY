/**
 * @file        AmManagerTest.java
 * @brief       This file contains the Junit test cases for AmManager class.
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
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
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
 * @brief Class contains the JUnit test cases for AmManager class.
 * All the test cases for methods in the AmManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, IRadioServiceInterface.Stub.class})
public class AmManagerTest {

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
     * Instance of AmManager.
     */
    AmManager mAmManager;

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
        Field privateField = mAmManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mAmManager, value);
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
        mAmManager = new AmManager();
        mIRadioServiceInterface = mock(IRadioServiceInterface.Stub.class);
        PowerMockito.mockStatic(IRadioServiceInterface.Stub.class);
    }

    /**
     * @brief Test case for GetConnectionStatus method
     */
    @Test
    public void testGetConnectionStatus() throws Exception {
        int result = mAmManager.getConnectionStatus(null);
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Test case for GetCurrentAlbumArt method
     */
    @Test
    public void testGetCurrentAlbumArt() throws Exception {
        String result = mAmManager.getCurrentAlbumArt();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test case for GetCurrentTrackInfo method
     */
    @Test
    public void testGetCurrentTrackInfo() throws Exception {
        TrackInfo result = mAmManager.getCurrentTrackInfo();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test case for Init method
     */
    @Test
    public void testInit() throws Exception {
        mServiceConnection = mock(IServiceConnection.class);
        mAmManager.init(mContext, mServiceConnection);
    }

    /**
     * @brief Test case for Init method
     */
    @Test
    public void testDestroy() throws Exception {
        mServiceConnection = mock(IServiceConnection.class);
        mAmManager.destroy();
        setPrivateField("mContext", mContext);
        setPrivateField("mServiceConnection", mServiceConnection);
        mAmManager.destroy();
    }

    /**
     * @brief Test case for start method
     */
    @Test
    public void teststart() throws Exception {
        mServiceConnection = mock(IServiceConnection.class);
        mAmManager.start(mSourceNotifications);
        setPrivateField("mRadioServiceInterface", mRadioServiceInterface);
        mAmManager.start(mSourceNotifications);
    }

    /**
     * @brief Test case for stop method
     */
    @Test
    public void teststop() throws Exception {
        mAmManager.stop();
        setPrivateField("mRadioServiceInterface", mRadioServiceInterface);
        mAmManager.stop();
    }

    /**
     * @brief Test case for play method
     */
    @Test
    public void testPlay() throws Exception {
        mAmManager.play();
        setPrivateField("mRadioServiceInterface", mRadioServiceInterface);
        mAmManager.play();
        when(mSourceStateInfo.getSourceStatus()).thenReturn(5);
        setPrivateField("mSourceStateInfo", mSourceStateInfo);
        mAmManager.play();
    }

    /**
     * @brief Test case for pause method
     */
    @Test
    public void testPause() throws Exception {
        mAmManager.pause();
        setPrivateField("mRadioServiceInterface", mRadioServiceInterface);
        mAmManager.pause();
        Whitebox.setInternalState(mAmManager, "mRadioServiceInterface", mRadioServiceInterface);
        doThrow(RemoteException.class).when(mRadioServiceInterface).setAudioState(RadioConstants.AudioState.AUDIO_STATUS_PAUSE);
        mAmManager.pause();
    }

    /**
     * @brief Test case for onServiceConnected method
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        Field mRadioSyncConnection = mAmManager.getClass().getDeclaredField("mRadioSyncConnection");
        mRadioSyncConnection.setAccessible(true);
        Object obj = mRadioSyncConnection.get(mAmManager);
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
        Field mRadioSyncConnection = mAmManager.getClass().getDeclaredField("mRadioSyncConnection");
        mRadioSyncConnection.setAccessible(true);
        Object obj = mRadioSyncConnection.get(mAmManager);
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
        Field mRadioMediaCallback = mAmManager.getClass().getDeclaredField("mRadioMediaCallback");
        mRadioMediaCallback.setAccessible(true);
        Object obj = mRadioMediaCallback.get(mAmManager);
        Method onRequestBandChange = obj.getClass().getDeclaredMethod("onRequestBandChange", int.class);
        onRequestBandChange.setAccessible(true);
        onRequestBandChange.invoke(obj, 1);

    }

    /**
     * @brief Test case for run() in mRadioStartRunnable object
     */
    @Test
    public void testRun() throws Exception {
        Field mRadioStartRunnable = mAmManager.getClass().getDeclaredField("mRadioStartRunnable");
        mRadioStartRunnable.setAccessible(true);
        Object obj = mRadioStartRunnable.get(mAmManager);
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
        Field mRadioPlayRunnable = mAmManager.getClass().getDeclaredField("mRadioPlayRunnable");
        mRadioPlayRunnable.setAccessible(true);
        Object obj = mRadioPlayRunnable.get(mAmManager);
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
        mAmManager.getCurrentAlbumArt();
    }

    /**
     * @brief Method to get current playing track info.
     */
    @Test
    public void getCurrentTrackInfo() {
        mAmManager.getCurrentTrackInfo();
    }

    /**
     * @brief Function to get current source state info
     */
    @Test
    public void getSourceStateInfo() {
        mAmManager.getSourceStateInfo();
    }

    /**
     * @brief Function to get current indexing status
     */
    @Test
    public void getIndexingStatus() {
        mAmManager.getIndexingStatus();
    }

    /**
     * @brief Function to get current error status
     */
    @Test
    public void test_getErrorStatus() {
        mAmManager.getErrorStatus();
    }

    /**
     * @brief Function to get shuffle status
     */
    @Test
    public void test_getShuffleStatus() {
        mAmManager.getShuffleStatus();
    }

    /**
     * @brief Function to forceStopService
     */
    @Test
    public void test_forceStopService() {
        mAmManager.forceStopService();
    }

    /**
     * @brief Function to resume action
     */
    @Test
    public void test_resume() throws Exception {
        mAmManager.resume();
        setPrivateField("mRadioServiceInterface", mRadioServiceInterface);
        mAmManager.resume();
        Whitebox.setInternalState(mAmManager, "mRadioServiceInterface", mRadioServiceInterface);
        doThrow(RemoteException.class).when(mRadioServiceInterface).setAudioState(RadioConstants.AudioState.AUDIO_STATUS_RESUME);
        mAmManager.resume();
    }

    /**
     * @brief Function to mute radio action
     */
    @Test
    public void test_radioMute() throws Exception {
        mAmManager.radioMute(1);
        setPrivateField("mRadioServiceInterface", mRadioServiceInterface);
        mAmManager.radioMute(1);
        Whitebox.setInternalState(mAmManager, "mRadioServiceInterface", mRadioServiceInterface);
        doThrow(RemoteException.class).when(mRadioServiceInterface).setAudioState(RadioConstants.AudioState.AUDIO_STATUS_PAUSE_BY_MUTE);
        mAmManager.radioMute(1);
    }

    /**
     * @brief Function to set shuffle status
     */
    @Test
    public void test_setShuffleStatus() {
        mAmManager.setRepeatStatus(1);
    }

    /**
     * @brief Function to get repeat status
     */
    @Test
    public void test_getRepeatStatus() {
        mAmManager.getRepeatStatus();
    }

    /**
     * @brief Method to get Device name
     */
    @Test
    public void test_getDeviceName() {
        mAmManager.getDeviceName();
    }

    /**
     * @brief Function to set repeat status
     */
    @Test
    public void test_setRepeatStatus() {
        mAmManager.setRepeatStatus(1);
    }

    /**
     * @brief Function that provides seek info
     */
    @Test
    public void test_seek() {
        mAmManager.seek(null);
    }

    /**
     * @brief Test case for getCurrentSource method
     */
    @Test
    public void test_getCurrentSource() {
        mAmManager.getCurrentSource();
    }

    /**
     * @brief Test case for getPlayStatus method
     */
    @Test
    public void test_getPlayStatus() {
        mAmManager.getPlayStatus();
    }

    /**
     * @brief Test case for jumpToPosition method
     */
    @Test
    public void test_jumpToPosition() {
        mAmManager.jumpToPosition(1);
    }

    /**
     * @brief Test case for skip method
     */
    @Test
    public void test_skip() {
        mAmManager.skip(1, 1);
    }

    /**
     * @brief Test case for updateElapsedTimeToDb method
     */
    @Test
    public void test_updateElapsedTimeToDb() {
        mAmManager.updateElapsedTimeToDb();
    }

    /**
     * @brief Test case for getSourceBrowse method
     */
    @Test
    public void test_getSourceBrowse() {
        mAmManager.getSourceBrowse();
    }

    /**
     * @brief Test case for deviceDetached method
     */
    @Test
    public void test_deviceDetached() {
        mAmManager.deviceDetached("");
    }

    /**
     * @brief Test case for deviceAttached method
     */
    @Test
    public void test_deviceAttached() {
        mAmManager.deviceAttached("");
    }

    /**
     * @brief Test case for getAvailabilityStatus method
     */
    @Test
    public void test_getAvailabilityStatus() {
        mAmManager.getAvailabilityStatus();
    }

    /**
     * @brief Test case for stop method
     */
    @Test
    public void test_stop() throws Exception {
        mAmManager.stop(1);
        setPrivateField("mSourceNotifications", mSourceNotifications);
        mAmManager.stop(1);
        Whitebox.setInternalState(mAmManager, "mRadioServiceInterface", mRadioServiceInterface);
        doThrow(RemoteException.class).when(mRadioServiceInterface).changeWaveBand(RadioConstants.Band.NONE, 1);
        mAmManager.stop(1);
    }

    /**
     * @brief Test case for onEisStateChange method
     */
    @Test
    public void test_onEisStateChange() {
        mAmManager.onEisStateChange(EISState.Abnormal);
        Whitebox.setInternalState(mAmManager, "mSourceNotifications", mSourceNotifications);
        mAmManager.onEisStateChange(EISState.Abnormal);
    }
}