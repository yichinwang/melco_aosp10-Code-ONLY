/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdownanimation;

/** Internal listener for processing notification about shutdown animation requests */
public interface IShutdownAnimationEventListener {

    /** Method to be called when received request for cancel shutdown animation. */
    void onShutdownAnimationCancel();

    /** Method to be called when received request for show shutdown animation. */
    void onShutdownAnimationRequest();
}
