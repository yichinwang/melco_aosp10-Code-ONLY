/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.hmi;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;

import java.util.Calendar;

/**
 * HMI events receiver/transmitter
 *
 * Adapter listens for the HMI related intents and calls
 * corresponding callback
 */
public class HMIAdapter extends BroadcastReceiver {

    private final String TAG = getClass().getSimpleName();
    private IHMIListener mHMIListener;
    private Context mContext;
    public static final String HMI_SERVICE_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.fotahmi";
    public static final String FOTA_BROADCAST_PERMISSION = "com.mitsubishielectric.ahu.app.fotahmi.ACCESS_FOTA_BROADCAST";

    public HMIAdapter(IHMIListener hmiListener, Context context) {
        mContext = context;
        mHMIListener = hmiListener;

        IntentFilter filter = new IntentFilter();
        filter.addCategory(Const.CATEGORY_WIFI_UPDATE);
        filter.addCategory(Const.CATEGORY_USB_UPDATE);
        filter.addAction(Const.ACTION_OTA_CHECK_FOR_UPDATE_NOW);
        filter.addAction(Const.ACTION_OTA_DM_START_DOWNLOAD_RESPONSE);
        filter.addAction(Const.ACTION_OTA_UPDATE_RESPONSE);
        filter.addAction(Const.ACTION_OTA_REBOOT_RESPONSE);
        filter.addAction(Const.ACTION_OTA_UPDATE_NOW_ACCEPTED);
        filter.addAction(Const.ACTION_OTA_UPDATE_CONFIG_CANCELED);
        filter.addAction(Const.ACTION_OTA_UPDATE_CONFIG_ENABLE);
        filter.addAction(Const.ACTION_OTA_UPDATE_CONFIG_DISABLE);
        filter.addAction(Const.ACTION_OTA_UPDATE_REMINDER_CANCELLED);
        filter.addAction(Const.ACTION_OTA_UPDATE_REMINDER_DOWNLOAD_ACCEPTED);
        filter.addAction(Const.ACTION_OTA_UPDATE_COMPLETE_RESPONSE);
        filter.addAction(Const.ACTION_OTA_UPDATE_DO_NOT_SHOW_AGAIN);
        filter.addAction(Const.ACTION_OTA_UPDATE_WIFI_CONNECTION_ESTABLISHED);
        filter.addAction(Const.ACTION_OTA_OPERATION_SUSPENDED);
        filter.addAction(Const.ACTION_OTA_UPDATE_USER_INACTIVITY_TIMER_EXPIRED);
        mContext.registerReceiver(this, filter);
    }

    public void unregisterReceiver() {
        mContext.unregisterReceiver(this);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) {
            return;
        }

        String action = intent.getAction();

