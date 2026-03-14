/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import android.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.bootcontrol.BootControl;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.MCPUVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.PackageVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.PackageVersionFactory;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.PartNumberVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.VCPUVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;

public class VersionStore {
    private static final String LAST_SW_VERSION_PREFIX = "last_sw_version_";
    private static final String LAST_PKG_VERSION_KEY = "last_pkg_version";
    public static final String MCPU_DEFAULT_VERSION = "00.00.00";
    public static final String VCPU_DEFAULT_VERSION = "00.00.00.00.00";
    public static final String DEFAULT_PACKAGE_VERSION = "00.00.00.00.00";
    private IPersistentStore mPersistentStore;
    private BootControl mBootControl;

    public VersionStore(@NonNull IPersistentStore persistentStore, BootControl bootControl) {
        mPersistentStore = persistentStore;
        mBootControl = bootControl;
    }

    public void saveSWVersion(@NonNull VCPUVersion version) {
        mPersistentStore.writeString(getSWVersionKey(EEcuType.VCPU), version.getComparableString());
    }

    public void saveSWVersion(@NonNull MCPUVersion version) {
        mPersistentStore.writeString(getSWVersionKey(EEcuType.MCPU), version.getComparableString());
    }

    public boolean isSWVersionStored(EEcuType type) {
        return mPersistentStore.readString(getSWVersionKey(type), null) != null;
    }

    public boolean isPackageVersionStored() {
        return mPersistentStore.readString(LAST_PKG_VERSION_KEY, null) != null
                && mPersistentStore.readString(LAST_PKG_VERSION_KEY, null).length() > 0;
    }

    public boolean isDefaultPackageVersion() {
        return mPersistentStore.readString(LAST_PKG_VERSION_KEY, DEFAULT_PACKAGE_VERSION).equals(DEFAULT_PACKAGE_VERSION);
    }

    public PartNumberVersion restoreSWVersion(@NonNull EEcuType type) {
        switch (type) {
        case MCPU:
            return  new MCPUVersion(mPersistentStore.readString(getSWVersionKey(type), MCPU_DEFAULT_VERSION));
        case VCPU:
            return new VCPUVersion(mPersistentStore.readString(getSWVersionKey(type), VCPU_DEFAULT_VERSION));
        default:
            throw new UnsupportedOperationException("Unsupported version requested");
        }
    }

    public PackageVersion restorePackageVersion() {
        return PackageVersionFactory.getInstance(mPersistentStore.readString(LAST_PKG_VERSION_KEY, DEFAULT_PACKAGE_VERSION));
    }

    public void savePackageVersion(@NonNull PackageVersion packageVersion) {
        mPersistentStore.writeString(LAST_PKG_VERSION_KEY, packageVersion.toString());
    }

    public boolean isValidSWVersionFiles(@NonNull EEcuType type) {
        PartNumberVersion lastVersion = restoreSWVersion(type);
        PartNumberVersion vehicleConfVersion = MelcoPL.readSoftwareVersion(getSWPN(type, mBootControl.getCurrentSlot()));
        return lastVersion.compareTo(vehicleConfVersion) == 0;
    }

    public boolean isValidPackageVersionFiles() {
        PackageVersion lastVersion = restorePackageVersion();
        PackageVersion vehicleConfVersion = MelcoPL.readPackageVersion();
        return lastVersion.compareTo(vehicleConfVersion) == 0;
    }

    private static String getSWVersionKey(@NonNull EEcuType type) {
        return LAST_SW_VERSION_PREFIX + type.name();
    }

    public void clear() {
        mPersistentStore.remove(LAST_PKG_VERSION_KEY);
        for (EEcuType type: EEcuType.values()) {
            mPersistentStore.remove(getSWVersionKey(type));
        }
    }

    private static String getSWPN(@NonNull EEcuType type, int bootSlot) {
        if (type == EEcuType.MCPU) {
            if (bootSlot == 0) {
                return MelcoPL.SW_PN_MCPU_A;
            } else if (bootSlot == 1) {
                return MelcoPL.SW_PN_MCPU_B;
            } else {
                throw new UnsupportedOperationException("Incorrect boot slot");
            }
        } else if (type == EEcuType.VCPU) {
            return MelcoPL.SW_PN_VCPU;
        } else {
            throw new UnsupportedOperationException("Unsupported update type");
        }
    }
}