/**
 * @file      TelematicIpcSetting4Request.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to telematic vehicle setting4 request.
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
 *        generate command related to telematic vehicle setting4 request.
 */
public class TelematicIpcSetting4Request extends AbstractCommand {



    /**
     * Default Constructor.
     */
    public TelematicIpcSetting4Request() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_REQUEST);
        super.setSubCmd(VCpuCommands.SUB_CMD_IPC_VEHICLE_SETTING4_STATUS_GETTING_REQ);
        super.setData(data);
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public TelematicIpcSetting4Request(byte[] data) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_REQUEST);
        super.setSubCmd(VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ);
        super.setData(data);
        exitLog();
    }

    /**
     * @brief Parameterized constructor.
     */
    public TelematicIpcSetting4Request(int settingId, int settingValue, TelematicSettingReq
            telematicSettingReq) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_REQUEST);
        super.setSubCmd(VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ);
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
            case IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:
                telematicSettingReq.setTrafficSignWarn((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER:
                telematicSettingReq.setSignCaptureModeReq((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:
                telematicSettingReq.setNewSpdZoneInd((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.E_CHARGE_SOC_RANGE:
                telematicSettingReq.setEchargeSocRange((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL:
                telematicSettingReq.setGreetingLightLevel((byte) settingValue);
                break;
            default:
                break;

        }
        return new byte[]{
                telematicSettingReq.getTrafficSignWarn(),
                telematicSettingReq.getSignCaptureModeReq(),
                telematicSettingReq.getNewSpdZoneInd(),
                telematicSettingReq.getEchargeSocRange(),
                telematicSettingReq.getGreetingLightLevel(),
        };
    }
}
