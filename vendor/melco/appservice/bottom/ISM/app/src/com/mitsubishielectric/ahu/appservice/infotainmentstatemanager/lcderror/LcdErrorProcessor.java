package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.lcderror;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * This class implements ISM actions in response to LCD error occurrence It notifies V-CPU to dim
 * the LCD backlight and if error occurred first time during two consecutive resume cycles
 */
public class LcdErrorProcessor implements ILcdErrorProcessor, IVehiclePowerServiceStateListener {
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuCommandFactory;
    private AtomicBoolean mLcdErrorFlag = new AtomicBoolean(false);
    private AtomicBoolean mLcdErrorFlagSeen = new AtomicBoolean(false);
    private final LcdErrorLogger mLogger;

    public LcdErrorProcessor(
            ICpuComSender cpuComSender,
            ICpuCommandFactory cpuCommandFactory,
            LcdErrorLogger logger) {
        mCpuComSender =
                Objects.requireNonNull(
                        cpuComSender,
                        "LcdErrorProcessor.constructor() " + "cpuComSender parameter is null");
        mCpuCommandFactory =
                Objects.requireNonNull(
                        cpuCommandFactory,
                        "LcdErrorProcessor." + "constructor() cpuCommandFactory parameter is null");
        mLogger =
                Objects.requireNonNull(
                        logger,
                        "LcdErrorProcessor.constructor() " + "LcdErrorLogger parameter is null");
    }

    @Override
    public void onLcdError() {
        CpuCommand lcdErrorCommand = mCpuCommandFactory.createLcdErrorBacklightRequestCommand();
        mCpuComSender.sendCommand(lcdErrorCommand);
        mLcdErrorFlagSeen.set(true);
        mLogger.logLcdError(mLcdErrorFlag.get(), mLcdErrorFlagSeen.get());
        if (!mLcdErrorFlag.get()) {
            CpuCommand shutdownCommand = mCpuCommandFactory.createShutdownRequestCommand(true);
            mCpuComSender.sendCommand(shutdownCommand);
            mLcdErrorFlag.set(true);
        }
    }

    @Override
    public void onAppStart() {}

    @Override
    public void onAppRestart() {}

    @Override
    public void onAppStop() {
        if (!mLcdErrorFlagSeen.get()) {
            mLcdErrorFlag.set(false);
        }
    }

    @Override
    public void onAppResume() {
        mLcdErrorFlagSeen.set(false);
    }
}
