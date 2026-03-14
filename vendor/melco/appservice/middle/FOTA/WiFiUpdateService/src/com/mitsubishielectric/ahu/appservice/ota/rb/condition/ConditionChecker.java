/*
 * COPYRIGHT (C) 2019, 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.condition;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.battery.BatteryHelper;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.EngRPMHandler_0xf9_0x81;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.IEngineRPMListener;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.IgnitionStateHandler_0x85_0x80;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.IgnitionStateHandler_0x85_0x87;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.IIgnitionStateListener;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.IgnitionStateHandler_0x85_0x98_PNet;

public class ConditionChecker {

    /**
     * According to the design, if $IBS_SOC is not available, should check
     * vehicle with motor running (IGN_ON_ENG_ON) for at least 30 minutes.
     */
    private static final long VEHICLE_ENG_ON_TIME_THRESHOLD_MSEC = 1_800_000; // 30 minutes in milliseconds

    private final BatteryHelper mBatteryHelper;
    private final EngineCyclesStopWatch mStopWatch_0x85_0x80;
    private final EngineCyclesStopWatch mStopWatch_0x85_0x87;
    private final EngineCyclesStopWatch mStopWatch_0xf9_0x81;
    private final IgnitionStateHandler_0x85_0x87 mIgnitionStateHandler0x85_0x87;
    private IgnitionStateHandler_0x85_0x80 mIgnitionStateHandler0x85_0x80;
    private EngRPMHandler_0xf9_0x81 mEngRPMHandler_0xf9_0x81;
    private IgnitionState_EngRPM_Listener_PNet mIgnitionState_EngRPM_Listener_PNet;

    public ConditionChecker(BatteryHelper batteryHelper) {
        mBatteryHelper = batteryHelper;
        mStopWatch_0x85_0x80 = new EngineCyclesStopWatch();
        mStopWatch_0x85_0x87 = new EngineCyclesStopWatch();
        mStopWatch_0xf9_0x81 = new EngineCyclesStopWatch();
        if (MelcoPL.getCANArchitecture() == MelcoPL.CAN_ARCH_PNET) {
            mIgnitionState_EngRPM_Listener_PNet = new IgnitionState_EngRPM_Listener_PNet();
            mEngRPMHandler_0xf9_0x81 = new EngRPMHandler_0xf9_0x81(mIgnitionState_EngRPM_Listener_PNet);
            mIgnitionStateHandler0x85_0x80 = new IgnitionStateHandler_0x85_0x80(mIgnitionState_EngRPM_Listener_PNet);
        } else {
            mIgnitionStateHandler0x85_0x80 = new IgnitionStateHandler_0x85_0x80(new IgnitionStateListener_0x85_0x80());
        }
        mIgnitionStateHandler0x85_0x87 = new IgnitionStateHandler_0x85_0x87(new IgnitionStateListener_0x85_0x87());
    }

    public boolean isCurrentIgnCycleMetBatteryConditions() {
        return isBatteryConditionsMet(false);
    }

    public boolean isPreviousIgnCycleMetBatteryConditions() {
        return isBatteryConditionsMet(true);
    }

    private boolean isBatteryConditionsMet(boolean isToCheckPrevIgnCycle) {
        boolean result = false;
        if (!MelcoPL.getConditionCheck()) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_SKIP_BATTERY_CHECK);
            result = true;
        } else if (mBatteryHelper.isBatteryCheckSupported(isToCheckPrevIgnCycle)) {
            result = mBatteryHelper.isBatteryLevelGood(isToCheckPrevIgnCycle);
            OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_BATTERY_CONDITION_MET, String.valueOf(result));
        } else {
            if (isToCheckPrevIgnCycle) {
                result = checkPrevIgnOnEngOnDuration();
            } else {
                result = checkIgnOnEngOnDuration();
            }
            OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_CHECK_IGNITION_DURATION, String.valueOf(result));
        }
        return result;
    }

    private boolean checkIgnOnEngOnDuration() {
        boolean result = getIgnOnEngOnLastDuration1() > VEHICLE_ENG_ON_TIME_THRESHOLD_MSEC ||
                getIgnOnEngOnLastDuration2() > VEHICLE_ENG_ON_TIME_THRESHOLD_MSEC ||
                getIgnOnEngOnLastDuration3() > VEHICLE_ENG_ON_TIME_THRESHOLD_MSEC;

        if (mIgnitionState_EngRPM_Listener_PNet != null) {
            mIgnitionState_EngRPM_Listener_PNet.reset();
        }

        return result;
    }

    private boolean checkPrevIgnOnEngOnDuration() {
        return getPrevIgnOnEngOnLastDuration1() > VEHICLE_ENG_ON_TIME_THRESHOLD_MSEC ||
                getPrevIgnOnEngOnLastDuration2() > VEHICLE_ENG_ON_TIME_THRESHOLD_MSEC ||
                getPrevIgnOnEngOnLastDuration3() > VEHICLE_ENG_ON_TIME_THRESHOLD_MSEC;
    }

    private long getIgnOnEngOnLastDuration1() {
        long result = mStopWatch_0x85_0x80.getCumulatedTime();
        OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_GENERAL_MESSAGE,
                "mStopWatch_0x85_0x80.getCumulatedTime(): " + MelcoPL.format("% 8d", result));
        return result;
    }

    private long getIgnOnEngOnLastDuration2() {
        long result = mStopWatch_0x85_0x87.getCumulatedTime();
        OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_GENERAL_MESSAGE,
                "mStopWatch_0x85_0x87.getCumulatedTime(): " + MelcoPL.format("% 8d", result));
        return result;
    }

    private long getIgnOnEngOnLastDuration3() {
        long result = mStopWatch_0xf9_0x81.getCumulatedTime();
        OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_GENERAL_MESSAGE,
                "mStopWatch_0xf9_0x81.getCumulatedTime(): " + MelcoPL.format("% 8d", result));
        return result;
    }

    private long getPrevIgnOnEngOnLastDuration1() {
        long result = mStopWatch_0x85_0x80.getPrevIgnitionTime();
        OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_GENERAL_MESSAGE,"mStopWatch_0x85_0x80.getPrevIgnCumulatedTime() "
                + MelcoPL.format("% 8d", result));
        return result;
    }

    private long getPrevIgnOnEngOnLastDuration2() {
        long result = mStopWatch_0x85_0x87.getPrevIgnitionTime();
        OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_GENERAL_MESSAGE,"mStopWatch_0x85_0x87.getPrevIgnCumulatedTime() "
                + MelcoPL.format("% 8d", result));
        return result;
    }

    private long getPrevIgnOnEngOnLastDuration3() {
        long result = mStopWatch_0xf9_0x81.getPrevIgnitionTime();
        OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_GENERAL_MESSAGE,"mStopWatch_0xf9_0x81.getPrevIgnCumulatedTime() "
                + MelcoPL.format("% 8d", result));
        return result;
    }

    public class IgnitionStateListener_0x85_0x80 implements IIgnitionStateListener {
        public void onIgnition(final int state) {
            switch (state) {
            case IGNITION_ON_ENG_ON:
                mStopWatch_0x85_0x80.start();
                OtaLog.d(OtaWifiRBUpdateLog.LogID.CCH_IGNITION_START,"mStopWatch_0x85_0x80.start()");
                break;
            case IGNITION_OFF:
                mStopWatch_0x85_0x80.stop();
                mStopWatch_0x85_0x80.resetCumulatedTime();
                OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_GENERAL_MESSAGE,"mStopWatch_0x85_0x80.resetCumulatedTime()");
                break;
            default:
                mStopWatch_0x85_0x80.stop();
                OtaLog.d(OtaWifiRBUpdateLog.LogID.CCH_IGNITION_STOP, String.format("% 8d", mStopWatch_0x85_0x80.getElapsedTime()));
            }
        }
    }

    public class IgnitionState_EngRPM_Listener_PNet implements IEngineRPMListener, IIgnitionStateListener {
        private boolean isRunning = false;
        private boolean isIgnitionRunState = false;
        private boolean isNeedToResetPrevIgnTime = false;

        public void reset() {
            isRunning = false;
            mStopWatch_0xf9_0x81.stop();
            OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_GENERAL_MESSAGE,"mStopWatch_0xf9_0x81_PNet.stop()");
            mStopWatch_0xf9_0x81.resetCumulatedTime();
            OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_GENERAL_MESSAGE,"mStopWatch_0xf9_0x81_PNet.resetCumulatedTime()");
        }

        @Override
        public void onSpeedChanged(int speed) {
            if (isIgnitionRunState) {
                if (!isRunning && speed > 0 && speed != EngineRPM_SNA) {
                    isRunning = true;
                    mStopWatch_0xf9_0x81.start();
                    OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_GENERAL_MESSAGE, "mStopWatch_0xf9_0x81_PNet.start()");
                    isNeedToResetPrevIgnTime = false;
                } else if (isRunning && (speed == 0 || speed == EngineRPM_SNA)) {
                    isRunning = false;
                    mStopWatch_0xf9_0x81.stop();
                    OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_GENERAL_MESSAGE, "mStopWatch_0xf9_0x81_PNet.stop()");
                }
            }
        }

        public void onIgnition(final int state) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_GENERAL_MESSAGE,"IgnitionState_EngRPM_Listener_PNet: new ignition state: " + state);
            switch (state) {
                case IGN_RUN:
                    mStopWatch_0xf9_0x81.resetCumulatedTime();
                    OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_GENERAL_MESSAGE,"mStopWatch_0xf9_0x81_PNet.resetCumulatedTime()");
                    isIgnitionRunState = true;
                    isNeedToResetPrevIgnTime = true;
                    isRunning = false;
                    break;
                default:
                    isRunning = false;
                    isIgnitionRunState = false;
                    mStopWatch_0xf9_0x81.stop();
                    if (isNeedToResetPrevIgnTime) {
                        mStopWatch_0xf9_0x81.resetPrevIgnitionTime();
                    }
                    OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_GENERAL_MESSAGE,"mStopWatch_0xf9_0x81_PNet.stop()");
                    break;
            }
        }
    }

    public class IgnitionStateListener_0x85_0x87 implements IIgnitionStateListener {
        public void onIgnition(final int state) {
            switch (state) {
            case IGNITION_ON_ENG_ON:
                mStopWatch_0x85_0x87.start();
                OtaLog.d(OtaWifiRBUpdateLog.LogID.CCH_IGNITION_START,"mStopWatch_0x85_0x87.start()");
                break;
            case IGNITION_OFF:
                mStopWatch_0x85_0x87.stop();
                mStopWatch_0x85_0x87.resetCumulatedTime();
                OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_GENERAL_MESSAGE,"mStopWatch_0x85_0x87.resetCumulatedTime()");
                break;
            default:
                mStopWatch_0x85_0x87.stop();
                OtaLog.d(OtaWifiRBUpdateLog.LogID.CCH_IGNITION_STOP, MelcoPL.format("% 8d", mStopWatch_0x85_0x87.getElapsedTime()));
            }
        }
    }
}
