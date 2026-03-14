/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.logger;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.NAN_VALUE_OF_TIMESTAMP;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_FINISH_NO_UPD_FROM_CPUCOM;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_JUDG_REG;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_JUDG_REG_DIAG;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_NO_UPD_FROM_CPUCOM;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_START_NO_UPD_FROM_CPUCOM;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.EParkingState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class JudgmentDecisionLoggerTest {
    private JudgmentDecisionLogger mJudgmentDecisionLogger;
    private EJudgmentType judgmentType = EJudgmentType.Type1;
    private ERestrictionState restrictionState = ERestrictionState.RESTRICTED;
    private EParkingState mParkingState = EParkingState.PARKING_STATE_ON;
    private int mSpeed = 120;
    private int mTimeoutValue = 10;
    private int mTime = 1337;
    private int mTimeStamp = 228;

    @Before
    public void setup() {
        mJudgmentDecisionLogger = new JudgmentDecisionLogger();
        mJudgmentDecisionLogger.onSpeedChanged(mSpeed);
    }

    @Test
    public void onRestrictionChangedCheckMLogInfoCalledTest() {
        PowerMockito.mockStatic(MLog.class);
        mJudgmentDecisionLogger.onRestrictionChanged(judgmentType, restrictionState);
        PowerMockito.verifyStatic(MLog.class);
        MLog.i(
                DDC_SRV_FUNCTION_ID,
                DDC_JUDG_REG,
                judgmentType.toString()
                        + "changed: New "
                        + "restriction is "
                        + restrictionState.toString()
                        + ";Speed = "
                        + mSpeed
                        + "; Parking state = "
                        + mParkingState.toString());
    }

    @Test
    public void onRestrictionChangeUponDisableChangedCheckMLogInfoCalledTest() {
        final boolean isJudgmentDisabled = true;
        PowerMockito.mockStatic(MLog.class);
        mJudgmentDecisionLogger.onRestrictionChangeUponDisableChanged(
                judgmentType, restrictionState, isJudgmentDisabled);
        PowerMockito.verifyStatic(MLog.class);
        MLog.i(
                DDC_SRV_FUNCTION_ID,
                DDC_JUDG_REG_DIAG,
                judgmentType.toString()
                        + "changed by "
                        + "diagnostics. New restriction is "
                        + restrictionState.toString()
                        + "; "
                        + "isJudgmentDisabled: "
                        + (isJudgmentDisabled ? "True." : "False."));
    }

    @Test
    public void onRestrictionChangeNotRestrictedCheckMLogInfoCalledTest() {
        final boolean isJudgmentDisabled = false;
        PowerMockito.mockStatic(MLog.class);
        mJudgmentDecisionLogger.onRestrictionChangeUponDisableChanged(
                judgmentType, restrictionState, isJudgmentDisabled);
        PowerMockito.verifyStatic(MLog.class);
        MLog.i(
                DDC_SRV_FUNCTION_ID,
                DDC_JUDG_REG_DIAG,
                judgmentType.toString()
                        + "changed by "
                        + "diagnostics. New restriction is "
                        + restrictionState.toString()
                        + "; "
                        + "isJudgmentDisabled: "
                        + (isJudgmentDisabled ? "True." : "False."));
    }

    @Test
    public void onSpeedChangedCheckSpeedChangedTest() {
        mJudgmentDecisionLogger.onSpeedChanged(mSpeed);
        final int speed = Whitebox.getInternalState(mJudgmentDecisionLogger, "mSpeed");
        Assert.assertEquals(mSpeed, speed);
    }

    @Test
    public void onParkingStateChangedCheckParkingStateChangedTest() {
        mJudgmentDecisionLogger.onParkingStateChanged(mParkingState);
        final EParkingState localParkingState =
                Whitebox.getInternalState(mJudgmentDecisionLogger, "mParkingState");
        Assert.assertEquals(localParkingState, mParkingState);
    }

    @Test
    public void onCpuComTimeoutStillExpiredCheckMlogInfoCalled() {
        PowerMockito.mockStatic(MLog.class);
        mJudgmentDecisionLogger.onCpuComTimeoutStillExpired(mTimeoutValue);
        PowerMockito.verifyStatic(MLog.class);
        MLog.i(DDC_SRV_FUNCTION_ID, DDC_NO_UPD_FROM_CPUCOM, mTimeoutValue + " milliseconds.");
    }

    @Test
    public void onCpuComTimeoutStartExpiredCheckLogCalledAndTimeChangedTest() {
        PowerMockito.mockStatic(MLog.class);
        final JudgmentDecisionLogger judgmentDecisionLogger = new JudgmentDecisionLogger();
        judgmentDecisionLogger.onCpuComTimeoutStartExpired(mTimeoutValue, mTime);
        PowerMockito.verifyStatic(MLog.class);
        MLog.w(
                DDC_SRV_FUNCTION_ID,
                DDC_START_NO_UPD_FROM_CPUCOM,
                mTimeoutValue
                        + " milliseconds."
                        + " Setting all judgments to RESTRICTED. (Timestamp = "
                        + mTime
                        + ")");

        final long cpuComTimeoutTimestamp =
                Whitebox.getInternalState(judgmentDecisionLogger, "mCpuComTimeoutTimeStamp");
        Assert.assertEquals(cpuComTimeoutTimestamp, mTime);
    }

    @Test
    public void onCpuComTimeoutFinishExpiredCheckMLogInfoCalledTest() {
        Whitebox.setInternalState(mJudgmentDecisionLogger, "mCpuComTimeoutTimeStamp", mTimeStamp);
        PowerMockito.mockStatic(MLog.class);
        mJudgmentDecisionLogger.onCpuComTimeoutFinishExpired(mTime);
        PowerMockito.verifyStatic(MLog.class);
        MLog.i(
                DDC_SRV_FUNCTION_ID,
                DDC_FINISH_NO_UPD_FROM_CPUCOM,
                mTime
                        - mTimeStamp
                        + " milliseconds. Setting all judgments to "
                        + "normal work. (Timestamp = "
                        + mTime
                        + ")");
    }

    @Test
    public void onCpuComTimeoutFinishExpiredNanTimestampCheckMLogWarningCalledTest() {
        Whitebox.setInternalState(
                mJudgmentDecisionLogger, "mCpuComTimeoutTimeStamp", NAN_VALUE_OF_TIMESTAMP);
        PowerMockito.mockStatic(MLog.class);
        mJudgmentDecisionLogger.onCpuComTimeoutFinishExpired(mTime);
        PowerMockito.verifyStatic(MLog.class);
        MLog.w(
                DDC_SRV_FUNCTION_ID,
                DDC_FINISH_NO_UPD_FROM_CPUCOM,
                mTime
                        - NAN_VALUE_OF_TIMESTAMP
                        + " unknown time, you should call "
                        + "\"onCpuComTimeoutStartExpired()\" first. Setting all judgments to "
                        + "normal work. (Timestamp = "
                        + mTime
                        + ")");
    }
}
