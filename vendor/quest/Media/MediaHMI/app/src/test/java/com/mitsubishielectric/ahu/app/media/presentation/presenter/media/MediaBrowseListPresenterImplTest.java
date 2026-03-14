/**
 * @file       BrowseCategoryPresenterImplTest.java
 * @brief      This file contains test implementation of MediaBrowseListPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.model.media.IMediaBrowseListModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IMediaBrowseListView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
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

import java.util.List;

import static junit.framework.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for MediaBrowseListPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class MediaBrowseListPresenterImplTest {

    /**
     * Variable to store mock object of ISettingsView
     */
    @Mock
    IMediaBrowseListView mMediaBrowseListView;

    /**
     * Variable to store mock object of MediaBrowseListPresenterImpl
     */
    @Mock
    MediaBrowseListPresenterImpl mMediaBrowseListPresenterImpl;

    /**
     * Variable to store object of IMediaBrowseListModel
     */
    @Mock
    IMediaBrowseListModel mMediaBrowseListModel;


    /**
     * Variable to store mock object of browse context
     */
    @Mock
    BrowseContext mBrowseContext;

    /**
     * Variable to store search keyword
     */
    String mKeyword = "xyz";


    /**
     * Variable to store judgement state
     */
    int mJudgementState = MediaConstants.DIGIT_ONE;

    /**
     * Variable to store mock object of BrowseFilter
     */
    @Mock
    BrowseFilter mBrowseFilter;

    /**
     * Variable to store mock object of BrowseItem
     */
    @Mock
    BrowseItem mBrowseItem;

    /**
     * List to store browse items
     */
    List<BrowseItem> mBrowseItemList;

    /**
     * Variable to store mock object of BrowseList
     */
    @Mock
    BrowseList mBrowseList;

    /**
     * Variable to store mock object of List<AbcSectionIndex>
     */
    @Mock
    List<AbcSectionIndex> mAbcSectionIndex;

    /**
     * Variable to store mock object of TrackInfo
     */
    @Mock
    TrackInfo mTrackInfo;

    /**
     * Variable to store mock object of DeviceConnectionInfo
     */
    @Mock
    DeviceConnectionInfo mDeviceConnectionInfo;
    private LogUtility logUtility;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMediaBrowseListPresenterImpl = new MediaBrowseListPresenterImpl(mMediaBrowseListView);
        Whitebox.setInternalState(mMediaBrowseListPresenterImpl, "mMediaBrowseListModel", mMediaBrowseListModel);
    }

    /**
     * @brief Method to test getCategoryListSize
     */
    @Test
    public void test_getCategoryListSize() {
        when(mMediaBrowseListModel.getCategoryListSize(mBrowseContext)).thenReturn(
                MediaConstants.CONST_ZERO);
        mMediaBrowseListPresenterImpl.getCategoryListSize(mBrowseContext);
        assertEquals(MediaConstants.CONST_ZERO, mMediaBrowseListPresenterImpl
                .getCategoryListSize(mBrowseContext));
    }

    /**
     * @brief Method to test getCategoryListSize_invalid with invalid
     */
    @Test
    public void test_getCategoryListSize_invalid() {
        when(mMediaBrowseListModel.getCategoryListSize(mBrowseContext)).thenReturn(
                MediaConstants.INVALID_POSITION);
        mMediaBrowseListPresenterImpl.getCategoryListSize(mBrowseContext);
    }

    /**
     * @brief Method to test getCategoryListSize_invalid with invalid
     */
    @Test
    public void test_getFolderListSize_invalid() {
        when(mMediaBrowseListModel.getFolderListSize(mBrowseContext)).thenReturn(
                MediaConstants.INVALID_POSITION);
        mMediaBrowseListPresenterImpl
                .getFolderListSize(mBrowseContext);
    }

    /**
     * @brief Method to test getSearchItemSize
     */
    @Test
    public void test_getSearchItemSize() {
        when(mMediaBrowseListModel.getSearchItemSize(mKeyword,
                Constants.BrowseCategory.BROWSE_SONGS)).thenReturn(MediaConstants.CONST_ZERO);
        mMediaBrowseListPresenterImpl.getSearchItemSize(
                mKeyword, Constants.BrowseCategory.BROWSE_SONGS);
        mMediaBrowseListPresenterImpl
                .getSearchItemSize(mKeyword, Constants.BrowseCategory.BROWSE_SONGS);
    }

    /**
     * @brief Method to test playUsingContext
     */
    @Test
    public void test_playUsingContext() {
        mMediaBrowseListPresenterImpl.playUsingContext(mBrowseContext);
        mMediaBrowseListModel.getCategoryListSize(
                mBrowseContext
        );
    }

    /**
     * @brief Method to test onNotifyCategoryListItems
     */
    @Test
    public void test_onNotifyCategoryListItems() {
        mMediaBrowseListPresenterImpl.onNotifyCategoryListItems(mBrowseList);
        verify(mMediaBrowseListView, times(1)).onNotifyCategoryListItems(
                mBrowseList);
    }

    /**
     * @brief Method to test onNotifyCategoryListItems_invalid with invalid
     */
    @Test
    public void test_onNotifyCategoryListItems_invalid() {
        mMediaBrowseListPresenterImpl.onNotifyCategoryListItems(mBrowseList);
        verify(mMediaBrowseListView, times(1)).onNotifyCategoryListItems(
                mBrowseList);
    }

    /**
     * @brief Method to test getAvailableAbcChars
     */
    @Test
    public void test_getAvailableAbcChars() {
        Mockito.when(mMediaBrowseListModel.getAvailableAbcChars()).thenReturn(mAbcSectionIndex);
        mMediaBrowseListPresenterImpl.getAvailableAbcChars();
    }

    /**
     * @brief Method to test getSearchCharacterCandidates
     */
    @Test
    public void test_getSearchCharacterCandidates() {
        String searchCharacter = "searchtext";
        Mockito.when(mMediaBrowseListModel.getSearchCharacterCandidates()).thenReturn(searchCharacter);
        mMediaBrowseListPresenterImpl.getSearchCharacterCandidates();
    }

    /**
     * @brief Method to test playConfirmationTone
     */
    @Test
    public void test_playConfirmationTone() {
        mMediaBrowseListPresenterImpl.playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_1);
    }

    /**
     * @brief Method to test onNotifyMtpBrowseListSize
     */
    @Test
    public void test_onNotifyMtpBrowseListSize() {
        mMediaBrowseListPresenterImpl.onNotifyMtpBrowseListSize(Constants.DEFAULT_INT_VALUE_ONE);
        verify(mMediaBrowseListView,
                times(1)).onNotifyMtpBrowseListSize(Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
     * @brief Method to test exitList
     */
    @Test
    public void test_exitList() {
        mMediaBrowseListPresenterImpl.exitList();
    }

    /**
     * @brief Method to test getJudgementState
     */
    @Test
    public void test_getJudgementState() {
        when(mMediaBrowseListModel.getJudgementState(Constants.JudgmentType.TYPE_4)).thenReturn(mJudgementState);
        Assert.assertEquals(mJudgementState, mMediaBrowseListModel.getJudgementState(Constants.JudgmentType.TYPE_4));
    }

    /**
     * @brief Method to test getCategoryListItems
     */
    @Test
    public void test_getCategoryListItems() {
        mMediaBrowseListPresenterImpl.getCategoryListItems(mBrowseFilter);
    }

    /**
     * @brief Method to test getCategoryListItems
     */
    @Test
    public void test_startOrStopSearch() {
        mMediaBrowseListPresenterImpl.startOrStopSearch(Constants.BrowseCategory.BROWSE_DEFAULT,
                Constants.SearchStatus.SEARCH_STOP_CANCEL, MediaConstants.EMPTY_STRING);
    }

    /**
     * @brief Method to test skip
     */
    @Test
    public void test_skip() {
        mMediaBrowseListPresenterImpl.skip(Constants.SkipDirection.NEXT, 1);
    }

    /**
     * Method to test OnNotifyMtpAvailableCharacterCandidates.
     **/
    @Test
    public void testOnNotifyMtpAvailableCharacterCandidates() throws Exception {
        mMediaBrowseListPresenterImpl.onNotifyMtpAvailableCharacterCandidates("characterCandidates");
    }


    /**
     * @brief Method to test getFolderItems
     */
    @Test
    public void test_getFolderItems() {
        mMediaBrowseListPresenterImpl.getFolderItems(mBrowseFilter);
    }

    /**
     * @brief Method to test onNotifyTrackChange
    */
    @Test
    public void test_onNotifyTrackChange() {
        mMediaBrowseListPresenterImpl.onNotifyTrackChange(mTrackInfo);
        verify(mMediaBrowseListView, times(1)).onNotifyTrackChange(mTrackInfo);
    }

    /**
     * @brief Method to test onNotifyDeviceConnection
     */
    @Test
    public void test_onNotifyDeviceConnection() {
        mMediaBrowseListPresenterImpl.onNotifyDeviceConnection(mDeviceConnectionInfo);
        verify(mMediaBrowseListView, times(1)).onNotifyDeviceConnection(mDeviceConnectionInfo);
    }

    /**
     * @brief Method to test getCurrentTrackInfo
     */
    @Test
    public void test_getCurrentTrackInfo() {
        mMediaBrowseListPresenterImpl.getCurrentTrackInfo();
    }

    /**
     * @brief Method to test getRootFolderListSize
     */
    @Test
    public void test_getRootFolderListSize() {
        mMediaBrowseListPresenterImpl.getRootFolderListSize();
    }

    /**
     * @brief Method to test isCurrentPlayingList
     */
    @Test
    public void test_isCurrentPlayingList() {
        mMediaBrowseListPresenterImpl.isCurrentPlayingList(mBrowseContext);
    }

    /**
     * @brief Method to test getBtBrowseListCompletionStatus
     */
    @Test
    public void test_getBtBrowseListCompletionStatus() {
        mMediaBrowseListPresenterImpl.getBtBrowseListCompletionStatus();
    }

    /**
     * @brief Method to test exitBrowse
     */
    @Test
    public void test_exitBrowse() {
        mMediaBrowseListPresenterImpl.exitBrowse();
    }
}
