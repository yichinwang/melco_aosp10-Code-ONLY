/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    ProjectionAvailableManager.java
/// @brief    Projection Available Manager.
/// @details  Projection function (WiredCP/WiredAA/WirelessCP/WirelessAA/CL) can enable Manager.
/// @version 1.0
/// @author  xiaoyu-wang
/// @date    2018-07-07
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME                DESCRIPTION
/// 2019-02-11          xiaoyu-wang         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle;

import java.io.Serializable;

/**
 * Projection Bean.
 */
public class ProjectionBean implements Serializable {

    /**
     * The serial version uid (Fixed writing) .
     */
    private static final long serialVersionUID = 1L;

    /**
     * The wire Android auto enable flag.
     */
    private boolean mIsAapWireEnable = false;

    /**
     * The wireless Android auto enable flag.
     */
    private boolean mIsAapWirelessEnable = false;

    /**
     * The wire Carplay enable flag.
     */
    private boolean mIsCpWireEnable = false;

    /**
     * The wireless Carplay enable flag.
     */
    private boolean mIsCpWirelessEnable = false;

    /**
     * The wire CarLife enable flag.
     */
    private boolean mIsClWireEnable = false;

    /**
     * The iPod enable flag.
     */
    private boolean mIsIpodEnable = false;

    /**
     * Check the wire Android auto enable.
     *
     * @return true enable, false disable.
     */
    public boolean isAapWireEnable() {
        return mIsAapWireEnable;
    }

    /**
     * Check the wireless Android auto enable.
     *
     * @return true enable, false disable.
     */
    public boolean isAapWirelessEnable() {
        return mIsAapWirelessEnable;
    }

    /**
     * Check the wire Carplay enable.
     *
     * @return true enable, false disable.
     */
    public boolean isCpWireEnable() {
        return mIsCpWireEnable;
    }

    /**
     * Check the wireless Carplay enable.
     *
     * @return true enable, false disable.
     */
    public boolean isCpWirelessEnable() {
        return mIsCpWirelessEnable;
    }

    /**
     * Check the wire CarLife enable.
     *
     * @return true enable, false disable.
     */
    public boolean isClWireEnable() {
        return mIsClWireEnable;
    }

    /**
     * Check the wire iPod enable.
     *
     * @return true enable, false disable.
     */
    public boolean isIpodEnable() {
        return mIsIpodEnable;
    }

    /**
     * Set the wire Android auto enable flag.
     *
     * @param enable
     *            enable true enable, false disable.
     */
    public void setAapWireEnable(boolean enable) {
        mIsAapWireEnable = enable;
    }

    /**
     * Set the wireless Android auto enable flag.
     *
     * @param enable
     *            enable true enable, false disable.
     */
    public void setAapWirelessEnable(boolean enable) {
        mIsAapWirelessEnable = enable;
    }

    /**
     * Set the wire Carplay enable flag.
     *
     * @param enable
     *            enable true enable, false disable.
     */
    public void setCpWireEnable(boolean enable) {
        mIsCpWireEnable = enable;
    }

    /**
     * Set the wireless Carplay enable flag.
     *
     * @param enable
     *            enable true enable, false disable.
     */
    public void setCpWirelessEnable(boolean enable) {
        mIsCpWirelessEnable = enable;
    }

    /**
     * Set the wire Carlife enable flag.
     *
     * @param enable
     *            enable true enable, false disable.
     */
    public void setClWireEnable(boolean enable) {
        mIsClWireEnable = enable;
    }

    /**
     * Set the wire iPod enable flag.
     *
     * @param enable
     *            enable true enable, false disable.
     */
    public void setIpodEnable(boolean enable) {
        mIsIpodEnable = enable;
    }

    @Override
    public String toString() {
        StringBuffer sb = new StringBuffer();
        sb.append("Bean(")
                .append(mIsAapWireEnable).append(" ")
                .append(mIsAapWirelessEnable).append(" ")
                .append(mIsCpWireEnable).append(" ")
                .append(mIsCpWirelessEnable).append(" ")
                .append(mIsClWireEnable).append(" ")
                .append(mIsIpodEnable);
        sb.append(")");
        return sb.toString();
    }
}
