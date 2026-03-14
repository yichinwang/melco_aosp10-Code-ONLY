/**
 * @file        BtServiceHandler.java
 * @brief       Handler class for passing AIDL broadcast notification.
 *              This will avoid concurrent notification.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.btservice;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief Handler class for passing AIDL broadcast notification.
 *        This will avoid concurrent notification.
 */
public class BtServiceHandler extends Handler {

    /**
     * Member variable for keeping week reference of BtServiceManager;
     */
    private WeakReference<BtServiceManager> mBtServiceManagerWeakReference;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor for initialization.
     */
    BtServiceHandler(BtServiceManager btServiceManager) {
        mBtServiceManagerWeakReference = new WeakReference<>(btServiceManager);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Function to be called on handle message
     * @params message:  Message message
     */
    @Override
    public void handleMessage(Message message) {
        TraceLog.entryLog();
        BtServiceManager btServiceManager = mBtServiceManagerWeakReference.get();
        if (btServiceManager != null) {
            int broadcastCount = btServiceManager.beginBroadcast();
            try {
                for (int i = 0; i < broadcastCount; i++) {
                    switch (message.what) {
                        case Constants.BtAidlTags.NOTIFY_TRACK_CHANGE:
                            TraceLog.log(Log.INFO, TAG, "handleMessage: track info "
                                    + message.obj);
                            btServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyTrackChange((TrackInfo) message.obj);
                            break;
                        case Constants.BtAidlTags.NOTIFY_PROGRESS_UPDATE:
                            TraceLog.log(Log.INFO, TAG, "handleMessage:elapsed time "
                                    + message.arg1 + "Total Time" + message.arg2);
                            btServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifySeekChange(message.arg1, message.arg2);
                            break;
                        case Constants.BtAidlTags.NOTIFY_PLAY_STATUS:
                            TraceLog.log(Log.INFO, TAG, "handleMessage:play status "
                                    + message.obj);
                            btServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyPlayStatus((int) message.obj);
                            break;
                        case Constants.BtAidlTags.NOTIFY_CONNECTION_STATUS:
                            TraceLog.log(Log.INFO, TAG, "handleMessage:connection type "
                                    + message.arg1);
                            TraceLog.log(Log.INFO, TAG, "handleMessage:connection status "
                                    + message.arg2);
                            btServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyBtDeviceConnection((DeviceConnectionInfo) message.obj);
                            break;
                        case Constants.BtAidlTags.NOTIFY_ERROR_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:error status " + message.obj);
                            btServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyError((int) message.obj);
                            break;
                        case Constants.BtAidlTags.NOTIFY_DB_ERROR:
                            TraceLog.log(TAG, "handleMessage:DB Error ");
                            btServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyDbError();
                            break;
                        case Constants.BtAidlTags.NOTIFY_REPEAT_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:repeat status " + message.obj);
                            btServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyRepeatStatus((int) message.obj);
                            break;
                        case Constants.BtAidlTags.NOTIFY_SHUFFLE_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:shuffle status " + message.obj);
                            btServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyShuffleStatus((int) message.obj);
                            break;
                        case Constants.BtAidlTags.NOTIFY_INDEXING_STATUS:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:indexing status " + message.obj);
                            btServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyIndexingStatus((MediaIndexingStatus) message.obj);
                            break;
                        case Constants.BtAidlTags.NOTIFY_CATEGORY_LIST_ITEMS:
                            BrowseList browseList = (BrowseList) message.obj;
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:category list items " + browseList);
                            btServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyCategoryListItems(browseList);
                            break;
                        case Constants.BtAidlTags.NOTIFY_TRACK_LIST_ITEMS:
                            BrowseList currentTrackList = (BrowseList) message.obj;
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:track list items " + currentTrackList);
                            btServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyCurrentTrackListItems(currentTrackList);
                            break;
                        case Constants.BtAidlTags.NOTIFY_BT_SERVICE_READY:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:Bt ServiceReady ");
                            btServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyBtServiceReady();
                            break;
                        case Constants.BtAidlTags.NOTIFY_BT_NOW_PLAYING_CHANGED:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:Bt now playing changed ");
                            btServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyBtNowPlayingChange();
                            break;

                        case Constants.BtAidlTags.NOTIFY_EMERGENCY_CALL_STATUS:
                            if (message.obj != null) {
                                int emergencyCallStatus = (int) message.obj;
                                mLogUtility.info(BtServiceLogIds
                                        .BT_SRV_HLR_HANDLE_MSG_NOTIFY_ECALL_STATUS, emergencyCallStatus);
                                TraceLog.log(Log.INFO, TAG,
                                        "handleMessage:notifyEmergencyCallStatus " + emergencyCallStatus);
                                btServiceManager.getCallbackList().getBroadcastItem(
                                        i).notifyEmergencyCallStatus(emergencyCallStatus);
                            } else {
                                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                        "Handle message message.obj is null");
                                TraceLog.log(Log.INFO, TAG,
                                        "hBtServiceHandler:message.obj is null ");
                            }
                            break;
                        case Constants.BtAidlTags.NOTIFY_LOAD_INITIAL_BROWSE_SCREEN:
                            btServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyLoadInitialBrowseScreen();
                            break;
                        case Constants.BtAidlTags.NOTIFY_ACTIVE_DEVICE_CHANGE:
                            TraceLog.log(Log.INFO, TAG, "handleMessage: active device change" + message.obj);
                            btServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyActiveDeviceChange((String) message.obj);
                            break;
                        default:
                            TraceLog.log(Log.WARN, TAG, "handleMessage:message not find ");
                            break;
                    }
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
            } finally {
                btServiceManager.finishBroadcast();
            }
        }
        TraceLog.exitLog();
    }
}
