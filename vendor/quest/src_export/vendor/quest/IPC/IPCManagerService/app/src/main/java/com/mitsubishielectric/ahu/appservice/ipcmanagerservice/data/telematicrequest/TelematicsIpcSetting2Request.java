/**
 * @file      TelematicsIpcSetting2Request.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to setting status change request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Sarita
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *          command related to setting status change request.
 */
public class TelematicsIpcSetting2Request extends AbstractCommand {

    /**
     * @brief Parameterized Constructor
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    protected TelematicsIpcSetting2Request(Parcel in) {
        super(in);
    }

    /**
     * @brief Constructor
     */
    public TelematicsIpcSetting2Request() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_REQUEST);
        super.setSubCmd(VCpuCommands.SUB_CMD_IPC_SETTING2_STATUS_GETTING_REQ);
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public TelematicsIpcSetting2Request(int settingId, int settingValue, TelematicSettingReq
        telematicSettingReq) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_REQUEST);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        super.setData(fillData(settingId, settingValue, telematicSettingReq));
        exitLog();
    }


    /**
     * @brief Parameterized constructor
     */
    public TelematicsIpcSetting2Request(byte[] data) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_REQUEST);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        super.setData(data);
        exitLog();
    }

    /**
     * @brief Method to fill the data.
     * @param settingId :    setting id.
     * @param settingValue : property value.
     * @return byte[] : byte array
     */
    private byte[] fillData(int settingId, int settingValue, TelematicSettingReq
        telematicSettingReq) {

        entryLog();
        switch (settingId) {

            case IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT:
                telematicSettingReq.setAutoUnlockDoorExit((byte) settingValue);
                break;

            case IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:
                telematicSettingReq.setFlashLightWLock((byte) settingValue);
                break;

            case IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY:
                telematicSettingReq.setHeadlightsOffDelay((byte) settingValue);
                break;

            case IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
                telematicSettingReq.setLdwIntensity((byte) settingValue);
                break;

            case IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING:
                telematicSettingReq.setLdwSensibility((byte) settingValue);
                break;

            case IpcManagerConstants.Kind.UNITS_PRESSURE:
                telematicSettingReq.setTyrePressureUnit((byte) settingValue);
                break;

            case IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING:
                telematicSettingReq.setFsfcwPlusSetting((byte) settingValue);
                break;

            case IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY:
                telematicSettingReq.setFsfcwPlusActivationMode((byte) settingValue);
                break;

            case IpcManagerConstants.Kind.AUTO_ON_COMFORT:
                telematicSettingReq.setRemStNrmlStEnbl((byte) settingValue);
                break;

            case IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST:
                telematicSettingReq.setTsrEnable((byte) settingValue);
                break;

            case IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE:
                telematicSettingReq.setEpbMaintenanceMode((byte) settingValue);
                break;

            case IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION:
                telematicSettingReq.setEvConsumptionUnit((byte) settingValue);
                break;

            case IpcManagerConstants.Kind.POWER_LEVEL:
                telematicSettingReq.setPowerLevel((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.FL_VS_TLM:
                telematicSettingReq.setFlVsTlm((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.FR_VS_TLM:
                telematicSettingReq.setFrVsTlm((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.MIRROR_AUTO_FOLD:
                telematicSettingReq.setAutoFolding((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY:
                telematicSettingReq.setBackupCamDelay((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.E_SAVE:
                telematicSettingReq.seteSava((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT:
                telematicSettingReq.setPedEmBrkWarnAct((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE:
                telematicSettingReq.setRkeMemoryLinkEnable((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE:
                telematicSettingReq.setHandsfreeLiftgate((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT:
                telematicSettingReq.setTrailerLenBldAlert((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR:
                telematicSettingReq.setRainSensorLevel((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.PASSIVE_ENTRY_SELECTION:
                telematicSettingReq.setPAssiveEntrySelection((byte) settingValue);
                break;
            default:
                break;
        }

        byte[] vehicleSettingData = new byte[]{
                telematicSettingReq.getAutoUnlockDoorExit(),
                telematicSettingReq.getFlashLightWLock(),
                telematicSettingReq.getHeadlightsOffDelay(),
                telematicSettingReq.getLdwIntensity(),
                telematicSettingReq.getLdwSensibility(),
                telematicSettingReq.getTyrePressureUnit(),
                telematicSettingReq.getFsfcwPlusSetting(),
                telematicSettingReq.getFsfcwPlusActivationMode(),
                telematicSettingReq.getRemStNrmlStEnbl(),
                telematicSettingReq.getTsrEnable(),
                telematicSettingReq.getEpbMaintenanceMode(),
                telematicSettingReq.getEvConsumptionUnit(),
                telematicSettingReq.getPowerLevel(),
            IpcManagerConstants.INVALID_VALUE,
            IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getFlVsTlm(),
                telematicSettingReq.getFrVsTlm(),
                telematicSettingReq.getAutoFolding(),
                telematicSettingReq.getBackupCamDelay(),
                telematicSettingReq.geteSave(),
                telematicSettingReq.getPedEmBrkWarnAct(),
                telematicSettingReq.getRkeMemoryLinkEnable(),
                telematicSettingReq.getHandsfreeLiftgate(),
                telematicSettingReq.getTrailerLenBldAlert(),
                telematicSettingReq.getRainSensorLevel(),
                telematicSettingReq.getPassiveEntrySelection(),

        };
        exitLog();

        return vehicleSettingData;
    }
}