        // Process WIFI related intents
        if (intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)) {
            CommonLog.i(LibOtaCommonLog.LogID.HMIA_GOT_WIFI_RELATED_INTENT, action);

            switch (action) {

            case Const.ACTION_OTA_CHECK_FOR_UPDATE_NOW:
                CommonLog.i(LibOtaCommonLog.LogID.HMIA_GOT_WIFI_RELATED_INTENT);
                mHMIListener.onHMIEvent(HMIEvent.WIFI_EVENT_CHECK_FOR_UPDATE_NOW);
                break;
            case Const.ACTION_OTA_DM_START_DOWNLOAD_RESPONSE:
                boolean accepted = intent.getBooleanExtra(Const.EXTRA_OTA_DM_DOWNLOAD_ACCEPTED_BOOL, false);
                CommonLog.i(LibOtaCommonLog.LogID.HMIA_START_DOWNLOAD_RESPONCE_IS, (accepted) ? 1 : 0);
                if (accepted) {
                    mHMIListener.onHMIEvent(HMIEvent.WIFI_EVENT_DOWNLOAD_ACCEPTED);
                } else {
                    mHMIListener.onHMIEvent(HMIEvent.WIFI_EVENT_DOWNLOAD_REJECTED);
                }
                break;
            case Const.ACTION_OTA_UPDATE_RESPONSE:
                int userChoice = intent.getIntExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, -1);
                switch (userChoice) {
                    case Const.ACCEPTED_BY_USER:
                        mHMIListener.onHMIEvent(HMIEvent.WIFI_EVENT_INSTALLATION_ACCEPTED);
                        break;
                    case Const.CANCELED_BY_USER:
                        mHMIListener.onHMIEvent(HMIEvent.WIFI_EVENT_INSTALLATION_CANCELED);
                        break;
                    case Const.POSTPONED_BY_USER:
                        mHMIListener.onHMIEvent(HMIEvent.WIFI_EVENT_INSTALLATION_POSTPONED);
                        break;
                    case Const.RESCHEDULED_BY_USER:
                        Bundle bundle = new Bundle();
                        Calendar calendar = (Calendar)intent.getSerializableExtra(Const.EXTRA_OTA_UPDATE_SCHEDULED_DATE);

                        bundle.putSerializable(Const.EXTRA_OTA_UPDATE_SCHEDULED_DATE, calendar);
                        mHMIListener.onHMIEvent(HMIEvent.WIFI_EVENT_INSTALLATION_RESCHEDULED, bundle);
                        break;
                    default:
                        CommonLog.w(LibOtaCommonLog.LogID.HMIA_MISSED_PARAMETER, "ACTION_OTA_UPDATE_RESPONSE");
                        break;
                }
                break;
            case Const.ACTION_OTA_REBOOT_RESPONSE:
                mHMIListener.onHMIEvent(HMIEvent.WIFI_EVENT_REBOOT_RESPONSE);
                break;
            case Const.ACTION_OTA_UPDATE_CONFIG_CANCELED:
                mHMIListener.onHMIEvent(HMIEvent.WIFI_EVENT_UPDATE_CONFIG_CANCELED);
                break;
            case Const.ACTION_OTA_UPDATE_CONFIG_ENABLE:
                mHMIListener.onHMIEvent(HMIEvent.WIFI_EVENT_UPDATE_CONFIG_ENABLE);
                break;
            case Const.ACTION_OTA_UPDATE_CONFIG_DISABLE:
                mHMIListener.onHMIEvent(HMIEvent.WIFI_EVENT_UPDATE_CONFIG_DISABLE);
                break;
            case Const.ACTION_OTA_UPDATE_DO_NOT_SHOW_AGAIN:
                mHMIListener.onHMIEvent(HMIEvent.WIFI_EVENT_UPDATE_DO_NOT_SHOW_AGAIN);
                break;
            case Const.ACTION_OTA_UPDATE_WIFI_CONNECTION_ESTABLISHED:
                mHMIListener.onHMIEvent(HMIEvent.WIFI_EVENT_UPDATE_WIFI_CONNECTION_ESTABLISHED);
                break;
            case Const.ACTION_OTA_UPDATE_REMINDER_CANCELLED:
                mHMIListener.onHMIEvent(HMIEvent.WIFI_EVENT_UPDATE_REMINDER_CANCELED);
                break;
            case Const.ACTION_OTA_UPDATE_REMINDER_DOWNLOAD_ACCEPTED:
                mHMIListener.onHMIEvent(HMIEvent.WIFI_EVENT_UPDATE_REMINDER_DOWNLOAD_ACCEPTED);
                break;
            case Const.ACTION_OTA_UPDATE_COMPLETE_RESPONSE:
                mHMIListener.onHMIEvent(HMIEvent.EVENT_UPDATE_COMPLETE_RESPONSE);
                break;
            case Const.ACTION_OTA_OPERATION_SUSPENDED:
                mHMIListener.onHMIEvent(HMIEvent.WIFI_EVENT_OPERATION_SUSPENDED);
                break;
            case Const.ACTION_OTA_UPDATE_USER_INACTIVITY_TIMER_EXPIRED:
                mHMIListener.onHMIEvent(HMIEvent.WIFI_EVENT_USER_INACTIVITY_TIMER_EXPIRED);
                break;
            default:
                CommonLog.i(LibOtaCommonLog.LogID.HMIA_COMMON_MESSAGE, "WIFI_RELATED_INTENT not processed " + action);
                break;
            }
        } // Process USB related intents
        else if (intent.hasCategory(Const.CATEGORY_USB_UPDATE)) {
            CommonLog.i(LibOtaCommonLog.LogID.HMIA_GOT_USB_RELATED_INTENT, action);

            switch (action) {

            case Const.ACTION_OTA_UPDATE_RESPONSE:
                int userChoice = intent.getIntExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, -1);
                switch (userChoice) {
                    case Const.ACCEPTED_BY_USER:
                        mHMIListener.onHMIEvent(HMIEvent.USB_EVENT_INSTALLATION_ACCEPTED);
                        break;
                    case Const.CANCELED_BY_USER:
                        mHMIListener.onHMIEvent(HMIEvent.USB_EVENT_INSTALLATION_CANCELED);
                        break;
                    case Const.POSTPONED_BY_USER:
                        mHMIListener.onHMIEvent(HMIEvent.USB_EVENT_INSTALLATION_POSTPONED);
                        break;
                    case Const.RESCHEDULED_BY_USER:
                        mHMIListener.onHMIEvent(HMIEvent.USB_EVENT_INSTALLATION_RESCHEDULED);
                        break;
                    default:
                        CommonLog.w(LibOtaCommonLog.LogID.HMIA_MISSED_PARAMETER, "ACTION_OTA_UPDATE_RESPONSE");
                        break;
                }
                break;
            case Const.ACTION_OTA_REBOOT_RESPONSE:
                mHMIListener.onHMIEvent(HMIEvent.USB_EVENT_REBOOT_RESPONSE);
                break;
            case Const.ACTION_OTA_UPDATE_NOW_ACCEPTED:
                mHMIListener.onHMIEvent(HMIEvent.USB_EVENT_UPDATE_NOW_ACCEPTED);
                break;
            case Const.ACTION_OTA_UPDATE_COMPLETE_RESPONSE:
                mHMIListener.onHMIEvent(HMIEvent.EVENT_UPDATE_COMPLETE_RESPONSE);
                break;
            default:
                CommonLog.i(LibOtaCommonLog.LogID.HMIA_COMMON_MESSAGE, "USB_RELATED_INTENT not processed " + action);
                break;
            }
        } else {
            CommonLog.i(LibOtaCommonLog.LogID.HMIA_COMMON_MESSAGE, "INTENT NOT WIFI RELATED OR USB RELATED");
        }
    }

    public void sendEventToHMI(Intent intent) {
        if (intent.getAction().equals(Const.ACTION_OTA_ERROR_MSG)) {
            intent = transformErrorIntent(intent);
            int errorCode = intent.getIntExtra(Const.EXTRA_OTA_ERROR_INT, -1);
            String errorMsg = intent.getStringExtra(Const.EXTRA_OTA_ERROR_STRING);
            CommonLog.w(LibOtaCommonLog.LogID.HMIA_ERROR_SENT,
                   errorCode,
                   errorMsg == null ? "" : errorMsg);
        } else {
            CommonLog.w(LibOtaCommonLog.LogID.HMIA_INTENT_SENT, intent.toString());
        }
        intent.setPackage(HMI_SERVICE_PACKAGE_NAME);
        mContext.sendBroadcast(intent, FOTA_BROADCAST_PERMISSION);
    }

    //
    // Transform internal error code to the public error code using public Const class
    //
    // Each error code from the Const class mapped to HMI screen number
    //
    // Const.ERROR_OTA_NOT_ENOUGH_FREE_SPACE = 196; Maps to the screen PU0196
    // Const.ERROR_OTA_INVALID_PACKAGE       = 152; Maps to the screen PU0152
    // ...
    // and so on.
    //
    private Intent transformErrorIntent(Intent intent) {
        int code = intent.getIntExtra(Const.EXTRA_OTA_ERROR_INT, -1);

        if (code == Error.ERROR_ROLLBACK_LOWER_VERSION) {
            // Lower version rollback error
            intent.putExtra(Const.EXTRA_OTA_ERROR_INT, Const.ERROR_OTA_LOWER_PACKAGE_VERSION);
        } else if (code == Error.ERROR_ROLLBACK_SAME_VERSION) {
            // Same version rollback error
            intent.putExtra(Const.EXTRA_OTA_ERROR_INT, Const.ERROR_OTA_SAME_PACKAGE_VERSION);
        } else if (code == Error.ERROR_USB_SPACE_TOO_LOW) {
            // No free space available
            intent.putExtra(Const.EXTRA_OTA_ERROR_INT, Const.ERROR_OTA_NOT_ENOUGH_FREE_SPACE);
        } else if (code == Error.ERROR_USB_COPY) {
            // Update failed errors
            intent.putExtra(Const.EXTRA_OTA_ERROR_INT, Const.ERROR_OTA_UPDATE_FAILED);
        } else if (code == Error.ERROR_USB_DETACHED) {
            // USB detached errors
            intent.putExtra(Const.EXTRA_OTA_ERROR_INT, Const.ERROR_OTA_USB_REMOVED);
        } else if (code == Error.ERROR_UNPACK_MCPU_UPDATE_MISSED) {
            // incomplete package - package must contain MCPU part
            intent.putExtra(Const.EXTRA_OTA_ERROR_INT, Const.ERROR_OTA_INVALID_PACKAGE);
        } else if (code == Error.ERROR_UNPACK_VCPU_UPDATE_MISSED) {
            // incomplete package - package must contain VCPU part
            intent.putExtra(Const.EXTRA_OTA_ERROR_INT, Const.ERROR_OTA_INVALID_PACKAGE);
        } else if (code == Error.ERROR_CAN_ARCH_MISMATCH) {
            // incomplete package - package name must matches with HU CAN architecture
            intent.putExtra(Const.EXTRA_OTA_ERROR_INT, Const.ERROR_OTA_INVALID_PACKAGE);
        } else if (code == Error.ERROR_UPDATE_VCPU_IN_PBL_MODE) {
            // VCPU update error
            intent.putExtra(Const.EXTRA_OTA_ERROR_INT, Const.ERROR_OTA_VCPU_UPDATE_ERROR);
        } else if (code == Error.ERROR_NON_IDLE_MONITOR_RESET) {
            // Non Idle Monitor reset triggered error
            intent.putExtra(Const.EXTRA_OTA_ERROR_INT, Const.ERROR_OTA_VCPU_UPDATE_ERROR);
        } else if (code == Error.ERROR_UPDATE_BRICKED_VCPU) {
            // Bricked VCPU error
            intent.putExtra(Const.EXTRA_OTA_ERROR_INT, Const.ERROR_OTA_BRICKED_DEVICE);
        } else {
            // Update failed for any other errors
            intent.putExtra(Const.EXTRA_OTA_ERROR_INT, Const.ERROR_OTA_UPDATE_FAILED);
        }
        return intent;
    }
}
