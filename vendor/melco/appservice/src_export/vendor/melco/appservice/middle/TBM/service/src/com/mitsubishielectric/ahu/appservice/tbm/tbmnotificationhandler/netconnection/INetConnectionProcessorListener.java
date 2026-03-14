/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.netconnection;

import com.mitsubishielectric.ahu.appservice.tbm.ENetConnectionStatus;

/**
 * This inteface is intended to be used when NetConnection state is changed
 */
public interface INetConnectionProcessorListener {
    /**
     * This method is called when NetConnection status is changed.
     * @param eNetConnectionStatus type of a NetConnection
     */
    void onNetConnectionChanged(ENetConnectionStatus eNetConnectionStatus);
}
