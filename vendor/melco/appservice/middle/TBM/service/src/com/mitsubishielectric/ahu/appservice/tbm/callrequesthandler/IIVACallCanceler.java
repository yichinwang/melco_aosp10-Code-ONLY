/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

/**
 * This interface provides the function to handle CANCEL IVA Call Action request.
 */
public interface IIVACallCanceler {
    /**
     * Cancels an IVA call (any state).
     * After the call is ended, BT and projection will be re-enabled after receiving
     * callState idle from TBM.
     * @return true if callRequest was sent successfully, otherwise return false
     */
    boolean cancelIVACall();
}
