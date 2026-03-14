/**
 * @file       IIsmManager.java
 * @brief      IIsmManager provides all functionality related to InfotainmentStateManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhilash
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.ism;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;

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
     * @brief Method to notify IsmBinder received.
     * @param kind : setting kind.
     * @param state : kind state value.
     */
    void notifyIsmStateChange(int kind, int state);

    /**
     * @brief Method to register IIsmListener
     * @param iIsmListener : instance of IIsmListener.
     */
    void registerIsmListener(IIsmListener iIsmListener);

    /**
     * @brief Method to get AntiTheftStatus.
     */
    int getAntiTheftStatus();

    /**
     * @brief Method to notify Popup shown.
     */
    void notifyOnPopupShowed();

    /**
     * @brief Method to notify Popup closed.
     */
    void notifyOnPopupClosed();

    /**
     * @brief Method to get Screen/User On/OffStatus.
     */
    boolean getScreenUserOnOfStatus();

    /**
     * @brief This interface is used to set the radio off delay.
     * @param switchOffTime :Radio off delay in Seconds
     */
    void setswitchOffTimeoutSettingValueChanged(int switchOffTime);
}
