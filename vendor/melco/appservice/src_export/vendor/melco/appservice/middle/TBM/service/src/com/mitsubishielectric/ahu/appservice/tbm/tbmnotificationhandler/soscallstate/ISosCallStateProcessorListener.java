/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate;

import com.mitsubishielectric.ahu.appservice.tbm.SOSCallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallType;

/**
 * This interface is for internal subscription on SosCall updates
 */
public interface ISosCallStateProcessorListener {

    /**
     * This method is called when sos call type get changed.
     *
     * @param type - SOS call type
     * @param status - SOS call status
     */
    void onSosCallStateChanged(SOSCallType type, SOSCallStatus status);
}
