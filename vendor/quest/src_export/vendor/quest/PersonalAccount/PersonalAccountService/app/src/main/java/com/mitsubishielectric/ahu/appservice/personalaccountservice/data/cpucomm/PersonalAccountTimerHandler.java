/**
 * @file        PersonalAccountTimerHandler.java
 * @brief       This PersonalAccountTimerHandler class is defines time period of Vcpu request.
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_FIVE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_THREE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DELAY_BEFORE_TASK_EXECUTION;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DELAY_BETWEEN_TASK_EXECUTION;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DELAY_FOR_CLEAR_PERSONALDATA;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.Timer;
import java.util.TimerTask;


/**
 * @brief PersonalAccountTimerHandler handle all timer actions related to initiated memory recall.
 */
public class PersonalAccountTimerHandler {

    private int mRetryMaxCount = DATA_VALUE_THREE;
    private int mRetryMinCount = DATA_VALUE_ZERO;
    private int mClearRetryMaxCount = DATA_VALUE_FIVE;
    private int mClearRetryMinCount = DATA_VALUE_ZERO;
    private int mCurrentAccountMemorySeatPosition = DATA_VALUE_ZERO;

    private Timer mMemoryReCallTimer;
    private Timer mClearPersonalDataTimer;
    private PersonalAccountITimer mPersonalAccountITimer;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility
            .getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * @brief constructor.
     * @params : instance of  PersonalAccountITimer
     */
    public PersonalAccountTimerHandler(PersonalAccountITimer personalAccountITimer) {
        this.mPersonalAccountITimer = personalAccountITimer;
    }

    /**
     * @brief method to cancel timer
     */
    public void cancelTimer() {
        if (mMemoryReCallTimer != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_TIMER_HANDLER_MEMORY_RECALL_CANCEL_TIMER);
            mMemoryReCallTimer.cancel();
            int count = mMemoryReCallTimer.purge();
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_TIMER_HANDLER_MEMORY_RECALL_PURGE_TASK, count);
        }
    }

    /**
     * @brief method to cancel timer
     */
    public int cancelTimerClearPersonalData() {
        int count = 0;
        if (mClearPersonalDataTimer != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_TIMER_HANDLER_CLEAR_CANCEL_TIMER);
            mClearPersonalDataTimer.cancel();
            count = mClearPersonalDataTimer.purge();
        }
        return count;
    }

    /**
     * @brief method to start timer
     * @param currentAccountMemorySeatPosition : selected memory seat position
     */
    public void beginTimer(int currentAccountMemorySeatPosition) {
        mRetryMinCount = DATA_VALUE_ZERO;
        mCurrentAccountMemorySeatPosition = currentAccountMemorySeatPosition;
        mMemoryReCallTimer = new Timer();
        mMemoryReCallTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (mRetryMinCount <= mRetryMaxCount) {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_TIMER_HANDLER_BEGIN_TIMER_RETRY_MIN_COUNT, mRetryMinCount);
                    mRetryMinCount++;
                    mPersonalAccountITimer.startTimers(mCurrentAccountMemorySeatPosition);
                } else {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_TIMER_HANDLER_BEGIN_TIMER_RETRY_MIN_COUNT_GREATER_THAN_MAX_COUNT);
                    boolean status = this.cancel();
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_TIMER_HANDLER_CANCEL_TIMER_TASK, status);
                    cancelTimer();
                    resetValues();
                }
            }
        }, DELAY_BEFORE_TASK_EXECUTION, DELAY_BETWEEN_TASK_EXECUTION);
    }

    /**
     * @brief method to start timer for ClearPersonalData
     * @param accountSize : account size
     * @param carModel : car model
     * @param requestType : request type
     */
    public void beginTimerForClearPersonalData(int accountSize, final int carModel, int requestType) {
        String info = "accountSize:" + accountSize + ";carModel:" + carModel;
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_TIMER_HANDLER_CLEAR_BEGIN_ACCOUNT_SIZE, info);
        mClearRetryMinCount = DATA_VALUE_ZERO;
        mClearRetryMaxCount = accountSize;
        mClearPersonalDataTimer = new Timer();
        mClearPersonalDataTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (mClearRetryMinCount < mClearRetryMaxCount) {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_TIMER_HANDLER_BEGIN_TIMER_RETRY_MIN_COUNT, mClearRetryMinCount);
                    mClearRetryMinCount = mClearRetryMinCount + DATA_VALUE_ONE;
                    mPersonalAccountITimer.startTimersForClearPersonalData(mClearRetryMinCount);
                } else if (mClearRetryMinCount == mClearRetryMaxCount) {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_TIMER_HANDLER_BEGIN_TIMER_RETRY_MIN_COUNT_GREATER_THAN_MAX_COUNT);
                    mClearRetryMinCount = mClearRetryMinCount + DATA_VALUE_ONE;
                    cancelTimerClearPersonalData();
                    resetValuesClearPersonalData();
                    mPersonalAccountITimer.notifyClearPersonalData(carModel, requestType);
                } else {
                    boolean status = this.cancel();
                    int count = cancelTimerClearPersonalData();
                    String infoLog = "TIMER_ERROR retryMinCount : " + mClearRetryMinCount
                            + ";status :" + status + ";count : " + count;
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_TIMER_HANDLER_BEGINTIME_FOR_CLEAR_PA_TIMER_ERROR_COUNT, infoLog);
                    resetValuesClearPersonalData();
                }
            }
        }, DELAY_BEFORE_TASK_EXECUTION, DELAY_FOR_CLEAR_PERSONALDATA);
    }

    /**
     * @brief method to reset value of retryMinCount
     */
    private void resetValues() {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_TIMER_HANDLER_MEMORY_RECALL_RESET_VALUES);
        mCurrentAccountMemorySeatPosition = DATA_VALUE_ZERO;
    }

    /**
     * @brief method to reset value of mClearRetryMinCount
     */
    private void resetValuesClearPersonalData() {
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_TIMER_HANDLER_CLEAR_RESET);
        //mClearRetryMinCount is not reset here. It will be reset when clearpersonaldata is invoked again.
        //In some rare cases timer is not stopped and if counter is reset multiple profile management request is send.
    }
}
