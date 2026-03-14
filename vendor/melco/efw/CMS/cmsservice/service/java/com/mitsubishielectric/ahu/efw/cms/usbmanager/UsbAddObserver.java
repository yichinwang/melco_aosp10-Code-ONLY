/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbAddObserverEnum.HANDLE_UEVENT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbAddObserverEnum.USB_ADD_OBSERVER;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.MediaHubDescriptorProvider.INVALID_MEDIAHUB_ID;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdListener;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class UsbAddObserver implements ICmsdListener {

    private static final int ETH_DEVICE_VID = 0x0424;
    private static final int ETH_DEVICE_PID = 0x9360;

    private static final LogdogCMS mLog = new LogdogCMSImpl(USB_ADD_OBSERVER);
    private final MediaHubDescriptorProvider mMediaHubProvider;
    private final SysfsAdapter mSysfsAdapter;

    public UsbAddObserver(
            @NonNull MediaHubDescriptorProvider mediaHubProvider,
            @NonNull SysfsAdapter sysfsAdapter) {
        this.mMediaHubProvider = Objects.requireNonNull(mediaHubProvider);
        this.mSysfsAdapter = Objects.requireNonNull(sysfsAdapter);
    }

    @Override
    public void handleUEvent(@NonNull Map<String, String> receivedEvent) {
        mLog.i(HANDLE_UEVENT, "a: " + receivedEvent.get("ACTION"));
        if ("add".equals(receivedEvent.get("ACTION"))) {
            String path = receivedEvent.get("DEVPATH");
            String bus = receivedEvent.get("SUBSYSTEM");
            mLog.i(HANDLE_UEVENT, "b: " + bus + ",p: " + path);

            List<InternalUsbDevice> usbDevices = mSysfsAdapter.getUsbConnectedDevicesLinux();

            boolean isLanDevice =
                    usbDevices.stream()
                            .filter(d -> d.getPathEntry() != null)
                            .filter(d -> path.endsWith(d.getPathEntry()))
                            .anyMatch(
                                    d ->
                                            d.getVendorId() == ETH_DEVICE_VID
                                                    && d.getProductId() == ETH_DEVICE_PID);

            mLog.i(HANDLE_UEVENT, "isLanDevice: " + isLanDevice);

            if ("usb".equals(bus) && path != null && path.endsWith("-1") && !isLanDevice) {
                // media hub is reattached
                mMediaHubProvider.setMediaHubId(INVALID_MEDIAHUB_ID, INVALID_MEDIAHUB_ID);
            }
        }
    }
}
