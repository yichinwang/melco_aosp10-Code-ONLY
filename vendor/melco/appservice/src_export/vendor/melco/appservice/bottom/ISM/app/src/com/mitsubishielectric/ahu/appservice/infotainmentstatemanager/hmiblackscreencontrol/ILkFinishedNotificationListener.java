/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

/** Interface is used to receive notification when HandOffResponsibility is received */
public interface ILkFinishedNotificationListener {

    /** method to be called when HandOffResponsibility is received */
    void onLkFinished();
}
