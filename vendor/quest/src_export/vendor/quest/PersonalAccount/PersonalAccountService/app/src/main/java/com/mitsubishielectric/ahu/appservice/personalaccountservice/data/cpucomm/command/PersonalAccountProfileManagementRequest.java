
/**
 * @file        RecallDriverDataRequest.java
 * @brief       This RecallDriverDataRequest class is set driver memory seat request.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.command;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.NOT_ACTIVE_REQUEST;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountCpuCommands;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.AbstractCommand;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;



/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 * @brief command related to Recall Driver Data Request.
 */
public class PersonalAccountProfileManagementRequest extends AbstractCommand {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    public PersonalAccountProfileManagementRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     * @param operation : denotes which operation is done
     */
    public PersonalAccountProfileManagementRequest(int operation, int value, int vehicleModel) {
        super.setCmd(PersonalAccountCpuCommands.CMD_PERSONAL_ACCOUNT_DATA_CHANGE_REQ);
        super.setSubCmd(PersonalAccountCpuCommands.SUB_CMD_PERSONAL_ACCOUNT_PROFILE_MANAGEMENT_REQUEST);
        byte[] seatData = null;
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_APP_MANAGER_PROFILE_MANAGEMENT_REQUEST_VEHICLE_MODEL, vehicleModel);
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_APP_MANAGER_PROFILE_MANAGEMENT_REQUEST_VALUE, value);
        if (vehicleModel == PersonalAccountConstants.VehicleModel.BEV
                || vehicleModel == PersonalAccountConstants.VehicleModel.COMPASS
                || vehicleModel == PersonalAccountConstants.VehicleModel.PRO_MASTER) {
            seatData = new byte[2];
            switch (operation) {
                case 0: // Radio_Profile_Request
                    seatData[0] = (byte) value; //value
                    seatData[1] = NOT_ACTIVE_REQUEST;
                    break;
                case 1:// Radio_Delete_Request
                    seatData[0] = NOT_ACTIVE_REQUEST;
                    seatData[1] = (byte) value; //value
                    break;

                default:
                    seatData[0] = NOT_ACTIVE_REQUEST;
                    seatData[1] = NOT_ACTIVE_REQUEST;
                    break;
            }

        } else if (vehicleModel == PersonalAccountConstants.VehicleModel.G_CHEROKEE
                || vehicleModel == PersonalAccountConstants.VehicleModel.DT25) {
            seatData = new byte[4];
            switch (operation) {
                case 0: // Radio_Profile_Request
                    seatData[0] = (byte) value; //value
                    seatData[1] = NOT_ACTIVE_REQUEST;
                    seatData[2] = (byte) value;
                    seatData[3] = NOT_ACTIVE_REQUEST;
                    break;
                case 1:// Radio_Delete_Request
                    seatData[0] = NOT_ACTIVE_REQUEST;
                    seatData[1] = (byte) value; //value
                    seatData[2] = NOT_ACTIVE_REQUEST; //value
                    seatData[3] = (byte) value; //value
                    break;

                default:
                    seatData[0] = NOT_ACTIVE_REQUEST;
                    seatData[1] = NOT_ACTIVE_REQUEST;
                    seatData[2] = NOT_ACTIVE_REQUEST;
                    seatData[3] = NOT_ACTIVE_REQUEST;
                    break;
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_APP_MANAGER_PROFILE_MANAGEMENT_REQUEST);
        }
        super.setData(seatData);
    }
}
