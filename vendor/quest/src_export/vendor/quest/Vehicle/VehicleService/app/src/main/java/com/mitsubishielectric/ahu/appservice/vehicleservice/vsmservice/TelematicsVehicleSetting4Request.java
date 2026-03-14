/**
 * @file      TelematicsVehicleSetting4Request.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to telematic vehicle setting3 request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;


/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *        generate command related to telematic vehicle setting4 request.
 */
public class TelematicsVehicleSetting4Request extends AbstractCommand {

    /**
     * Default Constructor.
     */
    public TelematicsVehicleSetting4Request() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_IPC_VEHICLE_SETTING4_STATUS_GETTING_REQ);
        super.setData(data);
        exitLog();
    }

    /**
     * @brief Parameterized Constructor
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    protected TelematicsVehicleSetting4Request(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public TelematicsVehicleSetting4Request(byte[] data) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ);
        super.setData(data);
        exitLog();
    }

    /**
     * @brief Parameterized constructor.
     */
    public TelematicsVehicleSetting4Request(int settingId, int settingValue, TelematicSettingReq
            telematicSettingReq) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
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
            case IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS:
                telematicSettingReq.setHeadLightWipers((byte) settingValue);
                break;
            default:
                break;

        }
        byte[] vehicleSettingData = new byte[]{
                telematicSettingReq.getTrafficSignWarn(),
                telematicSettingReq.getSignCaptureModeReq(),
                telematicSettingReq.getNewSpdZoneInd(),
                telematicSettingReq.getEchargeSocRange(),
                telematicSettingReq.getGreetingLightLevel(),
                telematicSettingReq.getHeadLightWipers(),
        };

        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "TelematicsVehicleSetting4Request Data = " + Arrays.toString(vehicleSettingData));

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
                TelematicsVehicleSetting4Request telematicVehicleSetting4Request
                        = (TelematicsVehicleSetting4Request) obj;
                equalCheck = ((int) telematicVehicleSetting4Request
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
