/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.callstate;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

/**
 * ICurrentCallInfo provides last (current) call status and call type
 */
public interface ICurrentCallInfo {
    /**
     * getCallStatus
     * @return current (last) call status {@link ECallStatus}
     */
    ECallStatus getCallStatus();

    /**
     * getCallType
     * @return current (last) call type {@link ECallType}
     */
    ECallType getCallType();
}
