/*
 * @file      EmmaHelper.java
 * @brief     This class is used for handling the EMMA wake up and shutdown sequential handling.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.EmmaHelper.Emma.EXECUTE_NEXT;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.EmmaHelper.Emma.EXECUTE_SHUTDOWN;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.EmmaHelper.Emma.EXECUTE_WAKEUP;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.EmmaHelper.Emma.SHUTDOWN;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.EmmaHelper.Emma.WAKEUP;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;

import androidx.annotation.IntDef;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Calendar;
import java.util.Date;

/**
 * @brief This class is used for handling the EMMA wake up and shutdown sequential handling.
 */
public class EmmaHelper {

    /**
     * @brief All Emma helper constants will be declared here.
     */
    @IntDef({WAKEUP, SHUTDOWN, EXECUTE_NEXT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface Emma {
        int WAKEUP = 1;
        int SHUTDOWN = 2;
        int EXECUTE_NEXT = 3;
        int EXECUTE_WAKEUP = 4;
        int EXECUTE_SHUTDOWN = 5;
    }

    /**
     * Member variable for keeping the instance of EmmaHelper class object.
     */
    private static EmmaHelper sInstance = new EmmaHelper();

    /**
     *  Member variable for keeping IDLE status.
     */
    private static final int IDLE = 0;

    /**
     *  Member variable for keeping class tag.
     */
    private static final  String TAG = SiriusxmConstants.TAG + "_EMMA";

    /**
     *  Member variable for keeping handler instance.
     */
    private Handler mHandler;

    /**
     *  Member variable for keeping last processed item.
     */
    private int mLastProcessed;

    /**
     *  Member variable for keeping current processing item.
     */
    private int mCurrentProcessing;

    /**
     *  Member variable for keeping queue. Here queue will be having only one item.
     *  So queue concept using int.
     */
    private int mQueue;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor for class.
     */
    private EmmaHelper() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mLastProcessed = IDLE;
        mCurrentProcessing = IDLE;
        mQueue = IDLE;
    }

    /**
     * @brief This method is used for getting singleton instance.
     * @return instance : Singleton instance of class.
     */
    public static EmmaHelper getInstance() {
        return sInstance;
    }

    /**
     * @brief This method is used for init this class.
     */
    public void init() {
        mHandler = new Handler(Looper.getMainLooper()) {
            @Override
            public void handleMessage(final Message msg) {
                super.handleMessage(msg);
                TraceLog.log(Log.INFO, TAG, "handleMessage:" + msg.what);
                mLogUtility.info(SiriusServiceLogIds.SXM_EMMA_HELPER, "Message:" + msg.what);
                logCurrentStatus();
                switch (msg.what) {
                    case WAKEUP:
                    case SHUTDOWN:
                        addAndProcess(msg);
                        break;

                    case EXECUTE_WAKEUP:
                        mCurrentProcessing = WAKEUP;
                        SiriusxmExtendedServiceManager.getInstance().startApplication();
                        break;

                    case EXECUTE_SHUTDOWN:
                        mCurrentProcessing = SHUTDOWN;
                        SiriusxmExtendedServiceManager.getInstance().shutDownEmma();
                        break;

                    case EXECUTE_NEXT:
                        TraceLog.log(Log.INFO, TAG, "completed." + getString(mCurrentProcessing));
                        mLogUtility.info(SiriusServiceLogIds.SXM_EMMA_HELPER, "EXECUTE_NEXT:"
                                + getString(mCurrentProcessing));
                        mLastProcessed = mCurrentProcessing;
                        mCurrentProcessing = IDLE;
                        process();
                        break;

                    default:
                        mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "EmmaHelper.init() : default never expected");
                        break;
                }
            }
        };
    }

    /**
     * @brief This method is used to handle messages.
     * @param what : Emma constants defined in class.
     */
    public void sendMessages(@Emma int what) {
        Date currentTime = Calendar.getInstance().getTime();
        mLogUtility.info(SiriusServiceLogIds.SXM_EMMA_HELPER, "sendMessages:" + what);
        TraceLog.log(Log.INFO, TAG, "sendMessage " + currentTime.toString());
        Message message = mHandler.obtainMessage();
        message.what = what;
        message.obj = currentTime.toString();
        mHandler.sendMessage(message);
    }

    /**
     * @brief This method is used for processing and adding to as required.
     * @param msg : Message object to be processed.
     */
    private void addAndProcess(Message msg) {
        String logString;
        logString = "msg: " + getString(msg.what);

        if (mCurrentProcessing == IDLE && mLastProcessed == msg.what) {
            logString += "DISCARDED already processed";
        } else if (mCurrentProcessing == msg.what) {
            mQueue = IDLE;
            logString += "CLEARED QUEUE on current processing is equal";
        } else if (mQueue == IDLE || mQueue == msg.what) {
            mQueue = msg.what;
            logString += "ADDED";
        } else {
            logString += "DISCARDED";
        }
        TraceLog.log(Log.INFO, TAG, logString);
        mLogUtility.info(SiriusServiceLogIds.SXM_EMMA_HELPER, "addAndProcess " + logString);
        process();

    }

    /**
     * @brief To log the current status.
     */
    private void logCurrentStatus() {
        String logString = "Current: " + getString(mCurrentProcessing)
                + " last: " + getString(mLastProcessed)
                + " Queue: " + (mQueue == IDLE ? "nothing" : getString(mQueue));
        mLogUtility.info(SiriusServiceLogIds.SXM_EMMA_HELPER, "logCurrentStatus " + logString);
        TraceLog.log(Log.INFO, TAG, logString);
    }

    /**
     * @brief This method is used to get the string status.
     * @param input : Input process constant.
     * @return String : Readable input.
     */
    private String getString(int input) {
        String item;
        if (input == WAKEUP) {
            item = "START";
        } else if (input == SHUTDOWN) {
            item = "STOP";
        } else {
            item = "none";
        }
        return item;
    }

    /**
     * @brief This method is called to process next queue item.
     */
    private void process() {
        if (mCurrentProcessing == IDLE) {
            if (mQueue != IDLE) {
                Integer removed = mQueue;
                mQueue = IDLE;
                int keyToBeProcessed = IDLE;
                if (WAKEUP == removed) {
                    keyToBeProcessed = EXECUTE_WAKEUP;
                } else if (SHUTDOWN == removed) {
                    keyToBeProcessed = EXECUTE_SHUTDOWN;
                } else {
                    TraceLog.log(Log.INFO, TAG, "Not expected.");
                    mLogUtility.info(SiriusServiceLogIds.SXM_EMMA_HELPER, "Not expected.");
                }
                mCurrentProcessing = removed;
                sendMessages(keyToBeProcessed);
            } else {
                TraceLog.log(Log.INFO, TAG, "Queue is IDLE.");
                mLogUtility.info(SiriusServiceLogIds.SXM_EMMA_HELPER, "Queue is IDLE.");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Task already running.");
            mLogUtility.info(SiriusServiceLogIds.SXM_EMMA_HELPER, "Task already running.");
        }
    }

    /**
     * @brief This method to clear all queued items.
     */
    public void clearQueue() {
        TraceLog.log(Log.INFO, TAG, "Queue has been cleared");
        mLogUtility.info(SiriusServiceLogIds.SXM_EMMA_HELPER, "Queue has been cleared");
        mLastProcessed = IDLE;
        mCurrentProcessing = IDLE;
        mQueue = IDLE;
    }
}
