/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.unpacker;

import android.os.SystemProperties;

import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.MCPUVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.PackageVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.PackageVersionFactory;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.VCPUVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class PackageVersionInfo implements Serializable {
    private static final long serialVersionUID = 1L;
    private String TAG = getClass().getSimpleName();
    public boolean isSXMUpdatePresent = false;
    public boolean isEthernetEndpointUpdatePresent = false;

    // Must be set if error occurred during unpacking, verification, or consistency checking
    public int packageError = Error.ERROR_OK;

    // Number of code files required for VCPU update
    private int VCPU_FILES_NUM = 3;

    public boolean isVCPUUpdateReady;
    public boolean isMCPUUpdateReady;
    public boolean isVersionCheckEnabled = true;
    // Package version from the common package header
    public PackageVersion packageVersion;
    // Package version from the MCPU header
    public PackageVersion mcpuPackageVersion;
    // Software_PN_MCPU string from the MCPU header
    public MCPUVersion mcpuSoftware_PN_MCPU;
    // Software_PN_VCPU string from the MCPU header
    public VCPUVersion mcpuSoftware_PN_VCPU;
   // Software_PN_VCPU strings from the VCPU headers
    private List<VCPUVersion> vcpuSoftware_PN_VCPU = new ArrayList(VCPU_FILES_NUM);
    // whatsNewInformation strings from the MCPU header
    public String whatsNewInformation;
    // Format_Version strings from the MCPU header
    public String formatVersion;
    private String mSiriusFilePath;

    public PackageVersion getMcpuPackageVersion() {
        return mcpuPackageVersion;
    }

    public MCPUVersion getMcpuSoftware_PN_MCPU() {
        return mcpuSoftware_PN_MCPU;
    }

    public VCPUVersion getVcpuSoftware_PN_VCPU() {
        VCPUVersion v = mcpuSoftware_PN_VCPU;
        // Check if MCPU header contained VCPU version.
        // Generally MCPU header could not contain VCPU version
        // or MCPU package could not be unpacked at all.
        if (v == null) {
            if (!vcpuSoftware_PN_VCPU.isEmpty()) {
                v = vcpuSoftware_PN_VCPU.get(0);
            }
        }
        return v;
    }

    public void setCommonPackageVersion(PackageHeader ph) {
        packageVersion = PackageVersionFactory.getInstance(ph.packageVersion);
    }

    public void setMCPUPackageVersion(FileSectionMCPU fs) {
        formatVersion = fs.formatVersion;
        mcpuPackageVersion = PackageVersionFactory.getInstance(fs.packageVersion);
        mcpuSoftware_PN_MCPU = new MCPUVersion(fs.software_PN_MCPU);
        mcpuSoftware_PN_VCPU = new VCPUVersion(fs.software_PN_VCPU);
    }

    public void addVCPUPackageVersion(FileSectionVCPU fs) {
        vcpuSoftware_PN_VCPU.add(new VCPUVersion(fs.software_PN_VCPU));
    }

    public void setWhatsNewInformation(FileSectionMCPU fs) {
        whatsNewInformation = fs.whatsNewInformation;
    }

    /**
     * Compare packages versions
     *
     * 1. Check whether “Package Version” in the package header is newer
     *    than the version in VehicleConfig
     * 2. Check whether “Package Version” in the file list of M-CPU is newer
     *    than the version in VehicleConfig
     * 3. Check VCPU data integrity:
     *    VCPU FW version should be same for Data M files list and Data V files list
     * 4. MCPU version from file list of MCPU should be newer than MCPU version stored
     *    in Vehicle configuration.
     * 5. VCPU version from file list of VCPU should be newer than VCPU version stored
     *    in Vehicle configuration.
     *
     * @params values from the vehicle configuration
     */
    public PackageVersionInfo checkUpdateConsistency(PackageVersion currentPackageVersion) {
        isMCPUUpdateReady = mcpuSoftware_PN_MCPU != null;
        isVCPUUpdateReady = mcpuSoftware_PN_VCPU != null;

        packageError = Error.ERROR_OK;

        // Skip rollback protection if it is a forced update
        if (MelcoPL.isForcedUpdate()) {
            // VCPU data integrity check
            if (vcpuSoftware_PN_VCPU.isEmpty()) {
                isVCPUUpdateReady = false;
            }

            return this;
        }

        // Check for update package format version
        if (!isValidFormatVersion()) {
            CommonLog.d(LibOtaCommonLog.LogID.PVI_PRINT_UNPACK_BAD_FORMAT_VERSION);
            isMCPUUpdateReady = false;
            isVCPUUpdateReady = false;
            packageError = Error.ERROR_UNPACK_FORMAT_VERSION;
            return this;
        }

        // Rough package version check
        if (currentPackageVersion.compareTo(packageVersion) > 0) {
            CommonLog.w(LibOtaCommonLog.LogID.PVI_NO_UPDATE,
                    currentPackageVersion.getDisplayableString() + " is greater than " + packageVersion.getDisplayableString());

            isMCPUUpdateReady = false;
            isVCPUUpdateReady = false;
            // Update is not required
            packageError = Error.ERROR_ROLLBACK_LOWER_VERSION;
            return this;
        } else {
            CommonLog.i(LibOtaCommonLog.LogID.GENERAL_STRING, "Current package version is equal or less than new package version. Continue.");
        }

        // Package version check
    if (currentPackageVersion.compareTo(mcpuPackageVersion) > 0) {
        CommonLog.w(LibOtaCommonLog.LogID.PVI_NO_UPDATE,
                currentPackageVersion.getDisplayableString() + " is greater than MCPU version " +
                mcpuPackageVersion.getDisplayableString());
        isMCPUUpdateReady = false;
        isVCPUUpdateReady = false;
        // Update is not required
        packageError = Error.ERROR_ROLLBACK_LOWER_VERSION;
        return this;
    } else {
        CommonLog.i(LibOtaCommonLog.LogID.GENERAL_STRING, "Current MCPU SW version is equal or less than new MCPU SW version. Continue.");
    }

        // VCPU data integrity check
        if (vcpuSoftware_PN_VCPU.isEmpty()) {
            isVCPUUpdateReady = false;
        }

        for (int i = 0; i < vcpuSoftware_PN_VCPU.size(); i++) {
            if (vcpuSoftware_PN_VCPU.get(i).compareTo(mcpuSoftware_PN_VCPU) != 0) {
                CommonLog.w(LibOtaCommonLog.LogID.PVI_VCPU_INTEGRITY_CHECK_ERROR, i,
                        "on " + vcpuSoftware_PN_VCPU.get(i).getDisplayableString() +
                        " against " + mcpuSoftware_PN_VCPU.getDisplayableString());
                isVCPUUpdateReady = false;
                packageError = Error.ERROR_ROLLBACK_INTEGRITY_FAILED;
            } else {
                CommonLog.d(LibOtaCommonLog.LogID.PVI_VCPU_INTEGRITY_CHECK_SUCCESS, i, vcpuSoftware_PN_VCPU.get(i).getDisplayableString());
            }
        }
        return this;
    }

    public void printInfo() {
        CommonLog.d(LibOtaCommonLog.LogID.PVI_PRINT_PACKAGE_VERSION, packageVersion==null?"null":packageVersion.getDisplayableString());
        CommonLog.d(LibOtaCommonLog.LogID.PVI_PRINT_MCPU_PACKAGE_VERSION, mcpuPackageVersion==null?"null":mcpuPackageVersion.getDisplayableString());
        CommonLog.d(LibOtaCommonLog.LogID.PVI_PRINT_MCPU_PN_MCPU, mcpuSoftware_PN_MCPU==null?"null":mcpuSoftware_PN_MCPU.getDisplayableString());
        CommonLog.d(LibOtaCommonLog.LogID.PVI_PRINT_MCPU_PN_VCPU, mcpuSoftware_PN_VCPU==null?"null":mcpuSoftware_PN_VCPU.getDisplayableString());
        for (int i = 0; i < vcpuSoftware_PN_VCPU.size(); i++) {
            CommonLog.d(LibOtaCommonLog.LogID.PVI_PRINT_VCPU_PN_VCPU, i, vcpuSoftware_PN_VCPU.get(i)==null?"null":vcpuSoftware_PN_VCPU.get(i).getDisplayableString());
        }
        CommonLog.d(LibOtaCommonLog.LogID.PVI_PRINT_PACKAGE_ERROR, packageError);
        CommonLog.d(LibOtaCommonLog.LogID.PVI_PRINT_IS_VCPU_UPDATE_READY, (isVCPUUpdateReady) ? 1 : 0);
        CommonLog.d(LibOtaCommonLog.LogID.PVI_PRINT_IS_MCPU_UPDATE_READY, (isMCPUUpdateReady) ? 1 : 0);
        CommonLog.d(LibOtaCommonLog.LogID.PVI_PRINT_IS_FORCED_UPDATE, (MelcoPL.isForcedUpdate()) ? 1 : 0);
    }

    public void disableFormatVersionCheck() {
        isVersionCheckEnabled = false;
    }

    private boolean isValidFormatVersion() {
        if (isVersionCheckEnabled == false) {
            return true;
        }
        if (formatVersion == null || !formatVersion.equals(getCurrentFormatVersion())) {
            return false;
        }
        return true;
    }

    /*
     * Get current build's format version value
     *
     * Available values are:
     *   VUPFMT01 - non secure build
     *   VUPFMT02 - secure build
     */
    private String getCurrentFormatVersion() {
        return SystemProperties.get("ro.vendor.build.format.version").trim();
    }

    public String getSiriusFilePath() {
        return mSiriusFilePath;
    }

    public void setSiriusXMFilePath(String siriusFilePath) {
        mSiriusFilePath = siriusFilePath;
    }
}
