/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;

/**
 * This interface is intended to be used for receiving notification on WiFi fail status from V-Cpu
 */
public interface IWiFiFailProcessor {

    /**
     * This method invoked when WiFi fail status changes
     */
    void onWiFiFail(EFailStatus status);
}
