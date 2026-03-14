/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import android.support.annotation.NonNull;
import java.util.Map;

/** Interface for listener of cmsd uEvent notifications. */
public interface ICmsdListener {

    /**
     * Handles uEvent from cmsd.
     *
     * @param receivedEvent - descriptive map of received uEvent
     */
    void handleUEvent(@NonNull Map<String, String> receivedEvent);
}
