package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.switchofftimeout.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SOTS_ON_SWITCH_OFF_T_OUT;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SOTS_ON_SWITCH_OFF_T_OUT_VALUE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SOTS_ON_SWITCH_OFF_T_OUT_VALUE_WRONG_VALUE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESwitchOffTimeout;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISwitchOffTimeoutSettingProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** This is a class which is used to issue V-CPU commands on SwitchOffTimeoutSetting change */
public class SwitchOffTimeoutSettingProcessor implements ISwitchOffTimeoutSettingProcessor {
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuCommandFactory;

    public SwitchOffTimeoutSettingProcessor(
            ICpuComSender cpuComSender, ICpuCommandFactory cpuCommandFactory) {
        Objects.requireNonNull(
                cpuComSender, "ISM. SwitchOffTimeoutSettingProcessor. " + "CpuComSender is null");
        Objects.requireNonNull(
                cpuCommandFactory,
                "ISM. SwitchOffTimeoutSettingProcessor." + " CpuCommFactory is null");
        mCpuComSender = cpuComSender;
        mCpuCommandFactory = cpuCommandFactory;
    }

    @Override
    public void onSwitchOffTimeoutSettingNotification(ESwitchOffTimeout switchOffTimeout) {
        MLog.i(ISM_FUNCTION_ID, SOTS_ON_SWITCH_OFF_T_OUT, switchOffTimeout.toString());
        mCpuComSender.sendCommand(
                mCpuCommandFactory.createSwitchOffTimeoutCommand(switchOffTimeout));
    }

    @Override
    public boolean onSwitchOffTimeoutSettingNotification(int switchOffTimeout) {
        MLog.i(ISM_FUNCTION_ID, SOTS_ON_SWITCH_OFF_T_OUT_VALUE, switchOffTimeout);
        boolean result = true;
        try {
            mCpuComSender.sendCommand(
                    mCpuCommandFactory.createSwitchOffTimeoutCommand(switchOffTimeout));
        } catch (IllegalArgumentException e) {
            result = false;
            logException(SOTS_ON_SWITCH_OFF_T_OUT_VALUE_WRONG_VALUE, e);
        }
        return result;
    }
}
