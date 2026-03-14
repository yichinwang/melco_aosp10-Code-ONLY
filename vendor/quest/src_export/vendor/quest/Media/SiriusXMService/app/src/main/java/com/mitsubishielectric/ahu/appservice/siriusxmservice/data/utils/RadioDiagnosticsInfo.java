/**
 * @file      RadioDiagnosticsInfo.java
 * @brief     This is the Radio Diagnostics information class for siriusxm service
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CapabilityInfo;

/**
 * @brief This class is for Radio Diagnostic information for SiriusXmService
 */
public class RadioDiagnosticsInfo {

    /**
     * Variable to set mode type id.
     */
    private String mModeTypeId;

    /**
     * Varable to set mode hw rev.
     */
    private String mModHwRev;

    /**
     * Variable to set mod sw rev.
     */
    private String mModSwRev;

    /**
     * Variable to set sxi rev.
     */
    private String mSxiRev;

    /**
     * Variable to set bbrev.
     */
    private String mBbRev;

    /**
     * Variable to set hdecrev.
     */
    private String mHdecRev;

    /**
     * Variable to set RfRev.
     */
    private String mRfRev;

    /**
     * Variable to set CapabilityInfo.
     */
    private CapabilityInfo mCapabilityInfo;

    /**
     * @brief  Method to get mode type id.
     * @return String : Mode type Id.
     */
    public String getModeTypeId() {
        return mModeTypeId;
    }

    /**
     * @brief Method to set mode type id.
     * @param modeTypeId : Mode type Id.
     */
    public void setModeTypeId(String modeTypeId) {
        mModeTypeId = modeTypeId;
    }

    /**
     * @brief  Method to get modeHwRev.
     * @return String : Returns modHwRev.
     */
    public String getModHwRev() {
        return mModHwRev;
    }

    /**
     * @brief Method to set modHwRev.
     * @param modHwRev : ModHwRev.
     */
    public void setModHwRev(String modHwRev) {
        mModHwRev = modHwRev;
    }

    /**
     * @brief Method to get modSwRev.
     * @return String : modSwRev.
     */
    public String getModSwRev() {
        return mModSwRev;
    }

    /**
     * Qbrief Method to set modSwRev.
     * @param modSwRev : modeSwRev.
     */
    public void setModSwRev(String modSwRev) {
        mModSwRev = modSwRev;
    }

    /**
     * @brief Method to get sxiRev.
     * @return String : Returns sxiRev.
     */
    public String getSxiRev() {
        return mSxiRev;
    }

    /**
     * @brief Method to set sxiRev.
     * @param sxiRev : sxiRev.
     */
    public void setSxiRev(String sxiRev) {
        mSxiRev = sxiRev;
    }

    /**
     * @brief Method to get bbRev.
     * @return String : Returns bbRev.
     */
    public String getBbRev() {
        return mBbRev;
    }

    /**
     * @brief Method to set bbRev.
     * @param bbRev : bbRev.
     */
    public void setBbRev(String bbRev) {
        mBbRev = bbRev;
    }

    /**
     * @brief Method to get hhdecRev.
     * @return String : Returns hdecRev.
     */
    public String getHdecRev() {
        return mHdecRev;
    }

    /**
     * @brief Method to set hdecRev.
     * @param hdecRev : hdecRev.
     */
    public void setHdecRev(String hdecRev) {
        mHdecRev = hdecRev;
    }

    /**
     * @brief Method to get rfRev.
     * @return String : Return rfRev.
     */
    public String getRfRev() {
        return mRfRev;
    }

    /**
     * @brief Method to set rfRev.
     * @param rfRev : rfRev.
     */
    public void setRfRev(String rfRev) {
        mRfRev = rfRev;
    }

    /**
     * @brief Method to get capability information.
     * @return CapabilityInfo :  Returns instance of CapabilityInfo.
     */
    public CapabilityInfo getCapabilityInfo() {
        return mCapabilityInfo;
    }

    /**
     * @brief Method to set capability information.
     * @param capabilityInfo : Instance of CapabilityInfo.
     */
    public void setCapabilityInfo(CapabilityInfo capabilityInfo) {
        mCapabilityInfo = capabilityInfo;
    }
}
