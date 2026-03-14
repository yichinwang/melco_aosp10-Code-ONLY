/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

public interface IAssistCallCanceller {
    /**
     * Cancels an assist call (any state).
     * After the call is ended, BT and projection will be re-enabled after receiving
     * callState idle from TBM.
     * @param callRequest {link ECallRequest}
     * @return true/false whether A-Call is enabled or not
     */
    boolean cancelAssistCall(ECallRequest callRequest);
}
