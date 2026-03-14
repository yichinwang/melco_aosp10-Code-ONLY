/**
 * @file      WiFiOptionDialog.java
 * @brief     Class used to show options for wifi networks
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.mitsubishielectric.ahu.app.wificlientsettings.R;
import com.mitsubishielectric.ahu.app.wificlientsettings.WifiClientSettingsActivity;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsStringConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsUtilities;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.WiFiData;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWiFiDetailsPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.WiFiDetailsPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class used to show options for wifi networks
 */
public class WiFiOptionDialog implements View.OnClickListener, DialogInterface.OnDismissListener {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Ui components
     */
    private final Button mBtnConnect;
    private final Button mBtnForget;
    private final LinearLayout mMainLayout;


    /**
     * Instance of IWiFiDetailsPresenter.
     */
    private IWiFiDetailsPresenter mWiFiDetailsPresenter;

    /**
     * Instance of Dialog class
     */
    private final Dialog mDialog;

    /**
     * Current context
     */
    private final Context mContext;

    /**
     * Current context
     */
    private final WiFiData mWiFiData;

    /**
     * Instance of device screen size
     */
    private boolean mScreenSize;

    /**
     * Instance of device 10.1P screen size
     */
    private boolean mIsTenpointOneP;

    /**
     * @brief Function used to show the popup.
     * @param context : Current context
     * @param  wiFiData : wifi network details
     */
    public WiFiOptionDialog(Context context, WiFiData wiFiData) {
        TraceLog.entryLog();
        mContext = context;
        mWiFiData = wiFiData;
        mDialog = new Dialog(mContext);
        mDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        mScreenSize = WifiClientSettingsUtilities.isEightPointFourOrTenPointOneVariant(context);
        mIsTenpointOneP = WifiClientSettingsUtilities.isTenPointOneP(context);
        mDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        mDialog.setCancelable(false);
        mDialog.setCanceledOnTouchOutside(true);
        mDialog.setContentView(R.layout.dialog_wifi_options);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
        mMainLayout = mDialog.findViewById(R.id.layout_wifi_options);
        mBtnConnect = mDialog.findViewById(R.id.button_connect_wifi);
        mBtnForget = mDialog.findViewById(R.id.button_forget_wifi);
        mWiFiDetailsPresenter = WiFiDetailsPresenter.getInstance();
        mDialog.setOnDismissListener(this::onDismiss);
        mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIOPTIONDIALOG_NETWORKLEVEL,
                WifiClientSettingsHmiConstants.TAG + "UserInteraction_WiFiOptionDialog Constructor reschedule");
        if (mScreenSize) {
            if (mIsTenpointOneP) {
                // Do Nothing
            } else {
                TextView mTextViewWifiOptionTitle = mDialog.findViewById(R.id.text_view_wifi_options_title);
                RelativeLayout mImgCloseLayout = mDialog.findViewById(R.id.layout_image_close);
                mTextViewWifiOptionTitle.setText(WifiClientSettingsUtilities
                        .getResourceString(mContext, WifiClientSettingsStringConstants
                                .WIFI_OPTIONS_HEADER_TEXT));
                mImgCloseLayout.setOnClickListener(this);
            }

        } else {
            // Do Nothing
        }
        mBtnForget.setText(WifiClientSettingsUtilities
                .getResourceString(mContext, WifiClientSettingsStringConstants
                        .WIFI_OPTIONS_FORGET_BTN));
        mBtnConnect.setText(WifiClientSettingsUtilities
                .getResourceString(mContext, WifiClientSettingsStringConstants
                        .WIFI_OPTIONS_CONNECT_BTN));
        mWiFiDetailsPresenter = WiFiDetailsPresenter.getInstance();
        if (wiFiData != null) {
            boolean connectionStatus = wiFiData
                    .getNetWorkConnectionStatus();
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIOPTIONDIALOG_CONNECTSTATUS,
                    "connectionStatus : " + connectionStatus,
                    WifiClientSettingsHmiConstants.TAG + " connectionStatus : " + connectionStatus);
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIOPTIONDIALOG_NETWORKLEVEL,
                    "NetWork Level : " + wiFiData.getNetWorkLevel(),
                    WifiClientSettingsHmiConstants.TAG + " NetWork Level : " + wiFiData.getNetWorkLevel());
            boolean isAvailable = wiFiData.getNetWorkLevel()
                    != WifiClientSettingsHmiConstants.SignalStrength.SIGNAL_STRENGTH_INVALID;
            if (isAvailable) {
                mBtnConnect.setEnabled(!connectionStatus);
            } else {
                mBtnConnect.setEnabled(false);
            }

            if (connectionStatus) {
                if (mScreenSize) {
                    // Do Nothing
                } else {
                    Drawable drawableConnect = mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.ic_check_disabled_56);
                    mBtnConnect.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, drawableConnect, null);
                }
            } else {
                if (mScreenSize) {
                    // Do Nothing
                } else {
                    Drawable drawableConnect = mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.ic_check_56);
                    mBtnConnect.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, drawableConnect, null);
                }
            }

            boolean savedStatus = wiFiData
                    .getNetworkSavedStatus();
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIOPTIONDIALOG_SAVEDSTATUS,
                    "savedStatus : " + savedStatus,
                    WifiClientSettingsHmiConstants.TAG + " savedStatus : " + savedStatus);
            if (savedStatus) {
                mBtnForget.setEnabled(true);
                if (mScreenSize) {
                    // Do Nothing
                } else {
                    Drawable drawableForget = mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.ic_delete_56);
                    mBtnForget.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, drawableForget, null);
                }
            } else {
                mBtnForget.setEnabled(false);
                if (mScreenSize) {
                    // Do Nothing
                } else {
                    Drawable drawableForget = mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.ic_delete_disabled_56);
                    mBtnForget.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, drawableForget, null);
                }
            }
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIOPTIONDIALOG_WIFIDATA_NULL,
                    "wiFiData : null",
                    WifiClientSettingsHmiConstants.TAG + " wiFiData : null");
        }
        mBtnConnect.setOnClickListener(this);
        mBtnForget.setOnClickListener(this);
        mMainLayout.setOnClickListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to show the popup.
     */
    public void showDialog() {
        TraceLog.entryLog();
        if (mDialog != null) {
            mDialog.show();
            WiFiDetailsPresenter.getInstance().unSubscribeHkBackBtn();
            mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                    " WC WIFI_Dialog showDialog->UnsubscribeHKBackBtn",
                    WifiClientSettingsHmiConstants.TAG + " WC WIFI_Dialog showDialog->UnsubscribeHKBackBtn");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method used to set click listeners for Ui components.
     * @param view : Instance of View
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        if (view != null) {
            switch (view.getId()) {
                case R.id.button_connect_wifi:
                    mDialog.dismiss();
                    mLogUtility.info(WifiClientSettingsLogIds.WC_CONNECTBUTTON_CLICKED);
                    connectWiFiNetwork();
                    mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
                    break;
                case R.id.button_forget_wifi:
                    mLogUtility.info(WifiClientSettingsLogIds.WC_FORGETBUTTON_CLICKED);
                    forgetWiFiNetwork();
                    mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
                    break;
                case R.id.layout_wifi_options:
                    mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
                    mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIOPTIONDIALOG_LAYOUT_WIFI_OPTNS,
                            "UserInteraction_WifiOptionDialog layout_wifi_options reschedule");
                    break;
                case R.id.layout_image_close:
                    mLogUtility.info(WifiClientSettingsLogIds.WC_OPTIONDIALOG_CLOSE_CLICKED);
                    mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
                    mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIOPTIONDIALOG_LAYOUT_IMG_CLSE,
                            "UserInteraction_WifiOptionDialog layout_image_close reschedule");
                    mDialog.dismiss();
                    break;
                default:
                    mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIOPTIONDIALOG_LAYOUT,
                            "unhandled button click");
                    break;
            }
        } else {
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFIOPTIONDIALOG_VIEW_NULL,
                    "View is null!",
                    WifiClientSettingsHmiConstants.TAG + " View is null!");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to connect a Wifi network
     */
    private void connectWiFiNetwork() {
        TraceLog.entryLog();
        String networkPassword = WifiClientSettingsHmiConstants.EMPTY_STRING;
        //Saved network password is passed to edit field, if the network is saved.
        if (mWiFiData != null) {
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFIOPTIONDIALOG_CONNECTWIFINETWORK_SAVEDSTATUS,
                    "Saved status! " + mWiFiData.getNetworkSavedStatus(),
                    WifiClientSettingsHmiConstants.TAG + " Saved status! " + mWiFiData.getNetworkSavedStatus());
            if (mWiFiData.getNetworkSavedStatus()) {
                networkPassword = mWiFiDetailsPresenter
                        .getNetworkCredentials(mWiFiData.getNetworkName());
                networkPassword = networkPassword.replace(
                        WifiClientSettingsHmiConstants.DOUBLE_QUOTES_TEMPLATE, "");
            } else {
                mLogUtility.warn(WifiClientSettingsLogIds
                                .WCMANAGER_WIFIOPTIONDIALOG_CONNECTWIFINETWORK_SAVEDSTATUS_FALSE,
                        "getNetworkSavedStatus : false",
                        WifiClientSettingsHmiConstants.TAG + " getNetworkSavedStatus : false");
            }

            Bundle bundle = new Bundle();
            bundle.putString("networkName", mWiFiData.getNetworkName());
            bundle.putString("networkPassword", networkPassword);
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_WIFIOPTIONDIALOG_NETWORKSRTY,
                    WifiClientSettingsHmiConstants.TAG,
                    "wiFiData.getNetworkSecurity() in WOD: " + mWiFiData.getNetworkSecurity());
            bundle.putInt("networkSecurity", mWiFiData.getNetworkSecurity());
            PasswordEntryFragment passwordEntryFragment = new PasswordEntryFragment();
            passwordEntryFragment.setArguments(bundle);
            ((WifiClientSettingsActivity) mContext).getSupportFragmentManager().beginTransaction()
                    .add(android.R.id.content, passwordEntryFragment, "PasswordEntryFragment")
                    .commit();
        }
        mDialog.dismiss();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to forget a Wifi network
     */
    private void forgetWiFiNetwork() {
        TraceLog.entryLog();
        String networkName = WifiClientSettingsHmiConstants.EMPTY_STRING;
        if (mWiFiData != null) {
            networkName = mWiFiData.getNetworkName();
        }
        mWiFiDetailsPresenter.stopWiFiScan();
        mLogUtility.info(WifiClientSettingsLogIds.WC_OPTION_FORGET_BUTTONCLICK);
        mWiFiDetailsPresenter.forgetWiFiNetwork(networkName);
        mDialog.dismiss();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                " WC WIFI_Dialog forgetWiFiNetwork",
                WifiClientSettingsHmiConstants.TAG + " WC WIFI_Dialog forgetWiFiNetwork");
        TraceLog.exitLog();
    }

    @Override
    public void onDismiss(DialogInterface dialog) {
        TraceLog.entryLog();
        WiFiDetailsPresenter.getInstance().subscribeHkBackBtn();
        mLogUtility.info(WifiClientSettingsLogIds.WC_DISMISS_OPTION_DIALOG);
        TraceLog.entryLog();
    }
}
