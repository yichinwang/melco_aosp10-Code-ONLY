/**
 * @file       CbcI4StatusRequest.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to generate
 *             command to get CBC_I4 status Setting.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author     Aswathi
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;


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
        mCfgFeature = SystemSettingServiceConstant.DEFAULT_BYTE_VALUE;
        mCfgStatRq = SystemSettingServiceConstant.DEFAULT_BYTE_VALUE;
        mCfgSet = SystemSettingServiceConstant.DEFAULT_BYTE_VALUE;
    }

    /**
     * @return byte : Value of Cfg Feature.
     * @brief Getter method to get the value of Cfg Feature.
     */
    public byte getCfgFeature() {
        return mCfgFeature;
    }

    /**
     * @param cfgFeature : Value of Cfg Feature.
     * @brief Setter method to set the value of Cfg Feature.
     */
    public void setCfgFeature(byte cfgFeature) {
        this.mCfgFeature = cfgFeature;
    }

    /**
     * @return byte : Value of Cfg Stat Rq.
     * @brief Getter method to get the value of Cfg Stat Rq.
     */
    public byte getCfgStatRq() {
        return mCfgStatRq;
    }

    /**
     * @param cfgStatRq : Value of Cfg Stat Rq.
     * @brief Setter method to set the value of Cfg Stat Rq.
     */
    public void setCfgStatRq(byte cfgStatRq) {
        this.mCfgStatRq = cfgStatRq;
    }

    /**
     * @return byte : Value of Cfg Set.
     * @brief Getter method to get the value of Cfg Set.
     */
    public byte getCfgSet() {
        return mCfgSet;
    }

    /**
     * @param cfgSet : Value of Cfg Set.
     * @brief Setter method to set the value of Cfg Set.
     */
    public void setCfgSet(byte cfgSet) {
        this.mCfgSet = cfgSet;
    }

    /**
     * @param obj : Object of AbstractCommand.
     * @return boolean : Returns true if the objects are equal.
     * @brief This overridden class is to compare the object of this class are equal.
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
     * @return int : Hash value.
     * @brief This method return the hash value of the class object.
     */
    @Override
    public int hashCode() {
        return getResult();
    }

    /**
     * @return : Sum of all property values
     * @breif This method returns sum of all property values
     */
    private int getResult() {
        int result = (int) mCfgFeature + (int) mCfgStatRq + (int) mCfgSet;
        return result;
    }
}
