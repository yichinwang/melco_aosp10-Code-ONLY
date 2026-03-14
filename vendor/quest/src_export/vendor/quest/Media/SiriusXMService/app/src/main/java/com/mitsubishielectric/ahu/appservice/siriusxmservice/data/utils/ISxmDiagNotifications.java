/**
 * @file      ISxmDiagNotifications.java
 * @brief     This is the interface class which contains all the notifications which is
 *            passed to Diag.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

/**
 * @brief Implementation for ISxmEngModeNotifications interface.
 *        Interfaces class for the notifications to Diag.
 */
public interface ISxmDiagNotifications {

    /**
     * @brief This method is called to notify the indication code - pellet[3].
     * @param indicationCode : Returns int pellet[3].
     */
    void onNotifyIndicationCode(int indicationCode);

    /**
     * @brief This method is called to notify the 50 byte pellet.
     * @param pellet : Returns 50 byte pellet array.
     */
    void onNotifyPellet(int[] pellet);
}
