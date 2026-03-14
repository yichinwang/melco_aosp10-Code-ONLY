/**
 * @file TelematicProfileData.java
 * @brief This class is the structure for telematic profile based vehicle setting request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Susmita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief It is used to prepare telematic request for profile based vehicle settings.
 */
public class TelematicProfileData {

    /**
     * Instance of TelematicSettingReq
     */
    private TelematicSettingReq mTelematicSettingReq = new TelematicSettingReq();

    /**
     * instance of Util
     */
    private Util mUtil = new Util();

    /**
     * @brief TelematicProfileData default constructor
     */
    public TelematicProfileData() {

    }

    /**
     * @breif Parametrized constructor
     * @param telematicSettingReq : Instance of TelematicSettingReq
     */
    public TelematicProfileData(TelematicSettingReq telematicSettingReq) {
        entryLog();
        setTelematicSettingReq(telematicSettingReq);
        exitLog();
    }

    /**
     * @brief Method to fill the data.
     * @param settingId :    setting id.
     * @param settingValue : property value.
     */
    public void fillData(int settingId, int settingValue) {
        entryLog();
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING:

                mTelematicSettingReq.setAmbientLightingLevel(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS));
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:

                mTelematicSettingReq.setAutoHighBeamEnable(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS));
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:

                mTelematicSettingReq.setDrlEnable(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS));
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY:

                mTelematicSettingReq.setExternalLightSensorLevel(mUtil
                    .getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants.Kind
                            .LIGHTS));
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS:
                mTelematicSettingReq.setGreetingLightsEnable(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS));
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS:

                mTelematicSettingReq.setCorneringEnable(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS));
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY:

                mTelematicSettingReq.setHeadlightsOffDelay(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS));
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION:
                mTelematicSettingReq.setConsumptionUnit(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.UNITS));
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE:

                mTelematicSettingReq.setDistanceUnit(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.UNITS));
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_SPEED:

                byte speedUnit = mUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants.Kind.UNITS);
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                        "TPD fillData setSpeedUnit kind: 4 ,value: " + speedUnit);
                mTelematicSettingReq.setSpeedUnit(speedUnit);
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE:

                mTelematicSettingReq.setTemperatureUnit(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.UNITS));
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE:

                mTelematicSettingReq.setTyrePressureUnit(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.UNITS));
                break;

            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR:

                mTelematicSettingReq.setRainSensorLevel(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.MIRRORS));
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY:

                mTelematicSettingReq.setPassiveEntry(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK));
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION:

                mTelematicSettingReq.setPassiveEntrySelection(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK));
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK:

                mTelematicSettingReq.setSoundHornLock(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK));
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT:

                mTelematicSettingReq.setSoundHornLock(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK));
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:

                mTelematicSettingReq.setSoundHornRemoteStart(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK));
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS:

                mTelematicSettingReq.setSpeedLockDoorEnable(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK));
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK:

                mTelematicSettingReq.setSpeedLockDoorEnable(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK));
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK:

                mTelematicSettingReq.setRemoteDoorUnlock(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK));
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_SIDE_DISTANCE_WARNING:

                mTelematicSettingReq.setSdw(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .SAFETY_AND_ASSISTANCE));
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT:

                mTelematicSettingReq.setBsdEnable(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .SAFETY_AND_ASSISTANCE));
                break;

            case VsmServiceInterfaceConstants.Kind.SDW_SETTING:

                mTelematicSettingReq.setSdw(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .SAFETY_AND_ASSISTANCE));
                break;

            case VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME:

                mTelematicSettingReq.setSdwChimeVolume(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .SAFETY_AND_ASSISTANCE));
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING:
                mTelematicSettingReq.setLdwSensibility(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .SAFETY_AND_ASSISTANCE));
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
                mTelematicSettingReq.setLdwIntensity(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .SAFETY_AND_ASSISTANCE));
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST:

                mTelematicSettingReq.setTsrEnable(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .SAFETY_AND_ASSISTANCE));
                break;

            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING:

                mTelematicSettingReq.setForwardCollisionWarning(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .SAFETY_AND_ASSISTANCE));
                break;

            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY:

                mTelematicSettingReq.setForwardCollisionSensitivity(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .SAFETY_AND_ASSISTANCE));
                break;

            case VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID:

                mTelematicSettingReq.setDynamicGrid(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .CAMERA));
                break;

            case VsmServiceInterfaceConstants.Kind.LANGUAGE:

                mTelematicSettingReq.setLanguage(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LANGUAGE));
                break;

            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE:
                mTelematicSettingReq.setmPamAlertMode((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:
                mTelematicSettingReq.setmPamChimeVolumeFront((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:
                mTelematicSettingReq.setPamChimeVolumeRear((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE:
                mTelematicSettingReq.setAutoParkBrake(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.BRAKES));
                break;

            case VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS:

                mTelematicSettingReq.setEpbMaintenanceMode(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .BRAKES));
                break;
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:

                mTelematicSettingReq.setAutoOnComfort(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .SEATS_COMFORT));
                mTelematicSettingReq.setRemStNrmlStEnbl(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .SEATS_COMFORT));
                break;

            case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24:

                mTelematicSettingReq.setHourMode(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .CLOCK_AND_DATE));

                break;

            case VsmServiceInterfaceConstants.Kind.PROXIMITY_WU:

                mTelematicSettingReq.setProximityWu(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .LIGHTS));
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL:
                mTelematicSettingReq.setGreetingLightLevel((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION:
                int actualValue = mUtil.getActualValue(settingId, settingValue);
                mUtil.getPropertyValueMap().put(settingId, actualValue);
                mTelematicSettingReq.setPhoneRepetition((byte) actualValue);
                break;

            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:
                mTelematicSettingReq.setActLaneMgt((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:
                mTelematicSettingReq.setActLaneMgtStrength((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD:
                mTelematicSettingReq.setAutoFoldMirr((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD:
                mTelematicSettingReq.setAutoShowOffRoad((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY:
                mTelematicSettingReq.setBackupCamDelay((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT:
                mTelematicSettingReq.setDrowsyDriverAlert((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.EASY_EXIT_D:
                mTelematicSettingReq.setEasyExitD((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS:
                mTelematicSettingReq.setEcMirrorStatus((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:
                mTelematicSettingReq.setEngOffPwrDelay(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS));
                break;

            case VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE:
                mTelematicSettingReq.setEpbMaintenanceMode((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:
                mTelematicSettingReq.setFlashLightWLock((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES:
                mTelematicSettingReq.setFwrdCamGuidelines((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE:
                mTelematicSettingReq.setHandsfreeLiftgate((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_DIP:
                mTelematicSettingReq.setHeadlightDip((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS:
                mTelematicSettingReq.setHeadLightWipers((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST:
                mTelematicSettingReq.setHillStartAssist((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.HP_UNITS:
                mUtil.getPropertyValueMap().put(settingId, settingValue);
                mTelematicSettingReq.setHpUnit((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.HWA_WHL_VIB:
                mTelematicSettingReq.setHwaWhlVib((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH:
                mTelematicSettingReq.setIlluminatedApproach((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING:
                mTelematicSettingReq.setIntAccentLight((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.MOTORIZED_BELT:
                mTelematicSettingReq.setMotorizedBelt((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION:
                int actualValueNav = mUtil.getActualValue(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION,
                    settingValue);
                mTelematicSettingReq.setNavigationRepetition((byte) actualValueNav);
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:
                mTelematicSettingReq.setNewSpdZoneInd((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.NIGHT_VISION:
                mTelematicSettingReq.setNightVision((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS:
                mTelematicSettingReq.setPaddleShifter((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT:
                mTelematicSettingReq.setPedEmBrkWarnAct((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT:
                mTelematicSettingReq.setPlgAlert((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.PRIVACY_MODE:
                mTelematicSettingReq.setPrivacyMode((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.READY_TO_DRIVE_POP_UP:
                mTelematicSettingReq.setRdyToDrive((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.AUTO_ON_COMFORT:
                mTelematicSettingReq.setAutoOnComfort((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE:
                mTelematicSettingReq.setRkeMemoryLinkEnable((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.STEER_DIRECT_LIGHTS:
                mTelematicSettingReq.setSteerDirectLghts((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.STEER_FEEL:
                mTelematicSettingReq.setSteerFeel((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION:
                mTelematicSettingReq.setSuspAutoEntExt((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE:
                mTelematicSettingReq.setSuspAuxMode((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES:
                mTelematicSettingReq.setSuspDispMessage((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE:
                mTelematicSettingReq.setSuspTireJack((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SVC_DELAY:
                mTelematicSettingReq.setSvcDelay((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES:
                mTelematicSettingReq.setSvcGuidelines((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.THEFT_ALARM_NOTIFICATION:
                mTelematicSettingReq.setTheftAlarmNotification((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT:
                mTelematicSettingReq.setThirdRowPwRlkt((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE:
                mTelematicSettingReq.setTiltMirrRev((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT:
                mTelematicSettingReq.setTireFillAlert((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.TORQUE_UNIT:
                mTelematicSettingReq.setTorqueUnit((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION:
                mTelematicSettingReq.setTrafficSignInfo((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:
                mTelematicSettingReq.setTrafficSignWarn((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.TRAIL_NAME:
                mTelematicSettingReq.setTrailName((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL:
                mTelematicSettingReq.setVirtualWall((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB:
                mTelematicSettingReq.setWindowsWithFob((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.POWER_LEVEL:
                mTelematicSettingReq.setPowerLevel((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION:
                mTelematicSettingReq.setEvConsumptionUnit((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.E_SAVE:
                mTelematicSettingReq.seteSava((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK:
                mTelematicSettingReq.setSoundHornLockUnlock(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK));
                break;

            case VsmServiceInterfaceConstants.Kind.BRAKES_HOLD_N_GO:
                mTelematicSettingReq.setAutoHold((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER:
                mTelematicSettingReq.setSignCaptureModeReq((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.E_CHARGE_SOC_RANGE:
                mTelematicSettingReq.setEchargeSocRange((byte) settingValue);
                break;

            default:
                break;

        }


        exitLog();
    }

    /**
     * @brief Method to get byte array.
     */
    public byte[] getDataByteWl() {
        TelematicSettingReq telematicSettingReq =
            VsmServiceManager.getInstance().getTelemtaicSettingReq();
        byte[] vehicleSettingData = new byte[]{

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
            mTelematicSettingReq.getCallAction(),
            mTelematicSettingReq.getCallRequest(),
            mTelematicSettingReq.getClearPersonalData(),
            mTelematicSettingReq.getConsumptionUnit(),
            telematicSettingReq.getCorneringEnable(),
            mTelematicSettingReq.getDistanceUnit(),
            telematicSettingReq.getDrlEnable(),
            telematicSettingReq.getDrowsyDriverAlert(),
            telematicSettingReq.getCameraDynamicGrid(),
            mTelematicSettingReq.getEasyExitD(),
            mTelematicSettingReq.getEcMirrorStatus(),
            mTelematicSettingReq.getEngOffPwrDelay(),
            telematicSettingReq.getEpbMaintenanceMode(),
            telematicSettingReq.getFlHsTlm(),
            telematicSettingReq.getFlVsTlm(),
            telematicSettingReq.getFlashLightWLock(),
            telematicSettingReq.getFrHsTlm(),
            telematicSettingReq.getFrVsTlm(),
            telematicSettingReq.getForwardCollisionSensitivity(),
            telematicSettingReq.getForwardCollisionWarning(),
            telematicSettingReq.getFwrdCamGuidelines(),
            telematicSettingReq.getGreetingLightsEnable(),
            telematicSettingReq.getHandsfreeLiftgate(),
            telematicSettingReq.getHeadlightDip(),
            telematicSettingReq.getHeadlightsOffDelay(),
            telematicSettingReq.getHeadLightWipers(),
            telematicSettingReq.getHillStartAssist(),
            mTelematicSettingReq.getHourMode(),
            telematicSettingReq.getHpUnit(),
            mTelematicSettingReq.getHswTlm(),
            telematicSettingReq.getHwaWhlVib(),
            telematicSettingReq.getIlluminatedApproach(),
            telematicSettingReq.getIntAccentLight(),
            mTelematicSettingReq.getLanguage(),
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
            mTelematicSettingReq.getPhoneRepetition(),
            telematicSettingReq.getPlgAlert(),
            telematicSettingReq.getPrivacyMode(),
            telematicSettingReq.getProximityWu(),
            telematicSettingReq.getRainSensorLevel(),
            telematicSettingReq.getRdyToDrive(),
            telematicSettingReq.getRearBrkAsst(),
            telematicSettingReq.getRemoteDoorUnlock(),
            mTelematicSettingReq.getRemStNrmlStEnbl(),
            mTelematicSettingReq.getRestoreApp(),
            mTelematicSettingReq.getRestoreDefaultSetting(),
            telematicSettingReq.getRkeMemoryLinkEnable(),
            telematicSettingReq.getSdw(),
            telematicSettingReq.getSoundHornLock(),
            telematicSettingReq.getSoundHornRemoteStart(),
            mTelematicSettingReq.getSpeedUnit(),
            telematicSettingReq.getSpeedLockDoorEnable(),
            telematicSettingReq.getSteerDirectLghts(),
            telematicSettingReq.getSteerFeel(),
            telematicSettingReq.getSuspAutoEntExt(),
            telematicSettingReq.getSuspAuxMode(),
            telematicSettingReq.getSuspDispMessage(),
            telematicSettingReq.getSuspTireJack(),
            telematicSettingReq.getSvcDelay(),
            telematicSettingReq.getSvcGuidelines(),
            mTelematicSettingReq.getTemperatureUnit(),
            mTelematicSettingReq.getTheftAlarmNotification(),
            telematicSettingReq.getThirdRowPwRlkt(),
            telematicSettingReq.getTiltMirrRev(),
            telematicSettingReq.getTireFillAlert(),
            mTelematicSettingReq.getTorqueUnit(),
            telematicSettingReq.getTrafficSignInfo(),
            telematicSettingReq.getTrafficSignWarn(),
            mTelematicSettingReq.getTrailName(),
            mTelematicSettingReq.getTyrePressureUnit(),
            telematicSettingReq.getVirtualWall(),
            mTelematicSettingReq.getWiFi(),
            telematicSettingReq.getWindowsWithFob(),
        };
        return vehicleSettingData;
    }

    /**
     * @brief Method to get byte array.
     */
    public byte[] getDataByteWl23() {
        TelematicSettingReq telematicSettingReq =
                VsmServiceManager.getInstance().getTelemtaicSettingReq();
        byte[] vehicleSettingData = new byte[]{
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
                mTelematicSettingReq.getCallAction(),
                mTelematicSettingReq.getCallRequest(),
                mTelematicSettingReq.getClearPersonalData(),
                mTelematicSettingReq.getConsumptionUnit(),
                telematicSettingReq.getCorneringEnable(),
                mTelematicSettingReq.getDistanceUnit(),
                telematicSettingReq.getDrlEnable(),
                telematicSettingReq.getDrowsyDriverAlert(),
                telematicSettingReq.getCameraDynamicGrid(),
                mTelematicSettingReq.getEasyExitD(),
                mTelematicSettingReq.getEcMirrorStatus(),
                mTelematicSettingReq.getEngOffPwrDelay(),
                telematicSettingReq.getEpbMaintenanceMode(),
                telematicSettingReq.getFlHsTlm(),
                telematicSettingReq.getFlVsTlm(),
                telematicSettingReq.getFlashLightWLock(),
                telematicSettingReq.getFrHsTlm(),
                telematicSettingReq.getFrVsTlm(),
                telematicSettingReq.getForwardCollisionSensitivity(),
                telematicSettingReq.getForwardCollisionWarning(),
                telematicSettingReq.getFwrdCamGuidelines(),
                telematicSettingReq.getGreetingLightsEnable(),
                telematicSettingReq.getHandsfreeLiftgate(),
                telematicSettingReq.getHeadlightDip(),
                telematicSettingReq.getHeadlightsOffDelay(),
                telematicSettingReq.getHeadLightWipers(),
                telematicSettingReq.getHillStartAssist(),
                mTelematicSettingReq.getHourMode(),
                telematicSettingReq.getHpUnit(),
                mTelematicSettingReq.getHswTlm(),
                telematicSettingReq.getHwaWhlVib(),
                telematicSettingReq.getIlluminatedApproach(),
                telematicSettingReq.getIntAccentLight(),
                mTelematicSettingReq.getLanguage(),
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
                mTelematicSettingReq.getPhoneRepetition(),
                telematicSettingReq.getPlgAlert(),
                telematicSettingReq.getPrivacyMode(),
                telematicSettingReq.getProximityWu(),
                telematicSettingReq.getRainSensorLevel(),
                telematicSettingReq.getRdyToDrive(),
                telematicSettingReq.getRearBrkAsst(),
                telematicSettingReq.getRemoteDoorUnlock(),
                mTelematicSettingReq.getRemStNrmlStEnbl(),
                mTelematicSettingReq.getRestoreApp(),
                mTelematicSettingReq.getRestoreDefaultSetting(),
                telematicSettingReq.getRkeMemoryLinkEnable(),
                telematicSettingReq.getSdw(),
                telematicSettingReq.getSoundHornLock(),
                telematicSettingReq.getSoundHornRemoteStart(),
                mTelematicSettingReq.getSpeedUnit(),
                telematicSettingReq.getSpeedLockDoorEnable(),
                telematicSettingReq.getSteerDirectLghts(),
                telematicSettingReq.getSteerFeel(),
                telematicSettingReq.getSuspAutoEntExt(),
                telematicSettingReq.getSuspAuxMode(),
                telematicSettingReq.getSuspDispMessage(),
                telematicSettingReq.getSuspTireJack(),
                telematicSettingReq.getSvcDelay(),
                telematicSettingReq.getSvcGuidelines(),
                mTelematicSettingReq.getTemperatureUnit(),
                mTelematicSettingReq.getTheftAlarmNotification(),
                telematicSettingReq.getThirdRowPwRlkt(),
                telematicSettingReq.getTiltMirrRev(),
                telematicSettingReq.getTireFillAlert(),
                mTelematicSettingReq.getTorqueUnit(),
                telematicSettingReq.getTrafficSignInfo(),
                telematicSettingReq.getTrafficSignWarn(),
                mTelematicSettingReq.getTrailName(),
                mTelematicSettingReq.getTyrePressureUnit(),
                telematicSettingReq.getVirtualWall(),
                mTelematicSettingReq.getWiFi(),
                telematicSettingReq.getWindowsWithFob(),
                telematicSettingReq.getFoaAlertType(),
        };
        return vehicleSettingData;
    }

    /**
     * @brief Method to get byte array.
     */
    public byte[] getDataByteDT25() {
        //ADD REMAINING DATA HERE
        TelematicSettingReq telematicSettingReq =
                VsmServiceManager.getInstance().getTelemtaicSettingReq();
        byte[] vehicleSettingData = new byte[]{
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
                mTelematicSettingReq.getCallAction(),
                mTelematicSettingReq.getCallRequest(),
                mTelematicSettingReq.getClearPersonalData(),
                mTelematicSettingReq.getConsumptionUnit(),
                telematicSettingReq.getCorneringEnable(),
                mTelematicSettingReq.getDistanceUnit(),
                telematicSettingReq.getDrlEnable(),
                telematicSettingReq.getDrowsyDriverAlert(),
                telematicSettingReq.getCameraDynamicGrid(),
                mTelematicSettingReq.getEasyExitD(),
                mTelematicSettingReq.getEcMirrorStatus(),
                mTelematicSettingReq.getEngOffPwrDelay(),
                telematicSettingReq.getEpbMaintenanceMode(),
                telematicSettingReq.getFlHsTlm(),
                telematicSettingReq.getFlVsTlm(),
                telematicSettingReq.getFlashLightWLock(),
                telematicSettingReq.getFrHsTlm(),
                telematicSettingReq.getFrVsTlm(),
                telematicSettingReq.getForwardCollisionSensitivity(),
                telematicSettingReq.getForwardCollisionWarning(),
                telematicSettingReq.getFwrdCamGuidelines(),
                telematicSettingReq.getGreetingLightsEnable(),
                telematicSettingReq.getHandsfreeLiftgate(),
                telematicSettingReq.getHeadlightDip(),
                telematicSettingReq.getHeadlightsOffDelay(),
                telematicSettingReq.getHeadLightWipers(),
                telematicSettingReq.getHillStartAssist(),
                mTelematicSettingReq.getHourMode(),
                telematicSettingReq.getHpUnit(),
                mTelematicSettingReq.getHswTlm(),
                telematicSettingReq.getHwaWhlVib(),
                telematicSettingReq.getIlluminatedApproach(),
                telematicSettingReq.getIntAccentLight(),
                mTelematicSettingReq.getLanguage(),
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
                mTelematicSettingReq.getPhoneRepetition(),
                telematicSettingReq.getPlgAlert(),
                telematicSettingReq.getPrivacyMode(),
                telematicSettingReq.getProximityWu(),
                telematicSettingReq.getRainSensorLevel(),
                telematicSettingReq.getRdyToDrive(),
                telematicSettingReq.getRearBrkAsst(),
                telematicSettingReq.getRemoteDoorUnlock(),
                mTelematicSettingReq.getRemStNrmlStEnbl(),
                mTelematicSettingReq.getRestoreApp(),
                mTelematicSettingReq.getRestoreDefaultSetting(),
                telematicSettingReq.getRkeMemoryLinkEnable(),
                telematicSettingReq.getSdw(),
                telematicSettingReq.getSoundHornLock(),
                telematicSettingReq.getSoundHornRemoteStart(),
                mTelematicSettingReq.getSpeedUnit(),
                telematicSettingReq.getSpeedLockDoorEnable(),
                telematicSettingReq.getSteerDirectLghts(),
                telematicSettingReq.getSteerFeel(),
                telematicSettingReq.getSuspAutoEntExt(),
                telematicSettingReq.getSuspAuxMode(),
                telematicSettingReq.getSuspDispMessage(),
                telematicSettingReq.getSuspTireJack(),
                telematicSettingReq.getSvcDelay(),
                telematicSettingReq.getSvcGuidelines(),
                mTelematicSettingReq.getTemperatureUnit(),
                mTelematicSettingReq.getTheftAlarmNotification(),
                telematicSettingReq.getThirdRowPwRlkt(),
                telematicSettingReq.getTiltMirrRev(),
                telematicSettingReq.getTireFillAlert(),
                mTelematicSettingReq.getTorqueUnit(),
                telematicSettingReq.getTrafficSignInfo(),
                telematicSettingReq.getTrafficSignWarn(),
                mTelematicSettingReq.getTrailName(),
                mTelematicSettingReq.getTyrePressureUnit(),
                telematicSettingReq.getVirtualWall(),
                mTelematicSettingReq.getWiFi(),
                telematicSettingReq.getWindowsWithFob(),
                telematicSettingReq.getFoaAlertType(),
            VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF,
            VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF,
                telematicSettingReq.getActiveParkMode(),
                telematicSettingReq.getActiveParkProxChime(),
            0,
            telematicSettingReq.getPowerSideStep(),
            VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF,
                telematicSettingReq.getSuspFlshLghtWithLower(),
                telematicSettingReq.getSuspSoundHrnWithLower(),
                telematicSettingReq.getTrailerBrakeType(),
                telematicSettingReq.getTrailerName(),
                telematicSettingReq.getTrailerSelected(),
                telematicSettingReq.getSaftyTrailerBlindspot(),
        };
        return vehicleSettingData;
    }

    /**
     * @brief Method to get byte array.
     */
    public byte[] getDataByte() {
        TelematicSettingReq telematicSettingReq =
            VsmServiceManager.getInstance().getTelemtaicSettingReq();
        byte[] vehicleSettingData = new byte[]{

            telematicSettingReq.getAmbientLightingLevel(),
            telematicSettingReq.getAutoHighBeamEnable(),
            telematicSettingReq.getBsdEnable(),
            mTelematicSettingReq.getConsumptionUnit(),
            telematicSettingReq.getCorneringEnable(),
            mTelematicSettingReq.getDistanceUnit(),
            telematicSettingReq.getDrlEnable(),
            telematicSettingReq.getExternalLightSensorLevel(),
            telematicSettingReq.getGreetingLightsEnable(),
            telematicSettingReq.getPassiveEntry(),
            telematicSettingReq.getRainSensorLevel(),
            telematicSettingReq.getRemoteDoorUnlock(),
            mTelematicSettingReq.getResetTripA(),
            mTelematicSettingReq.getResetTripB(),
            telematicSettingReq.getSdw(),
            telematicSettingReq.getSdwChimeVolume(),
            telematicSettingReq.getSoundHornLock(),
            telematicSettingReq.getSoundHornRemoteStart(),
            telematicSettingReq.getSpeedLockDoorEnable(),
            mTelematicSettingReq.getTemperatureUnit(),
            mTelematicSettingReq.getLanguage(),
            mTelematicSettingReq.getHourMode(),
            telematicSettingReq.getPamAlertMode(),
            telematicSettingReq.getPamChimeVolumeFront(),
            telematicSettingReq.getPamChimeVolumeRear(),
            telematicSettingReq.getCameraDynamicGrid(),
            telematicSettingReq.getGreetingLightLevel(),
            telematicSettingReq.getAutoParkBrake(),
            telematicSettingReq.getFlHsTlm(),
            telematicSettingReq.getFrHsTlm(),
            telematicSettingReq.getHswTlm(),
            mTelematicSettingReq.getPhoneRepetition(),
            mTelematicSettingReq.getNavigationRepetition(),
        };
        return vehicleSettingData;
    }


    /**
     * @brief Method to get byte array.
     */
    public byte[] getTelematic2DataByte() {
        TelematicSettingReq telematicSettingReq =
            VsmServiceManager.getInstance().getTelemtaicSettingReq();
        byte[] vehicleSettingData = new byte[]{
            telematicSettingReq.getAutoUnlockDoorExit(),
            telematicSettingReq.getFlashLightWLock(),
            telematicSettingReq.getHeadlightsOffDelay(),
            telematicSettingReq.getLdwIntensity(),
            telematicSettingReq.getLdwSensibility(),
            mTelematicSettingReq.getTyrePressureUnit(),
            telematicSettingReq.getForwardCollisionWarning(),
            telematicSettingReq.getForwardCollisionSensitivity(),
            mTelematicSettingReq.getAutoOnComfort(),
            telematicSettingReq.getTsrEnable(),
            telematicSettingReq.getEpbMaintenanceMode(),
            telematicSettingReq.getEvConsumptionUnit(),
            mTelematicSettingReq.getPowerLevel(),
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
        };
        return vehicleSettingData;
    }

    /**
     * @brief Method to get byte array.
     */
    public byte[] getTelematic3DataByte() {
        TelematicSettingReq telematicSettingReq =
            VsmServiceManager.getInstance().getTelemtaicSettingReq();
        byte[] vehicleSettingData = new byte[]{
            telematicSettingReq.getSoundHornLockUnlock(),
            VsmServiceConstants.DEFAULT_BYTE_VALUE_FF,
            VsmServiceConstants.DEFAULT_BYTE_VALUE_FF,
            VsmServiceConstants.DEFAULT_BYTE_VALUE_FF,
            VsmServiceConstants.DEFAULT_BYTE_VALUE_FF,
            VsmServiceConstants.DEFAULT_BYTE_VALUE_FF,
            mTelematicSettingReq.getSpeedUnit(),
            telematicSettingReq.getDrowsyDriverAlert(),
            telematicSettingReq.getAutoHold(),
            telematicSettingReq.getActLaneMgt(),
            telematicSettingReq.getActLaneMgtStrength(),
            VsmServiceConstants.DEFAULT_BYTE_VALUE_FF,
            telematicSettingReq.getHwaWhlVib(),
            telematicSettingReq.getSvcDelay(),
            telematicSettingReq.getSvcGuidelines(),
            telematicSettingReq.getTrafficSignInfo(),
        };
        return vehicleSettingData;
    }

    /**
     * @brief Method to get byte array.
     */
    public byte[] getTelematic4DataByte() {
        TelematicSettingReq telematicSettingReq =
            VsmServiceManager.getInstance().getTelemtaicSettingReq();
        byte[] vehicleSettingData = new byte[]{
            telematicSettingReq.getTrafficSignWarn(),
            telematicSettingReq.getSignCaptureModeReq(),
            telematicSettingReq.getNewSpdZoneInd(),
            telematicSettingReq.getEchargeSocRange(),
            telematicSettingReq.getGreetingLightLevel(),
        };
        return vehicleSettingData;
    }


    /**
     * @brief Method to set Telematic Setting request.
     * @param telematicSettingReq : Instance of TelematicSettingReq
     */
    public void setTelematicSettingReq(TelematicSettingReq telematicSettingReq) {
        entryLog();
        mTelematicSettingReq.setAmbientLightingLevel(telematicSettingReq.getAmbientLightingLevel());
        mTelematicSettingReq.setAutoHighBeamEnable(telematicSettingReq.getAutoHighBeamEnable());
        mTelematicSettingReq.setBsdEnable(telematicSettingReq.getBsdEnable());
        mTelematicSettingReq.setConsumptionUnit(telematicSettingReq.getConsumptionUnit());
        mTelematicSettingReq.setCorneringEnable(telematicSettingReq.getCorneringEnable());
        mTelematicSettingReq.setDistanceUnit(telematicSettingReq.getDistanceUnit());
        mTelematicSettingReq.setDrlEnable(telematicSettingReq.getDrlEnable());
        mTelematicSettingReq.setExternalLightSensorLevel(telematicSettingReq.getExternalLightSensorLevel());
        mTelematicSettingReq.setGreetingLightsEnable(telematicSettingReq.getGreetingLightsEnable());
        mTelematicSettingReq.setPassiveEntry(telematicSettingReq.getPassiveEntry());
        mTelematicSettingReq.setPassiveEntrySelection(telematicSettingReq.getPassiveEntrySelection());
        mTelematicSettingReq.setRainSensorLevel(telematicSettingReq.getRainSensorLevel());
        mTelematicSettingReq.setRemoteDoorUnlock(telematicSettingReq.getRemoteDoorUnlock());
        mTelematicSettingReq.setResetTripA(telematicSettingReq.getResetTripA());
        mTelematicSettingReq.setResetTripB(telematicSettingReq.getResetTripB());
        mTelematicSettingReq.setSdw(telematicSettingReq.getSdw());
        mTelematicSettingReq.setSdwChimeVolume(telematicSettingReq.getSdwChimeVolume());
        mTelematicSettingReq.setSoundHornLock(telematicSettingReq.getSoundHornLock());
        mTelematicSettingReq.setSoundHornRemoteStart(telematicSettingReq.getSoundHornRemoteStart());
        mTelematicSettingReq.setSpeedLockDoorEnable(telematicSettingReq.getSpeedLockDoorEnable());
        mTelematicSettingReq.setTemperatureUnit(telematicSettingReq.getTemperatureUnit());
        mTelematicSettingReq.setLanguage(telematicSettingReq.getLanguage());
        mTelematicSettingReq.setHourMode(telematicSettingReq.getHourMode());
        mTelematicSettingReq.setmPamAlertMode(telematicSettingReq.getPamAlertMode());
        mTelematicSettingReq.setmPamChimeVolumeFront(telematicSettingReq.getPamChimeVolumeFront());
        mTelematicSettingReq.setPamChimeVolumeRear(telematicSettingReq.getPamChimeVolumeRear());


        mTelematicSettingReq.setAutoUnlockDoorExit(telematicSettingReq.getAutoUnlockDoorExit());
        mTelematicSettingReq.setFlashLightWLock(telematicSettingReq.getFlashLightWLock());
        mTelematicSettingReq.setHeadlightsOffDelay(telematicSettingReq.getHeadlightsOffDelay());
        mTelematicSettingReq.setLdwIntensity(telematicSettingReq.getLdwIntensity());
        mTelematicSettingReq.setLdwSensibility(telematicSettingReq.getLdwSensibility());
        mTelematicSettingReq.setTyrePressureUnit(telematicSettingReq.getTyrePressureUnit());
        mTelematicSettingReq.setForwardCollisionWarning(telematicSettingReq.getForwardCollisionWarning());
        mTelematicSettingReq.setForwardCollisionSensitivity(telematicSettingReq.getForwardCollisionSensitivity());
        mTelematicSettingReq.setAutoOnComfort(telematicSettingReq.getRemStNrmlStEnbl());
        mTelematicSettingReq.setRemStNrmlStEnbl(telematicSettingReq.getRemStNrmlStEnbl());
        mTelematicSettingReq.setTrafficSignAssist(telematicSettingReq.getTrafficSignAssist());
        mTelematicSettingReq.setDynamicGrid(telematicSettingReq.getCameraDynamicGrid());
        mTelematicSettingReq.setEcMirrorStatus(telematicSettingReq.getEcMirrorStatus());
        mTelematicSettingReq.setGreetingLightsEnable(telematicSettingReq.getGreetingLightsEnable());
        mTelematicSettingReq.setGreetingLightLevel(telematicSettingReq.getGreetingLightLevel());
        mTelematicSettingReq.setTrailerLengthBsa(telematicSettingReq.getTrailerLengthBsa());


        mTelematicSettingReq.setActLaneMgt(telematicSettingReq.getActLaneMgt());
        mTelematicSettingReq.setActLaneMgtStrength(telematicSettingReq.getActLaneMgtStrength());
        mTelematicSettingReq.setAutoFoldMirr(telematicSettingReq.getAutoFoldMirr());
        mTelematicSettingReq.setAutoShowOffRoad(telematicSettingReq.getAutoShowOffRoad());
        mTelematicSettingReq.setBackupCamDelay(telematicSettingReq.getBackupCamDelay());
        mTelematicSettingReq.setCallAction(telematicSettingReq.getCallAction());
        mTelematicSettingReq.setCallRequest(telematicSettingReq.getCallRequest());
        mTelematicSettingReq.setClearPersonalData(telematicSettingReq.getClearPersonalData());
        mTelematicSettingReq.setDrowsyDriverAlert(telematicSettingReq.getDrowsyDriverAlert());
        mTelematicSettingReq.setEasyExitD(telematicSettingReq.getEasyExitD());
        mTelematicSettingReq.setEngOffPwrDelay(telematicSettingReq.getEngOffPwrDelay());
        mTelematicSettingReq.setFlHsTlm(telematicSettingReq.getFlHsTlm());
        mTelematicSettingReq.setFlVsTlm(telematicSettingReq.getFlVsTlm());
        mTelematicSettingReq.setFrHsTlm(telematicSettingReq.getFrHsTlm());
        mTelematicSettingReq.setFrVsTlm(telematicSettingReq.getFrVsTlm());
        mTelematicSettingReq.setFwrdCamGuidelines(telematicSettingReq.getFwrdCamGuidelines());
        mTelematicSettingReq.setHandsfreeLiftgate(telematicSettingReq.getHandsfreeLiftgate());
        mTelematicSettingReq.setHeadlightDip(telematicSettingReq.getHeadlightDip());
        mTelematicSettingReq.setHeadLightWipers(telematicSettingReq.getHeadLightWipers());
        mTelematicSettingReq.setHillStartAssist(telematicSettingReq.getHillStartAssist());
        mTelematicSettingReq.setHpUnit(telematicSettingReq.getHpUnit());
        mTelematicSettingReq.setHwTlm(telematicSettingReq.getHswTlm());
        mTelematicSettingReq.setHwaWhlVib(telematicSettingReq.getHwaWhlVib());
        mTelematicSettingReq.setIlluminatedApproach(telematicSettingReq.getIlluminatedApproach());
        mTelematicSettingReq.setIntAccentLight(telematicSettingReq.getIntAccentLight());
        mTelematicSettingReq.setMotorizedBelt(telematicSettingReq.getMotorizedBelt());
        mTelematicSettingReq.setNavigationRepetition(telematicSettingReq.getNavigationRepetition());
        mTelematicSettingReq.setNewSpdZoneInd(telematicSettingReq.getNewSpdZoneInd());
        mTelematicSettingReq.setNightVision(telematicSettingReq.getNightVision());
        mTelematicSettingReq.setPaddleShifter(telematicSettingReq.getPaddleShifter());
        mTelematicSettingReq.setPedEmBrkWarnAct(telematicSettingReq.getPedEmBrkWarnAct());
        mTelematicSettingReq.setPhoneRepetition(telematicSettingReq.getPhoneRepetition());
        mTelematicSettingReq.setPlgAlert(telematicSettingReq.getPlgAlert());
        mTelematicSettingReq.setPrivacyMode(telematicSettingReq.getPrivacyMode());
        mTelematicSettingReq.setProximityWu(telematicSettingReq.getProximityWu());
        mTelematicSettingReq.setRdyToDrive(telematicSettingReq.getRdyToDrive());
        mTelematicSettingReq.setRearBrkAsst(telematicSettingReq.getRearBrkAsst());
        mTelematicSettingReq.setRestoreApp(telematicSettingReq.getRestoreApp());
        mTelematicSettingReq.setRestoreDefaultSetting(telematicSettingReq.getRestoreDefaultSetting());
        mTelematicSettingReq.setRkeMemoryLinkEnable(telematicSettingReq.getRkeMemoryLinkEnable());
        mTelematicSettingReq.setSpeedUnit(telematicSettingReq.getSpeedUnit());
        mTelematicSettingReq.setSteerFeel(telematicSettingReq.getSteerFeel());
        mTelematicSettingReq.setSuspAutoEntExt(telematicSettingReq.getSuspAutoEntExt());
        mTelematicSettingReq.setSuspAuxMode(telematicSettingReq.getSuspAuxMode());
        mTelematicSettingReq.setSuspDispMessage(telematicSettingReq.getSuspDispMessage());
        mTelematicSettingReq.setSuspTireJack(telematicSettingReq.getSuspTireJack());
        mTelematicSettingReq.setSvcDelay(telematicSettingReq.getSvcDelay());
        mTelematicSettingReq.setSvcGuidelines(telematicSettingReq.getSvcGuidelines());
        mTelematicSettingReq.setTheftAlarmNotification(telematicSettingReq.getTheftAlarmNotification());
        mTelematicSettingReq.setThirdRowPwRlkt(telematicSettingReq.getThirdRowPwRlkt());
        mTelematicSettingReq.setTiltMirrRev(telematicSettingReq.getTiltMirrRev());
        mTelematicSettingReq.setTireFillAlert(telematicSettingReq.getTireFillAlert());
        mTelematicSettingReq.setTorqueUnit(telematicSettingReq.getTorqueUnit());
        mTelematicSettingReq.setTrafficSignWarn(telematicSettingReq.getTrafficSignWarn());
        mTelematicSettingReq.setTrailName(telematicSettingReq.getTrailName());
        mTelematicSettingReq.setVirtualWall(telematicSettingReq.getVirtualWall());
        mTelematicSettingReq.setWiFi(telematicSettingReq.getWiFi());
        mTelematicSettingReq.setWindowsWithFob(telematicSettingReq.getWindowsWithFob());

        mTelematicSettingReq.setRemStNrmlStEnbl(telematicSettingReq.getRemStNrmlStEnbl());
        mTelematicSettingReq.setTsrEnable(telematicSettingReq.getTsrEnable());
        mTelematicSettingReq.setEpbMaintenanceMode(telematicSettingReq.getEpbMaintenanceMode());
        mTelematicSettingReq.setEvConsumptionUnit(telematicSettingReq.getEvConsumptionUnit());
        mTelematicSettingReq.setPowerLevel(telematicSettingReq.getPowerLevel());
        mTelematicSettingReq.setProfileNumber(telematicSettingReq.getProfileNumber());
        mTelematicSettingReq.setProfileSaveRecall(telematicSettingReq.getProfileSaveRecall());

        mTelematicSettingReq.setSteerDirectLghts(telematicSettingReq.getSteerDirectLghts());
        mTelematicSettingReq.setTrafficSignInfo(telematicSettingReq.getTrafficSignInfo());
        mTelematicSettingReq.seteSava(telematicSettingReq.geteSave());
        mTelematicSettingReq.setAutoHold(telematicSettingReq.getAutoHold());
        mTelematicSettingReq.setSignCaptureModeReq(telematicSettingReq.getSignCaptureModeReq());
        mTelematicSettingReq.setEchargeSocRange(telematicSettingReq.getEchargeSocRange());


        exitLog();
    }

    /**
     * @brief Method to get Telematic Setting request.
     * @return TelematicSettingReq : Instance of TelematicSettingReq
     */
    public TelematicSettingReq getTelematicSettingReq() {
        entryLog();
        exitLog();
        return mTelematicSettingReq;
    }

    /**
     * @brief This overridden class is to compare the object of this class are equal.
     * @param obj : Object of AbstractCommand.
     * @return boolean : Returns true if the objects are equal.
     */
    @Override
    public boolean equals(Object obj) {
        boolean equalCheck = false;
        if (obj != null) {
            if (obj.getClass() == this.getClass()) {
                TelematicProfileData telematicProfileData = (TelematicProfileData) obj;
                if (telematicProfileData.getTelematicSettingReq().equals(mTelematicSettingReq)) {
                    equalCheck = true;
                }
            }
        }
        return equalCheck;
    }

    /**
     * @brief This method return the hash value of the class object.
     * @return int : Hash value.
     */
    @Override
    public int hashCode() {
        return mTelematicSettingReq.hashCode();
    }
}
