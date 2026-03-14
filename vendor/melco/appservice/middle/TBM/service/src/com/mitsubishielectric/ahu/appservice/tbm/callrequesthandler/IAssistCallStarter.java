/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

public interface IAssistCallStarter {
    /**
     * Inform TBM to start dialing the Assist call. As a side-effect, this will disconnect
     * BT and Projection Devices.
     * It is up to the app to verify User intention to continue with the disconnect.
     * The makeAssistCall must be called prior to this API.
     * @param callRequest {link ECallRequest}
     * @return true/false whether A-Call is enabled or not
     */
    boolean startAssistCall(ECallRequest callRequest);
}
