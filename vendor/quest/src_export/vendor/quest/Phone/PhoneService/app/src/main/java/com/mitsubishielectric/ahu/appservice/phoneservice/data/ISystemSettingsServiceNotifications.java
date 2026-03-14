/**
 * @file      ISystemSettingsServiceNotifications.java
 * @brief     This is the interface which contains all the notifications which is
 *            passing by System settings service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Aysha C N
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

/**
 * @brief Interfaces for the SystemSettings service notifications to Phone service.
 */
public interface ISystemSettingsServiceNotifications {

    /**
     * @brief This interface used to notify on system settings change.
     */
    void notifySystemSettingsStateChanged();

    /**
     * @brief This method is used to notify the missed call notification status.
     * @param value : represents the status of missed call notification
     */
    void notifyMissedCallsMessageStatus(boolean value);

    /**
     * @brief This method is used to notify the phone popup display in cluster status.
     * @param status : represents the status of phone popup display in cluster
     */
    void notifyPhonePopupDisplayInCluster(boolean status);
}
