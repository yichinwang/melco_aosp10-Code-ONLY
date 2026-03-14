/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

public interface IAssistCallTerminator {
    /**
     * Terminates an Assist call after the call is ended.
     * Terminate indicates to the TBM that there will not be a recall. Terminate closes all
     * call sessions when the customer enters declines to start another assist call.
     * BT and projection will be re-enabled after receiving callState idle from TBM.
     * @param callRequest {link ECallRequest}
     * @return true/false whether A-Call is enabled or not
     */
    boolean terminateAssistCall(ECallRequest callRequest);
}
