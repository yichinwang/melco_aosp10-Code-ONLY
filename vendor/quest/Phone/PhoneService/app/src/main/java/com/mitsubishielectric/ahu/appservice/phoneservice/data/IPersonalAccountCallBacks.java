/**
 * @file        IPersonalAccountCallBacks.java
 * @brief       This interface will notify phone service when profile is changed.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A V
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

/**
 * @brief  This interface will notify phone service when profile is changed.
 */
public interface IPersonalAccountCallBacks {

    /**
     * @brief Method used to notify when user switches profile.
     */
    void notifyPersonalAccountChanged();
}
