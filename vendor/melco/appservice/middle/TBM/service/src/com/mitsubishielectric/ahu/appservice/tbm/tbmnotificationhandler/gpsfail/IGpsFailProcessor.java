/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;

/**
 * This interface is intended to be used for receiving notification on Gps fail status from V-Cpu
 */
public interface IGpsFailProcessor {

    /**
     * This method invoked when Gps fail status changes
     */
    void onGpsFail(EFailStatus status);
}
