/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager.alexasecurity;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ALLOWED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ENABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.IGNORE_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.AlexaListenerEnum.ON_CAPABILITY_CHANGED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.AlexaListenerEnum.ON_DEVICE_LIST_CHANGED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.AlexaListenerEnum.SETUP_WIFI_AP_IF_NEEDED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.AlexaListenerEnum.TURN_OFF_WIFI_AP_IF_NEEDED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.ALEXA_LISTENER;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason.DEVICE_REMOVED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;

import android.os.Handler;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.LocalCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.CapabilityChangedEvent;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.IInternalEventListener;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceEvent;
import java.util.Objects;

public class AlexaListener implements IInternalEventListener {

    private static final LogdogCMS mLog = new LogdogCMSImpl(ALEXA_LISTENER);
    private final AlexaController mAlexaController;
    private final WifiManagerImpl mCmsWifiManager;
    private final Handler mHandler;

    public AlexaListener(
            @NonNull AlexaController alexaController,
            @NonNull WifiManagerImpl wifiManager,
            @NonNull Handler handler) {
        mAlexaController = Objects.requireNonNull(alexaController);
        mCmsWifiManager = Objects.requireNonNull(wifiManager);
        mHandler = Objects.requireNonNull(handler);
    }

    @Override
    public void onCapabilityChanged(@NonNull CapabilityChangedEvent event) {
        mLog.m(ON_CAPABILITY_CHANGED, event);
        Objects.requireNonNull(event);
        if (event.isAdded()) {
            setupWifiApIfNeeded(event);
        } else {
            turnOffWifiApIfNeeded();
        }
    }

    @Override
    public void onDeviceListChanged(@NonNull DeviceEvent deviceEvent) {
        mLog.m(ON_DEVICE_LIST_CHANGED, deviceEvent);
        Objects.requireNonNull(deviceEvent);
        if (deviceEvent.getReason() == DEVICE_REMOVED) {
            turnOffWifiApIfNeeded();
        }
    }

    private void setupWifiApIfNeeded(@NonNull CapabilityChangedEvent event) {
        mLog.m(SETUP_WIFI_AP_IF_NEEDED, event);
        Objects.requireNonNull(event);
        LocalCmsCallback cb =
                result -> mLog.i(SETUP_WIFI_AP_IF_NEEDED, "Alexa CB was notified: " + result);

        if (event.getKey().equals(DeviceCapability.CAP_WIFI_CARPLAY)
                || event.getKey().equals(DeviceCapability.CAP_WIFI_ANDROIDAUTO)) {
            if (mAlexaController.isWiredProjectionModeInactive()) {
                WirelessModeConfig conf = new WirelessModeConfig(ALLOWED_VALUE, ENABLED_VALUE);
                mHandler.post(() -> mCmsWifiManager.updateApState(conf, cb));
            } else {
                cb.onFinish(WirelessSwitcherEvent.REJECT_AP_ON_DURING_WIRED_PROJECTION);
            }
        } else {
            cb.onFinish(WirelessSwitcherEvent.REJECT_AP_ON_DUE_TO_NO_WIRELESS_CAPABILITY);
        }
    }

    private void turnOffWifiApIfNeeded() {
        mLog.m(TURN_OFF_WIFI_AP_IF_NEEDED);
        LocalCmsCallback cb =
                result -> mLog.i(TURN_OFF_WIFI_AP_IF_NEEDED, "Alexa CB was notified: " + result);

        if (!mAlexaController.isDeviceWithWirelessCpAaCapExist()) {
            WirelessModeConfig conf = new WirelessModeConfig(IGNORE_VALUE, DISABLED_VALUE);
            mHandler.post(() -> mCmsWifiManager.updateApState(conf, cb));
        }
    }
}
