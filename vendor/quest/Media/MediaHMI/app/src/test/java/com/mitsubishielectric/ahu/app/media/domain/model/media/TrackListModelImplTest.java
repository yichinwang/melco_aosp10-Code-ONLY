/**
 * @file       TrackListModelImplTest.java
 * @brief      This file contains test implementation of TrackListModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jinu
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.ITrackListPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_CURRENT_TRACK_LIST_ITEMS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.AIDL_NOTIFY_BT_NOW_PLAYING_CHANGE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.AIDL_NOTIFY_INDEXING_STATUS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({TrackListModelImpl.class, LogUtility.class})

public class TrackListModelImplTest {
    @Mock
    ITrackListPresenter mTrackListPresenter;
    @Mock
    IMediaBasePresenter mMediaBasePresenter;
    @Mock
    ArrayList<Integer> mEventList;
    /**
     * Variable to store mock object of TrackListModelImpl
     */
    @InjectMocks
    TrackListModelImpl trackListModelImpl;
    /**
     * Variable to store mock object of ServiceInterfaceManager
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;
    /**
     * Variable to store mock object of MediaHmiServiceInterface
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;
    /**
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;
    /**
     * Variable to store mock object of ServiceEventManager
     */
    @Mock
    ServiceEventManager mServiceEventManager;
    /**
     * Variable to store mock object of RadioHmiData
     */
    @Mock
    RadioHmiData mRadioHmiData;
    /**
     * Variable to store mock object of RadioHmiServiceInterface
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;
    /**
     * Variable to store mock object of MediaHmiSettingsServiceInterface
     */
    @Mock
    MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface;

    @Mock
    LogUtility logUtility;

    @Before
    public void setUp() throws NoSuchFieldException {
        PowerMockito.mockStatic(LogUtility.class);
        MockitoAnnotations.initMocks(this);
        FieldSetter.setField(mServiceInterfaceManager, ServiceInterfaceManager.class.getDeclaredField("sServiceInterfaceManager")
                , mServiceInterfaceManager);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface())
                .thenReturn(mMediaHmiServiceInterface);
        when(mServiceInterfaceManager.getMediaHmiData())
                .thenReturn(mMediaHmiData);
        when(mServiceInterfaceManager.getServiceEventManager())
                .thenReturn(mServiceEventManager);
        when(mServiceInterfaceManager.getRadioHmiData())
                .thenReturn(mRadioHmiData);
        when(mServiceInterfaceManager.getRadioHmiServiceInterface())
                .thenReturn(mRadioHmiServiceInterface);
        when(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface())
                .thenReturn(mMediaHmiSettingsServiceInterface);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)).thenReturn(logUtility);
    }


    /**
    * @breif Method to test getCurrentTrackListSize.
    */
    @Test
    public void testGetCurrentTrackListSize() throws Exception {
        int result = trackListModelImpl.getCurrentTrackListSize();
        Assert.assertEquals(0, result);
    }


    /**
    * @breif Method to test getCurrentTrackListItems.
    */
    @Test
    public void testGetCurrentTrackListItems() throws Exception {
        trackListModelImpl.getCurrentTrackListItems(0, 0);
    }


    /**
    * @breif Method to test playUsingContext.
    */
    @Test
    public void testPlayUsingContext() throws Exception {
        trackListModelImpl.playUsingContext(null);
    }


    /**
    * @breif Method to test exitBrowse.
    */
    @Test
    public void testExitBrowse() throws Exception {
        trackListModelImpl.exitBrowse();
    }

    /**
     * @breif Method to test exitBrowseOnPlayTrack.
     */
    @Test
    public void test_exitBrowseOnPlayTrack() throws Exception {
        trackListModelImpl.exitBrowseOnPlayTrack();
    }


    /**
    * @breif Method to test default.
    */
    @Test
    public void testDefault() throws Exception {
        trackListModelImpl.notifyEvent(Constants.DEFAULT_INT_VALUE_ZERO, "data");
    }

    /**
    * @breif Method to test notifyTrackChange.
    */
    @Test
    public void testNotifyTrackChange() throws Exception {
        TrackInfo data = mock(TrackInfo.class);
        trackListModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE, data);
    }

    /**
    * @breif Method to test notifyListItems.
    */
    @Test
    public void testNotifyListItems() throws Exception {
        BrowseList data = mock(BrowseList.class);
        trackListModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CURRENT_TRACK_LIST_ITEMS, data);
    }

    /**
     * @breif Method to test BT now play change.
     */
    @Test
    public void test_BT_now_play_change() throws Exception {
        BrowseList data = mock(BrowseList.class);
        trackListModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_BT_NOW_PLAYING_CHANGE,
                data);
    }


    /**
     * @breif Method to test notify indexing status.
     */
    @Test
    public void test_notify_indexing_status() throws Exception {
        trackListModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS,
                null);
    }



    /**
    * @breif Method to test getConnectionStatus.
    */
    @Test
    public void testGetConnectionStatus() throws Exception {
        int result = trackListModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }


    /**
    * @breif Method to test getCurrentFragment.
    */
    @Test
    public void testGetCurrentFragment() throws Exception {
        int result = trackListModelImpl.getCurrentFragment();
        Assert.assertEquals(0, result);
    }


    /**
    * @breif Method to test setCurrentFragment.
    */
    @Test
    public void testSetCurrentFragment() throws Exception {
        trackListModelImpl.setCurrentFragment(0);
    }


    /**
    * @breif Method to test getConnectedDeviceType.
    */
    @Test
    public void testGetConnectedDeviceType() throws Exception {
        int result = trackListModelImpl.getConnectedDeviceType(0);
        Assert.assertEquals(0, result);
    }


    /**
    * @breif Method to test getJudgementState.
    */
    @Test
    public void testGetJudgementState() throws Exception {
        int result = trackListModelImpl.getJudgementState(0);
        Assert.assertEquals(0, result);
    }


    /**
    * @breif Method to test playConfirmationTone.
    */
    @Test
    public void testPlayConfirmationTone() throws Exception {
        trackListModelImpl.playConfirmationTone(0);
    }


    /**
    * @breif Method to test getConnectionStatus2.
    */
    @Test
    public void testGetConnectionStatus2() throws Exception {
        int result = trackListModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }


    /**
    * @breif Method to test getCurrentPlayStatus.
    */
    @Test
    public void testGetCurrentPlayStatus() throws Exception {
        int result = trackListModelImpl.getCurrentPlayStatus();
        Assert.assertEquals(0, result);
    }


    /**
    * @breif Method to test getShuffleStatus.
    */
    @Test
    public void testGetShuffleStatus() throws Exception {
        int result = trackListModelImpl.getShuffleStatus();
        Assert.assertEquals(0, result);
    }


    /**
    * @breif Method to test getRepeatStatus.
    */
    @Test
    public void testGetRepeatStatus() throws Exception {
        int result = trackListModelImpl.getRepeatStatus();
        Assert.assertEquals(0, result);
    }


    /**
    * @breif Method to test switchSource.
    */
    @Test
    public void testSwitchSource() throws Exception {
        trackListModelImpl.switchSource(0);
    }


    /**
    * @breif Method to test play.
    */
    @Test
    public void testPlay() throws Exception {
        trackListModelImpl.play();
    }


    /**
    * @breif Method to test pause.
    */
    @Test
    public void testPause() throws Exception {
        trackListModelImpl.pause();
    }


    /**
    * @breif Method to test skip.
    */
    @Test
    public void testSkip() throws Exception {
        trackListModelImpl.skip(0, 0);
    }


    /**
    * @breif Method to test jumpToPosition.
    */
    @Test
    public void testJumpToPosition() throws Exception {
        trackListModelImpl.jumpToPosition(0);
    }


    /**
    * @breif Method to test setShuffleStatus.
    */
    @Test
    public void testSetShuffleStatus() throws Exception {
        trackListModelImpl.setShuffleStatus(0);
    }


    /**
    * @breif Method to test setRepeatStatus.
    */
    @Test
    public void testSetRepeatStatus() throws Exception {
        trackListModelImpl.setRepeatStatus(0);
    }


    /**
    * @breif Method to test getErrorStatus.
    */
    @Test
    public void testGetErrorStatus() throws Exception {
        int result = trackListModelImpl.getErrorStatus();
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test updateSourceOrder.
    */
    @Test
    public void testUpdateSourceOrder() throws Exception {
        trackListModelImpl.updateSourceOrder(new int[]{0});
    }


    /**
    * @breif Method to test updateFavoriteBarSources.
    */
    @Test
    public void testUpdateFavoriteBarSources() throws Exception {
        trackListModelImpl.updateFavoriteBarSources(new int[]{0});
    }


    /**
    * @breif Method to test seekMedia.
    */
    @Test
    public void testSeekMedia() throws Exception {
        trackListModelImpl.seekMedia(null);
    }


    /**
     * Method to test TrackListModelImpl.
     **/
    @Test
    public void testTrackListModelImpl() throws Exception {
        trackListModelImpl = new TrackListModelImpl(mock(ITrackListPresenter.class));
    }
}