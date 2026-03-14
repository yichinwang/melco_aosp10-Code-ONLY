/**
 * @file      TelematicIpcSetting3Request.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to telematic vehicle setting3 request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Devaraju
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;


/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *        generate command related to telematic vehicle setting3 request.
 */
public class TelematicIpcSetting3Request extends AbstractCommand {


    /**
     * Default Constructor.
     */
    public TelematicIpcSetting3Request() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_REQUEST);
        super.setSubCmd(VCpuCommands.SUB_CMD_IPC_VEHICLE_SETTING3_STATUS_GETTING_REQ);
        super.setData(data);
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public TelematicIpcSetting3Request(byte[] data) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_REQUEST);
        super.setSubCmd(VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        super.setData(data);
        exitLog();
    }

    /**
     * @brief Parameterized constructor.
     */
    public TelematicIpcSetting3Request(int settingId, int settingValue, TelematicSettingReq
            telematicSettingReq) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_REQUEST);
        super.setSubCmd(VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        super.setData(fillData(settingId, settingValue, telematicSettingReq));
        exitLog();
    }

    /**
     * @brief Method to fill the data.
     * @param settingId : setting id.
     * @param settingValue : property value.
     * @return byte[] : byte array
     */
    private byte[] fillData(int settingId, int settingValue, TelematicSettingReq
            telematicSettingReq) {
        entryLog();
        switch (settingId) {
            case IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK:
                telematicSettingReq.setSoundHornLockUnlock((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.HEATED_SEAT_FL_STATUS:
                telematicSettingReq.setHeatedSeatFlStatus((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.HEATED_SEAT_FR_STATUS:
                telematicSettingReq.setHeatedSeatFrStatus((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.VENTED_SEAT_FL_STATUS:
                telematicSettingReq.setVentedSeatFlStatus((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.VENTED_SEAT_FR_STATUS:
                telematicSettingReq.setVentedSeatFrStatus((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.HEATED_STEERING_WHEEL_STATUS:
                telematicSettingReq.setHeatedSteeringWheelStatus((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.UNITS_SPEED:
                telematicSettingReq.setSpeedUnit((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT:
                telematicSettingReq.setDrowsyDriverAlert((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.BRAKES_HOLD_N_GO:
                telematicSettingReq.setAutoHold((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:
                telematicSettingReq.setActLaneMgt((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:
                telematicSettingReq.setActLaneMgtStrength((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.HWA_WHL_VIB:
                telematicSettingReq.setHwaWhlVib((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SVC_DELAY:
                telematicSettingReq.setSvcDelay((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SVC_GUIDELINES:
                telematicSettingReq.setSvcGuidelines((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION:
                telematicSettingReq.setTrafficSignInfo((byte) settingValue);
                break;
            default:
                break;

        }
        return new byte[]{
            telematicSettingReq.getSoundHornLockUnlock(),
            telematicSettingReq.getHeatedSeatFlStatus(),
            telematicSettingReq.getHeatedSeatFrStatus(),
            telematicSettingReq.getVentedSeatFlStatus(),
            telematicSettingReq.getVentedSeatFrStatus(),
            telematicSettingReq.getHeatedSteeringWheelStatus(),
            telematicSettingReq.getSpeedUnit(),
            telematicSettingReq.getDrowsyDriverAlert(),
            telematicSettingReq.getAutoHold(),
            telematicSettingReq.getActLaneMgt(),
            telematicSettingReq.getActLaneMgtStrength(),
            telematicSettingReq.getDrowsyDriverAlert(),
            telematicSettingReq.getHwaWhlVib(),
            telematicSettingReq.getSvcDelay(),
            telematicSettingReq.getSvcGuidelines(),
            telematicSettingReq.getTrafficSignInfo(),
        };
    }
}
