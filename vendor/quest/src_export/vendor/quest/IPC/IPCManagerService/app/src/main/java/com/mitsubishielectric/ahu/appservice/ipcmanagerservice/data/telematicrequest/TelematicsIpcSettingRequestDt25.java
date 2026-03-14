/**
 * @file      TelematicsIpcSettingRequestDt25.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to setting status change request for DT25.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    AKASH JAMES
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *       command related to setting status change request for DT25.
 */
public class TelematicsIpcSettingRequestDt25 extends AbstractCommand {
    /**
     * @brief Constructor
     */
    public TelematicsIpcSettingRequestDt25() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_REQUEST);
        super.setSubCmd(VCpuCommands.SUB_CMD_IPC_SETTING2_STATUS_GETTING_REQ_DT25);
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public TelematicsIpcSettingRequestDt25(byte[] data) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_REQUEST);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATIC_FD_1);
        super.setData(data);
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public TelematicsIpcSettingRequestDt25(int settingId, int settingValue, TelematicSettingReq
            telematicSettingReq) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_REQUEST);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATIC_FD_1);
        super.setData(fillData(settingId, settingValue, telematicSettingReq));
        exitLog();
    }


    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte[] : byte array
     * @brief Method to fill the data.
     */
    private byte[] fillData(int settingId, int settingValue, TelematicSettingReq
            telematicSettingReq) {
        entryLog();
        switch (settingId) {
            case IpcManagerConstants.Kind.PARK_SENSE_SIGNAL_VIEW:
                telematicSettingReq.setParkSenseSignalView((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.TSI_OFFSET_KPH:
                telematicSettingReq.setTrafficSignAssistOffsetKph((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.TSI_OFFSET_MPH:
                telematicSettingReq.setTrafficSignAssistOffsetMph((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUX_ONE_POWER_SOURCE:
                telematicSettingReq.setAux1Pwrmd((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUX_TWO_POWER_SOURCE:
                telematicSettingReq.setAux2Pwrmd((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUX_THREE_POWER_SOURCE:
                telematicSettingReq.setAux3Pwrmd((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUX_FOUR_POWER_SOURCE:
                telematicSettingReq.setAux4Pwrmd((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUX_FIVE_POWER_SOURCE:
                telematicSettingReq.setAux5Pwrmd((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUX_SIX_POWER_SOURCE:
                telematicSettingReq.setAux6Pwrmd((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUX_ONE_TYPE:
                telematicSettingReq.setAux1Type((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUX_TWO_TYPE:
                telematicSettingReq.setAux2Type((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUX_THREE_TYPE:
                telematicSettingReq.setAux3Type((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUX_FOUR_TYPE:
                telematicSettingReq.setAux4Type((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUX_FIVE_TYPE:
                telematicSettingReq.setAux5Type((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUX_SIX_TYPE:
                telematicSettingReq.setAux6Type((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUX_ONE_RECALL_LAST_STATE:
                telematicSettingReq.setAux1HlEnbl((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUX_TWO_RECALL_LAST_STATE:
                telematicSettingReq.setAux2HlEnbl((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUX_THREE_RECALL_LAST_STATE:
                telematicSettingReq.setAux3HlEnbl((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUX_FOUR_RECALL_LAST_STATE:
                telematicSettingReq.setAux4HlEnbl((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUX_FIVE_RECALL_LAST_STATE:
                telematicSettingReq.setAux5HlEnbl((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUX_SIX_RECALL_LAST_STATE:
                telematicSettingReq.setAux6HlEnbl((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.REAR_GUIDANCE_LGT_WITH_CARGO_LGT:
                telematicSettingReq.setRearGgtWithCargoLights((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.EPB_SERVICE_MODE:
                telematicSettingReq.setEpbServiceMode((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.TURN_SIGNAL_VIEW:
                telematicSettingReq.setTurnSignalView((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.FUEL_SAVER_DISP:
                telematicSettingReq.setFuelSaverDisplay((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SUSP_DFLT_RIDE_HGHT:
                telematicSettingReq.setDefaultRideHeight((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.STFA_FT_ALERT_PRESS:
                telematicSettingReq.setSelectableTireFillFtAlertPress((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.STFA_RR_ALERT_PRESS:
                telematicSettingReq.setSelectableTireFillRrAlertPress((byte) settingValue);
                break;

            default:
                break;
        }
        return new byte[]{
            telematicSettingReq.getYear1(),
            telematicSettingReq.getYear2(),
            telematicSettingReq.getYear3(),
            telematicSettingReq.getYear4(),
            telematicSettingReq.getMonth1(),
            telematicSettingReq.getMonth2(),
            telematicSettingReq.getDay1(),
            telematicSettingReq.getDay2(),
            telematicSettingReq.getHour1(),
            telematicSettingReq.getHour2(),
            telematicSettingReq.getMinute1(),
            telematicSettingReq.getMinute2(),
            telematicSettingReq.getParkSenseSignalView(),
            telematicSettingReq.getSelectableTireFillFtAlertPress(),
            telematicSettingReq.getSelectableTireFillRrAlertPress(),
            telematicSettingReq.geTrafficSignAssistOffsetKph(),
            telematicSettingReq.getTrafficSignAssistOffsetMph(),
            telematicSettingReq.getAux1Pwrmd(),
            telematicSettingReq.getAux2Pwrmd(),
            telematicSettingReq.getAux3Pwrmd(),
            telematicSettingReq.getAux4Pwrmd(),
            telematicSettingReq.getAux5Pwrmd(),
            telematicSettingReq.getAux6Pwrmd(),
            telematicSettingReq.getAux1Type(),
            telematicSettingReq.getAux2Type(),
            telematicSettingReq.getAux3Type(),
            telematicSettingReq.getAux4Type(),
            telematicSettingReq.getAux5Type(),
            telematicSettingReq.getAux6Type(),
            telematicSettingReq.getAux1HlEnbl(),
            telematicSettingReq.getAux2HlEnbl(),
            telematicSettingReq.getAux3HlEnbl(),
            telematicSettingReq.getAux4HlEnbl(),
            telematicSettingReq.getAux5HlEnbl(),
            telematicSettingReq.getAux6HlEnbl(),
            telematicSettingReq.getRearGgtWithCargoLights(),
            telematicSettingReq.getEpbServiceMode(),
            telematicSettingReq.getTurnSignalView(),
            telematicSettingReq.getFuelSaverDisplay(),
            telematicSettingReq.getDefaultRideHeight(),
        };

    }

}
