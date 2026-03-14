/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;

/**
 * This interface is intended to encapsulate external client notification on ECall and ACall changes
 */
public interface IIsmCallNotification {
    /**
     * This method should be called when ACall state is changed
     * @param aCallState ACall state, EACallStatus
     */
    void aCallStateChanged(EACallStatus aCallState);

    /**
     * This method should be called when ECall state is changed
     * @param eCallState ECall state, EECallStatus
     */
    void eCallStateChanged(EECallStatus eCallState);
}
