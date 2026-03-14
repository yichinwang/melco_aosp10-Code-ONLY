
/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.dauth.ISecurityNotificationCallback;
import com.mitsubishielectric.ahu.efw.lib.dauth.SecurityNotificationReceiver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;

/**
 * @brief AppManagerSAM provides all functionality related to SAM Notification.
 */
public class AppManagerSAM {

    /** An eraly-loading singleton. */
    private static final AppManagerSAM INSTANCE = new AppManagerSAM();

    private boolean mSamEnabled = false;
    private long mLatestSeqId = -1;

    private Context mContext;
    private AppManagerService mService;

    private final ArrayList<String> CLIENTS_LIST = new ArrayList<String>() {
        {
            add("com.mitsubishielectric.ahu.appservice.fcacarservice");
            add("com.mitsubishielectric.ahu.appservice.fcatbmcontrolservice");
            add("com.mitsubishielectric.ahu.appservice.fcacarserviceconnected");
            add("com.android.systemui");
        }
    };

    /**
     * @brief Default Constructor.
     */
    private AppManagerSAM() {
    }

    /**
     * @brief Get instance of AppManagerSAM
     * @return instance of AppManagerSAM
     */
    public static AppManagerSAM getInstance() {
        return INSTANCE;
    }

    public void init(AppManagerService service) {
        mService = service;

        new SecurityNotificationReceiver(new SecurityNotificationCallback()).start();

        mContext = AppManagerService.getContext();
        mContext.registerReceiver(mCheckSamReceiver,
                new IntentFilter(AppManagerConstants.ACTION_CHECK_SAM),
                AppManagerConstants.PERMISSION_SAM_STATUS, null);
    }

    public boolean getSamState() {
        return mSamEnabled;
    }

    /**
     * @brief Instance of SecurityNotificationCallback.
     */
    class SecurityNotificationCallback implements ISecurityNotificationCallback {
        @Override
        public void onNotify(boolean enabled, long seqId) {
            if (seqId >= mLatestSeqId) {
                mLatestSeqId = seqId;
                if (enabled) {
                    MLog.i(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_SAM_ON_NOTIFY_ENABLED);
                    mSamEnabled = true;
                    mService.resetMode();
                    mService.setDebugMode();
                    sendSamStatus();
                } else {
                    MLog.i(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_SAM_ON_NOTIFY_DISABLED);
                    mSamEnabled = false;
                    mService.resetMode();
                    mService.setSecureMode();
                    sendSamStatus();
                }
            } else {
                // seqId is less then previous one. notification ignored
            }
        }
    }

    /**
     * Intent requests AppManager to check SAM status
     * <p>
     * After receiving AppManagerService shall send the intent with SAM
     * informations.
     * <p>
     * Parameters:
     * <p>
     * Action: {@link #ACTION_CHECK_SAM} Extras
     * {@link android.content.Intent#putExtra}: 1.
     * {@link com.fca.uconnect.appmanager.AppManager#EXTRA_PACKAGE_NAME}: String
     * type, A information about who need to send SAM status
     */
    private final BroadcastReceiver mCheckSamReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            final String serviceName = intent.getStringExtra(AppManager.EXTRA_PACKAGE_NAME);
            if (serviceName != null) {
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_SAM_REQUEST_OBTAINED, serviceName);
                if (CLIENTS_LIST.contains(serviceName)) {
                    sendSamStatusToService(serviceName);
                } else {
                    MLog.i(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_SAM_REQUEST_OBTAINED_NOT_ALLOWED);
                }
            }
        }
    };

    /**
     * Send broadcast intent to services defined in {@link #CLIENTS_LIST}.
     */
    public void sendSamStatus() {
        for (String client : CLIENTS_LIST) {
            sendSamStatusToService(client);
        }

        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_SAM_STATUS_SENT_TO_ALL_CLIENTS);
    }

    /**
     * Broadcasting explicit intent about SAM status for all CAE services
     * <p>
     * Parameters: action: {@link #ACTION_SEND_SAM} Extras
     * {@link android.content.Intent#putExtra}: 1. {@link #EXTRA_SAM}: boolean type,
     * current SAM status which received from {@link #SecurityNotificationCallback}
     * @param serviceName client who need to receive intent
     */
    private void sendSamStatusToService(String serviceName) {
        Intent intent = new Intent(AppManagerConstants.ACTION_SEND_SAM);
        intent.setPackage(serviceName);
        intent.putExtra(AppManagerConstants.EXTRA_SAM, mSamEnabled);
        mContext.sendBroadcast(intent, AppManagerConstants.PERMISSION_SAM_STATUS);
    }
}
