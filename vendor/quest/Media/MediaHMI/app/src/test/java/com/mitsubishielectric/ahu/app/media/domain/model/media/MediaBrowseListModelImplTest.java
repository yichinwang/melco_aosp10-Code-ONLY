/**
 * @file BrowseCategoryModelImplTest.java
 * @brief This file contains test implementation of BrowseCategoryModelImpl class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sangeetha
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IAuxPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IMediaBrowseListPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ITEM_INVALID;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_MTP_AVAIL_CHAR_CANDIDATES;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaBrowseListModelImpl.class, ServiceInterfaceManager.class, LogUtility.class, MediaBaseModelImpl.class})

/**
 * @brief Test for MediaBrowseListModelImpl class.
 */

public class MediaBrowseListModelImplTest {

    /**
     * Variable to store mock object of IMediaBrowseListPresenter
     */
    @Mock
    IMediaBrowseListPresenter mMediaBrowseListPresenter;
    /**
     * Variable to store mock object of MediaBrowseListModelImpl
     */
    MediaBrowseListModelImpl mediaBrowseListModel;

    /**
     * Variable to store mock object of SourceStateInfo
     */
    @Mock
    BrowseContext mBrowseContext;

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
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;

    /**
     * Variable to store object of MediaHmiServiceInterface
     */
    @Mock
    MediaHmiServiceInterface mediaHmiServiceInterface;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(MediaBaseModelImpl.class);
        LogUtility logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        PowerMockito.suppress(method(MediaBaseModelImpl.class, "initBaseModel",
                IAuxPlayingPresenter.class));
        MockitoAnnotations.initMocks(this);
        ServiceInterfaceManager mServiceInterfaceManager = mock(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance())
                .thenReturn(mServiceInterfaceManager);
        mMediaHmiData = mock(MediaHmiData.class);
        when(mServiceInterfaceManager.getMediaHmiData())
                .thenReturn(mMediaHmiData);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface())
                .thenReturn(mediaHmiServiceInterface);
        IMediaBrowseListPresenter browseCategoryPresenter = mock(IMediaBrowseListPresenter.class);
        mediaBrowseListModel=new MediaBrowseListModelImpl(browseCategoryPresenter);
        MediaBaseModelImpl model = mediaBrowseListModel;
        Whitebox.setInternalState(model, "mLogUtility", mock(LogUtility.class));
    }

    /**
     * @brief Method to test getFolderListSize
     */
    @Test
    public void test_getFolderListSize() {
        mediaBrowseListModel.getMediaHmiServiceInterface().getFolderListSize(mBrowseContext);
        assertEquals(MediaConstants.CONST_ZERO, mediaBrowseListModel.getFolderListSize(mBrowseContext));
    }

    /**
     * @brief Method to test playUsingContext
     */
    @Test
    public void test_playUsingContext() {
        mediaBrowseListModel.playUsingContext(mBrowseContext);
    }

    /**
     * @brief Method to test exitBrowse
     */
    @Test
    public void test_exitBrowse() {
        mediaBrowseListModel.exitBrowse();
    }

    /**
     * @brief Method to test getCurrentSourceState
     */
    @Test
    public void test_getCategoryListSize() {
        mediaBrowseListModel.getMediaHmiServiceInterface().getCategoryListSize(mBrowseContext);

    }

    /**
     * @brief Method to test getCurrentSourceState with null
     */
    @Test
    public void test_getCategoryListSize_null() {
        mediaBrowseListModel.getMediaHmiServiceInterface().getCategoryListSize(null);
        assertEquals(MediaConstants.CONST_ZERO, mediaBrowseListModel.getCategoryListSize(null));
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE
     */
    @Test
    public void test_notifyEvent_source_change() {
        mMediaBrowseListPresenter.onNotifySourceStateChange(mSourceStateInfo);
        mediaBrowseListModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE, mSourceStateInfo);
        verify(mMediaBrowseListPresenter,
                times(1)).onNotifySourceStateChange(mSourceStateInfo);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE as null
     */
    @Test
    public void test_notifyEvent_source_change_null() {
        mMediaBrowseListPresenter.onNotifySourceStateChange(null);
        mediaBrowseListModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE, null);
        verify(mMediaBrowseListPresenter,
                times(1)).onNotifySourceStateChange(null);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT
     */
    @Test
    public void test_notifyEvent_device_connect() {
        mMediaBrowseListPresenter.onNotifyDeviceConnection(mDeviceConnectionInfo);
        mediaBrowseListModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT, mDeviceConnectionInfo);
        verify(mMediaBrowseListPresenter,
                times(1)).onNotifyDeviceConnection(mDeviceConnectionInfo);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT as null
     */
    @Test
    public void test_notifyEvent_device_connect_null() {
        mMediaBrowseListPresenter.onNotifyDeviceConnection(null);
        mediaBrowseListModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT, null);
        verify(mMediaBrowseListPresenter,
                times(1)).onNotifyDeviceConnection(null);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS
     */
    @Test
    public void test_notifyEvent_indexing_status() {
        mMediaBrowseListPresenter.onNotifyIndexingStatus(mIndexingStatus);
        mediaBrowseListModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS,
                mIndexingStatus);
        verify(mMediaBrowseListPresenter,
                times(1)).onNotifyIndexingStatus(mIndexingStatus);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS with null
     */
    @Test
    public void test_notifyEvent_indexing_invalid() {
        mMediaBrowseListPresenter.onNotifyIndexingStatus(null);
        mediaBrowseListModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS, null);
        verify(mMediaBrowseListPresenter, times(1)).onNotifyIndexingStatus(
                null);
    }

    /**
     * @brief Method to test notifyEvent with default case
     */
    @Test
    public void test_notifyEvent_default() {
        mediaBrowseListModel.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_REPEAT_STATUS, ITEM_INVALID);
    }

    /**
     * @breif Method to test notifyMtpBrowseListSize.
     */
    @Test
    public void testNotifyMtpBrowseListSize(){
        mediaBrowseListModel.notifyEvent(AIDL_NOTIFY_MTP_AVAIL_CHAR_CANDIDATES,"0");
    }

    /**
     * @brief Method to test getJudgementState with zero
     */
    @Test
    public void test_getJudgementState_zero() {
        Mockito.when(mMediaHmiData.getJudgementState(1)).thenReturn(Constants.JudgmentType.TYPE_4);
        mediaBrowseListModel.getMediaHmiData().setJudgementState(CONST_ZERO,1);
    }

    /**
     * @brief Method to test getJudgementState with negative value
     */
    @Test
    public void test_getJudgementState_negetive() {
        mediaBrowseListModel.getMediaHmiData().setJudgementState(ITEM_INVALID,4);
        Mockito.when(mMediaHmiData.getJudgementState(4)).thenReturn(-1);
        assertEquals(ITEM_INVALID, mediaBrowseListModel.getJudgementState(Constants.JudgmentType.TYPE_4));
    }

    /**
     * @brief Method to test getJudgementState with positive value
     */
    @Test
    public void test_getJudgementState_positive() {
        mediaBrowseListModel.getMediaHmiData().setJudgementState(CONST_ONE,4);
        Mockito.when(mMediaHmiData.getJudgementState(4)).thenReturn(1);
        assertEquals(CONST_ONE, mediaBrowseListModel
                .getJudgementState(Constants.JudgmentType.TYPE_4));
    }

    /**
     * @brief Method to test getBtBrowseListCompletionStatus
     */
    @Test
    public void test_getBtBrowseListCompletionStatus() {
        mediaBrowseListModel.getBtBrowseListCompletionStatus();
    }

}