/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager.alexasecurity;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.AlexaControllerEnum.IS_AP_ALLOWED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.AlexaControllerEnum.IS_DEVICE_WITH_WIRELESS_CP_AA_CAP_EXIST;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.AlexaControllerEnum.IS_WIRED_PROJECTION_MODE_INACTIVE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.ALEXA_CONTROLLER;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.Objects;
import java.util.Set;

public class AlexaController {

    private static final LogdogCMS mLog = new LogdogCMSImpl(ALEXA_CONTROLLER);
    private final IDeviceInfoManager mDevInfoManager;

    public AlexaController(@NonNull IDeviceInfoManager diManager) {
        mDevInfoManager = Objects.requireNonNull(diManager);
    }

    public boolean isWiredProjectionModeInactive() {
        mLog.m(IS_WIRED_PROJECTION_MODE_INACTIVE);
        boolean result =
                mDevInfoManager.getDevices().stream()
                        .noneMatch(
                                di -> {
                                    Set<String> caps = di.getActiveCapabilities();
                                    return caps.contains(DeviceCapability.CAP_CARPLAY)
                                            || caps.contains(DeviceCapability.CAP_ANDROIDAUTO);
                                });
        mLog.i(IS_WIRED_PROJECTION_MODE_INACTIVE, Boolean.toString(result));
        return result;
    }

    public boolean isDeviceWithWirelessCpAaCapExist() {
        mLog.m(IS_DEVICE_WITH_WIRELESS_CP_AA_CAP_EXIST);
        boolean result =
                mDevInfoManager.getDevices().stream()
                        .anyMatch(
                                di -> {
                                    Set<String> caps = di.getCapabilities();
                                    return caps.contains(DeviceCapability.CAP_WIFI_CARPLAY)
                                            || caps.contains(DeviceCapability.CAP_WIFI_ANDROIDAUTO);
                                });
        mLog.i(IS_DEVICE_WITH_WIRELESS_CP_AA_CAP_EXIST, Boolean.toString(result));
        return result;
    }

    public boolean isApAllowed() {
        mLog.m(IS_AP_ALLOWED);
        boolean result = isDeviceWithWirelessCpAaCapExist() && isWiredProjectionModeInactive();
        mLog.i(IS_AP_ALLOWED, Boolean.toString(result));
        return result;
    }
}
