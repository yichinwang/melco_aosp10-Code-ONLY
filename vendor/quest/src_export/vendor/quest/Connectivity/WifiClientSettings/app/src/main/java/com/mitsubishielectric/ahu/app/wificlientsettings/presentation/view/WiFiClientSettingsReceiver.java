package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view;

import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.CAMPAIGN_STATUS_CODE;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.VEHICLE_PACKAGE_NAME;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.app.wificlientsettings.WifiClientSettingsActivity;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief WiFiClientSettingsReceiver is used to handle wificlientettings exit events.
 */
public class WiFiClientSettingsReceiver extends BroadcastReceiver {

    /**
     * Instance of WifiClientSettingsActivity
     */
    private WifiClientSettingsActivity mWifiClientSettingsActivity;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @param mContext : Instance of Context.
     * @brief Constructor for WiFiClientSettingsReceiver.
     */
    public WiFiClientSettingsReceiver(WifiClientSettingsActivity mContext) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
        mWifiClientSettingsActivity = mContext;
    }

    /**
     * @param context : Instance of Context.
     * @param intent  : Instance of Intent.
     * @brief Method used to handle receiving events.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WCSR_ONRCV_WIFI_CLNT_RECVR,
                WifiClientSettingsHmiConstants.TAG
                        + " WifiClientSettingsReceiver ",
                intent.getAction());
        if (intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)) {
            if (intent.getAction().equals(Const.ACTION_OTA_UPDATE_HAS_INTERRUPTED)) {
                mLogUtility.info(WifiClientSettingsLogIds.WC_INTERRUPT_RECEIVED,
                        WifiClientSettingsHmiConstants.TAG
                                + "WiFiClientSettingsReceiver_Interrupted");
                finishWifiClientSettings(context);
            } else if (intent.getAction().equals(WifiClientSettingsHmiConstants.WIFI_CLIENT_EXIT_INTENT)) {
                mLogUtility.info(WifiClientSettingsLogIds.WC_RECEIVING_EXIT_BROADCAST);
                finishWifiClientSettings(context);
            } else {
                mLogUtility.info(WifiClientSettingsLogIds.WCSR_ONRCV_ACTN_NOT_MTCHS,
                        WifiClientSettingsHmiConstants.TAG
                                + "WifiClilentSettings action not matches");
            }
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WCSR_ONRCV_INTRPT_CTGRY_NOT_MTCHS,
                    WifiClientSettingsHmiConstants.TAG
                            + "WifiClilentSettings Interrupted Category not matches");
        }
        TraceLog.exitLog();
    }

    private void finishWifiClientSettings(Context context) {
        TraceLog.entryLog();
        if (mWifiClientSettingsActivity != null) {
            SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
            // send intent to vehicle hmi if campaign is not enabled
            boolean campaign = preferences.getBoolean(CAMPAIGN_STATUS_CODE, false);
            mLogUtility.info(WifiClientSettingsLogIds.WC_CALLING_PACKAGE_NAME,
                    "PackageName in finishWifiClientSettings(): "
                            + mWifiClientSettingsActivity.getCallingPackageName());
            if (campaign) {
                mLogUtility.info(WifiClientSettingsLogIds.WC_CAMPAIGN_STATUS_RECEIVED_TRUE,
                        "Campaign Status in finishWifiClientSettings is true",
                        "Campaign Status in finishWifiClientSettings is true");
            } else {
                if (!TextUtils.isEmpty(mWifiClientSettingsActivity.getCallingPackageName()) &&
                        mWifiClientSettingsActivity.getCallingPackageName()
                                .contentEquals(VEHICLE_PACKAGE_NAME)) {
                    Intent backIntent = mWifiClientSettingsActivity.getPackageManager()
                            .getLaunchIntentForPackage(VEHICLE_PACKAGE_NAME);
                    backIntent.putExtra(WifiClientSettingsHmiConstants.INTENT_WC_BACKBUTTON_PRESSED,
                            "WC_BACKBUTTON_PRESSED");
                    if (backIntent != null) {
                        mWifiClientSettingsActivity.startActivity(backIntent);
                    }
                }
            }
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean(CAMPAIGN_STATUS_CODE, false);
            editor.apply();
            mLogUtility.info(WifiClientSettingsLogIds.WC_SET_CAMPAIGN_STATUS,
                    "setCampaignStatusValue in receiver: false");
            mWifiClientSettingsActivity.setCallingPackageName(null);
            mLogUtility.info(WifiClientSettingsLogIds.WC_CALLING_PACKAGE_NAME,
                    "PackageName in onClose() after: "
                            + mWifiClientSettingsActivity.getCallingPackageName());
            mWifiClientSettingsActivity.finish();
            mLogUtility.info(WifiClientSettingsLogIds.WC_FINISHING_ACTIVITY);
        }
        TraceLog.exitLog();
    }
}