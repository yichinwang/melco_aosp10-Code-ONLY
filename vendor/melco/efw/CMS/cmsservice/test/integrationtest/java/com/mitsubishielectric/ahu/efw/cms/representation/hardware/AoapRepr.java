package com.mitsubishielectric.ahu.efw.cms.representation.hardware;

import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.PRODUCT_ID_AOAP;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.VENDOR_ID_GOOGLE;

import com.mitsubishielectric.ahu.efw.cms.mocks.CmsdMockListener;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;

import java.io.IOException;
import java.util.Map;

public class AoapRepr implements CmsdMockListener {

    private final HardwareRepr mHardware;

    public AoapRepr(HardwareRepr hardware) {
        mHardware = hardware;
    }

    @Override
    public boolean onAoapCall(String serial) {
        boolean result = false;
        UsbDeviceProto proto = mHardware.getUsbDevices()
                .entrySet()
                .stream()
                .filter(entry -> entry.getKey().getSerial().equals(serial))
                .findFirst()
                .map(Map.Entry::getKey)
                .orElse(null);
        if (proto != null) {
            mHardware.detachUsbDevice(proto);
            UsbDeviceProto tmpProto = new UsbDeviceProto(proto.getSerial(), VENDOR_ID_GOOGLE,
                    PRODUCT_ID_AOAP, proto.getDevClass(), proto.getType(),
                    proto.getConnection(), proto.getMaxPower());
            try {
                mHardware.attachUsbDevice(tmpProto);
            } catch (IOException e) {

            }
        }
        if (proto != null && proto.getType() == HardwareRepr.Type.AOAP) {
            result = true;
        }
        return result;
    }

    @Override
    public boolean onCarplayCall(String serial) {
        return false;
    }

    @Override
    public boolean onCarlifeCall(String serial) {
        return false;
    }

}
