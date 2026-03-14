/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.persist;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;

public class PowerLossResumeCounter extends PersistentCounter {
    // Initial value is 1 as first normal installation attempt
    // should be counted by default. All other counter increments
    // will be done after the power loss.
    public static final int INSTALL_RETRY_INITIAL_VALUE = 1;
    public static final int POWER_LOSS_RESUME_MAX_VALUE = 3;
    private static final String INSTALL_RETRY_KEY = "power_loss_resume_counter";

    public PowerLossResumeCounter(PersistentStore persistentStore) {
        super(persistentStore, INSTALL_RETRY_KEY, INSTALL_RETRY_INITIAL_VALUE);
    }
}
