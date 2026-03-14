/**
 * @file      StatusBarManager.java
 * @brief     Class to handle StatusBar actions
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nidheesh
 */

package com.mitsubishielectric.ahu.app.tbmfotahmi.common;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.tbmfotahmi.R;
import com.mitsubishielectric.ahu.app.tbmfotahmi.domain.model.TbmFotaUpdateData;
import com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.presenter.TbmFotaUpdatePopupPresenter;
import com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.view.TbmFotaOngoingUpdatePopup;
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
     * Constant to denote update popup update now button action
     */
    private static final String ACTION_CLICK = "com.tbmupdate.action.CLICK";

    /**
     * Instance variable to set useron/off state.
     */
    private static boolean sIsUserOnOff;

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
     * Handler for delaying thread which adds view to status bar.
     */
    private Handler mDelayHandler = new Handler();

    /**
     * flag to denote the status of thread
     */
    private boolean mIsThreadRunning = false;

    /**
     * Instance of TbmFotaUpdatePopupPresenter
     */
    private TbmFotaUpdatePopupPresenter mTbmFotaUpdatePopupPresenter;

    /**
     * @brief Private Constructor for StatusBarManager.
     */
    private StatusBarManager(Context context) {
        TraceLog.entryLog();
        this.mContext = context;
        StatusBarSupport.init(mContext);
        StatusBarSupport.getInstance(statusBarSupport -> mStatusBarSupport = statusBarSupport);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID);
        initiateRemoteViewForTbmUpdateStatus();
        mTbmFotaUpdatePopupPresenter = (TbmFotaUpdatePopupPresenter) TbmFotaUpdatePopupPresenter.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initiate remote view to update TBM update status in status bar.
     */
    private void initiateRemoteViewForTbmUpdateStatus() {
        TraceLog.entryLog();
        mLogUtility.info(TbmFotaHmiLogIds.INITIATE_REMOTE_VIEW_FOR_TBM_UPDATE_STATUS,
                TbmFotaHmiConstants.TAG + " initiateRemoteViewForTbmUpdateStatus ");
        mRemoteViewTbmUpdateStatus = new RemoteViews(mContext.getPackageName(),
                R.layout.tbm_update_status_bar_view);
        Intent intent = new Intent(mContext, StatusBarManager.StatusManagerReceiver.class);
        intent.setAction(ACTION_CLICK);
        intent.putExtra(TbmFotaHmiConstants.TBM_UPDATE_STATUS_CODE, TbmFotaHmiConstants.POPUP_TBM_UPDATE_START);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(mContext.getApplicationContext(),
                TbmFotaHmiConstants.SW_STATUS_BAR_CLICK_REQUEST_CODE, intent, PendingIntent.FLAG_UPDATE_CURRENT);
        mRemoteViewTbmUpdateStatus.setOnClickPendingIntent(R.id.text_view_update_status, pendingIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get singleton instance.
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
    public synchronized void addTbmUpdateStatus() {
        TraceLog.entryLog();
        int delay = 1500;
        mIsThreadRunning = true;
        DelayThread delayThread = new DelayThread();
        mDelayHandler.postDelayed(delayThread, delay);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide TBM Update status to status bar .
     */
    public synchronized void hideTbmUpdateStatus() {
        TraceLog.entryLog();
        if (mRemoteViewTbmUpdateStatus != null && mStatusBarSupport != null) {
            mLogUtility.info(TbmFotaHmiLogIds.STATUS_BAR_OR_REMOTE_VIEW_IS_NOT_NULL_WHILE_HIDING,
                    TbmFotaHmiConstants.TAG + " hideTbmUpdateStatus called ");
            mRemoteViewTbmUpdateStatus.setTextViewText(R.id.text_view_update_status, "");
            mStatusBarSupport.removeStatusBarInfoView(mRemoteViewTbmUpdateStatus.hashCode());
            TraceLog.exitLog();
        } else {
            mLogUtility.info(TbmFotaHmiLogIds.STATUS_BAR_OR_REMOTE_VIEW_IS_NULL_WHILE_HIDING,
                    TbmFotaHmiConstants.TAG + " hideTbmUpdateStatus called ");
        }
    }

    /**
     * @brief Method to set UserOn/Off state .
     */
    public void setUserOnOffState(boolean isUserOnOff) {
        TraceLog.entryLog();
        sIsUserOnOff = isUserOnOff;
        mLogUtility.info(TbmFotaHmiLogIds.TBM_FOTA_HMI_USER_ON_OFF_STATUS_IN_STATUSBAR_MANAGER,
                " USerOnOff State " + sIsUserOnOff);
        TraceLog.log(TbmFotaHmiConstants.TAG, " USerOnOff State in StatusBarManager " + sIsUserOnOff);
        TraceLog.exitLog();
    }

    /**
     * @brief StatusManagerReceiver is used to handle button events.
     */
    public static class StatusManagerReceiver extends BroadcastReceiver {

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                if (intent.getAction().equals(ACTION_CLICK)) {
                    TbmFotaOngoingUpdatePopup tbmOngoingUpdatePopup
                            = TbmFotaOngoingUpdatePopup.getInstance(context.getApplicationContext());
                    tbmOngoingUpdatePopup.setIsUserOnOff(sIsUserOnOff);
                    tbmOngoingUpdatePopup
                            .setCurrentTbmUpdateStat(TbmFotaHmiConstants.CURRENT_TBM_STATUS_IN_ONGOING_DISMISSAL);
                    tbmOngoingUpdatePopup.show(new TbmFotaUpdateData());
                    UserInteractionManager mUserInteractionManager = UserInteractionManager.getInstance(context);
                    if (mUserInteractionManager.getSystemStateStatus() == TbmFotaHmiConstants.SYSTEM_STATE_TIMED) {
                        mUserInteractionManager.startTimer();
                    }
                } else {
                    // Do nothing
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * Delay thread for delaying view adding to status bar.
     */
    private class DelayThread implements Runnable {
        @Override
        public void run() {
            if (mIsThreadRunning) {
                mIsThreadRunning = false;
                mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_TIMER_EXPIRED_FOR_ADDING_TO_STATUS_BAR,
                        TbmFotaHmiConstants.TAG + " Inside run method ");
                if (mRemoteViewTbmUpdateStatus != null && mStatusBarSupport != null
                        && !mTbmFotaUpdatePopupPresenter.isShowing(TbmFotaHmiConstants.POPUP_TBM_UPDATE_START)) {
                    mLogUtility.info(TbmFotaHmiLogIds.STATUS_BAR_OR_REMOTE_VIEW_IS_NOT_NULL,
                            TbmFotaHmiConstants.TAG + " addTbmUpdateStatus called after timer expired ");
                    String mTextSosUpdating = TbmFotaHmiUtilities
                            .getResourceString(mContext,
                                    TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_UPDATE_STATUS_BAR_TEXT);
                    mRemoteViewTbmUpdateStatus.setTextViewText(R.id.text_view_update_status,
                            mTextSosUpdating);
                    mStatusBarSupport.addStatusBarInfoView(mRemoteViewTbmUpdateStatus, Integer.MAX_VALUE,
                            mRemoteViewTbmUpdateStatus.hashCode());
                } else {
                    mLogUtility.info(TbmFotaHmiLogIds.STATUS_BAR_OR_REMOTE_VIEW_IS_NULL,
                            TbmFotaHmiConstants.TAG + " addTbmUpdateStatus called ");
                }
            } else {
                mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_TIMER_NOT_RUNNING,
                        TbmFotaHmiConstants.TAG + " Timer not running ");
            }
        }
    }
}