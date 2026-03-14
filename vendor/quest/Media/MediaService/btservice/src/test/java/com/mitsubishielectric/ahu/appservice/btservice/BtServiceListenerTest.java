/**
 * @file BtServiceListenerTest.java
 * @brief This file contains the Junit test cases for BtServiceListener class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.btservice;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothAvrcpController;
import android.bluetooth.BluetoothAvrcpPlayerSettings;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.session.PlaybackState;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.PlaybackStateCompat;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.ErrorStatus.NO_ERROR;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Class contains the JUnit test cases for BtServiceListener class.
 * All the test cases for methods in the BtServiceListener is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        TextUtils.class, BluetoothAvrcpPlayerSettings.class})
public class BtServiceListenerTest {

    private static final int ERROR_OPERATION_CODE_PASS_THROUGH_COMMAND = 0x7c;
    private static final int ERROR_OPERATION_CODE_SET_PLAYER_SETTINGS = 0x00;
    private static final int ERROR_OPERATION_CODE_BROWSE_PLAYER = 0xFF;
    private static final int ERROR_EXTRA_ID_SET_PLAYER_SETTINGS = 0x14;
    private static final int ERROR_EXTRA_ID_PLAY_ITEM = 0x74;
    private static final int ERROR_EXTRA_ID_SEARCH = 0x80;
    private static final int ERROR_EXTRA_ID_CHANGE_PATH = 0x72;
    private static final int ERROR_EXTRA_ID_FOLDER_ITEM = 0x71;
    private static final int ERROR_STATUS_FILE_NOT_FOUND = 0x09;
    private static final int ERROR_STATUS_FILE_NOT_SUPPORTED = 0x0d;

    /**
     * Member variable for holding the instance of BtServiceInterface.
     */
    private BtServiceListener mBtServiceListener;

    /**
     * Member variable for holding the value of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for holding the instance of IBtServiceNotification.
     */
    @Mock
    private IBtServiceNotification mBtServiceNotification;

    /**
     * Member variable for holding the instance of BroadcastReceiver.
     */
    @Mock
    private BroadcastReceiver mBtReceiver;

    /**
     * Member variable for holding the instance of IntentFilter.
     */
    @Mock
    private IntentFilter mFilter;

    /**
     * Member variable for holding instance of TrackInfo.
     */
    @Mock
    private TrackInfo mTrackInfo;

    /**
     * Member variable for holding instance of PlaybackState.
     */
    @Mock
    private PlaybackStateCompat mPlaybackState;

    /**
     * Member variable for holding instance of MediaMetadata.
     */
    @Mock
    private MediaMetadataCompat mMetadata;

    /**
     * Member variable for holding instance of mediacommoninterface.MediaMetaData .
     */
    @Mock
    com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData mMediaMetaData;

    private BtServiceManager mBtServiceManager;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() {
        PowerMockito.mockStatic(TextUtils.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(BluetoothAvrcpPlayerSettings.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mBtServiceListener = BtServiceListener.getBtServiceListener();
        mBtServiceManager = mock(BtServiceManager.class);
        Whitebox.setInternalState(mBtServiceListener, "mBtServiceManager", mBtServiceManager);
        mBtReceiver = Whitebox.getInternalState(mBtServiceListener, "mBtReceiver");
        Whitebox.setInternalState(mBtServiceListener, "mTrackInfo", mTrackInfo);
        Whitebox.setInternalState(mBtServiceListener, "mMediaMetaData", mMediaMetaData);
        Whitebox.setInternalState(mBtServiceListener, "mContext", mContext);
        Whitebox.setInternalState(mBtServiceListener, "mBtServiceNotification", mBtServiceNotification);
    }

    /**
     * @brief Test case for onReceive method
     */
    @Test
    public void test_onReceive() throws Exception {
        Field mMediaBrowserConnectionCallback = mBtServiceListener.getClass().getDeclaredField("mBtReceiver");
        mMediaBrowserConnectionCallback.setAccessible(true);
        Object obj = mMediaBrowserConnectionCallback.get(mBtServiceListener);
        Method onReceive = obj.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        BluetoothProfile bluetoothProfile = mock(BluetoothProfile.class);
        onReceive.setAccessible(true);
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn(Constants.AvrcpBroadcast.ACTION_BROWSE_CONNECTION_STATE_CHANGED, Constants.AvrcpBroadcast.ACTION_PLAYER_SETTING,
                Constants.AvrcpBroadcast.ACTION_NOW_PLAYING_CHANGED, Constants.AvrcpBroadcast.ACTION_ADDRESS_PLAYER_CHANGED,
                Constants.AvrcpBroadcast.ACTION_AVAIL_PLAYER_CHANGED, Constants.AvrcpBroadcast.ACTION_CUR_TRACK_CHANGED, Constants.AvrcpBroadcast.ACTION_UID_COUNTER_CHANGED
                , Constants.A2dpActionCommands.ACTION_CUSTOM_ACTION_RESULT, Constants.AvrcpBroadcast.ACTION_ERROR_STATUS_CODE, Constants.AvrcpBroadcast.ACTIVE_DEVICE_CHANGED);

        for (int i = 0; i < 10; i++) {
            try {
                onReceive.invoke(obj, mContext, intent);
            } catch (Exception ex) {
            }
        }
    }

    /**
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     * @brief Method to test init
     */
    @Test
    public void test_init() throws NoSuchFieldException, IllegalAccessException {
        mBtServiceListener.init(mBtServiceNotification);
        Object btServiceNotification = Whitebox.getInternalState(mBtServiceListener, "mBtServiceNotification");
        assertEquals(btServiceNotification, mBtServiceNotification);
    }

    /**
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     * @brief Method to test reset value
     */
    @Test
    public void test_resetValues() throws NoSuchFieldException, IllegalAccessException {
        Field field = getReflectPrivateField("mTotalTackCount");
        mBtServiceListener.resetValues();
        int totalTackCount = (int) field.get(mBtServiceListener);
        assertEquals(Constants.DEFAULT_INT_VALUE_ZERO, totalTackCount);
    }

    /**
     * @brief Method for testing getBtServiceListener.
     */
    @Test
    public void test_getBtServiceListener() {
        BtServiceListener.getBtServiceListener();
    }

    /**
     * @brief Method for testing getBtServiceListener.
     */
    @Test
    public void test_registerForBroadcastEvents() {
        mBtServiceListener.registerForBroadcastEvents(mContext);
        verify(mContext).registerReceiver(any(BroadcastReceiver.class), ArgumentMatchers.<IntentFilter>any());
    }

    /**
     * @brief Method for testing getCurrentTrackData.
     */
    @Test
    public void test_getCurrentTrackData() throws NoSuchFieldException, IllegalAccessException {
        Field field = getReflectPrivateField("mTrackInfo");
        TrackInfo trackInfo = (TrackInfo) field.get(mBtServiceListener);
        mBtServiceListener.getCurrentTrackData();
        assertEquals(mTrackInfo, trackInfo);
    }

    /**
     * @brief Method for testing getPlayStatus.
     */
    @Test
    public void test_getPlayStatus() throws NoSuchFieldException, IllegalAccessException {
        getReflectPrivateField("mPlayStatus").set(mBtServiceListener, true);
        mBtServiceListener.getPlayStatus();
        assertEquals(true, mBtServiceListener.getPlayStatus());
    }

    /**
     * @brief Method for testing onPlaybackStateChanged to playing.
     */
    @Test
    public void test_onPlaybackStateChanged_Playing() {
        Whitebox.setInternalState(mBtServiceListener, "mPlayStatus", false);
        Mockito.when(mPlaybackState.getState()).thenReturn(PlaybackState.STATE_PLAYING);
        mBtServiceListener.onPlaybackStateChanged(mPlaybackState);
        Mockito.verify(mBtServiceNotification, atLeastOnce()).notifyPlayStatus(Constants.PlayStatus.PLAY);
    }

    /**
     * @brief Method for testing onPlaybackStateChanged to pause.
     */
    @Test
    public void test_onPlaybackStateChanged_Paused() throws NoSuchFieldException, IllegalAccessException {
        getReflectPrivateField("mPlayStatus").set(mBtServiceListener, true);
        Mockito.when(mPlaybackState.getState()).thenReturn(PlaybackState.STATE_PAUSED);
        mBtServiceListener.onPlaybackStateChanged(mPlaybackState);
        Mockito.verify(mBtServiceNotification, atLeastOnce()).notifyPlayStatus(Constants.PlayStatus.PAUSE);
    }

    /**
     * @brief Method for testing onMetadataChanged
     */
    @Test
    public void test_onMetadataChanged() {
        mBtServiceListener.onMetadataChanged(null);
        mBtServiceListener.onMetadataChanged(mMetadata);
        mMediaMetaData.setGenre(mMetadata.getString(mMetadata.METADATA_KEY_GENRE));
        Mockito.verify(mMediaMetaData, atLeastOnce())
                .setGenre(mMetadata.getString(mMetadata.METADATA_KEY_GENRE));
        when(mBtServiceManager.getCurrentConnectState())
                .thenReturn(Constants.ConnectionStatus.CONNECTED);
        mBtServiceListener.onMetadataChanged(mMetadata);
    }

    /**
     * @brief Method for testing onQueueChanged
     */
    @Test
    public void test_onQueueChanged() {
        mBtServiceListener.onQueueChanged(null);
    }

    /**
     * @brief Method for testing onQueueTitleChange
     */
    @Test
    public void test_onQueueTitleChange() {
        mBtServiceListener.onQueueTitleChanged(null);
    }

    /**
     * @brief Method for testing onExtrasChanged
     */
    @Test
    public void test_onExtrasChanged() {
        mBtServiceListener.onExtrasChanged(null);
    }

    /**
     * @brief Method for testing onAudioInfoChanged
     */
    @Test
    public void test_onAudioInfoChanged() {
        mBtServiceListener.onAudioInfoChanged(null);
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mBtServiceListener = null;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable : name of the declared variable
     * @return Field : object of the reflection field
     * @throws NoSuchFieldException : Handles unhandled NoSuchFieldException
     */
    private Field getReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mBtServiceListener.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * Method test onRepeatModeChanged.
     */
    @Test
    public void test_onRepeatModeChanged() {
        mBtServiceListener.onRepeatModeChanged(PlaybackStateCompat.REPEAT_MODE_ALL);
    }

    /**
     * Method test onShuffleModeChanged.
     */
    @Test
    public void test_onShuffleModeChanged() {
        mBtServiceListener.onShuffleModeChanged(PlaybackStateCompat.SHUFFLE_MODE_ALL);
        mBtServiceListener.onShuffleModeChanged(PlaybackStateCompat.SHUFFLE_MODE_GROUP);
    }

    /**
     * Method test getPlaybackStopStatus.
     */
    @Test
    public void test_getPlaybackStopStatus() {
        mBtServiceListener.getPlaybackStopStatus();
    }

    /**
     * Method test getErrorStatus.
     */
    @Test
    public void test_getErrorStatus() {
        mBtServiceListener.getErrorStatus();
    }

    /**
     * Method test BtReceiver_ACTION_ADDRESS_PLAYER_CHANGED.
     */
    @Test
    public void test_BtReceiver_ACTION_ADDRESS_PLAYER_CHANGED() {
        Intent intent = mock(Intent.class);
        when(intent.getAction())
                .thenReturn(Constants.AvrcpBroadcast.ACTION_ADDRESS_PLAYER_CHANGED);
        when(mBtServiceManager.getIndexingStatus())
                .thenReturn(mock(MediaIndexingStatus.class));
        mBtReceiver.onReceive(mContext, intent);
    }

    /**
     * Method test BtReceiver_ACTION_ADDRESS_PLAYER_CHANGED.
     */
    @Test
    public void test_BtReceiver_ACTION_STATE_CHANGED() {
        Intent intent = mock(Intent.class);
        when(intent.getAction())
                .thenReturn(BluetoothAdapter.ACTION_STATE_CHANGED);
        when(mBtServiceManager.getIndexingStatus())
                .thenReturn(mock(MediaIndexingStatus.class));
        mBtReceiver.onReceive(mContext, intent);
    }

    /**
     * Method test BtReceiver_ACTION_ADDRESS_PLAYER_CHANGED.
     */
    @Test
    public void test_BtReceiver_ACTION_UIDS_EVENT() {
        Intent intent = mock(Intent.class);
        when(intent.getAction())
                .thenReturn(BluetoothAvrcpController.ACTION_UIDS_EVENT);
        when(mBtServiceManager.getIndexingStatus())
                .thenReturn(mock(MediaIndexingStatus.class));
        mBtReceiver.onReceive(mContext, intent);
        when(intent.getAction())
                .thenReturn("test");
        mBtReceiver.onReceive(mContext, intent);
        when(mBtServiceManager.getIndexingStatus())
                .thenReturn(null);
        mBtReceiver.onReceive(mContext, intent);
    }

    /**
     * Method test onPlaybackStateChanged.
     */
    @Test
    public void test_onPlaybackStateChanged() {
        mBtServiceListener.onPlaybackStateChanged(null);
        Whitebox.setInternalState(mBtServiceListener, "mDuration", "100");
        PlaybackStateCompat state = mock(PlaybackStateCompat.class);
        when(state.getPosition()).thenReturn(-1L);
        when(TextUtils.isEmpty(anyString())).thenReturn(false);
        when(TextUtils.isDigitsOnly(anyString())).thenReturn(true);
        when(state.getState()).thenReturn(PlaybackStateCompat.STATE_FAST_FORWARDING);
        mBtServiceListener.onPlaybackStateChanged(state);
        when(state.getState()).thenReturn(PlaybackStateCompat.STATE_REWINDING);
        mBtServiceListener.onPlaybackStateChanged(state);
        when(state.getState()).thenReturn(PlaybackStateCompat.STATE_STOPPED);
        mBtServiceListener.onPlaybackStateChanged(state);
        Whitebox.setInternalState(mBtServiceListener, "mPlayStatus", true);
        mBtServiceListener.onPlaybackStateChanged(state);
        when(state.getState()).thenReturn(PlaybackStateCompat.STATE_PLAYING);
        Whitebox.setInternalState(mBtServiceListener, "mPlayStatus", true);
        mBtServiceListener.onPlaybackStateChanged(state);
        when(state.getState()).thenReturn(PlaybackStateCompat.STATE_BUFFERING);
        mBtServiceListener.onPlaybackStateChanged(state);
        Whitebox.setInternalState(mBtServiceListener, "mPlayStatus", false);
        when(state.getState()).thenReturn(PlaybackStateCompat.STATE_NONE);
        mBtServiceListener.onPlaybackStateChanged(state);
    }

    /**
     * Method test createMetadata.
     */
    @Test
    public void test_createMetadata() throws Exception {
        Whitebox.invokeMethod(mBtServiceListener, "createMetadata", mMetadata);
        when(mMetadata.getString(anyString())).thenReturn("test");
        Whitebox.invokeMethod(mBtServiceListener, "createMetadata", mMetadata);
        when(mMetadata.getLong(anyString())).thenReturn(100L);
        Whitebox.invokeMethod(mBtServiceListener, "createMetadata", mMetadata);
        when(TextUtils.isEmpty(anyString())).thenReturn(false);
        Whitebox.invokeMethod(mBtServiceListener, "createMetadata", mMetadata);
        when(TextUtils.isDigitsOnly(anyString())).thenReturn(true);
        Whitebox.invokeMethod(mBtServiceListener, "createMetadata", mMetadata);
    }

    /**
     * Method test createMetadata.
     */
    @Test
    public void test_createMetadata_additionalCondition() throws Exception {
        when(mMetadata.getString(anyString())).thenReturn("test");
        when(mMetadata.getLong(anyString())).thenReturn(100L);
        when(TextUtils.isEmpty(anyString())).thenReturn(false);
        when(TextUtils.isDigitsOnly(anyString())).thenReturn(true);
        Whitebox.setInternalState(mBtServiceListener, "mMediaMetaData", mMediaMetaData);
        when(mMediaMetaData.getAlbumName()).thenReturn("test");
        Whitebox.invokeMethod(mBtServiceListener, "createMetadata", mMetadata);
        when(mMediaMetaData.getAlbumSongName()).thenReturn("test");
        Whitebox.invokeMethod(mBtServiceListener, "createMetadata", mMetadata);
        when(mMediaMetaData.getArtist()).thenReturn("test");
        Whitebox.invokeMethod(mBtServiceListener, "createMetadata", mMetadata);
    }

    /**
     * Method test errorUpdates.
     */
    @Test
    public void test_errorUpdates() throws Exception {
        Whitebox.invokeMethod(mBtServiceListener, "errorUpdates",
                ERROR_OPERATION_CODE_PASS_THROUGH_COMMAND, 0, ERROR_STATUS_FILE_NOT_FOUND);
        Whitebox.invokeMethod(mBtServiceListener, "errorUpdates",
                ERROR_OPERATION_CODE_PASS_THROUGH_COMMAND, 0, ERROR_STATUS_FILE_NOT_SUPPORTED);
        Whitebox.invokeMethod(mBtServiceListener, "errorUpdates",
                ERROR_OPERATION_CODE_PASS_THROUGH_COMMAND, 0, Constants.ErrorStatus.NO_ERROR);
        Whitebox.invokeMethod(mBtServiceListener, "errorUpdates",
                ERROR_OPERATION_CODE_PASS_THROUGH_COMMAND, NO_ERROR, 0);
        Whitebox.invokeMethod(mBtServiceListener, "errorUpdates",
                ERROR_OPERATION_CODE_SET_PLAYER_SETTINGS, ERROR_EXTRA_ID_SET_PLAYER_SETTINGS, 0);
        Whitebox.invokeMethod(mBtServiceListener, "errorUpdates",
                ERROR_OPERATION_CODE_SET_PLAYER_SETTINGS, Constants.ErrorStatus.NO_ERROR, 0);
        Whitebox.invokeMethod(mBtServiceListener, "errorUpdates",
                ERROR_OPERATION_CODE_BROWSE_PLAYER, ERROR_EXTRA_ID_CHANGE_PATH, 0);
        Whitebox.invokeMethod(mBtServiceListener, "errorUpdates",
                ERROR_OPERATION_CODE_BROWSE_PLAYER, ERROR_EXTRA_ID_FOLDER_ITEM, 0);
        Whitebox.invokeMethod(mBtServiceListener, "errorUpdates",
                ERROR_OPERATION_CODE_BROWSE_PLAYER, ERROR_EXTRA_ID_SEARCH, 0);
        Whitebox.invokeMethod(mBtServiceListener, "errorUpdates",
                ERROR_OPERATION_CODE_BROWSE_PLAYER, ERROR_EXTRA_ID_PLAY_ITEM, 0);
        Whitebox.invokeMethod(mBtServiceListener, "errorUpdates",
                ERROR_OPERATION_CODE_BROWSE_PLAYER, -1, 0);
        Whitebox.invokeMethod(mBtServiceListener, "errorUpdates",
                -1, -1, 0);
    }

    /**
     * Method test onPlayerSetting.
     */
    @Test
    public void test_onPlayerSetting() throws Exception {
        Intent intent = mock(Intent.class);
        BluetoothAvrcpPlayerSettings bluetoothAvrcpPlayerSettings = mock(BluetoothAvrcpPlayerSettings.class);
        when(intent.getParcelableExtra(Constants.AvrcpBroadcast.EXTRA_PLAYER_SETTING))
                .thenReturn(bluetoothAvrcpPlayerSettings);
        Whitebox.invokeMethod(mBtServiceListener, "onPlayerSetting", intent);
        when(bluetoothAvrcpPlayerSettings.getSettings()).thenReturn(Constants.DEFAULT_INT_VALUE_ZERO);
        Whitebox.invokeMethod(mBtServiceListener, "onPlayerSetting", intent);
        when(bluetoothAvrcpPlayerSettings.getSettings()).thenReturn(5);
        Whitebox.invokeMethod(mBtServiceListener, "onPlayerSetting", intent);
        when(bluetoothAvrcpPlayerSettings.getSettings()).thenReturn(7);
        Whitebox.invokeMethod(mBtServiceListener, "onPlayerSetting", intent);
    }

    /**
     * Method test shuffleStatus.
     */
    @Test
    public void test_shuffleStatus() throws Exception {
        BluetoothAvrcpPlayerSettings playerSettings = mock(BluetoothAvrcpPlayerSettings.class);
        when(playerSettings.getSettingValue(BluetoothAvrcpPlayerSettings.SETTING_SHUFFLE))
                .thenReturn(BluetoothAvrcpPlayerSettings.STATE_ALL_TRACK);
        Whitebox.invokeMethod(mBtServiceListener, "shuffleStatus", playerSettings);
        when(playerSettings.getSettingValue(BluetoothAvrcpPlayerSettings.SETTING_SHUFFLE))
                .thenReturn(BluetoothAvrcpPlayerSettings.STATE_GROUP);
        Whitebox.invokeMethod(mBtServiceListener, "shuffleStatus", playerSettings);
        when(playerSettings.getSettingValue(BluetoothAvrcpPlayerSettings.SETTING_SHUFFLE))
                .thenReturn(BluetoothAvrcpPlayerSettings.STATE_OFF);
        Whitebox.invokeMethod(mBtServiceListener, "shuffleStatus", playerSettings);
        when(playerSettings.getSettingValue(BluetoothAvrcpPlayerSettings.SETTING_SHUFFLE))
                .thenReturn(BluetoothAvrcpPlayerSettings.STATE_ON);
        Whitebox.invokeMethod(mBtServiceListener, "shuffleStatus", playerSettings);
        doThrow(new IllegalStateException()).when(playerSettings).getSettingValue(anyInt());
        Whitebox.invokeMethod(mBtServiceListener, "shuffleStatus", playerSettings);
    }

    /**
     * Method test repeatStatus.
     */
    @Test
    public void test_repeatStatus() throws Exception {
        BluetoothAvrcpPlayerSettings playerSettings = mock(BluetoothAvrcpPlayerSettings.class);
        when(playerSettings.getSettingValue(BluetoothAvrcpPlayerSettings.SETTING_REPEAT))
                .thenReturn(BluetoothAvrcpPlayerSettings.STATE_ALL_TRACK);
        Whitebox.invokeMethod(mBtServiceListener, "repeatStatus", playerSettings);
        when(playerSettings.getSettingValue(BluetoothAvrcpPlayerSettings.SETTING_REPEAT))
                .thenReturn(BluetoothAvrcpPlayerSettings.STATE_GROUP);
        Whitebox.invokeMethod(mBtServiceListener, "repeatStatus", playerSettings);
        when(playerSettings.getSettingValue(BluetoothAvrcpPlayerSettings.SETTING_REPEAT))
                .thenReturn(BluetoothAvrcpPlayerSettings.STATE_SINGLE_TRACK);
        Whitebox.invokeMethod(mBtServiceListener, "repeatStatus", playerSettings);
        when(playerSettings.getSettingValue(BluetoothAvrcpPlayerSettings.SETTING_REPEAT))
                .thenReturn(BluetoothAvrcpPlayerSettings.STATE_OFF);
        Whitebox.invokeMethod(mBtServiceListener, "repeatStatus", playerSettings);
        when(playerSettings.getSettingValue(BluetoothAvrcpPlayerSettings.SETTING_SHUFFLE))
                .thenReturn(BluetoothAvrcpPlayerSettings.STATE_ON);
        Whitebox.invokeMethod(mBtServiceListener, "repeatStatus", playerSettings);
        doThrow(new IllegalStateException()).when(playerSettings).getSettingValue(anyInt());
        Whitebox.invokeMethod(mBtServiceListener, "repeatStatus", playerSettings);
    }

    /**
     * Method test unRegisterBroadCastEvents.
     */
    @Test
    public void test_unRegisterBroadCastEvents() {
        Whitebox.setInternalState(mBtServiceListener, "mContext", mContext);
        mBtServiceListener.unRegisterBroadCastEvents();
        Whitebox.setInternalState(mBtServiceListener, "mContext", (Object) null);
        mBtServiceListener.unRegisterBroadCastEvents();
        Whitebox.setInternalState(mBtServiceListener, "mBtReceiverRegistered", true);
        mBtServiceListener.unRegisterBroadCastEvents();
    }

    /**
     * Method test getCurrentTrackData.
     */
    @Test
    public void test_getCurrentTrackData_nullListener() {
        Whitebox.setInternalState(mBtServiceListener, "mTrackInfo", (Object) null);
        mBtServiceListener.getCurrentTrackData();
    }
}
