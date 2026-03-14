/*
 *  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.smm;

public class InsConfirmUi {
    public int mInstallationTime;
    public boolean mIsCritical;
    public String mDpDescription, mDpInfoURL;

    public InsConfirmUi(int installationTime, int isCritical, String dpDescription, String dpInfoURL) {
        mInstallationTime = installationTime;
        mDpDescription = dpDescription;
        mDpInfoURL = dpInfoURL;
        mIsCritical = (isCritical==1);
    }

    @Override
    public String toString() {
        return "DMA_VAR_ESTIMATED_INSTALLATION_TIME: " + mInstallationTime +
                "\nDMA_VAR_SCOMO_CRITICAL: " + mIsCritical +
                "\nDMA_VAR_FUMO_DP_DESCRIPTION: " + mDpDescription +
                "\nDMA_VAR_DP_INFO_URL: " + mDpInfoURL;
    }
}
