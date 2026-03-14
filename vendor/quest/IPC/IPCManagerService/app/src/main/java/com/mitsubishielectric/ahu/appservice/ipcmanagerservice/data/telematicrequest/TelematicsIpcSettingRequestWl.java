/**
 * @file      TelematicsIpcSettingRequestWl.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to setting status change request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Devaraju B S
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *          command related to setting status change request.
 */
class TelematicsIpcSettingRequestWl extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     */
    public TelematicsIpcSettingRequestWl(byte[] data) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_REQUEST);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ_WL);
        super.setData(data);
        exitLog();
    }


    /**
     * @brief Parameterized constructor
     */
    public TelematicsIpcSettingRequestWl(int settingId, int settingValue, TelematicSettingReq
            telematicSettingReq, String vehicleModel) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_REQUEST);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ_WL);
        super.setData(fillData(settingId, settingValue, telematicSettingReq, vehicleModel));
        exitLog();
    }

    /**
     * @brief Method to fill the data.
     * @param settingId : setting id.
     * @param settingValue : property value.
     * @return byte[] : byte array
     */
    private byte[] fillData(int settingId, int settingValue, TelematicSettingReq
            telematicSettingReq, String vehicleModel) {
        entryLog();
        switch (settingId) {
            case IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:
                telematicSettingReq.setActLaneMgt((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:
                telematicSettingReq.setActLaneMgtStrength((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING:
                telematicSettingReq.setAmbientLightingLevel((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.MIRROR_AUTO_FOLD:
                telematicSettingReq.setAutoFoldMirr((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:
                telematicSettingReq.setAutoHighBeamEnable((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE:
                telematicSettingReq.setAutoParkBrake((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD:
                telematicSettingReq.setAutoShowOffRoad((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT:
                telematicSettingReq.setAutoUnlockDoorExit((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY:
                telematicSettingReq.setBackupCamDelay((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT:
                telematicSettingReq.setBsdEnable((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.CALL_ACTION:
                telematicSettingReq.setCallAction((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.CALL_REQUEST:
                telematicSettingReq.setCallRequest((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.CLEAR_PERSONAL_DATA:
                telematicSettingReq.setClearPersonalData((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION:
                telematicSettingReq.setConsumptionUnit((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS:
                telematicSettingReq.setCorneringEnable((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.UNITS_DISTANCE:
                telematicSettingReq.setDistanceUnit((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT:
                telematicSettingReq.setDrowsyDriverAlert((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID:
                telematicSettingReq.setDynamicGrid((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.EASY_EXIT_D:
                telematicSettingReq.setEasyExitD((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.EC_MIRROR_STATUS:
                telematicSettingReq.setEcMirrorStatus((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:
                telematicSettingReq.setEngOffPwrDelay((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE:
                telematicSettingReq.setEpbMaintenanceMode((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.FL_HS_TLM:
                telematicSettingReq.setFlHsTlm((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.FL_VS_TLM:
                telematicSettingReq.setFlVsTlm((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:
                telematicSettingReq.setFlashLightWLock((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.FR_HS_TLM:
                telematicSettingReq.setFrHsTlm((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.FR_VS_TLM:
                telematicSettingReq.setFrVsTlm((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING:
                telematicSettingReq.setFsfcwPlusSetting((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY:
                telematicSettingReq.setFsfcwPlusActivationMode((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES:
                telematicSettingReq.setFwrdCamGuidelines((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS:
                telematicSettingReq.setGreetingLightsEnable((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE:
                telematicSettingReq.setHandsfreeLiftgate((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.LIGHT_HEADLIGHT_DIP:
                telematicSettingReq.setHeadlightDip((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY:
                telematicSettingReq.setHeadlightsOffDelay((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS:
                telematicSettingReq.setHeadLightWipers((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST:
                telematicSettingReq.setHillStartAssist((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.TIME_FORMAT_12_24:
                telematicSettingReq.setHourMode((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.HP_UNITS:
                telematicSettingReq.setHpUnit((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.HSW_TLM:
                telematicSettingReq.setHswTlm((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.HWA_WHL_VIB:
                telematicSettingReq.setHwaWhlVib((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH:
                telematicSettingReq.setIlluminatedApproach((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING:
                telematicSettingReq.setIntAccentLight((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.LANGUAGE:
                telematicSettingReq.setLanguage((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
                telematicSettingReq.setLdwIntensity((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING:
                telematicSettingReq.setLdwSensibility((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.MOTORIZED_BELT:
                telematicSettingReq.setMotorizedBelt((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.NAVIGATION_REPETITION:
                telematicSettingReq.setNavigationRepetition((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:
                telematicSettingReq.setNewSpdZoneInd((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.NIGHT_VISION:
                telematicSettingReq.setNightVision((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS:
                telematicSettingReq.setPaddleShifter((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME:
                telematicSettingReq.setPamChimeVolumeFront((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME:
                telematicSettingReq.setPamChimeVolumeRear((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY:
                telematicSettingReq.setPassiveEntry((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT:
                telematicSettingReq.setPedEmBrkWarnAct((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION:
                telematicSettingReq.setPhoneRepetition((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT:
                telematicSettingReq.setPlgAlert((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.PRIVACY_MODE:
                telematicSettingReq.setPrivacyMode((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.PROXIMITY_WU:
                telematicSettingReq.setProximityWu((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR:
                telematicSettingReq.setRainSensorLevel((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.READY_TO_DRIVE_POP_UP:
                telematicSettingReq.setRdyToDrive((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.PAM_ALERT_MODE:
                telematicSettingReq.setRearBrkAsst((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK:
                telematicSettingReq.setRemoteDoorUnlock((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.AUTO_ON_COMFORT:
                telematicSettingReq.setRemStNrmlStEnbl((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.RESET_RESTORE_APPS:
                telematicSettingReq.setRestoreApp((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT:
                telematicSettingReq.setRestoreDefaultSetting((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE:
                telematicSettingReq.setRkeMemoryLinkEnable((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SDW_SETTING:
                telematicSettingReq.setSdw((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK:
                telematicSettingReq.setSoundHornLock((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:
                telematicSettingReq.setSoundHornRemoteStart((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.UNITS_SPEED:
                telematicSettingReq.setSpeedUnit((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS:
                telematicSettingReq.setSpeedLockDoorEnable((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.STEER_DIRECT_LIGHTS:
                telematicSettingReq.setSteerDirectLghts((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.STEER_FEEL:
                telematicSettingReq.setSteerFeel((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION:
                telematicSettingReq.setSuspAutoEntExt((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE:
                telematicSettingReq.setSuspAuxMode((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES:
                telematicSettingReq.setSuspDispMessage((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE:
                telematicSettingReq.setSuspTireJack((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SVC_DELAY:
                telematicSettingReq.setSvcDelay((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SVC_GUIDELINES:
                telematicSettingReq.setSvcGuidelines((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.UNITS_TEMPERATURE:
                telematicSettingReq.setTemperatureUnit((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.THEFT_ALARM_NOTIFICATION:
                telematicSettingReq.setTheftAlarmNotification((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.THIRD_ROW_POWER_LKT:
                telematicSettingReq.setThirdRowPwRlkt((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE:
                telematicSettingReq.setTiltMirrRev((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.TIRE_FILL_ALERT:
                telematicSettingReq.setTireFillAlert((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.TORQUE_UNIT:
                telematicSettingReq.setTorqueUnit((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION:
                telematicSettingReq.setTrafficSignInfo((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:
                telematicSettingReq.setTrafficSignWarn((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.TRAIL_NAME:
                telematicSettingReq.setTrailName((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.UNITS_PRESSURE:
                telematicSettingReq.setTyrePressureUnit((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.VIRTUAL_WALL:
                telematicSettingReq.setVirtualWall((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.WIFI:
                telematicSettingReq.setWiFi((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB:
                telematicSettingReq.setWindowsWithFob((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:
                telematicSettingReq.setDrlEnable((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.FOA_ALERT_TYPE:
                telematicSettingReq.setRearSeatReminder((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.PWRLEV:
                telematicSettingReq.setPowerLevel((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SPAAK:
                telematicSettingReq.setSmartPhoneAsKey((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.ACTIVE_PARK_MODE:
                telematicSettingReq.setActive_Park_Mode((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.ACTIVE_PARK_PROX_CHIME:
                telematicSettingReq.setActive_Park_Prox_Chime((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK:
                telematicSettingReq.setTrailerLightCheck((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.POWER_SIDE_STEP:
                telematicSettingReq.setPower_Side_Step((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.STATIC_GRID:
                telematicSettingReq.setStaticGrid((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SUSP_FLASH_LIGHT_LOW:
                telematicSettingReq.setSusp_Flsh_Lght_Low((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SUSP_SOUND_HORN_LOW:
                telematicSettingReq.setSusp_Sound_Hrn_Low((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.TRAILER_BRAKE_TYPE:
                telematicSettingReq.setTrailerBrkType((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.TRAILER_NAME:
                telematicSettingReq.setTrailer_Name((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.TRAILER_NUMBER:
                telematicSettingReq.setTrailer_Num((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT:
                telematicSettingReq.setTrailerDetectionBlindSpot((byte) settingValue);
                break;
            default:
                break;
        }

        byte[] data;
        if (vehicleModel.equalsIgnoreCase(IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25)) {
            data = new byte[]{
                telematicSettingReq.getActLaneMgt(),
                telematicSettingReq.getActLaneMgtStrength(),
                IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getAutoFoldMirr(),
                telematicSettingReq.getAutoHighBeamEnable(),
                telematicSettingReq.getAutoParkBrake(),
                IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getAutoUnlockDoorExit(),
                telematicSettingReq.getBackupCamDelay(),
                telematicSettingReq.getBsdEnable(),
                telematicSettingReq.getCallAction(),
                telematicSettingReq.getCallRequest(),
                telematicSettingReq.getClearPersonalData(),
                telematicSettingReq.getConsumptionUnit(),
                telematicSettingReq.getCorneringEnable(),
                telematicSettingReq.getDistanceUnit(),
                telematicSettingReq.getDrlEnable(),
                telematicSettingReq.getDrowsyDriverAlert(),
                telematicSettingReq.getCameraDynamicGrid(),
                telematicSettingReq.getEasyExitD(),
                IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getEngOffPwrDelay(),
                telematicSettingReq.getEpbMaintenanceMode(),
                IpcManagerConstants.INVALID_VALUE,
                IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getFlashLightWLock(),
                IpcManagerConstants.INVALID_VALUE,
                IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getFsfcwPlusActivationMode(),
                telematicSettingReq.getFsfcwPlusSetting(),
                telematicSettingReq.getFwrdCamGuidelines(),
                telematicSettingReq.getGreetingLightsEnable(),
                IpcManagerConstants.INVALID_VALUE,
                IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getHeadlightsOffDelay(),
                telematicSettingReq.getHeadLightWipers(),
                telematicSettingReq.getHillStartAssist(),
                telematicSettingReq.getHourMode(),
                telematicSettingReq.getHpUnit(),
                IpcManagerConstants.INVALID_VALUE,
                IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getIlluminatedApproach(),
                IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getLanguage(),
                telematicSettingReq.getLdwIntensity(),
                telematicSettingReq.getLdwSensibility(),
                IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getNavigationRepetition(),
                telematicSettingReq.getNewSpdZoneInd(),
                IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getPaddleShifter(),
                telematicSettingReq.getPamChimeVolumeFront(),
                telematicSettingReq.getPamChimeVolumeRear(),
                telematicSettingReq.getPassiveEntry(),
                telematicSettingReq.getPedEmBrkWarnAct(),
                telematicSettingReq.getPhoneRepetition(),
                telematicSettingReq.getPlgAlert(),
                telematicSettingReq.getPrivacyMode(),
                telematicSettingReq.getProximityWu(),
                telematicSettingReq.getRainSensorLevel(),
                IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getRearBrkAsst(),
                telematicSettingReq.getRemoteDoorUnlock(),
                telematicSettingReq.getRemStNrmlStEnbl(),
                telematicSettingReq.getRestoreApp(),
                telematicSettingReq.getRestoreDefaultSetting(),
                telematicSettingReq.getRkeMemoryLinkEnable(),
                IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getSoundHornLock(),
                telematicSettingReq.getSoundHornRemoteStart(),
                telematicSettingReq.getSpeedUnit(),
                telematicSettingReq.getSpeedLockDoorEnable(),
                IpcManagerConstants.INVALID_VALUE,
                IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getSuspAutoEntExt(),
                telematicSettingReq.getSuspAuxMode(),
                telematicSettingReq.getSuspDispMessage(),
                telematicSettingReq.getSuspTireJack(),
                telematicSettingReq.getSvcDelay(),
                telematicSettingReq.getSvcGuidelines(),
                telematicSettingReq.getTemperatureUnit(),
                IpcManagerConstants.INITIAL_VALUE,
                IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getTiltMirrRev(),
                telematicSettingReq.getTireFillAlert(),
                telematicSettingReq.getTorqueUnit(),
                telematicSettingReq.getTrafficSignInfo(),
                telematicSettingReq.getTrafficSignWarn(),
                IpcManagerConstants.INITIAL_VALUE,
                telematicSettingReq.getTyrePressureUnit(),
                IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getWiFi(),
                IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getRearSeatReminder(),
                IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getSmartPhoneAsKey(),
                telematicSettingReq.getActive_Park_Mode(),
                telematicSettingReq.getActive_Park_Prox_Chime(),
                telematicSettingReq.getTrailerLightCheck(),
                telematicSettingReq.getPower_Side_Step(),
                IpcManagerConstants.INVALID_VALUE,
                telematicSettingReq.getSusp_Flsh_Lght_Low(),
                telematicSettingReq.getSusp_Sound_Hrn_Low(),
                telematicSettingReq.getTrailer_Brk_Type(),
                telematicSettingReq.getTrailer_Name(),
                telematicSettingReq.getTrailer_Num(),
                telematicSettingReq.getTrailerDetectionBlindSpot(),
            };
        } else {
            data = new byte[]{
                telematicSettingReq.getActLaneMgt(),
                telematicSettingReq.getActLaneMgtStrength(),
                telematicSettingReq.getAmbientLightingLevel(),
                telematicSettingReq.getAutoFoldMirr(),
                telematicSettingReq.getAutoHighBeamEnable(),
                telematicSettingReq.getAutoParkBrake(),
                telematicSettingReq.getAutoShowOffRoad(),
                telematicSettingReq.getAutoUnlockDoorExit(),
                telematicSettingReq.getBackupCamDelay(),
                telematicSettingReq.getBsdEnable(),
                telematicSettingReq.getCallAction(),
                telematicSettingReq.getCallRequest(),
                telematicSettingReq.getClearPersonalData(),
                telematicSettingReq.getConsumptionUnit(),
                telematicSettingReq.getCorneringEnable(),
                telematicSettingReq.getDistanceUnit(),
                telematicSettingReq.getDrlEnable(),
                telematicSettingReq.getDrowsyDriverAlert(),
                telematicSettingReq.getCameraDynamicGrid(),
                telematicSettingReq.getEasyExitD(),
                telematicSettingReq.getEcMirrorStatus(),
                telematicSettingReq.getEngOffPwrDelay(),
                telematicSettingReq.getEpbMaintenanceMode(),
                telematicSettingReq.getFlHsTlm(),
                telematicSettingReq.getFlVsTlm(),
                telematicSettingReq.getFlashLightWLock(),
                telematicSettingReq.getFrHsTlm(),
                telematicSettingReq.getFrVsTlm(),
                telematicSettingReq.getFsfcwPlusActivationMode(),
                telematicSettingReq.getFsfcwPlusSetting(),
                telematicSettingReq.getFwrdCamGuidelines(),
                telematicSettingReq.getGreetingLightsEnable(),
                telematicSettingReq.getHandsfreeLiftgate(),
                telematicSettingReq.getHeadlightDip(),
                telematicSettingReq.getHeadlightsOffDelay(),
                telematicSettingReq.getHeadLightWipers(),
                telematicSettingReq.getHillStartAssist(),
                telematicSettingReq.getHourMode(),
                telematicSettingReq.getHpUnit(),
                telematicSettingReq.getHswTlm(),
                telematicSettingReq.getHwaWhlVib(),
                telematicSettingReq.getIlluminatedApproach(),
                telematicSettingReq.getIntAccentLight(),
                telematicSettingReq.getLanguage(),
                telematicSettingReq.getLdwIntensity(),
                telematicSettingReq.getLdwSensibility(),
                telematicSettingReq.getMotorizedBelt(),
                telematicSettingReq.getNavigationRepetition(),
                telematicSettingReq.getNewSpdZoneInd(),
                telematicSettingReq.getNightVision(),
                telematicSettingReq.getPaddleShifter(),
                telematicSettingReq.getPamChimeVolumeFront(),
                telematicSettingReq.getPamChimeVolumeRear(),
                telematicSettingReq.getPassiveEntry(),
                telematicSettingReq.getPedEmBrkWarnAct(),
                telematicSettingReq.getPhoneRepetition(),
                telematicSettingReq.getPlgAlert(),
                telematicSettingReq.getPrivacyMode(),
                telematicSettingReq.getProximityWu(),
                telematicSettingReq.getRainSensorLevel(),
                telematicSettingReq.getRdyToDrive(),
                telematicSettingReq.getRearBrkAsst(),
                telematicSettingReq.getRemoteDoorUnlock(),
                telematicSettingReq.getRemStNrmlStEnbl(),
                telematicSettingReq.getRestoreApp(),
                telematicSettingReq.getRestoreDefaultSetting(),
                telematicSettingReq.getRkeMemoryLinkEnable(),
                telematicSettingReq.getSdw(),
                telematicSettingReq.getSoundHornLock(),
                telematicSettingReq.getSoundHornRemoteStart(),
                telematicSettingReq.getSpeedUnit(),
                telematicSettingReq.getSpeedLockDoorEnable(),
                telematicSettingReq.getSteerDirectLghts(),
                telematicSettingReq.getSteerFeel(),
                telematicSettingReq.getSuspAutoEntExt(),
                telematicSettingReq.getSuspAuxMode(),
                telematicSettingReq.getSuspDispMessage(),
                telematicSettingReq.getSuspTireJack(),
                telematicSettingReq.getSvcDelay(),
                telematicSettingReq.getSvcGuidelines(),
                telematicSettingReq.getTemperatureUnit(),
                IpcManagerConstants.INITIAL_VALUE,
                telematicSettingReq.getThirdRowPwRlkt(),
                telematicSettingReq.getTiltMirrRev(),
                telematicSettingReq.getTireFillAlert(),
                telematicSettingReq.getTorqueUnit(),
                telematicSettingReq.getTrafficSignInfo(),
                telematicSettingReq.getTrafficSignWarn(),
                IpcManagerConstants.INITIAL_VALUE,
                telematicSettingReq.getTyrePressureUnit(),
                telematicSettingReq.getVirtualWall(),
                telematicSettingReq.getWiFi(),
                telematicSettingReq.getWindowsWithFob(),
            };
        }
        return data;
    }
}
