/**
 * @file      StatusBarManager.java
 * @brief     Class to handle StatusBar actions
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nidheesh
 */

package com.mitsubishielectric.ahu.app.fotahmi.common;

import android.content.Context;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.fotahmi.R;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to handle StatusBar actions
 */
public class StatusBarManager {

    /**
     * Singleton instance of StatusBarManager.
     */
    private static StatusBarManager sSingletonInstance;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of Tbm Update status remote view.
     */
    private RemoteViews mRemoteViewTbmUpdateStatus;

    /**
     * Instance of StatusBarSupport.
     */
    private StatusBarSupport mStatusBarSupport;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * @brief Private Constructor for StatusBarManager.
     */
    private StatusBarManager(Context context) {
        TraceLog.entryLog();
        this.mContext = context;
        mStatusBarSupport = StatusBarSupport.getInstance(mContext);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);
        initiateRemoteViewForTbmUpdateStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initiate remote view to update TBM update status in status bar.
     */
    private void initiateRemoteViewForTbmUpdateStatus() {
        TraceLog.entryLog();
        mRemoteViewTbmUpdateStatus = new RemoteViews(mContext.getPackageName(),
                R.layout.tbm_update_status_bar_view);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get singleton instance.
     *
     * @param context : Context instance
     */
    public static synchronized StatusBarManager getInstance(Context context) {
        TraceLog.entryLog();
        if (sSingletonInstance == null) {
            synchronized (StatusBarManager.class) {
                if (sSingletonInstance == null) {
                    sSingletonInstance = new StatusBarManager(context);
                }
            }
        }
        TraceLog.exitLog();
        return sSingletonInstance;
    }

    /**
     * @brief Method to add TBM Update status to status bar .
     */
    public void addTbmUpdateStatus() {
        TraceLog.entryLog();
        if (mRemoteViewTbmUpdateStatus != null && mStatusBarSupport != null) {
            mRemoteViewTbmUpdateStatus.setTextViewText(R.id.text_view_update_status,
                    "Sos Updating...");
            mStatusBarSupport.addStatusBarInfoView(mRemoteViewTbmUpdateStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide TBM Update status to status bar .
     */
    public void hideTbmUpdateStatus() {
        TraceLog.entryLog();
        if (mRemoteViewTbmUpdateStatus != null && mStatusBarSupport != null) {
            mRemoteViewTbmUpdateStatus.setTextViewText(R.id.text_view_update_status, "");
            mStatusBarSupport.removeStatusBarInfoView(mRemoteViewTbmUpdateStatus);
            TraceLog.exitLog();
        }
    }
}