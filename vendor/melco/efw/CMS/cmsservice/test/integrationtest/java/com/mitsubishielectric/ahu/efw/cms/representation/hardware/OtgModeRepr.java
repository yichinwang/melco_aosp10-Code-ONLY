/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.representation.hardware;

import static com.mitsubishielectric.ahu.efw.cms.UsbObserver.USB_STATE_MATCH;

import com.mitsubishielectric.ahu.efw.cms.mocks.CmsdClientMock;
import com.mitsubishielectric.ahu.efw.cms.mocks.SystemPropertyListener;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils;

import java.util.HashMap;
import java.util.Map;

public class OtgModeRepr implements SystemPropertyListener {

    private final CmsdClientMock mCmsdClientMock;
    private final HardwareRepr mHardwareRepr;
    private boolean mAptiveNonMicronSwitch = true;
    private boolean mReattachOnSwitch = true;
    private String mCurrentPort = "0";
    private String mCurrentMode = "";

    public OtgModeRepr(CmsdClientMock cmsdClientMock, HardwareRepr hardwareRepr) {
        mCmsdClientMock = cmsdClientMock;
        mHardwareRepr = hardwareRepr;
    }

    @Override
    public void onChanged(String property, String value, String previous) {
        if (UsbUtils.SystemPropertyKey.SYS_USB_PORT_DEVICE.equals(property)) {
            mCurrentPort = value;
        } else if (UsbUtils.SystemPropertyKey.SYS_OTG_MODE.equals(property)) {
            if (!mCurrentMode.equals(value)) {
                if ("host".equals(value) && !mCurrentMode.isEmpty()) {
                    performHostSwitch();
                } else if ("peripheral".equals(value)) {
                    performPeripheralSwitch();
                }
                mCurrentMode = value;
            }
        }
    }

    public void setupAptiveSwitch(boolean value) {
        mAptiveNonMicronSwitch = value;
    }

    public void setReattachOnSwitch(boolean value) {
        mReattachOnSwitch = value;
    }

    private void performHostSwitch() {
        mHardwareRepr.getUsbDevices().entrySet().stream()
                .filter(e -> e.getKey().getConnection().getBusPortPath().endsWith(mCurrentPort))
                .findFirst()
                .map(Map.Entry::getKey)
                .ifPresent(mHardwareRepr::detachUsbDevice);

        if (mReattachOnSwitch) {
            if (mAptiveNonMicronSwitch) {
                Map<String, String> event = new HashMap<>();

                event.put("USB_STATE", "CONFIGURED");
                event.put("ACTION", "change");
                event.put("DEVPATH", USB_STATE_MATCH);
                event.put("SUBSYSTEM", "android_usb");
                mCmsdClientMock.notifyListeners(l -> l.handleUEvent(event));
            }
        }
    }

    private void performPeripheralSwitch() {
        mHardwareRepr.getUsbDevices().entrySet().stream()
                .filter(e -> e.getKey().getConnection().getBusPortPath().endsWith(mCurrentPort))
                .findFirst()
                .map(Map.Entry::getKey)
                .ifPresent(mHardwareRepr::detachUsbDevice);

        if (mReattachOnSwitch) {
            if (mAptiveNonMicronSwitch) {
                Map<String, String> event = new HashMap<>();

                event.put("USB_STATE", "CONFIGURED");
                event.put("ACTION", "change");
                event.put("DEVPATH", USB_STATE_MATCH);
                event.put("SUBSYSTEM", "android_usb");
                mCmsdClientMock.notifyListeners(l -> l.handleUEvent(event));
            }
        }
    }
}
