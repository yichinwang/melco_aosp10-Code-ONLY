/**
 * @file       BrowseCategoryModelImplTest.java
 * @brief      This file contains test implementation of BrowseCategoryModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IBrowseCategoryPresenter;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IMediaBrowseListPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.mockito.Mockito;

import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

/**
 * @brief Test for BrowseCategoryModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({BrowseCategoryModelImpl.class, ServiceInterfaceManager.class, LogUtility.class, MediaBaseModelImpl.class})

public class BrowseCategoryModelImplTest {

    /**
     * Variable to store mock object of BrowseCategoryModelImpl
     */
    BrowseCategoryModelImpl mBrowseCategoryModelImpl;

    /**
     * Variable to store mock object of IBrowseCategoryPresenter
     */
    @Mock
    MediaHmiData mMediaHmiData;

    /**
     * Variable to store mock object of IBrowseCategoryPresenter
     */
    @Mock
    IBrowseCategoryPresenter mBrowseCategoryPresenter;

    /**
     * Variable to store mock object of SourceStateInfo
     */
    @Mock
    SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store mock object of DeviceConnectionInfo
     */
    @Mock
    DeviceConnectionInfo mDeviceConnectionInfo;

    /**
     * Variable to store mock object of IndexingStatus
     */
    @Mock
    MediaIndexingStatus mIndexingStatus;

    /**
     * Invalid item
     */
    int ITEM_INVALID = -1;

    @Mock
    ServiceInterfaceManager serviceInterfaceManager;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {

        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(MediaBaseModelImpl.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.whenNew(LogUtility.class).withAnyArguments().thenReturn(logUtility);
        //PowerMockito.suppress(method(MediaBaseModelImpl.class, "notifyEvent", Integer.class, Object.class));
        mBrowseCategoryModelImpl = new BrowseCategoryModelImpl(mBrowseCategoryPresenter);
        serviceInterfaceManager= PowerMockito.mock(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        MediaBaseModelImpl model = mBrowseCategoryModelImpl;
        Whitebox.setInternalState(model, "mLogUtility", logUtility);
        IMediaBrowseListPresenter browseCategoryPresenter=mock(IMediaBrowseListPresenter.class);
    }

    /**
     * @brief Method to test getCurrentSourceState
     */
    @Test
    public void test_getCurrentSourceState() {
        Mockito.when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(mSourceStateInfo);
        assertEquals(mSourceStateInfo, mBrowseCategoryModelImpl.getCurrentSourceState());
    }

    /**
     * @brief Method to test getCurrentSourceState with null
     */
    @Test
    public void test_getCurrentSourceState_null() {
        Mockito.when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(null);
        assertEquals(null, mBrowseCategoryModelImpl.getCurrentSourceState());
    }

    /**
     * @brief Method to test getIndexingStatus with started
     */
    @Test
    public void test_getIndexingStatus_started() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.STARTED, MediaConstants.CONST_ZERO);
        mBrowseCategoryModelImpl.getMediaHmiData().
                setIndexingStatus(indexingStatus);
        Mockito.when(mMediaHmiData.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(Constants.IndexingStatus.STARTED,
                mBrowseCategoryModelImpl.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test getIndexingStatus with completed
     */
    @Test
    public void test_getIndexingStatus_completed() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.COMPLETED, MediaConstants.CONST_ZERO);
        mBrowseCategoryModelImpl.getMediaHmiData().
                setIndexingStatus(indexingStatus);
        Mockito.when(mMediaHmiData.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(Constants.IndexingStatus.COMPLETED,
                mBrowseCategoryModelImpl.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test getIndexingStatus with not available
     */
    @Test
    public void test_getIndexingStatus_not_available() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.NOT_AVAILABLE, MediaConstants.CONST_ZERO);
        mBrowseCategoryModelImpl.getMediaHmiData().
                setIndexingStatus(indexingStatus);
        Mockito.when(mMediaHmiData.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(Constants.IndexingStatus.NOT_AVAILABLE,
                mBrowseCategoryModelImpl.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test getIndexingStatus with in progress
     */
    @Test
    public void test_getIndexingStatus_in_progress() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.IN_PROGRESS, MediaConstants.CONST_ZERO);
        mBrowseCategoryModelImpl.getMediaHmiData().
                setIndexingStatus(indexingStatus);
        Mockito.when(mMediaHmiData.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(Constants.IndexingStatus.IN_PROGRESS,
                mBrowseCategoryModelImpl.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test getIndexingStatus with invalid
     */
    @Test
    public void test_getIndexingStatus_invalid() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(ITEM_INVALID, MediaConstants.CONST_ZERO);
        mBrowseCategoryModelImpl.getMediaHmiData().
                setIndexingStatus(indexingStatus);
        Mockito.when(mMediaHmiData.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(ITEM_INVALID,
                mBrowseCategoryModelImpl.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test notifyEvent() with ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE
     */
    @Test
    public void test_notifyEvent_source_change() {
        mBrowseCategoryPresenter.onNotifySourceStateChange( mSourceStateInfo );
        mBrowseCategoryModelImpl.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_REPEAT_STATUS, ITEM_INVALID);
    }

    /**
     * @brief Method to test getAvailableBrowsingCategory for usb
     */
    @Test
    public void test_getAvailableBrowsingCategory_usb() {
        SourceStateInfo mSourceStateInfo = new SourceStateInfo(Constants.SourceType.USB1);
        Mockito.when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(mSourceStateInfo);
        mBrowseCategoryModelImpl.getMediaHmiData().setCurrentSourceStateData(mSourceStateInfo);
        List<Integer> browseCategoryList = new ArrayList<>();
        browseCategoryList.add(Constants.BrowseCategory.BROWSE_FOLDER);
        browseCategoryList.add(Constants.BrowseCategory.BROWSE_ARTIST);
        browseCategoryList.add(Constants.BrowseCategory.BROWSE_PLAYLIST);
        browseCategoryList.add(Constants.BrowseCategory.BROWSE_SONGS);
        browseCategoryList.add(Constants.BrowseCategory.BROWSE_ALBUM);
        browseCategoryList.add(Constants.BrowseCategory.BROWSE_GENRE);
        assertEquals(browseCategoryList, mBrowseCategoryModelImpl.getAvailableBrowsingCategory());


        when(mMediaHmiData.getConnectedDeviceType(mMediaHmiData.getCurrentSourceStateData().getSourceType()))
                .thenReturn(Constants.DeviceType.IPOD);
        mBrowseCategoryModelImpl.getAvailableBrowsingCategory();
    }

    /**
     * @brief Method to test getAvailableBrowsingCategory for bt1
     */
    @Test
    public void test_getAvailableBrowsingCategory_bt1() {
        SourceStateInfo mSourceStateInfo = new SourceStateInfo(Constants.SourceType.BTA);
        Mockito.when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(mSourceStateInfo);
        mBrowseCategoryModelImpl.getMediaHmiData().setCurrentSourceStateData(mSourceStateInfo);
        List<Integer> browseCategoryList = new ArrayList<>();
        browseCategoryList.add(Constants.BrowseCategory.BROWSE_BTA_FOLDER);
        browseCategoryList.add(Constants.BrowseCategory.BROWSE_ARTIST);
        browseCategoryList.add(Constants.BrowseCategory.BROWSE_PLAYLIST);
        browseCategoryList.add(Constants.BrowseCategory.BROWSE_SONGS);
        browseCategoryList.add(Constants.BrowseCategory.BROWSE_ALBUM);
        browseCategoryList.add(Constants.BrowseCategory.BROWSE_GENRE);
        assertEquals(browseCategoryList, mBrowseCategoryModelImpl.getAvailableBrowsingCategory());
    }

    /**
     * @brief Method to test getAvailableBrowsingCategory for aux
     */
    @Test
    public void test_getAvailableBrowsingCategory_aux() {
        SourceStateInfo mSourceStateInfo = new SourceStateInfo(Constants.SourceType.AUX);
        mBrowseCategoryModelImpl.getMediaHmiData().setCurrentSourceStateData(mSourceStateInfo);
        List<Integer> browseCategoryList = new ArrayList<>();
        assertEquals(browseCategoryList, mBrowseCategoryModelImpl.getAvailableBrowsingCategory());
    }

    /**
     * @brief Method to test getAvailableBrowsingCategory for aux
     */
    @Test
    public void test_getAvailableBrowsingCategory_null() {
        SourceStateInfo usbInfo = new SourceStateInfo(null);
        mBrowseCategoryModelImpl.getMediaHmiData().setCurrentSourceStateData(null);
        List<Integer> browseCategoryList = new ArrayList<>();
        assertEquals(browseCategoryList, mBrowseCategoryModelImpl.getAvailableBrowsingCategory());
    }

    /**
     * @brief Method to test notifyEvent() with ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE as null
     */
    @Test
    public void test_notifyEvent_source_change_null() {
        mBrowseCategoryPresenter.onNotifySourceStateChange( null );
        mBrowseCategoryModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE, null);
        verify(mBrowseCategoryPresenter, times(1)).onNotifySourceStateChange(null);

    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT
     */
    @Test
    public void test_notifyEvent_device_connect() {
        mBrowseCategoryPresenter.onNotifyDeviceConnection( mDeviceConnectionInfo );
        mBrowseCategoryModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT, mDeviceConnectionInfo);
        verify(mBrowseCategoryPresenter, times(1)).onNotifyDeviceConnection(mDeviceConnectionInfo);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT as null
     */
    @Test
    public void test_notifyEvent_device_connect_null() {
        mBrowseCategoryPresenter.onNotifyDeviceConnection( null );
        mBrowseCategoryModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT, null);
        verify(mBrowseCategoryPresenter, times(1)).onNotifyDeviceConnection(null);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS
     */
    @Test
    public void test_notifyEvent_indexing_status() {
        mBrowseCategoryModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS, mIndexingStatus);
        verify(mBrowseCategoryPresenter, times(1)).onNotifyIndexingStatus(mIndexingStatus);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS with null
     */
    @Test
    public void test_notifyEvent_indexing_invalid() {
        mBrowseCategoryModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS, null);
        verify(mBrowseCategoryPresenter, times(1)).onNotifyIndexingStatus(null);

    }

    /**
     * @brief Method to test notifyEvent with default case
     */
    @Test
    public void test_notifyEvent_default() {
        mBrowseCategoryModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_REPEAT_STATUS, ITEM_INVALID);
    }


    /**
     * Method to test getAvailableBrowsingCategory.
     **/
    @Test
    public void test_getAvailableBrowsingCategory() throws Exception {
        SourceStateInfo sourceStateInfo = new SourceStateInfo(1);
        sourceStateInfo.setSourceType(Constants.SourceType.CP_PROJECTION);

        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(sourceStateInfo);
        mBrowseCategoryModelImpl.getAvailableBrowsingCategory();

        sourceStateInfo.setSourceType(0);
        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(sourceStateInfo);
        mBrowseCategoryModelImpl.getAvailableBrowsingCategory();
    }

    /**
     * Method to test exitBrowse.
     **/
    @Test
    public void test_exitBrowse() throws Exception {
        when(serviceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mock(MediaHmiServiceInterface.class));
        mBrowseCategoryModelImpl.exitBrowse();
    }

    /**
     * Method to test selectRootFolderItem.
     **/
    @Test
    public void test_selectRootFolderItem() throws Exception {
        when(serviceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mock(MediaHmiServiceInterface.class));
        mBrowseCategoryModelImpl.selectRootFolderItem(1);
    }

    /**
     * Method to test getRootFolderListSize.
     **/
    @Test
    public void test_getRootFolderListSize() throws Exception {
        when(serviceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mock(MediaHmiServiceInterface.class));
        mBrowseCategoryModelImpl.getRootFolderListSize();
    }


}