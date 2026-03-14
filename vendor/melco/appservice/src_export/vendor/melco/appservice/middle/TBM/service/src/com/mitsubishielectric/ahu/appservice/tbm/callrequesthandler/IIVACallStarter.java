/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

/**
 * This interface provides the function to handle START IVA Call Action request.
 */
public interface IIVACallStarter {
    /**
     * Inform TBM to start dialing the IVA call. As a side-effect, this will disconnect
     * BT and Projection Devices.
     * It is up to the app to verify User intention to continue with the disconnect.
     * The makeIVACall must be called prior to this API.
     * @return true if callRequest was sent successfully, otherwise return false
     */
    boolean startIVACall();
}
