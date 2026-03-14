/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.usb;

import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeDatabase;
import com.mitsubishielectric.ahu.appservice.ota.rb.testmode.OtaWifiRBUpdateTestModeLog;
import com.mitsubishielectric.ahu.appservice.ota.common.usb.IUSBEventListener;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;

public class USBReceiverProxy implements IUSBEventListener {

    public USBReceiverProxy(EngModeDatabase engModeDatabase) {
        OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "USBReceiverProxy constructor - " +
                OtaWifiRBUpdateTestModeLog.TESTMODE_IS_DISABLED);
    }

    @Override
    public void onUSBAttach(String pathToUsb) {
        OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "USBReceiverProxy.onUSBAttach - " +
                OtaWifiRBUpdateTestModeLog.TESTMODE_IS_DISABLED);
    }

    @Override
    public void onUSBDetach() {
        OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "USBReceiverProxy.onUSBDetach - " +
                OtaWifiRBUpdateTestModeLog.TESTMODE_IS_DISABLED);
    }
}
