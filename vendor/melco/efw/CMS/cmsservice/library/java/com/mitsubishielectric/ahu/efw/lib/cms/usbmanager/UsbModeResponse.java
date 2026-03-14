/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cms.usbmanager;

import android.hardware.usb.UsbDevice;
import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.IntDef;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Objects;

public final class UsbModeResponse implements Parcelable {

    public static final Creator<UsbModeResponse> CREATOR = new UsbModeResponseCreator();

    @UsbResponse public static final int SUCCEED = 0;

    @UsbResponse public static final int CMS_TIMEOUT = 1;

    @UsbResponse public static final int STATUS_FAILED = 2;

    @UsbResponse public static final int APP_ERR_BAD_REQUEST = 3;

    @UsbResponse public static final int REQUESTED_DEVICE_IS_NULL = 4;

    @UsbResponse public static final int DEPRECATED = 5;

    private final int mStatus;
    private final int mDeviceId;
    private final UsbDevice mUsbDevice;
    private final String mUsbPath;

    public UsbModeResponse(@UsbResponse int status) {
        this(status, Constants.INVALID_DEVICE_ID);
    }

    public UsbModeResponse(@UsbResponse int status, int deviceId) {
        this(status, deviceId, null, null);
    }

    public UsbModeResponse(@UsbResponse int status, int deviceId, @Nullable UsbDevice usbDevice) {
        this(status, deviceId, usbDevice, null);
    }

    public UsbModeResponse(
            @UsbResponse int status,
            int deviceId,
            @Nullable UsbDevice usbDevice,
            @Nullable String usbPath) {
        mStatus = status;
        mDeviceId = deviceId;
        mUsbDevice = usbDevice;
        mUsbPath = usbPath;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel out, int flags) {
        Objects.requireNonNull(out);
        out.writeInt(mStatus);
        out.writeInt(mDeviceId);
        out.writeParcelable(mUsbDevice, flags);
        out.writeString(mUsbPath);
    }

    @UsbResponse
    public int getStatus() {
        return mStatus;
    }

    public int getDeviceId() {
        return mDeviceId;
    }

    @Nullable
    public UsbDevice getUsbDevice() {
        return mUsbDevice;
    }

    @Nullable
    public String getUsbPath() {
        return mUsbPath;
    }

    @Override
    @NonNull
    public String toString() {
        return "UMR[s:" + mStatus + ",id:" + mDeviceId + ", usbPath: " + mUsbPath + ")";
    }

    private static final class UsbModeResponseCreator implements Creator<UsbModeResponse> {

        @Override
        @NonNull
        public UsbModeResponse createFromParcel(@NonNull Parcel in) {
            Objects.requireNonNull(in);
            int status = in.readInt();
            int deviceId = in.readInt();
            UsbDevice device = in.readParcelable(Thread.currentThread().getContextClassLoader());
            String usbPath = in.readString();
            return new UsbModeResponse(status, deviceId, device, usbPath);
        }

        @Override
        @NonNull
        public UsbModeResponse[] newArray(int size) {
            return new UsbModeResponse[size];
        }
    }

    /**
     * Annotation shall be used to mark parameters and fields which contain integer representation
     * of USB response.
     *
     * <ul>
     *   <li>{@link #SUCCEED}
     *   <li>{@link #CMS_TIMEOUT}
     *   <li>{@link #STATUS_FAILED}
     *   <li>{@link #APP_ERR_BAD_REQUEST}
     *   <li>{@link #REQUESTED_DEVICE_IS_NULL}
     *   <li>{@link #DEPRECATED}
     * </ul>
     */
    @IntDef({
        SUCCEED,
        CMS_TIMEOUT,
        STATUS_FAILED,
        APP_ERR_BAD_REQUEST,
        REQUESTED_DEVICE_IS_NULL,
        DEPRECATED
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface UsbResponse {}
}
