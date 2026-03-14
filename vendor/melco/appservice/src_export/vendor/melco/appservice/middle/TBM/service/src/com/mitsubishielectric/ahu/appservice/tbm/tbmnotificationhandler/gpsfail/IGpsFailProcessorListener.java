/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;

/**
 * This interface is intended to be used when Gps fail status is changed
 */
public interface IGpsFailProcessorListener {

    /**
     * This method invoked when Gps fail status changed
     */
    void onGpsFailChanged(EFailStatus status);

}
