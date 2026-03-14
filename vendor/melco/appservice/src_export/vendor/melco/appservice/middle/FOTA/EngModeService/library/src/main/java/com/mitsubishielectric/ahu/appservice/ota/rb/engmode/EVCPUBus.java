/*
 * COPYRIGHT (C) 2018,2019,2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.engmode;

import android.os.Parcel;
import android.os.Parcelable;

public enum EVCPUBus implements Parcelable {
    UART(0),
    SPI(1);

    private final int value;

    private EVCPUBus(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static EVCPUBus fromInteger(int value) {
        switch(value) {
            case 0: return UART;
            case 1: return SPI;
            default: return null;
        }
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Creator<EVCPUBus> CREATOR = new Creator<EVCPUBus>() {
        @Override
        public EVCPUBus createFromParcel(final Parcel source) {
            return EVCPUBus.values()[source.readInt()];
        }

        @Override
        public EVCPUBus[] newArray(final int size) {
            return new EVCPUBus[size];
        }
    };
}
