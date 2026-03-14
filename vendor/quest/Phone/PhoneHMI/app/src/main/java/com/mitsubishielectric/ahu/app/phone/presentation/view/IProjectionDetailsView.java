/**
 * @file      IProjectionDetailsView.java
 * @brief     Interface between Projection related views and its presenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

/**
 * @brief Interface used for the communication from Projection details Presenter and its Fragments.
 */
public interface IProjectionDetailsView {

    /**
     * @brief Function used to notify the USB device inserted information.
     * @param deviceData :  Hold the inserted USB device's information.
     */
    void onUsbDeviceAttached(DeviceData deviceData);

    /**
     * @brief Function used to notify the USB device removed information.
     * @param deviceData :  Hold the inserted USB device's information.
     */
    void onUsbDeviceDetached(DeviceData deviceData);

    /**
     * @brief Method used to clos carlife activity.
     */
    default void closeCarLifeActivity() {
        //Default
    }

    /**
     * @brief Method used to reconnect CarLife.
     */
    default void reconnectCarLife() {
        //Default
    }

    /**
     * @brief Method used to notify carlife projection status.
     */
    default void carLifeOnFinishStatus() {
        //Default
    }

    /**
     * @brief Method used to notify service connected status.
     */
    default void notifyServiceConnected() {
        //Default
    }
}
