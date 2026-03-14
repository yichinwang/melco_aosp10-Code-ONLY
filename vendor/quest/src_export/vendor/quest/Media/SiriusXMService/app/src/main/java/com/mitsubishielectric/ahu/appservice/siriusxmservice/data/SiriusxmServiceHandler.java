/**
 * @file      SiriusxmServiceHandler.java
 * @brief     This is notifying aidl broadcast from to Media HMI.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Archana
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.BrowseChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfoList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.DownloadingImageStatus;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ForYouInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LeagueInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.NowPlayingSportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PlayHeadControl;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.UserMessageInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for SiriusxmServiceHandler class.
 *        Handler class for notifying aidl broadcast from to Media HMI.
 *        This will avoid concurrent notification.
 */

public class SiriusxmServiceHandler extends Handler {

    /**
     * Member variable for keeping the instance of SiriusxmServiceManager.
     */
    private final WeakReference<SiriusxmServiceManager> mSiriusxmServiceInstance;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief This is the default constructor for SiriusxmServiceHandler.
     */
    SiriusxmServiceHandler(SiriusxmServiceManager siriusxmServiceManager) {
        super(Looper.getMainLooper());
        mSiriusxmServiceInstance = new WeakReference<>(siriusxmServiceManager);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
    }

