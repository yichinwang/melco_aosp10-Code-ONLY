/**
 * @file      TelematicsClimateSettingRequest.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to setting status change request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacUtil;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *          command related to setting status change request.
 */
public class TelematicsClimateSettingRequest extends AbstractCommand {

    /**
     * instance of Util
     */
    private HvacUtil mHvacUtil = new HvacUtil();

    /**
     * @brief Parameterized constructor
     */
    public TelematicsClimateSettingRequest(int settingId, int settingValue, TelematicsClimateReq
        telematicClimateReq) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_CLIMATE_SETTING_REQ);
        super.setData(fillData(settingId, settingValue, telematicClimateReq));
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public TelematicsClimateSettingRequest() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_CLIMATE_SETTING_REQ);
        exitLog();
    }

    /**
     * @brief Method to fill the data.
     * @param settingId : setting id.
     * @param settingValue : property value.
     * @return byte[] : byte array
     */
    private byte[] fillData(int settingId, int settingValue, TelematicsClimateReq telematicClimateReq) {
        entryLog();
        switch (settingId) {
            case HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION:
                telematicClimateReq.setAirCondition(mHvacUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION:
                telematicClimateReq.setMaxAirCondition(mHvacUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE:
                telematicClimateReq.setAuto(mHvacUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION:
                telematicClimateReq.setRecirc(mHvacUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_WINDSHIELD:
                telematicClimateReq.setModeDefrost(mHvacUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_PANEL:
                telematicClimateReq.setModePanel(mHvacUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_FLOOR:
                telematicClimateReq.setModeFloor(mHvacUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue));
                break;

            case HvacServiceInterfaceConstants.FeatureKind.SYNC:
                telematicClimateReq.setSync(mHvacUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue));
                break;

            case HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER:
                telematicClimateReq.setHvacPower(mHvacUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue));
                break;

            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_PANEL:
            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_FLOOR:
            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_BILVI:
            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_MIX:
            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_DEFROST:
                telematicClimateReq.setModeReq(mHvacUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_INCREASE:
                telematicClimateReq.setFuncReq(mHvacUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_DECREASE:
                telematicClimateReq.setFuncReq(mHvacUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_SELECT:
                telematicClimateReq.setFuncReq(mHvacUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_INCREASE:
            case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_DECREASE:
            case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_SELECT:
                // To do
                break;
            default:
                break;

        }
        byte[] climateSettingData = new byte[]{

                telematicClimateReq.getAirCondition(),
                telematicClimateReq.getMaxAirCondition(),
                telematicClimateReq.getAuto(),
                telematicClimateReq.getFrontDefrost(),
                telematicClimateReq.getRearDefrost(),
                telematicClimateReq.getMaxDefrost(),
                telematicClimateReq.getModeDefrost(),
                telematicClimateReq.getModePanel(),
                telematicClimateReq.getModeFloor(),
                telematicClimateReq.getRecirc(),
                telematicClimateReq.getHvacPower(),
                telematicClimateReq.getFuncReq(),
                telematicClimateReq.getJumpVal(),
                telematicClimateReq.getModeReq(),
                telematicClimateReq.getSync(),
        };

        exitLog();
        return climateSettingData;
    }

    /**
     * @brief Method to assign the request data.
     * @param telematicClimateReq : telematics climate req object.
     */
    public void assignRequestData(TelematicsClimateReq telematicClimateReq) {
        entryLog();
        super.setData(setRequestData(telematicClimateReq));
        exitLog();
    }

    /**
     * @brief Method to fill the data.
     * @param telematicClimateReq : request data.
     * @return byte[] : byte array
     */
    private byte[] setRequestData(TelematicsClimateReq
            telematicClimateReq) {

        entryLog();
        byte[] climateSettingData = new byte[]{

                telematicClimateReq.getAirCondition(),
                telematicClimateReq.getMaxAirCondition(),
                telematicClimateReq.getAuto(),
                telematicClimateReq.getFrontDefrost(),
                telematicClimateReq.getRearDefrost(),
                telematicClimateReq.getMaxDefrost(),
                telematicClimateReq.getModeDefrost(),
                telematicClimateReq.getModePanel(),
                telematicClimateReq.getModeFloor(),
                telematicClimateReq.getRecirc(),
                telematicClimateReq.getHvacPower(),
                telematicClimateReq.getFuncReq(),
                telematicClimateReq.getJumpVal(),
                telematicClimateReq.getModeReq(),
                telematicClimateReq.getSync(),
                telematicClimateReq.getHeatedSeatFl(),
                telematicClimateReq.getHeatedSeatFr(),
        };

        exitLog();
        return climateSettingData;
    }

}
