/**
 * @file       SecondAppBroadCastManager.java
 * @brief      SecondAppBroadCastManager class is used to send broadcast related to second party app
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.secondappstatusmanager;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief SecondAppBroadCastManager class is used to send broadcast related to second party app
 */
public class SecondAppBroadCastManager {
    /**
     * Member variable to hold the request code string constant.
     */
    private static final String EXTRA_REQUEST_CODE = "com.fca.Uconnect.CommonApp.extra.REQUEST_CODE";

    /**
     * Member variable to hold the callback string constant.
     */
    private static final String EXTRA_CALLBACK = "com.fca.Uconnect.CommonApp.extra.CALLBACK";

    /**
     * Member variable to hold the package name string constant.
     */
    private static final String EXTRA_PACKAGE_NAME = "com.fca.Uconnect.CommonApp.extra.PACKAGE";
    /**
     * Member variable to hold the static instance of IsmManager.
     */
    private static final SecondAppBroadCastManager SECOND_APP_BROAD_CAST_MANAGER
            = new SecondAppBroadCastManager();

    /**
     * Member variable to hold the Result OK value.
     */
    private final int mResultOk = android.content.pm.PackageInstaller.STATUS_SUCCESS;

    /**
     * Member variable to hold the Action for CheckAvialability.
     */
    private final String mCheckAvailabilityAction = "com.fca.Uconnect.CommonApp.CHECK_APP_AVAILABILITY";

    /**
     * Member variable to hold the Result Not Ok value
     */
    private final int mResultNok = android.content.pm.PackageInstaller.STATUS_FAILURE;

    /**
     * Member variable to hold the instance of application context
     */
    private Context mContext;

