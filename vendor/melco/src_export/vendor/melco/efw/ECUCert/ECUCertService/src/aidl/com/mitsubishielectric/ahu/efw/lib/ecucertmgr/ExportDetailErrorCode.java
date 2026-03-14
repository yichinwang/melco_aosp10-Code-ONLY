/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.ecucertmgr;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Pair;
import java.util.HashMap;
import java.util.Map;

public enum ExportDetailErrorCode implements Parcelable {
    CERTIFICATE_EXPORT_SUCCESS(0),
    CERT_NOT_INSTALLED(1),
    IO_ERROR(2),
    INTERNAL_ERROR(3);

    private final int mValue;

    private static final Map<ExportDetailErrorCode, Pair<String, String>> mErrorDescription =
            new HashMap<>();

    static {
        mErrorDescription.put(
                ExportDetailErrorCode.CERTIFICATE_EXPORT_SUCCESS,
                new Pair<>("000", "Certificate export success"));
        mErrorDescription.put(
                ExportDetailErrorCode.CERT_NOT_INSTALLED,
                new Pair<>("101", "Certificate not installed"));
        mErrorDescription.put(ExportDetailErrorCode.IO_ERROR, new Pair<>("102", "I/O error"));
    }

    public static Pair<String, String> getErrorDescription(ExportDetailErrorCode errorCode) {
        Pair<String, String> errorDescription =
                ExportDetailErrorCode.mErrorDescription.get(errorCode);
        if (null == errorDescription) {
            errorDescription = new Pair<>("", "");
        }

        return errorDescription;
    }

    ExportDetailErrorCode(int errorCode) {
        this.mValue = errorCode;
    }

    private static final Map<Integer, ExportDetailErrorCode> mMap = new HashMap<>();

    static {
        for (ExportDetailErrorCode errorCode : ExportDetailErrorCode.values()) {
            mMap.put(errorCode.mValue, errorCode);
        }
    }

    public static ExportDetailErrorCode fromInt(int value) {
        ExportDetailErrorCode errorCode = mMap.get(value);
        if (null == errorCode) {
            errorCode = ExportDetailErrorCode.INTERNAL_ERROR;
        }
        return errorCode;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Parcelable.Creator<ExportDetailErrorCode> CREATOR =
            new Parcelable.Creator<ExportDetailErrorCode>() {
                @Override
                public ExportDetailErrorCode createFromParcel(final Parcel source) {
                    return ExportDetailErrorCode.values()[source.readInt()];
                }

                @Override
                public ExportDetailErrorCode[] newArray(final int size) {
                    return new ExportDetailErrorCode[size];
                }
            };
}
