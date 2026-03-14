/**
 * @file      ISourceNotifications.java
 * @brief     This is the interface which contains all the notifications which is
 *            passed to MediaHMI
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

import java.util.List;

/**
 * @brief Interfaces for the notifications to Media HMI.
 */
public interface ISourceNotifications {

    /**
     * @brief This callback  is notified when the radio band changed.
     * @param stationInfo : current station information.
     */
    void onWaveBandChanged(StationInfo stationInfo);

    /**
     * @brief This callback is notified when currentStation information is updated.
     * @param stationInfo : current station information.
     */
    void onCurrentStationChanged(StationInfo stationInfo);

    /**
     * @brief This callback is notified for current station metadata.
     * @param metaInfo : current station metadata information.
     */
    void onMetaDataChanged(MetaInfo metaInfo);

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : seek status success or cancelled.
     * @param stationInfo : current station information.
     */
    void onSeekComplete(int result, StationInfo stationInfo);

    /**
     * @brief This callback is notified when tuning is completed.
     * @param stationInfo : current station information.
     */
    void onTuneComplete(StationInfo stationInfo);

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : scan status success or cancelled.
     * @param stationInfo : current station information.
     */
    void onTuneScanComplete(int result, StationInfo stationInfo);

    /**
     * @brief This callback is notified when a receivable station is detected during Scan.
     * @param stationInfo : current station information.
     */
    void onTuneScanContinue(StationInfo stationInfo);

    /**
     * @brief This callback is notified when the visible stationList is updated.
     * @param listSize : new station list size.
     */
    void onUpdateStationList(int listSize);

    /**
     * @brief This callback is notified every 1 Step Scan has completed.
     * @param progress : station list scan progress.
     */
    void onNotifyScanProgress(int progress);

    /**
     * @brief This callback is notified if all the requested information are acquired after API call
     *        or the request is cancelled.
     * @param result : station list request result.
     */
    void onRequestStationListComplete(int result);

    /**
     * @brief This callback is notified when tuner initialization completed, after this HMI
     *        can invoke the tuner methods.
     */
    void onTunerInitialize();

    /**
     * @brief This callback is notified when preset information is updated.
     * @param band : radio band.
     * @param index : updated Preset number.
     * @param presetInfo : Preset information.
     */
    void onPresetChanged(int band, int index, PresetInfo presetInfo);

    /**
     * @brief This callback is notified in response to station list request.
     * @param index : index of station list.
     * @param stationList : available station list.
     */
    void onNotifyRequestStationList(int index, List<StationInfo> stationList);


    /**
     * @brief This callback is notified when the station list request is completed.
     * @param result : station list request result.
     * @param listSize : station list size.
     */
    void onRequestScanStationListComplete(int result, int listSize);

    /**
     * @brief This callback is notified when there is an update in the information of the visible
     *        stationList.
     * @param index : list number of the updated station.
     * @param stationInfo : current station information.
     */
    void onUpdateStationListItem(int index, StationInfo stationInfo);

    /**
     * @brief This callback is notified when there is a switching between the bands.
     * @param radioActive : status of radio active.
     */
    void onRadioActiveChanged(boolean radioActive);

    /**
     * @brief This callback is notified when fast seek is cancelled.
     * @param result : status of seek complete.
     */
    void onScanComplete(int result);

    /**
     * @brief This callback is notified when audio state is changed.
     * @param audioState : Audio state pause or resume.
     */
    void onAudioStateChanged(int audioState);

    /**
     * @brief This method is called to cancel radio station scan.
     */
    void onRequestScanStationListCancel();

    /**
     * @brief This method is called for radio announcement.
     * @param announcementInfo : announcement information.
     */
    void onAnnouncement(AnnouncementInfo announcementInfo);

    /**
     * @brief This method is called for show radio announcement in status bar.
     * @param announcementInfo : announcement information.
     */
    void showAnnouncementStatusBar(AnnouncementInfo announcementInfo);

    /**
     * @brief This method is called for radio multi announcement.
     * @param announcements : list of announcements information.
     */
    void onMultiAnnouncement(List<AnnouncementInfo> announcements);

    /**
     * @brief This method is called for radio announcement complete.
     */
    void onAnnouncementComplete();

    /**
     * @brief This callback is notified when station logo changed.
     * @param stationInfo : Current station information
     */
    void onStationLogoChanged(StationInfo stationInfo);

    /**
     * @brief This callback is notified when album art changed.
     * @param metaInfo : Current metadata information
     */
    void onAlbumArtChanged(MetaInfo metaInfo);

    /**
     * @brief This callback is notified HMI request album art.
     * @param tunerResult : Tuner result value.
     * @param metaInfo    : Current metadata information
     */
    void onRequestAlbumArt(int tunerResult, MetaInfo metaInfo);

    /**
     * @brief This callback is notified when Radio FW fails.
     */
    void onRadioDisconnected();

    /**
     * @brief This callback notifies to HMI after announcement disable.
     * @param announcementSettingInfoList : announcement list.
     */
    void onAnnouncementSettingChanged(@Nullable List<AnnouncementSettingInfo>
                                              announcementSettingInfoList);

    /**
     * @brief This callback is notified when phone call state change.
     * @param callState : Phone call state.
     */
    void onPhoneCallStateChanged(boolean callState);

    /**
     * @brief This callback is notified when radio personal account ready.
     */
    void onRadioPersonalAccountReady();

    /**
     * @brief This callback is notified when EPG change updated.
     * @param reason : Reason for EPG update
     * @param serviceId : Station id of notified EPG
     * @param epgs : Updated EPG list
     */
    void onCurrentEpgChanged(int reason, StationIdInfo serviceId, List<EpgInfo> epgs);

    /**
     * @brief This method is to set notify time format change
     * @param timeFormat : updated time format.
     */
    void onTimeFormatChanged(int timeFormat);

    /**
     * @brief This callback is notified when Af status changes.
     */
    void onAfStatusChanged(int afStatus);

    /**
     * @brief This callback is notified when Slide show settings status changes.
     */
    void onDisplayImageTypeChanged(int type);

    /**
     * @brief This method will call to show key sense popup.
     * @param keySenseStatus : Variable which indicate seat belt is buckled while driving.
     */
    void notifyKeySensePopupStatus(int keySenseStatus);
}
