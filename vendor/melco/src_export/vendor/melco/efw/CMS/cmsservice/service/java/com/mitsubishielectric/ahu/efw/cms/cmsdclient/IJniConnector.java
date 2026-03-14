/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import android.support.annotation.NonNull;
import java.util.List;

/** High-level interface for calls to native JNI library. */
public interface IJniConnector {

    /**
     * Converts {@link CmsSocketMessage} to raw data and writes it to socket.
     *
     * @param message - {@link CmsSocketMessage} to write
     */
    void writeMessage(@NonNull CmsSocketMessage message);

    /**
     * Reads raw data from socket and converts it to {@link CmsSocketMessage}.
     *
     * @return {@link CmsSocketMessage} which was read from socket
     */
    @NonNull
    List<CmsSocketMessage> readMessageList();
}
