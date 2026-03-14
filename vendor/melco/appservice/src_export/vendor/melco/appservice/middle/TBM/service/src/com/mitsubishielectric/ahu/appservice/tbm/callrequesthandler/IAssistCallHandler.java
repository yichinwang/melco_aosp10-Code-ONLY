/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

public interface IAssistCallHandler {
    /**
     * Trigger an Assist Call.
     * The number of call centers is hard coded in the Assist app.
     * @param callType {link ECallType}
     * @return false if feature is disabled
     */
    boolean makeAssistCall(ECallType callType);

    /**
     * Inform TBM to start dialing the Assist call. As a side-effect, this will
     * disconnect BT and Projection Devices.
     * It is up to the app to verify User intention to continue with the disconnect.
     * The makeAssistCall must be called prior to this API.
     * @return false if feature is disabled
     */
    boolean startAssistCall();

    /**
     * Cancels an assist call (any state).
     * After the call is ended, BT and projection will be re-enabled after receiving
     * callState idle from TBM.
     * @return false if feature is disabled, true otherwise
     */
    boolean cancelAssistCall();

    /**
     * Terminates an Assist call after the call is ended.
     * Terminate indicates to the TBM that there will not be a recall. Terminate closes all
     * call sessions when the customer enters declines to start another assist call.
     * BT and projection will be re-enabled after receiving callState idle from TBM.
     * @return false if feature is disabled, true otherwise
     */
    boolean terminateAssistCall();
}
