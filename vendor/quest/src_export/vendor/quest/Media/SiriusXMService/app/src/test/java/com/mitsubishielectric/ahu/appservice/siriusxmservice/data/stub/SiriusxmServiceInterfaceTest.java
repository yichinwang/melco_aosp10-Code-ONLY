/*
 * @file      SiriusxmServiceInterfaceTest.java
 * @brief     SiriusXM Service Interface testing class file.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.stub;

import android.net.Uri;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.stub.SiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmExternalInputKeyCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;



import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Junit Test class for SiriusxmServiceInterface.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmServiceManager.class,
        SiriusxmServiceInterface.class
        ,ExternalInputKeyServiceManager.class, LogUtility.class})
public class SiriusxmServiceInterfaceTest {

    /**
     * Member variable for keeping the SiriusxmServiceManager instance
     */
    @Mock
    SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     * Member variable for keeping the ExternalInputKeyServiceManager instance
     */
    @Mock
    ExternalInputKeyServiceManager mExternalInputKeyServiceManager;

    /**
     * Member variable for keeping the LogUtility instance
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Member variable for keeping the SiriusxmServiceInterface instance
     */
    @InjectMocks
    SiriusxmServiceInterface siriusxmServiceInterface;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        PowerMockito.when(SiriusxmServiceManager.getInstance())
                .thenReturn(mSiriusxmServiceManager);
        PowerMockito.mockStatic(ExternalInputKeyServiceManager.class);
        PowerMockito.whenNew(ExternalInputKeyServiceManager.class)
                .withNoArguments()
                .thenReturn(mExternalInputKeyServiceManager);
        PowerMockito.when(ExternalInputKeyServiceManager.getInstance())
                .thenReturn(mExternalInputKeyServiceManager);

        MockitoAnnotations.initMocks(this);
        TestUtils.setFieldValue("mSiriusxmServiceManager", siriusxmServiceInterface, mSiriusxmServiceManager);
        TestUtils.setFieldValue("mExternalInputKeyServiceManager", siriusxmServiceInterface, mExternalInputKeyServiceManager);
        TestUtils.setFieldValue("mLogUtility", siriusxmServiceInterface, mLogUtility);

    }

    /**
     * @brief Method to test registerAsyncCallBack.
     */
    @Test
    public void testAddTunerCallback() throws Exception {
        ISiriusxmServiceCallback mock = mock(ISiriusxmServiceCallback.class);
        siriusxmServiceInterface.addTunerCallback(mock);
        verify(mSiriusxmServiceManager, times(1)).registerAsyncCallBack(mock);
    }

    /**
     * @brief Method to test registerAsyncCallBack.
     */
    @Test
    public void testSiriusxmServiceInterface() throws Exception {
        SiriusxmServiceInterface obj = new SiriusxmServiceInterface();
        Assert.assertNotNull(obj);
 }

    /**
     * @brief Method to test unregisterAsyncCallBack.
     */
    @Test
    public void testRemoveTunerCallback() throws Exception {
        ISiriusxmServiceCallback mock = mock(ISiriusxmServiceCallback.class);
        siriusxmServiceInterface.removeTunerCallback(mock);
        verify(mSiriusxmServiceManager, times(1)).unregisterAsyncCallBack(mock);

    }

    /**
     * @brief Method to test tuneChannel.
     */
    @Test
    public void testTuneChannel() throws Exception {
        when(mSiriusxmServiceManager.tuneChannel(anyInt(), org.mockito.Matchers.eq(false))).thenReturn(0);
        int result = siriusxmServiceInterface.tuneChannel(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getCurrentChannelInfo.
     */
    @Test
    public void testGetCurrentChannelInfo() throws Exception {
        ChannelInfo expected = new ChannelInfo();
        when(mSiriusxmServiceManager.getCurrentChannelInfo()).thenReturn(expected);
        ChannelInfo result = siriusxmServiceInterface.getCurrentChannelInfo();
        Assert.assertEquals(expected, result);
    }

    /**
     * @brief Method to test getCurrentMetaData.
     */
    @Test
    public void testGetCurrentMetaData() throws Exception {
        MetadataInfo expected = new MetadataInfo();
        when(mSiriusxmServiceManager.getCurrentMetaData()).thenReturn(expected);
        MetadataInfo result = siriusxmServiceInterface.getCurrentMetaData();
        Assert.assertEquals(expected, result);
    }

    /**
     * @brief Method to test getSuperCategoryList.
     */
    @Test
    public void testGetSuperCategoryList() throws Exception {
        List<CategoryInfo> expected = new ArrayList<>();
        siriusxmServiceInterface.getSuperCategoryList();
    }

    /**
     * @brief Method to test getChannelList.
     */
    @Test
    public void testGetChannelList() throws Exception {
        List<ChannelInfo> expected = new ArrayList<>();
        when(mSiriusxmServiceManager.getChannelList()).thenReturn(expected);
        List<ChannelInfo> result = siriusxmServiceInterface.getChannelList();
        Assert.assertEquals(expected, result);
    }

    /**
     * @brief Method to test getForYouCategoryList.
     */
    @Test
    public void testGetForYouList() throws Exception {
        List<ChannelInfo> expected = new ArrayList<>();
        siriusxmServiceInterface.getForYouList();
    }

    /**
     * @brief Method to test requestPlayState.
     */
    @Test
    public void testRequestPlayState() throws Exception {
        when(mSiriusxmServiceManager.requestPlayState(anyInt(), org.mockito.Matchers.eq(true))).thenReturn(0);
        int result = siriusxmServiceInterface.requestPlayState(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestTimeShift.
     */
    @Test
    public void testRequestTimeShift() throws Exception {
        when(mSiriusxmServiceManager.requestTimeShift(anyInt())).thenReturn(0);
        int result = siriusxmServiceInterface.requestTimeShift(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getChannelLogo.
     */
    @Test
    public void testGetChannelLogo() throws Exception {
        when(mSiriusxmServiceManager.getChannelLogo(anyInt())).thenReturn(null);
        Uri result = siriusxmServiceInterface.getChannelLogo(0);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test getLiveSportsChannelList.
     */
    @Test
    public void testGetLiveSportsChannelList() throws Exception {
        siriusxmServiceInterface.getLiveSportsChannelList();
    }

    /**
     * @brief Method to test getFilteredChannelList.
     */
    @Test
    public void testGetFilteredChannelList() throws Exception {
        siriusxmServiceInterface.getFilteredChannelList("","");
    }

    /**
     * @brief Method to test getFilteredCategoryList.
     */
    @Test
    public void testGetFilteredCategoryList() throws Exception {
         siriusxmServiceInterface.getFilteredCategoryList("");
    }

    /**
     * @brief Method to test getArtistAndSongAlerts.
     */
    @Test
    public void testGetArtistAndSongAlerts() throws Exception {
        when(mSiriusxmServiceManager.getArtistAndSongAlerts()).thenReturn(null);
        List<ArtistSongAlertInfo> result = siriusxmServiceInterface.getArtistAndSongAlerts();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test getCurrentArtistAndSongAlertDetails.
     */
    @Test
    public void testGetCurrentArtistAndSongAlertDetails() throws Exception {
        when(mSiriusxmServiceManager.getCurrentArtistAndSongAlertDetails()).thenReturn(null);
        ArtistSongAlertInfo result = siriusxmServiceInterface.getCurrentArtistAndSongAlertDetails();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test addArtistAlert.
     */
    @Test
    public void testAddArtistAlert() throws Exception {
        when(mSiriusxmServiceManager.addArtistAlert(1)).thenReturn(2);
        int result = siriusxmServiceInterface.addArtistAlert(1);
        Assert.assertEquals(2, result);
    }

    /**
     * @brief Method to test addSongAlert.
     */
    @Test
    public void testAddSongAlert() throws Exception {
        when(mSiriusxmServiceManager.addSongAlert(1)).thenReturn(2);
        int result = siriusxmServiceInterface.addSongAlert(1);
        Assert.assertEquals(2, result);
    }

    /**
     * @brief Method to test removeArtistAndSongAlert.
     */
    @Test
    public void testRemoveArtistAndSongAlert() throws Exception {
        when(mSiriusxmServiceManager.removeArtistAndSongAlert(1)).thenReturn(2);

        int result = siriusxmServiceInterface.removeArtistAndSongAlert(1);
        Assert.assertEquals(2, result);
    }

    /**
     * @brief Method to test enableOrDisableArtistAndSongAlert.
     */
    @Test
    public void testEnableOrDisableArtistAndSongAlert() throws Exception {
        when(mSiriusxmServiceManager.enableOrDisableArtistAndSongAlert(1, 1)).thenReturn(2);
        int result = siriusxmServiceInterface.enableOrDisableArtistAndSongAlert(1, 1);
        Assert.assertEquals(2, result);
    }

    /**
     * @brief Method to test enableArtistAndSongAlertAll.
     */
    @Test
    public void testEnableArtistAndSongAlertAll() throws Exception {
        when(mSiriusxmServiceManager.enableArtistAndSongAlertAll(1)).thenReturn(2);
        int result = siriusxmServiceInterface.enableArtistAndSongAlertAll(1);
        Assert.assertEquals(2, result);
    }

    /**
     * @brief Method to test getMetadata.
     */
    @Test
    public void testGetMetadata() throws Exception {
        siriusxmServiceInterface.getMetaDataByChannelNumber(1, false);
    }

    /**
     * @brief Method to test getImageUriString.
     */
    @Test
    public void testGetImageUriString() throws Exception {
        when(mSiriusxmServiceManager.getImageUriString(1, 1)).thenReturn(null);
        Uri result = siriusxmServiceInterface.getImageUriString(1, 1);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test getServiceState.
     */
    @Test
    public void testGetServiceState() throws Exception {
        when(mSiriusxmServiceManager.getServiceState()).thenReturn(2);
        int result = siriusxmServiceInterface.getServiceState();
        Assert.assertEquals(2, result);
    }

    /**
     * @brief Method to test clearCachedBrowseImages.
     */
    @Test
    public void testClearCachedBrowseImages() throws Exception {
        siriusxmServiceInterface.clearCachedBrowseImages();
    }

    /**
     * @brief Method to test asInterface.
     */
    @Test
    public void testAsInterface() throws Exception {
        ISiriusxmServiceInterface result = SiriusxmServiceInterface.asInterface(mock(IBinder.class));
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test asBinder.
     */
    @Test
    public void testAsBinder() throws Exception {
        IBinder result = siriusxmServiceInterface.asBinder();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test onTransact.
     */
    @Test
    public void testOnTransact() throws Exception {
        boolean result = siriusxmServiceInterface.onTransact(0, null, null, 0);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test getMetaDataByChannelNumber.
     */
    @Test
    public void testGetMetaDataByChannelNumber() throws Exception {
         siriusxmServiceInterface.getMetaDataByChannelNumber(7, false);

    }

    /**
     * @brief Method to test getAudioAvailableStatus.
     */
    @Test
    public void testGetAudioAvailableStatus() throws Exception {
         siriusxmServiceInterface.getAudioAvailableStatus();
    }

    /**
     * @brief Method to test getCurrentPlayState.
     */
    @Test
    public void testGetCurrentPlayState() throws Exception {
         siriusxmServiceInterface.getCurrentPlayState();
    }

    /**
     * @brief Method to test getRelatedChannelList.
     */
    @Test
    public void testGetRelatedChannelList() throws Exception {
         siriusxmServiceInterface.getRelatedChannelList();
    }

    /**
     * @brief Method to test getImageTaskState.
     */
    @Test
    public void testGetImageTaskState() throws Exception {
         siriusxmServiceInterface.getImageTaskState(2);
    }

    /**
     * @brief Method to test getCurrentArtistSongAlertCount.
     */
    @Test
    public void testGetCurrentArtistSongAlertCount() throws Exception {
         siriusxmServiceInterface.getCurrentArtistSongAlertCount();
    }

    /**
     * @brief Method to test storePreset.
     */
    @Test
    public void test_storePreset() throws Exception {
         siriusxmServiceInterface.storePreset(1, 1);
    }

    /**
     * @brief Method to test deletePreset.
     */
    @Test
    public void test_deletePreset() throws Exception {
         siriusxmServiceInterface.deletePreset( 1);
    }

    /**
     * @brief Method to test getPresetList.
     */
    @Test
    public void test_getPresetList() throws Exception {
         siriusxmServiceInterface.getPresetList();
    }

    /**
     * @brief Method to test getPresetListVisibleItems.
     */
    @Test
    public void test_getPresetListVisibleItems() throws Exception {
         siriusxmServiceInterface.getPresetListVisibleItems(1);
    }

    /**
     * @brief Method to test getActivePhone.
     */
    @Test
    public void test_getActivePhone() throws Exception {
         siriusxmServiceInterface.getActivePhone();
    }

    /**
     * @brief Method to test dial.
     */
    @Test
    public void test_dial() throws Exception {
         siriusxmServiceInterface.dial("","");
    }

    /**
     * @brief Method to test isActiveCallAvailable.
     */
    @Test
    public void test_isActiveCallAvailable() throws Exception {
         siriusxmServiceInterface.isActiveCallAvailable();
    }

    /**
     * @brief Method to test changeSource.
     */
    @Test
    public void test_changeSource() throws Exception {
         siriusxmServiceInterface.changeSource(1);
    }

    /**
     * @brief Method to test setAudioState.
     */
    @Test
    public void test_setAudioState() throws Exception {
         siriusxmServiceInterface.setAudioState(1);
    }

    /**
     * @brief Method to test getSubscriptionStatus.
     */
    @Test
    public void test_getSubscriptionStatus() throws Exception {
         siriusxmServiceInterface.getSubscriptionStatus();
    }

    /**
     * @brief Method to test getFreeToAirPeriodState.
     */
    @Test
    public void test_getFreeToAirPeriodState() throws Exception {
         siriusxmServiceInterface.getFreeToAirPeriodState();
    }

    /**
     * @brief Method to test getTrialDaysRemaining.
     */
    @Test
    public void test_getTrialDaysRemaining() throws Exception {
         siriusxmServiceInterface.getTrialDaysRemaining();
    }

    /**
     * @brief Method to test getIsSubscribedChannelFta.
     */
    @Test
    public void test_getIsSubscribedChannelFta() throws Exception {
         siriusxmServiceInterface.getIsSubscribedChannelFta();
    }

    /**
     * @brief Method to test getIsSubscribedChannelFta.
     */
    @Test
    public void test_getRadioActive() throws Exception {
         siriusxmServiceInterface.getRadioActive();
    }

    /**
     * @brief Method to test getBlockExplicit.
     */
    @Test
    public void test_getBlockExplicit() throws Exception {
         siriusxmServiceInterface.getBlockExplicit();
    }

    /**
     * @brief Method to test setBlockExplicit.
     */
    @Test
    public void test_setBlockExplicit() throws Exception {
         siriusxmServiceInterface.setBlockExplicit(true);
    }

    /**
     * @brief Method to test getTuneStart.
     */
    @Test
    public void test_getTuneStart() throws Exception {
         siriusxmServiceInterface.getTuneStart();
    }

    /**
     * @brief Method to test setTuneStart.
     */
    @Test
    public void test_setTuneStart() throws Exception {
         siriusxmServiceInterface.setTuneStart(true);
    }

    /**
     * @brief Method to test getRadioId.
     */
    @Test
    public void test_getRadioId() throws Exception {
         siriusxmServiceInterface.getRadioId();
    }

    /**
     * @brief Method to test getContactPhoneNumber.
     */
    @Test
    public void test_getContactPhoneNumber() throws Exception {
         siriusxmServiceInterface.getContactPhoneNumber();
    }

    /**
     * @brief Method to test getAllSportTeamAlerts.
     */
    @Test
    public void test_getAllSportTeamAlerts() throws Exception {
         siriusxmServiceInterface.getAllSportTeamAlerts();
    }

    /**
     * @brief Method to test getAllSportsLeague.
     */
    @Test
    public void test_getAllSportsLeague() throws Exception {
         siriusxmServiceInterface.getAllSportsLeague();
    }

    /**
     * @brief Method to test getSportTeamForLeague.
     */
    @Test
    public void test_getSportTeamForLeague() throws Exception {
         siriusxmServiceInterface.getSportTeamForLeague(1);
    }

    /**
     * @brief Method to test getCurrentSportsAlertDetails.
     */
    @Test
    public void test_getCurrentSportsAlertDetails() throws Exception {
         siriusxmServiceInterface.getCurrentSportsAlertDetails();
    }

    /**
     * @brief Method to test addSportsTeamAlert.
     */
    @Test
    public void test_addSportsTeamAlert() throws Exception {
         siriusxmServiceInterface.addSportsTeamAlert(1, 2,1);
    }

    /**
     * @brief Method to test removeSportsTeamAlert.
     */
    @Test
    public void test_removeSportsTeamAlert() throws Exception {
         siriusxmServiceInterface.removeSportsTeamAlert(1, 2,1);
    }

    /**
     * @brief Method to test toggleSportsTeamAlert.
     */
    @Test
    public void test_toggleSportsTeamAlert() throws Exception {
         siriusxmServiceInterface.toggleSportsTeamAlert(1, 2);
    }

    /**
     * @brief Method to test setUserMessageEventFeedback.
     */
    @Test
    public void test_setUserMessageEventFeedback() throws Exception {
         siriusxmServiceInterface.setUserMessageEventFeedback(anyInt(),anyInt());
    }

    /**
     * @brief Method to test enableAllSportsTeamAlert.
     */
    @Test
    public void test_enableAllSportsTeamAlert() throws Exception {
         siriusxmServiceInterface.enableAllSportsTeamAlert(1);
    }

    /**
     * @brief Method to test setAllNotifications.
     */
    @Test
    public void test_setAllNotifications() throws Exception {
         siriusxmServiceInterface.setAllNotifications(1);
    }

    /**
     * @brief Method to test getAllNotificationStatus.
     */
    @Test
    public void test_getAllNotificationStatus() throws Exception {
         siriusxmServiceInterface.getAllNotificationStatus();
    }

    /**
     * @brief Method to test getAllArtistAndSongAlertStatus.
     */
    @Test
    public void test_getAllArtistAndSongAlertStatus() throws Exception {
         siriusxmServiceInterface.getAllArtistAndSongAlertStatus();
    }

    /**
     * @brief Method to test getAllSportsTeamAlertStatus.
     */
    @Test
    public void test_getAllSportsTeamAlertStatus() throws Exception {
         siriusxmServiceInterface.getAllSportsTeamAlertStatus();
    }

    /**
     * @brief Method to test getCurrentSignalAvailability.
     */
    @Test
    public void test_getCurrentSignalAvailability() throws Exception {
         siriusxmServiceInterface.getCurrentSignalAvailability();
    }

    /**
     * @brief Method to test getChannelAvailability.
     */
    @Test
    public void test_getChannelAvailability() throws Exception {
         siriusxmServiceInterface.getChannelAvailability(1);
    }

    /**
     * @brief Method to test getSiriusxmPreset.
     */
    @Test
    public void test_getSiriusxmPreset() throws Exception {
         siriusxmServiceInterface.getSiriusxmPreset();
    }

    /**
     * @brief Method to test tunePreset.
     */
    @Test
    public void test_tunePreset() throws Exception {
         siriusxmServiceInterface.tunePreset(1);
    }

    /**
     * @brief Method to test setCurrentMessageEventVisible.
     */
    @Test
    public void test_setCurrentMessageEventVisible() throws Exception {
         siriusxmServiceInterface.setCurrentMessageEventVisible(anyInt());
    }

    /**
     * @brief Method to test addSportsTeamAlertState.
     */
    @Test
    public void test_addSportsTeamAlertState() throws Exception {
         siriusxmServiceInterface.addSportsTeamAlertState(1,1,true);
    }

    /**
     * @brief Method to test AudioModeManager.CONFIRMATION_TONE_1 tone
     */
    @Test
    public void test_playConfirmationTone1() throws Exception {
        siriusxmServiceInterface.playConfirmationTone(0);
        verify(mSiriusxmServiceManager, atLeastOnce()).playConfirmationTone(0);
    }

    /**
     * @brief Method to test AudioManager.FX_KEY_CLICK tone
     */
    @Test
    public void test_playSoundEffect0() throws Exception {
        siriusxmServiceInterface.playSoundEffect(0);
        verify(mSiriusxmServiceManager, atLeastOnce()).playSoundEffect(0);
    }

    /**
     * @brief Method to test AudioModeManager.ALERT_TYPE_1 tone
     */
    @Test
    public void test_playAlert0() throws Exception {
        siriusxmServiceInterface.playAlert(0);
        verify(mSiriusxmServiceManager, atLeastOnce()).playAlert(0);
    }

    /**
     * @brief Method to test AudioModeManager.ALERT_TYPE_1 tone
     */
    @Test
    public void test_getCurrentLiveProgress() throws Exception {
        siriusxmServiceInterface.getCurrentLiveProgress();
        verify(mSiriusxmServiceManager, atLeastOnce()).getCurrentLiveProgress();
    }

    /**
     * @brief Method to test tuneToTeamBroadcast
     */
    @Test
    public void test_tuneToTeamBroadcast() throws Exception {
        siriusxmServiceInterface.tuneToTeamBroadcast(1);
        verify(mSiriusxmServiceManager, atLeastOnce()).tuneToTeamBroadcast(1);
    }

    /**
     * @brief Method to test stopDirectTuneLiveUpdate
     */
    @Test
    public void test_stopDirectTuneLiveUpdate() throws Exception {
        siriusxmServiceInterface.stopDirectTuneLiveUpdate();
        verify(mSiriusxmServiceManager, atLeastOnce()).stopDirectTuneLiveUpdate();
    }

    /**
     * @brief Method to test stopDirectTuneLiveUpdate
     */
    @Test
    public void test_getCurrentUpdatedChannelIndex() throws Exception {
        siriusxmServiceInterface.getCurrentUpdatedChannelIndex();
        verify(mSiriusxmServiceManager, atLeastOnce()).getCurrentUpdatedChannelIndex();
    }

    /**
     * @brief Method to test tuneToNextOrPreviousChannel
     */
    @Test
    public void test_tuneToNextOrPreviousChannel() throws Exception {
        siriusxmServiceInterface.tuneToNextOrPreviousChannel(1);
        verify(mSiriusxmServiceManager, atLeastOnce()).tuneChannelWithDirection(1);
    }

    /**
     * @brief Method to test getSupportWebAddress
     */
    @Test
    public void test_getSupportWebAddress() throws Exception {
        siriusxmServiceInterface.getSupportWebAddress();
        verify(mSiriusxmServiceManager, atLeastOnce()).getSupportWebAddress();
    }

    /**
     * @brief Method to test setReplayToggleState
     */
    @Test
    public void test_setReplayToggleState() throws Exception {
        siriusxmServiceInterface.setReplayToggleState(true);
    }

    /**
     * @brief Method to test getReplayToggleState
     */
    @Test
    public void test_getReplayToggleState() throws Exception {
        siriusxmServiceInterface.getReplayToggleState();
    }

    /**
     * @brief Method to test getSoundState
     */
    @Test
    public void test_getSoundState() throws Exception {
        siriusxmServiceInterface.getSoundState();
    }

    /**
     * @brief Method to test tuneChannelWithStep
     */
    @Test
    public void test_tuneChannelWithStep() throws Exception {
        siriusxmServiceInterface.tuneChannelWithStep(1,1);
        verify(mSiriusxmServiceManager, atLeastOnce()).tuneChannelWithStep(1,1);
    }

    /**
     * @brief Method to test tuneChannelWithDirection
     */
    @Test
    public void test_tuneChannelWithDirection() throws Exception {
        siriusxmServiceInterface.tuneChannelWithDirection(1);
        verify(mSiriusxmServiceManager, atLeastOnce()).tuneChannelWithDirection(1);
    }

    /**
     * @brief Method to test removeExternalInputKeyCallback
     */
    @Test
    public void test_removeExternalInputKeyCallback() throws Exception {
        ISiriusxmExternalInputKeyCallback obj = mock(ISiriusxmExternalInputKeyCallback.class);
        siriusxmServiceInterface.removeExternalInputKeyCallback(obj);
        verify(mExternalInputKeyServiceManager, atLeastOnce()).unregisterAsyncExternalInputKeyCallBack(obj);
    }

    /**
     * @brief Method to test addExternalInputKeyCallback
     */
    @Test
    public void test_addExternalInputKeyCallback() throws Exception {
        ISiriusxmExternalInputKeyCallback obj = mock(ISiriusxmExternalInputKeyCallback.class);
        siriusxmServiceInterface.addExternalInputKeyCallback(obj);
        verify(mExternalInputKeyServiceManager, atLeastOnce()).registerAsyncExternalInputKeyCallBack(obj);
    }

    /**
     * @brief Method to test setCurrentHighlightedIndex
     */
    @Test
    public void test_setCurrentHighlightedIndex() throws Exception {
        siriusxmServiceInterface.setCurrentHighlightedIndex(1);
        verify(mSiriusxmServiceManager, atLeastOnce()).setMixedPresetIndex(1);
    }

    /**
     * @brief Method to test getSportsBannerList.
     */
    @Test
    public void test_getSportsBannerList() throws Exception {
        siriusxmServiceInterface.getSportsBannerList();
    }

    /**
     * @brief Method to test getSiriusxmFirmwareInterface.
     */
    @Test
    public void testGetSiriusxmFirmwareInterface() throws Exception {
        siriusxmServiceInterface.getSiriusxmFirmwareInterface();
    }

    /**
     * @brief Method to test cancelTimerTracker.
     */
    @Test
    public void testCancelTimerTracker() throws RemoteException {
        siriusxmServiceInterface.cancelTimerTracker();
    }

    /**
     * @brief Method to test getLoadingStateInfo.
     */
    @Test
    public void testGetLoadingStateInfo() throws RemoteException {
        siriusxmServiceInterface.getLoadingStateInfo();
    }

    /**
     * @brief Method to test getAllChannelList.
     */
    @Test
    public void testGetAllChannelList() throws RemoteException {
        siriusxmServiceInterface.getAllChannelList();
    }

    /**
     * @brief Method to test getSiriusPresetList.
     */
    @Test
    public void testGetSiriusPresetList() throws RemoteException {
        siriusxmServiceInterface.getSiriusPresetList();
    }

    /**
     * @brief Method to test getFallBackStatus.
     */
    @Test
    public void testGetFallBackStatus() {
        siriusxmServiceInterface.getFallBackStatus();
    }

    /**
     * @brief Method to test getStartUpStatus.
     */
    @Test
    public void testGetStartUpStatus() throws RemoteException {
        siriusxmServiceInterface.getStartUpStatus();
    }

    /**
     * @brief Method to test getChannelInfoForDirectTune.
     */
    @Test
    public void testGetChannelInfoForDirectTune() throws RemoteException {
        siriusxmServiceInterface.getChannelInfoForDirectTune();
    }

    /**
     * @brief Method to test setChannelTunedStatus.
     */
    @Test
    public void testSetChannelTunedStatus() {
        siriusxmServiceInterface.setChannelTunedStatus(true);
    }

    /**
     * @brief Method to test getChannelTunedStatus.
     */
    @Test
    public void testGetChannelTunedStatus() {
        siriusxmServiceInterface.getChannelTunedStatus();
    }

    /**
     * @brief Method to test removeInboxMessage.
     */
    @Test
    public void testRemoveInboxMessage() throws RemoteException {
       siriusxmServiceInterface.removeInboxMessage("");
    }

    /**
     * @brief Method to test setUserMessageEventFeedbackWithGuId.
     */
    @Test
    public void testSetUserMessageEventFeedbackWithGuId() throws RemoteException {
        siriusxmServiceInterface.setUserMessageEventFeedbackWithGuId(1,"");
    }

    /**
     * @brief Method to test getSiriusxmDiagnosticInterface.
     */
    @Test
    public void testGetSiriusxmDiagnosticInterface() throws RemoteException {
        siriusxmServiceInterface.getSiriusxmDiagnosticInterface();
    }

    /**
     * @brief Method to test setIGNstatus.
     */
    @Test
    public void testSetIGNstatus() throws RemoteException {
        siriusxmServiceInterface.setIGNstatus(true);
    }

    /**
     * @brief Method to test getIGNstatus.
     */
    @Test
    public void testGetIGNstatus() throws RemoteException {
        siriusxmServiceInterface.getIGNstatus();
    }
}

