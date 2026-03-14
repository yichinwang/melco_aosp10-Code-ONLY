/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;

/**
 * This interface is intended to be used for receiving notification on SOS fail status from V-Cpu
 */
public interface ISosFailProcessor {
    /**
     * This method is called when SOS fail status is changed
     * @param failStatus - EFailStatus
     */
    void onSosFail(EFailStatus failStatus);
}
