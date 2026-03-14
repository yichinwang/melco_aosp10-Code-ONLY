/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.arbiter;

import android.os.Parcel;
import android.os.Parcelable;

public enum UPDATE_TYPE implements Parcelable {
    ROV(0),        // PRIORITY_0   the highest priority level
    OTA_SYSTEM(1), // PRIORITY_1
    USB_SYSTEM(2), // PRIORITY_2
    OTA_MAPS(3),   // PRIORITY_3
    USB_MAPS(4),   // PRIORITY_4
    OTA_TBM(5);    // PRIORITY_5   the lowest priority level

    private final int priority;

    private UPDATE_TYPE(int priority) {
        this.priority = priority;
    }

    public int getValue() {
        return priority;
    }

    /*
     * Check if <code>this</code> priority is higher than parameter priority
     */
    public boolean isHigherPriority(UPDATE_TYPE updateType) {
        return this.priority < updateType.priority;
    }

    /*
     * Check if <code>this</code> priority has the sam with parameter priority
     */
    public boolean isSamePriority(UPDATE_TYPE updateType) {
        return this.priority == updateType.priority;
    }

    public static UPDATE_TYPE fromInteger(int priority) {
        switch(priority) {
            case 0: return ROV;
            case 1: return OTA_SYSTEM;
            case 2: return USB_SYSTEM;
            case 3: return OTA_MAPS;
            case 4: return USB_MAPS;
            case 5: return OTA_TBM;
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

    public static final Creator<UPDATE_TYPE> CREATOR = new Creator<UPDATE_TYPE>() {
        @Override
        public UPDATE_TYPE createFromParcel(final Parcel source) {
            return UPDATE_TYPE.values()[source.readInt()];
        }

        @Override
        public UPDATE_TYPE[] newArray(final int size) {
            return new UPDATE_TYPE[size];
        }
    };
}
