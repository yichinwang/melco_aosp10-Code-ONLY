/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.hmi;

import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.appservice.ota.common.services.FeatureSet;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.ProgressNormalizer;

public class RegularUpdateHMINotifier implements IHMINotifier {
    private HMIAdapter mHMIAdapter;
    private String mUpdateCategory;
    private int mInstallationTime = MelcoPL.DEFAULT_ESTIMATED_INSTALLATION_TIME;

    public RegularUpdateHMINotifier(HMIAdapter hmiAdapter, String updateCategory) {
        mHMIAdapter = hmiAdapter;
        mUpdateCategory = updateCategory;
    }

    public void setUpProgressNormilizer(PackageInfoHelper packageInfoHelper) {
        if (packageInfoHelper.isMCPUunpacked()) {
            ProgressNormalizer.addProgressSection(EEcuType.MCPU, 0, 60);
        }
        if (packageInfoHelper.isVCPUunpacked()) {
            ProgressNormalizer.addProgressSection(EEcuType.VCPU, 60, 100);
        }
        boolean isSXMUpdateRequired = packageInfoHelper.getPackageInfo().isSXMUpdatePresent &&
                FeatureSet.getInstance().isSXMPresent();

        boolean isEthernetEndpointUpdateRequired = packageInfoHelper.getPackageInfo().isEthernetEndpointUpdatePresent &&
                MelcoPL.isVehicleModelSupportsEndpointUpdate();

        if (isSXMUpdateRequired  && isEthernetEndpointUpdateRequired) {;
            ProgressNormalizer.addProgressSection(EEcuType.SXM, 60, 70);
            ProgressNormalizer.addProgressSection(EEcuType.ENDPOINT, 70, 80);
            ProgressNormalizer.addProgressSection(EEcuType.VCPU, 80, 100);
        } else if (isSXMUpdateRequired && !isEthernetEndpointUpdateRequired) {
            ProgressNormalizer.addProgressSection(EEcuType.SXM, 60, 70);
            ProgressNormalizer.addProgressSection(EEcuType.VCPU, 70, 100);
        } else if (!isSXMUpdateRequired && isEthernetEndpointUpdateRequired) {
            ProgressNormalizer.addProgressSection(EEcuType.ENDPOINT, 60, 70);
            ProgressNormalizer.addProgressSection(EEcuType.VCPU, 70, 100);
        }
    }

    @Override
    public void errorMessageToHMI(String message, int code) {
        Intent intent = new Intent(Const.ACTION_OTA_ERROR_MSG);
        intent.putExtra(Const.EXTRA_OTA_ERROR_INT, code);
        intent.putExtra(Const.EXTRA_OTA_ERROR_STRING, message);
        sendEventToHMI(intent);
    }

    @Override
    public void progressMessageToHMI(int progress, int phase, int attempt) {
        int normalizedProgress = ProgressNormalizer.getProgressForUpdateType(EEcuType.values()[phase], progress);
        Intent intent = new Intent(Const.ACTION_OTA_PROGRESS_MSG);
        intent.putExtra(Const.EXTRA_OTA_PROGRESS_INT, normalizedProgress);
        intent.putExtra(Const.EXTRA_OTA_PHASE_INT, phase);
        intent.putExtra(Const.EXTRA_OTA_ATTEMPT_INT, attempt);
        if (progress > 0) {
            int minRemaining = mInstallationTime - ((mInstallationTime * normalizedProgress) / 100);
            intent.putExtra(Const.EXTRA_OTA_PROGRESS_MIN_INT, minRemaining);
        }
        sendEventToHMI(intent);
    }

    @Override
    public void sendEventToHMI(Intent intent) {
        if (mHMIAdapter != null) {
            intent.addCategory(mUpdateCategory);
            mHMIAdapter.sendEventToHMI(intent);
        }
    }

    @Override
    public void updateCompleteToHMI(String text) {
        Intent intent = new Intent(Const.ACTION_OTA_UPDATE_COMPLETE);
        intent.putExtra(Const.EXTRA_OTA_UPDATE_DESCRIPTION, text);
        sendEventToHMI(intent);
        if (mHMIAdapter != null) {
            mHMIAdapter.unregisterReceiver();
        }
    }

    @Override
    public void updateRebootToHMI() {
        Intent intent = new Intent(Const.ACTION_OTA_REBOOT_REQUEST);
        // Required zero timeout
        intent.putExtra(Const.EXTRA_OTA_TIMEOUT_INT, 0 /* seconds */);
        sendEventToHMI(intent);
    }

    @Override
    public void updateRequestToHMI() {
        Intent intent = new Intent();
        intent.setAction(Const.ACTION_OTA_UPDATE_REQUEST);
        sendEventToHMI(intent);
    }

    @Override
    public void setInstallationTime(int time) {
        mInstallationTime = time;
    }

    @Override
    public void rollBackProgressToHMI(int progress, int code) {
        Intent intent = new Intent(Const.ACTION_OTA_ROLLBACK_ATTEMPT);
        intent.putExtra(Const.EXTRA_OTA_PROGRESS_INT, progress);
        intent.putExtra(Const.EXTRA_OTA_ERROR_INT, code);
        sendEventToHMI(intent);
    }
}
