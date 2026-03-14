/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cms;

import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Description of change in device information list. Used as parameter of {@link
 * com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener#changedDeviceStatus(DeviceEvent)}
 */
public class DeviceEvent implements Parcelable {

    /** Reason of device event. */
    private final int mReason;

    /** Device id */
    private final int mDeviceId;

    /** Changed DeviceInformation */
    private final DeviceInformation mDeviceInformation;

    public DeviceEvent(@NonNull DeviceInformation di, int reason) {
        this(di.getId(), reason, di);
    }

    public DeviceEvent(int deviceId, int reason) {
        this(deviceId, reason, null);
    }

    public DeviceEvent(int deviceId, int reason, @Nullable DeviceInformation di) {
        mDeviceId = deviceId;
        mReason = reason;
        mDeviceInformation = di;
    }

    /** Get changed device id */
    public int getDeviceId() {
        return mDeviceId;
    }

    /** Get reason changes of device */
    public int getReason() {
        return mReason;
    }

    /** Get changed device information */
    @Nullable
    public DeviceInformation getDeviceInformation() {
        return mDeviceInformation;
    }

    @Override
    @NonNull
    public String toString() {
        return "DeviceEvent[ "
                + "id: "
                + mDeviceId
                + ", reason: "
                + getReasonRepresentation()
                + "]";
    }

    /** Transform reason field to String */
    @NonNull
    private String getReasonRepresentation() {
        ArrayList<String> result = new ArrayList<>(3);
        if ((mReason & Constants.ChangedStatusReason.DEVICE_CREATED) != 0) {
            result.add("DEVICE_CREATED");
        }
        if ((mReason & Constants.ChangedStatusReason.DEVICE_MERGED) != 0) {
            result.add("DEVICE_MERGED");
        }
        if ((mReason & Constants.ChangedStatusReason.DEVICE_REMOVED) != 0) {
            result.add("DEVICE_REMOVED");
        }
        return Arrays.toString(result.toArray());
    }

    /** @see Parcelable#describeContents() */
    @Override
    public int describeContents() {
        return 0;
    }

    /** @see Parcelable#writeToParcel(Parcel, int) */
    @Override
    public void writeToParcel(@NonNull Parcel parcel, int i) {
        parcel.writeParcelable(mDeviceInformation, i);
        if (mDeviceInformation == null) {
            parcel.writeInt(mDeviceId);
        }
        parcel.writeInt(mReason);
    }

    public static final Creator<DeviceEvent> CREATOR =
            new Creator<DeviceEvent>() {
                @Override
                @NonNull
                public DeviceEvent createFromParcel(@NonNull Parcel in) {
                    int id, reason;
                    DeviceInformation di =
                            in.readParcelable(Thread.currentThread().getContextClassLoader());
                    if (di != null) {
                        id = di.getId();
                    } else {
                        id = in.readInt();
                    }
                    reason = in.readInt();
                    return new DeviceEvent(id, reason, di);
                }

                @Override
                @NonNull
                public DeviceEvent[] newArray(int size) {
                    return new DeviceEvent[size];
                }
            };
}
