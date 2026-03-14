/**
 * @file      SourceNotifications.java
 * @brief     This is the intermediate class between Handler and other classes which notifies
 *            callback to the Media HMI
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.Parcelable;
import android.util.Log;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This class passes the notifications from other classes to the Media Handler.
 */
public class SourceNotifications implements ISourceNotifications {

    /**
     * Member variable for keeping the instances of Handler.
     */
    private final Handler mRadioHandler;

    /**
     * Member variable for keeping the instances of announcement Handler.
     */
    private final Handler mRadioAnnouncementHandler;

    /**
     * Member variable for keeping the instances of image info Handler.
     */
    private final Handler mRadioImageInfoHandler;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility =
            LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);

    /**
     * @brief  This is the default constructor for SourceNotifications.
     * @param  radioHandler : Instance of RadioServiceHandler.
     * @param  radioAnnouncementHandler : Instance of RadioAnnouncementHandler.
     */
    public SourceNotifications(Handler radioHandler, Handler radioAnnouncementHandler, Handler radioImageInfoHandler) {
        mRadioHandler = radioHandler;
        mRadioAnnouncementHandler = radioAnnouncementHandler;
        mRadioImageInfoHandler = radioImageInfoHandler;
    }

    /**
     * @brief This method  is notified when the radio band changed.
     * @param stationInfo : current station information.
     */
    @Override
    public void onWaveBandChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "onWaveBandChanged");
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(RadioConstants.AIDL_NOTIFY_BAND_CHANGE, stationInfo));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is notified when currentStation information is updated.
     * @param stationInfo : current station information.
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "reception handler" + stationInfo.getReception());
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(RadioConstants.AIDL_NOTIFY_STATION_CHANGE, stationInfo));
        if (RadioCommonInfo.getInstance().isRadioSource()) {
            // For passing information to IPC
            IpcRadioServiceManager.getInstance().notifyStationInfoStatus(stationInfo, true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is notified for current station metadata.
     * @param metaInfo : current station metadata information.
     */
    @Override
    public void onMetaDataChanged(MetaInfo metaInfo) {
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(RadioConstants.AIDL_NOTIFY_METADATA_CHANGE, metaInfo));
        if (RadioCommonInfo.getInstance().isRadioSource()) {
            // For passing information to IPC
            IpcRadioServiceManager.getInstance().notifyMetaInfoStatus(metaInfo);
        }
    }

    /**
     * @brief This method is notified when seek is completed or cancelled.
     * @param result : seek status success or cancelled.
     * @param stationInfo : current station information.
     */
    @Override
    public void onSeekComplete(int result, StationInfo stationInfo) {
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(RadioConstants.AIDL_NOTIFY_SEEK_STATUS, result,
                        RadioConstants.HANDLER_DUMMY_VALUE, stationInfo));
    }

    /**
     * @brief This method is notified when tuning is completed.
     * @param stationInfo : current station information.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(RadioConstants.AIDL_NOTIFY_TUNE_STATUS, stationInfo));
    }

    /**
     * @brief This method is notified when seek is completed or cancelled.
     * @param result : scan status success or cancelled.
     * @param stationInfo : current station information.
     */
    @Override
    public void onTuneScanComplete(int result, StationInfo stationInfo) {
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(RadioConstants.AIDL_NOTIFY_TUNE_SCAN_COMPLETE_STATUS,
                        result, RadioConstants.HANDLER_DUMMY_VALUE, stationInfo));
    }

    /**
     * @brief This method is notified when a receivable station is detected during Scan.
     * @param stationInfo : current station information.
     */
    @Override
    public void onTuneScanContinue(StationInfo stationInfo) {
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "onTuneScanContinue");
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(RadioConstants.AIDL_NOTIFY_TUNE_SCAN_CONTINUE_STATUS,
                        stationInfo));
    }

    /**
     * @brief This callback is notified when the visible stationList is updated.
     * @param listSize : new station list size.
     */
    @Override
    public void onUpdateStationList(int listSize) {
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(RadioConstants.AIDL_NOTIFY_STATION_LIST_SIZE,
                        listSize));
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "onUpdateStationList listSize : " + listSize);
    }

    /**
     * @brief This method is notified if all the requested information are acquired after API call
     *        or the request is cancelled.
     * @param result : station list request result.
     */
    @Override
    public void onRequestStationListComplete(int result) {
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(RadioConstants.AIDL_NOTIFY_REQUEST_STATION_LIST_STATUS,
                        result));
    }

    /**
     * @brief This method is notified when tuner initialization completed, after this HMI can
     *        invoke the tuner methods.
     */
    @Override
    public void onTunerInitialize() {
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(RadioConstants.AIDL_NOTIFY_TUNER_INITIALIZE));
    }

    /**
     * @brief This method is notified when preset information is updated.
     * @param band : radio band.
     * @param index : updated Preset number.
     * @param presetInfo : Preset information.
     */
    @Override
    public void onPresetChanged(int band, int index, PresetInfo presetInfo) {
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(RadioConstants.AIDL_NOTIFY_PRESET_STATUS,
                        band, index, presetInfo));
    }

    /**
     * @brief This method is notified in response to station list request.
     * @param index : index of station list.
     * @param stationList : available station list.
     */
    @Override
    public void onNotifyRequestStationList(int index, List<StationInfo> stationList) {
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(RadioConstants.AIDL_NOTIFY_REQUEST_STATION_LIST_UPDATE,
                        index, RadioConstants.HANDLER_DUMMY_VALUE, stationList));
    }

    /**
     * @brief This callback is notified every 1 Step Scan has completed.
     * @param progress : station list scan progress.
     */
    @Override
    public void onNotifyScanProgress(int progress) {
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(RadioConstants.AIDL_NOTIFY_SCAN_PROGRESS, progress));
    }


    /**
     * @brief This method is notified when the station list request is completed.
     * @param result : station list request result.
     * @param listSize : station list size.
     */
    @Override
    public void onRequestScanStationListComplete(int result, int listSize) {
        TraceLog.entryLog();
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(
                        RadioConstants.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_STATUS,
                        RadioConstants.RequestResult.REQUEST_RESULT_COMPLETE, listSize));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is notified when there is an update in the information of the visible
     *        stationList.
     * @param index : list number of the updated station.
     * @param stationInfo : current station information.
     */
    @Override
    public void onUpdateStationListItem(int index, StationInfo stationInfo) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is notified when there is a switching between the bands.
     * @param radioActive : status of radio active.
     */
    @Override
    public void onRadioActiveChanged(boolean radioActive) {
        TraceLog.entryLog();
        mRadioHandler.sendMessage(mRadioHandler.obtainMessage(RadioConstants
                .AIDL_NOTIFY_RADIO_ACTIVE_CHANGED, radioActive));
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is notified when the fast seek is cancelled
     * @param result : status of the scan complete.
     */
    @Override
    public void onScanComplete(int result) {
        TraceLog.entryLog();
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(
                        RadioConstants.AIDL_NOTIFY_SCAN_RESULT_CANCEL, result));
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to set the audio pause/resume status.
     * @param  audioState : Audio state pause or resume.
     */
    @Override
    public void onAudioStateChanged(int audioState) {
        TraceLog.entryLog();
        mRadioHandler.sendMessage(mRadioHandler.obtainMessage(RadioConstants
                .AIDL_NOTIFY_AUDIO_STATE_CHANGED, audioState));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to cancel radio station list scan.
     */
    @Override
    public void onRequestScanStationListCancel() {
        TraceLog.entryLog();
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(
                        RadioConstants.AIDL_NOTIFY_CANCEL_STATION_SCAN));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when receive a radio announcement.
     * @param announcementInfo : announcement information.
     */
    @Override
    public void onAnnouncement(AnnouncementInfo announcementInfo) {
        TraceLog.entryLog();
        mRadioAnnouncementHandler.sendMessage(
                mRadioAnnouncementHandler.obtainMessage(
                        RadioConstants.AIDL_NOTIFY_RADIO_ANNOUNCEMENT, announcementInfo));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for show radio announcement in status bar.
     * @param announcementInfo : announcement information.
     */
    @Override
    public void showAnnouncementStatusBar(AnnouncementInfo announcementInfo) {
        TraceLog.entryLog();
        mRadioAnnouncementHandler.sendMessage(
                mRadioAnnouncementHandler.obtainMessage(
                        RadioConstants.AIDL_NOTIFY_RADIO_ANNOUNCEMENT_STATUS_BAR, announcementInfo));
        TraceLog.exitLog();
    }



    /**
     * @brief This callback is notified when station logo changed.
     * @param stationInfo : Current station information
     */
    @Override
    public void onStationLogoChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        mRadioImageInfoHandler.sendMessage(
                mRadioImageInfoHandler.obtainMessage(
                        RadioConstants.AIDL_NOTIFY_STATION_LOGO_CHANGED, stationInfo));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when receive a radio multi announcement.
     * @param announcements : list of announcements information.
     */
    @Override
    public void onMultiAnnouncement(List<AnnouncementInfo> announcements) {
        TraceLog.entryLog();
        mRadioAnnouncementHandler.sendMessage(
                mRadioAnnouncementHandler.obtainMessage(
                        RadioConstants.AIDL_NOTIFY_RADIO_MULTI_ANNOUNCEMENT, announcements));
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when album art changed.
     * @param metaInfo : Current metadata information
     */
    @Override
    public void onAlbumArtChanged(MetaInfo metaInfo) {
        TraceLog.entryLog();
        mRadioImageInfoHandler.sendMessage(
                mRadioImageInfoHandler.obtainMessage(
                        RadioConstants.AIDL_NOTIFY_ALBUM_ART_CHANGED, metaInfo));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when receive a announcement complete.
     */
    @Override
    public void onAnnouncementComplete() {
        TraceLog.entryLog();
        mRadioAnnouncementHandler.sendMessage(
                mRadioAnnouncementHandler.obtainMessage(
                        RadioConstants.AIDL_NOTIFY_RADIO_ANNOUNCEMENT_COMPLETE));
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified in response of requestAlbumArt api.
     * @param tunerResult : Tuner result value
     * @param metaInfo    : Current metadata information
     */
    @Override
    public void onRequestAlbumArt(int tunerResult, MetaInfo metaInfo) {
        TraceLog.entryLog();
        Message message = new Message();
        message.what = RadioConstants.AIDL_NOTIFY_REQUEST_ALBUM_ART;
        message.arg1 = tunerResult;
        message.obj = metaInfo;
        mRadioImageInfoHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when Radio FW fails.
     */
    @Override
    public void onRadioDisconnected() {
        TraceLog.entryLog();
        mRadioAnnouncementHandler.sendMessage(
                mRadioAnnouncementHandler.obtainMessage(
                        RadioConstants.AIDL_NOTIFY_RADIO_FW_DISCONNECTED));
        TraceLog.exitLog();
    }

    /**
     * @brief This callback notifies to HMI after announcement disable.
     * @param announcementSettingInfoList : Announcement list.
     */
    public void onAnnouncementSettingChanged(@Nullable List<AnnouncementSettingInfo>
                                                     announcementSettingInfoList) {
        TraceLog.entryLog();
        mRadioAnnouncementHandler.sendMessage(
                mRadioAnnouncementHandler.obtainMessage(
                        RadioConstants.AIDL_NOTIFY_ANNOUNCEMENT_CHANGE, announcementSettingInfoList));
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when phone call state change.
     * @param callState : Phone call state.
     */
    @Override
    public void onPhoneCallStateChanged(boolean callState) {
        TraceLog.entryLog();
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(
                        RadioConstants.AIDL_NOTIFY_PHONE_CALL_STATE_CHANGE, callState));
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when radio personal account ready.
     */
    @Override
    public void onRadioPersonalAccountReady() {
        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "onRadioPersonalAccountReady");
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(
                        RadioConstants.AIDL_NOTIFY_RADIO_PERSONAL_ACCOUNT_READY));
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when EPG change updated.
     * @param reason : Reason for EPG update
     * @param serviceId : Station id of notified EPG
     * @param epgs : Updated EPG list
     */
    @Override
    public void onCurrentEpgChanged(int reason, StationIdInfo serviceId, List<EpgInfo> epgs) {
        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "onCurrentEpgChanged");
        Message message = new Message();
        message.what = RadioConstants.AIDL_NOTIFY_RADIO_EPG_LIST_UPDATE;
        Bundle bundle = new Bundle();
        bundle.putInt(RadioConstants.BUNDLE_EPG_REASON, reason);
        bundle.putParcelable(RadioConstants.BUNDLE_SERVICE_ID, serviceId);
        bundle.putParcelableArrayList(RadioConstants.BUNDLE_EPG_LIST, (ArrayList<? extends Parcelable>) epgs);
        message.setData(bundle);
        mRadioHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to set notify time format change.
     * @param timeFormat : updated time format.
     */
    @Override
    public void onTimeFormatChanged(int timeFormat) {
        TraceLog.entryLog();
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(RadioConstants.AIDL_NOTIFY_TIME_FORMAT, timeFormat));
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when AF status change.
     * @param afStatus : Af state.
     */
    @Override
    public void onAfStatusChanged(int afStatus) {
        TraceLog.entryLog();
        mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                "onSourceNotifications" + afStatus);
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(
                        RadioConstants.AIDL_NOTIFY_AF_STATUS_CHANGE, afStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when Slide show status change from
     *         Vehicle Service
     * @param type : settings  state.
     */
    @Override
    public void onDisplayImageTypeChanged(int type) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG,
                "Source Notifications onDisplayImageTypeChanged" + type);
        mRadioImageInfoHandler.sendMessage(
                mRadioHandler.obtainMessage(
                        RadioConstants.AIDL_NOTIFY_SLIDE_SHOW_STATUS_CHANGE, type));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to show keysense popup in radio
     * @param keySenseStatus : Keysense status.
     */
    @Override
    public void notifyKeySensePopupStatus(int keySenseStatus) {
        TraceLog.entryLog();
        mRadioHandler.sendMessage(
                mRadioHandler.obtainMessage(
                        RadioConstants.AIDL_NOTIFY_RADIO_KEYSENSE_POPUP_STATUS, keySenseStatus));
        TraceLog.exitLog();
    }

}
