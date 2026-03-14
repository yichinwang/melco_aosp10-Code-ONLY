/**
 * @file       IAlexaScreenCallback.java
 * @brief      Interfaces for DVM callbacks.
 * @copyright  COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Neethu Anand.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils;

public interface IAlexaScreenCallback {

    /**
     * This api is called when display status changed
     * @param status : status
     */
    void onDisplayCardStatusChanged(boolean status);
}
