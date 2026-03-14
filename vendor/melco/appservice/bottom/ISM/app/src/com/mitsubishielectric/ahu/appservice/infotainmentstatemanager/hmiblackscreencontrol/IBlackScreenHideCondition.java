/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

/** Interface for conditions that lead to black screen hiding */
public interface IBlackScreenHideCondition {

    /**
     * method to identify whether current condition disables black screen activation, which was
     * caused by one of the following parameters
     *
     * @param userOff - true if UserOff status is active, false otherwise
     * @param screenOff - true if ScreenOff status is active, false otherwise
     * @param abnormal - true if Abnormal Display temperature status is active, false otherwise
     * @return true if condition to hide black screen is reached
     */
    boolean isBlackScreenDisabled(boolean userOff, boolean screenOff, boolean abnormal);
}
