/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import android.hardware.usb.UsbDevice;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.service.CmsComponent;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest;
import java.util.List;
import java.util.Map;

/** Interface of USB operations in ConnectionManager. It's a local service */
public interface IUsbManager extends CmsComponent {

    /** Returns list of USB descriptors from AOSP's UsbManager */
    @NonNull
    List<UsbDevice> getDeviceList();

    /** Returns the last role switched front port device. */
    @Nullable
    UsbDescriptor getLastFrontPortDevice();

    /** Returns UsbDevice structure by internal ConnectionManager's id */
    @Nullable
    UsbDevice getUsbDeviceById(int devId);

    /** Returns true if device passed by id is in USB role switching state */
    boolean isRoleSwitch(int deviceId);

    /** Resets information about role switching state for requested device by id */
    void unsetSwitchModeFlag(int deviceId);

    /** Setups information about role switching state for requested device by id */
    void setSwitchModeFlag(int deviceId);

    /**
     * Notifies UsbManager component that USB has been switched to peripheral and configured. This
     * is information that device is physically attached but not available via AOSP's UsbManager
     */
    void setConfigured(int deviceId);

    /** Returns actual configured device id */
    int getConfigured();

    /**
     * Handles connected of NCM bridge USB device: - sets information from sysfs into information
     * for the real device. - updates local record about usb device - manages firewall
     *
     * @return true if device is NCM bridge and can be correctly handled
     */
    boolean handleNcmAttach(@NonNull UsbDevice usbDevice);

    /**
     * Handles disconnect of NCM bridge USB device: - sets information from sysfs into information
     * for the real device. - updates local record about usb device - manages firewall
     *
     * @return true if device is NCM bridge and can be correctly handled
     */
    boolean handleNcmDetach(@NonNull UsbDevice usbDevice);

    /**
     * Updates information about connected USB device: - sets information from sysfs into
     * information about device. - updates local record about usb device.
     *
     * @return updated UsbDescriptor
     */
    @NonNull
    UsbDescriptor handleUsbAttach(int deviceId, @NonNull UsbDevice usbDevice);

    @NonNull
    List<InternalMHDescriptor> getMediaHubInternalDescriptors();

    /**
     * Returns media hub type
     *
     * @return MediaHubType
     */
    @NonNull
    MediaHubType getMediaHubType();

    /** Returns list of MediaHub descriptors regarding carline proxy settings. */
    @NonNull
    List<MediaHubDescriptor> getMediaHubDescriptors();

    /**
     * Sets GroupMode for a group of ports
     *
     * @param group - group of MediaHub ports
     * @param groupMode - group mode of MediaHub ports
     */
    void setMediaHubGroupMode(int group, int groupMode);

    /**
     * @param group - group of MediaHub ports
     * @return group mode of MediaHub ports
     */
    int getMediaHubGroupMode(int group);

    /**
     * Resets usb group if group mode is RESET_WHEN_PROJ_FINISHED and there are connected devices in
     * this usb group
     */
    void resetUsbGroup(int deviceId);

    /**
     * Returns media hub information
     *
     * @return group mode of MediaHub ports
     */
    @NonNull
    MediaHubInfoResult getMediaHubInformation();

    /** Returns name of net interface associated with NCM device. */
    @NonNull
    String getNcmInterface();

    /** Returns true if connection status can be checked. */
    boolean checkSuspendConnection();

    /** Start polling connection state of "android0" device */
    boolean startDisconnectPolling();

    /** Stop polling connection state of "android0" device */
    boolean stopDisconnectPolling();

    /**
     * Requests switching of USB port to {@link UsbModeRequest.UsbMode}
     *
     * @param request {@link UsbModeRequest} Switch Usb port request
     * @param callback {@link IUsbModeCallback} is used to pass result of asynchronous operation
     */
    void requestUsbMode(@NonNull UsbModeRequest request, @Nullable IUsbModeCallback callback);

    /** Starts listener for devfs events regarding /dev/usb419x device */
    boolean startListeningDevUsb491x();

    /** Stops listener for devfs events regarding /dev/usb419x device */
    boolean stopListeningDevUsb491x();

    /** Returns UsbDevice structure by internal ConnectionManager's id from cache */
    @Nullable
    UsbDevice getCachedUsbDeviceById(int deviceId);

    /**
     * Returns usp port usage. Usage can be on of the {@link
     * Constants.USBPortUsageEnum#DATA_TRANSFER}, {@link Constants.USBPortUsageEnum#CHARGE_ONLY},
     * {@link Constants.USBPortUsageEnum#UNUSED}
     */
    int updateUsbPortUsageStatus(int portId);

    /**
     * Updates and returns USB power load status
     *
     * @param port required port
     * @return USB power load status
     */
    float updateUsbPortPowerLoadStatus(int port);

    /** Returns power load on all USB ports. */
    Map<String, Float> getUsbPowerLoadStatus();

    /** Returns usage on all USB ports. */
    Map<String, Integer> getUSBPortUsage();
}
