/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.representation.models;

import com.mitsubishielectric.ahu.efw.cms.representation.hardware.HardwareRepr;

public enum DefaultUsbDevices {
    TYPICAL_TEST_DEVICE(new UsbDeviceProto("aaa", 0xFA34, 0x34FA, 0, HardwareRepr.Type.AOAP,
            new UsbConnectionProto(3, "3-1.1"), "100mA")),
    TYPICAL_TEST_DEVICE_IPHONE(
            new UsbDeviceProto("iPhone", 0xFA35, 0x34FB, 0, HardwareRepr.Type.AOAP,
                    new UsbConnectionProto(3, "3-1.2"), "100mA")),
    TYPICAL_TEST_DEVICE_123_AOAP(
            new UsbDeviceProto("123", 0xFA34, 0x34FA, 0, HardwareRepr.Type.AOAP,
                    new UsbConnectionProto(3, "3-1.3"), "100mA")),
    TYPICAL_TEST_DEVICE_123_CARPLAY(
            new UsbDeviceProto("123", 0xFA34, 0x34FA, 0, HardwareRepr.Type.CARPLY,
                    new UsbConnectionProto(3, "3-1.3"), "100mA")),
    TYPICAL_TEST_DEVICE_123_CARLIFE_3_1_3(
            new UsbDeviceProto("123", 0xFA34, 0x34FA, 0, HardwareRepr.Type.CARLIFE,
                    new UsbConnectionProto(3, "3-1.3"), "100mA")),
    TYPICAL_TEST_DEVICE_UNDEFINED(
            new UsbDeviceProto("123", 0xFA34, 0x34FA, 0, HardwareRepr.Type.UNDEFINED,
                    new UsbConnectionProto(3, "3-1.3"), "100mA")),
    TYPICAL_TEST_DEVICE_UNDEFINED_3_1_3(
            new UsbDeviceProto("123", 0xFA34, 0x34FA, 0, HardwareRepr.Type.UNDEFINED,
                    new UsbConnectionProto(3, "3-1.3"), "100mA")),
    JEEP_COMPASS_M1_HUB(new UsbDeviceProto("123", 0x2996, 0x014e, 9, HardwareRepr.Type.CARPLY,
            new UsbConnectionProto(3, "3-1"), "100mA")),
    JEEP_RENEGADE_HUB_CARPLAY(
            new UsbDeviceProto("123", 0x2996, 0x0117, 9, HardwareRepr.Type.CARPLY,
                    new UsbConnectionProto(3, "3-1"), "100mA")),
    JEEP_RENEGADE_HUB_124_CARPLAY(
            new UsbDeviceProto("124", 0x2996, 0x0117, 9, HardwareRepr.Type.CARPLY,
                    new UsbConnectionProto(3, "3-1"), "100mA")),
    JEEP_RENEGADE_HUB_124_CARLIFE(
            new UsbDeviceProto("124", 0x2996, 0x0117, 9, HardwareRepr.Type.CARLIFE,
                    new UsbConnectionProto(3, "3-1"), "100mA")),
    JEEP_GRAND_CHEROKEE_HUB_CARPLAY(
            new UsbDeviceProto("123", 0x0424, 0x4916, 9, HardwareRepr.Type.CARPLY,
                    new UsbConnectionProto(3, "3-1"), "100mA")),
    JEEP_GRAND_CHEROKEE_HUB_125_CARPLIFE(
            new UsbDeviceProto("124", 0x0424, 0x4916, 9, HardwareRepr.Type.CARLIFE,
                    new UsbConnectionProto(3, "3-1"), "100mA")),
    JEEP_GRAND_CHEROKEE_HUB_125_CARPLAY(
            new UsbDeviceProto("125", 0x0424, 0x4916, 9, HardwareRepr.Type.CARPLY,
                    new UsbConnectionProto(3, "3-1"), "100mA")),
    FIAT_500_BEV_HUB(new UsbDeviceProto("123", 0x0424, 0x4912, 9, HardwareRepr.Type.AOAP,
            new UsbConnectionProto(3, "3-1"), "100mA")),
    DEVICE_GOOGLE_VENDOR(new UsbDeviceProto("123", 0x18D1, 0x2D00, 0, HardwareRepr.Type.AOAP,
            new UsbConnectionProto(3, "3-1.3"), "100mA")),
    RAM_3500_HUB(
            new UsbDeviceProto("123", 0x0424, 0x4916, 9, HardwareRepr.Type.CARPLY,
                    new UsbConnectionProto(3, "3-1"), "100mA")),
    RAM_1500_25DT_HUB(
            new UsbDeviceProto("123", 0x0424, 0x4916, 9, HardwareRepr.Type.CARPLY,
                    new UsbConnectionProto(3, "3-1"), "100mA")),
    DEVICE_NULL(new UsbDeviceProto(null, 0, 0, 0, null,
            new UsbConnectionProto(0, null), "100mA"));

    private final UsbDeviceProto mProto;

    DefaultUsbDevices(UsbDeviceProto proto) {
        mProto = proto;
    }

    public UsbDeviceProto getDevice() {
        return mProto;
    }
}
