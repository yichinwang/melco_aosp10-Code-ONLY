/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

import android.annotation.NonNull;
import android.os.Handler;
import android.os.Message;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Abstract parent class of all states of the FOTA state machine
 */
public abstract class AbstractState extends IAbstractState {

    private final static String LOG_TAG = "AbstractStateWithToasts";

    private static final String DOWNLOAD_PROGRESS_TOAST = "Download progress ";
    private static final Map<SMMessage, String> mToastMessagesMap = new HashMap<>();
    static
    {
        initValue(SMMessage.SM_MESSAGE_B2D_ECU_READY_TO_SYNC, "Inventory sync started");
        initValue(SMMessage.SM_MESSAGE_B2D_HW_SYNC_INV_DONE, "Inventory sync finished");
        initValue(SMMessage.SM_MESSAGE_B2D_DM_STARTED_UI, "DM session started");
        initValue(SMMessage.SM_MESSAGE_B2D_SCOMO_FLOW_END_UI, "DM session finished");
        initValue(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI, "Download ready");
        initValue(SMMessage.SM_MESSAGE_B2D_DL_STARTED, "Download started");
        initValue(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_PROGRESS, DOWNLOAD_PROGRESS_TOAST);
        initValue(SMMessage.SM_MESSAGE_B2D_SET_DL_COMPLETED_ICON, "Download finished");
        initValue(SMMessage.SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI, "Install ready");
        initValue(SMMessage.SM_MESSAGE_B2D_SCOMO_INSTALL_DONE, "Install finished");
        initValue(SMMessage.SM_MESSAGE_B2D_FINAL_DP_RESULT_UI, "FOTA finished");
        initValue(SMMessage.SM_MESSAGE_B2D_DM_ERROR_UI, "DM error");
        initValue(SMMessage.SM_MESSAGE_B2D_DM_ABORTED_UI, "DM aborted");
        initValue(SMMessage.SM_MESSAGE_B2D_DL_INST_ERROR_UI, "DD error");
        initValue(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CANCELED_UI, "DL canceled");
        initValue(SMMessage.SM_MESSAGE_B2D_DNLD_FAILURE, "DNLD failure");
        initValue(SMMessage.SM_MESSAGE_NON_IDLE_MONITOR_RESET, "Non idle monitor reset");
        initValue(SMMessage.SM_MESSAGE_INSTALLATION_RESCHEDULED_TIME_PASSED_CUSTOM, "Scheduled time reached");
        initValue(SMMessage.SM_MESSAGE_TBM_CONNECTION_ESTABLISHED, "TBM network connected");
        initValue(SMMessage.SM_MESSAGE_WIFI_CONNECTION_ESTABLISHED, "Wi-Fi network connected");
        initValue(SMMessage.SM_MESSAGE_TBM_CONNECTION_LOST, "TBM network disconnected");
        initValue(SMMessage.SM_MESSAGE_WIFI_CONNECTION_LOST, "Wi-Fi network disconnected");
    }
    private static void initValue(SMMessage what, String toast) {
        mToastMessagesMap.put(what, toast);
    }
    private static void replaceValue(SMMessage what, String toast) {
        mToastMessagesMap.replace (what, toast);
    }

    private static List<SMMessage> mReceivedMessagesForToastsList = new ArrayList<>();

    private final int TOAST_SHORT_DELAY_MSECS = 2000;
    private final int TOAST_TEXT_SIZE = 80;

    final Handler mHandler;

    Runnable mReconcil = new Runnable() {
        public void run() {
            synchronized (mReceivedMessagesForToastsList) {
                mReceivedMessagesForToastsList.remove(0);
                Log.d(LOG_TAG, "# -- Reconcilliation ----- : " + mReceivedMessagesForToastsList.size());
                if (mReceivedMessagesForToastsList.size() > 0) {
                    mHandler.post(mLaunch);
                }
            }
        }
    };

    Runnable mLaunch = new Runnable() {
        public void run() {
            SMMessage toastMessage;
            synchronized (mReceivedMessagesForToastsList) {
                if (mReceivedMessagesForToastsList.size() == 0) {
                    return;
                }
                toastMessage = mReceivedMessagesForToastsList.get(0);
            }
            String toastString = mToastMessagesMap.get(toastMessage);

            if (toastString != null) {
                Log.d(LOG_TAG, "# -- Launch ----- : " + toastString);
                Toast toast = Toast.makeText(getStateMachine().getContext(), toastString, Toast.LENGTH_SHORT);
                ViewGroup group = (ViewGroup) toast.getView();
                TextView messageTextView = (TextView) group.getChildAt(0);
                messageTextView.setTextSize(TOAST_TEXT_SIZE);
                toast.show();
                mHandler.postDelayed(mReconcil, TOAST_SHORT_DELAY_MSECS);
            } else {
                mHandler.post(mReconcil);
            }
        }
    };

    public AbstractState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
        mHandler = new Handler(getStateMachine().getContext().getMainLooper());
    }

    @Override
    public void logProcessingMessage(Message msg) {
        super.logProcessingMessage(msg);
        if (getFacade().getEngModeDatabase().getShowToasts()) {
            SMMessage msgWhat = SMMessage.from(msg.what);
            switch (msgWhat) {
                case SM_MESSAGE_B2D_ECU_READY_TO_SYNC:
                case SM_MESSAGE_B2D_HW_SYNC_INV_DONE:
                case SM_MESSAGE_B2D_DM_STARTED_UI:
                case SM_MESSAGE_B2D_SCOMO_FLOW_END_UI:
                case SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI:
                case SM_MESSAGE_B2D_DL_STARTED:
                case SM_MESSAGE_B2D_SCOMO_DL_PROGRESS:
                case SM_MESSAGE_B2D_SET_DL_COMPLETED_ICON:
                case SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI:
                case SM_MESSAGE_B2D_SCOMO_INSTALL_DONE:
                case SM_MESSAGE_B2D_FINAL_DP_RESULT_UI:
                case SM_MESSAGE_B2D_DM_ERROR_UI:
                case SM_MESSAGE_B2D_DM_ABORTED_UI:
                case SM_MESSAGE_B2D_DL_INST_ERROR_UI:
                case SM_MESSAGE_B2D_SCOMO_DL_CANCELED_UI:
                case SM_MESSAGE_B2D_DNLD_FAILURE:
                case SM_MESSAGE_NON_IDLE_MONITOR_RESET:
                case SM_MESSAGE_INSTALLATION_RESCHEDULED_TIME_PASSED_CUSTOM:
                case SM_MESSAGE_TBM_CONNECTION_ESTABLISHED:
                case SM_MESSAGE_WIFI_CONNECTION_ESTABLISHED:
                case SM_MESSAGE_TBM_CONNECTION_LOST:
                case SM_MESSAGE_WIFI_CONNECTION_LOST:
                    synchronized (mReceivedMessagesForToastsList) {
                        if (msgWhat == SMMessage.SM_MESSAGE_B2D_SCOMO_DL_PROGRESS) {
                            if (mReceivedMessagesForToastsList.size() > 0) {
                                break;
                            }
                            int percent = msg.arg1;
                            replaceValue(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_PROGRESS, DOWNLOAD_PROGRESS_TOAST + percent + "%");
                        }
                        mReceivedMessagesForToastsList.add(msgWhat);
                        if (mReceivedMessagesForToastsList.size() == 1) {
                            mHandler.post(mLaunch);
                        }
                    }

                    break;
                default:
                    break;
            }
        }
    }
}
