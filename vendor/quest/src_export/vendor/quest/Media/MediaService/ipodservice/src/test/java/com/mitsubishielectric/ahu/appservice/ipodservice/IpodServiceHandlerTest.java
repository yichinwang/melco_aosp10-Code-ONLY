/**
 * @file      IpodServiceHandlerTest.java
 * @brief     This file contains the Junit test cases for IpodServiceHandler class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Resmi
 */
package com.mitsubishielectric.ahu.appservice.ipodservice;

import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceListener;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for IpodServiceHandler class.
 * All the test cases for methods in the IpodServiceHandler is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        IipodServiceListener.class})
@PowerMockListener(AnnotationEnabler.class)
public class IpodServiceHandlerTest {

    /**
     * Variable for holding instance of IpodServiceHandler.
     */
    private IpodServiceHandler mIpodServiceHandler;

    /**
     * Variable for holding instance of IpodServiceManager.
     */
    private IpodServiceManager mIpodServiceManager;

    /**
     * Variable for holding the value of Message.
     */
    @Mock
    private Message mMessage;
    /**
     * Variable for holding the mock instance BrowseList.
     */
    @Mock
    BrowseList browseList;

    /**
     * Member variable for keeping week reference of IpodServiceManager;
     */
    @Mock
    private WeakReference<IpodServiceManager> mIpodServiceManagerWeakReference;

    /**
     * Member variable for keeping settings callback listeners
     */
    @Mock
    private  RemoteCallbackList<IipodServiceListener> mIpodServiceCallbackLIst;

