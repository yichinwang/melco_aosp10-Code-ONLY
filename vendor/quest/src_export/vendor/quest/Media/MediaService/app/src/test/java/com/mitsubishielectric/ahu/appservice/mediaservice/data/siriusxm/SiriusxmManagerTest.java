/**
 * @file        SiriusxmManagerTest.java
 * @brief       This file contains implementation of SiriusxmManager class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Sumesh S S
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.siriusxm;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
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
 * @brief This class contains Test cases for all methods of  SiriusxmManager class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, ISiriusxmServiceInterface.Stub.class, SiriusxmManager.class})
public class SiriusxmManagerTest {

    /**
     * Instance of SourceStateInfo
     */
    @Mock
    SourceStateInfo mSourceStateInfo;

    /**
     * Instance of ISourceNotifications
     */
    @Mock
    ISourceNotifications mSourceNotifications;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of IServiceConnection
     */
    @Mock
    IServiceConnection mServiceConnection;

    /**
     * Instance of SiriusxmManager
     */
    SiriusxmManager mSiriusxmManager;

    /**
     * variable of mConnectionStatus
     */
    private int mConnectionStatus = Constants.ConnectionStatus.NOT_SUPPORTED;

    /**
     * Instance of Context
     */
    @Mock
    Context mContext;

    /**
     * Instance of mSiriusxmServiceInterface
     */
    @Mock
    ISiriusxmServiceInterface mSiriusxmServiceInterface;

    /**
     * Instance of mSiriusxmSyncConnection
     */
    ServiceConnection mSiriusxmSyncConnection;

    /**
     * @brief Method to initialise all object
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(SiriusxmManager.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mSiriusxmManager = new SiriusxmManager();
        Whitebox.setInternalState(mSiriusxmManager, "mSourceStateInfo", mSourceStateInfo);
        Whitebox.setInternalState(mSiriusxmManager, "mConnectionStatus", mConnectionStatus);
        Whitebox.setInternalState(mSiriusxmManager, "mSourceNotifications", mSourceNotifications);
        Whitebox.setInternalState(mSiriusxmManager, "mServiceConnection", mServiceConnection);
        Whitebox.setInternalState(mSiriusxmManager, "mSiriusxmServiceInterface", mSiriusxmServiceInterface);
        mSiriusxmSyncConnection = Whitebox.getInternalState(mSiriusxmManager, "mSiriusxmSyncConnection");
    }

    /**
     * @brief Testcase for getConnectionStatus method
     */
    @Test
    public void testGetConnectionStatus() throws Exception {
        int result = mSiriusxmManager.getConnectionStatus(mContext);
        Assert.assertEquals(mConnectionStatus, result);
    }

    /**
     * @brief Testcase for getCurrentAlbumArt method
     */
    @Test
    public void testGetCurrentAlbumArt() throws Exception {
        String result = mSiriusxmManager.getCurrentAlbumArt();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Testcase for forceStopService method
     */
    @Test
    public void test_forceStopService() {
        mSiriusxmManager.forceStopService();
    }

    /**
     * @brief Testcase for GetCurrentTrackInfo method
     */
    @Test
    public void testGetCurrentTrackInfo() throws Exception {
        TrackInfo result = mSiriusxmManager.getCurrentTrackInfo();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Testcase for init method
     */
    @Test
    public void testinit() throws Exception {
        mSiriusxmManager.init(mContext, mServiceConnection);

    }

    /**
     * @brief Testcase for stop method
     */
    @Test
    public void teststop() throws Exception {
        mSiriusxmManager.stop();
        Whitebox.setInternalState(mSiriusxmManager, "mSiriusxmServiceInterface", (Object[]) null);
        mSiriusxmManager.stop();
        doThrow(RemoteException.class).when(mSiriusxmServiceInterface).changeSource(Constants.SourceType.NONE);
        mSiriusxmManager.stop();
    }

    /**
     * @brief Testcase for play method
     */
    @Test
    public void testPlay() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        when(mSiriusxmServiceInterface).thenReturn(null);
        mSiriusxmManager.play();
        when(ISiriusxmServiceInterface.Stub.asInterface(iBinder)).thenReturn(mSiriusxmServiceInterface);
        mSiriusxmManager.play();
        doThrow(RemoteException.class).when(mSiriusxmServiceInterface).setAudioState(SiriusxmConstants.AudioState.AUDIO_STATUS_PLAY);
        mSiriusxmManager.play();
        when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.EIS_STATE_ABNORMAL);
        mSiriusxmManager.play();
    }

    /**
     * @brief Testcase for play method
     */
    @Test
    public void test_pause() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        mSiriusxmManager.pause();
        when(ISiriusxmServiceInterface.Stub.asInterface(iBinder)).thenReturn(mSiriusxmServiceInterface);
        doThrow(RemoteException.class).when(mSiriusxmServiceInterface)
                .setAudioState(SiriusxmConstants.AudioState.AUDIO_STATUS_PAUSE);
        mSiriusxmManager.pause();
    }

    /**
     * @brief Testcase for start method
     */
    @Test
    public void test_start() throws Exception {
        mSiriusxmManager.start(mSourceNotifications);
    }

    /**
     * @brief Testcase for getAvailabilityStatus method
     */
    @Test
    public void test_getAvailabilityStatus() throws Exception {
        mSiriusxmManager.getAvailabilityStatus();
    }

    /**
     * @brief Testcase for getErrorStatus method
     */
    @Test
    public void test_getErrorStatus() throws Exception {
        mSiriusxmManager.getErrorStatus();
    }

    /**
     * @brief Testcase for getIndexingStatus method
     */
    @Test
    public void test_getIndexingStatus() throws Exception {
        mSiriusxmManager.getIndexingStatus();
    }

    /**
     * @brief Testcase for getSourceBrowse method
     */
    @Test
    public void test_getSourceBrowse() throws Exception {
        mSiriusxmManager.getSourceBrowse();
    }

    /**
     * @brief Testcase for getShuffleStatus method
     */
    @Test
    public void test_getShuffleStatus() throws Exception {
        mSiriusxmManager.getShuffleStatus();
    }

    /**
     * @brief Testcase for getPlayStatus method
     */
    @Test
    public void test_getPlayStatus() throws Exception {
        mSiriusxmManager.getPlayStatus();
    }

    /**
     * @brief Testcase for resume method
     */
    @Test
    public void test_resume() throws Exception {
        mSiriusxmManager.resume();
    }

    /**
     * @brief Testcase for getCurrentSource method
     */
    @Test
    public void test_getCurrentSource() throws Exception {
        mSiriusxmManager.getCurrentSource();
    }

    /**
     * @brief Testcase for setShuffleStatus method
     */
    @Test
    public void test_setShuffleStatus() throws Exception {
        mSiriusxmManager.setShuffleStatus(1);
    }

    /**
     * @brief Testcase for setRepeatStatus method
     */
    @Test
    public void test_setRepeatStatus() throws Exception {
        mSiriusxmManager.setRepeatStatus(1);
    }

    /**
     * @brief Testcase for jumpToPosition method
     */
    @Test
    public void test_jumpToPosition() throws Exception {
        mSiriusxmManager.jumpToPosition(1);
    }

    /**
     * @brief Testcase for skip method
     */
    @Test
    public void test_skip() throws Exception {
        mSiriusxmManager.skip(1, 1);
    }

    /**
     * @brief Testcase for seek method
     */
    @Test
    public void test_seek() throws Exception {
        mSiriusxmManager.seek(mock(SeekInfo.class));
    }

    /**
     * @brief Testcase for getRepeatStatus method
     */
    @Test
    public void test_getRepeatStatus() throws Exception {
        mSiriusxmManager.getRepeatStatus();
    }

    /**
     * @brief Testcase for getDeviceName method
     */
    @Test
    public void test_getDeviceName() throws Exception {
        mSiriusxmManager.getDeviceName();
    }

    /**
     * @brief Testcase for updateElapsedTimeToDb method
     */
    @Test
    public void test_updateElapsedTimeToDb() throws Exception {
        mSiriusxmManager.updateElapsedTimeToDb();
    }

    /**
     * @brief Testcase for deviceAttached method
     */
    @Test
    public void test_deviceAttached() throws Exception {
        mSiriusxmManager.deviceAttached("");
    }

    /**
     * @brief Testcase for deviceDetached method
     */
    @Test
    public void test_deviceDetached() throws Exception {
        mSiriusxmManager.deviceDetached("");
    }

    /**
     * @brief Testcase for getSourceStateInfo method
     */
    @Test
    public void test_getSourceStateInfo() throws Exception {
        mSiriusxmManager.getSourceStateInfo();
    }

    /**
     * @brief Testcase for onEisStateChange method
     */
    @Test
    public void test_onEisStateChange() throws Exception {
        mSiriusxmManager.onEisStateChange(EISState.Abnormal);
    }

    /**
     * @brief Test case for onServiceConnected method
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        ComponentName componentName = mock(ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        when(ISiriusxmServiceInterface.Stub.asInterface(iBinder)).thenReturn(mSiriusxmServiceInterface);
        mSiriusxmSyncConnection.onServiceConnected(componentName, iBinder);
        Whitebox.invokeMethod(mSiriusxmSyncConnection,
                "onServiceConnected", mock(ComponentName.class), mock(IBinder.class));
    }

    /**
     * @brief Test case for onServiceConnected method
     */
    @Test
    public void test_onServiceDisConnected() throws Exception {
        ComponentName componentName = mock(ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        when(ISiriusxmServiceInterface.Stub.asInterface(iBinder)).thenReturn(mSiriusxmServiceInterface);
        mSiriusxmSyncConnection.onServiceDisconnected(componentName);
        ServiceConnection connection = Whitebox.getInternalState(mSiriusxmManager, "mSiriusxmSyncConnection");
        connection.onServiceConnected(mock(ComponentName.class), mock(IBinder.class));
    }

    /**
     * @brief Private Method used to initialize the data members in mSiriusxmManager class
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mSiriusxmManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mSiriusxmManager, value);
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mSiriusxmManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param classType class type variable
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
}

