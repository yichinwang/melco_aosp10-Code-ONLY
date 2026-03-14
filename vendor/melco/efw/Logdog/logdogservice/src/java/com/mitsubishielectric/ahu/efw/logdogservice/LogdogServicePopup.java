/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.logdogservice;

import android.content.Context;
import android.os.IBinder;
import android.os.Handler;
import android.os.RemoteException;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.text.DateFormat;

public class LogdogServicePopup {

    private static final String MSG_TITLE = "LogdogService";
    private static final String MSG_LF = "\n";
    private static final int MSG_PRIORITY_DEFAULT = 9;
    private static final int MSG_REMOVAL_TYPE_DEFAULT = PopupConstants.REMOVAL_TYPE_REMAIN;
    private static final int MSG_DURATION_INFINITE = 0;
    private static final int MSG_DURATION_SECONDS_7 = 7;

    private int mPeriodicLoggingTimeout = 0;

    /**
     * Singleton instance of the class
     */
    private static LogdogServicePopup sInstance = null;

    /**
     * Gets an instance of the LogdogServicePopup class.
     *
     * @return Instance of the class
     */
    public static LogdogServicePopup getInstance() {
        if (sInstance == null) {
            sInstance = new LogdogServicePopup();
        }
        return sInstance;
    }

    /**
     * Constructor
     */
    private LogdogServicePopup() {
    }

    /**
     * Context
     */
    private Context mContext;

    /**
     * Handler
     */
    private Handler mHandler = new Handler();

    /**
     * Popup Service
     */
    private IBinder mPopupBinder;

    public void initPopupManager() {
        if (mPopupBinder != null) {
            // nothing todo
            return;
        }

        try {
            mPopupBinder = ExtSrvManager.getInstance().getService(Const.POPUP_SERVICE);
        } catch (IllegalStateException e) {
            // wait setBinder() first
        }
        if (mPopupBinder != null) {
            try {
                mPopupBinder.linkToDeath(new IBinder.DeathRecipient() {
                    @Override
                    public void binderDied() {
                        mPopupBinder.unlinkToDeath(this, 0);
                        mPopupBinder = null;
                        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                                new LogdogCyclicData(LogConstants.LOGDID_LSVPP_ONBINDERPOPUPDIED),
                                LogConstants.LOG_LEVEL_INFO);
                        initPopupManager();
                    }
                }, 0);
            } catch (RemoteException e) {
                mPopupBinder = null;
            }
        }

