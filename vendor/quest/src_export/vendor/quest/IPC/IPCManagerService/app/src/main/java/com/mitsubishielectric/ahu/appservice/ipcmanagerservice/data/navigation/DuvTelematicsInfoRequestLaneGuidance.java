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
public class DuvTelematicsInfoRequestLaneGuidance extends AbstractCommand {

    /**
     * @brief Parameterized constructor.
     * @param in : Parcel type.
     */
    protected DuvTelematicsInfoRequestLaneGuidance(Parcel in) {
        super(in);
    }


    /**
     * @brief Parameterized constructor
     */
    DuvTelematicsInfoRequestLaneGuidance(LaneGuidanceMessage laneGuidanceMessage, Byte navGrpTyp) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_NAVIGATION_FUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_NAVIGATION_INFO_NOT);
        super.setData(fillDataForTurnByTurnLaneGuidance(
                new DuvTelematicNavigationInfoReqLaneGuidanceData(laneGuidanceMessage, navGrpTyp)));
        exitLog();
    }

    /**
     * @brief Method to prepare DuvTelematicsInfoRequestLaneGuidance request
     * @param mTurnByTurnInfoMessage value for mTurnByTurnInfoMessage
     * @param navGrpTyp value for navGrpTyp
     */
    public DuvTelematicsInfoRequestLaneGuidance(TurnByTurnInfoMessage mTurnByTurnInfoMessage,
                                                Byte navGrpTyp) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_NAVIGATION_FUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_NAVIGATION_INFO_REQ);
        super.setData(fillDataForTurnByTurn(
                new DuvTelematicNavigationInfoReqLaneGuidanceData(mTurnByTurnInfoMessage, navGrpTyp)));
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
     * @param duvTelematicNavigationInfoReqLaneGuidanceData : LaneGuidance data.
     * @return byte[]:byte array
     * @brief Method to fill the data for Turn By Turn
     */
    private byte[] fillDataForTurnByTurn(
            DuvTelematicNavigationInfoReqLaneGuidanceData duvTelematicNavigationInfoReqLaneGuidanceData) {

        entryLog();
        byte[] navigationData = new byte[]{
                duvTelematicNavigationInfoReqLaneGuidanceData.getNavGroupDataData1(),
                duvTelematicNavigationInfoReqLaneGuidanceData.getNavTextData(),
        };
        return navigationData;
    }

    /**
     * @brief Method to fill the data for Turn By Turn
     * @param laneGuidanceData : LaneGuidance data.
     * @return byte[]:byte array
     */
    private byte[] fillDataForTurnByTurnLaneGuidance(DuvTelematicNavigationInfoReqLaneGuidanceData laneGuidanceData) {

        entryLog();
        byte[] navigationData = new byte[]{laneGuidanceData.getNavGroupDataData1()};
        byte[] laneGuidanceByteData = concat(navigationData, laneGuidanceData.getNavTextData2());

        exitLog();
        return laneGuidanceByteData;
    }


    /**
     * @param arrays
     * @return
     * @brief Method concat 2 byte arrays
     */
    byte[] concat(byte[]... arrays) {
        // Determine the length of the result array
        int totalLength = 0;
        for (int i = 0; i < arrays.length; i++) {
            totalLength += arrays[i].length;
        }

        // create the result array
        byte[] result = new byte[totalLength];

        // copy the source arrays into the result array
        int currentIndex = 0;
        for (int i = 0; i < arrays.length; i++) {
            System.arraycopy(arrays[i], 0, result, currentIndex, arrays[i].length);
            currentIndex += arrays[i].length;
        }

        return result;
    }
}
