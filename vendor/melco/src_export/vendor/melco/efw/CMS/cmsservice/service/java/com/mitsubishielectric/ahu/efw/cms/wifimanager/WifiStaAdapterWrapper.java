/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.AdapterState.convertAospConstantToAdapterState;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.WIFI_STA_ADAPTER_WRAPPER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiStaAdapterWrapperEnum.DO_SWITCH;

import android.net.wifi.WifiManager;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.AdapterState;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.ISwitchPerformer;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.Objects;

public class WifiStaAdapterWrapper implements ISwitchPerformer {

    private static final LogdogCMS mLogdog = new LogdogCMSImpl(WIFI_STA_ADAPTER_WRAPPER);
    private final WifiManager mWifiManager;

    public WifiStaAdapterWrapper(@NonNull WifiManager manager) {
        Objects.requireNonNull(manager);
        mWifiManager = manager;
    }

    @Override
    public boolean doSwitch(boolean action) {
        mLogdog.m(DO_SWITCH, action);
        boolean result = mWifiManager.setWifiEnabled(action);
        mLogdog.i(DO_SWITCH, result);
        return result;
    }

    @Override
    public AdapterState getState() {
        return convertAospConstantToAdapterState(mWifiManager.getWifiState());
    }
}
