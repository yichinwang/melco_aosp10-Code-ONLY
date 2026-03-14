/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist;

/**
 * This interface is intended to be used for receiving notification on wifi devices list changes
 * from V-CPU
 */
public interface IWiFiDeviceListProcessor {

    /**
     * This method is called when wifi devices list is changed.
     * @param deviceList new wifi devices list
     */
    void onDeviceListNotification(String[] deviceList);
}
