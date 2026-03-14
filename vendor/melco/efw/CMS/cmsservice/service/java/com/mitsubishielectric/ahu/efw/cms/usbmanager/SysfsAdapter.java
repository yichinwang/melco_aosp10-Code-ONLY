/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.SYSFS_ADAPTER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.SysfsAdapterEnum.GET_USB_CONNECTED_DEVICES_LINUX;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbManagerImpl.LINUX_USB_DEVICE_PATH;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SysfsAdapter {

    private static final LogdogCMS mLog = new LogdogCMSImpl(SYSFS_ADAPTER);
    private final MHDescriptorProvider mMHDescriptorProvider;
    private final ICmsContext.ICmsProperties mCmsProperties;

    public SysfsAdapter(
            @NonNull ICmsContext.ICmsProperties properties,
            @NonNull MHDescriptorProvider mhDescriptorProvider) {
        mMHDescriptorProvider = mhDescriptorProvider;
        mCmsProperties = properties;
    }

    /** getUsbConnectedDevices from /sys and /dev instead of android API */
    @NonNull
    public List<InternalUsbDevice> getUsbConnectedDevicesLinux() {
        List<InternalUsbDevice> retList = new ArrayList<>();

        File sysBus =
                new File(Objects.requireNonNull(mCmsProperties.getProperty(LINUX_USB_DEVICE_PATH)));
        File[] sysDevices = getFileList(sysBus);

        for (File sysDevice : sysDevices) {
            String fn = sysDevice.getName();
            if (UsbUtils.isUsbDeviceEntry(fn)) {
                String path = sysDevice.getPath();
                InternalUsbDevice dev = new InternalUsbDevice(path, mMHDescriptorProvider);
                boolean accept = dev.getSerialNumber() != null;
                if (accept) {
                    mLog.i(GET_USB_CONNECTED_DEVICES_LINUX, "Dev detected: " + dev.getPathEntry());
                    retList.add(dev);
                } else {
                    mLog.i(GET_USB_CONNECTED_DEVICES_LINUX, "invalid: " + dev.getPathEntry());
                }
            }
        }
        mLog.i(GET_USB_CONNECTED_DEVICES_LINUX, retList);
        return retList;
    }

    @NonNull
    private File[] getFileList(@NonNull File file) {
        File[] files = null;
        if (file.exists()) {
            files = file.listFiles();
        }

        return files == null || files.length == 0 ? new File[0] : files;
    }

    protected interface MHDescriptorProvider {
        @NonNull
        List<InternalMHDescriptor> getDescriptors();
    }
}
