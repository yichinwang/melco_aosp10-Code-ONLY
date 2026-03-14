/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.timer;

/** Defines timer interface. */
public interface ITimer {
    /** Start timer. */
    void start();

    /** Reset timer. */
    void reset();

    /** Stop timer. */
    void stop();
}