    /**
     * @brief     This method is called when the sendMessage() method of handler is called.
     * @param     msg : Instance of Message, which contains the information passed through
     *            the callback.
     * @exception RemoteException : Thrown in case of Binder remote-invocation fails.
     * @exception IllegalStateException : Thrown when method has been invoked at an
     *            inappropriate time.
     * @exception NullPointerException : Thrown in case of null values where an object is required.
     */
    @Override
    public void handleMessage(Message msg) {
        super.handleMessage(msg);
        TraceLog.entryLog();

        SiriusxmServiceManager siriusxmServiceManager = mSiriusxmServiceInstance.get();
        if (siriusxmServiceManager != null && siriusxmServiceManager.getCallbackList() != null) {
            int broadcastCount = siriusxmServiceManager.beginBroadcast();

            try {
                for (int index = 0; index < broadcastCount; index++) {

                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            "handleMessage : incoming - " + msg.what);
                    mLogUtility.info(SiriusServiceLogIds.SERVICE_HANDLER_HANDLE_MESSAGE,
                            "handleMessage : incoming -" + msg.what);
                    if (SiriusxmCommonInfo.getInstance().isOnAppStop()) {
                        mLogUtility.info(SiriusServiceLogIds.SXM_EMMA_HELPER, "onAppStop true " + msg.what);
                        if (msg.what == SiriusxmConstants.AIDL_NOTIFY_VEHICLE_POWER_SERVICE_ON_APP_STOP) {
                            siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .notifyVehiclePowerServiceOnAppStop();
                            mLogUtility.info(SiriusServiceLogIds.SXM_EMMA_HELPER, "onAppStop notified to HMI");
                        } else if (msg.what == SiriusxmConstants.AIDL_NOTIFY_SERVICE_STATE) {
                            siriusxmServiceManager.getCallbackList().getBroadcastItem(
                                    index).onNotifyServiceState((int) msg.obj);
                            mLogUtility.info(SiriusServiceLogIds.SXM_EMMA_HELPER, "AIDL_NOTIFY_SERVICE_STATE to HMI");
                        } else {
                            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "No callback required to Hmi");
                        }
                    } else {
                        switch (msg.what) {
                            case SiriusxmConstants.AIDL_NOTIFY_PLAY_STATE:
                                siriusxmServiceManager.getCallbackList()
                                        .getBroadcastItem(index)
                                        .onNotifyPlayState((int) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_TIME_SHIFT:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyTimeShift((int) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_CHANNEL_LIST:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyChannelList();
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyChannelListChangeEvent();
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_CHANNEL_LIST_LOGO_READY:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyChannelListLogo((String) msg.obj, msg.arg1);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_CHANNEL_CHANGE:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyChannelChange((ChannelInfo) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_METADATA_CHANGE:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyMetaDataChange((MetadataInfo) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_BAND_CHANGE:
                                siriusxmServiceManager.getCallbackList().getBroadcastItem(
                                    index).notifyWaveBandChange((int) msg.obj);

                                break;
                            case SiriusxmConstants.AIDL_NOTIFY_SERVICE_STATE:
                                siriusxmServiceManager.getCallbackList().getBroadcastItem(
                                    index).onNotifyServiceState((int) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_SUPER_CATEGORY_LIST:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .notifySuperCategoryList((CategoryInfoList) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_CATEGORY_LIST:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .notifyCategoryList((CategoryInfoList) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_FILTERED_CHANNEL_LIST:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .notifyFilteredChannelList((BrowseChannelInfo) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_LIVE_SPORTS_INFO_LIST:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .notifyLiveSportsList((List<MetadataInfo>) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_TUNE_REQUEST:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyTuneRequestEvent(msg.arg1, (boolean) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_AUDIO_AVAILABILITY:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyAudioAvailable(msg.arg1, (boolean) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_RELATED_CHANNEL_LIST:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyRelatedChannelList((List<ChannelInfo>) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_FOR_YOU_LIST:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .notifyForYouList((List<ForYouInfo>) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_IMAGE_STATE:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyImageUpdateState((DownloadingImageStatus) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_FAMILY_SAFE:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyFamilySafeValue((boolean) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_TUNE_START:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyTuneStartValue((boolean) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_CONTACT_PHONE_NUMBER:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyContactPhoneNumber((String) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_CURRENT_SPORTS_TEAM_ALERT:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyCurrentSportsTeamDetails((NowPlayingSportsTeamAlertInfo) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_FAVORITE_SPORTS_TEAM_LIST:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyFavouriteSportsTeamList((List<SportsTeamAlertInfo>) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_SPORTS_LEAGUE_LIST:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifySportsLeagueList((List<LeagueInfo>) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_SPORTS_TEAM_LIST_FOR_LEAGUE:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifySportsTeamListForLeague(msg.arg1, (List<SportsTeamAlertInfo>) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_USER_MESSAGE_NOTIFICATION:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyUserMessageNotification((UserMessageInfo) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_SCREEN_NAVIGATION_EVENT:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyScreenNavigationEvent((String) msg.obj,
                                            msg.getData()
                                                    .getString(SiriusxmConstants.SCREEN_NAVIGATION_PARAM,
                                                            null));
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_ALL_NOTIFICATION_STATUS:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyAllNotificationStatus((boolean) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_ALL_ARTIST_SONG_ALERT_STATUS:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyAllArtistSongAlertStatus((boolean) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_ALL_SPORT_TEAM_NOTIFICATION_STATUS:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyAllSportsTeamAlertStatus((boolean) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_SIGNAL_STATE_CHANGE_EVENT:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifySignalStateChangeEvent((boolean) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_PRESET_STATUS:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onPresetChanged(msg.arg2,
                                            (SiriusxmPresetInfo) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_PRESET_ACCOUNT_SXM_STATUS:
                                siriusxmServiceManager.getCallbackList().getBroadcastItem(index)
                                    .onPresetAccountSxmChanged(msg.arg1, (SiriusxmPresetInfo) msg
                                            .obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_CALL_STATUS_CHANGE:
                                siriusxmServiceManager.getCallbackList().getBroadcastItem(index)
                                    .notifyCallStatusChanged((boolean) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_NOT_CHANNEL_AVAILABLE:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyChannelNotAvailable();
                                break;
                            case SiriusxmConstants.AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .notifyAntennaStateChangeEvent((boolean) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_BT_PROFILE_CHANGE:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .notifyProfileStatusChanged((boolean) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_SXM_CREATE_OR_SWITCH_PROFILE_STATUS:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyProfileCreateOrSwitch(msg.arg1, msg.arg2);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_SXM_DELETE_PROFILE_STATUS:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyProfileDelete((int) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_SXM_PRESET_LIST:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifySiriusxmPresetList((List<SiriusxmPresetInfo>) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_SXM_PRESET_GAME_EVENT:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyPresetGameEventInfo((SiriusxmPresetInfo) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_SXM_PRESET_TUNE_FAILED:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyPresetTuneFailed((int) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_SXM_SUBSCRIPTION_CHANGE:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifySubscriptionStatusChange((int) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_LIVE_PROGRESS_CHANGE:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyLiveProgressChange((LiveProgress) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_DIRECT_TUNE_LIVE_METADATA:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyDirectTuneLiveMetaData((MetaData) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_LIVE_SPORTS_CHANGE:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .notifyLiveSportsUpdate();
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_LOGO_UPDATE_EVENT:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyLogoUpdateEvent((int) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_UPDATE_LOWEST_PRESET:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyUpdateLowestIndexPreset();
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_SPORTS_TEAM_ALERT_STATUS:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifySportsTeamAlertStatus(msg.arg1, msg.arg2);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_SPORTS_BANNER_LIST:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .notifySportsBannerEvent((List<ChannelInfo>) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_USER_INBOX_MESSAGE_CHANGE_EVENT:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .notifyUserInboxMessageChangeEvent((ArrayList<String>) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_ALL_INBOX_MESSAGES:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .notifyAllInboxMessages((ArrayList<UserMessageInfo>) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_PLAY_HEAD_CONTROL:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .notifyPlayHeadControl((PlayHeadControl) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_IVSM_AUDIO_PLAY_COMPLETE:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyIvsmAudioPlayCompleteEvent();
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_VEHICLE_POWER_SERVICE_ON_APP_STOP:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .notifyVehiclePowerServiceOnAppStop();
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_RELATED_LIST_API_ERROR:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyRelatedListError();
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_FAULT_EVENT:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyFaultEvent((int) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_SXM_KEY_SENSE_POPUP_STATUS:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifySiriusKeySensePopupStatus((int) msg.obj);
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_TUNE_STARTED_EVENT:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyTuneStartedEvent();
                                break;

                            case SiriusxmConstants.AIDL_NOTIFY_STATUS_BAR:
                                siriusxmServiceManager.getCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyStatusBar((int) msg.obj);
                                break;

                            default:
                                mLogUtility.info(SiriusServiceLogIds.SERVICE_HANDLER_HANDLE_MESSAGE_DEFAULT,
                                        " message not recognised " + msg.what);
                                break;
                        }
                    }
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
                mLogUtility.warn(SiriusServiceLogIds.SERVICE_HANDLER_HANDLE_MESSAGE_REMOTE_EXCEPTION, e.getMessage());
            } catch (IllegalStateException e) {
                TraceLog.exceptionLog("IllegalStateException: ", e);
                mLogUtility.warn(SiriusServiceLogIds.SERVICE_HANDLER_HANDLE_MESSAGE_ILLEGAL_STATE_EXCEPTION,
                        e.getMessage());
            }  finally {
                siriusxmServiceManager.finishBroadcast();
            }
        }
        TraceLog.exitLog();
    }
}
