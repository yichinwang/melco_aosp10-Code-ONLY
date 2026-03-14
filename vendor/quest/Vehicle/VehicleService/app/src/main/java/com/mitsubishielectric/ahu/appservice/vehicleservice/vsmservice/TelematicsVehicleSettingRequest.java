/**
 * @file      TelematicsVehicleSettingRequest.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to setting status change request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Sarita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants.DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *          command related to setting status change request.
 */
public class TelematicsVehicleSettingRequest extends AbstractCommand {

    /**
     * instance of Util
     */
    private Util mUtil = new Util();

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected TelematicsVehicleSettingRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief  Default constructor
     */
    public TelematicsVehicleSettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_IPC_VEHICLE_SETTING_STATUS_GETTING_REQ);
        super.setData(new byte[DEFAULT_VALUE]);
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public TelematicsVehicleSettingRequest(int settingId, int settingValue, TelematicSettingReq
        telematicSettingReq) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        super.setData(fillData(settingId, settingValue, telematicSettingReq));
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public TelematicsVehicleSettingRequest(TelematicSettingReq telematicSettingReq, int vehicleModel) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        super.setData(fillData(telematicSettingReq, vehicleModel));
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public TelematicsVehicleSettingRequest(byte[] data) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        super.setData(data);
        exitLog();
    }

    /**
     * @brief Method to fill the data.
     * @param telematicSettingReq : telematic setting request.
     * @return byte[] : byte array
     */
    private byte[] fillData(TelematicSettingReq telematicSettingReq, int vehicleModel) {
        entryLog();
        byte[] vehicleSettingData = null;
        if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE) {
            vehicleSettingData = new byte[]{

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
                    telematicSettingReq.getForwardCollisionSensitivity(),
                    telematicSettingReq.getForwardCollisionWarning(),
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
                    telematicSettingReq.getTheftAlarmNotification(),
                    telematicSettingReq.getThirdRowPwRlkt(),
                    telematicSettingReq.getTiltMirrRev(),
                    telematicSettingReq.getTireFillAlert(),
                    telematicSettingReq.getTorqueUnit(),
                    telematicSettingReq.getTrafficSignInfo(),
                    telematicSettingReq.getTrafficSignWarn(),
                    telematicSettingReq.getTrailName(),
                    telematicSettingReq.getTyrePressureUnit(),
                    telematicSettingReq.getVirtualWall(),
                    telematicSettingReq.getWiFi(),
                    telematicSettingReq.getWindowsWithFob(),
            };
        } else {
            vehicleSettingData = new byte[]{

                    telematicSettingReq.getAmbientLightingLevel(),
                    telematicSettingReq.getAutoHighBeamEnable(),
                    telematicSettingReq.getBsdEnable(),
                    telematicSettingReq.getConsumptionUnit(),
                    telematicSettingReq.getCorneringEnable(),
                    telematicSettingReq.getDistanceUnit(),
                    telematicSettingReq.getDrlEnable(),
                    telematicSettingReq.getExternalLightSensorLevel(),
                    telematicSettingReq.getGreetingLightsEnable(),
                    telematicSettingReq.getPassiveEntry(),
                    telematicSettingReq.getRainSensorLevel(),
                    telematicSettingReq.getRemoteDoorUnlock(),
                    telematicSettingReq.getResetTripA(),
                    telematicSettingReq.getResetTripB(),
                    telematicSettingReq.getSdw(),
                    telematicSettingReq.getSdwChimeVolume(),
                    telematicSettingReq.getSoundHornLock(),
                    telematicSettingReq.getSoundHornRemoteStart(),
                    telematicSettingReq.getSpeedLockDoorEnable(),
                    telematicSettingReq.getTemperatureUnit(),
                    telematicSettingReq.getLanguage(),
                    telematicSettingReq.getHourMode(),
                    telematicSettingReq.getPamAlertMode(),
                    telematicSettingReq.getPamChimeVolumeFront(),
                    telematicSettingReq.getPamChimeVolumeRear(),
                    telematicSettingReq.getCameraDynamicGrid(),
                    telematicSettingReq.getEcMirrorStatus(),
                    telematicSettingReq.getHwaWhlVib(),
                    telematicSettingReq.getEpbMaintenanceMode(),
                    telematicSettingReq.getTireFillAlert(),
                    telematicSettingReq.getTyrePressureUnit(),
                    telematicSettingReq.getGreetingLightLevel(),
                    telematicSettingReq.getAutoParkBrake(),
                    telematicSettingReq.getFlHsTlm(),
                    telematicSettingReq.getFrHsTlm(),
                    telematicSettingReq.getHswTlm(),
                    telematicSettingReq.getPhoneRepetition(),
                    telematicSettingReq.getPhoneRepetition(),
            };
        }
        exitLog();
        return vehicleSettingData;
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

            case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING:

                telematicSettingReq.setAmbientLightingLevel(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS));
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:

                telematicSettingReq.setAutoHighBeamEnable(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS));
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT:

                telematicSettingReq.setBsdEnable(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .SAFETY_AND_ASSISTANCE));
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION:

                telematicSettingReq.setConsumptionUnit(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.UNITS));
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS:

                telematicSettingReq.setCorneringEnable(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS));
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE:

                telematicSettingReq.setDistanceUnit(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.UNITS));
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:

                telematicSettingReq.setDrlEnable(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS));
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY:

                telematicSettingReq.setExternalLightSensorLevel(mUtil
                    .getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants.Kind
                            .LIGHTS));
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS:

                telematicSettingReq.setGreetingLightsEnable(mUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS));
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL:

                telematicSettingReq.setGreetingLightLevel(mUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS));
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY:

                telematicSettingReq.setPassiveEntry(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK));
                break;

            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR:

                telematicSettingReq.setRainSensorLevel(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.MIRRORS));
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK:

                telematicSettingReq.setRemoteDoorUnlock(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK));
                break;

            case VsmServiceInterfaceConstants.Kind.SDW_SETTING:

                telematicSettingReq.setSdw(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .SAFETY_AND_ASSISTANCE));
                break;

            case VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME:

                telematicSettingReq.setSdwChimeVolume(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .SAFETY_AND_ASSISTANCE));
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK:

                telematicSettingReq.setSoundHornLock(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK));
                break;

            case VsmServiceInterfaceConstants.Kind.RESET_TRIP_A:

                telematicSettingReq.setResetTripA(VsmServiceConstants.RESET_TRIP_BYTE);
                break;

            case VsmServiceInterfaceConstants.Kind.RESET_TRIP_B:

                telematicSettingReq.setResetTripB(VsmServiceConstants.RESET_TRIP_BYTE);
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:

                telematicSettingReq.setSoundHornRemoteStart(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK));
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS:

                telematicSettingReq.setSpeedLockDoorEnable(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK));
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE:

                telematicSettingReq.setTemperatureUnit(mUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.UNITS));
                break;

            case VsmServiceInterfaceConstants.Kind.LANGUAGE:

                telematicSettingReq.setLanguage(mUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants.Kind.LANGUAGE));
                break;

            case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24:

                telematicSettingReq.setHourMode(mUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE));
                break;

            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE:

                telematicSettingReq.setmPamAlertMode((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:

                telematicSettingReq.setmPamChimeVolumeFront((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:

                telematicSettingReq.setPamChimeVolumeRear((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID:

                telematicSettingReq.setDynamicGrid(mUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants.Kind.CAMERA));
                break;

            case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS:

                telematicSettingReq.setEcMirrorStatus(mUtil.getControlsServicePropertyConstant(
                        VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS));
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_FILL_ALERT:

                telematicSettingReq.setTireFillAlert(mUtil.getControlsServicePropertyConstant(
                        VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_FILL_ALERT));
                break;

            case VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE:

                telematicSettingReq.setAutoParkBrake(mUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants.Kind.BRAKES));
                break;

            case VsmServiceInterfaceConstants.Kind.FL_HS_TLM:

                telematicSettingReq.setFlHsTlm((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.FR_HS_TLM:

                telematicSettingReq.setFrHsTlm((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.HSW_TLM:

                telematicSettingReq.setHwTlm((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.PHONE_REPETITION:

                telematicSettingReq.setPhoneRepetition((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION:

                telematicSettingReq.setNavigationRepetition((byte) settingValue);
                break;

            default:
                break;

        }
        byte[] vehicleSettingData = new byte[]{

            telematicSettingReq.getAmbientLightingLevel(),
            telematicSettingReq.getAutoHighBeamEnable(),
            telematicSettingReq.getBsdEnable(),
            telematicSettingReq.getConsumptionUnit(),
            telematicSettingReq.getCorneringEnable(),
            telematicSettingReq.getDistanceUnit(),
            telematicSettingReq.getDrlEnable(),
            telematicSettingReq.getExternalLightSensorLevel(),
            telematicSettingReq.getGreetingLightsEnable(),
            telematicSettingReq.getPassiveEntry(),
            telematicSettingReq.getRainSensorLevel(),
            telematicSettingReq.getRemoteDoorUnlock(),
            telematicSettingReq.getResetTripA(),
            telematicSettingReq.getResetTripB(),
            telematicSettingReq.getSdw(),
            telematicSettingReq.getSdwChimeVolume(),
            telematicSettingReq.getSoundHornLock(),
            telematicSettingReq.getSoundHornRemoteStart(),
            telematicSettingReq.getSpeedLockDoorEnable(),
            telematicSettingReq.getTemperatureUnit(),
            telematicSettingReq.getLanguage(),
            telematicSettingReq.getHourMode(),
            telematicSettingReq.getPamAlertMode(),
            telematicSettingReq.getPamChimeVolumeFront(),
            telematicSettingReq.getPamChimeVolumeRear(),
            telematicSettingReq.getCameraDynamicGrid(),
            telematicSettingReq.getEcMirrorStatus(),
            telematicSettingReq.getHwaWhlVib(),
            telematicSettingReq.getEpbMaintenanceMode(),
            telematicSettingReq.getTireFillAlert(),
            telematicSettingReq.getTyrePressureUnit(),
            telematicSettingReq.getGreetingLightLevel(),
            telematicSettingReq.getAutoParkBrake(),
            telematicSettingReq.getFlHsTlm(),
            telematicSettingReq.getFrHsTlm(),
            telematicSettingReq.getHswTlm(),
            telematicSettingReq.getPhoneRepetition(),
                telematicSettingReq.getNavigationRepetition(),
        };

        exitLog();
        return vehicleSettingData;
    }


}
