/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cms.usbmanager;

import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

/**
 * Diagnostic information of the media-hub port. Store the following data: 1) Is port expected<br>
 * 2) Is port actual<br>
 * 3) Port number<br>
 * 4) Port location<br>
 */
public class MediaHubPortInformation implements Parcelable {

    private final int mPortNumber;
    private boolean mActual;
    private final boolean mExpected;
    private final MediaHubDescriptor.Location mLocation;

    public MediaHubPortInformation(
            int portNumber,
            boolean expected,
            boolean actual,
            @NonNull MediaHubDescriptor.Location location) {
        mPortNumber = portNumber;
        mActual = actual;
        mExpected = expected;
        mLocation = location;
    }

    /**
     * Sets port actual status
     *
     * @param actual actual status of port
     */
    public void setActual(boolean actual) {
        mActual = actual;
    }

    /** Return port number */
    public int getPortNumber() {
        return mPortNumber;
    }

    /**
     * Return port location
     *
     * @see MediaHubDescriptor.Location
     */
    @NonNull
    public MediaHubDescriptor.Location getLocation() {
        return mLocation;
    }

    /** Return is expected port or not by port number and location */
    public boolean isExpected() {
        return mExpected;
    }

    /** Return is actual port or not */
    public boolean isActual() {
        return mActual;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    @NonNull
    public String toString() {
        return "MhPort{"
                + "n:"
                + mPortNumber
                + ",a:"
                + Boolean.toString(mActual).substring(0, 1)
                + ",e:"
                + Boolean.toString(mExpected).substring(0, 1)
                + ",l:"
                + mLocation.toString().substring(0, 1)
                + '}';
    }

    @Override
    public void writeToParcel(@NonNull Parcel p, int flags) {
        p.writeInt(mPortNumber);
        p.writeBoolean(mActual);
        p.writeBoolean(mExpected);
        p.writeInt(mLocation.ordinal());
    }

    public static final Creator<MediaHubPortInformation> CREATOR =
            new Creator<MediaHubPortInformation>() {
                @Override
                @NonNull
                public MediaHubPortInformation createFromParcel(@NonNull Parcel p) {
                    int portNumber = p.readInt();
                    boolean actual = p.readBoolean();
                    boolean expected = p.readBoolean();
                    MediaHubDescriptor.Location location =
                            MediaHubDescriptor.Location.values()[p.readInt()];
                    return new MediaHubPortInformation(portNumber, expected, actual, location);
                }

                @Override
                @Nullable
                public MediaHubPortInformation[] newArray(int size) {
                    return size > 0 ? new MediaHubPortInformation[size] : null;
                }
            };
}
