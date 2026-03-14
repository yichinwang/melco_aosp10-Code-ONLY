/**
 * @file      CfgRqSettingRequest.java
 * @brief     This class is the structure for CFG_RQ setting request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Swarna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;

/**
 * @brief This class is the structure for CFG_RQ setting request.
 */
public class CfgRqSettingReq {

    /**
     * Variable to store the value of Cfg Feature.
     */
    private byte mCfgFeature;

    /**
     * Variable to store the value of Cfg Stat Rq.
     */
    private byte mCfgStatRq;

    /**
     * Variable to store the value of Cfg Set.
     */
    private byte mCfgSet;

    /**
     * Default Constructor.
     */
    public CfgRqSettingReq() {
        mCfgFeature = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mCfgStatRq = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mCfgSet = VsmServiceConstants.DEFAULT_BYTE_VALUE;
    }

    /**
     * @brief Getter method to get the value of Cfg Feature.
     * @return byte : Value of Cfg Feature.
     */
    public byte getCfgFeature() {
        return mCfgFeature;
    }

    /**
     * @brief Setter method to set the value of Cfg Feature.
     * @param  cfgFeature : Value of Cfg Feature.
     */
    public void setCfgFeature(byte cfgFeature) {
        this.mCfgFeature = cfgFeature;
    }

    /**
     * @brief Getter method to get the value of Cfg Stat Rq.
     * @return byte : Value of Cfg Stat Rq.
     */
    public byte getCfgStatRq() {
        return mCfgStatRq;
    }

    /**
     * @brief Setter method to set the value of Cfg Stat Rq.
     * @param  cfgStatRq : Value of Cfg Stat Rq.
     */
    public void setCfgStatRq(byte cfgStatRq) {
        this.mCfgStatRq = cfgStatRq;
    }

    /**
     * @brief Getter method to get the value of Cfg Set.
     * @return byte : Value of Cfg Set.
     */
    public byte getCfgSet() {
        return mCfgSet;
    }

    /**
     * @brief Setter method to set the value of Cfg Set.
     * @param  cfgSet : Value of Cfg Set.
     */
    public void setCfgSet(byte cfgSet) {
        this.mCfgSet = cfgSet;
    }

    /**
     * @brief This overridden class is to compare the object of this class are equal.
     * @param obj : Object of AbstractCommand.
     * @return boolean : Returns true if the objects are equal.
     */
    @Override
    public boolean equals(Object obj) {
        boolean equalCheck = false;
        if (obj != null) {
            if (obj.getClass() == this.getClass()) {
                CfgRqSettingReq cfgRqSettingReq = (CfgRqSettingReq) obj;
                if (mCfgFeature == cfgRqSettingReq.mCfgFeature
                        && mCfgStatRq == cfgRqSettingReq.mCfgStatRq
                        && mCfgSet == cfgRqSettingReq.mCfgSet) {
                    equalCheck = true;
                }
            }
        }
        return equalCheck;
    }

    /**
     * @brief This method return the hash value of the class object.
     * @return int : Hash value.
     */
    @Override
    public int hashCode() {
        return getResult();
    }

    /**
     * @breif This method returns sum of all property values
     * @return : Sum of all property values
     */
    private int getResult() {
        int result = (int) mCfgFeature + (int) mCfgStatRq + (int) mCfgSet;
        return result;
    }
}