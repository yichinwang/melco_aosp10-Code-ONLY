/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cms.usbmanager;

import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Diagnostic information of the media-hub. Stores the following data: 1) Expected Vendor Id<br>
 * 2) Expected Product Id<br>
 * 3) Actual Vendor Id<br>
 * 4) Actual Product Id<br>
 * 5) Error code<br>
 * 6) List of actual and expected groups<br>
 */
public class MediaHubInfoResult implements Parcelable {

    public static final int DEFAULT_VID_AND_PID = -1;

    private final int mVendorId;
    private final int mProductId;
    private final int mExpVendorId;
    private final int mExpProductId;
    private final List<MediaHubPortGroupInformation> mGroups;
    private final ErrorCode mError;

    public MediaHubInfoResult(
            int vendorId,
            int productId,
            int expVendorId,
            int expProductId,
            @NonNull List<MediaHubPortGroupInformation> groups,
            @NonNull ErrorCode error) {
        mVendorId = vendorId;
        mProductId = productId;
        mExpVendorId = expVendorId;
        mExpProductId = expProductId;
        mGroups = Objects.requireNonNull(groups);
        mError = Objects.requireNonNull(error);
    }

    /**
     * Returns Error code*
     *
     * @see ErrorCode
     */
    @NonNull
    public ErrorCode getErrorCode() {
        return mError;
    }

    /** Returns is it expected media-hub or */
    public boolean isExpectedHub() {
        return mExpProductId != DEFAULT_VID_AND_PID
                && mExpVendorId != DEFAULT_VID_AND_PID
                && mExpVendorId == mVendorId
                && mExpProductId == mProductId;
    }

    /** Returns expected media-hub vendor ID */
    public int getExpectedVendorId() {
        return mExpVendorId;
    }

    /** Returns expected media-hub product ID */
    public int getExpectedProductId() {
        return mExpProductId;
    }

    /** Returns actual media-hub vendor ID */
    public int getActualVendorId() {
        return mVendorId;
    }

    /** Returns actual media-hub product ID */
    public int getActualProductId() {
        return mProductId;
    }

    /** Returns list of actual and expected groups. */
    @NonNull
    public List<MediaHubPortGroupInformation> getGroups() {
        List<MediaHubPortGroupInformation> groups;
        synchronized (mGroups) {
            groups = new ArrayList<>(mGroups);
        }
        return groups;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel p, int flags) {
        p.writeInt(mVendorId);
        p.writeInt(mProductId);
        p.writeInt(mExpVendorId);
        p.writeInt(mExpProductId);
        synchronized (mGroups) {
            writeGroups(mGroups, p);
        }
        p.writeInt(mError.ordinal());
    }

    private void writeGroups(
            @NonNull List<MediaHubPortGroupInformation> list, @NonNull Parcel out) {
        List<MediaHubPortGroupInformation> toParcel = Collections.unmodifiableList(list);
        out.writeInt(list.size());
        for (MediaHubPortGroupInformation info : toParcel) {
            out.writeParcelable(info, 0);
        }
    }

    public static final Creator<MediaHubInfoResult> CREATOR =
            new Creator<MediaHubInfoResult>() {
                @Override
                @NonNull
                public MediaHubInfoResult createFromParcel(@NonNull Parcel p) {
                    int vendorId = p.readInt();
                    int productId = p.readInt();
                    int expVendorId = p.readInt();
                    int expProductId = p.readInt();
                    List<MediaHubPortGroupInformation> groups = readGroups(p);
                    ErrorCode error = ErrorCode.values()[p.readInt()];
                    return new MediaHubInfoResult(
                            vendorId, productId, expVendorId, expProductId, groups, error);
                }

                @Override
                @Nullable
                public MediaHubInfoResult[] newArray(int size) {
                    return size > 0 ? new MediaHubInfoResult[size] : null;
                }

                @NonNull
                private List<MediaHubPortGroupInformation> readGroups(@NonNull Parcel in) {
                    int size = in.readInt();
                    List<MediaHubPortGroupInformation> list = new ArrayList<>();
                    for (int cnt = 0; cnt < size; cnt++) {
                        list.add(in.readParcelable(Thread.currentThread().getContextClassLoader()));
                    }
                    return list;
                }
            };

    @Override
    @NonNull
    public String toString() {
        String result;
        synchronized (mGroups) {
            result =
                    "MhInfo{"
                            + "v:"
                            + mVendorId
                            + ",p:"
                            + mProductId
                            + ",ev:"
                            + mExpVendorId
                            + ",ep:"
                            + mExpProductId
                            + ",e"
                            + mError
                            + ",g:"
                            + mGroups
                            + '}';
        }
        return result;
    }

    /** Error code */
    public enum ErrorCode {
        /** OK */
        OK,
        /** Mediahub descriptor is not loaded yet. In this case, expected values are not correct. */
        IS_NOT_LOADED,
        /** Mediahub is not detected yet. In this case, actual values are not correct. */
        IS_NOT_DETECTED,
        /** CMS is busy, or HU is shutdowning. In this case all values are not correct. */
        BUSY
    }
}
