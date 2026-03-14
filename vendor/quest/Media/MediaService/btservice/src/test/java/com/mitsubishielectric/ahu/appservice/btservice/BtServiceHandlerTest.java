/**
 * @file        BtServiceHandlerTest.java
 * @brief       This file contains the Junit test cases for BtServiceHandler class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */
package com.mitsubishielectric.ahu.appservice.btservice;

import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceListener;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaSettingsValues;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static android.bluetooth.BluetoothAvrcpPlayerSettings.TAG;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for BtServiceHandler class.
 * All the test cases for methods in the BtServiceHandler is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        IBtServiceListener.class})
@PowerMockListener(AnnotationEnabler.class)
public class BtServiceHandlerTest {

    /**
     * Member variable for storing the instance of BtServiceHandler.
     */
    private BtServiceHandler mBtServiceHandler;

    /**
     * Member variable for keeping the instance of BtServiceManager.
     */
    private BtServiceManager mBtServiceManager;

    /**
     * Member variable for storing the value of message.
     */
    @Mock
    private Message mMessage;

    /**
     * Member variable for keeping mock week reference of BtServiceManager;
     */
    @Mock
    private WeakReference<BtServiceManager> mBtServiceManagerWeakReference;

    /**
     * Member variable for keeping mock settings callback listeners
     */
    @Mock
    private  RemoteCallbackList<IBtServiceListener> mBtServiceCallbackList;

