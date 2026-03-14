/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.service;

import android.content.Intent;
import android.support.annotation.NonNull;

/**
 * Interface of local system intents receiver. Interface is used to avoid registering a lot of
 * broadcast receivers by ConnectionManager.
 */
public interface EventListener {

    /** Handles system event. */
    void onEvent(@NonNull Intent i);
}
