/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.iva;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

/**
 * This interface is intended to be used for receiving IVA status updates from V-CPU
 */
public interface IIvaStatusProcessor {
    void onIvaStatusChanged(ECallType callType);
}
