/**
 * @file       ISystemSettingManager.java
 * @brief      ISystemSettingManager is the interface implementation of SystemSettingManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;

/**
 * @brief ISystemSettingManager is the interface implementation of SystemSettingManager.
 */
public interface ISystemSettingManager {

    /**
     * @brief Method to set application context.
     */

    void setContext(Context context);

    /**
     * @brief To unsubscribe SystemSettingServiceListener
     * @param systemSettingServiceListener : ISystemSettingServiceListener type
     */
    void unsubscribeListener(ISystemSettingServiceListener systemSettingServiceListener);

    /**
     * @brief Set status for requested property
     * @param kind : setting type
     * @param propertyValue : setting value
     */
    void setStatus(int kind, int propertyValue);

    /**
     * @brief Get status for requested property
     * @param kind : setting type
     * @return int : setting value
     */
    int getStatus(int kind);

    /**
     * @brief Method to call when service connection is successfully connected to CPUComeService.
     */
    void onCpuComServiceBinderReceived();

    /**
     * @brief Notify status for requested property
     * @param kind : setting type
     * @param settingValue : setting value
     */
    void notifyStatus(int kind, int settingValue);

    /**
     * @brief This method should be called when VehicleConfigService binder is received.
     */
    void onVehicleConfigServiceBinderReceived();

    /**
     * @brief To subscribe SystemSettingServiceListener
     * @param systemSettingServiceListener : ISystemSettingServiceListener type
     */
    void subscribeListener(ISystemSettingServiceListener systemSettingServiceListener);

    /**
     * @brief Method to call when service connection is successfully connected to DDService.
     */
    void onDdServiceBinderReceived();

    /**
     * @brief  This interface subscribes the listener of ISystemSettingServiceListener.
     * @param  propertyKind : Instance of propertyKind.
     * @param  listener : Instance of ISystemSettingServiceListener.
     */
    void subscribeSystemSettingsListener(int propertyKind, ISystemSettingServiceListener
            listener);

    /**
     * @brief  This interface unsubscribes the listener of ISystemSettingServiceListener.
     * @param  propertyKind : Instance of propertyKind.
     * @param  listener : Instance of ISystemSettingServiceListener.
     */
    void unsubscribeSystemSettingsListener(int propertyKind, ISystemSettingServiceListener
            listener);

    /**
     * @brief  This interface to get the status that initial date and time is set.
     * @return  boolean : Instance of propertyKind.
     */
    boolean getInitialDateAndTimeSetStatus();

    /**
     * @breif Method to collect the screen size.
     * @return Screen size.
     */
    int getScreenSize();

    /**
     * @brief Interface to save current HU time.
     */
    void saveCurrentTime();

    /**
     * @brief Interface to save rtc diff time.
     */
    void rtcDiffTimeCalculation();

    /**
     * @brief Interface to handle second party app popup.
     */
    void handleSecondAppPopup(int result);

    /**
     * @param kind : setting type
     * @return byte[] : byte[] setting value
     * @brief Get status for requested property
     */
    byte[] getStatusInByteArray(int kind);

}
