/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist;

/**
 * This interface is intended to be used when wifi devices list changed
 */
public interface IWiFiDeviceListChangeListener {

    /**
     * This method is called when wifi devices list changed.
     * @param deviceList new wifi devices list
     */
    void onDeviceListChanged(String[] deviceList);
}
