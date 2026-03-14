/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.ecucertmgr;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Pair;
import java.util.HashMap;
import java.util.Map;

public enum DetailErrorCode implements Parcelable {
    CERTIFICATE_VALIDATION_SUCCESS(0),
    WRONG_COMMON_NAME(1),
    SIGNATURE_VALIDATION_ERROR(2),
    UNKNOWN_ISSUER(3),
    WRONG_PUBLIC_KEY(4),
    // TODO: Time verification disabled
    OUT_OF_CERTIFICATE_VALIDITY_PERIOD(5),
    CERTIFICATE_DOWNLOAD_FAILED(6),
    REVOKED_CERTIFICATE(7),
    MISSING_CDP(8),
    UNKNOWN_CRL_ISSUER(9),
    CRL_SIGNATURE_VALIDATION_ERROR(10),
    // TODO: Time verification disabled
    OUT_OF_CRL_VALIDITY_PERIOD(11),
    NOT_VALID_CERTIFICATE(12),
    INTERNAL_ERROR(13),
    OPERATION_REJECTED(14),
    NO_INTERNET_CONNECTION(15),
    IO_ERROR(16);

    private final int mValue;

    private static final Map<DetailErrorCode, Pair<String, String>> mErrorDescription =
            new HashMap<>();

    static {
        mErrorDescription.put(
                DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS,
                new Pair<>("000", "Certificate Validation Success"));
        mErrorDescription.put(
                DetailErrorCode.WRONG_COMMON_NAME, new Pair<>("101", "Wrong Common Name"));
        mErrorDescription.put(
                DetailErrorCode.SIGNATURE_VALIDATION_ERROR,
                new Pair<>("102", "Signature Validation Error"));
        mErrorDescription.put(DetailErrorCode.UNKNOWN_ISSUER, new Pair<>("103", "Unknown Issuer"));
        mErrorDescription.put(
                DetailErrorCode.WRONG_PUBLIC_KEY, new Pair<>("104", "Wrong Public Key"));
        mErrorDescription.put(
                DetailErrorCode.OUT_OF_CERTIFICATE_VALIDITY_PERIOD,
                new Pair<>("105", "Out Of Certificate Validity Period"));
        mErrorDescription.put(
                DetailErrorCode.CERTIFICATE_DOWNLOAD_FAILED,
                new Pair<>("106", "Certificate Download Failed"));
        mErrorDescription.put(
                DetailErrorCode.REVOKED_CERTIFICATE, new Pair<>("107", "Revoked Certificate"));
        mErrorDescription.put(DetailErrorCode.MISSING_CDP, new Pair<>("108", "Missing CDP"));
        mErrorDescription.put(
                DetailErrorCode.UNKNOWN_CRL_ISSUER, new Pair<>("109", "Unknown CRL Issuer"));
        mErrorDescription.put(
                DetailErrorCode.CRL_SIGNATURE_VALIDATION_ERROR,
                new Pair<>("110", "CRL Signature Validity Error"));
        mErrorDescription.put(
                DetailErrorCode.OUT_OF_CRL_VALIDITY_PERIOD,
                new Pair<>("111", "Out of CRL Validity Period"));
        mErrorDescription.put(
                DetailErrorCode.NOT_VALID_CERTIFICATE, new Pair<>("112", "Not Valid Certificate"));
        mErrorDescription.put(
                DetailErrorCode.INTERNAL_ERROR, new Pair<>("112", "Not Valid Certificate"));
        mErrorDescription.put(
                DetailErrorCode.OPERATION_REJECTED, new Pair<>("114", "Operation rejected"));
        mErrorDescription.put(
                DetailErrorCode.NO_INTERNET_CONNECTION,
                new Pair<>("115", "No internet connection"));
        mErrorDescription.put(DetailErrorCode.IO_ERROR, new Pair<>("116", "I/O error"));
    }

    public static Pair<String, String> getErrorDescription(DetailErrorCode errorCode) {
        Pair<String, String> errorDescription = DetailErrorCode.mErrorDescription.get(errorCode);
        if (null == errorDescription) {
            errorDescription = new Pair<>("", "");
        }

        return errorDescription;
    }

    DetailErrorCode(int errorCode) {
        this.mValue = errorCode;
    }

    private static final Map<Integer, DetailErrorCode> mMap = new HashMap<>();

    static {
        for (DetailErrorCode errorCode : DetailErrorCode.values()) {
            mMap.put(errorCode.mValue, errorCode);
        }
    }

    public static DetailErrorCode fromInt(int value) {
        DetailErrorCode errorCode = mMap.get(value);
        if (null == errorCode) {
            errorCode = DetailErrorCode.INTERNAL_ERROR;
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

    public static final Parcelable.Creator<DetailErrorCode> CREATOR =
            new Parcelable.Creator<DetailErrorCode>() {
                @Override
                public DetailErrorCode createFromParcel(final Parcel source) {
                    return DetailErrorCode.values()[source.readInt()];
                }

                @Override
                public DetailErrorCode[] newArray(final int size) {
                    return new DetailErrorCode[size];
                }
            };
}
