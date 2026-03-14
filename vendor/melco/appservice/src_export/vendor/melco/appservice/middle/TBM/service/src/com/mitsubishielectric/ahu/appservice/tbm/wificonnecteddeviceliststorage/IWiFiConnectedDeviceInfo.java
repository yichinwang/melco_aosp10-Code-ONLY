/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wificonnecteddeviceliststorage;

import com.mitsubishielectric.ahu.appservice.tbm.IFcaDeviceListChange;

/**
 * This interface is intended to give information about current wifi devices list
 * and subscription for change this list.
 */
public interface IWiFiConnectedDeviceInfo {

    /**
     * @return current wifi device list
     */
    String[] getWifiConnectedDeviceList();

    /**
     *
     * @param listener - remote callback
     * @return true if subscription success
     */
    boolean subscribe(IFcaDeviceListChange listener);

    /**
     *
     * @param listener - remote callback
     * @return true if unsubscription success
     */
    boolean unsubscribe(IFcaDeviceListChange listener);
}
