/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;

/**
 * This interface is intended to be used for receiving notification on fail state from V-Cpu
 */
public interface ISystemFailProcessor {
    /**
     * This method is called when fail status is changed.
     * @param eFailStatus type of a fail status
     */
    void onSystemFail(EFailStatus eFailStatus);
}
