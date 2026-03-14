/**
 * @file       PhoneDetailsMessage.java
 * @brief      PhoneDetailsMessage provide the interface to the IPCMangerService
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneStatus;

/**
 * @breif Class to provider the data details.
 */
public class PhoneDetailsMessage extends IpcRequestData {

    /**
     * Serialization id.
     */
    private static final long serialVersionUID = 1;

    /**
     * Variable to store the info code of message;
     */
    private int mInfoCode;

    /**
     * Variable to store the utf text data of message;
     */
    private String mUtfData;

    /**
     * Instance of the Battery level.
     */
    private int mBatteryLevel;

    /**
     * Instance of the ConnectedPhoneId level.
     */
    private int mConnectedPhoneId;

    /**
     * Instance of the IsFavorite level.
     */
    private int mIsFavorite;

    /**
     * Instance of the NetworkId level.
     */
    private int mNetworkId;

    /**
     * Instance of the PowerSignal level.
     */
    private int mPowerSignal;

    /**
     * @brief Default constructor of the class.
     * @param phoneStatus : Phone status.
     * @param infoCode : infoCode contains to Phone status.
     * @param utfText : utfText contains Phone info.
     */

    public PhoneDetailsMessage(PhoneStatus phoneStatus, int infoCode,
                               String utfText) {
        this.mBatteryLevel = phoneStatus.getBatteryLevel();
        this.mConnectedPhoneId = phoneStatus.getConnectedPhoneId();
        this.mIsFavorite = phoneStatus.getFavourite();
        this.mNetworkId = phoneStatus.getNetworkId();
        this.mPowerSignal = phoneStatus.getPowerSignal();
        this.mInfoCode = infoCode;
        this.mUtfData = utfText;
    }

    /**
     * @breif Method to get the Power signal.
     * @return int value.
     */
    public int getBatteryLevel() {
        return mBatteryLevel;
    }

    /**
     * @breif Method to get the Power signal.
     * @return int value.
     */
    public int getConnectedPhoneId() {
        return mConnectedPhoneId;
    }

    /**
     * @breif Method to get the Power signal.
     * @return int value.
     */
    public int getIsFavorite() {
        return mIsFavorite;
    }

    /**
     * @breif Method to get the Power signal.
     * @return int value.
     */
    public int getNetworkId() {
        return mNetworkId;
    }

    /**
     * @breif Method to get the Power signal.
     * @return int value.
     */
    public int getPowerSignal() {
        return mPowerSignal;
    }

    /**
     * @breif Method to get info code.
     * @return int value.
     */
    public int getInfoCode() {
        return mInfoCode;
    }

    /**
     * @breif Method to get utf data.
     * @return String value.
     */
    public String getUtfData() {
        return mUtfData;
    }
}
