/**
 * @file      TelematicsIpcSettingRequest.java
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
public class TelematicsIpcSettingRequest extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected TelematicsIpcSettingRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief  Default constructor
     */
    public TelematicsIpcSettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_REQUEST);
        super.setSubCmd(VCpuCommands.SUBCMD_IPC_VEHICLE_STATUS_GETTING_REQ);
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public TelematicsIpcSettingRequest(int settingId, int settingValue, TelematicSettingReq
        telematicSettingReq) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_REQUEST);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ);
        super.setData(fillData(settingId, settingValue, telematicSettingReq));
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public TelematicsIpcSettingRequest(byte[] data) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_REQUEST);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ);
        super.setData(data);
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
            case IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING:
                telematicSettingReq.setAmbientLightingLevel((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:
                telematicSettingReq.setAutoHighBeamEnable((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT:
                telematicSettingReq.setBsdEnable((byte) settingValue);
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
            case IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:
                telematicSettingReq.setDrlEnable((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY:
                telematicSettingReq.setExternalLightSensorLevel((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS:
                telematicSettingReq.setGreetingLightsEnable((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY:
                telematicSettingReq.setPassiveEntry((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR:
                telematicSettingReq.setRainSensorLevel((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK:
                telematicSettingReq.setRemoteDoorUnlock((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.RESET_TRIP_A:
                telematicSettingReq.setResetTripA((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.RESET_TRIP_B:
                telematicSettingReq.setResetTripB((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SDW_SETTING:
                telematicSettingReq.setSdw((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.SDW_CHIME_VOLUME:
                telematicSettingReq.setSdwChimeVolume((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK:
                telematicSettingReq.setSoundHornLock((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:
                telematicSettingReq.setSoundHornRemoteStart((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS:
                telematicSettingReq.setSpeedLockDoorEnable((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.UNITS_TEMPERATURE:
                telematicSettingReq.setTemperatureUnit((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.LANGUAGE:
                telematicSettingReq.setLanguage((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.TIME_FORMAT_12_24:
                telematicSettingReq.setHourMode((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.PAM_ALERT_MODE:
                telematicSettingReq.setPamAlertMode((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME:
                telematicSettingReq.setPamChimeVolumeFront((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME:
                telematicSettingReq.setPamChimeVolumeRear((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID:
                telematicSettingReq.setDynamicGrid((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL:
                telematicSettingReq.setGreetingLightLevel((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE:
                telematicSettingReq.setAutoParkBrake((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.FL_HS_TLM:
                telematicSettingReq.setFlHsTlm((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.FR_HS_TLM:
                telematicSettingReq.setFrHsTlm((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.HSW_TLM:
                telematicSettingReq.setHswTlm((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION:
                telematicSettingReq.setPhoneRepetition((byte) settingValue);
                break;
            case IpcManagerConstants.Kind.NAVIGATION_REPETITION:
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