    /**
     * Variable for holding mock instance of IipodServiceListener.
     */
    @Mock
    IipodServiceListener mIpodServiceCallback;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() throws Exception{
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        try {
            setPrivateField("mIpodServiceManagerWeakReference",mIpodServiceManagerWeakReference);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, TAG, e.getMessage());
        }
        mIpodServiceManager = mock(IpodServiceManager.class);
        mIpodServiceHandler = new IpodServiceHandler(mIpodServiceManager);
        when(mIpodServiceManagerWeakReference.get()).thenReturn(mIpodServiceManager);
        when(mIpodServiceManager.beginBroadcast()).thenReturn(1);
        when(mIpodServiceManager.getCallbackList()).thenReturn(mIpodServiceCallbackLIst);
        when(mIpodServiceCallbackLIst.getBroadcastItem(0)).thenReturn(mIpodServiceCallback);
    }

    /**
     * @brief Method for testing notifyConnectionstatus.
     */
    @Test
    public void test_handleMessage_notifyConnectionstatus() {
        when(mIpodServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = IpodServiceConstants.AIDL_IPOD_NOTIFY_CONNECTION_STATUS;
        mIpodServiceHandler.handleMessage(mMessage);
        List<BrowseItem> browseItemList = new ArrayList<>();
        BrowseList browseItems = new BrowseList(Constants.BrowseListType.BROWSE_ORDER_SORTED,
                Constants.BrowseCategory.BROWSE_DEFAULT, browseItemList);
        mMessage.obj = browseItems;
        verify(mIpodServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method for testing notifyOnGettingListSuccess.
     */
    @Test
    public void test_handleMessage__notifyOnGettingListSuccess() throws RemoteException {
        when(mIpodServiceManager.beginBroadcast()).thenReturn(1);
        mIpodServiceManager.registerAsyncConnection(mIpodServiceCallback);
        mMessage.what = IpodServiceConstants.AIDL_IPOD_NOTIFY_CATEGORY_LIST_ITEMS;
        List<BrowseItem> browseItemList = new ArrayList<>();
        BrowseList browseItems = new BrowseList(Constants.BrowseListType.BROWSE_ORDER_SORTED,
                Constants.BrowseCategory.BROWSE_DEFAULT, browseItemList);
        mMessage.obj = browseItems;
        mIpodServiceHandler.handleMessage(mMessage);
        verify(mIpodServiceCallback, times(1)).notifyOnGettingListSuccess(browseItems);
    }

    /**
     * @brief Method for testing notifyOnGettingSearchListSuccess.
     */
    @Test
    public void test_handleMessage_notifyOnGettingSearchListSuccess() {
        when(mIpodServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = IpodServiceConstants.AIDL_IPOD_NOTIFY_SEARCH_CATEGORY_LIST_ITEMS;
        List<BrowseItem> browseItemList = new ArrayList<>();
        BrowseList browseItems = new BrowseList(Constants.BrowseListType.BROWSE_ORDER_SORTED,
                Constants.BrowseCategory.BROWSE_DEFAULT, browseItemList);
        mMessage.obj = browseItems;
        mIpodServiceHandler.handleMessage(mMessage);
    }


    /**
     * @brief Method for testing notifyPlayStatus.
     */
    @Test
    public void test_handleMessage_notifyPlayStatus() throws RemoteException {
        when(mIpodServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = IpodServiceConstants.AIDL_IPOD_NOTIFY_PLAY_STATUS;
        mMessage.obj = 1;
        mIpodServiceHandler.handleMessage(mMessage);
        mIpodServiceCallback.notifyRepeatStatus(1);
        verify(mIpodServiceCallback, times(1)).notifyRepeatStatus(1);
    }

    /**
     * @brief Method for testing notifyRepeatStatus.
     */
    @Test
    public void test_handleMessage_notifyRepeatStatus() throws RemoteException {
        when(mIpodServiceManager.beginBroadcast()).thenReturn(1);
        when(mIpodServiceManager.getCallbackList())
                .thenReturn(mIpodServiceCallbackLIst);
        when(mIpodServiceCallbackLIst.getBroadcastItem(anyInt()))
                .thenReturn(mIpodServiceCallback);
        mMessage.what = IpodServiceConstants.AIDL_IPOD_NOTIFY_REPEAT_STATUS;
        mMessage.obj = 1;
        mIpodServiceHandler.handleMessage(mMessage);
        verify(mIpodServiceCallback, times(1)).notifyRepeatStatus(anyInt());
    }

    /**
     * @brief Method for testing notifyOnTrackMsOffsetChanged.
     */
    @Test
    public void test_handleMessage_notifyOnTrackMsOffsetChanged() {
        when(mIpodServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = IpodServiceConstants.AIDL_IPOD_NOTIFY_PROGRESS_UPDATE;
        mIpodServiceHandler.handleMessage(mMessage);
        List<BrowseItem> browseItemList = new ArrayList<>();
        BrowseList browseItems = new BrowseList(Constants.BrowseListType.BROWSE_ORDER_SORTED,
                Constants.BrowseCategory.BROWSE_DEFAULT, browseItemList);
        mMessage.obj = browseItems;
        verify(mIpodServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method for testing notifyTrackChange.
     */
    @Test
    public void test_handleMessage_notifyTrackChange() {
        when(mIpodServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = IpodServiceConstants.AIDL_IPOD_NOTIFY_TRACK_CHANGE;
        List<BrowseItem> browseItemList = new ArrayList<>();
        mMessage.obj = mock(TrackInfo.class);
        mIpodServiceHandler.handleMessage(mMessage);
        verify(mIpodServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method for testing notifyShuffleStatus.
     */
    @Test
    public void test_handleMessage_notifyShuffleStatus() {
        when(mIpodServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = IpodServiceConstants.AIDL_IPOD_NOTIFY_PROGRESS_UPDATE;
        mIpodServiceHandler.handleMessage(mMessage);
        mMessage.obj = mock( TrackInfo.class);
        verify(mIpodServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method for testing notifyIpodInitSuccess.
     */
    @Test
    public void test_handleMessage_notifyIpodInitSuccess() {
        when(mIpodServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = IpodServiceConstants.AIDL_IPOD_NOTIFY_INIT_SUCCESS;
        mIpodServiceHandler.handleMessage(mMessage);
        List<BrowseItem> browseItemList = new ArrayList<>();
        BrowseList browseItems = new BrowseList(Constants.BrowseListType.BROWSE_ORDER_SORTED,
                Constants.BrowseCategory.BROWSE_DEFAULT, browseItemList);
        mMessage.obj = browseItems;
        verify(mIpodServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method for testing notifyError.
     */
    @Test
    public void test_notifyError() throws RemoteException {
        when(mIpodServiceManager.getCallbackList())
                .thenReturn(mIpodServiceCallbackLIst);
        when(mIpodServiceCallbackLIst.getBroadcastItem(anyInt()))
                .thenReturn(mIpodServiceCallback);
        mMessage.what = IpodServiceConstants.AIDL_IPOD_NOTIFY_ERROR_STATUS;
        mMessage.obj = 1;
        mIpodServiceHandler.handleMessage(mMessage);
        verify(mIpodServiceCallback, times(1)).notifyError(anyInt());
    }

    /**
     * @brief Method for testing notifyA2dpConnectionStatus.
     */
    @Test
    public void test_notifyA2dpConnectionStatus() {
        when(mIpodServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = IpodServiceConstants.AIDL_IPOD_NOTIFY_A2DP_CONNECTION_STATUS;
        mIpodServiceHandler.handleMessage(mMessage);
        List<BrowseItem> browseItemList = new ArrayList<>();
        BrowseList browseItems = new BrowseList(Constants.BrowseListType.BROWSE_ORDER_SORTED,
                Constants.BrowseCategory.BROWSE_DEFAULT, browseItemList);
        mMessage.obj = browseItems;
        verify(mIpodServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method for testing notifyCurrentTrackListItems.
     */
    @Test
    public void test_notifyCurrentTrackListItems() {
        when(mIpodServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = IpodServiceConstants.AIDL_IPOD_NOTIFY_CURRENT_TRACKLIST_ITEMS;
        mIpodServiceHandler.handleMessage(mMessage);
        List<BrowseItem> browseItemList = new ArrayList<>();
        BrowseList browseItems = new BrowseList(Constants.BrowseListType.BROWSE_ORDER_SORTED,
                Constants.BrowseCategory.BROWSE_DEFAULT, browseItemList);
        mMessage.obj = browseItems;
        verify(mIpodServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method for testing notifyCurrentPlayListChanged.
     */
    @Test
    public void test_notifyCurrentPlayListChanged() {
        when(mIpodServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = IpodServiceConstants.AIDL_NOTIFY_CURRENT_PLAYLIST_CHANGED;
        mIpodServiceHandler.handleMessage(mMessage);
        List<BrowseItem> browseItemList = new ArrayList<>();
        BrowseList browseItems = new BrowseList(Constants.BrowseListType.BROWSE_ORDER_SORTED,
                Constants.BrowseCategory.BROWSE_DEFAULT, browseItemList);
        mMessage.obj = browseItems;
        verify(mIpodServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method for testing notifyIndexingStatus.
     */
    @Test
    public void test_handleMessage_notifyIndexingStatus() {
        when(mIpodServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = IpodServiceConstants.AIDL_IPOD_NOTIFY_INDEXING_STATUS;
        mIpodServiceHandler.handleMessage(mMessage);
        List<BrowseItem> browseItemList = new ArrayList<>();
        BrowseList browseItems = new BrowseList(Constants.BrowseListType.BROWSE_ORDER_SORTED,
                Constants.BrowseCategory.BROWSE_DEFAULT, browseItemList);
        mMessage.obj = browseItems;
        verify(mIpodServiceManager, times(1)).getCallbackList();
    }

    /**
     * @brief Method for testing notifyArtWorkChange.
     */
    @Test
    public void test_handleMessage_notifyArtWorkChange() {
        when(mIpodServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = IpodServiceConstants.AIDL_IPOD_NOTIFY_COVER_ART_PATH;
        mIpodServiceHandler.handleMessage(mMessage);
        List<BrowseItem> browseItemList = new ArrayList<>();
        BrowseList browseItems = new BrowseList(Constants.BrowseListType.BROWSE_ORDER_SORTED,
                Constants.BrowseCategory.BROWSE_DEFAULT, browseItemList);
        mMessage.obj = browseItems;
        verify(mIpodServiceManager, times(1)).getCallbackList();
    }

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in IpodServiceManager class
     */
    private void setPrivateField( String fieldName, Object value ) throws Exception {
        Field privateField = mIpodServiceHandler.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mIpodServiceHandler, value);
    }

}