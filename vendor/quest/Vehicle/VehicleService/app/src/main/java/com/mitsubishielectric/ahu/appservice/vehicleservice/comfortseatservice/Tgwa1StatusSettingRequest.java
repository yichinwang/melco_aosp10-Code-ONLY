/**
 * @file       Tgwa1StatusSettingRequest.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to generate
 *             command to get TGW_A1 Status Setting Request
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author     Dhanya T
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *          command related to setting status change request.
 */
public class Tgwa1StatusSettingRequest extends AbstractCommand {

    /**
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    protected Tgwa1StatusSettingRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor
     */
    public Tgwa1StatusSettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TGW_A1_STATUS_SETTING_REQUEST);
        exitLog();
    }

    /**
     * @param tgwa1StatusReq : Tgw_A1 Status req object.
     * @brief Method to assign the request data.
     */
    public void assignRequestData(Tgwa1StatusReq tgwa1StatusReq) {
        entryLog();
        super.setData(setRequestData(tgwa1StatusReq));
        exitLog();
    }

    /**
     * @param tgwa1StatusReq : request data.
     * @return byte[] : byte array
     * @brief Method to fill the data.
     */
    private byte[] setRequestData(Tgwa1StatusReq tgwa1StatusReq) {

        entryLog();
        byte[] climateSettingData = new byte[]{

                tgwa1StatusReq.getHeatedSeatFl(),
                tgwa1StatusReq.getHeatedSeatFr(),
                tgwa1StatusReq.getVentedSeatFl(),
                tgwa1StatusReq.getVentedSeatFr(),
                tgwa1StatusReq.getHeatedSteeringWheel(),
                tgwa1StatusReq.getThirdHeadRestReq(),
        };

        exitLog();
        return climateSettingData;
    }
}
