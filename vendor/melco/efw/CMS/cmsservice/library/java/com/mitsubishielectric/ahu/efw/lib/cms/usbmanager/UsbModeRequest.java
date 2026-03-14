/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cms.usbmanager;

import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.IntDef;
import android.support.annotation.NonNull;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Objects;

/** Type is used to define request to switch USB port. */
public class UsbModeRequest implements Parcelable {

    public static final Creator<UsbModeRequest> CREATOR = new UsbModeRequestCreator();

    public static final int FLAG_WAIT_RECONNECTING = 1;

    /** Value is used as mode value to request switching device to HOST mode. */
    @UsbMode public static final int HOST_GENERAL = 1;

    /** Value is used as mode value to request switching device to AOAP mode. */
    @UsbMode public static final int AOAP_SWITCH = 2;

    /** Value is used as mode value to request to perform V-Bus reset. */
    @UsbMode public static final int VBUS_RESET = 3;

    /**
     * Value is used as mode value to request switching USB certification port to peripheral mode.
     */
    @UsbMode public static final int PERIPHERAL = 4;

    /** Value is used as mode value to request switching USB port for CarPlay to peripheral mode. */
    @UsbMode public static final int PERIPHERAL_CARPLAY = 5;

    /** Value is used as mode value to request switching USB port for CarLife to peripheral mode. */
    @UsbMode public static final int PERIPHERAL_CARLIFE = 6;

    /** Value is used as mode value to request switching USB port for CarPlay to peripheral mode. */
    @UsbMode public static final int AOAP_CARLIFE = 7;

    private final int mPortNum;
    private final int mMode;
    private final int mFlag;

    /**
     * @param portNum is an is USB port number to apply request.
     * @param mode is an integer representation of requested mode. See {@link UsbMode}
     */
    public UsbModeRequest(int portNum, @UsbMode int mode) {
        mPortNum = portNum;
        mMode = mode;
        mFlag = FLAG_WAIT_RECONNECTING;
    }

    @Deprecated
    public UsbModeRequest(int portNum, @UsbMode int mode, int flag) {
        mPortNum = portNum;
        mMode = mode;
        mFlag = flag;
    }

    @NonNull
    private static String modeToStr(int mode) {
        String result;
        switch (mode) {
            case PERIPHERAL:
                result = "PER";
                break;
            case PERIPHERAL_CARPLAY:
                result = "PERCAR";
                break;
            case PERIPHERAL_CARLIFE:
                result = "PERCL";
                break;
            case VBUS_RESET:
                result = "RES";
                break;
            case AOAP_SWITCH:
                result = "AOA";
                break;
            case HOST_GENERAL:
                result = "HOST";
                break;
            case AOAP_CARLIFE:
                result = "AOACARLIFE";
                break;

            default:
                throw new IllegalArgumentException("Unknown mode: " + mode);
        }
        return result;
    }

    /** Returns USB port number to apply request. */
    public int getPortNum() {
        return mPortNum;
    }

    /** Returns required USB mode request. */
    @UsbMode
    public int getMode() {
        return mMode;
    }

    /** Returns wait reconnecting flag. */
    public int getFlag() {
        return mFlag;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel out, int flags) {
        out.writeInt(mPortNum);
        out.writeInt(mMode);
        out.writeInt(mFlag);
    }

    @Override
    @NonNull
    public String toString() {
        return "UMR["
                + this.hashCode()
                + " p: "
                + mPortNum
                + " m: "
                + modeToStr(mMode)
                + " f: "
                + mFlag
                + "]";
    }

    /**
     * Annotation shall be used to mark parameters and fields which contain integer representation
     * of USB mode.
     *
     * <ul>
     *   <li>{@link #PERIPHERAL}
     *   <li>{@link #PERIPHERAL_CARPLAY}
     *   <li>{@link #VBUS_RESET}
     *   <li>{@link #AOAP_SWITCH}
     *   <li>{@link #HOST_GENERAL}
     * </ul>
     */
    @IntDef({
        PERIPHERAL,
        PERIPHERAL_CARPLAY,
        PERIPHERAL_CARLIFE,
        VBUS_RESET,
        AOAP_SWITCH,
        HOST_GENERAL
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface UsbMode {}

    public static class UsbModeRequestCreator implements Creator<UsbModeRequest> {

        @Override
        @NonNull
        public UsbModeRequest createFromParcel(@NonNull Parcel in) {
            Objects.requireNonNull(in, "Parcel parameter cannot be null");
            int portNum = in.readInt();
            int mode = in.readInt();
            int flag = in.readInt();
            return new UsbModeRequest(portNum, mode, flag);
        }

        @Override
        @NonNull
        public UsbModeRequest[] newArray(int size) {
            return new UsbModeRequest[size];
        }
    }
}
