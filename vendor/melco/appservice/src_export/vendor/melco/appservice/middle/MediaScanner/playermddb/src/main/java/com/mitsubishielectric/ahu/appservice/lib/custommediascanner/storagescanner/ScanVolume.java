/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.MediaKind;

import java.util.Objects;

/**
 * 再スキャン用にデバイス情報を格納する.
 */
class ScanVolume {
    private final String mUuid;
    private final String mName;
    private final @MediaKind int mKind;
    private final String mMountPath;

    ScanVolume(String uuid, String name, int kind, String mountPath) {
        mUuid = uuid;
        mName = name;
        mKind = kind;
        mMountPath = mountPath;
    }

    public String getUuid() {
        return mUuid;
    }

    public String getName() {
        return mName;
    }

    public int getKind() {
        return mKind;
    }

    public String getMountPath() {
        return mMountPath;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ScanVolume that = (ScanVolume) o;
        return Objects.equals(mUuid, that.mUuid);
    }

    @Override
    public int hashCode() {

        return Objects.hash(mUuid);
    }

    @Override
    public String toString() {
        return "ScanVolume{"
                + "mUuid='" + mUuid + '\''
                + ", mName='" + mName + '\''
                + ", mKind=" + mKind
                + ", mMountPath='" + mMountPath + '\''
                + '}';
    }
}
