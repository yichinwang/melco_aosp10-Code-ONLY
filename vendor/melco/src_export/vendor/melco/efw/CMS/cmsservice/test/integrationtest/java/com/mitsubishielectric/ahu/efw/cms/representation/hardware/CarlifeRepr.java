/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.representation.hardware;

import com.mitsubishielectric.ahu.efw.cms.mocks.CmsdMockListener;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;

import java.util.Map;

public class CarlifeRepr implements CmsdMockListener {
    private final HardwareRepr mHardware;
    private final NcmDeviceRepr mNcmRepr;
    private final PortStateRepr mPortStateRepr;
    private boolean mReattach = true;

    public CarlifeRepr(HardwareRepr hardwareRepr, NcmDeviceRepr ncmRepr,
            PortStateRepr portStateRepr) {
        mHardware = hardwareRepr;
        mNcmRepr = ncmRepr;
        mPortStateRepr = portStateRepr;
    }

    @Override
    public boolean onAoapCall(String serial) {
        return false;
    }

    @Override
    public boolean onCarplayCall(String serial) {
        return false;
    }

    @Override
    public boolean onCarlifeCall(String serial) {
        boolean result = false;
        UsbDeviceProto proto = mHardware.getUsbDevices()
                .entrySet()
                .stream()
                .filter(entry -> entry.getKey().getSerial().equals(serial))
                .findFirst()
                .map(Map.Entry::getKey)
                .orElse(null);
        if (proto != null && mReattach) {
            mHardware.detachUsbDevice(proto);
            mNcmRepr.onCall();
            mPortStateRepr.onCall(proto);
        }
        if (proto != null && proto.getType() == HardwareRepr.Type.CARLIFE) {
            result = true;
        }
        return result;
    }

    public void setReattachOnSwitch(boolean reattach) {
        mReattach = reattach;
    }
}
