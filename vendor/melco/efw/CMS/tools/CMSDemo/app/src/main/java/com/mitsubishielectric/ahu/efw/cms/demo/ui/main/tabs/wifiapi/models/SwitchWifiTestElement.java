package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.wifiapi.models;

import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;

public class SwitchWifiTestElement {
    private WirelessModeInfo.WirelessMode mMode;
    private boolean mEnable;

    public SwitchWifiTestElement(WirelessModeInfo.WirelessMode mode, boolean enable){
        mMode = mode;
        mEnable = enable;
    }

    public WirelessModeInfo.WirelessMode getMode() {
        return mMode;
    }

    public boolean isEnable() {
        return mEnable;
    }
}
