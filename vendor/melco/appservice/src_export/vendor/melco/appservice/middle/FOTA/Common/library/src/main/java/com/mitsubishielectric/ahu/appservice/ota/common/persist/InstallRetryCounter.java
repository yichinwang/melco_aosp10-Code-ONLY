/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.persist;

public class InstallRetryCounter extends PersistentCounter {
    public static final int INSTALL_RETRY_INITIAL_VALUE = 0;
    public static final int INSTALL_RETRY_MAX_VALUE = 1;
    private static final String INSTALL_RETRY_KEY = "install_retries_count";

    public InstallRetryCounter(PersistentStore persistentStore) {
        super(persistentStore, INSTALL_RETRY_KEY, INSTALL_RETRY_INITIAL_VALUE);
    }
}
