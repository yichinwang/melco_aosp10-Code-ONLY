/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.radiooffdelay.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRadioOffDelayListener;

/** Interface for external subscription for Radio Off Delay */
public interface IRadioOffDelaySubscription {
    /**
     * Performs subscription of a listener to Radio Off Delay value updates
     *
     * @param listener Radio Off Delay listener
     */
    void subscribeRadioOffDelay(IRadioOffDelayListener listener);

    /**
     * Cancels subscriptions of a listener to Radio Off Delay value updates
     *
     * @param listener Radio Off Delay listener
     */
    void unsubscribeRadioOffDelay(IRadioOffDelayListener listener);

    /**
     * returns current Radio Off Delay value
     *
     * @return value of Radio Off Delay (0-65534 seconds)
     */
    int getRadioOffDelay();
}
