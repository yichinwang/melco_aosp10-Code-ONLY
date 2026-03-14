/**
 * @file        MtpServiceHandler.java
 * @brief       Handler class for passing AIDL broadcast notification.
 *              This will avoid concurrent notification.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */

package com.mitsubishielectric.ahu.appservice.mtpservice;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief Handler class for passing AIDL broadcast notification.
 *        This will avoid concurrent notification.
 */
public class MtpServiceHandler extends Handler {

    /**
     * Member variable for keeping week reference of MtpServiceManager;
     */
    private WeakReference<MtpServiceManager> mMtpServiceManagerWeakReference;

    /**
     * @brief Constructor for initialization.
     */
    MtpServiceHandler(MtpServiceManager mtpServiceManager) {
        mMtpServiceManagerWeakReference = new WeakReference<>(mtpServiceManager);
    }

    /**
     * @brief Function to be called on handle message
     * @params message:  Message message
     */
    @Override
    public void handleMessage(Message message) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MtpServiceHandler handleMessage ");
        MtpServiceManager mtpServiceManager = mMtpServiceManagerWeakReference.get();
        if (mtpServiceManager != null) {
            int broadcastCount = mtpServiceManager.beginBroadcast();
            try {
                for (int i = 0; i < broadcastCount; i++) {
                    switch (message.what) {
                        case MtpServiceConstants.MtpAidlTags.NOTIFY_TRACK_CHANGE:
                            TraceLog.log(Log.INFO, TAG, "handleMessage: track info " + message.obj);
                            mtpServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyTrackChange((TrackInfo) message.obj);
                            break;
                        case MtpServiceConstants.MtpAidlTags.NOTIFY_PROGRESS_UPDATE:
                            TraceLog.log(Log.INFO, TAG, "handleMessage:elapsed time " + message.arg1);
                            mtpServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifySeekChange(message.arg1, message.arg2);
                            break;
                        case MtpServiceConstants.MtpAidlTags.NOTIFY_PLAY_STATUS:
                            TraceLog.log(Log.INFO, TAG, "handleMessage:play status " + message.obj);
                            mtpServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyPlayStatus((int) message.obj);
                            break;
                        case MtpServiceConstants.MtpAidlTags.NOTIFY_CONNECTION_STATUS:
                            TraceLog.log(Log.INFO, TAG, "handleMessage:connection type "
                                    + message.arg1);
                            TraceLog.log(Log.INFO, TAG, "handleMessage:connection status "
                                    + message.arg2);
                            mtpServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyMtpDeviceConnection((DeviceConnectionInfo) message.obj);
                            break;
                        case MtpServiceConstants.MtpAidlTags.NOTIFY_ERROR_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:error status " + message.obj);
                            mtpServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyError((int) message.obj);
                            break;
                        case MtpServiceConstants.MtpAidlTags.NOTIFY_DB_ERROR:
                            TraceLog.log(TAG, "handleMessage:DB Error ");
                            mtpServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyDbError();
                            break;
                        case MtpServiceConstants.MtpAidlTags.NOTIFY_REPEAT_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:repeat status " + message.obj);
                            mtpServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyRepeatStatus((int) message.obj);
                            break;
                        case MtpServiceConstants.MtpAidlTags.NOTIFY_SHUFFLE_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:shuffle status " + message.obj);
                            mtpServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyShuffleStatus((int) message.obj);
                            break;
                        case MtpServiceConstants.MtpAidlTags.NOTIFY_INDEXING_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:indexing status " + message.obj.toString());
                            mtpServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyIndexingStatus((MediaIndexingStatus) message.obj);
                            break;
                        case MtpServiceConstants.MtpAidlTags.NOTIFY_CATEGORY_LIST_ITEMS:
                            removeMessages(MtpServiceConstants.MtpAidlTags.NOTIFY_CATEGORY_LIST_ITEMS);
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:category list items " + message.obj.toString());
                            mtpServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyCategoryListItems(
                                    (BrowseList) message.obj);
                            break;
                        case MtpServiceConstants.MtpAidlTags.NOTIFY_FOLDER_LIST_ITEMS:
                            removeMessages(MtpServiceConstants.MtpAidlTags.NOTIFY_FOLDER_LIST_ITEMS);
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:folder list items " + message.obj.toString());
                            mtpServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyFolderListItems(
                                    (BrowseList) message.obj);
                            break;

                        case MtpServiceConstants.MtpAidlTags.NOTIFY_CURRENT_PLAY_LIST:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:current play list changed");
                            mtpServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyCurrentTrackListItems(
                                    (BrowseList) message.obj);
                            break;

                        case MtpServiceConstants.MtpAidlTags.NOTIFY_BROWSE_LIST_SIZE:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:category list size" + message.obj.toString());
                            mtpServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyBrowseCategoryListSize(
                                    (int) message.obj);
                            break;

                        case MtpServiceConstants.MtpAidlTags.NOTIFY_CHARACTER_CANDIDATES:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:search character candidates" + message.obj.toString());
                            mtpServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyAvailSearchCandicates(
                                    (String) message.obj);
                            break;

                        case MtpServiceConstants.MtpAidlTags.AIDL_NOTIFY_CURRENT_PLAYLIST_CHANGED:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:current play list changed");
                            mtpServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyCurrentPlayListChanged();
                            break;

                        default:
                            TraceLog.log(Log.WARN, TAG, "handleMessage:message not recognised ");
                            break;
                    }
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
            } finally {
                mtpServiceManager.finishBroadcast();
            }
        }
        TraceLog.exitLog();
    }
}

