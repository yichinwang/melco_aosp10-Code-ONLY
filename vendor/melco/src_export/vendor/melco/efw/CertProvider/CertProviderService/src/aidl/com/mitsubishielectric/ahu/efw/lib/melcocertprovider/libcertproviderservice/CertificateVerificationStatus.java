/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.HashMap;
import java.util.Map;

public enum CertificateVerificationStatus implements Parcelable {
    OK(0),
    ERR_UNSPECIFIED(1),
    ERR_UNABLE_TO_GET_ISSUER_CERT(2),
    ERR_UNABLE_TO_GET_CRL(3),
    ERR_UNABLE_TO_DECRYPT_CERT_SIGNATURE(4),
    ERR_UNABLE_TO_DECRYPT_CRL_SIGNATURE(5),
    ERR_UNABLE_TO_DECODE_ISSUER_PUBLIC_KEY(6),
    ERR_CERT_SIGNATURE_FAILURE(7),
    ERR_CRL_SIGNATURE_FAILURE(8),
    ERR_CERT_NOT_YET_VALID(9),
    ERR_CERT_HAS_EXPIRED(10),
    ERR_CRL_NOT_YET_VALID(11),
    ERR_CRL_HAS_EXPIRED(12),
    ERR_ERROR_IN_CERT_NOT_BEFORE_FIELD(13),
    ERR_ERROR_IN_CERT_NOT_AFTER_FIELD(14),
    ERR_ERROR_IN_CRL_LAST_UPDATE_FIELD(15),
    ERR_ERROR_IN_CRL_NEXT_UPDATE_FIELD(16),
    ERR_OUT_OF_MEM(17),
    ERR_DEPTH_ZERO_SELF_SIGNED_CERT(18),
    ERR_SELF_SIGNED_CERT_IN_CHAIN(19),
    ERR_UNABLE_TO_GET_ISSUER_CERT_LOCALLY(20),
    ERR_UNABLE_TO_VERIFY_LEAF_SIGNATURE(21),
    ERR_CERT_CHAIN_TOO_LONG(22),
    ERR_CERT_REVOKED(23),
    ERR_INVALID_CA(24),
    ERR_PATH_LENGTH_EXCEEDED(25),
    ERR_INVALID_PURPOSE(26),
    ERR_CERT_UNTRUSTED(27),
    ERR_CERT_REJECTED(28),
    ERR_SUBJECT_ISSUER_MISMATCH(29),
    ERR_AKID_SKID_MISMATCH(30),
    ERR_AKID_ISSUER_SERIAL_MISMATCH(31),
    ERR_KEYUSAGE_NO_CERTSIGN(32),
    ERR_UNABLE_TO_GET_CRL_ISSUER(33),
    ERR_UNHANDLED_CRITICAL_EXTENSION(34),
    ERR_KEYUSAGE_NO_CRL_SIGN(35),
    ERR_UNHANDLED_CRITICAL_CRL_EXTENSION(36),
    ERR_INVALID_NON_CA(37),
    ERR_PROXY_PATH_LENGTH_EXCEEDED(38),
    ERR_KEYUSAGE_NO_DIGITAL_SIGNATURE(39),
    ERR_PROXY_CERTIFICATES_NOT_ALLOWED(40),
    ERR_INVALID_EXTENSION(41),
    ERR_INVALID_POLICY_EXTENSION(42),
    ERR_NO_EXPLICIT_POLICY(43),
    ERR_DIFFERENT_CRL_SCOPE(44),
    ERR_UNSUPPORTED_EXTENSION_FEATURE(45),
    ERR_UNNESTED_RESOURCE(46),
    ERR_PERMITTED_VIOLATION(47),
    ERR_EXCLUDED_VIOLATION(48),
    ERR_SUBTREE_MINMAX(49),
    ERR_APPLICATION_VERIFICATION(50),
    ERR_UNSUPPORTED_CONSTRAINT_TYPE(51),
    ERR_UNSUPPORTED_CONSTRAINT_SYNTAX(52),
    ERR_UNSUPPORTED_NAME_SYNTAX(53),
    ERR_CRL_PATH_VALIDATION_ERROR(54),
    SUBJECT_NAME_INVALID(55),
    ISSUER_NAME_INVALID(56),
    INTERNAL_ERROR(57);

    private final int mValue;

    CertificateVerificationStatus(int errorCode) {
        this.mValue = errorCode;
    }

    private static final Map<Integer, CertificateVerificationStatus> mMap = new HashMap<>();

    static {
        for (CertificateVerificationStatus errorCode : CertificateVerificationStatus.values())
            mMap.put(errorCode.mValue, errorCode);
    }

    public static CertificateVerificationStatus fromInt(int value) {
        CertificateVerificationStatus errorCode = mMap.get(value);
        if (null == errorCode) {
            errorCode = CertificateVerificationStatus.INTERNAL_ERROR;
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

    public static final Parcelable.Creator<CertificateVerificationStatus> CREATOR =
            new Parcelable.Creator<CertificateVerificationStatus>() {
                @Override
                public CertificateVerificationStatus createFromParcel(final Parcel source) {
                    return CertificateVerificationStatus.values()[source.readInt()];
                }

                @Override
                public CertificateVerificationStatus[] newArray(final int size) {
                    return new CertificateVerificationStatus[size];
                }
            };
}
