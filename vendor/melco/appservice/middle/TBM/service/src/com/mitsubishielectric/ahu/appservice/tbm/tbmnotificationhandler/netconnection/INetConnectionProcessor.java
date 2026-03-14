/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.netconnection;

import com.mitsubishielectric.ahu.appservice.tbm.ENetConnectionStatus;

/**
 * This interface is intended to be used for receiving notification on NetConnection state from
 * V-Cpu
 */
public interface INetConnectionProcessor {
    /**
     * This method is called when NetConnection status is changed.
     * @param eNetConnectionStatus type of a DataTx
     */
    void onNetConnection(ENetConnectionStatus eNetConnectionStatus);
}
