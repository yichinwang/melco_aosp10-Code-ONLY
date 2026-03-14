/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.soscallstate;

import com.mitsubishielectric.ahu.appservice.tbm.ISosCallStateChange;

public interface ISosCallStateSubscription {

    boolean subscribe(ISosCallStateChange listener);

    boolean unsubscribe(ISosCallStateChange listener);
}
