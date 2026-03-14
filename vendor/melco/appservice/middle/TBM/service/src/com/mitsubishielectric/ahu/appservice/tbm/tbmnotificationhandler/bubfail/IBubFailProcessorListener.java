/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail;

import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;

/**
 * This interface is intended to be used when Bub fail status is changed
 */
public interface IBubFailProcessorListener {

    /**
     * This method invoked when Bub fail status changed
     */
    void onBubFailChange(EBUBFailStatus status);
}
