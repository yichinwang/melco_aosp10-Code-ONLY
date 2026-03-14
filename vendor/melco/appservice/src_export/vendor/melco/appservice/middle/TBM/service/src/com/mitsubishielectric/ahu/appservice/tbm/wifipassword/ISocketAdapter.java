/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifipassword;

/**
 * This represents an interface to socket wrapper.
 */
public interface ISocketAdapter {
    /**
     * Read bytes from socket if there is any.
     * @return bytes array.
     */
    byte[] readBytes();

    /**
     * Write bytes to socket.
     * @param message - bytes to write.
     */
    void writeBytes(byte[] message);

    /**
     * Connect to socket.
     * @return true if connect was successful, false otherwise.
     */
    boolean connect();

    /**
     * Disconnect from socket.
     */
    void disconnect();
}
