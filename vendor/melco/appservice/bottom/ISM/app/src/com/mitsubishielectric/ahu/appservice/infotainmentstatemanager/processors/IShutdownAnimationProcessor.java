/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

/** Process internal shutdown animation notification. */
public interface IShutdownAnimationProcessor {
    /** Method to be called when receive cancel shutdown animation request. */
    void onShutdownAnimationCancel();

    /** Method to be called when receive show shutdown animation request. */
    void onShutdownAnimationRequest();
}
