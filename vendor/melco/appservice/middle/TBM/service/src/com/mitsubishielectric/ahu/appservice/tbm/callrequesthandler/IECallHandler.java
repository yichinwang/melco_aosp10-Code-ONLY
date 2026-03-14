/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

public interface IECallHandler {
    /**
     * Trigger an E-Call or SOS call
     * @return false if feature is disabled
     */
    boolean makeECall();

    /**
     * Send E-Call cancel request to TBM service
     * @return false if E-Call feature is disabled
     * or if E-Call is not in pre-dialing state, true otherwise
     */
    boolean cancelECall();

    /**
     * Send E-Call termination request to TBM service
     * @return false if E-Call feature is disabled
     */
    boolean terminateECall();
}
