/**
 * @file       IIsmManager.java
 * @brief      IIsmManager provides all functionality related to InfotainmentStateManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vivek V T
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ism;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EDisplayTempPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EGeolocationPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAbnormalDisplayTempPopupStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IFullHmiDisplayStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRadioOffDelayListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;

/**
 * @brief IIsmManager provides all functionality related to InfotainmentStateManager.
 */
public interface IIsmManager {

    /**
     * @brief Method to set application context.
     * @param context : instance of Context.
     */
    void setContext(Context context);

    /**
     * @brief Method to set CmsBinder.
     * @param context : instance of Context.
     */
    void bindService(Context context);

    /**
     * @brief Method to subscribe screen off.
     * @param availabilityChangeListener : instance of IAvailabilityChangeListener.
     */
    void subscribeScreenOff(IAvailabilityChangeListener availabilityChangeListener);

    /**
     * @brief Method to unsubscribe screen off.
     * @param availabilityChangeListener : instance of IAvailabilityChangeListener.
     */
    void unSubscribeScreenOff(IAvailabilityChangeListener availabilityChangeListener);

    /**
     * @brief Method to subscribe System State Listener.
     * @param systemStateListener : instance of ISystemStateListener.
     */
    void subscribeSystemState(ISystemStateListener systemStateListener);

    /**
     * @brief Method to unsubscribe System State Listener.
     * @param systemStateListener : instance of IAvailabilityChangeListener.
     */
    void unSubscribeSystemState(ISystemStateListener systemStateListener);

    /**
     * @brief Method to subscribe Full HMI status change.
     * @param fullHmiDisplayStatusListener : instance of IFullHmiDisplayStatusListener.
     */
    void subscribeFullHmiDisplayStatus(IFullHmiDisplayStatusListener fullHmiDisplayStatusListener);

    /**
     * @brief Method to unsubscribe Full HMI status change.
     * @param fullHmiDisplayStatusListener : instance of IFullHmiDisplayStatusListener.
     */
    void unSubscribeFullHmiDisplayStatus(IFullHmiDisplayStatusListener fullHmiDisplayStatusListener);

    /**
     * @brief Method to unsubscribe Full HMI status change.
     * @return boolean : true if state is FullHMIDisplay else false
     */
    boolean getFullHmiDisplayStatus();

    /**
     * @brief Method to get current system State.
     * @return int : Current System state
     */
    ESystemState getSystemState();

    /**
     * @brief Method to update Geolocation popup status change.
     */
    void geolocationPopupStatusChanged(EGeolocationPopupStatus popupStatus);

    /**
     * @brief Method to notify IsmBinder received.
     */
    void notifyIsmBinderReceived();

    /**
     * @brief Method to register IsmBinderListener
     * @param ismBinderReceiver : instance of IIsmBinderReceiver.
     */
    void registerIsmBinderListener(IIsmBinderReceiver ismBinderReceiver);

    /**
     * @brief Method to subscribe Abnormal DisplayTemp Popup status change.
     * @param abnormalDisplayTempPopupStatusListener : instance of IAbnormalDisplayTempPopupStatusListener.
     */
    void subscribeAbnormalDisplayTempPopupStatus(
            IAbnormalDisplayTempPopupStatusListener abnormalDisplayTempPopupStatusListener);

    /**
     * @brief Method to unsubscribe Abnormal DisplayTemp Popup status change.
     * @param abnormalDisplayTempPopupStatusListener : instance of IAbnormalDisplayTempPopupStatusListener.
     */
    void unsubscribeAbnormalDisplayTempPopupStatus(
            IAbnormalDisplayTempPopupStatusListener abnormalDisplayTempPopupStatusListener);

    /**
     * @brief Method to subscribe Radio off delay value change.
     * @param radioOffDelayListener : instance of IRadioOffDelayListener.
     */
    void subscribeRadioOffDelay(IRadioOffDelayListener radioOffDelayListener);

    /**
     * @brief Method to get Abnormal DisplayTemp Popup status change.
     * @return boolean : status of AbnormalDisplayTemp
     */
    EDisplayTempPopupStatus getAbnormalDisplayTempPopupStatus();

    /**
     * @brief Method to get Radio Off Delay status.
     */
    int getRadioOffDelay();

    /**
     * @brief This interface is used to set the radio off delay.
     * @param switchOffTime :Radio off delay in Seconds
     */
    void setswitchOffTimeoutSettingValueChanged(int switchOffTime);
}
