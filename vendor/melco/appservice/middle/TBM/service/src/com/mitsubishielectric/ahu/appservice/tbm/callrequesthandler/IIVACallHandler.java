/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

/**
 * This interface provides the functions to handle IVA Call Action request messages.
 */
public interface IIVACallHandler {
    /**
     * Trigger an IVA.
     * @return true if callRequest was sent successfully, otherwise return false
     */
    boolean makeIVACall();

    /**
     * Inform TBM to start dialing the IVA call. As a side-effect, this will
     * disconnect BT and Projection Devices.
     * It is up to the app to verify User intention to continue with the disconnect.
     * The makeIVACall must be called prior to this API.
     * @return true if callRequest was sent successfully, otherwise return false
     */
    boolean startIVACall();

    /**
     * Cancels an IVA call (any state).
     * After the call is ended, BT and projection will be re-enabled after receiving
     * callState idle from TBM.
     * @return true if callRequest was sent successfully, otherwise return false
     */
    boolean cancelIVACall();

    /**
     * Terminates an IVA call after the call is ended.
     * Terminate indicates to the TBM that there will not be a recall. Terminate closes all
     * call sessions when the customer enters declines to start another assist call.
     * BT and projection will be re-enabled after receiving callState idle from TBM.
     * @return true if callRequest was sent successfully, otherwise return false
     */
    boolean terminateIVACall();
}
