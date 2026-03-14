/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.amm;

/** IStreamStatusProvider is an interface that checks if the stream has started. */
public interface IStreamStatusProvider {
    /**
     * Check is stream started
     *
     * @return true if started, false if not
     */
    boolean isStarted();
}
