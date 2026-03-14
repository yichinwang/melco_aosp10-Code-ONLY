/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.status;

import android.os.Parcel;
import android.os.Parcelable;

public enum UPDATE_STATUS implements Parcelable {

    UPDATE_NOT_STARTED(0x00),                      // Update not started (USB device not mounted, mounted but not started)
    UPDATE_FINISHED(0x01),                         // Update finished
    UPDATE_ONGOING(0x11),                          // Update ongoing
    UPDATE_FAILED_DURING_INSTALL(0x91),            // Update failed (Failed during install)
    UPDATE_FAILED_CONSISTENCY_CHECK_FAILED(0x92),  // Update failed (Consistency check failed)
    UPDATE_FINISHED_AB_SYNC_NOT_FINISHED(0x96);    // Update finished, but A/B sync not finished

    private final int mStatus;

    UPDATE_STATUS(int status) {
        mStatus = status;
    }

    public int getValue() {
        return mStatus;
    }

    public int toInteger() {
        return ordinal();
    }

    public boolean isEqual(UPDATE_STATUS other) {
        return toInteger() == other.toInteger();
    }

    public static UPDATE_STATUS fromInteger(int value) throws IllegalArgumentException {
        UPDATE_STATUS[] values = UPDATE_STATUS.values();
        if (value < 0 || value >= values.length) {
            throw new IllegalArgumentException("\"Invalid input parameter provided! Value: \" + value");
        }
        return values[value];
    }

    @Override
    public String toString() {
        String ret;
        switch (mStatus) {
            default:
            case 0x00:
                ret = "UPDATE_NOT_STARTED";
                break;
            case 0x01:
                ret = "UPDATE_FINISHED";
                break;
            case 0x11:
                ret = "UPDATE_ONGOING";
                break;
            case 0x91:
                ret = "UPDATE_FAILED_DURING_INSTALL";
                break;
            case 0x92:
                ret = "UPDATE_FAILED_CONSISTENCY_CHECK_FAILED";
                break;
            case 0x96:
                ret = "UPDATE_FINISHED_AB_SYNC_NOT_FINISHED";
                break;
        }
        ret += " (0x" + Integer.toHexString(mStatus) + ")";
        return ret;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(toInteger());
    }

    public static final Creator<UPDATE_STATUS> CREATOR = new Creator<UPDATE_STATUS>() {
        @Override
        public UPDATE_STATUS createFromParcel(final Parcel source) {
            int intValue = source.readInt();
            return fromInteger(intValue);
        }

        @Override
        public UPDATE_STATUS[] newArray(final int size) {
            return new UPDATE_STATUS[size];
        }
    };
}
