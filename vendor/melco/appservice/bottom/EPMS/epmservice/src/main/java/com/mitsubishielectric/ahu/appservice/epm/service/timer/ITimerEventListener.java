/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.timer;

/** Defines interface for notification about timer events. */
public interface ITimerEventListener {
    /** Notify timeout event */
    void onTimeout();
}
