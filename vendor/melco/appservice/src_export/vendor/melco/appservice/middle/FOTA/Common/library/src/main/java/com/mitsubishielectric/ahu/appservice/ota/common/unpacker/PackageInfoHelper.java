/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.unpacker;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.bootcontrol.BootControl;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.IHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.PackageVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.PartNumberVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Base64;

import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_SUCCESS;

public class PackageInfoHelper {
    public static final boolean PRINT_DATA_BEFORE_UPDATE = false;
    public static final boolean PRINT_DATA_AFTER_UPDATE = true;

    private static final String PACKAGE_VERSION_INFO_KEY = "package_version_info";
    private static final String PACKAGE_UNPACKED_KEY = "is_package_unpacked";
    private static final String PACKAGE_MCPU_READY_KEY = "is_mcpu_ready";
    private static final String PACKAGE_VCPU_READY_KEY = "is_vcpu_ready";
    private static final String PACKAGE_SXM_UPDATE_PRESENT_KEY = "is_sxm_update_present_ready";

    private final IHMINotifier mHhmiNotifier;
    private PersistentStore mPersistentStore;
    private PackageVersionInfo mPackageInfo;

    public PackageInfoHelper(PersistentStore persistentStore, IHMINotifier hmiNotifier) {
        mHhmiNotifier = hmiNotifier;
        mPersistentStore = persistentStore;
    }

    public void persistPackageInfo(PackageVersionInfo packageInfo) {
        try (final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
             ObjectOutputStream objectOutputStream = new ObjectOutputStream(byteArrayOutputStream)) {
            objectOutputStream.writeObject(packageInfo);
            final String encoded = Base64.getEncoder().encodeToString(byteArrayOutputStream.toByteArray());
            mPersistentStore.writeString(PACKAGE_VERSION_INFO_KEY, encoded);
        } catch (final IOException e) {
            CommonLog.w(LibOtaCommonLog.LogID.PH_ERROR_IS, e.toString());
        }
    }

    public PackageVersionInfo restorePackageVersionInfo() {
        PackageVersionInfo result = null;
        final String encoded = mPersistentStore.readString(PACKAGE_VERSION_INFO_KEY, null);
        if (encoded != null) {
            final byte[] data = Base64.getDecoder().decode(encoded);
            try (final ObjectInputStream objectInputStream = new ObjectInputStream(new ByteArrayInputStream(data))) {
                result = (PackageVersionInfo) objectInputStream.readObject();
            } catch (final IOException | ClassNotFoundException e) {
                CommonLog.w(LibOtaCommonLog.LogID.PH_ERROR_IS, e.toString());
            }
        }
        return result;
    }

    // Update software versions for selected ECUs
    // at vehicle config after update completion
    public void updateSWVersions(EEcuType type) {
        switch (type) {
        case MCPU:
            // Update vehicle config MCPU version.
            if (new BootControl().getCurrentSlot() == 0) {
                MelcoPL.writeSoftwareVersion(MelcoPL.SW_PN_MCPU_A, MelcoPL.readSoftwareVersion(MelcoPL.SW_PN_MCPU_A));
                MelcoPL.writeSoftwareVersion(MelcoPL.SW_PN_MCPU_B, mPackageInfo.getMcpuSoftware_PN_MCPU());
            } else {
                MelcoPL.writeSoftwareVersion(MelcoPL.SW_PN_MCPU_B, MelcoPL.readSoftwareVersion(MelcoPL.SW_PN_MCPU_B));
                MelcoPL.writeSoftwareVersion(MelcoPL.SW_PN_MCPU_A, mPackageInfo.getMcpuSoftware_PN_MCPU());
            }
            break;
        case VCPU:
            // Update vehicle config VCPU version
            MelcoPL.writeSoftwareVersion(MelcoPL.SW_PN_VCPU, mPackageInfo.getVcpuSoftware_PN_VCPU());
            break;
        default:
            CommonLog.w(LibOtaCommonLog.LogID.PH_ERROR_IS, "Update ECU SW version is skipped, EEcuType = " + type);
        }
    }

    public void updatePackageVersion() {
        PackageVersion pv = mPackageInfo.getMcpuPackageVersion();
        updatePackageVersion(pv);
    }

    public void updatePackageVersion(PackageVersion pv) {
        int ret = MelcoPL.writePackageVersion(pv);

        if (ret == ERR_SUCCESS) {
            CommonLog.d(LibOtaCommonLog.LogID.PH_PKG_VERSION_UPDATED, pv.getDisplayableString());
        } else {
            CommonLog.e(LibOtaCommonLog.LogID.PH_PKG_VERSION_UPDATE_FAILED, pv.getDisplayableString());
        }
    }

