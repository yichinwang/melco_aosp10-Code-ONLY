/**
 * @file        DabManagerTest.java
 * @brief       This file contains the Junit test cases for DabManager class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.radio;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceCallBacks;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static junit.framework.Assert.assertNotNull;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Class contains the JUnit test cases for DabManager class.
 * All the test cases for methods in the DabManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({IRadioServiceInterface.Stub.class, PersonalAccountManager.class, LogUtility.class})
public class DabManagerTest {

    /**
     * Member variable is used for instance of DabManager class.
     */
    private DabManager mDabManager;

    /**
     * Member variable for keeping the mock instance of SourceStateInfo
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Member variable for keeping the mock instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the mock instance of IRadioServiceInterface
     */
    @Mock
    private IRadioServiceInterface mRadioServiceInterface;

    /**
     * Member variable to keep mock instance of IServiceConnection
     */
    @Mock
    private IServiceConnection mServiceConnection;

    /**
     * Member variable to keep mock instance of Context
     */
    @Mock
    private Context mContext;

    /**
     * Member variable to keep mock instance of Context
     */
    @Mock
    PersonalAccountManager mPersonalAccountManager;

    /**
     * Member variable to keep mock instance of ISourceNotifications
     */
    @Mock
    private ISourceNotifications mSourceNotifications;

    /**
     * @brief This method is similar to constructor used for initializations.
     * It will be executed before each test cases
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = Mockito.mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        when(PersonalAccountManager.getInstance()).thenReturn(mPersonalAccountManager);
        mDabManager = new DabManager();
        Whitebox.setInternalState(mDabManager, "mSourceStateInfo", mSourceStateInfo);
        Whitebox.setInternalState(mDabManager, "mSourceNotifications", mSourceNotifications);
        Whitebox.setInternalState(mDabManager, "mServiceConnection", mServiceConnection);
        Whitebox.setInternalState(mDabManager, "mRadioServiceInterface", mRadioServiceInterface);
        Whitebox.setInternalState(mDabManager, "mLogUtility", mLogUtility);
    }

    /**
     * @brief Method to test play() function in normal scenario
     * @throws RemoteException : Exception throws from function setAudioState()
     */
    @Test
    public void test_play_normal() throws RemoteException {
        mDabManager.play();
        Whitebox.setInternalState(mDabManager, "mRadioServiceInterface", (Object[]) null);
        mRadioServiceInterface.setAudioState(RadioConstants.AudioState.AUDIO_STATUS_PLAY);
        verify(mRadioServiceInterface, atLeastOnce()).setAudioState(RadioConstants.AudioState.AUDIO_STATUS_PLAY);
        mDabManager.play();
        Whitebox.setInternalState(mDabManager, "mRadioServiceInterface", (Object[]) null);
        mDabManager.play();
    }

    /**
     * @brief Method to test play() function in abnormal scenario
     */
    @Test
    public void test_play_eis_state_abnormal() {
        when(mSourceStateInfo.getSourceStatus()).
                thenReturn(Constants.SourceState.EIS_STATE_ABNORMAL);
        mDabManager.play();
        verify(mLogUtility, atLeastOnce()).info(MediaServiceLogIds.MEDIA_SRV_DAB_MGR_PLAY_EIS_ABNORMAL_STATE);
    }

    /**
     * @brief Method to test pause() function in normal scenario
     * @throws RemoteException Exception throws from function setAudioState()
     */
    @Test
    public void test_pause_normal() throws RemoteException {
        mDabManager.pause();
        Whitebox.setInternalState(mDabManager, "mRadioServiceInterface", mRadioServiceInterface);
        verify(mRadioServiceInterface, atLeastOnce()).setAudioState(RadioConstants.AudioState.AUDIO_STATUS_PAUSE);
        mDabManager.pause();
        Whitebox.setInternalState(mDabManager, "mRadioServiceInterface", (Object[]) null);
        mDabManager.pause();
        Whitebox.setInternalState(mDabManager, "mRadioServiceInterface", mRadioServiceInterface);
        doThrow(RemoteException.class).when(mRadioServiceInterface).setAudioState(RadioConstants.AudioState.AUDIO_STATUS_PAUSE);
        mDabManager.pause();
    }

    /**
     * @brief Method to test get availability status.
     */
    @Test
    public void test_getAvailabilityStatus() {
        int availabilityStatus = mDabManager.getAvailabilityStatus();
        assertEquals(Constants.AvailabilityStatus.AVAILABLE, availabilityStatus);
    }

    /**
     * @brief Method to test destroy() function
     */
    @Test
    public void test_destroy() {
        mDabManager.destroy();
        verify(mServiceConnection, atLeastOnce()).onServiceDeinitialized(Constants.ServiceType.DAB);
    }

    /**
     * @brief Method to test init() function
     */
    @Test
    public void test_init() {
        mDabManager.init(mContext, mServiceConnection);
    }

    /**
     * @brief Method to test start() function
     * @throws RemoteException Exception throws from function changeWaveBand()
     */
    @Test
    public void test_start() throws RemoteException {
        mDabManager.start(mSourceNotifications);
        Whitebox.setInternalState(mDabManager, "mRadioServiceInterface", (Object[]) null);
        mRadioServiceInterface.changeWaveBand(RadioConstants.Band.BAND_DAB, RadioConstants.CONST_ZERO);
        verify(mRadioServiceInterface, atLeastOnce()).changeWaveBand(RadioConstants.Band.BAND_DAB, RadioConstants.CONST_ZERO);
    }

    /**
     * @brief Method to test start() function under Eis abnormal state
     */
    @Test
    public void test_start_eis_state_abnormal() {
        when(mSourceStateInfo.getSourceStatus()).
                thenReturn(Constants.SourceState.EIS_STATE_ABNORMAL);
        mDabManager.start(mSourceNotifications);
        verify(mLogUtility, atLeastOnce()).info(MediaServiceLogIds.MEDIA_SRV_DAB_MGR_START_EIS_ABNORMAL_STATE);
    }

    /**
     * @brief Method to test stop() function
     * @throws RemoteException Exception throws from function changeWaveBand()
     */
    @Test
    public void test_stop() throws Exception {
        mDabManager.stop(RadioConstants.CONST_ZERO);
        Whitebox.setInternalState(mDabManager, "mRadioServiceInterface", (Object[]) null);
        verify(mRadioServiceInterface, atLeastOnce()).changeWaveBand(RadioConstants.Band.NONE, RadioConstants.CONST_ZERO);
        mDabManager.stop(RadioConstants.CONST_ZERO);
    }

    /**
     * @brief Method to test getSourceStateInfo() function
     */
    @Test
    public void test_getSourceStateInfo() {
        mSourceStateInfo = mDabManager.getSourceStateInfo();
        assertNotNull(mSourceStateInfo);
    }

    /**
     * @brief Method to test getConnectionStatus() function
     */
    @Test
    public void test_getConnectionStatus() {
        assertEquals(Constants.ConnectionStatus.NOT_SUPPORTED, mDabManager.getConnectionStatus(mContext));
    }

    /**
     * @brief Method to test onEisStateChange() function
     */
    @Test
    public void test_onEisStateChange() {
        mDabManager.onEisStateChange(EISState.Abnormal);
    }

    /**
     * @brief Method to test onRequestBandChange for RadioSyncConnection function
     */
    @Test
    public void testOnRequestBandChange() throws Exception {
        Field mRadioMediaCallback = mDabManager.getClass().getDeclaredField("mRadioMediaCallback");
        mRadioMediaCallback.setAccessible(true);
        Object obj = mRadioMediaCallback.get(mDabManager);
        Method onRequestBandChange = obj.getClass().getDeclaredMethod("onRequestBandChange", int.class);
        onRequestBandChange.setAccessible(true);
        onRequestBandChange.invoke(obj, 1);
    }

    /**
     * @brief Method to test onDabPresenceChange for RadioSyncConnection function
     */
    @Test
    public void testOnDabPresenceChange() throws Exception {
        Field mRadioMediaCallback = mDabManager.getClass().getDeclaredField("mRadioMediaCallback");
        mRadioMediaCallback.setAccessible(true);
        Object obj = mRadioMediaCallback.get(mDabManager);
        Method onDabPresenceChange = obj.getClass().getDeclaredMethod("onDabPresenceChange", boolean.class);
        onDabPresenceChange.setAccessible(true);
        onDabPresenceChange.invoke(obj, true);
    }

    /**
     * @brief Method to test onServiceConnected for IRadioMediaCallback function
     */
    @Test
    public void testOnServiceConnected() throws Exception {
        Field mRadioSyncConnection = mDabManager.getClass().getDeclaredField("mRadioSyncConnection");
        mRadioSyncConnection.setAccessible(true);
        Object obj = mRadioSyncConnection.get(mDabManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        onServiceConnected.setAccessible(true);
        IBinder binder = mock(IBinder.class);
        PowerMockito.mockStatic(IRadioServiceInterface.Stub.class);
        when(IRadioServiceInterface.Stub.asInterface(binder)).thenReturn(mRadioServiceInterface);
        onServiceConnected.invoke(obj, null, binder);
    }

    /**
     * @brief Method to test onServiceDisConnected for RadioSyncConnection function
     */
    @Test
    public void testOnServiceDisConnected() throws Exception {
        Field mRadioSyncConnection = mDabManager.getClass().getDeclaredField("mRadioSyncConnection");
        mRadioSyncConnection.setAccessible(true);
        Object obj = mRadioSyncConnection.get(mDabManager);
        Method onServiceDisConnected = obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        onServiceDisConnected.setAccessible(true);
        IBinder binder = mock(IBinder.class);
        ComponentName componentName = mock(ComponentName.class);
        onServiceDisConnected.invoke(obj, componentName);
    }

    /**
     * @brief Method for getting album art
     */
    @Test
    public void getCurrentAlbumArt() {
        mDabManager.getCurrentAlbumArt();
    }

    /**
     * @brief Method to get current playing track info.
     */
    @Test
    public void getCurrentTrackInfo() {
        mDabManager.getCurrentTrackInfo();
    }

    /**
     * @brief Function to get current source state info
     */
    @Test
    public void getSourceStateInfo() {
        mDabManager.getSourceStateInfo();
    }

    /**
     * @brief Function to get current indexing status
     */
    @Test
    public void getIndexingStatus() {
        mDabManager.getIndexingStatus();
    }

    /**
     * @brief Function to get current error status
     */
    @Test
    public void test_getErrorStatus() {
        mDabManager.getErrorStatus();
    }

    /**
     * @brief Function to get shuffle status
     */
    @Test
    public void test_getShuffleStatus() {
        mDabManager.getShuffleStatus();
    }

    /**
     * @brief Function to forceStopService
     */
    @Test
    public void test_forceStopService() {
        mDabManager.forceStopService();
    }

    /**
     * @brief Function to resume action
     */
    @Test
    public void test_resume() throws Exception {
        mDabManager.resume();
        Whitebox.setInternalState(mDabManager, "mRadioServiceInterface", (Object[]) null);
        mDabManager.resume();
        Whitebox.setInternalState(mDabManager, "mRadioServiceInterface", mRadioServiceInterface);
        doThrow(RemoteException.class).when(mRadioServiceInterface).setAudioState(RadioConstants.AudioState.AUDIO_STATUS_RESUME);
        mDabManager.resume();
    }

    /**
     * @brief Function to resume action
     */
    @Test
    public void test_radioMute() throws Exception {
        mDabManager.radioMute(1);
        Whitebox.setInternalState(mDabManager, "mRadioServiceInterface", (Object[]) null);
        mDabManager.radioMute(1);
        Whitebox.setInternalState(mDabManager, "mRadioServiceInterface", mRadioServiceInterface);
        doThrow(RemoteException.class).when(mRadioServiceInterface).setAudioState(RadioConstants.AudioState.AUDIO_STATUS_PAUSE_BY_MUTE);
        mDabManager.radioMute(1);
    }

    /**
     * @brief Function to set shuffle status
     */
    @Test
    public void test_setShuffleStatus() {
        mDabManager.setRepeatStatus(1);
    }

    /**
     * @brief Function to get repeat status
     */
    @Test
    public void test_getRepeatStatus() {
        mDabManager.getRepeatStatus();
    }

    /**
     * @brief Method to get Device name
     */
    @Test
    public void test_getDeviceName() {
        mDabManager.getDeviceName();
    }

    /**
     * @brief Function to set repeat status
     */
    @Test
    public void test_setRepeatStatus() {
        mDabManager.setRepeatStatus(1);
    }

    /**
     * @brief Function that provides seek info
     */
    @Test
    public void test_seek() {
        mDabManager.seek(null);
    }

    /**
     * @brief Method for testing deviceAttached method.
     */
    @Test
    public void test_deviceAttached() {
        mDabManager.deviceAttached("");
    }

    /**
     * @brief Method for testing deviceDetached method.
     */
    @Test
    public void test_deviceDetached() {
        mDabManager.deviceAttached("");
    }

    /**
     * @brief Method for testing skip method.
     */
    @Test
    public void test_skip() {
        mDabManager.skip(1, 1);
    }

    /**
     * @brief Method for testing jumpToPosition method.
     */
    @Test
    public void test_jumpToPosition() {
        mDabManager.jumpToPosition(1);
    }

    /**
     * @brief Method for testing getPlayStatus method.
     */
    @Test
    public void test_getPlayStatus() {
        mDabManager.getPlayStatus();
    }

    /**
     * @brief Method for testing getCurrentSource method.
     */
    @Test
    public void test_getCurrentSource() {
        mDabManager.getCurrentSource();
    }

    /**
     * @brief Method for testing getSourceBrowse method.
     */
    @Test
    public void test_getSourceBrowse() {
        mDabManager.getSourceBrowse();
    }

    /**
     * @brief Method for testing updateElapsedTimeToDb method.
     */
    @Test
    public void test_updateElapsedTimeToDb() {
        mDabManager.updateElapsedTimeToDb();
    }
}