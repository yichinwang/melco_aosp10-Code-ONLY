/*
 * @file      HistoricDataTimer.java
 * @brief     This class is a TimerTask which is to get radio historic data for Diagnostic service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.TAG;

import android.util.Log;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Timer;
import java.util.TimerTask;


/**
 * @brief This class is a TimerTask which is used to increment counter in every 15 minutes for Diag.
 */
public class HistoricDataTimer {

    /**
     * Constant for keeping the playback time interval 15 min.
     */
    private static final long TOTAL_PLAYBACK_TIME_IN_MILLIS = 900000;

    /**
     * Constant for keeping the playback time interval 1 ms.
     */
    private static final long ONE_MIN_TIME_IN_MILLIS = 1000;

    /**
     * Member variable to store instance of HistoricDataTimer.
     * The changes made in one variable will gets reflected to other if accessed by multiple threads
     */
    private static HistoricDataTimer sHistoricalDataTimer;

    /**
     * Member variable to store instance of TimerTaskJob.
     * Single instance is created.
     */
    private static TimerTaskJob sTimerTask;

    /**
     * Member variable to check if Timer is running.
     */
    private boolean mIsTimerRunning;

    /**
     * Member variable to store instance of TimerTaskJob.
     */
    private TimerTaskJob mRunnableTimerTask;

    /**
     * Member variable to store instance of Timer.
     */
    private Timer mTimer;

    /**
     * Member variable to store interval time to repeat the counter.
     */
    private long mTimeInterval = SxmConstants.DEFAULT_TIMER_VALUE;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Default constructor.
     */
    private HistoricDataTimer() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mIsTimerRunning = false;
    }

    /**
     * @brief  Method used as a singleton with synchronized locking.
     * @return HistoricDataTimer : Returns the singleton instance.
     */
    public static HistoricDataTimer getInstance() {
        HistoricDataTimer timer = sHistoricalDataTimer;
        if (timer == null) {
            synchronized (HistoricDataTimer.class) {
                timer = sHistoricalDataTimer;
                if (timer == null) {
                    timer = new HistoricDataTimer();
                    sHistoricalDataTimer = timer;
                    sTimerTask = sHistoricalDataTimer.new TimerTaskJob();
                }
            }
        }
        return sHistoricalDataTimer;
    }

    /**
     * @brief This method is to start timer.
     */
    public void start() {
        if (!mIsTimerRunning) {
            mIsTimerRunning = true;
            sTimerTask.start();
        }
    }

    /**
     * @brief This method is to stop timer.
     */
    public void stop() {
        if (mIsTimerRunning) {
            mIsTimerRunning = false;
            sTimerTask.stop();
        }
    }

    /**
     * @brief Private inner class allowing non-static extension of TimerTask.
     *       This is necessary to use within the singleton.
     *       Only make changes to doTask() to call the task to be performed.
     */
    private class TimerTaskJob extends TimerTask {
        @Override
        public void run() {
            doTask();
        }

        /**
         * @brief Method to start timer.
         */
        public void start() {
            long stoppedTime = SiriusxmSharedPreference.getInstance().getSiriusXmSharedPrefLong(
                    SxmConstants.STOP_TIMER_KEY);
            TraceLog.log(Log.INFO, TAG, "Historical data stopped time: " + stoppedTime);
            mLogUtility.info(SiriusServiceLogIds.DIAG_HISTORIC_TIMER_VALUE, "Stopped timer:" + (int) stoppedTime);
            int historicalData = SiriusxmSharedPreference.getInstance().getSiriusXmSharedPrefInt(
                    SxmConstants.SXM_HISTORIC_COUNTER_KEY);
            TraceLog.log(Log.INFO, TAG, "Historical data counter: " + historicalData);
            mLogUtility.info(SiriusServiceLogIds.DIAG_HISTORIC_COUNTER, (int) historicalData);
            if (historicalData != SiriusxmConstants.INVALID_VALUE) {
                mTimeInterval = stoppedTime;
                mLogUtility.info(SiriusServiceLogIds.DIAG_HISTORIC_REMAINING_TIMER, (int) mTimeInterval);
            } else {
                // Initial case reset counter to 0.
                SiriusxmSharedPreference.getInstance().setSiriusXmSharedPrefInt(
                        SxmConstants.SXM_HISTORIC_COUNTER_KEY, SxmConstants.DEFAULT_VALUE);
                mLogUtility.info(SiriusServiceLogIds.DIAG_HISTORIC_TIMER_RESET);
            }
            cancelTimer();
            mLogUtility.info(SiriusServiceLogIds.DIAG_TIMERTASK_START_ENTRY);
            mRunnableTimerTask = new TimerTaskJob();
            mTimer = new Timer(true);
            mTimer.scheduleAtFixedRate(mRunnableTimerTask, SxmConstants.DEFAULT_VALUE,
                    ONE_MIN_TIME_IN_MILLIS);
        }

        /**
         * @brief Method to stop timer.
         */
        public void stop() {
            mLogUtility.info(SiriusServiceLogIds.DIAG_TIMERTASK_STOP_ENTRY);
            SiriusxmSharedPreference.getInstance().setSiriusXmSharedPrefLong(
                    SxmConstants.STOP_TIMER_KEY, mTimeInterval);
            mLogUtility.info(SiriusServiceLogIds.DIAG_HISTORIC_TIMER_STOP, (int) mTimeInterval);
            mTimeInterval = SxmConstants.DEFAULT_TIMER_VALUE;
            mRunnableTimerTask.cancel();
            mTimer.cancel();
        }

        /**
         * @brief Method to increment counter for historic data.
         */
        private void doTask() {
            if (mTimeInterval >= TOTAL_PLAYBACK_TIME_IN_MILLIS) {
                int counter = SiriusxmSharedPreference.getInstance().getSiriusXmSharedPrefInt(
                        SxmConstants.SXM_HISTORIC_COUNTER_KEY);
                counter++;
                SiriusxmSharedPreference.getInstance().setSiriusXmSharedPrefInt(
                        SxmConstants.SXM_HISTORIC_COUNTER_KEY, counter);
                mTimeInterval = SxmConstants.DEFAULT_TIMER_VALUE;
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Historic data: " + counter);
                mLogUtility.info(SiriusServiceLogIds.DIAG_HISTORIC_COUNTER, counter);
            } else {
                mTimeInterval += ONE_MIN_TIME_IN_MILLIS;
            }
        }

        /**
         * @brief Method to cancel timer.
         */
        private void cancelTimer() {
            if (mRunnableTimerTask != null) {
                mRunnableTimerTask.cancel();
                mRunnableTimerTask = null;
            }
            if (mTimer != null) {
                mTimer.cancel();
                mTimer = null;
            }
        }
    }
}