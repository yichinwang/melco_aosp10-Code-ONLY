/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

/**
 * This interface provides the function to handle MAKE IVA Call Action request.
 */
public interface IIVACallMaker {
    /**
     * Trigger an IVA Call.
     * @return true if callRequest was sent successfully, otherwise return false
     */
    boolean makeIVACall();
}
