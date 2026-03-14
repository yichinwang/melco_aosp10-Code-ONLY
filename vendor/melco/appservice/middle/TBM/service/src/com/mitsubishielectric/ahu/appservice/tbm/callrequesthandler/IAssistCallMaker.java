/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

public interface IAssistCallMaker {
    /**
     * Trigger an Assist Call.
     * The number of call centers is hard coded in the Assist app.
     * @param callRequest {link ECallRequest}
     * @return true/false whether A-Call is enabled or not
     */
    boolean makeAssistCall(ECallRequest callRequest);
}
