/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import java.util.function.BiFunction;

public enum DeviceProperty {
    BUS_TYPE(Constants.ExtraData.BUS_TYPE, (dev, val) -> val.equals(dev.getBusType())),

    DEV_SUBTYPE(
            Constants.ExtraData.BUS_SUBTYPE, (dev, val) -> val.equals(dev.getInterfaceSubType())),

    VEN_ID(Constants.ExtraData.VENDOR_ID, (dev, val) -> dev.getVendorId() == convertToInt(val)),

    PROD_ID(Constants.ExtraData.PRODUCT_ID, (dev, val) -> dev.getDeviceId() == convertToInt(val)),

    SERIAL_NUMBER(
            Constants.ExtraData.SERIAL_NUMBER, (dev, val) -> val.equals(dev.getSerialNumber())),

    MODALIAS(Constants.ExtraData.MODALIAS, (dev, val) -> val.equals(dev.getModAlias())),

    BUS_NUMBER(Constants.ExtraData.BUS_NUMBER, (dev, val) -> dev.getBus() == convertToInt(val)),

    PORT_NUMBER(
            Constants.ExtraData.PORT_NUMBER,
            (dev, val) -> dev.getPortNumber() == convertToInt(val)),

    IFNAME(Constants.ExtraData.IFNAME, (dev, val) -> true),

    VLAN_ID(Constants.ExtraData.VLANPLG_VID, (dev, val) -> dev.getVlanId() == convertToInt(val)),

    VLAN_IFNAME(Constants.ExtraData.VLAN_IFNAME, (dev, val) -> dev.getIfname().equals(val));

    private interface NetDevComparator
            extends BiFunction<NetworkDeviceInformation, String, Boolean> {}

    private final String mPropName;
    private final NetDevComparator mComparator;

    DeviceProperty(String name, NetDevComparator comparator) {
        mPropName = name;
        mComparator = comparator;
    }

    public boolean compare(NetworkDeviceInformation device, String value) {
        return mComparator.apply(device, value);
    }

    public String getPropName() {
        return mPropName;
    }

    private static int convertToInt(String value) {
        int result = -1;
        try {
            result = Integer.decode(value);
        } catch (NumberFormatException e) {
        }
        return result;
    }
}
