/**
 * @file      ThemeSpecialPackageVehicleSettingRequest.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to setting status change request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Binil
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.theme.ThemeManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.thememanager.MeaaTheme;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *          command related to setting status change request.
 */
public class ThemeSpecialPackageVehicleSettingRequest extends AbstractCommand {

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);


    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected ThemeSpecialPackageVehicleSettingRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief  Default constructor
     */
    public ThemeSpecialPackageVehicleSettingRequest(MeaaTheme selectedTheme) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC_THEME);
        super.setSubCmd(VCpuCommands.SUBCMD_THEME_VEHICLE_SETTING_REQ);

        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "THEME_SPECIAL_PACKAGE selectedTheme : "
                + selectedTheme);

        int sVcSpecialPackageValue = ThemeManager.getInstance().getVcSpecialPackageValue(selectedTheme);

        byte[] sVcSpecialPackageData = new byte[1];
        sVcSpecialPackageData[0] = (byte) sVcSpecialPackageValue;
        super.setData(sVcSpecialPackageData);


        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "THEME_SPECIAL_PACKAGE Vcpu signal : "
                + sVcSpecialPackageValue);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_TSP_VCPU_SIGNAL,
                sVcSpecialPackageValue);
        exitLog();
    }

}
