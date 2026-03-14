/**
 * @file       BrowsePartitionListModelTest.java
 * @brief      This file contains test implementation of BrowsePartitionListModel class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jinu
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IBrowsePartitionListPresenter;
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


import static org.mockito.Mockito.*;

/**
 * @brief Test for BrowsePartitionListModelTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({BrowsePartitionListModel.class, LogUtility.class})

public class BrowsePartitionListModelTest {
    /**
     * Variable to store mock object of BrowsePartitionListModel
     */
    BrowsePartitionListModel browsePartitionListModel;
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
    public void setUp() throws Exception {

        PowerMockito.mockStatic(LogUtility.class);
        MockitoAnnotations.initMocks(this);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)).thenReturn(logUtility);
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
        browsePartitionListModel = new BrowsePartitionListModel(mock(IBrowsePartitionListPresenter.class));
    }

    /**
    * @breif Method to test selectRootFolderItem.
    */
    @Test
    public void testSelectRootFolderItem() throws Exception {
        browsePartitionListModel.selectRootFolderItem(0);
    }

    /**
    * @breif Method to test start.
    */
    @Test
    public void testStart() throws Exception {
        browsePartitionListModel.start();
    }

    /**
    * @breif Method to test stop.
    */
    @Test
    public void testStop() throws Exception {
        browsePartitionListModel.stop();
    }

    /**
    * @breif Method to test notifyEvent.
    */
    @Test
    public void testNotifyEvent() throws Exception {
        browsePartitionListModel.notifyEvent(0, "data");
    }

    /**
    * @breif Method to test setEventData.
    */
    @Test
    public void testSetEventData() throws Exception {
        browsePartitionListModel.setEventData(0, "data");
    }

    /**
    * @breif Method to test initBaseModel.
    */
    @Test
    public void testInitBaseModel() throws Exception {
        browsePartitionListModel.initBaseModel(null);
    }

    /**
    * @breif Method to test observeEvent.
    */
    @Test
    public void testObserveEvent() throws Exception {
        browsePartitionListModel.observeEvent(0);
    }

    /**
    * @breif Method to test getConnectionStatus.
    */
    @Test
    public void testGetConnectionStatus() throws Exception {
        int result = browsePartitionListModel.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test getCurrentFragment.
    */
    @Test
    public void testGetCurrentFragment() throws Exception {
        int result = browsePartitionListModel.getCurrentFragment();
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test setCurrentFragment.
    */
    @Test
    public void testSetCurrentFragment() throws Exception {
        browsePartitionListModel.setCurrentFragment(0);
    }

    /**
    * @breif Method to test getAppActiveStatus.
    */
    @Test
    public void testGetAppActiveStatus() throws Exception {
        int result = browsePartitionListModel.getAppActiveStatus();
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test setAppActiveStatus.
    */
    @Test
    public void testSetAppActiveStatus() throws Exception {
        browsePartitionListModel.setAppActiveStatus(0);
    }

    /**
    * @breif Method to test getConnectedDeviceType.
    */
    @Test
    public void testGetConnectedDeviceType() throws Exception {
        int result = browsePartitionListModel.getConnectedDeviceType(0);
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test getJudgementState.
    */
    @Test
    public void testGetJudgementState() throws Exception {
        int result = browsePartitionListModel.getJudgementState(0);
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test playConfirmationTone.
    */
    @Test
    public void testPlayConfirmationTone() throws Exception {
        browsePartitionListModel.playConfirmationTone(0);
    }

    /**
    * @breif Method to test getProjectionType.
    */
    @Test
    public void testGetProjectionType() throws Exception {
        int result = browsePartitionListModel.getProjectionType(0);
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test requestRadioMuteState.
    */
    @Test
    public void testRequestRadioMuteState() throws Exception {
        int result = browsePartitionListModel.requestRadioMuteState();
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test changeRadioMute.
    */
    @Test
    public void testChangeRadioMute() throws Exception {
        browsePartitionListModel.changeRadioMute(0);
    }

    /**
    * @breif Method to test getPhoneCallActiveState.
    */
    @Test
    public void testGetPhoneCallActiveState() throws Exception {
        int result = browsePartitionListModel.getPhoneCallActiveState();
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test getConnectionStatus2.
    */
    @Test
    public void testGetConnectionStatus2() throws Exception {
        int result = browsePartitionListModel.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test getCurrentPlayStatus.
    */
    @Test
    public void testGetCurrentPlayStatus() throws Exception {
        int result = browsePartitionListModel.getCurrentPlayStatus();
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test getShuffleStatus.
    */
    @Test
    public void testGetShuffleStatus() throws Exception {
        int result = browsePartitionListModel.getShuffleStatus();
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test getRepeatStatus.
    */
    @Test
    public void testGetRepeatStatus() throws Exception {
        int result = browsePartitionListModel.getRepeatStatus();
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test switchSource.
    */
    @Test
    public void testSwitchSource() throws Exception {
        browsePartitionListModel.switchSource(0);
    }

    /**
    * @breif Method to test play.
    */
    @Test
    public void testPlay() throws Exception {
        browsePartitionListModel.play();
    }

    /**
    * @breif Method to test pause.
    */
    @Test
    public void testPause() throws Exception {
        browsePartitionListModel.pause();
    }

    /**
    * @breif Method to test skip.
    */
    @Test
    public void testSkip() throws Exception {
        browsePartitionListModel.skip(0, 0);
    }

    /**
    * @breif Method to test jumpToPosition.
    */
    @Test
    public void testJumpToPosition() throws Exception {
        browsePartitionListModel.jumpToPosition(0);
    }

    /**
    * @breif Method to test setShuffleStatus.
    */
    @Test
    public void testSetShuffleStatus() throws Exception {
        browsePartitionListModel.setShuffleStatus(0);
    }

    /**
    * @breif Method to test setRepeatStatus.
    */
    @Test
    public void testSetRepeatStatus() throws Exception {
        browsePartitionListModel.setRepeatStatus(0);
    }

    /**
    * @breif Method to test getErrorStatus.
    */
    @Test
    public void testGetErrorStatus() throws Exception {
        int result = browsePartitionListModel.getErrorStatus();
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test updateSourceOrder.
    */
    @Test
    public void testUpdateSourceOrder() throws Exception {
        browsePartitionListModel.updateSourceOrder(new int[]{0});
    }

    /**
    * @breif Method to test updateFavoriteBarSources.
    */
    @Test
    public void testUpdateFavoriteBarSources() throws Exception {
        browsePartitionListModel.updateFavoriteBarSources(new int[]{0});
    }

    /**
    * @breif Method to test seekMedia.
    */
    @Test
    public void testSeekMedia() throws Exception {
        browsePartitionListModel.seekMedia(null);
    }
}