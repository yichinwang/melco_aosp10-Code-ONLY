package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common;

public interface IClusterStatus {

    /**
     * @brief Method to notify blocked state.
     * @param type integer to denote the priority type
     */
    void notifyBlockedState(int type);

    /**
     * @brief Method to notify unblocked state.
     * @param type integer to denote the priority type
     */
    void notifyUnBlockedState(int type);

    /**
     * @brief Method to notify E/A Call state.
     */
    void notifyEaCallState();

    /**
     * @brief Method to notify non E/A call state.
     */
    void notifyNonEaCallState(int type);
}
