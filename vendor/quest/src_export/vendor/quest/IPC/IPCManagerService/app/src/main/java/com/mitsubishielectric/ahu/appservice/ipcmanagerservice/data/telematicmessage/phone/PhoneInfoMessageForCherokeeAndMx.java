/**
 * @file       PhoneInfoMessageForCherokeeAndMx.java
 * @brief      PhoneInfoMessageForCherokeeAndMx provide the interface to the IPCMangerService
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneData;

/**
 * @breif Class to provider the data details.
 */
public class PhoneInfoMessageForCherokeeAndMx extends IpcRequestData {

    /**
     * Serialization id.
     */
    private static final long serialVersionUID = 1;

    /**
     *Variable to store the First message data.
     */
    private transient PhoneData mPhoneData1;

    /**
     *Variable to store the Second message data.
     */
    private transient PhoneData mPhoneData2;

    /**
     *Variable to store the Third message data.
     */
    private transient PhoneData mPhoneData3;

    /**
     * @brief Default constructor.
     */
    public PhoneInfoMessageForCherokeeAndMx(PhoneData phoneData1, PhoneData phoneData2,
                                            PhoneData phoneData3) {
        this.mPhoneData1 = phoneData1;
        this.mPhoneData2 = phoneData2;
        this.mPhoneData3 = phoneData3;
    }

    /**
     * @brief Getter method to get the value of FirstMessage.
     * @return PhoneData : Object of first phone data.
     */
    public PhoneData getPhoneData1() {
        return mPhoneData1;
    }

    /**
     * @brief Getter method to get the value of SecondMessage.
     * @return PhoneData : Object of second phone data.
     */
    public PhoneData getPhoneData2() {
        return mPhoneData2;
    }

    /**
     * @brief Getter method to get the value of ThirdMessage.
     * @return PhoneData : Object of third phone data.
     */
    public PhoneData getPhoneData3() {
        return mPhoneData3;
    }

    @Override
    public String toString() {
        String resultString = "TelematicInfoMessage : ";
        if (mPhoneData1 != null) {
            resultString = resultString + ", mFirstMessage='" + mPhoneData1.toString() + '\'';
        }
        if (mPhoneData2 != null) {
            resultString = resultString + ", mSecondMessage='" + mPhoneData2.toString() + '\'';
        }
        if (mPhoneData3 != null) {
            resultString = resultString + ", mThirdMessage='" + mPhoneData3.toString() + '\'';
        }
        return resultString;
    }
}
