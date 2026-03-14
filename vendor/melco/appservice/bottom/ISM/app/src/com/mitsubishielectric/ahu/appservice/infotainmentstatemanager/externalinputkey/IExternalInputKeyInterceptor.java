/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey;

/** Interface which provides the ability to turn on/turn off key event interception */
public interface IExternalInputKeyInterceptor {
    /** turn on key interception */
    void keyInterceptionOn();

    /** turn off key interception */
    void keyInterceptionOff();
}
