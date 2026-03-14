/**
 * @file       IVsmServiceManager.java
 * @brief      IVsmServiceManager is the interface implementation of VsmServiceManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Susmita Nayak
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import android.content.Context;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceListener;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;

import java.util.List;

/**
 * @brief IVsmServiceManager is the interface implementation of VsmServiceManager.
 */
public interface IVsmServiceManager {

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
     * @brief Get status for requested property
     * @param kind : setting type
     * @return int : setting value
     */
    int getStatus(int kind);

    /**
     * @brief To subscribe VsmServiceListener
     * @param vsmServiceListener : IVsmServiceListener type
     */
    void subscribeServiceListner(IVsmServiceListener vsmServiceListener);

    /**
     * @brief To unsubscribe VsmServiceListener
     * @param vsmServiceListener : IVsmServiceListener type
     */
    void unsubscribeServiceListner(IVsmServiceListener vsmServiceListener);


    /**
     * @brief  This interface subscribes the listener of IVsmServiceListener.
     * @param  propertyKind : Instance of propertyKind.
     * @param  vsmServiceListener : Instance of IVsmServiceListener.
     */
    void subscribeVsmServiceListener(int propertyKind, IVsmServiceListener vsmServiceListener);

    /**
     * @brief  This interface unsubscribes the listener of IVsmServiceListener.
     * @param  propertyKind : Instance of propertyKind.
     * @param  vsmServiceListener : Instance of IVsmServiceListener.
     */
    void unsubscribeVsmServiceListener(int propertyKind, IVsmServiceListener vsmServiceListener);

    /**
     * @brief Method to call to get the Telematics setting request.
     * @return TelematicSettingReq : Telematic setting request.
     */
    TelematicSettingReq getTelemtaicSettingReq();

    /**
     * @brief Method to get Setting list based the kind.
     * @return List<SettingsListItem> : list of setting related to kind </SettingsListItem>.
     */
    List<SettingsListItem> getSettingList(int propertyKind) throws RemoteException;

    /**
     * @brief Method to get the Epb availability for the current vahicle.
     * @return True or false on availability.
     */
    boolean getEpbAvailability();

    /**
     * @breif Method to update Ebp mode status.
     * @param status status value.
     */
    void setMaintenanceMode(int status);

    /**
     * @breif Method to collect the screen size.
     * @return Screen size.
     */
    int screenSize();

    /**
     * @brief  This method is to get camera tab availability status value.
     * @return  boolean : availability of camera tab.
     */
    boolean getCameraTabAvailabilityStatus();

    /**
      * @brief This Interface to get keysense pin number
      * @return String : keysense pin number
      */
    int getKeySensePinNumber();

    /**
      * @brief This Interface to check keysense pin is set or not
      * @return int : status of keysense
      */
    int getKeySenseStatus();

    /**
     * @brief This Interface to start timer
     */
    void startTimer();

    /**
     * @brief This Interface to start timer
     */
    int comparePiN(int inputPiN);

    /**
     * @brief This Interface to check timer running status
     * @return int : status of timer running
     */
    int getTimerRunningStatus();
}
