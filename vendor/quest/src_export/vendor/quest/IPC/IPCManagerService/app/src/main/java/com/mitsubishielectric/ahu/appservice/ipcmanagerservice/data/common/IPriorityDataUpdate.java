package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicInfoMessage;

public interface IPriorityDataUpdate {

    /**
     * @brief Method to notify blocked state.
     * @param command TelematicInfoMessage object that needs to be sent to VCPU
     * @param immidiate Boolean value to check if data should be sent immediately
     */
    void notifyBlockedState(TelematicInfoMessage command, boolean immidiate);

    /**
     * @brief Method to notify blocked state.
     * @param isVehicleCherokkee boolean value to check if vehicle is cherokee
     */
    void notifyUnBlockedState(boolean isVehicleCherokkee);

    /**
     * @brief Method to notify E/A call state.
     */
    void notifyEaCallState();

    /**
     * @brief Method to notify non E/A call state.
     */
    void notifyNonEaCallState();
}
