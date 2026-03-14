/**
 * @file       BrowseCategoryPresenterImplTest.java
 * @brief      This file contains test implementation of BrowseCategoryPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;

import com.mitsubishielectric.ahu.app.media.domain.model.media.BrowseCategoryModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IBrowseCategoryView;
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
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for BrowseCategoryPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class BrowseCategoryPresenterImplTest {

    /**
     * Variable to store mock object of BrowseCategoryPresenterImpl
     */
    BrowseCategoryPresenterImpl mBrowseCategoryPresenterImpl;

    /**
     * Variable to store mock object of BrowseCategoryModelImpl
     */
    @Mock
    BrowseCategoryModelImpl mBrowseCategoryModelImpl;

    /**
     * Variable to store mock object of IBrowseCategoryView
     */
    @Mock
    IBrowseCategoryView mBrowseCategoryView;

    /**
     * Variable to store mock object of SourceStateInfo
     */
    @Mock
    SourceStateInfo mSourceStateInfo;

    /**
     * Invalid item
     */
    int ITEM_INVALID = -1;

    /**
     * Variable to store mock object of IndexingStatus
     */
    @Mock
    MediaIndexingStatus mIndexingStatus;
    private LogUtility logUtility;

    /**
     * @throws Exception: Handle unhandled exception
     * @brief Method to be called before a test case
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mBrowseCategoryPresenterImpl = new BrowseCategoryPresenterImpl(mBrowseCategoryView);
        Whitebox.setInternalState(mBrowseCategoryPresenterImpl, "mBrowseCategoryModel", mBrowseCategoryModelImpl);
    }

    /**
     * @brief Method to test getCurrentSourceState
     */
    @Test
    public void test_getCurrentSourceState() {
        Mockito.when(mBrowseCategoryModelImpl.getCurrentSourceState()).thenReturn(mSourceStateInfo);
        assertEquals(mSourceStateInfo, mBrowseCategoryPresenterImpl.getCurrentSourceState());
    }

    /**
     * @brief Method to test getCurrentSourceState with null
     */
    @Test
    public void test_getCurrentSourceState_null() {
        Mockito.when(mBrowseCategoryModelImpl.getCurrentSourceState()).thenReturn(null);
        assertEquals(null, mBrowseCategoryPresenterImpl.getCurrentSourceState());
    }

    /**
     * @brief Method to test getIndexingStatus with completed
     */
    @Test
    public void test_getIndexingStatus_completed() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.COMPLETED, MediaConstants.CONST_ZERO);
        Mockito.when(mBrowseCategoryModelImpl.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(Constants.IndexingStatus.COMPLETED,
                mBrowseCategoryPresenterImpl.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test getIndexingStatus with in progress
     */
    @Test
    public void test_getIndexingStatus_in_progress() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.IN_PROGRESS, MediaConstants.CONST_ZERO);
        Mockito.when(mBrowseCategoryModelImpl.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(Constants.IndexingStatus.IN_PROGRESS,
                mBrowseCategoryPresenterImpl.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test getIndexingStatus with not available
     */
    @Test
    public void test_getIndexingStatus_not_available() {
        MediaIndexingStatus indexingStatus = new MediaIndexingStatus(
                Constants.IndexingStatus.NOT_AVAILABLE, MediaConstants.CONST_ZERO);
        Mockito.when(mBrowseCategoryModelImpl.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(Constants.IndexingStatus.NOT_AVAILABLE,
                mBrowseCategoryPresenterImpl.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test getIndexingStatus with started
     */
    @Test
    public void test_getIndexingStatus_started() {
        MediaIndexingStatus indexingStatus = new MediaIndexingStatus(
                Constants.IndexingStatus.STARTED, MediaConstants.CONST_ZERO);
        Mockito.when(mBrowseCategoryModelImpl.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(Constants.IndexingStatus.STARTED,
                mBrowseCategoryPresenterImpl.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test getIndexingStatus with invalid
     */
    @Test
    public void test_getIndexingStatus_invalid() {
        MediaIndexingStatus indexingStatus = new MediaIndexingStatus(
                ITEM_INVALID, MediaConstants.CONST_ZERO);
        Mockito.when(mBrowseCategoryModelImpl.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(ITEM_INVALID,
                mBrowseCategoryPresenterImpl.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test onNotifyIndexingStatus
     */
    @Test
    public void test_onNotifyIndexingStatus() {
        mBrowseCategoryPresenterImpl.onNotifyIndexingStatus(mIndexingStatus);
        verify(mBrowseCategoryView, times(1)).
                onNotifyIndexingStatus(mIndexingStatus);
    }

    /**
     * @brief Method to test onNotifyIndexingStatus with null
     */
    @Test
    public void test_onNotifyIndexingStatus_invalid() {
        mBrowseCategoryPresenterImpl.onNotifyIndexingStatus(null);
        verify(mBrowseCategoryView, times(1)).onNotifyIndexingStatus(null);
    }

    /**
     * @brief Method to test getAvailableBrowsingCategory
     */
    @Test
    public void test_getAvailableBrowsingCategory() {
        mBrowseCategoryPresenterImpl.getAvailableBrowsingCategory();
        verify(mBrowseCategoryModelImpl, times(1)).
                getAvailableBrowsingCategory();
    }

    /**
     * @brief Method to test exitbrowse
     */
    @Test
    public void test_exitBrowse() {
        mBrowseCategoryPresenterImpl.exitBrowse();
        verify(mBrowseCategoryModelImpl, times(1)).
                exitBrowse();
    }

    /**
     * @brief Method to test test_getRootFolderListSize
     */
    @Test
    public void test_getRootFolderListSize() {
        mBrowseCategoryPresenterImpl.getRootFolderListSize();
        verify(mBrowseCategoryModelImpl, times(1)).
                getRootFolderListSize();
    }

    /**
     * @brief Method to test test_selectRootFolderItem
     */
    @Test
    public void test_selectRootFolderItem() {
        mBrowseCategoryPresenterImpl.selectRootFolderItem(1);
        verify(mBrowseCategoryModelImpl, times(1)).
                selectRootFolderItem(1);
    }
}