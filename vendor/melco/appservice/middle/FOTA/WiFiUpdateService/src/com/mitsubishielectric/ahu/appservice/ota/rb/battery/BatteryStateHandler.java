/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.battery;

import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.CpuComException;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.CpuComHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.CpuNotificationTask;
import com.mitsubishielectric.ahu.appservice.ota.rb.battery.BatteryState;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;

/**
 * BatteryStateHandler class provides a method for querying battery properties from VCPU.
 */
public class BatteryStateHandler {
    /**
     * Constants for Battery status request/notification.
     */
    private static final int BATTERY_CMD = 0xF9;
    private static final int BATTERY_REQUEST_CMD = 0x14;
    private static final int BATTERY_REPLY_CMD = 0x94;
    private static final int BATTERY_DATA_SIZE = 2;

    /**
     * Battery status in Battery status response.
     */
    private static final int BATTERY_LEVEL_INDEX = 0;
    private static final int BATTERY_SENSOR_ACCURACY = 1;

    private CpuComHelper mCpuComHelper;

    public BatteryStateHandler() {
        mCpuComHelper = new CpuComHelper();
    }

    public BatteryState getCurrentState() {
        BatteryState result = null;

        CpuCommand sendCmd = mCpuComHelper.createCpuCommand(BATTERY_CMD, BATTERY_REQUEST_CMD);
        CpuCommand replyCmd = mCpuComHelper.createCpuCommand(BATTERY_CMD, BATTERY_REPLY_CMD);

        CpuNotificationTask task = new CpuNotificationTask(sendCmd, replyCmd);

        try {
            CpuCommand response = mCpuComHelper.doWithRetry(task, "Battery status request", 0, 0);
            result = parseBatteryState(response);
        } catch (CpuComException e) {
        }

        return result;
    }

    private BatteryState parseBatteryState(CpuCommand command) {
        int batteryLevel = 0;
        int batterySensorAccuracy = 0;
        if (matchResponse(command)) {
            byte[] values = command.data;
            batteryLevel = values[BATTERY_LEVEL_INDEX] & 0xFF;
            OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "Battery level is: " + batteryLevel);
            batterySensorAccuracy = values[BATTERY_SENSOR_ACCURACY] & 0xFF;
            OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "Battery sensor accuracy is: "
                    + batterySensorAccuracy);
        } else {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "Invalid response from VCPU. Battery level and accuracy were set to 0");
        }
        return new BatteryState(batteryLevel, batterySensorAccuracy);
    }

    private boolean matchResponse(CpuCommand command) {
        return command.cmd == BATTERY_CMD
                && command.subCmd == BATTERY_REPLY_CMD
                && command.data.length == BATTERY_DATA_SIZE;
    }
}
