/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest;

/**
 * This interface provide CallRequest message sending mechanism to VPCU
 */
public interface ICallRequestSender {

    /**
     * This method using for converts incoming arguments to CPU command
     * and send it to VCPU
     */
    void sendCallRequest(ECallRequest callRequest, ECallAction callAction);
}
