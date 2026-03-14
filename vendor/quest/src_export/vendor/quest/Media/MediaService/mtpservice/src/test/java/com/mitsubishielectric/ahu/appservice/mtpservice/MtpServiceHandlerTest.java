/**
 * @file      MtpServiceHandlerTest.java
 * @brief     This file contains the Junit test cases for MtpServiceHandler class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen P G
 */

package com.mitsubishielectric.ahu.appservice.mtpservice;

import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceListener;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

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
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Class contains the JUnit test cases for MtpServiceHandler class.
 *        All the test cases for methods in the MtpServiceHandler is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class MtpServiceHandlerTest {

    private static final String TAG = "" ;
    /**
     * Variable store mock object of MtpServiceHandler.
     */
    private  MtpServiceHandler mMtpServiceHandler;

    /**
     * Variable store mock object of MtpServiceManager.
     */
    private MtpServiceManager mMtpServiceManager;

    /**
     * Variable store mock object of WeakReference<MtpServiceManager>.
     */
    @Mock
    WeakReference<MtpServiceManager> mMtpServiceManagerWeakReference;

    /**
     * Member variable for keeping mock IBtServiceListener callback listeners
     */
    @Mock
    IMtpServiceListener mIMtpServiceListener;

    /**
     * Member variable for keeping mock settings callback listeners
     */
    @Mock
    private  RemoteCallbackList<IMtpServiceListener> mMTPServiceCallbackList;

    /**
     * Mock of Message class.
     */
    @Mock
    private Message mMessage;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMtpServiceHandler = new MtpServiceHandler(mMtpServiceManager);
        Whitebox.setInternalState(mMtpServiceHandler,"mMtpServiceManagerWeakReference", mMtpServiceManagerWeakReference);
        try {
            setPrivateField("mBtServiceManagerWeakReference",mMtpServiceManagerWeakReference);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, TAG, e.getMessage());
        }
        mMtpServiceManager = mock(MtpServiceManager.class);
        when(mMtpServiceManager.beginBroadcast()).thenReturn(4);
        when(mMtpServiceManager.getCallbackList()).thenReturn(mMTPServiceCallbackList);
        when(mMTPServiceCallbackList.getBroadcastItem(0)).thenReturn(mIMtpServiceListener);
        mMtpServiceHandler = new MtpServiceHandler(mMtpServiceManager);
    }



    /**
     * @brief Method to test handle Message on notify track change.
     */
    @Test
    public void test_handleMessage_notifyTrackChange() {
        when(mMtpServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = MtpServiceConstants.MtpAidlTags.NOTIFY_TRACK_CHANGE;
        mMtpServiceHandler.handleMessage(mMessage);
        verify(mMtpServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle Message on notify progress update.
     */
    @Test
    public void test_handleMessage_notifyProgressUpdate() {
        when(mMtpServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = MtpServiceConstants.MtpAidlTags.NOTIFY_PROGRESS_UPDATE;
        mMtpServiceHandler.handleMessage(mMessage);
        verify(mMtpServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle Message on notify play status.
     */
    @Test
    public void test_handleMessage_notifyPlayStatus() {
        when(mMtpServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = MtpServiceConstants.MtpAidlTags.NOTIFY_PLAY_STATUS;
        mMessage.obj = Constants.PlayStatus.PLAY;
        mMtpServiceHandler.handleMessage(mMessage);
        verify(mMtpServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle Message on notify connection status.
     */
    @Test
    public void test_handleMessage_notifyConnectionStatus() {
        when(mMtpServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = MtpServiceConstants.MtpAidlTags.NOTIFY_CONNECTION_STATUS;
        mMtpServiceHandler.handleMessage(mMessage);
        verify(mMtpServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle Message on notify error status.
     */
    @Test
    public void test_handleMessage_notifyErrorStatus() throws RemoteException {
        Mockito.when(mMtpServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = MtpServiceConstants.MtpAidlTags.NOTIFY_ERROR_STATUS;
        mMessage.obj = Constants.ErrorStatus.STOP_STATE_ERROR;
        mMtpServiceHandler.handleMessage(mMessage);
        verify(mIMtpServiceListener, times(1)).notifyError(Constants.ErrorStatus.STOP_STATE_ERROR);
    }

    /**
     * @brief Method to test handle Message on notify DB error status.
     */
    @Test
    public void test_handleMessage_notifyDbErrorStatus() {
        when(mMtpServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = MtpServiceConstants.MtpAidlTags.NOTIFY_DB_ERROR;
        mMtpServiceHandler.handleMessage(mMessage);
        verify(mMtpServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle Message on notify repeat status.
     */
    @Test
    public void test_handleMessage_notifyRepeatStatus() {
        Mockito.when(mMtpServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = MtpServiceConstants.MtpAidlTags.NOTIFY_REPEAT_STATUS;
        mMessage.obj = 1;
        mMtpServiceHandler.handleMessage(mMessage);
        verify(mMtpServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle Message on notify shuffle status.
     */
    @Test
    public void test_handleMessage_notifyShuffleStatus() {
        Mockito.when(mMtpServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = MtpServiceConstants.MtpAidlTags.NOTIFY_SHUFFLE_STATUS;
        mMessage.obj = 1;
        mMtpServiceHandler.handleMessage(mMessage);
        verify(mMtpServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle Message on notify indexing status.
     */
    @Test
    public void test_handleMessage_notifyIndexingStatus() {
        when(mMtpServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = MtpServiceConstants.MtpAidlTags.NOTIFY_INDEXING_STATUS;
        MediaIndexingStatus status = new MediaIndexingStatus(Constants.IndexingStatus.NOT_AVAILABLE, 0);
        mMessage.obj = status;
        mMtpServiceHandler.handleMessage(mMessage);
        verify(mMtpServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle Message on notify category list items.
     */
    @Test
    public void test_handleMessage_notifyCategoryListItems() {
        when(mMtpServiceManager.beginBroadcast()).thenReturn(4);
        mMessage.what = MtpServiceConstants.MtpAidlTags.NOTIFY_CATEGORY_LIST_ITEMS;
        int listType = Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED;
        int browseCategory = 0;
        List<BrowseItem> browseItemList = new ArrayList<>();
        BrowseItem browseItem = new BrowseItem("a", "a", 1);
        browseItemList.add(browseItem);
        BrowseList browseList = new BrowseList(listType, browseCategory, browseItemList);
        mMessage.obj = browseList;
        try{
            mMtpServiceHandler.handleMessage(mMessage);
        }
        catch (Exception ex){

        }

    }

    /**
     * @brief Method to test handle Message on notify folder list items.
     */
    @Test
    public void test_handleMessage_notifyFolderListItems() throws RemoteException {
        when(mMtpServiceManager.beginBroadcast()).thenReturn(4);
        mMessage.what = MtpServiceConstants.MtpAidlTags.NOTIFY_FOLDER_LIST_ITEMS;
        int listType = Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED;
        int browseCategory = 0;
        List<BrowseItem> browseItemList = new ArrayList<>();
        BrowseItem browseItem = new BrowseItem("a", "a", 1);
        browseItemList.add(browseItem);
        BrowseList browseList = new BrowseList(listType, browseCategory, browseItemList);
        mMessage.obj = browseList;
        try{
            mMtpServiceHandler.handleMessage(mMessage);
        }
        catch (Exception ex){

        }
    }

    /**
     * @brief Method to test handle Message on notify current play list.
     */
    @Test
    public void test_handleMessage_notifyCurrentPlayList() {
        when(mMtpServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = MtpServiceConstants.MtpAidlTags.NOTIFY_CURRENT_PLAY_LIST;
        mMtpServiceHandler.handleMessage(mMessage);
        verify(mMtpServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle Message on notify browse list size.
     */
    @Test
    public void test_handleMessage_notifyBrowseListSize() {
            when(mMtpServiceManager.beginBroadcast()).thenReturn(1);
            mMessage.what = MtpServiceConstants.MtpAidlTags.NOTIFY_BROWSE_LIST_SIZE;
            mMessage.obj = 0;
            mMtpServiceHandler.handleMessage(mMessage);
            verify(mMtpServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle Message on notify character candidates.
     */
    @Test
    public void test_handleMessage_notifyCharacterCandidates() {
        when(mMtpServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = MtpServiceConstants.MtpAidlTags.NOTIFY_CHARACTER_CANDIDATES;
        mMessage.obj = "a";
        mMtpServiceHandler.handleMessage(mMessage);
        verify(mMtpServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle Message on  AIDL notify current play list changed.
     */
    @Test
    public void test_handleMessage_AIDL_notifyCurrentPlayListChanged() {
        when(mMtpServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = MtpServiceConstants.MtpAidlTags.AIDL_NOTIFY_CURRENT_PLAYLIST_CHANGED;
        mMtpServiceHandler.handleMessage(mMessage);
        verify(mMtpServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method to test handle Message on  AIDL notify current play list changed.
     */
    @Test
    public void test_handleMessage_default() {
        mMessage.what = 17;
        mMtpServiceHandler.handleMessage(mMessage);
    }


    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in MtpInterface class
     */
    private void setPrivateField( String fieldName, Object value ) throws Exception {
        Field privateField = mMtpServiceHandler.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mMtpServiceHandler, value);
    }


}