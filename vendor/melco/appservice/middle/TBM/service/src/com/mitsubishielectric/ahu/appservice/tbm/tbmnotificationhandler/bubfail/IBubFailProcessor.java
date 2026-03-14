/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail;

import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;

/**
 * This interface is intended to be used for receiving notification on Bub fail status from V-Cpu
 */
public interface IBubFailProcessor {

    /**
     * This method invoked when Bub fail status changes
     */
    void onBubFail(EBUBFailStatus status);
}
