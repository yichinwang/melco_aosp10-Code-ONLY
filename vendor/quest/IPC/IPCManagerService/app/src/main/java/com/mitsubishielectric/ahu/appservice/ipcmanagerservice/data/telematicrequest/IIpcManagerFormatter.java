package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;


public interface IIpcManagerFormatter {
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
     * @brief  This interface subscribes the listener of IIpcFormatDataChangeNotify.
     * @param  listener : Instance of IIpcFormatDataChangeNotify.
     */
    void subscribeIpcFormatterListener(IIpcFormatDataChangeNotify listener);

    /**
     * @brief  This interface unsubscribe the listener of IIpcFormatDataChangeNotify.
     * @param  listener : Instance of IIpcFormatDataChangeNotify.
     */
    void unsubscribeIpcFormatterListener(IIpcFormatDataChangeNotify listener);

    /**
     * @brief This interface uses to set status as byte request
     * @param  signalType : Represents the signal name/feature name (Eg.: Time&Date).
     * @param  telematicsSettingRequest : Instance of TelematicSettingRequest.
     */
    void setTelematicSettingStatusByteRequest(int signalType, TelematicSettingRequest telematicsSettingRequest);

    /**
     * @brief Method to call to get the Telematics setting request.
     * @return TelematicSettingReq : Telematic setting request.
     */
    TelematicSettingReq getTelemticSettingReq();

    /**
     * @brief This interface uses to set status of setting
     * @param  telematicsSettingRequest : Instance of TelematicSettingRequest.
     */
    void setTelematicSettingStatusRequest(TelematicSettingRequest telematicsSettingRequest);

    /**
     * @brief Interface to subscribe for VehiclePwrManager notification.
     */
    void subscribeVehiclePwrListener();

    /**
     * @brief This method subscribe to the listeners of VehicleCpuComService.
     */
    void subscribeCpuComListener();

    /**
     * @brief Notify status for requested property
     * @param kind : setting type
     * @param settingValue : setting value
     * @param requestResult : Request result .
     */
    void notifyStatus(int kind, int settingValue, int requestResult);

    /**
     * @brief  This interface notifies all values.
     * @param  type : Telematic Request Type.
     * @param  data : Telematic data.
     * @param requestResult : Request result .
     */
    void notifyAllStatus(int type,  byte[] data, int requestResult);

    /**
     * @brief This interface notifies last reqResult.
     * @param requestResult :Request result .
     */
    void setLastReqResult(int requestResult);

}
