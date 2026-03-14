/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.smm;

public class DlConfirmUi {
    public int mTriggerMode, mIsSilent, mIsPostponeEnabled;
    public String mDpSizeMulti, mDpVendor, mDpDescription, mDpX, mDpInfoURL, mDpInstallParam;
    public String mDpUiInfo, mDpEnvType, mDpObjectId, mDpObjectVersion, mDpName;
    public String mInstanceVar, mCampaignName, mCampaignDescription;
    public long mDpSizeTotal;

    public DlConfirmUi(int triggerMode, int isSilent, int isPostponeEnabled, String dpSizeMulti,
                       String dpVendor, String dpDescription, String dpX, String dpInfoURL,
                       String dpInstallParam, String dpUiInfo, String dpEnvType, String dpObjectId,
                       String dpObjectVersion, String dpName, String instanceVar, String campaignName,
                       String campaignDescription, long dpSizeTotal) {
        mTriggerMode = triggerMode;
        mIsSilent = isSilent;
        mIsPostponeEnabled = isPostponeEnabled;
        mDpSizeMulti = dpSizeMulti;
        mDpVendor = dpVendor;
        mDpDescription = dpDescription;
        mDpX = dpX;
        mDpInfoURL = dpInfoURL;
        mDpInstallParam = dpInstallParam;
        mDpUiInfo = dpUiInfo;
        mDpEnvType = dpEnvType;
        mDpObjectId = dpObjectId;
        mDpObjectVersion = dpObjectVersion;
        mDpName = dpName;
        mInstanceVar = instanceVar;
        mCampaignName = campaignName;
        mCampaignDescription = campaignDescription;
        mDpSizeTotal = dpSizeTotal;
    }

    public String getDescription_DMA_VAR_SCOMO_TRIGGER_MODE() {
        switch (mTriggerMode) {
        case 0: return "Server-initiated: " + mTriggerMode;
        case 1: return "Device-initiated: " + mTriggerMode;
        case 3: return "User-initiated: " + mTriggerMode;
        default: return "Unknown value: " + mTriggerMode;
        }
    }

    @Override
    public String toString() {
        return "DMA_VAR_SCOMO_TRIGGER_MODE: " + getDescription_DMA_VAR_SCOMO_TRIGGER_MODE() +
                "\nDMA_VAR_SCOMO_ISSILENT: " + mIsSilent +
                "\nDMA_VAR_IS_POSTPONE_ENABLED: " + mIsPostponeEnabled +
                "\nDMA_VAR_DP_SIZE_MULTI: " + mDpSizeMulti +
                "\nDMA_VAR_FUMO_DP_VENDOR: " + mDpVendor +
                "\nDMA_VAR_FUMO_DP_DESCRIPTION: " + mDpDescription +
                "\nDMA_VAR_SCOMO_DP_X: " + mDpX +
                "\nDMA_VAR_DP_INFO_URL: " + mDpInfoURL +
                "\nDMA_VAR_CAMPAIGN_NAME: " + mCampaignName +
                "\nDMA_VAR_CAMPAIGN_DESCRIPTION: " + mCampaignDescription +
                "\nDMA_VAR_DP_UI_INFO: " + mDpUiInfo +
                "\nDMA_VAR_DP_ENV_TYPE: " + mDpEnvType +
                "\nDMA_VAR_DP_OBJECT_ID: " + mDpObjectId +
                "\nDMA_VAR_DP_OBJECT_VERSION: " + mDpObjectVersion +
                "\nDMA_VAR_FUMO_DP_NAME: " + mDpName +
                "\nINSTANCE_VAR: " + mInstanceVar +
                "\nDMA_VAR_DP_INSTALL_PARAM: " + mDpInstallParam;
    }
}
