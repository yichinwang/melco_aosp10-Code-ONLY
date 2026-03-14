/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import android.support.annotation.NonNull;

public class WifiConfig {
    private static final String WIFI_CONFIG_KEY = "WIFI_config_popup";
    private static final String WIFI_CONFIG_POPUP_DISPLAYED_KEY = "WIFI_config_popup_displayed";
    private static final String DO_NOT_SHOW_AGAIN_KEY = "update_state_do_not_show_again";
    private static final boolean DEFAULT_CONFIG_POPUP_VALUE = true;
    private static final boolean DEFAULT_CONFIG_POPUP_DISPLAYED_VALUE = true;

    private PersistentStore mPersistentStore;

    public WifiConfig(@NonNull PersistentStore persistentStore) {
        mPersistentStore = persistentStore;
    }

    public void setConfigPopup(boolean disabled) {
        mPersistentStore.writeBoolean(WIFI_CONFIG_KEY, disabled);
    }

    public boolean isConfigPopupDisabled() {
        return mPersistentStore.readBoolean(WIFI_CONFIG_KEY, DEFAULT_CONFIG_POPUP_VALUE);
    }

    public void setDoNotShowAgain(boolean isEnabled) {
        // This flag will be true if user choice "DO NOT SHOW AGAIN" on WiFi configuration popup
        mPersistentStore.writeBoolean(DO_NOT_SHOW_AGAIN_KEY, isEnabled);
    }

    public boolean isDoNotShowAgainEnabled() {
        // This flag will be true if user choice "DO NOT SHOW AGAIN" on WiFi configuration popup
        return mPersistentStore.readBoolean(DO_NOT_SHOW_AGAIN_KEY, false);
    }
 }
