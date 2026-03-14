
/**
 * @file        RecallDriverDataRequest.java
 * @brief       This RecallDriverDataRequest class is set driver memory seat request.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.command;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ACTIVE_REQUEST;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.NOT_ACTIVE_REQUEST;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountCpuCommands;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.AbstractCommand;


/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 * @brief command related to PersonalAccountDataChangeRequest
 */
public class PersonalAccountDataChangeRequest extends AbstractCommand {

    /**
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    public PersonalAccountDataChangeRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     * @param operation : denotes which operation is done
     * @param geolocationValue : active or not active value of geolocation
     */
    public PersonalAccountDataChangeRequest(int operation, int geolocationValue) {
        super.setCmd(PersonalAccountCpuCommands.CMD_PERSONAL_ACCOUNT_DATA_CHANGE_REQ);
        super.setSubCmd(PersonalAccountCpuCommands.SUB_CMD_PERSONAL_ACCOUNT_DATA_CHANGE_REQUEST);
        byte[] seatData = new byte[4];
        switch (operation) {
            case 0: // RestoreDefaultSetting
                seatData[0] = NOT_ACTIVE_REQUEST;
                seatData[1] = (byte) geolocationValue;
                seatData[2] = NOT_ACTIVE_REQUEST;
                seatData[3] = ACTIVE_REQUEST;
                break;
            case 1:// ClearPersonalData
                seatData[0] = ACTIVE_REQUEST;
                seatData[1] = (byte) geolocationValue;
                seatData[2] = NOT_ACTIVE_REQUEST;
                seatData[3] = NOT_ACTIVE_REQUEST;
                break;

            default:
                seatData[0] = NOT_ACTIVE_REQUEST;
                seatData[1] = (byte) geolocationValue;
                seatData[2] = NOT_ACTIVE_REQUEST;
                seatData[3] = NOT_ACTIVE_REQUEST;
                break;
        }
        super.setData(seatData);
    }
}
