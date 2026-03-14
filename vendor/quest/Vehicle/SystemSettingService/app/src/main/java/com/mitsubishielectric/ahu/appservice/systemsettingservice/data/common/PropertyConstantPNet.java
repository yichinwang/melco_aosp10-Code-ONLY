/**
 * @file PropertyCmdConstant.java
 * @brief Contains property name corresponding with sub command .
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Aswathi
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.CfgFeatureConstants;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;

import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * @brief Contains property name corresponding with sub command
 */
public class PropertyConstantPNet implements IPropertyConstantPNet {


    /**
     * @brief Contains property name corresponding to Cfg Feature Id
     * @return HashMap: map list of property Cfg Feature Id.
     */
    @Override
    public HashMap<Integer, Integer> propertyCfgMapConstant() {
        entryLog();

        /**
         * @brief Member variable holds list of mapping data between property name and
         *        corresponding Cfg Feature Id
         */
        LinkedHashMap<Integer, Integer> map = new LinkedHashMap<>();

        map.put(SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                CfgFeatureConstants.CfgFeatureId.CFG_FUEL_SAV);
        map.put(SysInterfaceConstant.Kind.PAM_ALERT_MODE,
                CfgFeatureConstants.CfgFeatureId.CFG_PRK_ASST_BRK);
        map.put(SysInterfaceConstant.Kind.PAM_ALERT_SOUND_DISPLAY_MODE,
                CfgFeatureConstants.CfgFeatureId.CFG_PARK_ASSIST);
        map.put(SysInterfaceConstant.Kind.PAM_ALERT_REAR_VOLUME,
                CfgFeatureConstants.CfgFeatureId.CFG_PTS_RR_VOL);
        map.put(SysInterfaceConstant.Kind.PAM_ALERT_FRONT_VOLUME,
                CfgFeatureConstants.CfgFeatureId.CFG_PTS_FT_VOL);
        map.put(SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND,
                CfgFeatureConstants.CfgFeatureId.TEEN_PRK_ASST);
        map.put(SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_MODE,
                CfgFeatureConstants.CfgFeatureId.TEEN_PRK_ASST_BRK);
        map.put(SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME,
                CfgFeatureConstants.CfgFeatureId.TEEN_RR_PRK_VOL);
        map.put(SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME,
                CfgFeatureConstants.CfgFeatureId.TEEN_FT_PRK_VOL);


        exitLog();

        return map;

    }

    /**
     * @brief Contains property name corresponding with sub command
     * @return HashMap: map list od property command.
     */
    @Override
    public HashMap<Integer, Integer> propertyCmdMapConstantPNet() {

        entryLog();
        /**
         * @brief Member variable holds list of mapping data between property name and
         *        corresponding subcommand value for Pnet Architecture
         */
        LinkedHashMap<Integer, Integer> map = new LinkedHashMap<>();

        // Todo :-Add Sub command list over here for PNET

        map.put(SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(SysInterfaceConstant.Kind.PAM_ALERT_MODE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(SysInterfaceConstant.Kind.PAM_ALERT_SOUND_DISPLAY_MODE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(SysInterfaceConstant.Kind.PAM_ALERT_REAR_VOLUME,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(SysInterfaceConstant.Kind.PAM_ALERT_FRONT_VOLUME,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);

        map.put(SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_MODE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);

        exitLog();

        return map;

    }

}
