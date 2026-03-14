/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.rtn;

import android.annotation.NonNull;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Messenger;

import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnect.managers.ITBMController;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.FcaSecureTime;
import com.fca.uconnectservice.Utils;
import com.fca.uconnectservice.appmanagerdrm.AppManagerDRM;
import com.fca.uconnectservice.appmanagerinstaller.uninstaller.Uninstaller;
import com.fca.uconnectservice.connections.tbmcontroller.TbmControllerManager;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnectservice.restore.RestoreApplication;
import com.fca.uconnectservice.restore.RestoreApplication.ERestoreCause;
import com.fca.uconnectservice.saver.ConfigurationSaver;
import com.fca.uconnectservice.saver.FirstBootSaver;
import com.fca.uconnectservice.saver.RtnSaver;
import com.fca.uconnectservice.suspendtoram.SuspendToRamController;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class RtnExecutor {
    public enum ERequestType {
        APP_RTN,                  // command to execute AppRestore RTN.
        HMI_RTN,                  // command to execute HMI RTN.
        CLEAR_PERSONAL_DATA_RTN,  // command to execute ClearPersonalData RTN.
        CHECK_LAST_RTN_TIMESTAMP  // command to retrieve the timestamp of the last successful RTN.
    }

    /** An amount of time to wait for a response from TBM (in seconds) */
    private static final int TBM_COMM_TIMEOUT = 10;

    private static final RtnExecutor INSTANCE = new RtnExecutor();
    private ExecutorService mThreadPoolExecutor;

    private CountDownLatch mTbmCommCompletionLatch = new CountDownLatch(0);
    // this variable must be considered only if mTbmCommCompletionLatch was properly released
    private AtomicBoolean mTbmCommRes = new AtomicBoolean(true);

    private Messenger mMessengerToNotifyResult;
    private int mRequestCode;

    private TbmControllerManager mTbmManager;

    /** It is an Early Loading Singleton */
    private RtnExecutor() {
        // a single-thread pool is used to execute all request sequentially
        mThreadPoolExecutor = Executors.newSingleThreadExecutor();
        mTbmManager = new TbmControllerManager();
    }

    public static RtnExecutor getInstance() {
        return INSTANCE;
    }

    public void terminate() {
        mThreadPoolExecutor.shutdownNow();
    }

    public void cancelAllRtns() {
        terminate();
    }

    public void execute(@NonNull Intent intent, @NonNull ERequestType type) {
        // reset thread pool if it has been shutdown due to entering the suspend state
        if (mThreadPoolExecutor.isShutdown()) {
            mThreadPoolExecutor = Executors.newSingleThreadExecutor();
        }

        mThreadPoolExecutor.execute(() -> {
            if (!processInputIntent(intent)) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_RTN_PARSE_INTENT_ERROR,
                        mRequestCode);
                return;
            }

            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_RTN_REQUEST_RECEIVED,
                    mRequestCode,
                    type.name());

            switch (type) {
                case HMI_RTN:
                    sendResponse(restoreApps(), null);
                    broadcastRtnCompletionEvent(AppManagerConstants.EXTRA_RTN_TYPE_VAL_HMI);
                    break;
                case APP_RTN:
                    executeTbmRelatedRtn(ITBMController.TYPE_RESET_RESTORE_APP);
                    broadcastRtnCompletionEvent(AppManagerConstants.EXTRA_RTN_TYPE_VAL_APP);
                    break;
                case CLEAR_PERSONAL_DATA_RTN:
                    executeTbmRelatedRtn(ITBMController.TYPE_RESET_CLEAR_PERSONAL_DATA);
                    broadcastRtnCompletionEvent(AppManagerConstants.EXTRA_RTN_TYPE_VAL_CPD);
                    break;
                case CHECK_LAST_RTN_TIMESTAMP:
                    executeCheckLastRtnTimestamp();
                    break;
            }

            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_RTN_IS_COMPLETED,
                    mRequestCode);
        });
    }

    private void executeTbmRelatedRtn(int tbmCommType) {
        boolean rtnRes = false;

        // initiate the corresponding type of TBM communication and wait for its completion
        if (initiateConnectionWithTbm()) {

            // set the latch BEFORE request tbm reset to avoid timing issues
            // (response from TBM Controller may be received before latch is set and before
            // waitForTbmCommCompletion is executed)
            mTbmCommCompletionLatch = new CountDownLatch(1);
            if (requestTbmReset(tbmCommType)) {
                rtnRes = waitForTbmCommCompletion();
            }
            terminateConnectionWithTbm();
        }

        // if restoreApps has been interrupted, then send NOK status
        rtnRes &= restoreApps();

        // send a response AFTER the completion of the restore process
        sendResponse(rtnRes, null);
    }

    private void executeCheckLastRtnTimestamp() {
        long timestamp = new RtnSaver(AppManagerService.getContext()).loadRtnTime();
        Bundle data = new Bundle();
        data.putLong(AppManager.EXTRA_TIME, timestamp);

        sendResponse((timestamp > 0), data);

        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_RTN_LAST_RESET_LOADED,
                String.valueOf(timestamp));
    }

    private boolean initiateConnectionWithTbm() {
        boolean res = false;
        try {
            res = mTbmManager.registerResetCallback(mTbmResetCallback);
        } catch (PropertyNotSupported e) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_RTN_INIT_TBM_CONN_NOT_SUPPORTED);
        }

        return res;
    }

    private void terminateConnectionWithTbm() {
        try {
            mTbmManager.unregisterResetCallback(mTbmResetCallback);
        } catch (PropertyNotSupported e) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_RTN_TERM_TBM_CONN_NOT_SUPPORTED);
        }
    }

    /** @return result of the tbm comm (false - timeout/interruption/onResetFail notification) */
    private boolean waitForTbmCommCompletion() {
        boolean tbmCommRes = false;

        try {
            if (!mTbmCommCompletionLatch.await(TBM_COMM_TIMEOUT, TimeUnit.SECONDS)) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_RTN_TBM_COMM_TIMEOUT_EXPIRED);
            } else {
                tbmCommRes = mTbmCommRes.get();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return tbmCommRes;
    }

    private ITBMController.FcaResetCallBack mTbmResetCallback =
            new ITBMController.FcaResetCallBack() {
        @Override
        public void onResetAckReceived(int resetType) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_RTN_TBM_RESET_ACK,
                    resetType);

            if (resetType == ITBMController.TYPE_RESET_RESTORE_APP) {
                mTbmCommCompletionLatch.countDown();
            } else if (resetType == ITBMController.TYPE_RESET_CLEAR_PERSONAL_DATA) {
                requestTbmReset(ITBMController.TYPE_RESET_RESTORE_APP);
            } else {
                return;
            }
        }

        @Override
        public void onResetFail(int resetType) {
            mTbmCommRes.set(false); // if at least a single fail is notified, consider RTN failed
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_RTN_TBM_RESET_FAILED,
                    resetType);

            if (resetType == ITBMController.TYPE_RESET_RESTORE_APP) {
                mTbmCommCompletionLatch.countDown();
            } else if (resetType == ITBMController.TYPE_RESET_CLEAR_PERSONAL_DATA) {
                requestTbmReset(ITBMController.TYPE_RESET_RESTORE_APP);
            } else {
                return;
            }
        }
    };

    /**
     *  This operation is performed in the next cases:
     *      1. APP_RTN/CPD_RTN - once communication with TBM is completed (regardless of result);
     *      2. HMI_RTN - once it is requested;
     *  Returns false if the restoring process has been interrupted
    */
    private boolean restoreApps() {
        new Uninstaller().uninstallAll(true);
        final Context context = AppManagerService.getContext();
        new AppManagerDRM(context).deleteDRMProperties();
        // Mark the following restore as initial one by removing firstBoot flag.
        new FirstBootSaver(context).clearData();
        // Remove config cache to not to track potentially outdated LID data.
        new ConfigurationSaver(context).clearData();
        new RestoreApplication(ERestoreCause.RTN).restore();

        if (!SuspendToRamController.getInstance().isRestoreMustBeInterrupted()) {
            long timestamp = FcaSecureTime.getTimeMilli();
            new RtnSaver(AppManagerService.getContext())
                    .saveRtnTime(timestamp);
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_RTN_LAST_RESET_CHANGE,
                    String.valueOf(timestamp));
            return true;
        }

        return false;
    }

    /** Returns false if the request has failed (including PropertyNotSupported) */
    private boolean requestTbmReset(int restoreType) {
        boolean res = false;

        try {
            res = mTbmManager.tbmReset(restoreType);
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_RTN_TBM_RESET_REQUESTED,
                    restoreType);
        } catch (PropertyNotSupported e) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_RTN_RESET_TBM_NOT_SUPPORTED);
        }

        return res;
    }

    private boolean processInputIntent(Intent intent) {
        if (intent == null || intent.getParcelableExtra(AppManager.EXTRA_CALLBACK) == null
                || !(intent.getParcelableExtra(AppManager.EXTRA_CALLBACK) instanceof Messenger)) {
            return false;
        }

        mRequestCode = intent.getIntExtra(AppManager.EXTRA_REQUEST_CODE, 0);
        mMessengerToNotifyResult = intent.getParcelableExtra(AppManager.EXTRA_CALLBACK);
        mTbmCommRes.set(true);

        return true;
    }

    /** "data" parameter is allowed to be "null" */
    private void sendResponse(boolean isSuccessful, Bundle data) {
        Utils.sendMessage(mMessengerToNotifyResult, data, mRequestCode,
                isSuccessful ? AppManager.RESULT_OK : AppManager.RESULT_NOK,
                isSuccessful ? AppManager.ERROR_NONE : AppManager.ERROR_INTENT_FAILURE,
                Utils.CREATE_MESSAGE);

        MLog.i(AppManagerServiceLog.FUNC_ID,
                isSuccessful ? AppManagerServiceLog.LOG_ID_RTN_SEND_OK_STATUS :
                                AppManagerServiceLog.LOG_ID_RTN_SEND_NOK_STATUS);
    }

    /**
     * Broadcast the event indicating that some rtn has occurred
     * (regardless of the result of restore (SUSPENDED or not)
     * because the only fact of uninstalling 2ndPartyApp is important)
     *
     * @param rtnTypeExtra This value is put as the {@AppManagerConstants.EXTRA_RTN_TYPE} of
     *                     a broadcasted intent and indicates a type of occurred RTN.
     *                     The acceptable values are (other will be considered invalid by clients):
     *                         1) {@AppManagerConstants.EXTRA_RTN_TYPE_VAL_APP}
     *                         2) {@AppManagerConstants.EXTRA_RTN_TYPE_VAL_CPD}
     *                         3) {@AppManagerConstants.EXTRA_RTN_TYPE_VAL_HMI}
     */
    private void broadcastRtnCompletionEvent(int rtnTypeExtra) {
        Intent rtnCompletedIntent = new Intent(AppManagerConstants.ACTION_RTN_EVENT);
        rtnCompletedIntent.putExtra(AppManagerConstants.EXTRA_RTN_TYPE, rtnTypeExtra);
        AppManagerService.getContext().sendBroadcast(rtnCompletedIntent,
                AppManagerConstants.PERMISSION_RTN_EVENT);
    }
}
