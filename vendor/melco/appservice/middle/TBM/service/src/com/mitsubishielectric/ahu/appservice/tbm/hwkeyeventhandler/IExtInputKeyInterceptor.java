/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.hwkeyeventhandler;

/**
 * IECallStateInputKeyInterceptor interface with which the control of interception of
 * keystrokes is performed
 */
interface IExtInputKeyInterceptor {

    /**
     * keyInterceptionOn.
     *
     * Turn on interception
     */
    void keyInterceptionOn();

    /**
     * keyInterceptionOn.
     *
     * Turn off interception
     */
    void keyInterceptionOff();
}
