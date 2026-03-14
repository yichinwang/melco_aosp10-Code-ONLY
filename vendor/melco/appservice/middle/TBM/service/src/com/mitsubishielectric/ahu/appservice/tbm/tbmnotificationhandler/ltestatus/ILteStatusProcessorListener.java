/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus;

import com.mitsubishielectric.ahu.appservice.tbm.ELTEStatus;

/**
 * This interface is intended to be used when lte state is changed
 */
public interface ILteStatusProcessorListener {

    /**
     * This method invoked when lte state changed
     */
    void onLteStatusChanged(ELTEStatus lteStatus);
}
