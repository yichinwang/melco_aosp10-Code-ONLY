/**
 * @file        MediaServiceHandler.java
 * @brief       Handler class for passing AIDL broadcast notification.
 *              This will avoid concurrent notification.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief Handler class for passing AIDL broadcast notification.
 *        This will avoid concurrent notification.
 */
public class MediaServiceHandler extends Handler {

    /**
     * Member variable for keeping week reference of MediaServiceManager;
     */
    private WeakReference<MediaServiceManager> mMediaServiceInstance;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor for initialization.
     * @param musicManager : Static instance of media service manager
     */
    public MediaServiceHandler(MediaServiceManager musicManager) {
        mMediaServiceInstance = new WeakReference<>(musicManager);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Function to be called on handle message
     * @params message :  Message message
     */
    @Override
    public void handleMessage(Message message) {
        MediaServiceManager mediaServiceManager = mMediaServiceInstance.get();
        if (mediaServiceManager != null && message != null) {
            int broadcastCount = mediaServiceManager.beginBroadcast();
            /**
             * This for loop iterates through number of application bind to service
             */
            for (int i = 0; i < broadcastCount; i++) {
                try {
                    switch (message.what) {
                        case Constants.AIDL_NOTIFY_TRACK_CHANGE:
                            TraceLog.log(Log.INFO, TAG, "handleMessage: track info " + message.obj);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyTrackChange((TrackInfo) message.obj);
                            break;
                        case Constants.AIDL_NOTIFY_PROGRESS_UPDATE:
                            TraceLog.log(Log.INFO, TAG, "handleMessage:elapsed time " + message
                                    .arg1);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifySeekChange(
                                    message.arg1, message.arg2);
                            break;
                        case Constants.AIDL_NOTIFY_PLAY_STATUS:
                            TraceLog.log(Log.INFO, TAG, "handleMessage:play status " + message
                                    .obj);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyPlayStatus(
                                    (int) message.obj);
                            break;
                        case Constants.AIDL_NOTIFY_CONNECTION_STATUS:
                            DeviceConnectionInfo deviceConnectionInfo = (DeviceConnectionInfo)
                                    message.obj;
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyConnectionStatus(deviceConnectionInfo);
                            break;
                        case Constants.AIDL_NOTIFY_SOURCE_STATE_INFO:
                            SourceStateInfo sourceStateInfo = (SourceStateInfo) message.obj;
                            TraceLog.log(Log.INFO, TAG, "handleMessage:connection status "
                                    + sourceStateInfo.getSourceStatus());
                            mediaServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifySourceStateInfo(sourceStateInfo);
                            break;
                        case Constants.AIDL_NOTIFY_ERROR_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:error status " + message.obj);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyError((int) message.obj);
                            break;
                        case Constants.AIDL_NOTIFY_FAVORITE_CHANGE:
                            TraceLog.log(TAG, "handleMessage:Favorite " + message.obj);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyFavoriteChange((int[]) message.obj);
                            break;
                        case Constants.AIDL_NOTIFY_DB_ERROR:
                            TraceLog.log(TAG, "handleMessage:DB Error ");
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyDBError();
                            break;
                        case Constants.AIDL_NOTIFY_REPEAT_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:repeat status " + message.obj);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyRepeatStatus((int) message.obj);
                            break;
                        case Constants.AIDL_NOTIFY_SHUFFLE_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:shuffle status " + message.obj);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyShuffleStatus((int) message.obj);
                            break;
                        case Constants.AIDL_NOTIFY_INDEXING_STATUS:
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyIndexingStatus((MediaIndexingStatus) message.obj);
                            break;
                        case Constants.AIDL_NOTIFY_CATEGORY_LIST_ITEMS:
                            BrowseList browseList = (BrowseList) message.obj;
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyCategoryListItems(browseList);
                            break;
                        case Constants.AIDL_NOTIFY_CURRENT_TRACK_LIST_ITEMS:
                            BrowseList currentTrackList = (BrowseList) message.obj;
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyCurrentTrackListItems(currentTrackList);
                            break;

                        case Constants.AIDL_NOTIFY_FOLDER_LIST_ITEMS:
                            BrowseList folderBrowseItems = (BrowseList) message.obj;
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyFolderListItems(folderBrowseItems);
                            break;
                        case Constants.AIDL_NOTIFY_COVER_ART_PATH:
                            TraceLog.log(Log.INFO, TAG, "handleMessage: album art " + message.obj);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyAlbumArtChange((String) message.obj);
                            break;
                        case Constants.AIDL_NOTIFY_SERVICE_READY:
                            mLogUtility.info(MediaServiceLogIds
                                    .MEDIA_SRV_MGR_NOTIFY_SERVICE_READY, "handleMessage");
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyServiceReady((boolean) message.obj);
                            break;

                        case Constants.AIDL_NOTIFY_DD_JUDGEMENT_STATE:
                            TraceLog.log(Log.INFO, TAG, "handleMessage: judgement state " + message.obj);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyERestrictionStateChanged((int) message.arg1,
                                    (int) message.arg2);
                            break;

                        case Constants.AIDL_NOTIFY_PERSONAL_ACCOUNT_CHANGE:
                            TraceLog.log(Log.INFO, TAG, "handleMessage: personal account " + message.obj);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyPersonalAccountChange((int) message.obj);
                            break;

                        case Constants.AIDL_NOTIFY_BROWSE_LIST_SIZE:
                            int listSize = (int) message.obj;
                            TraceLog.log(Log.INFO, TAG, "handleMessage: browse list size "
                                    + listSize);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyBrowseCategoryListSize(listSize);
                            break;

                        case Constants.AIDL_NOTIFY_MUTE_STATE:
                            int muteState = (int) message.obj;
                            TraceLog.log(Log.INFO, TAG, "handleMessage: mute state "
                                    + muteState);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyMuteState(muteState);
                            break;
                        case Constants.AIDL_NOTIFY_CAMERA_STATE:
                            int cameraState = (int) message.obj;
                            TraceLog.log(Log.INFO, TAG, "handleMessage: camera state "
                                    + cameraState);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyCameraStatus(cameraState);
                            break;
                        case Constants.AIDL_NOTIFY_VOLUME_CHANGE:
                            int volumeGroup = message.arg1;
                            int volumeLevel = message.arg2;
                            TraceLog.log(Log.INFO, TAG, "handleMessage: volumeGroup "
                                    + volumeGroup);
                            TraceLog.log(Log.INFO, TAG, "handleMessage: volumeLevel "
                                    + volumeLevel);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyVolumeChange(volumeGroup, volumeLevel);
                            break;
                        case Constants.AIDL_NOTIFY_PROJECTION_SOURCE_ACTIVE:
                            boolean status = (boolean) message.obj;
                            TraceLog.log(Log.INFO, TAG, "handleMessage: status " + status);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyProjectionSourceActivated(status);
                            break;
                        case Constants.NOTIFY_CHARACTER_CANDIDATES:
                            String characteCandidates = (String) message.obj;
                            TraceLog.log(Log.INFO, TAG, "handleMessage: available Character Candidates "
                                    + characteCandidates);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyAvailSearchCandicates(characteCandidates);
                            break;
                        case Constants.AIDL_NOTIFY_BT_NOW_PLAYING_CHANGE:
                            TraceLog.log(Log.INFO, TAG,
                                    "AIDL_NOTIFY_BT_NOW_PLAYING_CHANGE ");
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyBtNowPlayingChange();
                            break;
                        case Constants.AIDL_NOTIFY_TOP_ACTIVITY:
                            String topActivity = (String) message.obj;
                            TraceLog.log(Log.INFO, TAG,
                                    "AIDL_NOTIFY_TOP_ACTIVITY topActivity " + topActivity);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyTopActivityChange(topActivity);
                            break;

                        case Constants.AIDL_NOTIFY_CURRENT_PLAYLIST_CHANGED:
                            TraceLog.log(Log.INFO, TAG,
                                    "AIDL_NOTIFY_CURRENT_PLAYLIST_CHANGED : notifyCurrentPlayListChanged");
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyCurrentPlayListChanged();
                            break;
                        case Constants.AIDL_NOTIFY_EMERGENCY_CALL_STATUS:
                            int emergencyCallStatus = (int) message.obj;
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyEmergencyCallStatus(emergencyCallStatus);
                            mLogUtility.info(MediaServiceLogIds
                                            .MEDIA_SRV_MEDIA_SRV_HLR_NOTIFY_EMERGENCY_CALL_STATUS,
                                    emergencyCallStatus);
                            TraceLog.log(Log.INFO, TAG, "notify emergency call status" + emergencyCallStatus);
                            break;
                        case Constants.AIDL_NOTIFY_DAB_PRESENCE_CHANGED:
                            boolean dabPresence = (boolean) message.obj;
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyDabPresenceChanged(dabPresence);
                            mLogUtility.info(MediaServiceLogIds
                                    .MEDIA_SRV_MEDIA_SRV_HLR_NOTIFY_DAB_PRESENCE_CHANGED);
                            TraceLog.log(Log.INFO, TAG, "notify dab presence changed");
                            break;
                        case Constants.AIDL_NOTIFY_SOURCE_CHANGE_REQUESTED:
                            int sourceType = (int) message.obj;
                            TraceLog.log(Log.INFO, TAG,
                                    "AIDL_NOTIFY_SOURCE_CHANGE_REQUESTED : notifyShortcutSwitchSourceType");
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyShortcutSwitchSourceType(sourceType);
                            break;

                        case Constants.AIDL_NOTIFY_A2DP_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "AIDL_NOTIFY_A2DP_STATUS : notifyA2dpChange");
                            int aidlStatus = message.arg1;
                            int aidlSource = message.arg2;
                            TraceLog.log(Log.INFO, TAG, "handleMessage: aidlStatus "
                                    + aidlStatus + " aidlSource : " + aidlSource);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyA2dpChange(aidlStatus, aidlSource);
                            break;
                        case Constants.AIDL_NOTIFY_LOAD_INITIAL_BROWSE_SCREEN:
                            TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_LOAD_INITIAL_BROWSE_SCREEN");
                            mLogUtility.info(MediaServiceLogIds
                                    .MEDIA_SRV_MEDIA_SRV_HLR_NOTIFY_LOAD_INITIAL_BRW_SCR);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyLoadInitialBrowseScreen();
                            break;
                        case Constants.AIDL_NOTIFY_LOCALE_CHANGE:
                            TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_LOCALE_CHANGE");
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyLanguageChange();
                            break;
                        case Constants.AIDL_NOTIFY_MEDIA_HMI_IS_LIVE:
                            TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_MEDIA_HMI_IS_LIVE");
                            mLogUtility.info(MediaServiceLogIds
                                    .MEDIA_SRV_MEDIA_SRV_HLR_NOTIFY_MEDIA_HMI_IS_LIVE);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).isMediaHmiAlive();
                            break;
                        case Constants.AIDL_NOTIFY_KEY_SENSE_VOLUME_LIMIT:
                            int volumeLimitStatus = message.arg1;
                            int volumeLimitLevel = message.arg2;
                            TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_KEY_SENSE_VOLUME_LIMIT");
                            mLogUtility.info(MediaServiceLogIds
                                    .MEDIA_SRV_MEDIA_SRV_HLR_NOTIFY_KEY_SENSE_VOLUME_LIMIT);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyKeySenseVolumeLimitStatus(volumeLimitStatus, volumeLimitLevel);
                            break;
                        case Constants.AIDL_NOTIFY_KEY_SENSE_ENTERTAINMENT_MUTE:
                            int muteStateStatus = message.arg1;
                            int popupStatus = message.arg2;
                            TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_KEY_SENSE_ENTERTAINMENT_MUTE");
                            mLogUtility.info(MediaServiceLogIds
                                    .MEDIA_SRV_MEDIA_SRV_HLR_NOTIFY_KEY_SENSE_ENTERTAINMENT_MUTE);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyKeySenseEntertainmentMuteStatus(muteStateStatus, popupStatus);
                            break;
                        case Constants.AIDL_NOTIFY_AUTH_STATE_CHANGE:
                            TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_AUTH_STATE_CHANGE: " + message.obj);
                            mediaServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyAuthStateChange((boolean) message.obj);
                            break;
                        case Constants.AIDL_NOTIFY_ALEXA_PRESENCE_CHANGE:
                            int alexaPresence = (int) message.obj;
                            TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_ALEXA_PRESENCE_CHANGE: " + alexaPresence);
                            mediaServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyAlexaPresenceChange(alexaPresence);
                            break;
                        case Constants.AIDL_NOTIFY_MSP_LOGO_PATH:
                            TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_MSP_LOGO_PATH: " + message.obj);
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyMspLogoChange((String) message.obj);
                            break;
                        case Constants.AIDL_NOTIFY_CONTROLLER_CHANGED:
                            TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_CONTROLLER_CHANGED");
                            ControllerList controllerList = (ControllerList) message.obj;
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyControllerChanged(controllerList);
                            break;
                        case Constants.AIDL_NOTIFY_THUMB_DOWN_STATE:
                            TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_THUMB_DOWN_STATE");
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyThumbDownState((boolean) message.obj);
                            break;
                        case Constants.AIDL_NOTIFY_THUMB_UP_STATE:
                            TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_THUMB_UP_STATE");
                            mediaServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyThumbUpState((boolean) message.obj);
                            break;
                        case Constants.AIDL_NOTIFY_CONFIGURATION_CHANGE:
                            TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_CONFIGURATION_CHANGE: ");
                            mediaServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyConfigurationChange();
                            break;
                        default:
                            TraceLog.log(Log.WARN, TAG, "handleMessage:message not recognised ");
                            break;
                    }
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("RemoteException: ", e);
                } catch (IllegalStateException e) {
                    TraceLog.exceptionLog("IllegalStateException: ", e);
                }
            }
            mediaServiceManager.finishBroadcast();
        }
    }
}