    /**
     * @brief Method to get static instance of AppManager.
     * @return SECOND_APP_BROAD_CAST_MANAGER  Instance of SecondAppBroadCastManager.
     */
    public static SecondAppBroadCastManager getInstance() {
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, " instance method return ");
        return SECOND_APP_BROAD_CAST_MANAGER;
    }

    /**
     * @brief Method to send Avialability check request to AppManager.
     * @param context Instance of Context.
     * @param packageCode unique code for each Second party Applications Packages.
     */
    public void sendAvailabiliyRequest(Context context, int packageCode) {
        mContext = context;
        Log.d("SYS_APP", "sendAvailabiliyRequest " + packageCode);
        String packagname = "";
        switch (packageCode) {
            case SysInterfaceConstant.SecondAppRequestCode.AOTA_UPDATER:
                packagname = SysInterfaceConstant.SecondAppPackage.AOTA_UPDATER;
                break;
            case SysInterfaceConstant.SecondAppRequestCode.AOTA:
                packagname = SysInterfaceConstant.SecondAppPackage.AOTA;
                break;
            case SysInterfaceConstant.SecondAppRequestCode.ASSIST:
                packagname = SysInterfaceConstant.SecondAppPackage.ASSIST;
                break;
            case SysInterfaceConstant.SecondAppRequestCode.BATTERY_VEHICLE:
                packagname = SysInterfaceConstant.SecondAppPackage.BATTERY_VEHICLE;
                break;
            case SysInterfaceConstant.SecondAppRequestCode.ECO_ALGORITHM_SERVICE:
                packagname = SysInterfaceConstant.SecondAppPackage.ECO_ALGORITHM_SERVICE;
                break;
            case SysInterfaceConstant.SecondAppRequestCode.ECO_CACHING:
                packagname = SysInterfaceConstant.SecondAppPackage.ECO_CACHING;
                break;
            case SysInterfaceConstant.SecondAppRequestCode.IVA:
                packagname = SysInterfaceConstant.SecondAppPackage.IVA;
                break;
            case SysInterfaceConstant.SecondAppRequestCode.IVM:
                packagname = SysInterfaceConstant.SecondAppPackage.IVM;
                break;
            case SysInterfaceConstant.SecondAppRequestCode.PHEV:
                packagname = SysInterfaceConstant.SecondAppPackage.PHEV;
                break;
            case SysInterfaceConstant.SecondAppRequestCode.SOS:
                packagname = SysInterfaceConstant.SecondAppPackage.SOS;
                break;
            case SysInterfaceConstant.SecondAppRequestCode.TC:
                packagname = SysInterfaceConstant.SecondAppPackage.TC;
                break;
            case SysInterfaceConstant.SecondAppRequestCode.WIFI_HOTSTOP:
                packagname = SysInterfaceConstant.SecondAppPackage.WIFI_HOTSTOP;
                break;
            case SysInterfaceConstant.SecondAppRequestCode.MHEV:
                packagname = SysInterfaceConstant.SecondAppPackage.MHEV;
                break;
            default:
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "Package Name : " + packagname);
                break;
        }
        sendBroadcastforAvailabilityCheck(packagname, packageCode);
    }

    /**
     * @brief Method to send Broadast for Avialability check request to AppManager.
     * @param packageName Package name of Second party Applicaiton.
     * @param requestCode unique request code for each Second party Applications Packages.
     */
    private void sendBroadcastforAvailabilityCheck(String packageName, int requestCode) {
        Log.d("SYS_APP", "sendAvailabiliyRequest - " + packageName + " - " + requestCode);
        Messenger messenger = new Messenger(new Handler(Looper.getMainLooper()) {
            @Override
            public void handleMessage(Message msg) {
                super.handleMessage(msg);
                handleIncomingMessage(msg);
            }
        });

        Intent intent = new Intent();
        intent.setAction(mCheckAvailabilityAction);
        //Request code.
        intent.putExtra(EXTRA_REQUEST_CODE, requestCode);
        //Handler.
        intent.putExtra(EXTRA_CALLBACK, messenger);
        //Second Party Application Package name.
        intent.putExtra(EXTRA_PACKAGE_NAME, packageName);
        mContext.getApplicationContext().sendBroadcast(intent);
    }

    /**
     * @brief This method handles the message from App Manager
     * @param msg : Message status
     */
    private void handleIncomingMessage(Message msg) {
        TraceLog.entryLog();
        Log.d("SYS_APP", "handleMessage");
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "Result from App Manager : " + msg.arg1);
        int result;
        Log.d("SYS_APP", "handleMessage - arg1 -" + msg.arg1);
        Log.d("SYS_APP", "handleMessage - arg2 -" + msg.arg2);
        Log.d("SYS_APP", "handleMessage - what -" + msg.what);
        if (msg.arg1 == mResultOk && msg.arg2 == mResultOk) {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "Result OK from App Manager : " + msg.arg1);
            SystemSettingManager.getInstance().openSecondPartyApp(msg.what);
        } else {
            if (msg.arg2 == SystemSettingServiceConstant.SecondAppErrorCode.AVAILABLE) {
                SystemSettingManager.getInstance().openSecondPartyApp(msg.what);
            } else {
                switch (msg.arg2) {
                    case SystemSettingServiceConstant.SecondAppErrorCode.INITIALIZING:
                        result = SystemSettingServiceConstant.SecondAppPopupConstant.INITIALIZING;
                        break;

                    case SystemSettingServiceConstant.SecondAppErrorCode.APKHASH_ERR:
                    case SystemSettingServiceConstant.SecondAppErrorCode.APKHASH_ERR_2:
                        result = SystemSettingServiceConstant.SecondAppPopupConstant.APKHASH_ERR;
                        break;

                    case SystemSettingServiceConstant.SecondAppErrorCode.SIGNATURE_ERR:
                        result = SystemSettingServiceConstant.SecondAppPopupConstant.SIGNATURE_ERR;
                        break;

                    case SystemSettingServiceConstant.SecondAppErrorCode.AOTA_UPDATE:
                        result = SystemSettingServiceConstant.SecondAppPopupConstant.AOTA_UPDATE_ERR;
                        break;

                    case SystemSettingServiceConstant.SecondAppErrorCode.TBM_UPDATE:
                        result = SystemSettingServiceConstant.SecondAppPopupConstant.TBM_UPDATE_ERR;
                        break;

                    case SystemSettingServiceConstant.SecondAppErrorCode.WIFI_ERR:
                        result = SystemSettingServiceConstant.SecondAppPopupConstant.WIFI_ERR;
                        break;

                    case SystemSettingServiceConstant.SecondAppErrorCode.SYSTEM_ERR:
                        result = SystemSettingServiceConstant.SecondAppPopupConstant.SYSTEM_ERR;
                        break;

                    case SystemSettingServiceConstant.SecondAppErrorCode.GPS_ERR:
                        result = SystemSettingServiceConstant.SecondAppPopupConstant.GPS_ERR;
                        break;

                    case SystemSettingServiceConstant.SecondAppErrorCode.BUB_ERR:
                        result = SystemSettingServiceConstant.SecondAppPopupConstant.BUB_ERR;
                        break;

                    case SystemSettingServiceConstant.SecondAppErrorCode.ECALL_ERR:
                        result = SystemSettingServiceConstant.SecondAppPopupConstant.ECALL_ERR;
                        break;

                    case SystemSettingServiceConstant.SecondAppErrorCode.ECALL_ACTIVE:
                        result = SystemSettingServiceConstant.SecondAppPopupConstant.ECALL_ACTIVE_ERR;
                        break;

                    default:
                        result = SystemSettingServiceConstant.SecondAppPopupConstant.APP_UNKNOWN_ERROR;
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "Result Unknown from App Manager : " + msg.arg1 + result);
                }
                SystemSettingManager.getInstance().handleSecondAppPopup(result);
            }
        }
        TraceLog.exitLog();
    }
}
