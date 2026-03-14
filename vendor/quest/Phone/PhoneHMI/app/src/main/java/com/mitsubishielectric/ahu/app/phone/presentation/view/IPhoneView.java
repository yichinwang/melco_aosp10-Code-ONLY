/**
 * @file      IPhoneView.java
 * @brief     Interface between PhoneFragment and its presenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Intent;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import java.util.List;

/**
 * @brief Interface used for the communication from PhoneFragmentPresenter and PhoneFragment.
 */
public interface IPhoneView {
    /**
     * @brief Method used for loading the phone view.
     */
    void loadScreen();

    /**
     * @brief Method used for loading the phone view.
     */
    void loadScreenOnRebind();

    /**
     * @brief This method will be invoked when device is disconnected.
     * @param deviceId : Id of a particular device.
     */
    void onDisconnected(String deviceId);

    /**
     * @brief This method will be invoked when device is connected.
     */
    void onConnected();

    /**
     * @brief Function used to handle tab enable and disable states
     */
    void changeTabEnableStatus();

    /**
     * @brief This method used to switch to call tab.
     * @param callDataList : Contains the call detail list
     */
    void switchToCallTab(List<CallData> callDataList);

    /**
     * @brief Overridden function used to enable shortcut calls.
     * @param deviceId : Contains device id
     */
    void isShortcutEnable(String deviceId);

    /**
     * @brief This method used to reset the phone tab.
     */
    void resetPhoneTab();

    /**
     * @brief This method used to update the view of incoming call
     *
     * @param callData : Contains the call detail list
     * @param incomingStatus : Contains the call status used to check whether it is an Incoming call
     */
    void incomingCallStatusChanged(CallData callData, boolean incomingStatus);

    /**
     * @brief This method used to switch to single call tab.
     * @param callDataList : Contains the call detail list
     */
    void removeMultiCallScreen(List<CallData> callDataList);

    /**
     * @brief Method to notify voice recognition status
     * @param vrStatus : Voice recognition status.1 if voice recognition starts else 0.
     */
    void voiceRecognitionStatusChanged(int vrStatus);

    /**
     * @brief Method to show device manager screen
     */
    void showDeviceManager();

    /**
     * @brief Method to handle device manager popup
     * @param showStatus : represent the screen device manager popup status.
     */
    void handleDeviceManagerPopup(boolean showStatus);

    /**
     * @brief Function used to get intent received from other modules.
     * @param intent : Instance of intent.
     */
    default void onBroadcastReceived(Intent intent) {
        //Do Nothing
    }

    /**
     * @brief Function used to set highlight for Menubar icon
     * @param packageName : indicates the package name
     */
    default void setAndHighlightMenuBar(String packageName) {
        //Do Nothing
    }

    /**
     * @brief Method used to notify DeviceManager foreground status
     * @param status : true if Device Manager in foreground else false
     */
    default void notifyDmInForegroundStatus(boolean status) {
        //Do Nothing
    }
}
