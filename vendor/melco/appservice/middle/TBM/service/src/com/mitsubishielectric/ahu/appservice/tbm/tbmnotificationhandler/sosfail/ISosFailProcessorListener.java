/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;

/**
 * This inteface is intended to be used when SOS fail status is changed
 */
public interface ISosFailProcessorListener {
    /**
     * This method is called when SOS fail status is changed
     * @param failStatus - EFailStatus
     */
    void onSosFailChanged(EFailStatus failStatus);
}
