/**
 * @file      CfgRqSettingRequest.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to CFG_RQ setting status change request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Swarna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.CfgFeatureConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.CpuComServiceConstants;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *          command related to CFG_RQ setting status change request.
 */
public class CfgRqSettingRequest extends AbstractCommand {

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