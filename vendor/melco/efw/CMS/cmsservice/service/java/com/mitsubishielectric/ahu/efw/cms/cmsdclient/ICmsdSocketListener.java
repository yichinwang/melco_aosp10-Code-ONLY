/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import android.support.annotation.NonNull;

/** Interface for listeners of cmsd socket messages. */
public interface ICmsdSocketListener {

    /**
     * Handles socket message from cmsd.
     *
     * @param receivedMessage - socket message retrieved from cmsd
     */
    void handleMessage(@NonNull CmsSocketMessage receivedMessage);
}
