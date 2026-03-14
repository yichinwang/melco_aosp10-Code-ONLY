/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HMCS_SEND_DISPLAY_STATUS_COMMAND;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HMCS_SEND_SHUTDOWN_ANIMATION_COMMAND;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HMCS_SEND_SPLASH_COMMAND;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESplashscreenState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class is responsible for sending 'TGW_DISP_STAT change notification' and 'State of Shutdown
 * Animation' depending on current Black Screen or Shutdown Animation status
 */
public final class HmiModeCommandSender implements IHmiModeCommandSender {
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuCommandFactory;

    public HmiModeCommandSender(ICpuComSender cpuComSender, ICpuCommandFactory cpuCommandFactory) {
        mCpuCommandFactory =
                Objects.requireNonNull(
                        cpuCommandFactory, "HmiModeCommandSender: cpuComFactory is null");
        mCpuComSender =
                Objects.requireNonNull(cpuComSender, "HmiModeCommandSender: cpuComSender is null");
    }

    @Override
    public void sendShutdownAnimationCommand(boolean status) {
        MLog.i(ISM_FUNCTION_ID, HMCS_SEND_SHUTDOWN_ANIMATION_COMMAND, Boolean.toString(status));
        mCpuComSender.sendCommand(mCpuCommandFactory.createShutdownAnimationStateCommand(status));
    }

    @Override
    public void sendBlackScreenCommand(boolean status) {
        MLog.i(ISM_FUNCTION_ID, HMCS_SEND_DISPLAY_STATUS_COMMAND, Boolean.toString(status));
        mCpuComSender.sendCommand(mCpuCommandFactory.createDisplayStateCommand(status));
    }

    @Override
    public void sendSplashScreenCommand() {
        MLog.i(ISM_FUNCTION_ID, HMCS_SEND_SPLASH_COMMAND);
        mCpuComSender.sendCommand(
                mCpuCommandFactory.createSplashscreenDisplayStateCommand(
                        ESplashscreenState.SPLASH_SCREEN_DISPLAYED));
    }
}
