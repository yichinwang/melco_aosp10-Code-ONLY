/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.callbackmanager;

import android.hardware.usb.UsbDevice;
import android.net.wifi.WifiConfiguration;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.service.CmsComponent;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbPortChangeCallback;

/** Interface for ConnectionManager's CallbackManager component */
public interface ICallbackManager extends CmsComponent {

    /**
     * Register {@link IConnectionManagementServiceListener} for notifying it about system events
     * and devices states.
     *
     * @param listener of {@link IConnectionManagementService}
     */
    void registerListener(@NonNull IConnectionManagementServiceListener listener);

    /**
     * Unregister {@link IConnectionManagementServiceListener} from listening
     * ConnectionManagementService.
     *
     * @param listener of {@link IConnectionManagementService} which already was registered before.
     */
    void unregisterListener(@NonNull IConnectionManagementServiceListener listener);

    /**
     * Register {@link IUsbPortChangeCallback} for notifying it about changes on Usb Ports.
     *
     * @param callback of {@link IUsbPortChangeCallback}
     * @return boolean results of method work.
     */
    boolean registerUsbPortChangeCallback(@Nullable IUsbPortChangeCallback callback);

    /**
     * Unregister {@link IUsbPortChangeCallback} from listening ConnectionManagementService.
     *
     * @param callback of {@link IUsbPortChangeCallback}
     * @return boolean results of method work.
     */
    boolean unregisterUsbPortChangeCallback(@Nullable IUsbPortChangeCallback callback);

    void onUsbDeviceAttach(
            int devId, @Nullable UsbDevice device, boolean isRoleSwitchOrReset, int portNum);

    void onUsbDeviceDetach(
            int devId, @Nullable UsbDevice device, boolean isRoleSwitchOrReset, int portNum);

    void changedDeviceStatus(int deviceId, int reason, @Nullable DeviceInformation device);

    void notifyWifiApInfo(@NonNull WifiConfiguration base, int wifiApStateEnabled);

    void notifyWifiApClientConnected(@NonNull String mac, @NonNull String txMac);

    void notifyWifiApClientDisconnected(@NonNull String mac, @NonNull String txMac, int reason);

    void onUsbPortUsageChange(@NonNull String usbID, int usage);

    void onUsbPortPowerLoadChange(@NonNull String usbID, float usage);
}
