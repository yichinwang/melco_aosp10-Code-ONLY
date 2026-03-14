/**
 * @file       IIpcManager.java
 * @brief      IIpcManager is the interface implementation of IpcManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;

/**
 * @brief IIpcManager is the interface implementation of IIpcManager.
 */
public interface IIpcManager {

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
     * @brief To subscribe IipcMangerServiceListener
     * @param ipcMangerServiceListener : IipcMangerServiceListener type
     */
    void subscribeServiceListener(IipcMangerServiceListener ipcMangerServiceListener);

    /**
     * @brief To unsubscribe IipcMangerServiceListener
     * @param ipcMangerServiceListener : IipcMangerServiceListener type
     */
    void unsubscribeServiceListener(IipcMangerServiceListener ipcMangerServiceListener);

    /**
     * @brief  This interface subscribes the listener of IipcMangerServiceListener.
     * @param  propertyKind : Instance of propertyKind.
     * @param  ipcMangerServiceListener : Instance of IipcMangerServiceListener.
     */
    void subscribeIpcServiceListener(int propertyKind, IipcMangerServiceListener ipcMangerServiceListener);

    /**
     * @brief  This interface unsubscribes the listener of IipcMangerServiceListener.
     * @param  propertyKind : Instance of propertyKind.
     * @param  ipcMangerServiceListener : Instance of IipcMangerServiceListener.
     */
    void unsubscribeIpcServiceListener(int propertyKind, IipcMangerServiceListener ipcMangerServiceListener);

    /**
     * @brief This interface uses to set status of setting
     * @param  telematicsSettingRequest : Instance of TelematicSettingRequest.
     */
    void setTelematicSettingStatusRequest(TelematicSettingRequest telematicsSettingRequest);

    /**
     * @brief This interface uses to set status as byte request
     * @param  signalType : Represents the signal name/feature name (Eg.: Time&Date).
     * @param  telematicsSettingRequest : Instance of TelematicSettingRequest.
     */
    void setTelematicSettingStatusByteRequest(int signalType, TelematicSettingRequest telematicsSettingRequest);
}
