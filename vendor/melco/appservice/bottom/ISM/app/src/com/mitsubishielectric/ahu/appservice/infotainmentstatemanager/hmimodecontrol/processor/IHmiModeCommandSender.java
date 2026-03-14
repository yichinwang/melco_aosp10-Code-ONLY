/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor;

/** Interface for sending HMI mode commands to V-CPU */
public interface IHmiModeCommandSender {
    /**
     * method to be called to send ShutdownAnimation command
     *
     * @param status - true: Show, false: Hide
     */
    void sendShutdownAnimationCommand(boolean status);

    /**
     * method to be called to send BlackScreen command
     *
     * @param status - true: BlackScreen is On, false: BlackScreen is Off
     */
    void sendBlackScreenCommand(boolean status);

    /** method to be called to send SplashScreen command with Splash status = On */
    void sendSplashScreenCommand();
}
