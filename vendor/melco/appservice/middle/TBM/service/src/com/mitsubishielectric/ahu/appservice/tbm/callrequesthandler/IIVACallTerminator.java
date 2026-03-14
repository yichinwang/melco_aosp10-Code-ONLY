/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

/**
 * This interface provides the function to handle TERMINATE IVA Call Action request.
 */
public interface IIVACallTerminator {
    /**
     * Terminates an IVA call after the call is ended.
     * Terminate indicates to the TBM that there will not be a recall. Terminate closes all
     * call sessions when the customer enters declines to start another assist call.
     * BT and projection will be re-enabled after receiving callState idle from TBM.
     * @return true if callRequest was sent successfully, otherwise return false
     */
    boolean terminateIVACall();
}