        if (mPopupBinder == null) {
            try {
                mHandler.postDelayed(new Runnable() {
                    public void run() {
                        initPopupManager();
                    }
                }, 1000);
            } catch (Exception e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGDID_LSVPP_ONBINDERPOPUPEXCEPTIONPOSTDELAYED),
                        LogConstants.LOG_LEVEL_ERROR);
            }
        } else {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGDID_LSVPP_ONBINDERPOPUPSET),
                    LogConstants.LOG_LEVEL_INFO);
            PopupManager.setBinder(mPopupBinder);
        }
    }

    /**
     * Last ExtPopupNotificationListener
     */
    LogdogServicePopupNotificationListener mPopupNotificationListener = new LogdogServicePopupNotificationListener();
    Object mPopupNotificationListenerLock = new Object();

    /**
     * Initializes LogdogServicePopup
     *
     * @param context [in] context of LogdogService
     */
    public void init(Context context) {

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
            new LogdogCyclicData(LogConstants.LOGDID_LSVPP_INIT)
                .make(), LogConstants.LOG_LEVEL_INFO);

        if (context != null) {
            mContext = context;
        }
    }

    private boolean showPopup(String title, String message, int priority, int removalType, int displayTime) {

        boolean res = false;

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
            new LogdogCyclicData(LogConstants.LOGDID_LSVPP_SHOW_POPUP)
                .put(priority)
                .put(removalType)
                .put(displayTime)
                .put(LogConstants.LOG_STRING_MAX_LENGTH, message)
                .make(), LogConstants.LOG_LEVEL_INFO);

        try {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.logger_popup);
            views.setCharSequence(R.id.Title, "setText", title);
            views.setCharSequence(R.id.Message, "setText", message);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(priority)
                .setRemovalType(removalType)
                .setDisplayTime(displayTime)
                .setContent(views)
                .setUserOperation(false);

            try {
                synchronized (mPopupNotificationListenerLock) {
                    mPopupNotificationListener.needCancel(); // try cancel previous popup
                    mPopupNotificationListener = new LogdogServicePopupNotificationListener(); // new listener for new popup
                    PopupManager.getInstance().show(reqInfo, mPopupNotificationListener);
                }
                res = true;
            } catch (IllegalArgumentException e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGDID_LSVPP_SHOW_POPUP_ILLEGALARGUMENT_EXCEPTION)
                        .make(), LogConstants.LOG_LEVEL_WARN);
            } catch (RemoteException e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGDID_LSVPP_SHOW_POPUP_REMOTE_EXCEPTION)
                        .make(), LogConstants.LOG_LEVEL_WARN);
            }
        }
        catch (NullPointerException e) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGDID_LSVPP_SHOW_POPUP_NULLPOINTER_EXCEPTION)
                    .make(), LogConstants.LOG_LEVEL_WARN);
        }

        return res;
    }

    private boolean showPopup(String message, int displayTime) {

        return showPopup(MSG_TITLE, message, MSG_PRIORITY_DEFAULT, MSG_REMOVAL_TYPE_DEFAULT, displayTime);
    }

    private String outputKindToString(int outputKind) {

        String res;

        switch (outputKind) {

            case LogdogConstants.OUTPUT_KIND_NONE:
                res = "None";
                break;
            case LogdogConstants.OUTPUT_KIND_EXTERNALLOGGER:
                res = "External Logger";
                break;
            case LogdogConstants.OUTPUT_KIND_USB_MEMORY:
                res = "USB";
                break;
            case LogdogConstants.OUTPUT_KIND_SD_CARD:
                res = "SD Card";
                break;
            case LogdogConstants.OUTPUT_KIND_UFS:
                res = "UFS";
                break;
            case LogdogConstants.OUTPUT_KIND_STANDARD:
                res = "Standard";
                break;
            default:
                res = "Unknown" + outputKind;
                break;
        }

        return res;
    }

    /**
     * Shows popup of the start of backup request
     *
     * @param isStarted [in] Specifies whether backup started successfully (true) or unsuccessfully (false).  In the latter case, subsequent backup processing will not be executed.
     * @param enabledExtraInfo [in] Additional info to backup enabled
     * @param outputKind [in] Output media type for backup request
     * @param kindExtraInfo [in] Additional info to backup type
     * @param triggerKind [in] Backup trigger type
     * @param isShowPopup [in] Specify whether to display the popup (true) or not (false).
     */
    public void notifyBackupStart(boolean isStarted, int enabledExtraInfo, int outputKind,
                        int kindExtraInfo, int triggerKind, boolean isShowPopup) {

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
            new LogdogCyclicData(LogConstants.LOGDID_LSVPP_NOTIFY_BACKUP_START)
                .put(isStarted)
                .put(enabledExtraInfo)
                .put(outputKind)
                .put(kindExtraInfo)
                .put(triggerKind)
                .put(isShowPopup)
                .make(), LogConstants.LOG_LEVEL_INFO);

        if (isShowPopup && isStarted) {
            StringBuilder message = new StringBuilder();
            int duration;

            duration = MSG_DURATION_INFINITE;

            message.append("<" + getCurrentTime() + ">" + MSG_LF);

            if (kindExtraInfo == LogdogConstants.EXT_KIND_PERIODIC) {
                message.append("Start periodic logging!" + MSG_LF)
                    .append("Interval: " + mPeriodicLoggingTimeout)
                    .append(mPeriodicLoggingTimeout == 1 ? " minute.":" minutes.")
                    .append(MSG_LF);
            }
            else {
                message.append("Writing logs..." + MSG_LF)
                    .append("Please wait for completion" + MSG_LF);
            }

            message.append(MSG_LF)
                .append(MSG_LF)
                .append(MSG_LF)
                .append(MSG_LF)
                .append(MSG_LF)
                .append(MSG_LF);

            boolean res = showPopup(message.toString(), duration);
            if (res) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGDID_LSVPP_NOTIFY_BACKUP_START_SUCCESS)
                        .make(), LogConstants.LOG_LEVEL_INFO);
            } else {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGDID_LSVPP_NOTIFY_BACKUP_START_FAILURE)
                        .make(), LogConstants.LOG_LEVEL_WARN);
            }
        }
    }

    public void notifyBackupStartDiag(boolean isStarted, int kindExtraInfo, boolean isShowPopup) {

        int enabledExtraInfo = LogdogConstants.ENABLE_INFO_NONE;
        int outputKind = LogdogConstants.OUTPUT_KIND_NONE;
        int triggerKind = LogdogConstants.TRIGGER_TYPE_NONE;

        notifyBackupStart(isStarted, enabledExtraInfo, outputKind, kindExtraInfo, triggerKind, isShowPopup);
    }

    /**
     * Shows popup of the result of backup request
     *
     * @param isSuccess [in] Specifies whether backup is completed successfully (true) or unsuccessfully (false).
     * @param enabledExtraInfo [in] Additional info to backup enabled
     * @param outputKind [in] Output media type for backup request
     * @param kindExtraInfo [in] Additional info to backup type
     * @param triggerKind [in] Backup trigger type
     * @param directoryName [in] Directory name of the acquired log
     * @param isShowPopup [in] Specify whether to display the popup (true) or not (false).
     */
    public void notifyBackupResult(boolean isSuccess, int enabledExtraInfo, int outputKind,
                        int kindExtraInfo, int triggerKind, String directoryName, boolean isShowPopup) {

        notifyBackupResult(isSuccess, enabledExtraInfo, outputKind, kindExtraInfo, triggerKind, directoryName, isShowPopup, false);
    }

    /**
     * Shows popup of the result of backup request
     *
     * @param isSuccess [in] Specifies whether backup is completed successfully (true) or unsuccessfully (false).
     * @param enabledExtraInfo [in] Additional info to backup enabled
     * @param outputKind [in] Output media type for backup request
     * @param kindExtraInfo [in] Additional info to backup type
     * @param triggerKind [in] Backup trigger type
     * @param directoryName [in] Directory name of the acquired log
     * @param isShowPopup [in] Specify whether to display the popup (true) or not (false).
     * @param isBackupSkipped [in] Popup duration. MSG_DURATION_INFINITE (false) other (true).
     */
    private void notifyBackupResult(boolean isSuccess, int enabledExtraInfo, int outputKind,
                        int kindExtraInfo, int triggerKind, String directoryName, boolean isShowPopup, boolean isBackupSkipped) {

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
            new LogdogCyclicData(LogConstants.LOGDID_LSVPP_NOTIFY_BACKUP_RESULT)
                .put(isSuccess)
                .put(enabledExtraInfo)
                .put(outputKind)
                .put(kindExtraInfo)
                .put(triggerKind)
                .put(isShowPopup)
                .put(LogConstants.LOG_STRING_MAX_LENGTH, directoryName)
                .make(), LogConstants.LOG_LEVEL_INFO);

        if (isShowPopup) {
            StringBuilder message = new StringBuilder();
            int duration = MSG_DURATION_SECONDS_7;

            message.append("<" + getCurrentTime() + ">" + MSG_LF);

            if (kindExtraInfo == LogdogConstants.EXT_KIND_PERIODIC) {
                if (isSuccess) {
                    message.append("Stop periodic logging!" + MSG_LF);
                } else {
                    message.append("Periodic logging : Failure" + MSG_LF);
                }
            } else if (!((kindExtraInfo == LogdogConstants.EXT_KIND_LOGGET) && isBackupSkipped)) {              
                message.append("Writing logs..." + MSG_LF)
                    .append("Please wait for completion" + MSG_LF);

                if (isSuccess) {
                    message.append("Captured Screen!" + MSG_LF);
                } else {
                    message.append("ScreenCapture : Failure" + MSG_LF);
                }

                message.append("Success to acquire Snapshot Log" + MSG_LF)
                    .append("Saved in "+ outputKindToString(outputKind) + MSG_LF);

                if (directoryName != null && !directoryName.isEmpty()) {
                    message.append("<" + directoryName + ">" + MSG_LF);
                } else {
                    message.append(MSG_LF);
                }

                message.append(MSG_LF);
            }
            /*
                If argument is EXT_KIND_SNAPSHOT, this is case 2.
                If argument is EXT_KIND_LOGGET, this is case 4.
                If argument is EXT_KIND_SNAPSHOTANDLOGGET ,
                    if 3rd argument outputKind is eMMC,  this is case when Log acquisition complete and log move will start.
                    if 3rd argument outputKind is USB memory, this is case when  Log acquisition complete and log move complete.
            */

            // 4. Log move complete notification
            if (kindExtraInfo == LogdogConstants.EXT_KIND_LOGGET) {
                if (isBackupSkipped) {
                    message.append("Backup is skipped" + MSG_LF);
                } else {
                    message.append("Moving logs to External device...." + MSG_LF)
                        .append("Complete to move logs to External device" + MSG_LF);
                }
            } else if (kindExtraInfo == LogdogConstants.EXT_KIND_SNAPSHOTANDLOGGET) {
                if (isBackupSkipped) {
                    message.append("Backup is skipped" + MSG_LF);
                } else {
                    message.append("Moving logs to External device...." + MSG_LF);
                }
                // 3. Log acquisition complete notification (with log move)
                if (outputKind == LogdogConstants.OUTPUT_KIND_UFS) {
                    message.append(MSG_LF);
                    if (isBackupSkipped) {
                        duration = MSG_DURATION_SECONDS_7;
                    } else {
                        duration = MSG_DURATION_INFINITE;
                    }
                // 4. Log move complete notification
                } else if (outputKind == LogdogConstants.OUTPUT_KIND_USB_MEMORY) {
                    message.append("Complete to move logs to External device" + MSG_LF);
                // The rest cases (should not happen)
                } else {
                    message.append(MSG_LF);
                }
            // 2. Log acquisition complete notification (without log move)
            // and the rest cases (should not happen)
            } else {
                message.append(MSG_LF)
                    .append(MSG_LF);
            }

            boolean res = showPopup(message.toString(), duration);
            if (res) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGDID_LSVPP_NOTIFY_BACKUP_RESULT_SUCCESS)
                        .make(), LogConstants.LOG_LEVEL_INFO);
            } else {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGDID_LSVPP_NOTIFY_BACKUP_RESULT_FAILURE)
                        .make(), LogConstants.LOG_LEVEL_WARN);
            }
        }
    }

    public void notifyBackupResultDiag(boolean isSuccess, boolean moveResult, int outputKind,
                        int kindExtraInfo, String directoryName, boolean isShowPopup, boolean isBackupSkipped) {

        int enabledExtraInfo = LogdogConstants.ENABLE_INFO_NONE;
        int triggerKind = LogdogConstants.TRIGGER_TYPE_NONE;

        notifyBackupResult(moveResult, enabledExtraInfo, outputKind, kindExtraInfo, triggerKind, directoryName, isShowPopup, isBackupSkipped);
    }

    /**
     * Shows popup of the result of screenshot request
     *
     * @param isSuccess [in] Capturing screenshot completed successfully (true), unsuccessfully (false)
     * @param enabledExtraInfo [in] Additional info to backup enabled
     * @param outputKind [in] Output media type for screenshot
     * @param directoryName [in] Directory name of the captured screenshot
     * @param isShowPopup [in] Specify whether to display the popup (true) or not (false).
     */
    public void notifyGetScreenshotResult(boolean isSuccess, int enabledExtraInfo, int outputKind,
                        String directoryName, boolean isShowPopup) {

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
            new LogdogCyclicData(LogConstants.LOGDID_LSVPP_NOTIFY_GET_SCREENSHOT)
                .put(isSuccess)
                .put(enabledExtraInfo)
                .put(outputKind)
                .put(isShowPopup)
                .put(LogConstants.LOG_STRING_MAX_LENGTH, directoryName)
                .make(), LogConstants.LOG_LEVEL_INFO);

        if (isShowPopup) {
            StringBuilder message = new StringBuilder();
            int duration = MSG_DURATION_SECONDS_7;

            if (isSuccess) {
                message.append("Captured Screen!" + MSG_LF)
                    .append("Saved in "+ outputKindToString(outputKind) + MSG_LF);

                if (directoryName != null && !directoryName.isEmpty()) {
                    message.append("<" + directoryName + ">" + MSG_LF);
                } else {
                    message.append(MSG_LF);
                }
            } else {
                message.append("ScreenCapture : Failure" + MSG_LF)
                    .append(MSG_LF)
                    .append(MSG_LF);
            }

            message.append(MSG_LF)
                .append(MSG_LF)
                .append(MSG_LF)
                .append(MSG_LF)
                .append(MSG_LF);

            boolean res = showPopup(message.toString(), duration);
            if (res) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGDID_LSVPP_NOTIFY_GET_SCREENSHOT_RESULT_SUCCESS)
                        .make(), LogConstants.LOG_LEVEL_INFO);
            } else {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGDID_LSVPP_NOTIFY_GET_SCREENSHOT_RESULT_FAILURE)
                        .make(), LogConstants.LOG_LEVEL_WARN);
            }
        }
    }

    public void notifyGetScreenshotResultDiag(boolean isSuccess, int outputKind,
                        String directoryName, boolean isShowPopup) {

        int enabledExtraInfo = LogdogConstants.ENABLE_INFO_NONE;

        notifyGetScreenshotResult(isSuccess, enabledExtraInfo, outputKind, directoryName, isShowPopup);
    }

    /**
     * Set timeout of the periodic logging
     *
     * @param periodicTimeout [in] Time of periodic logging (minutes).
     */
    public void setPeriodicLoggingTimeout(int periodicTimeout) {
        mPeriodicLoggingTimeout = periodicTimeout;
    }

    private String getCurrentTime() {
        DateFormat df = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
        Date date = new Date(System.currentTimeMillis());
        return df.format(date);
    }
}
