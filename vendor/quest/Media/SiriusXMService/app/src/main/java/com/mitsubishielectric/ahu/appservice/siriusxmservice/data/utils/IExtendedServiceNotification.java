/**
 * @file      IExtendedServiceNotifications.java
 * @brief     This is the interface which contains all the notifications which is
 *            passing by extended service manager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Rahul H
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

/**
 * @brief Interfaces for the extended service notifications to Siriusxm service.
 */
public interface IExtendedServiceNotification {

    /**
     * @brief This method will notify when the extended service connected.
     * @param extSrvManager : passing the instance of ExtSrvManager.
     */
    void onExtendedServiceConnected(ExtSrvManager extSrvManager);

    /**
     * @brief This method will notify when the extended service disconnected.
     */
    void onExtendedServiceDisConnected();
}
