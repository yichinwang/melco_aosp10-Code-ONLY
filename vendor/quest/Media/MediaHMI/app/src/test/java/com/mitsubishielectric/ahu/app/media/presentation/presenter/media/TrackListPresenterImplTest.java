/**
 * @file       TrackListPresenterImplTest.java
 * @brief      This file contains test implementation of TrackListPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author     Jimmy Venattu
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;


import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.model.media.ITrackListModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.ITrackListView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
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

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for TrackListPresenterImplTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class TrackListPresenterImplTest extends MediaBaseTest {

    /**
     * variable to store mock object of TrackListPresenterImpl
     */
    @Mock
    TrackListPresenterImpl mTrackListPresenterImpl;

    /**
     * variable to store mock object of ITrackListModel
     */
    @Mock
    ITrackListModel mTrackListModel;

    /**
     * variable to store mock object of ITrackListView
     */
    @Mock
    ITrackListView mTrackListView;

    /**
     * variable to store mock object of TrackInfo
     */
    @Mock
    TrackInfo mTrackInfo;

    /**
     * variable to store mock object of BrowseContext
     */
    @Mock
    BrowseContext mBrowseContext;

    /**
     * variable to store mock object of BrowseList
     */
    @Mock
    BrowseList mBrowseList;

    @Mock
     LogUtility logUtility;

    @Mock
    ITrackListPresenter iTrackListPresenter;


    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
//        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);

        mTrackListPresenterImpl = new TrackListPresenterImpl(mock(ITrackListView.class));
    }

    /**
     * @brief Method to test getCurrentTrackInfo()
     */
    @Test
    public void test_getCurrentTrackInfo() {
//        Mockito.when(mTrackListModel.getCurrentTrackInfo()).thenReturn(mTrackInfo);
        mTrackListPresenterImpl.getCurrentTrackInfo();
    }

    /**
     * @brief Method to test getCurrentTrackListSize()
     */
    @Test
    public void test_getCurrentTrackListSize() {
        Mockito.when(mTrackListModel.getCurrentTrackListSize()).thenReturn(Constants.DEFAULT_INT_VALUE_ONE);
        mTrackListPresenterImpl.getCurrentTrackListSize();
    }

    /**
     * @brief Method to test getCurrentTrackListItems()
     */
    @Test
    public void test_getCurrentTrackListItems() {
        mTrackListPresenterImpl.getCurrentTrackListItems(Constants.DEFAULT_INT_VALUE_ONE, Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
     * @brief Method to test playUsingContext()
     */
    @Test
    public void test_playUsingContext() {
        mTrackListPresenterImpl.playUsingContext(mBrowseContext);
    }

    /**
     * @brief Method to test onNotifyCurrentTrackListItems()
     */
    @Test
    public void test_onNotifyCurrentTrackListItems() {
        mTrackListPresenterImpl.onNotifyCurrentTrackListItems(mBrowseList);
    }

    /**
     * @brief Method to test onNotifyCurrentTrackListItems()
     */
    @Test
    public void test_onNotifyBtNowPlayingChange() {
        mTrackListPresenterImpl.onNotifyBtNowPlayingChange();
    }

    /**
     * @brief Method to test onNotifyIndexingStatus()
     */
    @Test
    public void test_onNotifyIndexingStatus() {
        MediaIndexingStatus mediaIndexingStatus = new MediaIndexingStatus(Constants.IndexingStatus.COMPLETED,
                MediaConstants.CONST_ZERO);
        mTrackListPresenterImpl.onNotifyIndexingStatus(mediaIndexingStatus);
    }

    /**
     * @brief Method to test onNotifyCurrentTrackListItems()
     */
    @Test
    public void test_exitBrowseOnPlayTrack() {
        mTrackListPresenterImpl.exitBrowseOnPlayTrack();
    }

    /**
     * @brief Method to test onNotifyTrackChange()
     */
    @Test
    public void test_onNotifyTrackChange() {
        mTrackListPresenterImpl.onNotifyTrackChange(mTrackInfo);
    }

    /**
     * @brief Method to test exitBrowse()
     */
    @Test
    public void test_exitBrowse() {
        mTrackListPresenterImpl.exitBrowse();
    }

}