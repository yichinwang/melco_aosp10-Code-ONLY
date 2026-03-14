/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;

/**
 * This interface is intended to communicate with ISM for provide changes in ECallErrorStatus
 */
public interface IIsmErrorCallNotification {

    /**
     * Use this method to provide new ECallError status
     */
    void eCallErrorStatusChanged(EECallErrorStatus eCallErrorStatus);
}
