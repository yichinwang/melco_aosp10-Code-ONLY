/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.timercontroller;

/**
 * Represents simple timer which triggers one time when it's expires.
 */
public interface IOneTimeTimer {
    /**
     * Start timer.
     */
    void start();

    /**
     * Stop timer, it will never be triggered.
     */
    void cancel();
}
