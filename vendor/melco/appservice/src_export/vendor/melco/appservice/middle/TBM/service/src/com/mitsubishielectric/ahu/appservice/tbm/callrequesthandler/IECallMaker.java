/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

/**
 * This interface provides the function to handle Make E-Call request
 */
public interface IECallMaker {
    /**
     * Trigger an Emergency Call.
     * @return true/false whether E-Call is enabled or not
     */
    boolean makeECall();
}