    public void setPackageInfo(PackageVersionInfo packageInfo) {
        PackageVersion packageVersion = MelcoPL.readPackageVersion();

        if (packageInfo == null) {
            mHhmiNotifier.errorMessageToHMI(String.valueOf(Error.ERROR_GENERAL), Error.ERROR_GENERAL);
            // Stop update process
            return;
        }

        if (!MelcoPL.getPkgFormatVerCheck()) {
            packageInfo.disableFormatVersionCheck();
        }

        mPackageInfo = packageInfo.checkUpdateConsistency(packageVersion);

        mPackageInfo.printInfo();

        printDataVersion(PRINT_DATA_BEFORE_UPDATE);

        // Check for package errors
        switch (mPackageInfo.packageError) {
        case Error.ERROR_OK:
            break;
        case Error.ERROR_ROLLBACK_LOWER_VERSION:
            String msg = packageInfo.packageVersion.getDisplayableString() + "," + packageVersion.getDisplayableString();
            mHhmiNotifier.errorMessageToHMI(msg, Error.ERROR_ROLLBACK_LOWER_VERSION);
            break;
        default:
            mHhmiNotifier.errorMessageToHMI( String.valueOf(mPackageInfo.packageError), mPackageInfo.packageError);
            break;
        }

        mPersistentStore.writeBoolean(PACKAGE_UNPACKED_KEY, (mPackageInfo.packageError == Error.ERROR_OK));
        mPersistentStore.writeBoolean(PACKAGE_MCPU_READY_KEY, mPackageInfo.isMCPUUpdateReady);
        mPersistentStore.writeBoolean(PACKAGE_VCPU_READY_KEY, mPackageInfo.isVCPUUpdateReady);
        mPersistentStore.writeBoolean(PACKAGE_SXM_UPDATE_PRESENT_KEY, mPackageInfo.isSXMUpdatePresent);
    }

    public boolean isVCPUunpacked() {
        return (mPersistentStore.readBoolean(PACKAGE_UNPACKED_KEY, false) &&
                mPersistentStore.readBoolean(PACKAGE_VCPU_READY_KEY, false));
    }

    public boolean isMCPUunpacked() {
        return (mPersistentStore.readBoolean(PACKAGE_UNPACKED_KEY, false) &&
                mPersistentStore.readBoolean(PACKAGE_MCPU_READY_KEY, false));
    }

    public boolean isSXMUpdatePresent() {
        return (mPersistentStore.readBoolean(PACKAGE_UNPACKED_KEY, false) &&
                mPersistentStore.readBoolean(PACKAGE_SXM_UPDATE_PRESENT_KEY, false));
    }

    public void printDataVersion(boolean afterUpdate) {
        String updatePhase = afterUpdate ? "after" : "before";
        BootControl bootService = new BootControl();
        bootService.getCurrentSlot();

        PartNumberVersion mcpuSlotAVersion = MelcoPL.readSoftwareVersion(MelcoPL.SW_PN_MCPU_A);
        PartNumberVersion mcpuSlotBVersion = MelcoPL.readSoftwareVersion(MelcoPL.SW_PN_MCPU_B);
        PartNumberVersion vcpuVersion = MelcoPL.readSoftwareVersion(MelcoPL.SW_PN_VCPU);
        PackageVersion packageVersion = MelcoPL.readPackageVersion();

        CommonLog.d(LibOtaCommonLog.LogID.PH_VCPU_VERSION,
                updatePhase + " update: " + (vcpuVersion == null ? "null" : vcpuVersion.getDisplayableString()));
        CommonLog.d(LibOtaCommonLog.LogID.PH_SLOT_MCPU_VERSION, BootControl.SLOT_A,
                updatePhase + " update: " + (mcpuSlotAVersion == null ? "null" : mcpuSlotAVersion.getDisplayableString()));
        CommonLog.d(LibOtaCommonLog.LogID.PH_SLOT_MCPU_VERSION, BootControl.SLOT_B,
                updatePhase + " update: " + (mcpuSlotBVersion == null ? "null" : mcpuSlotBVersion.getDisplayableString()));
        CommonLog.d(LibOtaCommonLog.LogID.PH_PACKAGE_VERSION,
                updatePhase + " update: " + (packageVersion == null ? "null" : packageVersion.getDisplayableString()));
    }

    public PackageVersionInfo getPackageInfo() {
        return mPackageInfo;
    }

    public void resetPackageInfo() {
        mPersistentStore.remove(PACKAGE_VERSION_INFO_KEY);
        mPersistentStore.remove(PACKAGE_UNPACKED_KEY);
        mPersistentStore.remove(PACKAGE_MCPU_READY_KEY);
        mPersistentStore.remove(PACKAGE_VCPU_READY_KEY);
        mPersistentStore.remove(PACKAGE_SXM_UPDATE_PRESENT_KEY);
    }
}
