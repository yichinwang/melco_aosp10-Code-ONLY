/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import android.support.annotation.NonNull;

/** Interface for JNI native methods wrapper. */
public interface IJniCallWrapper {

    /**
     * Native method. Writes raw byte array to socket.
     *
     * @param rawMsg - raw data to write
     */
    void writeRawMessage(@NonNull byte[] rawMsg);

    /**
     * Native method. Reads raw data from socket and returns it to Java layer.
     *
     * @return raw byte array which was read from socket
     */
    @NonNull
    byte[] readRawMessage();
}
