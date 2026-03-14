/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus;

import com.mitsubishielectric.ahu.appservice.tbm.ELTEStatus;

/**
 * This interface is intended to be used for receiving notification on lte state from V-Cpu
 */
public interface ILteStatusProcessor {

    /**
     * This method invoked when lte state changes
     */
    void onLteStatus(ELTEStatus lteStatus);
}
