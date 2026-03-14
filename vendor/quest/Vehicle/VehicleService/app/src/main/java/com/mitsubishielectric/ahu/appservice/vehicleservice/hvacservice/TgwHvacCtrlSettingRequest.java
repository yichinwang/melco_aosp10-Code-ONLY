/**
 * @file TgwHvacCtrlSettingRequest.java
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *     generate command related to setting status change request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Dhanya T
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacUtil;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *     command related to setting status change request.
 */
public class TgwHvacCtrlSettingRequest extends AbstractCommand {

    /**
     * instance of Util
     */
    private HvacUtil mHvacUtil = new HvacUtil();

    /**
     * @brief Parameterized constructor
     */
    public TgwHvacCtrlSettingRequest(int settingId, int settingValue, TgwHvacCtrlReq
        tgwHvacCtrlReq) {
        TraceLog.entryLog();

        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TGW_HVAC_CTRL_SETTING_REQ);
        super.setData(fillData(settingId, settingValue, tgwHvacCtrlReq));
        TraceLog.exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public TgwHvacCtrlSettingRequest() {
        TraceLog.entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TGW_HVAC_CTRL_SETTING_REQ);
        TraceLog.exitLog();
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte[] : byte array
     * @brief Method to fill the data.
     */
    private byte[] fillData(int settingId, int settingValue, TgwHvacCtrlReq tgwHvacCtrlReq) {
        TraceLog.entryLog();
        switch (settingId) {
            case HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION:
                tgwHvacCtrlReq.setAirCondition(mHvacUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION:
                TraceLog.log(Log.INFO, HvacServiceConstants.TAG,
                    "fillData setMaxAirCondition " + "presstatus : "
                        + mHvacUtil.getCpuComServicePropertyConstant(settingId, settingValue));
                tgwHvacCtrlReq.setMaxAirCondition(mHvacUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE:
                tgwHvacCtrlReq.setAuto(mHvacUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION:
                tgwHvacCtrlReq.setRecirc(mHvacUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER:
                tgwHvacCtrlReq.setHvacPower(mHvacUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.SYNC:
                tgwHvacCtrlReq.setSync(mHvacUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_SELECT:
                tgwHvacCtrlReq.setFuncReq(mHvacUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_PANEL:
            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_FLOOR:
            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_BILVI:
            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_MIX:
                tgwHvacCtrlReq.setModeReq(mHvacUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE:
                tgwHvacCtrlReq.setRearAuto(mHvacUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER:
                tgwHvacCtrlReq.setRearPower(mHvacUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_FLOOR:
            case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE_PANEL:
                tgwHvacCtrlReq.setRearModeReq((mHvacUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue)));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_SELECT:
            case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_INCREASE:
            case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_DECREASE:
                tgwHvacCtrlReq.setRearFuncReq((mHvacUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue)));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK:
                tgwHvacCtrlReq.setRearLock((mHvacUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue)));
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC:
                tgwHvacCtrlReq.setRearSyncReq((mHvacUtil.getCpuComServicePropertyConstant(
                    settingId, settingValue)));
                break;
            default:
                break;
        }

        byte[] climateSettingData = new byte[]{
            tgwHvacCtrlReq.getModeReq(),
            tgwHvacCtrlReq.getMaxAirCondition(),
            tgwHvacCtrlReq.getJumpVal(),
            tgwHvacCtrlReq.getAirCondition(),
            tgwHvacCtrlReq.getHvacPower(),
            tgwHvacCtrlReq.getAuto(),
            tgwHvacCtrlReq.getRecirc(),
            tgwHvacCtrlReq.getSync(),
            tgwHvacCtrlReq.getRearDefrost(),
            tgwHvacCtrlReq.getFuncReq(),
            tgwHvacCtrlReq.getRearAuto(),
            tgwHvacCtrlReq.getRearPower(),
            tgwHvacCtrlReq.getRearModeReq(),
            tgwHvacCtrlReq.getRearFuncReq(),
            tgwHvacCtrlReq.getRearSyncReq(),
            tgwHvacCtrlReq.getRearLock(),
        };

        TraceLog.exitLog();
        return climateSettingData;
    }

    /**
     * @param tgwHvacCtrlReq : tgwHvacCtrl req object.
     * @brief Method to assign the request data.
     */
    public void assignRequestData(TgwHvacCtrlReq tgwHvacCtrlReq) {
        TraceLog.entryLog();
        super.setData(setRequestData(tgwHvacCtrlReq));
        TraceLog.exitLog();
    }

    /**
     * @param tgwHvacCtrlReq : request data.
     * @return byte[] : byte array
     * @brief Method to fill the data.
     */
    private byte[] setRequestData(TgwHvacCtrlReq tgwHvacCtrlReq) {
        TraceLog.entryLog();
        byte[] climateSettingData = new byte[]{
            tgwHvacCtrlReq.getModeReq(),
            tgwHvacCtrlReq.getMaxAirCondition(),
            tgwHvacCtrlReq.getJumpVal(),
            tgwHvacCtrlReq.getAirCondition(),
            tgwHvacCtrlReq.getHvacPower(),
            tgwHvacCtrlReq.getAuto(),
            tgwHvacCtrlReq.getRecirc(),
            tgwHvacCtrlReq.getSync(),
            tgwHvacCtrlReq.getRearDefrost(),
            tgwHvacCtrlReq.getFuncReq(),
            tgwHvacCtrlReq.getRearAuto(),
            tgwHvacCtrlReq.getRearPower(),
            tgwHvacCtrlReq.getRearModeReq(),
            tgwHvacCtrlReq.getRearFuncReq(),
            tgwHvacCtrlReq.getRearSyncReq(),
            tgwHvacCtrlReq.getRearLock(),
        };
        TraceLog.exitLog();
        return climateSettingData;
    }

}