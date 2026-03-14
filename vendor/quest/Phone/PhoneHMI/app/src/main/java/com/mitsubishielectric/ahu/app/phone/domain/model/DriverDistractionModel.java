/**
 * @file        DriverDistractionModel.java
 * @brief       class used to get Driver Distraction details from presenter to model and vice versa.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sandhya V K
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.List;

/**
 * @brief This is an model interface class used to get Driver Distraction details from presenter to
 *        model and vice versa.
 */

public class DriverDistractionModel implements IDriverDistractionModel,
        IDdStatusObserver, ICallStatusObserver  {

    /**
     * Singleton instance for IDriverDistractionModel
     */
    private static IDriverDistractionModel sDriverDistractionModel = null;

    /**
     * variable instance of IDriverDistractionStatusChange
     */
    private IDriverDistractionStatusChange mDdStateChangeListener;

    /**
     * variable to store object of PhoneServiceInterface
     */
    private PhoneServiceInterface mPhoneServiceInterface;

    /**
     * variable to store driver distraction state
     */
    private int mDdState = PhoneHmiConstants.INVALID_TYPE;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Instance of PhoneCallbackManagerModel class.
     */
    private final PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * @brief Constructor of Driver Distraction Model
     */
    private DriverDistractionModel() {
        mPhoneServiceInterface = PhoneServiceInterface.getInstance();
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        setListener();
    }

    /**
     * @brief Method used to add listeners.
     */
    private void setListener() {
        TraceLog.entryLog();
        addListener();
        TraceLog.exitLog();
    }


    /**
     * @brief This method is used to get the singleton instance of IDriverDistractionModel.
     * @return DriverDistractionModel : Instance of Driver Distraction Model.
     */
    public static synchronized IDriverDistractionModel getInstance() {
        TraceLog.entryLog();
        if (sDriverDistractionModel == null) {
            sDriverDistractionModel = new DriverDistractionModel();
        } else {
            //do nothing
        }
        TraceLog.exitLog();
        return sDriverDistractionModel;
    }

    /**
     * @brief This method is used to set Driver Distraction presenter listener
     * @param ddStateChangeListener : Instance of IDriverDistractionStatusChange
     */
    @Override
    public void setStateChangedListener(IDriverDistractionStatusChange ddStateChangeListener) {
        TraceLog.entryLog();
        mDdStateChangeListener = ddStateChangeListener;
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    @Override
    public void addListener() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_DD_STATUS_CHANGE, this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_CALL_STATUS_OBSERVER, this);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove listener of CallbackManager.
     */
    @Override
    public void removeListener() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_DD_STATUS_CHANGE, this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_CALL_STATUS_OBSERVER, this);
    }

    /**
     * @brief This method is used to notify the change status of Driver Distraction
     * @param type : Type of connection status
     * @param map : To store the service data
     */
    @Override
    public void notifyStatus(int type, HashMap map) {
        TraceLog.entryLog();
        if (map != null && !map.isEmpty()) {
            DriverDistractionInformation ddInfo = (DriverDistractionInformation) map
                    .get(PhoneHmiConstants.KEY_DDSERVICE_DATA);
            if (ddInfo != null && mDdStateChangeListener != null) {
                mDdStateChangeListener.onDdStateChanged(ddInfo.getJudgementType(),
                        ddInfo.getState());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Judgement State of Driver Distraction
     * @return Driver distraction judgements state
     */
    @Override
    public int getDdState() {
        TraceLog.entryLog();
        if (mDdState == PhoneHmiConstants.INVALID_TYPE) {
            mLogUtility.info(PhoneHmiLogIds.DDM_GDS_DD_STATE_NULL);
            if (mPhoneServiceInterface != null) {
                mDdState = mPhoneServiceInterface.getJudgementState();
            } else {
                //if PhoneService connection is not estsblished set default
                mDdState = PhoneHmiConstants.DRIVER_DISTRACTION_STATE_NOT_RESTRICTED;
                mLogUtility.warn(PhoneHmiLogIds.DDM_GDS_MPHN_SRVC_INTRFCE_NULL);
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDdStatus " + mDdState);
        mLogUtility.info(PhoneHmiLogIds.DDM_GET_DD_STATE, mDdState);
        TraceLog.exitLog();
        return mDdState;
    }

    /**
     * @brief This method notify Driver distraction state changed event.
     * @param judgementType : Driver Distraction JudgementType
     * @param state : Driver Distraction restriction state
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " onDdStateChanged :"
                + judgementType + " state : " + state);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DD_STATE_CHANGED,
                new Integer[]{judgementType, state});
        mDdState = state;
        mDdStateChangeListener.onDdStateChanged(judgementType, mDdState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called for playing rejection tone for driver distraction.
     */
    @Override
    public void playRejectionTone() {
        TraceLog.entryLog();
        if (mPhoneServiceInterface != null) {
            mPhoneServiceInterface.playRejectionTone();

        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mPhoneServiceInterface is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the call status changes.
     * @param callDataList : Contains the call detail list
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        // do nothing.
    }

    /**
     * @brief Function used to notify the bind status changes.
     */
    @Override
    public void rebindSuccessPhoneService() {
        mDdState = PhoneHmiConstants.INVALID_TYPE;
    }

    /**
     * @brief Function used to notify the call duration changes.
     * @param callId : Contains the active call Id
     * @param duration : Contains the call duration
     */
    @Override
    public void callDurationChanged(int callId, long duration) {
        //do nothing.
    }

    /**
     * @brief Function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    @Override
    public void callAudioTransferStatusChanged(String deviceId, int state) {
         //do nothing.
    }

    /**
     * @brief Function used to notify the call mute status changes.
     * @param micMuteStatus : mic mute status.
     */
    @Override
    public void callMuteStatusChanged(int micMuteStatus) {
        //do nothing
    }
}
