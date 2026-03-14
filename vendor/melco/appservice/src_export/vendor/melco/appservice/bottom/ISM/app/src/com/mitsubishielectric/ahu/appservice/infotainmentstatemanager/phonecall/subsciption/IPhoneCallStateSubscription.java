/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.subsciption;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IPhoneCallStateListener;

public interface IPhoneCallStateSubscription {

    /* Returns current phone call state */
    EPhoneCallState getPhoneCallState();

    /* Adds a subscriber and notifies it about current state */
    void subscribePhoneCallState(IPhoneCallStateListener listener);

    /* Adds a subscriber without notifying it about current state */
    void subscribePhoneCallStateWoNotification(IPhoneCallStateListener listener);

    /* Removes subscriber */
    void unsubscribePhoneCallState(IPhoneCallStateListener listener);
}
