/**
 * @file       PhoneBrowsingDetailsMessage.java
 * @brief      PhoneBrowsingDetailsMessage provide the interface to the IPCMangerService
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.browsing;

import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneStatus;

import java.util.List;

/**
 * @breif Class to provider the data details.
 */
public class PhoneBrowsingDetailsMessage extends BrowsingTelematicInfoMessage {

    /**
     * Serialization id.
     */
    private static final long serialVersionUID = 1;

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
     * @brief Default constructor.
     * @param phoneStatus : Phone status.
     * @param infoCode : infoCode contains to Phone status.
     * @param callListItems : Contain call list.
     */
    public PhoneBrowsingDetailsMessage(PhoneStatus phoneStatus, int infoCode, List<CallListItem> callListItems) {
        super(infoCode, callListItems);
        this.mBatteryLevel = phoneStatus.getBatteryLevel();
        this.mConnectedPhoneId = phoneStatus.getConnectedPhoneId();
        this.mIsFavorite = phoneStatus.getFavourite();
        this.mNetworkId = phoneStatus.getNetworkId();
        this.mPowerSignal = phoneStatus.getPowerSignal();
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
}
