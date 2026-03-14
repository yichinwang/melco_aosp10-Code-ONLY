/**
 * @file       IMediaServiceNotificationsTest.java
 * @brief      This file contains implementation of IMediaServiceNotificationsTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.ProjectionDeviceInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;


/**
 * @brief This class contains implementation of for IMediaServiceNotificationsTest class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({IMediaServiceNotifications.class})

public class IMediaServiceNotificationsTest {

    /**
    * Variable to store the object of IMediaServiceNotifications.
    */
    IMediaServiceNotifications iMediaServiceNotifications = null;

    /**
     * Variable to store the object of DeviceConnectionInfo.
     */
   @Mock
   private DeviceConnectionInfo DeviceConnectionInfo;

    /**
     * Variable to store the object of ControllerList.
     */
    @Mock
    private ControllerList controllerList;

    /**
     * Variable to store the object of ProjectionDeviceInfo.
     */
    @Mock
    private ProjectionDeviceInfo projectionDevice;

    /**
     * Variable to store the object of VolumeData.
     */
    @Mock
    private VolumeData volumeData;

    /**
    * @breif Method to set variable before starting the test.
    */
    @Before
    public void setUp() {
        iMediaServiceNotifications = spy(IMediaServiceNotifications.class);
    }

    /**
    * @breif Method to test OnNotifySourceStateChange call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifySourceStateChange() throws Exception {
        iMediaServiceNotifications.onNotifySourceStateChange(new SourceStateInfo(0));
    }

    /**
    * @breif Method to test OnNotifyPlayStatus call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyPlayStatus() throws Exception {
        iMediaServiceNotifications.onNotifyPlayStatus(0);
    }

    /**
    * @breif Method to test OnNotifyTrackChange call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyTrackChange() throws Exception {
        TrackInfo mock = mock(TrackInfo.class);
        iMediaServiceNotifications.onNotifyTrackChange(mock);
    }

    /**
    * @breif Method to test OnNotifyProgressUpdate call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyProgressUpdate() throws Exception {
        iMediaServiceNotifications.onNotifyProgressUpdate(new MediaProgress(0, 0));
    }

    /**
    * @breif Method to test OnNotifyDeviceConnection call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyDeviceConnection() throws Exception {
        iMediaServiceNotifications.onNotifyDeviceConnection(new DeviceConnectionInfo(0, 0, 0));
    }

    /**
    * @breif Method to test OnNotifyShuffleStatus call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyShuffleStatus() throws Exception {
        iMediaServiceNotifications.onNotifyShuffleStatus(0);
    }

    /**
     * @breif Method to test onNotifyThumbUpChanged call in IMediaServiceNotifications.
     */
    @Test
    public void testOnNotifyThumbUpChanged_true() throws Exception {
        iMediaServiceNotifications.onNotifyThumbUpChanged(true);
    }

    /**
     * @breif Method to test onNotifyThumbUpChanged call in IMediaServiceNotifications.
     */
    @Test
    public void testOnNotifyThumbUpChanged_false() throws Exception {
        iMediaServiceNotifications.onNotifyThumbUpChanged(false);
    }

    /**
     * @breif Method to test onNotifyThumbDownChanged call in IMediaServiceNotifications.
     */
    @Test
    public void testOnNotifyThumbDownChanged_true() throws Exception {
        iMediaServiceNotifications.onNotifyThumbDownChanged(true);
    }

    /**
     * @breif Method to test onNotifyThumbDownChanged call in IMediaServiceNotifications.
     */
    @Test
    public void testOnNotifyThumbDownChanged_false() throws Exception {
        iMediaServiceNotifications.onNotifyThumbDownChanged(false);
    }

    /**
    * @breif Method to test OnNotifyRepeatStatus call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyRepeatStatus() throws Exception {
        iMediaServiceNotifications.onNotifyRepeatStatus(0);
    }

    /**
    * @breif Method to test OnNotifyFileError call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyFileError() throws Exception {
        iMediaServiceNotifications.onNotifyFileError(0);
    }

    /**
    * @breif Method to test OnNotifyFavoriteChange call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyFavoriteChange() throws Exception {
        iMediaServiceNotifications.onNotifyFavoriteChange(new int[]{0});
    }

    /**
    * @breif Method to test OnNotifyIndexingStatus call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyIndexingStatus() throws Exception {
        iMediaServiceNotifications.onNotifyIndexingStatus(new MediaIndexingStatus(0, 0));
    }

    /**
    * @breif Method to test OnNotifyEqualizerStatus call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyEqualizerStatus() throws Exception {
        iMediaServiceNotifications.onNotifyEqualizerStatus(new EqualizerValues(0, 0, 0));
    }

    /**
    * @breif Method to test OnNotifyAuxVolumeOffsetStatus call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyAuxVolumeOffsetStatus() throws Exception {
        iMediaServiceNotifications.onNotifyAuxVolumeOffsetStatus(0);
    }

    /**
    * @breif Method to test OnNotifyBalanceFadeChange call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyBalanceFadeChange() throws Exception {
        iMediaServiceNotifications.onNotifyBalanceFadeChange(new BalanceFadeValues(0, 0, 0, 0f, 0f));
    }

    /**
    * @breif Method to test OnNotifySpeedAdjustedVolumeChange call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifySpeedAdjustedVolumeChange() throws Exception {
        iMediaServiceNotifications.onNotifySpeedAdjustedVolumeChange(0);
    }

    /**
    * @breif Method to test OnNotifySurroundSoundChange call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifySurroundSoundChange() throws Exception {
        iMediaServiceNotifications.onNotifySurroundSoundChange(0);
    }

    /**
    * @breif Method to test OnNotifyAutoRadioStatus call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyAutoRadioStatus() throws Exception {
        iMediaServiceNotifications.onNotifyAutoRadioStatus(0);
    }

    /**
    * @breif Method to test OnNotifyRadioOffWithDoorStatus call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyRadioOffWithDoorStatus() throws Exception {
        iMediaServiceNotifications.onNotifyRadioOffWithDoorStatus(0);
    }

    /**
    * @breif Method to test OnNotifyAutoPlayStatus call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyAutoPlayStatus() throws Exception {
        iMediaServiceNotifications.onNotifyAutoPlayStatus(0);
    }

    /**
    * @breif Method to test OnNotifyCategoryListItems call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyCategoryListItems() throws Exception {
        BrowseList mock = mock(BrowseList.class);
        iMediaServiceNotifications.onNotifyCategoryListItems(mock);
    }

    /**
    * @breif Method to test OnNotifyCoverArtPath call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyCoverArtPath() throws Exception {
        iMediaServiceNotifications.onNotifyCoverArtPath("coverArtPath");
    }

    /**
     * @breif Method to test onNotifyMspLogoPath call in IMediaServiceNotifications.
     */
    @Test
    public void testOnNotifyMspLogoPath() throws Exception {
        iMediaServiceNotifications.onNotifyMspLogoPath("mspLogoPath");
    }

    /**
    * @breif Method to test OnNotifyCurrentTrackListItems call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyCurrentTrackListItems() throws Exception {
        iMediaServiceNotifications.onNotifyCurrentTrackListItems(mock(BrowseList.class));
    }

    /**
    * @breif Method to test OnNotifyDdStateChanged call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyDdStateChanged() throws Exception {
        iMediaServiceNotifications.onNotifyDdStateChanged(0, 0);
    }

    /**
    * @breif Method to test OnNotifyPersonalAccountUpdated call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyPersonalAccountUpdated() throws Exception {
        iMediaServiceNotifications.onNotifyPersonalAccountUpdated(0);
    }

    /**
    * @breif Method to test OnNotifyMtpBrowseListSize call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyMtpBrowseListSize() throws Exception {
        iMediaServiceNotifications.onNotifyMtpBrowseListSize(0);
    }

    /**
    * @breif Method to test OnNotifyCameraStatus call in IMediaServiceNotifications.
    */
    @Test
    public void testOnNotifyCameraStatus() throws Exception {
        iMediaServiceNotifications.onNotifyCameraStatus(0);
    }

    /**
    * @breif Method to test onNotifyBtNowPlayingChange call in IMediaServiceNotifications.
    */
    @Test
    public void test_onNotifyBtNowPlayingChange() throws Exception {
        iMediaServiceNotifications.onNotifyBtNowPlayingChange();
    }

    /**
     * @breif Method to test onNotifyBtNowPlayingChange call in IMediaServiceNotifications.
     */
    @Test
    public void test_onNotifyDeviceConnectionChange() throws Exception {
        iMediaServiceNotifications.onNotifyDeviceConnectionChange(DeviceConnectionInfo);
    }

    /**
     * @breif Method to test onNotifyControllerChanged call in IMediaServiceNotifications.
     */
    @Test
    public void test_onNotifyControllerChanged() throws Exception {
        iMediaServiceNotifications.onNotifyControllerChanged(controllerList);
    }

    /**
     * @breif Method to test onNotifyControllerChanged_notNull call in IMediaServiceNotifications.
     */
    @Test
    public void test_onNotifyControllerChanged_notNull() throws Exception {
        iMediaServiceNotifications.onNotifyControllerChanged(controllerList);
        assertNotNull(controllerList);

    }

    /**
     * @breif Method to test onNotifyProjectionDevices call in IMediaServiceNotifications.
     */
    @Test
    public void test_onNotifyProjectionDevices() throws Exception {
        iMediaServiceNotifications.onNotifyProjectionDevices(projectionDevice);
    }


    /**
     * @breif Method to test onNotifyProjectionPlayStatus call in IMediaServiceNotifications.
     */
    @Test
    public void test_onNotifyProjectionPlayStatus() throws Exception {
        iMediaServiceNotifications.onNotifyProjectionPlayStatus(true);
    }

    /**
     * @breif Method to test onNotifyMtpAvailableCharacterCandidates call in IMediaServiceNotifications.
     */
    @Test
    public void test_onNotifyMtpAvailableCharacterCandidates() throws Exception {
        iMediaServiceNotifications.onNotifyMtpAvailableCharacterCandidates("Data");
    }


    /**
     * @breif Method to test NotifyProjectionSourceActiveStatus call in IMediaServiceNotifications.
     */
    @Test
    public void testNotifyProjectionSourceActiveStatus() throws Exception {
        iMediaServiceNotifications.notifyProjectionSourceActiveStatus(true);
    }


    /**
     * @breif Method to test NotifyProjectionSourceActiveStatus call in IMediaServiceNotifications.
     */
    @Test
    public void testNotifyEmergencyCallStatus() throws Exception {
        iMediaServiceNotifications.notifyEmergencyCallStatus(Constants.EPhoneCallStatus.STARTED);
    }

    /**
     * @breif Method to test notifyLoadInitialBrowseScreen call in IMediaServiceNotifications.
     */
    @Test
    public void testNotifyLoadInitialBrowseScreen() {
        iMediaServiceNotifications.notifyLoadInitialBrowseScreen();
    }

    /**
     * @breif Method to test notifyDabPresenceChanged call in IMediaServiceNotifications.
     */
    @Test
    public void test_notifyDabPresenceChanged() {
        iMediaServiceNotifications.notifyDabPresenceChanged();
    }

    /**
     * @breif Method to test_onNotifyAlexaPresenceChange call in IMediaServiceNotifications.
     */
    @Test
    public void test_onNotifyAlexaPresenceChange_present() {
        iMediaServiceNotifications.onNotifyAlexaPresenceChange(Constants.AlexaPresence.PRESENT);
    }

    /**
     * @breif Method to test_onNotifyAlexaPresenceChange call in IMediaServiceNotifications.
     */
    @Test
    public void test_onNotifyAlexaPresenceChange_absent() {
        iMediaServiceNotifications.onNotifyAlexaPresenceChange(Constants.AlexaPresence.ABSENT);
    }

    /**
     * @breif Method to test notifyTopActivityChange call in IMediaServiceNotifications.
     */
    @Test
    public void test_notifyTopActivityChange() {
        iMediaServiceNotifications.notifyTopActivityChange("topActivity");
    }

    /**
     * @breif Method to test notifyAllVolumeLevel call in IMediaServiceNotifications.
     */
    @Test
    public void test_notifyAllVolumeLevel() {
        iMediaServiceNotifications.notifyAllVolumeLevel(volumeData);
    }

    /**
     * @breif Method to test onNotifyLoudnessStatus call in IMediaServiceNotifications.
     */
    @Test
    public void test_onNotifyLoudnessStatus() {
        iMediaServiceNotifications.onNotifyLoudnessStatus(1);
    }



}