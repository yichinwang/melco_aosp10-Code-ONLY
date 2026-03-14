/**
 * @file        MediaServiceHandlerTest.java
 * @brief       This file contains the Junit test cases for MediaServiceHandler class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data;

import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.factory.SourceFactory;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.UserSettings;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


/**
 * @brief Class contains the JUnit test cases for MediaServiceHandler class.
 * All the test cases for methods in the MediaServiceHandler is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, VehicleFuncServiceManager.class, MediaConfigManager.class,
        SourceFactory.class, MediaServiceManager.class, UserSettings.class, Message.class})
public class MediaServiceHandlerTest {

    private static final String TAG = "MediaService";
    /**
     * Variable is used for instance of MediaServiceHandler class.
     */
    private MediaServiceHandler mMediaServiceHandler;

    /**
     * Mock of MediaServiceManager class.
     */
    private MediaServiceManager mMediaServiceManager;

    /**
     * Mock of MediaServiceManager class.
     */
    @Mock
    private WeakReference<MediaServiceManager> mMediaServiceInstance;

    /**
     * Mock of Message class.
     */
    @Mock
    private Message mMessage;

    /**
     * Mock of MediaServiceManager class.
     */
    @Mock
    private WeakReference<MediaServiceManager> mediaServiceManagerWeakReference;

    /**
     * Mock of IMediaListener class.
     */
    @Mock
    private RemoteCallbackList<IMediaListener> mediaListenerRemoteCallbackList;

    /**
     * Mock of IMediaListener class.
     */
    @Mock
    IMediaListener mediaListener;

    /**
     * @brief Method to set up USB1 Device List Handler
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        PowerMockito.mockStatic(MediaServiceManager.class);
        PowerMockito.mockStatic(Message.class);
        mMediaServiceManager = PowerMockito.mock(MediaServiceManager.class);
        when(MediaServiceManager.getMediaServiceManager()).thenReturn(mMediaServiceManager);
        MockitoAnnotations.initMocks(this);
        try {
            setPrivateField("mediaServiceManagerWeakReference", mediaServiceManagerWeakReference);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, TAG, e.getMessage());
        }
        mMediaServiceHandler = new MediaServiceHandler(mMediaServiceManager);
        when(mMediaServiceManager.beginBroadcast()).thenReturn(1);
        when(mMediaServiceManager.getCallbackList()).thenReturn(mediaListenerRemoteCallbackList);
        when(mediaListenerRemoteCallbackList.getBroadcastItem(anyInt())).thenReturn(mediaListener);
        when(mMediaServiceInstance.get()).thenReturn(mMediaServiceManager);
        Whitebox.setInternalState(mMediaServiceHandler, "mMediaServiceInstance", mMediaServiceInstance);
    }

    /**
     * @brief Method to test handle mMessage on notify track change..
     */
    @Test
    public void test_handleMessage_notifyTrackChange() throws Exception {
        mMessage.what = Constants.AIDL_NOTIFY_TRACK_CHANGE;
        mMediaServiceHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test handle mMessage on notify source change.
     */
    @Test
    public void test_handleMessage_notifySourceChange() {
        when(mMediaServiceManager.beginBroadcast()).thenReturn(4);
        mMessage.what = Constants.AIDL_NOTIFY_SOURCE_CHANGE_REQUESTED;
        mMessage.obj = Constants.PlayStatus.FFWD;
        mMediaServiceHandler.handleMessage(mMessage);
        verify(mMediaServiceManager, times(4)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notify indexing status.
     */
    @Test
    public void test_handleMessage_notifyIndexingStatus() {
        when(mMediaServiceManager.beginBroadcast()).thenReturn(4);
        mMessage.what = Constants.AIDL_NOTIFY_INDEXING_STATUS;
        mMediaServiceHandler.handleMessage(mMessage);
        verify(mMediaServiceManager, times(4)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notify progress update.
     */
    @Test
    public void test_handleMessage_notifyProgressUpdate() {
        when(mMediaServiceManager.beginBroadcast()).thenReturn(4);
        mMessage.what = Constants.AIDL_NOTIFY_PROGRESS_UPDATE;
        mMediaServiceHandler.handleMessage(mMessage);
        verify(mMediaServiceManager, times(4)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notify playstatus.
     */
    @Test
    public void test_handleMessage_notifyPlayStatus() {
        when(mMediaServiceManager.beginBroadcast()).thenReturn(4);
        mMessage.what = Constants.AIDL_NOTIFY_PLAY_STATUS;
        mMessage.obj = Constants.PlayStatus.PLAY;
        mMediaServiceHandler.handleMessage(mMessage);
        verify(mMediaServiceManager, times(4)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notify connection status.
     */
    @Test
    public void test_handleMessage_notifyConnectionStatus() {
        when(mMediaServiceManager.beginBroadcast()).thenReturn(4);
        mMessage.what = Constants.AIDL_NOTIFY_CONNECTION_STATUS;
        mMediaServiceHandler.handleMessage(mMessage);
        verify(mMediaServiceManager, times(4)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on default condition.
     */
    @Test
    public void test_handleMessage_default() {
        when(mMediaServiceManager.beginBroadcast()).thenReturn(4);
        mMessage.what = 100;
        mMediaServiceHandler.handleMessage(mMessage);
        verify(mMediaServiceManager, never()).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notify Source info.
     */
    @Test
    public void test_handleMessage_notifySourceInfo() {
        when(mMediaServiceManager.beginBroadcast()).thenReturn(4);
        mMessage.what = Constants.AIDL_NOTIFY_SOURCE_STATE_INFO;
        mMessage.obj = mock(SourceStateInfo.class);
        mMediaServiceHandler.handleMessage(mMessage);
        verify(mMediaServiceManager, times(4)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notify error status.
     */
    @Test
    public void test_handleMessage_notifyErrorStatus() {
        when(mMediaServiceManager.beginBroadcast()).thenReturn(4);
        mMessage.what = Constants.AIDL_NOTIFY_ERROR_STATUS;
        mMessage.obj = Constants.ErrorStatus.FILE_ERROR;
        mMediaServiceHandler.handleMessage(mMessage);
        verify(mMediaServiceManager, times(4)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notify repeat status.
     */
    @Test
    public void test_handleMessage_notifyRepeatStatus() {
        when(mMediaServiceManager.beginBroadcast()).thenReturn(4);
        mMessage.what = Constants.AIDL_NOTIFY_REPEAT_STATUS;
        mMessage.obj = 1;
        mMediaServiceHandler.handleMessage(mMessage);
        verify(mMediaServiceManager, times(4)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notify shuffle status.
     */
    @Test
    public void test_handleMessage_notifyShuffleStatus() throws Exception {
        mMessage.what = Constants.AIDL_NOTIFY_SHUFFLE_STATUS;
        mMessage.obj = 1;
        mMediaServiceHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test handleMessage
     */
    @Test
    public void test_handleMessage() throws Exception {
        mMessage.what = Constants.AIDL_NOTIFY_CURRENT_TRACK_LIST_ITEMS;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_COVER_ART_PATH;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_FAVORITE_CHANGE;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_DB_ERROR;
        mMessage.obj = false;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_SERVICE_READY;
        mMessage.obj = false;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_DD_JUDGEMENT_STATE;
        mMessage.obj = false;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_PERSONAL_ACCOUNT_CHANGE;
        mMessage.obj = 1;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_BROWSE_LIST_SIZE;
        mMessage.obj = 1;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_MUTE_STATE;
        mMessage.obj = 1;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_CAMERA_STATE;
        mMessage.obj = 1;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_VOLUME_CHANGE;
        mMessage.obj = 1;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_PROJECTION_SOURCE_ACTIVE;
        mMessage.obj = false;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.NOTIFY_CHARACTER_CANDIDATES;
        mMessage.obj = "false";
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_BT_NOW_PLAYING_CHANGE;
        mMessage.obj = "false";
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_TOP_ACTIVITY;
        mMessage.obj = "false";
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_CURRENT_PLAYLIST_CHANGED;
        mMessage.obj = false;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_EMERGENCY_CALL_STATUS;
        mMessage.obj = 1;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_DAB_PRESENCE_CHANGED;
        mMessage.obj = false;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_SOURCE_CHANGE_REQUESTED;
        mMessage.obj = 1;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_A2DP_STATUS;
        mMessage.obj = false;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_LOAD_INITIAL_BROWSE_SCREEN;
        mMessage.obj = false;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_LOCALE_CHANGE;
        mMessage.obj = false;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_MEDIA_HMI_IS_LIVE;
        mMessage.obj = false;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_KEY_SENSE_VOLUME_LIMIT;
        mMessage.obj = false;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_KEY_SENSE_ENTERTAINMENT_MUTE;
        mMessage.obj = false;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_AUTH_STATE_CHANGE;
        mMessage.obj = false;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_ALEXA_PRESENCE_CHANGE;
        mMessage.obj = 1;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_MSP_LOGO_PATH;
        mMessage.obj = "1";
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_CONTROLLER_CHANGED;
        mMessage.obj = mock(ControllerList.class);
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_THUMB_DOWN_STATE;
        mMessage.obj = false;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_THUMB_UP_STATE;
        mMessage.obj = false;
        mMediaServiceHandler.handleMessage(mMessage);

        mMessage.what = Constants.AIDL_NOTIFY_CONFIGURATION_CHANGE;
        mMessage.obj = false;
        mMediaServiceHandler.handleMessage(mMessage);

        doThrow(RemoteException.class).when(mediaListener).notifyConfigurationChange();
        mMediaServiceHandler.handleMessage(mMessage);
        doThrow(IllegalStateException.class).when(mediaListener).notifyConfigurationChange();
        mMediaServiceHandler.handleMessage(mMessage);

    }

    /**
     * @brief Method to test handle mMessage on notify category list items.
     */
    @Test
    public void test_handleMessage_notifyCategoryListItems() {
        when(mMediaServiceManager.beginBroadcast()).thenReturn(4);
        mMessage.what = Constants.AIDL_NOTIFY_CATEGORY_LIST_ITEMS;
        mMediaServiceHandler.handleMessage(mMessage);
        verify(mMediaServiceManager, times(4)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notify folder list items.
     */
    @Test
    public void test_handleMessage_notifyFolderListItems() {
        when(mMediaServiceManager.beginBroadcast()).thenReturn(4);
        mMessage.what = Constants.AIDL_NOTIFY_FOLDER_LIST_ITEMS;
        mMediaServiceHandler.handleMessage(mMessage);
        verify(mMediaServiceManager, times(4)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notify driver distraction state.
     */
    @Test
    public void test_handleMessage_notifyDdJudgementState() {
        when(mMediaServiceManager.beginBroadcast()).thenReturn(4);
        mMessage.what = Constants.AIDL_NOTIFY_DD_JUDGEMENT_STATE;
        mMediaServiceHandler.handleMessage(mMessage);
        verify(mMediaServiceManager, times(4)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notify notifyBtNowPlayingChanged.
     */
    @Test
    public void test_handleMessage_notifyBtNowPlayingChanged() {
        when(mMediaServiceManager.beginBroadcast()).thenReturn(4);
        mMessage.what = Constants.AIDL_NOTIFY_BT_NOW_PLAYING_CHANGE;
        mMediaServiceHandler.handleMessage(mMessage);
        verify(mMediaServiceManager, times(4)).getCallbackList();
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mMediaServiceHandler = null;
    }

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in MtpInterface class
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mMediaServiceHandler.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mMediaServiceHandler, value);
    }

}