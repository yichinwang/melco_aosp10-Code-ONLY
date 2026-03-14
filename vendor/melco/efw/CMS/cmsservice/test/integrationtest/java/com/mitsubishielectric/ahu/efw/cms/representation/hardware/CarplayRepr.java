/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.representation.hardware;

import com.mitsubishielectric.ahu.efw.cms.mocks.CmsdMockListener;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;

import java.util.Map;

public class CarplayRepr implements CmsdMockListener {

    private final HardwareRepr mHardware;
    private final NcmDeviceRepr mNcmRepr;
    private final PortStateRepr mPortStateRepr;
    private boolean mReattach = true;

    public CarplayRepr(HardwareRepr hardwareRepr, NcmDeviceRepr ncmRepr,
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
        if (proto != null && proto.getType() == HardwareRepr.Type.CARPLY) {
            result = true;
        }
        return result;
    }

    @Override
    public boolean onCarlifeCall(String serial) {
        return false;
    }

    public void setReattachOnSwitch(boolean reattach) {
        mReattach = reattach;
    }
}