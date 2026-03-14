/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.liddataproviderinterface;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.Parcel;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EVehicleLine;

public final class CanConfig implements Parcelable {

    private final EVehicleLine mVehLine;
    private final ECanArchi mCanArchi;

    private final static byte INVALID_CAN_CONFIG_BYTE_VALUE = (byte)0xFF;

    public CanConfig(byte vehLineByte, byte canArchiByte) {
        mVehLine = EVehicleLine.convertVehLineByteToEnum(vehLineByte);
        mCanArchi = ECanArchi.convertCanArchiByteToEnum(canArchiByte, mVehLine);
    }

    public CanConfig(Parcel in) {
        mVehLine = EVehicleLine.convertVehLineByteToEnum((byte)in.readInt());
        mCanArchi = ECanArchi.convertCanArchiByteToEnum((byte)in.readInt(), mVehLine);
    }

    public static final Parcelable.Creator<CanConfig> CREATOR
            = new Parcelable.Creator<CanConfig>() {

        public CanConfig createFromParcel(Parcel in) {
            return new CanConfig(in);
        }

        public CanConfig[] newArray(int size) {
            return new CanConfig[size];
        }
    };

    @Override
    public void writeToParcel(Parcel out, int flags) {
        out.writeInt(mVehLine != null ? mVehLine.PROXI_VAL : INVALID_CAN_CONFIG_BYTE_VALUE);
        /*
         * pass the first element of the set canArchi values because all valid data is placed
         * in the first element except the Unsupported CanArchi value, but in this implementation
         * it doesn't matter which model is returned as unsupported
         */
        out.writeInt(mCanArchi != null ? mCanArchi.PROXI_VALUES.iterator().next()
                : INVALID_CAN_CONFIG_BYTE_VALUE);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Nullable
    public ECanArchi getCanArchiValue() {
        return mCanArchi;
    }

    @Nullable
    public EVehicleLine getVehLineValue() {
        return mVehLine;
    }
}
