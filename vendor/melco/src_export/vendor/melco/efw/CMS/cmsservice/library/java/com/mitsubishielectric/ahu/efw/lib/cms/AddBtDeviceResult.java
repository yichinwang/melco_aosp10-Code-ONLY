/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cms;

import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.IntDef;
import android.support.annotation.NonNull;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Result of {@link
 * com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService#addBtDevice(String, String)}
 * It's a structure with add bt device id and result of the operation.
 */
public class AddBtDeviceResult implements Parcelable {

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({
        BT_DEVICE_RESULT_ERROR,
        BT_DEVICE_RESULT_NAME_EXISTS,
        BT_DEVICE_RESULT_NAME_UPDATED,
        BT_DEVICE_RESULT_DEVICE_CREATED
    })
    public @interface AvailableAddBtDeviceResult {}

    /** Reason for add bt device operation in case of any error */
    public static final int BT_DEVICE_RESULT_ERROR = -1;

    /** Reason for add bt device operation if device with required name already exists */
    public static final int BT_DEVICE_RESULT_NAME_EXISTS = 0;

    /** Reason for add btt device operation if name of required device was updated */
    public static final int BT_DEVICE_RESULT_NAME_UPDATED = 1;

    /** Reason for add bt device operation if new device was created */
    public static final int BT_DEVICE_RESULT_DEVICE_CREATED = 2;

    /** {@link DeviceInformation} id. */
    private final int mDeviceId;

    /** Result of addBtDevice operation. */
    private final int mResult;

    public AddBtDeviceResult(int deviceId, @AvailableAddBtDeviceResult int reason) {
        mDeviceId = deviceId;
        mResult = reason;
    }

    /**
     * Get device id.
     *
     * @return id of added, found or renamed DeviceInformation. In case of error will return {@link
     *     Constants#INVALID_DEVICE_ID}
     */
    public int getDeviceId() {
        return mDeviceId;
    }

    /**
     * Get result.
     *
     * @return one of the following results: {@link #BT_DEVICE_RESULT_ERROR}, {@link
     *     #BT_DEVICE_RESULT_NAME_EXISTS}, {@link #BT_DEVICE_RESULT_NAME_UPDATED}, {@link
     *     #BT_DEVICE_RESULT_DEVICE_CREATED}
     */
    @AvailableAddBtDeviceResult
    public int getResult() {
        return mResult;
    }

    /** @see Parcelable#describeContents() */
    @Override
    public int describeContents() {
        return 0;
    }

    /** @see Parcelable#writeToParcel(Parcel, int) */
    @Override
    public void writeToParcel(@NonNull Parcel parcel, int i) {
        parcel.writeInt(mDeviceId);
        parcel.writeInt(mResult);
    }

    @Override
    @NonNull
    public String toString() {
        return "AddBtDeviceResult[ "
                + "id: "
                + getDeviceId()
                + ", result: "
                + getResultRepresentation()
                + "]";
    }

    /** Transform int mResult field to String */
    @NonNull
    private String getResultRepresentation() {
        String result;
        switch (mResult) {
            case BT_DEVICE_RESULT_ERROR:
                result = "ERROR";
                break;
            case BT_DEVICE_RESULT_NAME_EXISTS:
                result = "NAME_EXISTS";
                break;
            case BT_DEVICE_RESULT_NAME_UPDATED:
                result = "NAME UPDATED";
                break;
            case BT_DEVICE_RESULT_DEVICE_CREATED:
                result = "DEVICE CREATED";
                break;
            default:
                result = "UNKNOWN";
        }
        return result;
    }

    public static final Creator<AddBtDeviceResult> CREATOR =
            new Creator<AddBtDeviceResult>() {
                @Override
                @NonNull
                public AddBtDeviceResult createFromParcel(@NonNull Parcel in) {
                    return new AddBtDeviceResult(in.readInt(), in.readInt());
                }

                @Override
                @NonNull
                public AddBtDeviceResult[] newArray(int size) {
                    return new AddBtDeviceResult[size];
                }
            };
}
