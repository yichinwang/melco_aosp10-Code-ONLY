/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */


package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail;


import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;

/**
 * This interface is intended to be used when WiFi fail status is changed
 */
public interface IWiFiFailProcessorListener {

    /**
     * This method invoked when WiFi fail status changed
     */
    void onWiFiFailChanged(EFailStatus status);
}
