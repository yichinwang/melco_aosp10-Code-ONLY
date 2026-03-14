/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

/**
 * This interface provides the function to handle Terminate E-Call request
 */
public interface IECallTerminator {
    /**
     * Terminates an Emergency call after the call is ended.
     * @return true/false whether E-Call is enabled or not
     */
    boolean terminateECall();
}
