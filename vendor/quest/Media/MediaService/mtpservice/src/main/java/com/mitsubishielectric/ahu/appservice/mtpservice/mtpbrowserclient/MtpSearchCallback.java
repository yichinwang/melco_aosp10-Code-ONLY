/**
 * @file        MtpSearchCallback.java
 * @brief       This class contains search related callbacks.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient;

import android.os.Bundle;
import android.support.v4.media.MediaBrowserCompat;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mtpservice.IMtpServiceNotification;
import com.mitsubishielectric.ahu.appservice.mtpservice.MtpServiceLogIds;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 *@bref This class contains implementation of MTP search call backs
 */
public class MtpSearchCallback extends MediaBrowserCompat.SearchCallback {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Variable to keep MtpServiceClient object
     */
    private MtpServiceClient mMtpServiceClient = MtpServiceClient.getInstance();

    // Fix for CACDF-14293
    /**
     * Variable to keep the status of Notification HMI is needed or not.
     */
    private boolean mCanNotifyWithSize;

    /**
     * @brief Public constructor.
     */
    public MtpSearchCallback() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        TraceLog.entryLog();
        mCanNotifyWithSize = true;
    }

    /**
     * @brief Method to get status of mCanNotifyWithSize
     * @return mCanNotifyWithSize.
     */
    public boolean canNotifyWithSize() {
        return mCanNotifyWithSize;
    }

    /**
     * @brief Method to set the status of mCanNotifyWithSize.
     * @param canNotifyWithSize : status to set.
     */
    public void setCanNotifyWithSize(boolean canNotifyWithSize) {
        mCanNotifyWithSize = canNotifyWithSize;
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
     * @brief Called when an error happens while search() or the connected service doesn't support
     * @param query : Search query
     * @param extras : Error details
     */
    @Override
    public void onError(String query, Bundle extras) {
        TraceLog.entryLog();
        TraceLog.entryLog();
    }

    /**
     * @brief Called when the MediaBrowserCompat.search() finished successfully.
     * @param query : Search query
     * @param extras : Search result details
     * @param items : search result list
     */
    @Override
    public void onSearchResult(String query, Bundle extras, List<MediaBrowserCompat.MediaItem> items) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, Constants.TAG, "onSearchResult search query : " + query);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_SEARCH_CLBK_ON_SEARCH_RESULT_QUERY, query);
        if (items != null) {
            TraceLog.log(Log.WARN, Constants.TAG, "onSearchResult listSize : "
                    + items.size() + "items : " + items.toString());
            mLogUtility.info(MtpServiceLogIds.MTP_SRV_SEARCH_CLBK_ON_SEARCH_RESULT_LIST_SIZE, items.toString());
        }
        mMtpServiceClient.setSearchQuery(query);
        mMtpServiceClient.setCurrentSearchList(items, mCanNotifyWithSize);
        TraceLog.entryLog();
    }
}
