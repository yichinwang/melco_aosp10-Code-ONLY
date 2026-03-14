/**
 * @file        IPhoneModel.java
 * @brief       Interface between PhoneFragment and its model
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Interface used for the communication from PhoneFragmentModel and PhoneFragmentPresenter.
 */
public interface IPhoneModel {
    /**
     * @brief The method is used to initialize member variables and bind service
     * @param context : Object of context
     */
    void initialize(Context context);

    /**
     * @brief Method to return the Context object
     * @return Context - Intance of Context set
     */
    Context getContext();

    /**
     * Method to de-initialize PhoneBaseModel
     * @param context : Object of context
     */
    void deInitialize(Context context);

    /**
     * @brief Constructor used to set Initialize Finished listener object.
     *
     * @param listener : Model interface reference to update bind details from model to
     *        presenter.
     */
    void setInitializeFinishedListener(IInitializeFinished listener);

    /**
     * @brief Function used to remove listener of CallbackManager.
     */
    void removeListener();

    /**
     * @brief Function used to add listener of CallbackManager.
     */
    void addListener();

    /**
     * @brief Method to register tune scroll knob key.
     */
    void registerTuneScrollKnobKey();

    /**
     * @brief Method to unregister tune scroll knob key.
     */
    void unregisterTuneScrollKnobKey();

    /**
     * @brief This method is used to stop voice recognition
     */
    void stopVoiceRecognition();

    /**
     * @brief Sets the context.
     * @param switchCallTap : Contains tue object of ISwitchPhoneTab
     */
    void setPhonePresenter(ISwitchPhoneTab switchCallTap);

    /**
     * @brief The method is used to set the IDeviceConnectionStatus listener
     * @param listener : Contains the IDeviceConnectionStatus instance.
     */
    void setDeviceDataStatusChangeListener(IConnectionChange listener);

    /**
     * @brief The method is used to set the IVoiceRecognitionChange listener
     * @param listener : Contains the IVoiceRecognitionChange instance.
     */
    void setVrStatusChangeListener(IVoiceRecognitionChange listener);

    /**
     * @brief Overridden function used to reset the phone tab.
     */
    void resetPhoneTab();

    /**
     * @brief method for switch to call tab
     * @param callDataList : contains list of call data
     */
    void switchToCallTab(List<CallData> callDataList);

    /**
     * @brief Overridden function used to enable shortcut calls.
     * @param deviceId : Contains device id
     */
    void isShortcutEnable(String deviceId);

    /**
     * @brief Method used to send incoming call status to the view.
     * @param callData : Contains the Incoming call details
     * @param incomingStatus :Contains the call status used to check whether it is an Incoming call
     */
    void incomingCallStatusChanged(CallData callData, boolean incomingStatus);

    /**
     * @brief Overridden function used to set the popups list.
     * @param popupList : Contains the popup list
     */
    void setPopupList(ConcurrentHashMap<Integer, Integer> popupList);

    /**
     * @brief Overridden function used to get popups list.
     * @return ConcurrentHashMap&lt;Integer, Integer&gt; : Returns the popup list.
     */
    ConcurrentHashMap<Integer, Integer> getPopupList();

    /**
     * @brief Overridden function used to check and clear the popup Id from popup list.
     * @param popupId : Contains the popup Id which needs to be clear
     * @param receiptNumber : Contains the popup receipt number.
     */
    void clearPopupId(int popupId, int receiptNumber);

    /**
     * @brief Method to reset the auto connection.
     */
    void resetAutoConnection();

    /**
     * @brief Method used to set the last viewed tab id.
     * @param lastViewedTabId : Last viewed tab id.
     */
    void setLastViewedTab(int lastViewedTabId);

    /**
     * @brief Method used to get the last viewed tab id.
     * @return int : return last viewed tab id.
     */
    int getLastViewedTab();

    /**
     * @brief Method used to set display status of phone screen
     * @param displayState : display state of phone screen
     */
    void setPhoneDisplayStatus(int displayState);

    /**
     * @brief Method used to set display status of phone module
     * @param status : display status of phone module
     */
    void setPhoneModuleActiveStatus(boolean status);

    /**
     * @brief Method used to set display status of DM screen
     * @param status : display status of DM screen
     */
    void setDmScreenActiveStatus(boolean status);

    /**
     * @brief Function used to get module up status.
     * @return boolean:Phone active status
     */
    boolean getDmScreenActiveStatus();

    /**
     * @brief Method used to get display status of phone module
     * @return boolean:Phone active status
     */
    boolean getPhoneModuleActiveStatus();

    /**
     * @brief Function used to get shortcut activity up status.
     * @return boolean: activity active status
     */
    boolean getShortcutActivityStatus();

    /**
     * @brief Function used to get shortcut activity up status.
     * @param shortcutActivityStatus : status of shortcut activity.
     */
    void setShortcutActivityStatus(boolean shortcutActivityStatus);


    /**
     * @brief Method used to get the region.
     * @return int : return region.
     */
    int getRegion();

    /**
     * @brief Method used to get the vehicle variant.
     * @return int : return vehicle variant.
     */
    int getVehicleVariant();

    /**
     * @brief Method used to get the country code.
     * @return int : return country code.
     */
    int getVariantCountryCode();

    /**
     * @brief This interface class used for notifying service binding success.
     */
    interface IInitializeFinished extends IPhoneBaseObserver {
        /**
         * @brief This method will be invoked when a connection to the Service has been established.
         */
        void onBindSuccess();

        /**
         * @brief This method will be invoked when a connection to the Service has been established.
         */
        void onRebindSuccess();
    }

    /**
     * @brief This interface class used for notifying device connection/disconnection status
     *        received from service.
     */
    interface IConnectionChange {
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
         * @brief Overridden function used to handle tab enable and disable states.
         */
        void changeTabEnableStatus();

        /**
         * @brief This method will be invoked when Projection connection status change is received
         *        from Device manager service.
         * @param deviceId         : Device address.
         * @param projectionStatus : Projection status.
         * @param profileType      : Type of Projection used.
         */
        void onProjectionConnectionStatusChanged(String deviceId, int projectionStatus, int
                profileType);

    }

    /**
     * @brief This interface class used for notifying VR status received from service.
     */
    interface IVoiceRecognitionChange {
        /**
         * @brief Method to notify voice recognition status
         * @param vrStatus : Voice recognition status.1 if voice recognition starts else 0.
         */
        void voiceRecognitionStatusChanged(@PhoneHmiConstants.VoiceRecognition int vrStatus);
    }

    /**
     * @brief Interface used for the communication from PhoneFragmentModel and
     *        PhoneFragmentPresenter.
     */
    interface ISwitchPhoneTab {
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
         * @brief This method used to check the status of incoming call
         * @param callData : Contains the call detail list
         * @param incomingStatus : Contains the call status used to check whether
         *                      it is an Incoming call
         */
        void incomingCallStatusChanged(CallData callData, boolean incomingStatus);
    }

    /**
     * @brief Method to get product enabled Status.
     * @return boolean : Return product enabled status.
     */
    boolean getProductEnabledStatus();

    /**
     * @brief Method to save product enabled Status.
     * @param productEnabledStatus : boolean product enabled status
     */
    void setProductEnabledStatus(boolean productEnabledStatus);

}
