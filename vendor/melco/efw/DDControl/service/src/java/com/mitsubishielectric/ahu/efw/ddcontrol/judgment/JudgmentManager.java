/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import static android.os.SystemClock.uptimeMillis;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.CPU_COMM_MESSAGE_MISSING_MAX_INTERVAL_MS;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.DEFAULT_JUDGMENT_STATE_VALUE;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.TIMER_PERIOD_MS;

import com.mitsubishielectric.ahu.efw.ddcontrol.JudgmentDisableInterface;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.logger.IJudgmentDecisionLogger;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.logger.IJudgmentInputStorer;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorInterface;
import com.mitsubishielectric.ahu.efw.ddcontrol.periodictaskexecutor.TimerTickProcessorInterface;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;

/**
 * JudgmentManager.
 *
 * <p>Whenever Judgment Manager gets notified about change of speed, parking state, or periodical
 * timer event it sends them to all JudgmentPairs which it has for processing. In case if Unit User
 * wants to get current Judgment State of some type- Judgment Manager gets it from the corresponding
 * pair Judgment.
 */
public final class JudgmentManager
        implements JudgmentStateProviderInterface,
                JudgmentNotificationReceiverInterface,
                JudgmentDisableInterface,
                TimerTickProcessorInterface {
    private final Map<EJudgmentType, JudgmentPair> mJudgmentMap = new ConcurrentHashMap<>();
    private volatile long mLastReceivedCpuCommandStamp = uptimeMillis();
    private final IJudgmentInputStorer mJudgmentInputStorer;
    private CpuCommTimeoutLogger mCpuCommTimeoutLogger = new CpuCommTimeoutLogger();
    private final ExecutorService mExecutorService;
    private boolean mIsDdControlEnabled;

    public JudgmentManager(
            List<JudgmentProcessorInterface> judgmentProcessorList,
            JudgmentSubscription listener,
            IJudgmentInputStorer judgmentInputStorer,
            IJudgmentDecisionLogger judgmentDecisionLogger,
            ExecutorService executorService) {
        Objects.requireNonNull(listener, "JudgmentSubscription parameter is null");
        mJudgmentInputStorer =
                Objects.requireNonNull(
                        judgmentInputStorer, "JudgmentInputStorer parameter is null");
        Objects.requireNonNull(judgmentDecisionLogger, "JudgmentDecisionLogger parameter is null");
        Objects.requireNonNull(
                judgmentProcessorList, "List<JudgmentProcessorInterface> parameter is null");
        if (judgmentProcessorList.contains(null)) {
            throw new IllegalArgumentException("List of judgment processors contains null");
        }
        for (JudgmentProcessorInterface processor : judgmentProcessorList) {
            mJudgmentMap.put(
                    processor.getJudgmentType(),
                    new JudgmentPair(processor, listener, judgmentDecisionLogger));
        }
        mExecutorService =
                Objects.requireNonNull(
                        executorService, "JudgmentManager: executorService parameter is null");
        mIsDdControlEnabled = true;
    }

    @Override
    public void onParkingStateChanged(EParkingState parkingState) {
        mExecutorService.execute(
                () -> {
                    mLastReceivedCpuCommandStamp = uptimeMillis();
                    mJudgmentInputStorer.onParkingStateChanged(parkingState);
                    for (EJudgmentType type : mJudgmentMap.keySet()) {
                        JudgmentPair pair = mJudgmentMap.get(type);
                        pair.processParkingState(parkingState);
                    }
                });
    }

    @Override
    public void onSpeedChanged(int speed) {
        mExecutorService.execute(
                () -> {
                    mLastReceivedCpuCommandStamp = uptimeMillis();
                    mJudgmentInputStorer.onSpeedChanged(speed);
                    for (EJudgmentType type : mJudgmentMap.keySet()) {
                        JudgmentPair pair = mJudgmentMap.get(type);
                        pair.processSpeedChange(speed);
                    }
                });
    }

    @Override
    public void toggleDisable(boolean disable) {
        mExecutorService.execute(
                () -> {
                    for (EJudgmentType type : mJudgmentMap.keySet()) {
                        JudgmentPair pair = mJudgmentMap.get(type);
                        pair.setJudgmentDisabled(disable);
                    }
                });
    }

    /**
     * Pass processing to all Judgment Pairs. Detect CpuComm message timeout and in this case set
     * all Judgments to RESTRICTED state
     *
     * @param ticks - number of milliseconds since start of Service
     */
    @Override
    public void onTimerTick(long ticks) {
        long delay = ticks - mLastReceivedCpuCommandStamp;
        // If messages from CpuComm missing for 3secs. DDC should notify all Judgments as
        // restricted
        boolean isCurrentCpuComTimeoutReached = delay > CPU_COMM_MESSAGE_MISSING_MAX_INTERVAL_MS;

        mCpuCommTimeoutLogger.printFirstLastTimeoutLog(isCurrentCpuComTimeoutReached, delay, ticks);

        if (isCurrentCpuComTimeoutReached) {
            mCpuCommTimeoutLogger.printPeriodicTimeoutLog(delay);
            processCpuComTimeoutExpired();
        } else {
            processTimerTickToJudgmentProcessors(ticks);
        }
    }

    private void processCpuComTimeoutExpired() {
        for (EJudgmentType type : mJudgmentMap.keySet()) {
            JudgmentPair pair = mJudgmentMap.get(type);
            pair.updateJudgmentState(ERestrictionState.RESTRICTED);
        }
    }

    private void processTimerTickToJudgmentProcessors(long ticks) {
        for (EJudgmentType type : mJudgmentMap.keySet()) {
            JudgmentPair pair = mJudgmentMap.get(type);
            pair.processTimerTick(ticks);
        }
    }

    @Override
    public ERestrictionState getState(EJudgmentType judgmentType) {
        JudgmentPair pair = mJudgmentMap.get(judgmentType);
        if (pair == null) {
            return DEFAULT_JUDGMENT_STATE_VALUE;
        }
        return pair.getJudgmentState();
    }

    @Override
    public boolean isDdControlEnabled() {
        return mIsDdControlEnabled;
    }

    /** CpuCommTimeoutLogger class serve for logging CpuComm timeout event */
    private final class CpuCommTimeoutLogger {
        private boolean mIsLastCpuComTimeoutReached = false;
        public static final long ONE_MINUTE_IN_MILLIS = 60000L;

        /**
         * Print log about reach CpuComm message timeout or about CpuComm messages received again
         * after timeout
         *
         * @param isCpuComTimeout is CpuComm message timeout reached
         * @param delay time since the last message from CpuComm in millis
         * @param timestamp time since boot in millis
         */
        public void printFirstLastTimeoutLog(boolean isCpuComTimeout, long delay, long timestamp) {
            if (!mIsLastCpuComTimeoutReached) {
                if (isCpuComTimeout) {
                    mJudgmentInputStorer.onCpuComTimeoutStartExpired(delay, timestamp);
                    mIsLastCpuComTimeoutReached = true;
                }
            } else {
                if (!isCpuComTimeout) {
                    mJudgmentInputStorer.onCpuComTimeoutFinishExpired(timestamp);
                    mIsLastCpuComTimeoutReached = false;
                }
            }
        }

        /**
         * Print log about CpuComm timeout if "delay" is a multiple of {@link #ONE_MINUTE_IN_MILLIS}
         * +/- {@link #TIMER_PERIOD_MS} (initially each minute)
         *
         * @param delay time since the last message from CpuComm in millis
         */
        public void printPeriodicTimeoutLog(long delay) {
            // TIMER_PERIOD_MS is a precision that equals to the period call of this task (don't use
            // less value)
            if ((delay % ONE_MINUTE_IN_MILLIS) <= TIMER_PERIOD_MS) {
                mJudgmentInputStorer.onCpuComTimeoutStillExpired(delay);
            }
        }
    }
}
