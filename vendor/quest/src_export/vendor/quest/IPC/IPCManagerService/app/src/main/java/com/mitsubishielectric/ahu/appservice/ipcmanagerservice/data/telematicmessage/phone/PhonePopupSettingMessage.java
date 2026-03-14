/**
 * @file      PhonePopupSettingMessage.java
 * @brief     This class is for storing the Phone popup setting status
 *            for telematic request data.
 * @see       RequestQueueManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Shilpy Samaddar
 */


package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;

/**
 *@brief Class contains the current message details.
 */
public class PhonePopupSettingMessage extends IpcRequestData {

    /**
     * Variable to store the info code of message;
     */
    private int mPhonePopupSetting;

    /**
     * @brief Default constructor.
     * @param phonePopupSetting Value of phone popup setting.
     */
    public PhonePopupSettingMessage(int phonePopupSetting) {
        this.mPhonePopupSetting = phonePopupSetting;
    }

    /**
     * @brief Getter method to get the value of phonePopupSetting.
     * @return int : Value of phonePopupSetting.
     */
    public int getPhonePopupSetting() {
        return mPhonePopupSetting;
    }

}
