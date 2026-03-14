/**
 * @file WiFiMessageFragment.java
 * @brief Class to display WiFi messages screens
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Nimitha
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.wificlientsettings.R;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsStringConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsUtilities;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWiFiDetailsPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.WiFiDetailsPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to display WiFi messages screens
 */
public class WiFiMessageFragment extends Fragment {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Ui components
     */
    private TextView mTextWiFiMessage;
    private TextView mTextWiFiMessageWarning;

    /**
     * Instance of IWiFiDetailsPresenter
     */
    private IWiFiDetailsPresenter mWiFiDetailsPresenter;

    /**
     * Stores the context
     */
    private Context mContext;

    /**
     * Stores the application exit status.
     */
    private boolean mExitStatus;

    /**
     *  Default Constructor
     */
    public WiFiMessageFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *     view.
     *
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                          onSaveInstanceState(Bundle)
     * @return Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        View view = inflater.inflate(R.layout.fragment_wifi_message, container, false);
        mContext = this.getContext();
        mWiFiDetailsPresenter = WiFiDetailsPresenter.getInstance();
        mTextWiFiMessage = view.findViewById(R.id.text_view_wifi_message);
        mTextWiFiMessageWarning = view.findViewById(R.id.text_view_wifi_message_warning);
        loadMessageScreen();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from
     *     the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        TraceLog.exitLog();
    }

    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        WiFiDetailsPresenter.getInstance().subscribeHkBackBtn();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                " WC WIFI_MSGFrag onResume()->subscribeHkBackBtn",
                WifiClientSettingsHmiConstants.TAG + " WC WIFI_MSGFrag onResume()->subscribeHkBackBtn");
        TraceLog.exitLog();
    }

    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        WiFiDetailsPresenter.getInstance().unSubscribeHkBackBtn();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                " WC WIFI_MSGFrag onPause->UnsubscribeHKBackBtn",
                WifiClientSettingsHmiConstants.TAG + " WC WIFI_MSGFrag onPause->UnsubscribeHKBackBtn");
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to call setMessage method corresponding to the wifi status.
     */
    private void loadMessageScreen() {
        TraceLog.entryLog();
        mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
        boolean softwareDownloadWiFiEnableStatus =
                mWiFiDetailsPresenter.isSoftwareDownloadsOverWifiEnabled();
        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIMESSAGEFRAGMENT_LOADMESSAGESCREEN_STATUS,
                "softwareDownloadWiFiEnableStatus " + softwareDownloadWiFiEnableStatus,
                WifiClientSettingsHmiConstants.TAG
                        + " softwareDownloadWiFiEnableStatus " + softwareDownloadWiFiEnableStatus);
        int messageStatus = WifiClientSettingsHmiConstants.MessageState.WIFI_ENABLING;
        if (mExitStatus) {
            messageStatus = WifiClientSettingsHmiConstants.MessageState.WIFI_EXITING;
            setMessage(messageStatus);
        } else {
            if (softwareDownloadWiFiEnableStatus) {
                messageStatus = WifiClientSettingsHmiConstants.MessageState.WIFI_CONFIGURING;
                setMessage(messageStatus);
                boolean wiFiEnableStatus = mWiFiDetailsPresenter.isWiFiEnabled();
                mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIMESSAGEFRAGMENT_WIFIENABLED_STATUS,
                        "wiFiEnableStatus " + wiFiEnableStatus,
                        WifiClientSettingsHmiConstants.TAG + " wiFiEnableStatus " + wiFiEnableStatus);
                if (wiFiEnableStatus) {
                    mWiFiDetailsPresenter.startWiFiScan();
                }
            } else {
                setMessage(messageStatus);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set the message to be displayed on the screen.
     * @param messageState : state which decides the message.
     */
    private void setMessage(int messageState) {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIMESSAGEFRAGMENT_SETMESSAGE_STATE,
                "messageState: " + messageState,
                WifiClientSettingsHmiConstants.TAG + " messageState: " + messageState);
        switch (messageState) {
            case WifiClientSettingsHmiConstants.MessageState.WIFI_ENABLING:
                mLogUtility.info(WifiClientSettingsLogIds.WC_MSGSTATE_WIFI_ENABLING);
                mTextWiFiMessage.setText(WifiClientSettingsUtilities
                        .getResourceString(mContext, WifiClientSettingsStringConstants
                                .MESSAGE_ENABLE_WIFI_SOFTWARE_DOWNLOAD));
                mTextWiFiMessageWarning.setText(WifiClientSettingsUtilities
                        .getResourceString(mContext, WifiClientSettingsStringConstants
                                .TEXT_CONNECTION_STATUS));
                mTextWiFiMessage.setVisibility(View.VISIBLE);
                mTextWiFiMessageWarning.setVisibility(View.VISIBLE);
                mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
                break;
            case WifiClientSettingsHmiConstants.MessageState.WIFI_CONFIGURING:
                mLogUtility.info(WifiClientSettingsLogIds.WC_MSGSTATE_WIFI_CONFIGURING);
                mTextWiFiMessage.setText(WifiClientSettingsUtilities
                        .getResourceString(mContext, WifiClientSettingsStringConstants
                                .MESSAGE_WIFI_CONFIGURING));
                // Fix for CACAQ-10190
                mTextWiFiMessage.setVisibility(View.INVISIBLE);
                mTextWiFiMessageWarning.setVisibility(View.INVISIBLE);
                break;
            case WifiClientSettingsHmiConstants.MessageState.WIFI_EXITING:
                mLogUtility.info(WifiClientSettingsLogIds.WC_MSGSTATE_WIFI_EXITING);
                mTextWiFiMessage.setText(WifiClientSettingsUtilities
                        .getResourceString(mContext, WifiClientSettingsStringConstants
                                .MESSAGE_WIFI_EXITING));
                // Fix for CACAQ-10190
                mTextWiFiMessage.setVisibility(View.INVISIBLE);
                mTextWiFiMessageWarning.setVisibility(View.INVISIBLE);
                break;
            default:
                mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIMESSAGEFRAGMENT_SETMESSAGE_INVALID_STATE,
                        "Invalid messageState",
                        WifiClientSettingsHmiConstants.TAG + " Invalid messageState");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set application exit status.
     * @param exitStatus : exit status of application.
     */
    public void setExitStatus(boolean exitStatus) {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_WIFIMESSAGEFRAGMENT_SETEXITSTATUS_STATE,
                "ExitStatus: " + exitStatus,
                WifiClientSettingsHmiConstants.TAG + " ExitStatus: " + exitStatus);
        mExitStatus = exitStatus;
        TraceLog.exitLog();
    }
}
