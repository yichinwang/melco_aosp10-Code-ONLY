/**
 * @file        MtpBrowseServiceCallback.java
 * @brief       This class is responsible for browse related callbacks.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.CUSTOM_ACTION_ABC_INDEX_TABLE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.DELAY_FOR_GETTING_ABC_INDEX_TABLE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.INDEX_VALUE_ZERO;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.MTP_INDEX_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.PARENT_ID_DEVICE_ID;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.PARENT_ID_ROOT;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.PARENT_ID_SONGS;

import android.os.Bundle;
import android.os.Handler;
import android.support.v4.media.MediaBrowserCompat;
import android.text.TextUtils;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.mtpservice.IMtpServiceNotification;
import com.mitsubishielectric.ahu.appservice.mtpservice.MtpServiceLogIds;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 *@bref This class is responsible for handling browse related call backs
 */
public class MtpBrowseServiceCallback extends MediaBrowserCompat.SubscriptionCallback {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of MtpServiceClient.
     */
    private MtpServiceClient mMtpServiceClient = MtpServiceClient.getInstance();

    /**
     * @brief Public constructor.
     */
    public MtpBrowseServiceCallback() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        TraceLog.entryLog();
    }

    /**
     * @brief Method to initialize serviceNotification
     * @param serviceNotification service notification object
     */
    public void initMtpServiceNotification(IMtpServiceNotification serviceNotification) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the browse results.
     * @param parentId : Parent id
     * @param children : Media item children
     */
    @Override
    public void onChildrenLoaded(@NonNull String parentId,
                                 @NonNull List<MediaBrowserCompat.MediaItem> children,
                                 Bundle options) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, Constants.TAG, "onChildrenLoaded parentID : " + parentId);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_PARENT_ID, parentId);
        if (children != null) {
            TraceLog.log(Log.WARN, Constants.TAG, "onChildrenLoaded listSize : "
                    + children.size() + "items : " + children.toString());
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_LIST_SIZE, children.size());
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_ITMS, children.toString());
        }

        if (parentId != null && parentId.contentEquals(PARENT_ID_ROOT)
                && mMtpServiceClient.isSubscribedRootToSendPlayDeviceCustomAction()) {
            TraceLog.log(Log.WARN, Constants.TAG, "isSubscribedRootToSendPlayDeviceCustomAction");
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_SEND_PLAY_DEV_CMD);
            mMtpServiceClient.sendCustomActionForResumePlayBack();
        }

        String deviceId = null;
        List<PortDeviceDetailsOfMtp> portDetails = mMtpServiceClient.getPortDeviceDetils();
        int currentSource = mMtpServiceClient.getMtpSourceType();
        String currentPortId = mMtpServiceClient.getMtpPortId();
        for (int index = 0; index < portDetails.size(); index++) {
            if (currentSource == portDetails.get(index).getSourceType()
                    && currentPortId != null && !TextUtils.isEmpty(currentPortId)
                    && currentPortId.equals(portDetails.get(index).getPortNumber())) {
                deviceId = portDetails.get(index).getDeviceId();
                TraceLog.log(Log.INFO, TAG, "startPlayBackSequence deviceId: " + deviceId);
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_CURRENT_DEV_ID,
                        deviceId);
            }
        }

        if (parentId != null && deviceId != null) {
            if (parentId.contains(deviceId) || (parentId.equals(deviceId)
                        && mMtpServiceClient.isSubscribedFromClientSide())) {
                mLogUtility.info(MtpServiceLogIds.MTP_SRV_BRW_CLBK_ON_CHLDRN_SUBSCRIBED_DEV_ID_FROM_CLIENT,
                        deviceId);
                mMtpServiceClient.subscribeForSongsToStartMtpPlayBack();
                mMtpServiceClient.setSubscribedFromClientSide(false);
            } else {
                if (!parentId.equals(PARENT_ID_ROOT) && !parentId.contains(PARENT_ID_DEVICE_ID)) {
                    // Start play back using if MTP play back not started yet
                    boolean subscribedForSongs = mMtpServiceClient.isSubscribedSongsToStartPlayback();
                    if (subscribedForSongs && parentId.equals(PARENT_ID_SONGS)) {
                        TraceLog.log(Log.INFO, Constants.TAG, "isSubscribedForMtpPlaybackStartup");
                        mLogUtility.info(MtpServiceLogIds.MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_SUBSCRBD_PLBK_STARTUP);
                        if (children != null && children.size() > INDEX_VALUE_ZERO) {
                            mMtpServiceClient.setMtpSongList(children);
                        }
                    } else {
                        if (mMtpServiceClient.getActiveBrowseContext().getListType()
                                    != Constants.BrowseListType.BROWSE_SEARCH) {
                            mLogUtility.info(MtpServiceLogIds.MTP_SRV_BRW_CLBK_ON_CHLDRN_SUBSCRIBED_FOR_BROWSE);
                            mMtpServiceClient.setBrowseParentId(parentId);
                            mMtpServiceClient.setCurrentBrowseList(children);
                        }
                        // Send custom action for getting abc index table
                        if (mMtpServiceClient.isBrowseForCategoriesStarted()) {
                            final Handler handler = new Handler();
                            handler.postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        mMtpServiceClient.getMediaTransportControls().sendCustomAction(
                                                CUSTOM_ACTION_ABC_INDEX_TABLE, null);
                                        mLogUtility.info(
                                                MtpServiceLogIds.MTP_SRV_BRW_CLBK_ON_CHLDRN_SND_ABC_INDEX_TABLE);
                                    }
                                }, DELAY_FOR_GETTING_ABC_INDEX_TABLE);
                        }
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Called when an error happens while subscribe() or the connected service doesn't support
     * @param parentId : parent ID
     */
    @Override
    public void onError(String parentId, Bundle options) {
        TraceLog.entryLog();
        mMtpServiceClient.sentSizeNotification(MTP_INDEX_DEFAULT_VALUE);
        TraceLog.exitLog();
    }
}
