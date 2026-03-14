/**
 * @file      TelematicsVehicleSettingRequest.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to setting status change request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Sarita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *          command related to setting status change request.
 */
public class TelematicsVehicleSetting2Request extends AbstractCommand {

    /**
     * @brief Parameterized Constructor
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    protected TelematicsVehicleSetting2Request(Parcel in) {
        super(in);
    }

    /**
     * @brief Constructor
     */
    public TelematicsVehicleSetting2Request() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_IPC_VEHICLE_SETTING2_STATUS_GETTING_REQ);
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public TelematicsVehicleSetting2Request(int settingId, int settingValue, TelematicSettingReq
            telematicSettingReq) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);
        super.setData(fillData(settingId, settingValue, telematicSettingReq));
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public TelematicsVehicleSetting2Request(byte[] data) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);
        super.setData(data);
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public TelematicsVehicleSetting2Request(TelematicSettingReq telematicSettingReq) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);
        super.setData(fillData(telematicSettingReq));
        exitLog();
    }

    /**
     * @brief Method to fill the data.
     * @param telematicSettingReq : telematic setting request.
     * @return byte[] : telematic setting2 data byte array
     */
    private byte[] fillData(TelematicSettingReq telematicSettingReq) {
        entryLog();
        byte[] vehicleSetting2Data = new byte[]{
                telematicSettingReq.getAutoUnlockDoorExit(),
                telematicSettingReq.getFlashLightWLock(),
                telematicSettingReq.getHeadlightsOffDelay(),
                telematicSettingReq.getLdwIntensity(),
                telematicSettingReq.getLdwSensibility(),
                telematicSettingReq.getTyrePressureUnit(),
                telematicSettingReq.getForwardCollisionWarning(),
                telematicSettingReq.getForwardCollisionSensitivity(),
                telematicSettingReq.getAutoOnComfort(),
                telematicSettingReq.getTrafficSignAssist(),
                telematicSettingReq.getEpbMaintenanceMode(),
                telematicSettingReq.getTrailerLengthBsa(),
                telematicSettingReq.getRainSensorLevel(),
                telematicSettingReq.getAutoFoldMirr(),
        };
        exitLog();
        return vehicleSetting2Data;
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

            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT:

                telematicSettingReq.setAutoUnlockDoorExit((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK:
            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:

                telematicSettingReq.setFlashLightWLock((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY:

                telematicSettingReq.setHeadlightsOffDelay((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:

                telematicSettingReq.setLdwIntensity((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING:

                telematicSettingReq.setLdwSensibility((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE:

                telematicSettingReq.setTyrePressureUnit((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING:

                telematicSettingReq.setForwardCollisionWarning((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY:

                telematicSettingReq.setForwardCollisionSensitivity((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:
                telematicSettingReq.setAutoOnComfort((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST:

                telematicSettingReq.setTrafficSignAssist((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE:

                telematicSettingReq.setEpbMaintenanceMode((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING:

                telematicSettingReq.setForwardCollisionWarning((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY:

                telematicSettingReq.setForwardCollisionSensitivity((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT:

                telematicSettingReq.setTrailerLengthBsa((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR:

                telematicSettingReq.setRainSensorLevel((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD:

                telematicSettingReq.setAutoFoldMirr((byte) ((int) settingValue));
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION:

                telematicSettingReq.setPassiveEntrySelection((byte) settingValue);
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
                telematicSettingReq.getForwardCollisionWarning(),
                telematicSettingReq.getForwardCollisionSensitivity(),
                telematicSettingReq.getAutoOnComfort(),
                telematicSettingReq.getTrafficSignAssist(),
                telematicSettingReq.getEpbMaintenanceMode(),
                telematicSettingReq.getEvConsumptionUnit(),
                telematicSettingReq.getPowerLevel(),
                telematicSettingReq.getProfileNumber(),
                telematicSettingReq.getProfileSaveRecall(),
                telematicSettingReq.getFlVsTlm(),
                telematicSettingReq.getFrVsTlm(),
                telematicSettingReq.getAutoFoldMirr(),
                telematicSettingReq.getBackupCamDelay(),
                telematicSettingReq.geteSave(),
                telematicSettingReq.getPedEmBrkWarnAct(),
                telematicSettingReq.getRkeMemoryLinkEnable(),
                telematicSettingReq.getHandsfreeLiftgate(),
                telematicSettingReq.getTrailerLengthBsa(),
                telematicSettingReq.getRainSensorLevel(),
                telematicSettingReq.getPassiveEntrySelection(),
        };
        exitLog();

        return vehicleSettingData;
    }
}
