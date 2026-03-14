/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.representation.hardware;

import com.mitsubishielectric.ahu.efw.cms.mocks.SystemPropertyListener;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils;

import java.io.IOException;

public class PortPowerRepr implements SystemPropertyListener {

    private final HardwareRepr mHardwareRepr;
    private boolean mReattachOnSwitch = true;
    private String mCurrentPort = "0";
    private UsbDeviceProto mProto = null;

    public PortPowerRepr(HardwareRepr hardwareRepr) {
        mHardwareRepr = hardwareRepr;
    }

    @Override
    public void onChanged(String property, String current, String previous) {
        if (UsbUtils.SystemPropertyKey.SYS_USB_PORT_DEVICE.equals(property)) {
            mCurrentPort = current;
        } else if (UsbUtils.SystemPropertyKey.SYS_OTG_PORT_POWER.equals(property)) {
            if ("enable".equals(current)) {
                performEnablePort();
            } else {
                if ("disable".equals(current)) {
                    performDisablePort();
                }
            }
        }
    }

    public void setReattachOnSwitch(boolean value) {
        mReattachOnSwitch = value;
    }

    private void performEnablePort() {
        if (mReattachOnSwitch) {
            if (mProto != null && mProto.getConnection().getBusPortPath().endsWith(mCurrentPort)) {
                try {
                    mHardwareRepr.attachUsbDevice(mProto);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void performDisablePort() {
        mHardwareRepr.getUsbDevices().entrySet().stream()
                .filter(e -> e.getKey().getConnection().getBusPortPath().endsWith(mCurrentPort))
                .findFirst().ifPresent(protoFileEntry -> {
            mProto = protoFileEntry.getKey();
            mHardwareRepr.detachUsbDevice(mProto);
        });
    }
}
