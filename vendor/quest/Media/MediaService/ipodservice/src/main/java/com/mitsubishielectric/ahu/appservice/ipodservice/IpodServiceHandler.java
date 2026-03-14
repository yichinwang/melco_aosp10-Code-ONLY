/**
 * @file        IpodServiceHandler.java
 * @brief       Handler class for passing AIDL broadcast notification.
 *              This will avoid concurrent notification.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Aanndhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.ipodservice;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.ipodserviceinterface.MediaIpodDevice;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;



/**
 * @brief Handler class for passing AIDL broadcast notification.
 *        This will avoid concurrent notification.
 */
public class IpodServiceHandler extends Handler {

    /**
     * Member variable for keeping week reference of IpodServiceManager;
     */
    private WeakReference<IpodServiceManager> mIpodServiceManagerWeakReference;

    /**
     * @brief Constructor for initialization.
     * @param ipodServiceManager : Instance of IpodServiceManager
     */
    public IpodServiceHandler(IpodServiceManager ipodServiceManager) {
        mIpodServiceManagerWeakReference = new WeakReference<>(ipodServiceManager);
    }

    /**
     * @brief Function to be called on handle message
     * @params message :  Message message
     */
    @Override
    public void handleMessage(Message message) {
        TraceLog.entryLog();
        IpodServiceManager ipodServiceManager = mIpodServiceManagerWeakReference.get();
        if (ipodServiceManager != null) {
            int broadcastCount = ipodServiceManager.beginBroadcast();
            try {
                /**
                 * This for loop iterates through number of application bind to service
                 */
                for (int i = 0; i < broadcastCount; i++) {
                    switch (message.what) {
                        case IpodServiceConstants.AIDL_IPOD_NOTIFY_CONNECTION_STATUS:
                            ipodServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyConnectionStatus((MediaIpodDevice) message.obj);
                            break;
                        case IpodServiceConstants.AIDL_IPOD_NOTIFY_PLAY_STATUS:
                            ipodServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyPlayStatus(message.arg1, message.arg2);
                            break;
                        case IpodServiceConstants.AIDL_IPOD_NOTIFY_REPEAT_STATUS:
                            ipodServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyRepeatStatus((int) message.obj);
                            break;
                        case IpodServiceConstants.AIDL_IPOD_NOTIFY_PROGRESS_UPDATE:
                            ipodServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyOnTrackMsOffsetChanged(message.arg1, message.arg2);
                            break;
                        case IpodServiceConstants.AIDL_IPOD_NOTIFY_TRACK_CHANGE:
                            ipodServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyTrackChange((TrackInfo) message.obj);
                            break;
                        case IpodServiceConstants.AIDL_IPOD_NOTIFY_SHUFFLE_STATUS:
                            ipodServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyShuffleStatus((int) message.obj);
                            break;
                        case IpodServiceConstants.AIDL_IPOD_NOTIFY_CATEGORY_LIST_ITEMS:
                            BrowseList browseList = (BrowseList) message.obj;
                            TraceLog.log(Log.INFO, TAG, "handleMessage:browse item list "
                                    + browseList.toString());
                            ipodServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyOnGettingListSuccess(browseList);
                            break;
                        case IpodServiceConstants.AIDL_IPOD_NOTIFY_SEARCH_CATEGORY_LIST_ITEMS:
                            BrowseList searchList = (BrowseList) message.obj;
                            TraceLog.log(Log.INFO, TAG, "handleMessage:browse search item list "
                                    + searchList.toString());
                            ipodServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyOnGettingSearchListSuccess(searchList);
                            break;
                        case IpodServiceConstants.AIDL_IPOD_NOTIFY_INDEXING_STATUS:
                            ipodServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyIndexingStatus((MediaIndexingStatus) message.obj);
                            break;
                        case IpodServiceConstants.AIDL_IPOD_NOTIFY_COVER_ART_PATH:
                            ipodServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyArtWorkChange((String) message.obj);
                            break;
                        case IpodServiceConstants.AIDL_IPOD_NOTIFY_INIT_SUCCESS:
                            ipodServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyIpodInitSuccess();
                            break;
                        case IpodServiceConstants.AIDL_IPOD_NOTIFY_ERROR_STATUS:
                            ipodServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyError((int) message.obj);
                            break;
                        case IpodServiceConstants.AIDL_IPOD_NOTIFY_A2DP_CONNECTION_STATUS:
                            ipodServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyA2dpConnectionStatus(message.arg1, message.arg2);
                            break;
                        case IpodServiceConstants.AIDL_IPOD_NOTIFY_CURRENT_TRACKLIST_ITEMS:
                            BrowseList trackList = (BrowseList) message.obj;
                            ipodServiceManager.getCallbackList().getBroadcastItem(i)
                                    .notifyCurrentTrackListItems(trackList);
                            break;
                        case IpodServiceConstants.AIDL_NOTIFY_CURRENT_PLAYLIST_CHANGED:
                            TraceLog.log(Log.INFO, TAG,
                                    "handleMessage:current play list changed");
                            ipodServiceManager.getCallbackList().getBroadcastItem(
                                    i).notifyCurrentPlayListChanged();
                            break;
                        default:
                            break;
                    }
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
            } catch (IllegalStateException e) {
                TraceLog.exceptionLog("IllegalStateException: ", e);
            } finally {
                ipodServiceManager.finishBroadcast();
            }
        }
        TraceLog.exitLog();
    }
}