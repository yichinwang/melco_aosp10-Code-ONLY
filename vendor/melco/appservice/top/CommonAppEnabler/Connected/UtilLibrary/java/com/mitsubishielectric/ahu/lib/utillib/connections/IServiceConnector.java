/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.connections;

/** Interface to handle ServiceConnection which should provide valid Binder
 * and valid state of Connection.
 */
public interface IServiceConnector {

    /** API to start connection to the Service. */
    public void connectToService();

    /** API to check Connection validity. */
    public boolean isConnectionValid();

    /** API to dispose Connection. */
    public void disconnectFromService();
}
