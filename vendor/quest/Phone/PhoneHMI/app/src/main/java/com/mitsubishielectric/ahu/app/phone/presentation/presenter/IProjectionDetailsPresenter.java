/**
 * @file      IProjectionDetailsPresenter.java
 * @brief     Interface class to update Projection settings details to the model.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.presentation.view.IProjectionDetailsView;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

import java.util.List;

/**
 * @brief This is presenter interface class used to update Projection Settings details
 *        to the model.
 */
public interface IProjectionDetailsPresenter {

    /**
     * @brief Function used to add listener of CallbackManager.
     */
    void addListener();

    /**
     * @brief Function used to remove listener of CallbackManager.
     */
    void removeListener();

    /**
     * @brief The function is to add the view.
     * @param projectionDetailsView : View class reference
     */
    void addView(IProjectionDetailsView projectionDetailsView);

    /**
     * @brief The function is to remove the view.
     * @param projectionDetailsView : View class object to be removed
     */
    void removeView(IProjectionDetailsView projectionDetailsView);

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
     * @brief Invoked when Call transfer popup yes is pressed
     * @param deviceId : ConnectionManager Id
     * @param profileType : Profile type.
     */
    void onCallTransferPopupWaitPressed(int deviceId, int profileType);

    /**
     * @brief Method to start projection with ConnectionManager Id
     * @param deviceId : ConnectionManager Id
     * @param profile : Profile type.
     */
    void startProjectionWithId(int deviceId, int profile);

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
     * @brief Invoked when switch projection popup is clicked
     * @param deviceId : DeviceId of device
     * @param profileType : Profile type of device
     * @param clickType : Yes, No, Close(X), Outside touch
     */
    void onSwitchProjectionPopupClick(int deviceId, int profileType, int clickType);

    /**
     * @brief Method used to check if carlife projection active or not.
     * @return boolean : Status
     */
    boolean isCarlifeProjectionActive();

    /**
     * @brief Method used to clos carlife activity.
     */
    void closeCarLifeActivity();

    /**
     * @brief Method used to check if wireless CP active or not and CP have 2.4 ghz support only.
     * @return boolean : Status for the same.
     */
    boolean isWirelessCpWifeModeSupportedDeviceActive();

    /**
     * @brief Disconnects current active projection
     */
    void stopActiveProjection();

    /**
     * @brief Method to get device id
     * @return String : Device id of the device
     */
    String getActiveProjectionDeviceId();

    /**
     * @brief Method used to set cl screen show status.
     * @param showStatus : true if CL selection screen showing otherwise false.
     */
    void setClScreenShowStatus(boolean showStatus);

    /**
     * @brief Method used to get CL screen show status.
     * @return boolean : true if CL screen showing otherwise false.
     */
    boolean getClScreenShowStatus();

    /**
     * @brief Method used to notify carlife projection status.
     */
    void carLifeOnFinishStatus();

    /**
     * @brief Process DVM Shortcut/AppDrawer click event notified from DMM
     * @param context : Context of Application
     * @param launchAction : Action performed when broadcast was sent
     * @param deviceData : Instance of DeviceData
     */
    void processAppDrawerClickEvent(Context context, String launchAction, DeviceData deviceData);

    /**
     * @brief Method used to set if last active screen is Projection screen
     * @param isActive : true,if last active is projection screen
     */
    void setLastActiveProjectionScreen(Boolean isActive);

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
