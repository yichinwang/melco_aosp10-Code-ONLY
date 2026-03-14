/**
 * @file       IVsmFormatter.java
 * @brief      IVsmFormatter is the interface implementation of VsmFormatter.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhilash
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import android.content.Context;

/**
 * @brief IVsmFormatter is the interface implementation of VsmFormatter.
 */
public interface IVsmFormatter {

    /**
     * @brief Method to set application context.
     */
    void setContext(Context context);


    /**
     * @brief Set status for requested property
     * @param kind : setting type
     * @param propertyValue : setting value
     */
    void setStatus(int kind, int propertyValue);

    /**
     * @brief Notify status for requested property
     * @param kind : setting type
     * @param settingValue : setting value
     */
    void notifyStatus(int kind, int settingValue);

    /**
     * @brief Method to return working mode status
     */
    int getWorkingModeStatus();

    /**
     * @brief Method to call to get the Telematics setting request.
     * @return TelematicSettingReq : Telematic setting request.
     */
    TelematicSettingReq getTelematicSettingReq();

    /**
     * @brief Method to call to get the actual Telematics setting request.
     * @return TelematicSettingReq : Telematic setting request.
     */
    TelematicSettingReq getActualTelematicSettingReq();

    /**
     * @brief  This interface subscribes the listener of IVsmFormatDataChangeNotify.
     * @param  listener : Instance of IVsmFormatDataChangeNotify.
     */
    void subscribeEtFormatListener(IVsmFormatDataChangeNotify listener);

    /**
     * @brief  This interface unsubscribes the listener of IVsmFormatDataChangeNotify.
     * @param  listener : Instance of IVsmFormatDataChangeNotify.
     */
    void unsubscribeEtFormatListener(IVsmFormatDataChangeNotify listener);

    /**
     * @brief  This interface is used to update setting list.
     * @param  kind : setting kind.
     * @param  value : setting kind value.
     */
    void updateSettingDetails(int kind, int value);

    /**
     * @brief Interface to subscribe for VehiclePwrManager notification.
     */
    void subscribeVehiclePwrListener();

    /**
     * @brief Interface to subscribe for the notification related to PopupControlManager.
     */
    void subscribePopupControlListener();

    /**
     * @brief This method subscribe to the listeners of VehicleCpuComService.
     */
    void subscribeCpuComListener();

    /**
     * @brief This method subscribe to the listeners of VehicleCfgManager.
     */
    void subscribeVehicleCfgListener();

    /**
     * @brief Interface to subscribe for Dd manager notification.
     */
    void subscribeDdListener();

    /**
     * @brief Method to update the MaintenanceMode status.
     * @param status new status value.
     */
    void setMaintenanceMode(int status);

    /**
     * @brief This Interface to start timer
     */
    void keySenseStartTimer();

    /**
     * @brief This Interface to check timer running status
     * @return int : status of timer running
     */
    int getTimerRunningStatus();

    int comparePiN(int pin);

    /**
     * @brief This method used to get byte array of telematic request.
     * @param  telematicSettingReq : telematic data.
     * @return byte[] : byte array of telematic data.
     */
    byte [] getByteArrayForTelematicRequestForDT25(TelematicSettingReq telematicSettingReq);
}
