/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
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

public class JudgmentDecisionLogger implements IJudgmentDecisionLogger, IJudgmentInputStorer {
    private int mSpeed;
    private EParkingState mParkingState = EParkingState.PARKING_STATE_ON;
    private long mCpuComTimeoutTimeStamp = NAN_VALUE_OF_TIMESTAMP;

    @Override
    public void onRestrictionChanged(
            EJudgmentType judgmentType, ERestrictionState restrictionState) {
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

    @Override
    public void onRestrictionChangeUponDisableChanged(
            EJudgmentType judgmentType,
            ERestrictionState restrictionState,
            boolean isJudgmentDisabled) {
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

    @Override
    public void onSpeedChanged(int speed) {
        mSpeed = speed;
    }

    @Override
    public void onParkingStateChanged(EParkingState parkingState) {
        mParkingState = parkingState;
    }

    @Override
    public void onCpuComTimeoutStillExpired(long timeoutValue) {
        MLog.i(DDC_SRV_FUNCTION_ID, DDC_NO_UPD_FROM_CPUCOM, timeoutValue + " milliseconds.");
    }

    @Override
    public void onCpuComTimeoutStartExpired(long timeoutValue, long time) {
        MLog.w(
                DDC_SRV_FUNCTION_ID,
                DDC_START_NO_UPD_FROM_CPUCOM,
                timeoutValue
                        + " milliseconds."
                        + " Setting all judgments to RESTRICTED. (Timestamp = "
                        + time
                        + ")");
        mCpuComTimeoutTimeStamp = time;
    }

    @Override
    public void onCpuComTimeoutFinishExpired(long time) {
        if (mCpuComTimeoutTimeStamp != NAN_VALUE_OF_TIMESTAMP) {
            MLog.i(
                    DDC_SRV_FUNCTION_ID,
                    DDC_FINISH_NO_UPD_FROM_CPUCOM,
                    time
                            - mCpuComTimeoutTimeStamp
                            + " milliseconds. Setting all judgments to "
                            + "normal work. (Timestamp = "
                            + time
                            + ")");
        } else {
            MLog.w(
                    DDC_SRV_FUNCTION_ID,
                    DDC_FINISH_NO_UPD_FROM_CPUCOM,
                    time
                            - mCpuComTimeoutTimeStamp
                            + " unknown time, you should call "
                            + "\"onCpuComTimeoutStartExpired()\" first. Setting all judgments to "
                            + "normal work. (Timestamp = "
                            + time
                            + ")");
        }
    }
}
