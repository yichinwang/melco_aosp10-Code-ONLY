/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * This interface describe method that can be use
 * to get CallRequest command
 */
public interface ICallCommandFactory {

    /**
     * This method converts incoming {@param callType} and {@param callAction}
     * to VCPU command
     */
    CpuCommand createCallRequestCommand(ECallRequest callRequest, ECallAction callAction);
}
