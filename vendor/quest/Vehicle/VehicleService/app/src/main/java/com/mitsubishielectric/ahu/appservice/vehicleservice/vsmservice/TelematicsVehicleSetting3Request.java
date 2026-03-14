/**
 * @file      TelematicsVehicleSetting3Request.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to telematic vehicle setting3 request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *        generate command related to telematic vehicle setting3 request.
 */
public class TelematicsVehicleSetting3Request extends AbstractCommand {

    /**
     * Default Constructor.
     */
    public TelematicsVehicleSetting3Request() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        super.setData(data);
        exitLog();
    }

    /**
     * @brief Parameterized Constructor
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    protected TelematicsVehicleSetting3Request(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public TelematicsVehicleSetting3Request(byte[] data) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        super.setData(data);
        exitLog();
    }

    /**
     * @brief Parameterized constructor.
     */
    public TelematicsVehicleSetting3Request(int settingId, int settingValue, TelematicSettingReq
            telematicSettingReq) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        super.setData(fillData(settingId, settingValue, telematicSettingReq));
        exitLog();
    }

    /**
     * @brief Method to assign the request data.
     * @param telematicSetting3Req : telematic setting3 req..
     */
    public void assignRequestData(TelematicSetting3Req telematicSetting3Req) {
        entryLog();
        super.setData(fillData(telematicSetting3Req));
        exitLog();
    }

    /**
     * @brief Method to fill the data.
     * @param telematicSetting3Req : telematic setting3 request.
     * @return byte[] : byte array
     */
    private byte[] fillData(TelematicSetting3Req telematicSetting3Req) {

        entryLog();
        byte[] vehicleSettingData = new byte[]{
                telematicSetting3Req.getSoundHornLockUnlock(),
                telematicSetting3Req.getHeatedSeatFl(),
                telematicSetting3Req.getHeatedSeatFr(),
                telematicSetting3Req.getVentedSeatFl(),
                telematicSetting3Req.getVentedSeatFr(),
                telematicSetting3Req.getHeatedSteering(),
                telematicSetting3Req.getSpeedUnit(),
                telematicSetting3Req.getDrowsyDriverAlert(),
                telematicSetting3Req.getAutoHold(),
        };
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
        byte[] vehicleSettingData = new byte[]{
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
                telematicSettingReq.getReserved(),
                telematicSettingReq.getHwaWhlVib(),
                telematicSettingReq.getSvcDelay(),
                telematicSettingReq.getSvcGuidelines(),
                telematicSettingReq.getTrafficSignInfo(),
        };
        return vehicleSettingData;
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
                TelematicsVehicleSetting3Request telematicVehicleSetting3Request
                        = (TelematicsVehicleSetting3Request) obj;
                equalCheck = ((int) telematicVehicleSetting3Request
                        .getData()[VehicleServiceConstants.DEFAULT_INT_VALUE] == (int)
                        super.getData()[VehicleServiceConstants.DEFAULT_INT_VALUE]);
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
        return (int) super.getData()[VehicleServiceConstants.DEFAULT_INT_VALUE];
    }
}
