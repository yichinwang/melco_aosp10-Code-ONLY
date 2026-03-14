/**
 * @file      SourceNotificationsTest.java
 * @brief     This class contains the Junit test case for SourceNotifications.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.Parcelable;

import com.google.common.base.Verify;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.matchers.Any;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;

import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.verifyNoMoreInteractions;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Junit Test class for SourceNotifications.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({IpcRadioServiceManager.class,
        RadioCommonInfo.class,
        LogUtility.class,
        SourceNotifications.class,LogUtility.class
})
@PowerMockListener(AnnotationEnabler.class)
public class SourceNotificationsTest {


    /**
     * Member variable for keeping the instance of SourceNotifications
     */
    public SourceNotifications mSourceNotifications;

    /**
     *
     * Member variable for keeping the instance of Handler
     */
    @Mock
    private Handler mRadioHandler;

    /**
     * Member variable for keeping the instance of announcement Handler
     */
    @Mock
    private Handler mRadioAnnouncementHandler;

    /**
     * Member variable for keeping the instance of announcement Handler
     */
    @Mock
    private Handler mRadioImageInfoHandler;

    /**
     * Member variable for keeping the instance of StationInfo
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Member variable for keeping the instance of MetaInfo
     */
    private MetaInfo mMetaInfo;

    /**
     * Member variable for keeping the instance of PresetInfo
     */
    @Mock
    private PresetInfo mPresetInfo;

    /**
     * Member variable for keeping the instance of PresetInfo
     */
    private int  mScanCompleteValue = 10;

    /**
     * Member variable for keeping the instance of RadioBandManager
     */
    @Mock
    private IpcRadioServiceManager   mIpcRadioServiceManager;


    @Mock
    private AnnouncementInfo mAnnouncementInfo;


    @Mock
    private AnnouncementSettingInfo mAnnouncementSettingInfo;

    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup(){
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(IpcRadioServiceManager.class);
        when(IpcRadioServiceManager.getInstance())
                .thenReturn(mIpcRadioServiceManager);
        mSourceNotifications = new SourceNotifications(mRadioHandler, mRadioAnnouncementHandler,mRadioImageInfoHandler);
    }

    /**
     * @brief Method to test onWaveBandChanged with FM
     */
    @Test
    public void test_onWaveBandChangedBandFm() {
        mSourceNotifications.onWaveBandChanged(mStationInfo);
    }

    /**
     * @brief Method to test onWaveBandChanged with AM
     */
    @Test
    public void test_onWaveBandChangedBandAm() {
        mSourceNotifications.onWaveBandChanged(mStationInfo);
    }

    /**
     * @brief Method to test onWaveBandChanged with None
     */
    @Test
    public void test_onWaveBandChangedBandNone() {
        mSourceNotifications.onWaveBandChanged(mStationInfo);
    }

    /**
     * @brief Method to test onCurrentStationChanged.
     */
    @Test
    public void test_onCurrentStationChanged() {
        MockitoAnnotations.initMocks(this);
        try {
            setReflectPrivateField("mRadioHandler").set(mSourceNotifications, mRadioHandler);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            e.printStackTrace();
        }
        mSourceNotifications.onCurrentStationChanged(mStationInfo);

    }

    /**
     * @brief Method to test onCurrentStationChanged with null.
     */
    @Test
    public void test_onCurrentStationChangedNull() {
        mSourceNotifications.onCurrentStationChanged(mStationInfo);
    }


    /**
     * @brief Method to test onWaveBandChanged.
     */
    @Test
    public void test_onMetaDataChanged() {
        PowerMockito.mockStatic(RadioCommonInfo.class);
        RadioCommonInfo radioCommonInfo = mock(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(radioCommonInfo);
        when(radioCommonInfo.isRadioSource()).thenReturn(true);
        mMetaInfo = new MetaInfo();
        mSourceNotifications.onMetaDataChanged(mMetaInfo);
    }

    /**
     * @brief Method to test onWaveBandChanged with null.
     */
    @Test
    public void test_onMetaDataChangedNull() {
        mSourceNotifications.onMetaDataChanged(null);
    }

    /**
     * @brief Method to test onNotifyScanProgress.
     */
    @Test
    public void test_onNotifyScanProgress() {
        mSourceNotifications.onNotifyScanProgress(100);
    }

    /**
     * @brief Method to test onNotifyScanProgress with zero parameter
     */
    @Test
    public void test_onNotifyScanProgressZero() {
        mSourceNotifications.onNotifyScanProgress(0);
    }

    /**
     * @brief Method to test onNotifyScanProgress with negative parameter
     */
    @Test
    public void test_onNotifyScanProgressNegative() {
        mSourceNotifications.onNotifyScanProgress(-1);
    }

    /**
     * @brief Method to test onRequestStationListComplete with success status.
     */
    @Test
    public void test_onRequestStationListCompleteSuccess() {
        mSourceNotifications.onRequestStationListComplete(
                RadioConstants.TunerResult.TUNER_RESULT_SUCCESS);
    }

    /**
     * @brief Method to test onRequestStationListComplete with fail status.
     */
    @Test
    public void test_onRequestStationListCompleteFail() {
        mSourceNotifications.onRequestStationListComplete(
                RadioConstants.TunerResult.TUNER_RESULT_FAILED);
    }

    /**
     * @brief Method to test onNotifyRequestStationList
     */
    @Test
    public void test_onNotifyRequestStationList() {
        ArrayList<StationInfo> stationList = new ArrayList<>();
        stationList.add(mStationInfo);
        mSourceNotifications.onNotifyRequestStationList(10, stationList);
    }

    /**
     * @brief Method to test onNotifyRequestStationList with null
     */
    @Test
    public void test_onNotifyRequestStationListNull() {
        mSourceNotifications.onNotifyRequestStationList(0, null);
    }

    /**
     * @brief Method to test onSeekComplete
     */
    @Test
    public void test_onSeekComplete() {
        mSourceNotifications.onSeekComplete(RadioConstants.SeekResult.SEEK_RESULT_SUCCESS, mStationInfo);
    }

    /**
     * @brief Method to test onSeekComplete with stationInfo null
     */
    @Test
    public void test_onSeekCompleteStationInfoNull() {
        mSourceNotifications.onSeekComplete(RadioConstants.SeekResult.SEEK_RESULT_SUCCESS, null);
    }

    /**
     * @brief Method to test onTuneComplete
     */
    @Test
    public void test_onTuneComplete() {
        mSourceNotifications.onTuneComplete(mStationInfo);
    }

    /**
     * @brief Method to test onTuneComplete with stationInfo null
     */
    @Test
    public void test_onTuneCompleteStationInfoNull() {
        mSourceNotifications.onTuneComplete(null);
    }

    @Test
    public void test_onTimeFormatChanged() {
        mSourceNotifications.onTimeFormatChanged(mScanCompleteValue);
    }

    @Test
    public void test_onAfStatusChanged() {
        mSourceNotifications.onAfStatusChanged(mScanCompleteValue);
    }

    /**
     * @brief Method to test test_onTuneScanComplete
     */
    @Test
    public void test_onTuneScanComplete() {
        mSourceNotifications.onTuneScanComplete(RadioConstants.SeekResult.SEEK_RESULT_SUCCESS,
                mStationInfo);
    }

    /**
     * @brief Method to test test_onTuneScanComplete with stationInfo null
     */
    @Test
    public void test_onTuneScanCompleteStationInfoNull() {
        mSourceNotifications.onTuneScanComplete(RadioConstants.SeekResult.SEEK_RESULT_SUCCESS,
                null);
    }

    /**
     * @brief Method to test onTuneScanContinue
     */
    @Test
    public void test_onTuneScanContinue() {
        mSourceNotifications.onTuneScanContinue(mStationInfo);
    }

    /**
     * @brief Method to test onTuneScanContinue with stationInfo null
     */
    @Test
    public void test_onTuneScanContinueStationInfoNull() {
        mSourceNotifications.onTuneScanContinue(null);
    }

    /**
     * @brief Method to test onUpdateStationList
     */
    @Test
    public void test_onUpdateStationList() {
        mSourceNotifications.onUpdateStationList(10);
    }

    /**
     * @brief Method to test onUpdateStationList with count 0
     */
    @Test
    public void test_onUpdateStationListCountZero() {
        mSourceNotifications.onUpdateStationList(0);
    }

    /**
     * @brief Method to test onTunerInitialize
     */
    @Test
    public void test_onTunerInitialize() {
        mSourceNotifications.onTunerInitialize();
    }

    /**
     * @brief Method to test onPresetChanged with FM band
     */
    @Test
    public void test_onPresetChangedFm() {
        mSourceNotifications.onPresetChanged(RadioConstants.Band.BAND_FM, 10, mPresetInfo);
    }

    /**
     * @brief Method to test onPresetChanged with AM band
     */
    @Test
    public void test_onPresetChangedAm() {
        mSourceNotifications.onPresetChanged(RadioConstants.Band.BAND_AM, 10, mPresetInfo);
    }

    /**
     * @brief Method to test onPresetChanged with invalid parameters
     */
    @Test
    public void test_onPresetChangedNone() {
        mSourceNotifications.onPresetChanged(RadioConstants.Band.BAND_OFF, 0, null);
    }

    /**
     * @brief Method to test onFailedServiceFollowing
     */
    @Test
    public void test_onFailedServiceFollowing() {

        MockitoAnnotations.initMocks(this);
        try {
            setReflectPrivateField("mRadioHandler").set(mSourceNotifications, mRadioHandler);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            e.printStackTrace();
        }

    }

    /**
     * @brief Method to test onRequestScanStationListComplete
     */
    @Test
    public void test_onRequestScanStationListComplete() {
        mSourceNotifications.onRequestScanStationListComplete(
                RadioConstants.RequestResult.REQUEST_RESULT_COMPLETE, 10);
    }

    /**
     * @brief Method to test onRequestScanStationListComplete with zero count
     */
    @Test
    public void test_onRequestScanStationListCompleteListCountZero() {
        mSourceNotifications.onRequestScanStationListComplete(
                RadioConstants.RequestResult.REQUEST_RESULT_CANCEL, 0);
    }

    /**
     * @brief Method to test onUpdateStationListItem
     */
    @Test
    public void test_onUpdateStationListItem() {
        mSourceNotifications.onUpdateStationListItem(10, mStationInfo);
    }

    /**
     * @brief Method to test onUpdateStationListItem with stationInfo null
     */
    @Test
    public void test_onUpdateStationListItemStationInfoNull() {
        mSourceNotifications.onUpdateStationListItem(0, null);
    }

    /**
     * @brief Method to test onRadioActiveChanged
     */
    @Test
    public void test_onRadioActiveChanged() {
        mSourceNotifications.onRadioActiveChanged(true);
    }

    /**
     * @brief Method to test onScanComplete
     */
    @Test
    public void test_onScanComplete() {
        mSourceNotifications.onScanComplete(mScanCompleteValue);
    }

    /**
     * @brief Method to test onAudioStateChanged
     */
    @Test
    public void test_onAudioStateChanged() {
        mSourceNotifications.onAudioStateChanged(mScanCompleteValue);
    }

    /**
     * @brief Method to test onRequestScanStationListCancel
     */
    @Test
    public void test_onRequestScanStationListCancel() {
        mSourceNotifications.onRequestScanStationListCancel();
    }

    /**
     * @brief Method to test OnAnnouncement
     */
    @Test
    public void testOnAnnouncement() throws Exception {
        mSourceNotifications.onAnnouncement(null);
    }

    /**
     * @brief Method to test OnStationLogoChanged
     */
    @Test
    public void testOnStationLogoChanged() throws Exception {
        mSourceNotifications.onStationLogoChanged(new StationInfo());
    }

    /**
     * @brief Method to test OnAlbumArtChanged
     */
    @Test
    public void testOnAlbumArtChanged() throws Exception {
        mSourceNotifications.onAlbumArtChanged(null);
    }

    /**
     * @brief Method to test OnAnnouncementComplete
     */
    @Test
    public void testOnAnnouncementComplete() throws Exception {
        mSourceNotifications.onAnnouncementComplete();
    }

    /**
     * @brief Method to test OnRequestAlbumArt
     */
    @Test
    public void testOnRequestAlbumArt() throws Exception {
        mSourceNotifications.onRequestAlbumArt(0, null);
    }

    /**
     * @brief Method to test OnRadioDisconnected
     */
    @Test
    public void testOnRadioDisconnected() throws Exception {
        mSourceNotifications.onRadioDisconnected();
    }

    /**
     * @brief Method to test OnAnnouncementSettingChanged
     */
    @Test
    public void testOnAnnouncementSettingChanged() throws Exception {
        List<AnnouncementSettingInfo> announcementInfos = new ArrayList<>();
        announcementInfos.add(mAnnouncementSettingInfo);
        mSourceNotifications.onAnnouncementSettingChanged(announcementInfos);
    }

    @Test
    public void test_onPhoneCallStateChanged() throws Exception {
        mSourceNotifications.onPhoneCallStateChanged(true);
    }

    @Test
    public void test_onRadioPersonalAccountReady() throws Exception {
        mSourceNotifications.onRadioPersonalAccountReady();
    }

    /**
     * @brief Method to test OnMultiAnnouncement
     */
    @Test
    public void testOnMultiAnnouncement() throws Exception {
        List<AnnouncementInfo> announcementInfos = new ArrayList<>();
        announcementInfos.add(mAnnouncementInfo);
        mSourceNotifications.onMultiAnnouncement(announcementInfos);
    }

    @Test
    public void testshowAnnouncementStatusBar() throws Exception {
        AnnouncementInfo announcementInfos = new AnnouncementInfo();
        mSourceNotifications.showAnnouncementStatusBar(announcementInfos);
    }



    /**
     * @brief Method to test onCurrentEpgChanged
     */
    @Test
    public void test_onCurrentEpgChanged() {
        StationIdInfo serviceId = PowerMockito.mock(StationIdInfo.class);
        List<EpgInfo> epgInfoList = new ArrayList<>();
        EpgInfo epgInfo = PowerMockito.mock(EpgInfo.class);
        epgInfoList.add(epgInfo);
        Message message = new Message();
        message.what = RadioConstants.AIDL_NOTIFY_RADIO_EPG_LIST_UPDATE;
        Bundle bundle = new Bundle();
        bundle.putInt(RadioConstants.BUNDLE_EPG_REASON, RadioConstants.EpgReason
                .EPG_UPDATE_REASON_CURRENT_STATION);
        bundle.putParcelable(RadioConstants.BUNDLE_SERVICE_ID, serviceId);
        bundle.putParcelableArrayList(RadioConstants.BUNDLE_EPG_LIST, (ArrayList<? extends Parcelable>) epgInfoList);
        message.setData(bundle);
        mSourceNotifications.onCurrentEpgChanged(RadioConstants.EpgReason
                .EPG_UPDATE_REASON_CURRENT_STATION, serviceId, epgInfoList);
    }

    /**
     * @brief Method to test notifyKeySensePopupStatus
     */
    @Test
    public void test_notifyKeySensePopupStatus() throws Exception {
        mSourceNotifications.notifyKeySensePopupStatus(RadioConstants.ONE_VALUE);
    }


    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mSourceNotifications = null;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return Object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mSourceNotifications.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method to test onDisplayImageTypeChanged
     */
    @Test
    public void test_onDisplayImageTypeChanged()  {
        mSourceNotifications.onDisplayImageTypeChanged(RadioConstants.ONE_VALUE);
    }

}
