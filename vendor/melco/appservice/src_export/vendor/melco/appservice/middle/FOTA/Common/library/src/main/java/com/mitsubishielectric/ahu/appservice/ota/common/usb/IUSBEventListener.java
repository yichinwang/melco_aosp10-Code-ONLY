/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.usb;

public interface IUSBEventListener {

     void onUSBAttach(String pathToUsb);

     void onUSBDetach();
}
