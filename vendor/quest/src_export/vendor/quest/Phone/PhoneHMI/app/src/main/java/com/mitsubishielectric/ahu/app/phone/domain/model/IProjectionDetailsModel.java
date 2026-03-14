/**
 * @file      IProjectionDetailsModel.java
 * @brief     Interface model class to update projection setting details.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

import java.util.List;

/**
 * @brief This is a model interface class used to handle the Projection setting details.
 */
public interface IProjectionDetailsModel {

    /**
     * @brief Method used to set projection status change listener object.
     * @param listener : Model interface reference to update projection data status changes from
     *                  model to presenter.
     */
    void setStatusChangeListener(IProjectionStatusChange listener);

    /**
     * @brief Function used to add listener of CallbackManager.
     */
    void addListener();

    /**
     * @brief Function used to remove listener of CallbackManager.
     */
    void removeListener();

    /**
     * @brief Function used to start the projection request to service.
     * @param deviceData : Contains the device details of projection requested device.
     * @param projectionProfileType : Contains the projection profile type
     */
    void startProjection(DeviceData deviceData, int projectionProfileType);

    /**
     * @brief Function used to notify the service to stop the active projection for the device.
     * @param deviceData : Contains the device details of projection declined device.
     * @param projectionProfileType : Contains the projection profile type
     */
    void stopProjection(DeviceData deviceData, int projectionProfileType);

    /**
     * @brief Function used to get the supporting projection profiles.
     * @param deviceData : Contains the selected device details.
     * @return List&lt;Integer&gt; : Returns the List of supporting projection profiles.
     */
    @NonNull
    List<Integer> getSupportingProjection(@Nullable DeviceData deviceData);

    /**
     * @brief Request projection with connection manager id
     * @param connectionManagerId : Connection manager id
     * @param profile : Profile of projection
     */
    void startProjectionWithId(int connectionManagerId, int profile);

    /**
     * @brief Method to show projection.
     * @param mirrorPhone : screen in projection.
     */
    void showProjection(int mirrorPhone);

    /**
     * @brief Method used to get active projection profile
     * @return int : Active projection profile.
     */
    int getActiveProjectionProfile();

    /**
     * @brief Disconnects current active projection
     */
    void stopActiveProjection();

    /**
     * @brief Method used to check if wireless CP active or not and CP have 2.4 ghz support only.
     * @return boolean : Status for the same.
     */
    boolean isWirelessCpWifeModeSupportedDeviceActive();

    /**
     * @brief Method to get device id
     * @return String : Device id of the device
     */
    String getActiveProjectionDeviceId();

    /**
     * @brief This interface is used for handling the projection data status change events.
     */
    interface IProjectionStatusChange {

        /**
         * @brief Function used to notify the USB device inserted information.
         * @param deviceData : Hold the inserted USB device's information.
         */
        void onUsbDeviceAttached(@NonNull DeviceData deviceData);

        /**
         * @brief Function used to notify the USB device removed information.
         * @param deviceData : Hold the inserted USB device's information.
         */
        void onUsbDeviceDetached(@NonNull DeviceData deviceData);
    }

    /**
     * @brief Invoked when Call transfer popup yes is pressed
     * @param deviceId : ConnectionManager Id
     * @param profileType : Profile type.
     */
    void onCallTransferPopupWaitPressed(int deviceId, int profileType);

    /**
     * @brief Invoked when switch projection popup is clicked
     * @param deviceId : DeviceId of device
     * @param profileType : Profile type of device
     * @param clickType : Yes, No, Close(X), Outside touch
     */
    void onSwitchProjectionPopupClick(int deviceId, int profileType, int clickType);

    /**
     * @brief Method used to set if last active screen is Projection screen
     * @param isActive : true, if last active is projection screen
     */
    void setLastActiveProjectionScreen(boolean isActive);

    /**
     * @brief Method used to get last active projection screen status
     * @return boolean : true,if last active is projection screen
     */
    boolean getLastActiveProjectionScreen();

    /**
     * @brief Method used to check AA auto connection
     * @param deviceData : Instance of DeviceData
     * @return boolean : true if AA auto connection
     */
    boolean isAaAutoConnection(DeviceData deviceData);

    /**
     * @brief Method used to check CP auto connection
     * @param deviceData : Instance of DeviceData
     * @return boolean : true if CP auto connection
     */
    boolean isCpAutoConnection(DeviceData deviceData);

}