    /**
     * Member variable for keeping mock IBtServiceListener callback listeners
     */
    @Mock
    IBtServiceListener mIBtServiceListener;



    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        try {
            setPrivateField("mBtServiceManagerWeakReference",mBtServiceManagerWeakReference);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, TAG, e.getMessage());
        }
        mBtServiceManager = mock(BtServiceManager.class);
        when(mBtServiceManager.beginBroadcast()).thenReturn(1);
        when(mBtServiceManager.getCallbackList()).thenReturn(mBtServiceCallbackList);
        when(mBtServiceCallbackList.getBroadcastItem(0)).thenReturn(mIBtServiceListener);
        mBtServiceHandler = new BtServiceHandler(mBtServiceManager);
    }

    /**
     * @brief Method to test handle mMessage on notify track change..
     */
    @Test
    public void test_handleMessage_notifyTrackChange() throws Exception {
        when(mBtServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = Constants.BtAidlTags.NOTIFY_TRACK_CHANGE;
        mBtServiceHandler.handleMessage(mMessage);
        verify(mBtServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notify indexing status.
     */
    @Test
    public void test_handleMessage_notifyIndexingStatus() throws Exception {
        Mockito.when(mBtServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = Constants.BtAidlTags.NOTIFY_INDEXING_STATUS;
        MediaIndexingStatus status = new MediaIndexingStatus(Constants.IndexingStatus.NOT_AVAILABLE, 0);
        mMessage.obj = status;
        mBtServiceHandler.handleMessage(mMessage);
        verify(mBtServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notify progress update.
     */
    @Test
    public void test_handleMessage_notifyProgressUpdate() throws Exception {
        Mockito.when(mBtServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = Constants.BtAidlTags.NOTIFY_PROGRESS_UPDATE;
        mMessage.arg1 = 0;
        mMessage.arg2 = 1;
        mBtServiceHandler.handleMessage(mMessage);
        verify(mBtServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notify playstatus.
     */
    @Test
    public void test_handleMessage_notifyPlayStatus() throws Exception {
        Mockito.when(mBtServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = Constants.BtAidlTags.NOTIFY_PLAY_STATUS;
        mMessage.obj = Constants.PlayStatus.PLAY;
        mBtServiceHandler.handleMessage(mMessage);
        verify(mIBtServiceListener, times(1)).notifyPlayStatus(Constants.PlayStatus.PLAY);
    }

    /**
     * @brief Method to test handle mMessage on notify connection status.
     */
    @Test
    public void test_handleMessage_notifyConnectionStatus() throws Exception {
        Mockito.when(mBtServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = Constants.BtAidlTags.NOTIFY_CONNECTION_STATUS;
        mBtServiceHandler.handleMessage(mMessage);
        verify(mBtServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on default condition.
     */
    @Test
    public void test_handleMessage_default() {
        Mockito.when(mBtServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = 100;
        mBtServiceHandler.handleMessage(mMessage);
        verify(mBtServiceManager, times(1)).beginBroadcast();
    }

    /**
     * @brief Method to test handle mMessage on notify error status.
     */
    @Test
    public void test_handleMessage_notifyErrorStatus() throws Exception {
        Mockito.when(mBtServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = Constants.BtAidlTags.NOTIFY_ERROR_STATUS;
        mMessage.obj = Constants.ErrorStatus.STOP_STATE_ERROR;
        mBtServiceHandler.handleMessage(mMessage);
        verify(mIBtServiceListener, times(1)).notifyError(Constants.ErrorStatus.STOP_STATE_ERROR);
    }

    /**
     * @brief Method to test handle mMessage on notify repeat status.
     */
    @Test
    public void test_handleMessage_notifyRepeatStatus() throws Exception {
        Mockito.when(mBtServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = Constants.BtAidlTags.NOTIFY_REPEAT_STATUS;
        mMessage.obj = 1;
        mBtServiceHandler.handleMessage(mMessage);
        verify(mBtServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notify DB error.
     */
    @Test
    public void test_handleMessage_notifyDbError() throws Exception {
        Mockito.when(mBtServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what =Constants.BtAidlTags.NOTIFY_DB_ERROR;
        mBtServiceHandler.handleMessage(mMessage);
        verify(mBtServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notify shuffle status.
     */
    @Test
    public void test_handleMessage_notifyShuffleStatus() throws Exception {
        Mockito.when(mBtServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = Constants.BtAidlTags.NOTIFY_SHUFFLE_STATUS;
        mMessage.obj = 1;
        mBtServiceHandler.handleMessage(mMessage);
        verify(mIBtServiceListener, times(1)).notifyShuffleStatus(1);
    }

    /**
     * @brief Method to test handle mMessage on notify DB error.
     */
    @Test
    public void test_handleMessage_notifyCategoryListItems() throws Exception {
        Mockito.when(mBtServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what =Constants.BtAidlTags.NOTIFY_CATEGORY_LIST_ITEMS;
        mBtServiceHandler.handleMessage(mMessage);
        verify(mBtServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notify shuffle status.
     */
    @Test
    public void test_handleMessage_notifyFolderListItems() throws Exception {
        Mockito.when(mBtServiceManager.beginBroadcast()).thenReturn(2);
        mMessage.what = Constants.BtAidlTags.NOTIFY_FOLDER_LIST_ITEMS;
        List<BrowseItem> browseItemList = new ArrayList<>();
        browseItemList.add(new BrowseItem("1", "songs", 3));
        browseItemList.add(new BrowseItem("2", "songs", 3));
        mMessage.obj = browseItemList;
        mBtServiceHandler.handleMessage(mMessage);
        mIBtServiceListener.notifyFolderListItems(browseItemList);
        verify(mIBtServiceListener, times(1)).notifyFolderListItems(browseItemList);
    }

    /**
     * @brief Method to test handle mMessage on notifyBtNowPlayingChange.
     */
    @Test
    public void test_handleMessage_notifyBtNowPlayingChange() throws Exception {
        mMessage.what = Constants.BtAidlTags.NOTIFY_BT_NOW_PLAYING_CHANGED;
        mBtServiceHandler.handleMessage(mMessage);
        verify(mBtServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notifyTrackListItem.
     */
    @Test
    public void test_handleMessage_notifyTrackListItem() throws Exception {
        Mockito.when(mBtServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = Constants.BtAidlTags.NOTIFY_TRACK_LIST_ITEMS;
        List<BrowseItem> browseItemList = new ArrayList<>();
        BrowseList browseItems = new BrowseList(Constants.BrowseListType.BROWSE_ORDER_SORTED,
                Constants.BrowseCategory.BROWSE_DEFAULT, browseItemList);
        mMessage.obj = browseItems;
        mBtServiceHandler.handleMessage(mMessage);
        verify(mIBtServiceListener, times(1)).notifyCurrentTrackListItems(browseItems);
    }

    /**
     * @brief Method to test handle mMessage on notifyBtServiceReady.
     */
    @Test
    public void test_handleMessage_notifyBtServiceReady() {
        Mockito.when(mBtServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = Constants.BtAidlTags.NOTIFY_BT_SERVICE_READY;
        mBtServiceHandler.handleMessage(mMessage);
        verify(mBtServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notifyBtNowPlayingChanged.
     */
    @Test
    public void test_handleMessage_notifyBtNowPlayingChanged() throws RemoteException {
        Mockito.when(mBtServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = Constants.BtAidlTags.NOTIFY_BT_NOW_PLAYING_CHANGED;
        mBtServiceHandler.handleMessage(mMessage);
        verify(mIBtServiceListener, times(1)).notifyBtNowPlayingChange();
    }

    /**
     * @brief Method to test handle mMessage on notifyBtNowPlayingChanged.
     */
    @Test
    public void test_handleMessage_notifyEmergencyCallStatus() throws RemoteException {
        Mockito.when(mBtServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = Constants.BtAidlTags.NOTIFY_EMERGENCY_CALL_STATUS;
        mMessage.obj = 2;
        mBtServiceHandler.handleMessage(mMessage);
        verify(mIBtServiceListener, times(1)).notifyEmergencyCallStatus(2);
        mMessage.obj = null;
        mBtServiceHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test handle mMessage on notifyLoadInitialBrowseScreen.
     */
    @Test
    public void test_handleMessage_notifyLoadInitialBrowseScreen() {
        Mockito.when(mBtServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = Constants.BtAidlTags.NOTIFY_LOAD_INITIAL_BROWSE_SCREEN;
        mBtServiceHandler.handleMessage(mMessage);
        verify(mBtServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handleMessage notifyActiveDeviceChange.
     */
    @Test
    public void test_handleMessage_notifyActiveDeviceChange() {
        Mockito.when(mBtServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = Constants.BtAidlTags.NOTIFY_ACTIVE_DEVICE_CHANGE;
        mMessage.obj = "test";
        mBtServiceHandler.handleMessage(mMessage);
        verify(mBtServiceManager, times(1)).getCallbackList();
    }
    
    /**
     * Method test mBtServiceManagerWeakReference.
     */
    @Test
    public void test_mBtServiceManagerWeakReference() {
        mMessage.what = -100;
        mBtServiceHandler.handleMessage(mMessage);
    }
    

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mBtServiceHandler = null;
    }

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in MtpInterface class
     */
    private void setPrivateField( String fieldName, Object value ) throws Exception {
        Field privateField = mBtServiceHandler.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mBtServiceHandler, value);
    }

}