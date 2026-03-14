/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.USB_PORT_CONTROLLER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbPortControllerEnum.GET_USB_PORT_USAGES;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbPortControllerEnum.GET_USB_POWER_LOAD_STATUS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbPortControllerEnum.RETRIEVE_POWER_LOAD;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbPortControllerEnum.UPDATE_USB_PORT_POWER_LOAD_STATUS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbPortControllerEnum.UPDATE_USB_PORT_USAGE_STATUS;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbManagerImpl.LINUX_USB_DEVICE_PATH;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.getUsbDevice;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_SYSFS_ENT;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.USBPortUsageEnum.CHARGE_ONLY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.USBPortUsageEnum.DATA_TRANSFER;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.USBPortUsageEnum.UNUSED;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.getUsbProjectionCapabilities;

import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.ICallbackManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubPortInformation;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class UsbPortController {
    private static final int SUPPORT_GROUP_NUMBER = -1;
    private static final LogdogCMS mLog = new LogdogCMSImpl(USB_PORT_CONTROLLER);
    private final Map<String, Integer> mUsbPortUsages = new HashMap<>();
    private final Map<String, Float> mUsbPortLoadStatus = new HashMap<>();

    private final ICmsContext mContext;

    public UsbPortController(@NonNull ICmsContext context) {
        mContext = Objects.requireNonNull(context);
    }

    public void onAppStart() {
        List<MediaHubPortInformation> ports = getAllMediahubPorts();

        for (MediaHubPortInformation port : ports) {
            int portNumber = port.getPortNumber();
            updateUsbPortUsagesInternal(portNumber);
            updateUsbPortPowerLoadInternal(portNumber);
        }
    }

    public int updateUsbPortUsageStatus(int portId) {
        int result = -1;
        if (isMediahubPort(portId)) {
            result = updateUsbPortUsagesInternal(portId);
            mContext.getLocalService(ICallbackManager.class)
                    .onUsbPortUsageChange(Integer.toString(portId), result);
            mLog.i(UPDATE_USB_PORT_USAGE_STATUS, "res: " + result + "port: " + portId);
        }
        return result;
    }

    public float updateUsbPortPowerLoadStatus(int portId) {
        float result = -1.0f;
        if (isMediahubPort(portId)) {
            result = updateUsbPortPowerLoadInternal(portId);
            mContext.getLocalService(ICallbackManager.class)
                    .onUsbPortPowerLoadChange(Integer.toString(portId), result);
            mLog.i(UPDATE_USB_PORT_POWER_LOAD_STATUS, "res: " + result + "port: " + portId);
        }
        return result;
    }

    public Map<String, Integer> getUsbPortUsages() {
        mLog.i(GET_USB_PORT_USAGES, mUsbPortUsages);
        return new HashMap<>(mUsbPortUsages);
    }

    public Map<String, Float> getUsbPowerLoadStatus() {
        mLog.i(GET_USB_POWER_LOAD_STATUS, mUsbPortLoadStatus);
        return new HashMap<>(mUsbPortLoadStatus);
    }

    private int updateUsbPortUsagesInternal(int portId) {
        int state = UNUSED;

        DeviceInformation info = findDeviceInformationByPort(portId);
        if (info != null) {
            String validCap =
                    info.getCapabilities().stream()
                            .filter(getUsbProjectionCapabilities()::contains)
                            .findFirst()
                            .orElse(null);

            UsbDevice usbDevice =
                    getUsbDevice(
                            info.getExtraData(USB_ID),
                            mContext.getAndroidService(UsbManager.class));
            boolean massStorageDevice = false;
            if (usbDevice != null) {
                massStorageDevice = isMassStorageInterfaceClass(usbDevice);
            }

            if (massStorageDevice || validCap != null) {
                state = DATA_TRANSFER;
            } else {
                state = CHARGE_ONLY;
            }
        }

        mUsbPortUsages.put(Integer.toString(portId), state);
        return state;
    }

    private boolean isMassStorageInterfaceClass(@NonNull UsbDevice device) {
        Objects.requireNonNull(device);
        boolean result = false;

        int interfaceCount = device.getInterfaceCount();
        for (int i = 0; i < interfaceCount; i++) {
            UsbInterface tempIf = device.getInterface(i);
            if (tempIf.getInterfaceClass() == UsbConstants.USB_CLASS_MASS_STORAGE) {
                result = true;
            }
        }

        return result;
    }

    private float updateUsbPortPowerLoadInternal(int portId) {
        double result = 0;
        DeviceInformation info = findDeviceInformationByPort(portId);
        if (info != null) {
            String pathEntry = info.getExtraData(USB_SYSFS_ENT);
            if (pathEntry != null) {
                String[] ports = pathEntry.split("\\.", 2);
                if (ports.length == 2) {
                    result = retrievePowerLoad(pathEntry);
                }
            }
        }
        mUsbPortLoadStatus.put(String.valueOf(portId), (float) result);
        return (float) result;
    }

    private double retrievePowerLoad(String pathEntry) {
        double result = 0;
        String devPath =
                Optional.ofNullable(mContext.getProperties().getProperty(LINUX_USB_DEVICE_PATH))
                        .orElse("");
        Path fullPath = Paths.get(devPath).resolve(pathEntry).resolve("bMaxPower");
        mLog.i(RETRIEVE_POWER_LOAD, fullPath);
        File sysBus = fullPath.toFile();
        if (sysBus.exists()) {
            try {
                List<String> lines = Files.readAllLines(fullPath);
                if (!lines.isEmpty()) {
                    String numberOnly = lines.get(0).replaceAll("[^0-9]", "");
                    result = Float.parseFloat(numberOnly);
                    result = (result * 5.0F) / 1000.0F;
                    mLog.i(RETRIEVE_POWER_LOAD, result);
                }
            } catch (IOException ignored) {
            }
        }
        return result;
    }

    private List<MediaHubPortInformation> getAllMediahubPorts() {
        List<MediaHubPortInformation> result = new ArrayList<>();
        MediaHubInfoResult mhInfo =
                mContext.getLocalService(IUsbManager.class).getMediaHubInformation();

        mhInfo.getGroups().stream()
                .filter(group -> group.getGroupNumber() != SUPPORT_GROUP_NUMBER)
                .forEachOrdered(i -> result.addAll(i.getPorts()));

        return result;
    }

    private boolean isMediahubPort(int portId) {
        return getAllMediahubPorts().stream().anyMatch(p -> p.getPortNumber() == portId);
    }

    @Nullable
    private DeviceInformation findDeviceInformationByPort(int port) {
        List<DeviceInformation> devices =
                mContext.getLocalService(IDeviceInfoManager.class).getDevices();

        return devices.stream()
                .filter(
                        d ->
                                TextUtils.equals(
                                        d.getExtraData(USB_HUBPORTNUM), Integer.toString(port)))
                .findFirst()
                .orElse(null);
    }
}
