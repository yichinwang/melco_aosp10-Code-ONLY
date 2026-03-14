/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import android.support.annotation.NonNull;

/** Interface provides methods for socket listening operations. */
public interface ICmsSocket {

    /** Launches cmsd responses reading routine. */
    void launch();

    /**
     * Adds passed listener to list of subscribers. Subscribing means that listener will handle all
     * appropriate messages, until {@link ICmsSocket#unsubscribe(ICmsdListener)} was not called.
     *
     * @param msgType - type of messages to subscribe for
     * @param listener - socket message listener
     */
    void subscribe(@NonNull CmsMsgType msgType, @NonNull ICmsdSocketListener listener);

    /**
     * Removes subscriber from subscribers list, if its external listener is equal to passed
     * listener.
     *
     * @param extListener - external listener to remove
     */
    void unsubscribe(@NonNull ICmsdListener extListener);

    /**
     * Adds passed listener to list of command response listeners and sends command to cmsd
     * according to passed {@link CmsMsgType}. Request means that after appropriate message
     * receiving listener will be notified about it and removed from listeners list.
     *
     * @param msgType - command request to cmsd; type of messages to listen for
     * @param listener - command response listener
     */
    void requestPerformCmd(@NonNull CmsMsgType msgType, @NonNull ICmsdSocketListener listener);

    /**
     * Adds passed listener to list of command response listeners and sends command to cmsd
     * according to passed {@link CmsMsgType}. Request means that after appropriate message
     * receiving listener will be notified about it and removed from listeners list.
     *
     * @param msgType - command request to cmsd; type of messages to listen for
     * @param data - command data
     * @param listener - command response listener
     */
    void requestPerformCmd(
            @NonNull CmsMsgType msgType,
            @NonNull byte[] data,
            @NonNull ICmsdSocketListener listener);
}
