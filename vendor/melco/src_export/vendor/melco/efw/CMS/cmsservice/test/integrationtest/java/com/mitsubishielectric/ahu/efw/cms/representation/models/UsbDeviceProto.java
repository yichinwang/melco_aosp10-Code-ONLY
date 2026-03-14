/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.representation.models;

import com.mitsubishielectric.ahu.efw.cms.representation.hardware.HardwareRepr;

public final class UsbDeviceProto {

    public UsbDeviceProto(String serial, int vid, int pid, int devClass, HardwareRepr.Type type,
            UsbConnectionProto connection, String maxPower) {
        this.serial = serial;
        this.idVendor = vid;
        this.idProduct = pid;
        this.devClass = devClass;
        this.type = type;
        this.connection = connection;
        this.maxPower = maxPower;
    }

    private final String serial;
    private final int idVendor;
    private final int idProduct;
    private final int devClass;
    private final HardwareRepr.Type type;
    private final UsbConnectionProto connection;
    private final String maxPower;

    public String getSerial() {
        return serial;
    }

    public int getIdVendor() {
        return idVendor;
    }

    public int getIdProduct() {
        return idProduct;
    }

    public int getDevClass() {
        return devClass;
    }

    public HardwareRepr.Type getType() {
        return type;
    }

    public UsbConnectionProto getConnection() {
        return new UsbConnectionProto(connection.getBus(), connection.getBusPortPath());
    }

    public String getMaxPower() {
        return maxPower;
    }
}
