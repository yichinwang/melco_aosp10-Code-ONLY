/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.ecucertmgr;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.HashMap;
import java.util.Map;

public enum CertChainInstallStatus implements Parcelable {
    CERT_0_NEVER_DOWNLOADED(0),
    CERT_1_DOWNLOADED_AND_INSTALLED(1),
    CERT_2_INSTALLATION_ERROR(2),
    KEY_3_INVALID(3),
    CERT_4_INVALID(4),
    IO_ERROR(5);

    private final int mValue;

    CertChainInstallStatus(int installationStatus) {
        this.mValue = installationStatus;
    }

    private static final Map<Integer, CertChainInstallStatus> mMap = new HashMap<>();

    static {
        for (CertChainInstallStatus installStatus : CertChainInstallStatus.values()) {
            mMap.put(installStatus.mValue, installStatus);
        }
    }

    public static CertChainInstallStatus fromInt(int value) {
        CertChainInstallStatus installStatus = mMap.get(value);
        if (null == installStatus) {
            installStatus = CertChainInstallStatus.IO_ERROR;
        }
        return installStatus;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, final int flags) {
        dest.writeInt(ordinal());
    }

    public static final Parcelable.Creator<CertChainInstallStatus> CREATOR =
            new Parcelable.Creator<CertChainInstallStatus>() {
                @Override
                public CertChainInstallStatus createFromParcel(final Parcel source) {
                    return CertChainInstallStatus.values()[source.readInt()];
                }

                @Override
                public CertChainInstallStatus[] newArray(final int size) {
                    return new CertChainInstallStatus[size];
                }
            };
}
