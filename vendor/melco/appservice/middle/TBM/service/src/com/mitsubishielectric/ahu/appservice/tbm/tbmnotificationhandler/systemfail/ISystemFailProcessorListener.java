/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;

/**
 * This inteface is intended to be used when fail status is changed
 */
public interface ISystemFailProcessorListener {
    /**
     * This method is called when fail status is changed.
     * @param eFailStatus type of a fail status
     */
    void onSystemFailChanged(EFailStatus eFailStatus);
}
