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

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;

/**
 * @brief Class to format thee given request data to the required format for Cpu-cum.
 */
public class DuvTelematicsNavigationRequest extends AbstractCommand {

    /**
     * @brief Parameterized constructor.
     * @param in : Parcel type.
     */
    protected DuvTelematicsNavigationRequest(Parcel in) {
        super(in);
    }


    /**
     * @brief Parameterized constructor
     */
    public DuvTelematicsNavigationRequest(TurnByTurnInfoMessage turnByTurnInfoMessage,
                                          boolean isCleaNavigation, boolean isLast) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_NAVIGATION_FUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_NAVIGATION_INFO_NOT);
        super.setData(fillDataForTurnByTurn(new DuvTelematicNavigationTbtReqData(
                turnByTurnInfoMessage, isCleaNavigation, isLast)));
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
    private byte[] fillDataForTurnByTurn(DuvTelematicNavigationTbtReqData telematicNavigationReqData) {

        entryLog();
        byte[] navigationData = new byte[]{

                telematicNavigationReqData.getDistToTurnBinaryValueData1(), /*Distance 01- DATA01*/
                telematicNavigationReqData.getDistToTurnBinaryValuData2(), /*Distance 02-  DATA02*/
                telematicNavigationReqData.getTelematicNavTbtData3(), /*Pictogram Id - DATA03*/
                telematicNavigationReqData.getTelematicNavTbtData4(), /*Nav units - DATA04*/
                telematicNavigationReqData.getTelematicNavTbtData5(), /*Nav present  - DATA05*/
                telematicNavigationReqData.getTelematicNavTbtData6(), /*T_by_T_on  - DATA06*/
                telematicNavigationReqData.getTelematicNavTbtData7(), /*TurnComp  - DATA07*/
        };

        exitLog();
        return navigationData;
    }
}
