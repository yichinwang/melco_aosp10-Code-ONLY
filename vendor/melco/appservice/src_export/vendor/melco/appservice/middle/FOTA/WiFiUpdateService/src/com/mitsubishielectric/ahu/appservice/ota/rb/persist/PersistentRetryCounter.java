/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.persist;

import android.content.Context;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;

public class PersistentRetryCounter extends PersistentStore {
    private static final String PREFERENCES_FILE_NAME = "com.mitsubishielectric.ahu.appservice.ota.rb.RETRY_COUNTER";

    public PersistentRetryCounter(@NonNull Context context) {
        super(context, PREFERENCES_FILE_NAME, Context.MODE_PRIVATE);
    }
}
