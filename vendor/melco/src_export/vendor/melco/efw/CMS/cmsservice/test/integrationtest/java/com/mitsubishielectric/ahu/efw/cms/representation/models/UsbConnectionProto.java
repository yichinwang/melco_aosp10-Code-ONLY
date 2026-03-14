/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.representation.models;

public class UsbConnectionProto {

    private final int bus;
    private final String busPortPath;

    public UsbConnectionProto(int bus, String busPortPath) {
        this.bus = bus;
        this.busPortPath = busPortPath;
    }

    public int getBus() {
        return bus;
    }

    public String getBusPortPath() {
        return busPortPath;
    }
}
