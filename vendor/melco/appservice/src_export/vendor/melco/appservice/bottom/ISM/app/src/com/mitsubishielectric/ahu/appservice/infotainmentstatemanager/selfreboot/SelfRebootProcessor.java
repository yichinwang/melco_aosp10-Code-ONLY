/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.selfreboot;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SRP_CREATE_SELF_REBOOT_PROCESSOR;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SRP_READ_TIMER_LIMIT_FROM_CONFIG;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SRP_SAVE_UPTIME;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SRP_SELF_REBOOT_NO_REACHED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SRP_SELF_REBOOT_REQUIRED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SRP_SEND_SELF_REBOOT_VCPU_COMMAND;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SRP_TIMER_COUNTING_ENABLED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SRP_TIMER_LIMIT_VALUE;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.VehicleConfigAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.CpuComAdapter;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public class SelfRebootProcessor implements ISelfRebootProcessor {

    private int mTimerLimit;

    private boolean mCountingEnabled = true;
    private long mCurrentUptime = 0;

    private CpuComAdapter mCpuComAdapter;
    private SystemUptimeProvider mUptimeProvider;

    public SelfRebootProcessor(
            CpuComAdapter cpuComAdapter,
            VehicleConfigAdapter vehicleConfigAdapter,
            SystemUptimeProvider systemUptimeProvider) {
        MLog.i(ISM_FUNCTION_ID, SRP_CREATE_SELF_REBOOT_PROCESSOR);

        mCpuComAdapter = cpuComAdapter;
        mUptimeProvider = systemUptimeProvider;
        readLimitValueFromConfig(vehicleConfigAdapter);
    }

    @Override
    public void enableCounting(boolean enable) {
        MLog.i(ISM_FUNCTION_ID, SRP_TIMER_COUNTING_ENABLED, Boolean.toString(enable));
        mCountingEnabled = enable;
    }

    @Override
    public void saveUptime() {
        mCurrentUptime = mUptimeProvider.getSystemUptimeMillis();
        MLog.i(ISM_FUNCTION_ID, SRP_SAVE_UPTIME, Long.toString(mCurrentUptime));
    }

    @Override
    public void checkSelfReboot() {
        if (mCountingEnabled) {
            if (mCurrentUptime > mTimerLimit) {
                MLog.i(ISM_FUNCTION_ID, SRP_SELF_REBOOT_REQUIRED);
                sendSelfRebootNeeded();
            } else {
                MLog.i(ISM_FUNCTION_ID, SRP_SELF_REBOOT_NO_REACHED);
            }
        }
    }

    private void readLimitValueFromConfig(VehicleConfigAdapter vehicleConfigAdapter) {
        MLog.i(ISM_FUNCTION_ID, SRP_READ_TIMER_LIMIT_FROM_CONFIG);

        mTimerLimit = vehicleConfigAdapter.readSelfRebootLimitValue();

        MLog.i(ISM_FUNCTION_ID, SRP_TIMER_LIMIT_VALUE, Integer.toString(mTimerLimit));
    }

    private void sendSelfRebootNeeded() {
        MLog.i(ISM_FUNCTION_ID, SRP_SEND_SELF_REBOOT_VCPU_COMMAND);

        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = 0x85;
        cpuCommand.subCmd = 0x8F;
        cpuCommand.data =
                new byte[] {
                    10, // DataType = Self reboot
                    0, // DataValue (HI)
                    1
                }; // DataValue (LO)

        mCpuComAdapter.sendCommand(cpuCommand);
    }
}
