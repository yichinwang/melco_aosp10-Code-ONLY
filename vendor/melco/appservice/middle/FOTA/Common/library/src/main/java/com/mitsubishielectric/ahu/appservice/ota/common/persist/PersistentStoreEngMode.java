/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import android.content.Context;
import android.support.annotation.NonNull;

public class PersistentStoreEngMode extends PersistentStore {
    private static final String ENG_MODE_PREFERENCES_NAME = "com.mitsubishielectric.ahu.appservice.ota.rb.ENG_MODE_UPDATE_PREFS";

    public PersistentStoreEngMode(@NonNull Context context) {
        super(context, ENG_MODE_PREFERENCES_NAME, Context.MODE_PRIVATE);
    }
}
