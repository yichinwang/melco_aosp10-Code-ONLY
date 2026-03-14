/**
 * @file      TelematicsNavigationRequest.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to navigation status change request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to format thee given request data to the required format for Cpu-cum.
 */
public class TelematicsNavigationRequest extends AbstractCommand {

    /**
     * @brief Parameterized constructor.
     * @param in : Parcel type.
     */
    protected TelematicsNavigationRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    TelematicsNavigationRequest(byte direction, TurnByTurnInfoMessage turnByTurnInfoMessage, boolean vehicleModel) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_NAVIGATION_FUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_NAVIGATION_REQ);
        super.setData(fillData(new TelematicNavigationReqData(direction, turnByTurnInfoMessage, vehicleModel)));
        exitLog();

    }

    /**
     * @brief Parameterized constructor
     */
    TelematicsNavigationRequest(byte direction, String vehicleType) {
        entryLog();
        if (vehicleType.equalsIgnoreCase(IpcServiceManagerConstants.VehicleModel.CHEROKEE)
            || vehicleType.equalsIgnoreCase(IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25)) {
            super.setCmd(VCpuCommands.CMD_NAVIGATION_FUNC);
            super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_NAVIGATION_REQ_CHEROKEE);
            super.setData(fillDataForCherokee(direction));
        } else {
            TraceLog.log("Vehicle is not cherokee");
        }
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    TelematicsNavigationRequest(TurnByTurnInfoMessage turnByTurnInfoMessage) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_NAVIGATION_FUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_NAVIGATION_REQ);
        super.setData(fillDataForTurnByTurn(new TelematicNavigationTbtReqData(turnByTurnInfoMessage)));

        exitLog();
    }

    /**
     * @brief Method to fill the data.
     * @param direction : telematic navigation request data.
     * @return byte[]:byte array
     */
    private byte[] fillDataForCherokee(byte direction) {

        entryLog();
        byte[] navigationData = new byte[]{direction};
        exitLog();
        return navigationData;
    }

    /**
     * @brief Method to fill the data.
     * @param telematicNavigationReqData : telematic navigation request data.
     * @return byte[]:byte array
     */
    private byte[] fillData(TelematicNavigationReqData telematicNavigationReqData) {

        entryLog();
        byte[] navigationData = new byte[]{

                telematicNavigationReqData.getDistanceToTurn1(),
                telematicNavigationReqData.getDistanceToTurn2(),

                telematicNavigationReqData.getTelematicNavData3(),
                telematicNavigationReqData.getDirection(),
                telematicNavigationReqData.getTelematicNavData5() };

        exitLog();
        return navigationData;
    }

    /**
     * @param telematicNavigationReqData : telematic navigation request data.
     * @return byte[]:byte array
     * @brief Method to fill the data for Turn By Turn
     */
    private byte[] fillDataForTurnByTurn(TelematicNavigationTbtReqData telematicNavigationReqData) {

        entryLog();
        byte[] navigationData = new byte[]{

                telematicNavigationReqData.getDistToTurnBinaryValueData1(),
                telematicNavigationReqData.getDistToTurnBinaryValuData2(),
                telematicNavigationReqData.getTelematicNavTbtData3(),
                telematicNavigationReqData.getTelematicNavTbtData4(),
                telematicNavigationReqData.getTelematicNavTbtData5()};
        exitLog();
        return navigationData;
    }
}
