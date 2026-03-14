/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

/**
 * Interface for checking if A-Call is enabled
 */
public interface IACallEnableControl {

    /**
     * Check if A-Call is enabled
     * @return true/false whether A-Call is enabled or not
     */
    boolean isACallEnabled();
}
