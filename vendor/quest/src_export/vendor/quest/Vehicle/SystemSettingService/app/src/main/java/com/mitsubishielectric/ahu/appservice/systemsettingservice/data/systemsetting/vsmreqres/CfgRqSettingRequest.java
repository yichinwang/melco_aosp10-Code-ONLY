/**
 * @file       CbcI4StatusRequest.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to generate
 *             command to get CBC_I4 status Setting.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author     Aswathi
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.CfgFeatureConstants;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.constant.CpuComServiceConstants;


/**
 * @brief This class is the structure for CFG_RQ setting request.
 */
public  class CfgRqSettingRequest extends AbstractCommand {

    /**
     * Default Constructor.
     */
    public CfgRqSettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public CfgRqSettingRequest(CfgRqSettingReq cfgRqSettingReq) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        super.setData(fillData(cfgRqSettingReq));
        exitLog();
    }

    /**
     * @brief Method to fill the data.
     * @param cfgRqSettingReq : cfg rq setting request.
     * @return byte[] : cfg rq setting data byte array
     */
    private byte[] fillData(CfgRqSettingReq cfgRqSettingReq) {
        entryLog();
        byte cfgFeatureId = cfgRqSettingReq.getCfgFeature();
        byte cfgStatRq = cfgRqSettingReq.getCfgStatRq();
        byte[] cfgRqSettingData;
        if (cfgStatRq == CpuComServiceConstants.CfgStatRq.CFG_SPEC
                && cfgFeatureId != CfgFeatureConstants.CfgFeatureId.CFG_DCS) {
            cfgRqSettingData = new byte[]{cfgFeatureId, cfgStatRq, cfgRqSettingReq.getCfgSet()};
        } else {
            cfgRqSettingData = new byte[]{cfgFeatureId, cfgStatRq, cfgRqSettingReq.getCfgSet()};
        }
        exitLog();
        return cfgRqSettingData;
    }

}