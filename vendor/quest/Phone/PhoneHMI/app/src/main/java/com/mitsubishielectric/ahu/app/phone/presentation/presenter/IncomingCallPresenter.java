/**
 * @file      IncomingCallPresenter.java
 * @brief     Interface class to update Incoming Call values to the model.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu Mannath
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.model.IIncomingCallModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IncomingCallModel;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IIncomingCallView;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief This is a presenter class used to update Incoming Call values to the model
 */
public class IncomingCallPresenter implements IIncomingCallPresenter,
        IIncomingCallModel.IIncomingStatusChange {
    /**
     * Constants for handling log message
     */
    private static final String LOG_MSG_INCOMING_CALL_VIEW_NULL = "incomingCallView is null ";

    /**
     * Singleton instance of IncomingCallPresenter
     */
    private static IIncomingCallPresenter sIncomingCallPresenter = null;

    /**
     * instance of Incoming call model
     */
    private final IIncomingCallModel mIncomingCallModel;

    /**
     * Instance of Iterator.
     */
    private Iterator<IIncomingCallView> mIterator;

    /**
     * List of IIncomingCallView
     */
    private final CopyOnWriteArrayList<IIncomingCallView> mIncomingCallView;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Mute hide status
     */
    private boolean mMuteIconHideStatus = false;

    /**
     * @brief Constructor used to set call details model object.
     */
    private IncomingCallPresenter() {
        mIncomingCallModel = IncomingCallModel.getInstance();
        setListener();
        mIncomingCallView = new CopyOnWriteArrayList<>();
        mLogUtility =  LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method used to set Listener.
     */
    private void setListener() {
        TraceLog.entryLog();
        mIncomingCallModel.setIIncomingStatusChangeListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to add the view.
     * @param incomingCallView : instance of IIncomingCallView
     */
    @Override
    public void addView(IIncomingCallView incomingCallView) {
        TraceLog.entryLog();
        if (incomingCallView != null) {
            mIncomingCallView.add(incomingCallView);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_INCOMING_CALL_VIEW_NULL);
            mLogUtility.warn(PhoneHmiLogIds.ICP_AV_INCOMING_CALL_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to remove the view.
     * @param incomingCallView : instance of IIncomingCallView
     */
    @Override
    public void removeView(IIncomingCallView incomingCallView) {
        TraceLog.entryLog();
        if (incomingCallView != null) {
            mIncomingCallView.remove(incomingCallView);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "incomingCallView is null");
            mLogUtility.warn(PhoneHmiLogIds.ICP_RV_INCOMING_CALL_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to send call details to model when call accepted.
     * @param callData : Contains the call details
     */
    @Override
    public void incomingCallAccept(CallData callData) {
        mIncomingCallModel.incomingCallAccept(callData);
    }

    /**
     * @brief Function used to send call details to model when multi phone call accepted.
     * @param callData : Contains the call details
     */
    @Override
    public void acceptMultiPhoneIncomingCall(CallData callData) {
        mIncomingCallModel.acceptMultiPhoneIncomingCall(callData);
    }

    /**
     * @brief This method is used to get the singleton instance of IncomingCallPresenter.
     * @return IncomingCallPresenter : singleton instance of IncomingCallPresenter
     */
    public static synchronized  IIncomingCallPresenter getInstance() {
        if (sIncomingCallPresenter == null) {
            sIncomingCallPresenter = new IncomingCallPresenter();
        }
        return sIncomingCallPresenter;
    }

    /**
     * @brief This method is used to get receipt number of incoming call popup.
     * @return int : receipt number
     */
    public int getReceiptNumber() {
        return mIncomingCallModel.getReceiptNumber();
    }

    /**
     * @brief Function used to send call details to model when call rejected.
     * @param callData : Contains the call details
     */
    @Override
    public void incomingCallReject(CallData callData) {
        mIncomingCallModel.incomingCallReject(callData);
    }

    /**
     * @brief get function for screen active status
     * @param  isActive : screen active status
     */
    @Override
    public void setActiveStatus(boolean isActive) {
        mIncomingCallModel.setActiveStatus(isActive);
    }

    /**
     * @brief sets incoming call open status
     * @param isIncomingOpen : incoming call open status
     */
    @Override
    public void setIsIncomingCallOpen(boolean isIncomingOpen) {
        mIncomingCallModel.setIsIncomingCallOpen(isIncomingOpen);
    }

    /**
     * @brief get function for screen active status
     * @return boolean : screen active status
     */
    @Override
    public boolean getActiveStatus() {
        return mIncomingCallModel.getActiveStatus();
    }

    /**
     * @brief sets function for call on two phones
     * @param isCallOnTwoPhones : store call on two phone status.
     */
    public void setIsCallOnTwoPhones(boolean isCallOnTwoPhones) {
        mIncomingCallModel.setIsCallOnTwoPhones(isCallOnTwoPhones);
    }

    /**
     * @brief get function for call on two phones
     * @return mIsCallOnTwoPhones : call on two phones status
     */
    public boolean getIsCallOnTwoPhones() {
        return mIncomingCallModel.getIsCallOnTwoPhones();
    }

    /**
     * @brief Sets the incoming call data instance
     * @param callData : Represents the call data.
     */
    @Override
    public void setIncomingCallData(CallData callData) {
        mIncomingCallModel.setIncomingCallData(callData);
    }

    /**
     * @brief Sets the incoming call popup receipt number
     * @param receiptNumber : receipt number
     */
    @Override
    public void setIncomingCallReceiptNumber(int receiptNumber) {
        mIncomingCallModel.setIncomingCallReceiptNumber(receiptNumber);
    }

    /**
     * @brief This method returns the calldata instance of incoming call.
     * @return CallData : calldata instance of incoming call
     */
    @Override
    public CallData getIncomingCallData() {
        return mIncomingCallModel.getIncomingCallData();
    }

    /**
     * @brief Function used to send call details to model when call is transferred.
     * @param callData : Contains the call details
     */
    @Override
    public void incomingCallTransfer(CallData callData) {
        mIncomingCallModel.incomingCallTransfer(callData);
    }

    /**
     * @brief Function used to close incoming call popup
     * @param callData : Contains the call details
     */
    @Override
    public void closeIncomingCall(CallData callData) {
        mIncomingCallModel.closeIncomingCall(callData);
    }

    /**
     * @brief Function used to perform ringtone mute operations
     */
    @Override
    public void changeRingtoneMuteStatus() {
        TraceLog.entryLog();
        mIncomingCallModel.changeRingtoneMuteStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get the ringtone mute status of incoming call
     * @return boolean : Status true or false
     */
    @Override
    public boolean getRingtoneMuteStatus() {
        return mIncomingCallModel.getRingtoneMuteStatus();
    }

    /**
     * @brief Function used to notify available status of two phone calls
     */

    @Override
    public void notifyCallOnTwoPhonesStatus() {
        mIterator = mIncomingCallView.iterator();
        while (mIterator.hasNext()) {
            IIncomingCallView incomingCallView = mIterator.next();
            if (incomingCallView != null) {
                incomingCallView.notifyCallOnTwoPhonesStatus();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_INCOMING_CALL_VIEW_NULL);
                mLogUtility.warn(PhoneHmiLogIds.ICP_NCOTPS_INCOMING_CALL_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify incoming call accept
     */
    @Override
    public void notifyIncomingCallAccept() {
        TraceLog.entryLog();
        if (mIncomingCallView != null) {
            mIterator = mIncomingCallView.iterator();
            while (mIterator.hasNext()) {
                IIncomingCallView incomingCallView = mIterator.next();
                if (incomingCallView != null) {
                    incomingCallView.notifyIncomingCallAccept();
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_INCOMING_CALL_VIEW_NULL);
                    mLogUtility.warn(PhoneHmiLogIds.ICP_NICA_INCOMING_CALL_VIEW_NULL);
                }
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds
                    .INCOMING_CALL_PRESENTER_NOTIFY_INCOMINGCALL_ACCEPT_INCOMINGCALLVIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify more than one call available
     * @param callListSize : call list size
     */
    @Override
    public void notifyMoreThanOneCallAvailable(int callListSize) {
        TraceLog.entryLog();
        mIterator = mIncomingCallView.iterator();
        while (mIterator.hasNext()) {
            IIncomingCallView incomingCallView = mIterator.next();
            if (incomingCallView != null) {
                incomingCallView.notifyMoreThanOneCallAvailable(callListSize);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_INCOMING_CALL_VIEW_NULL);
                mLogUtility.warn(PhoneHmiLogIds.ICP_NMTOCA_INCOMING_CALL_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to update ringtone mute status
     * @param muteStatus : Status true or false
     */
    @Override
    public void updateRingtoneMuteStatus(boolean muteStatus) {
        TraceLog.entryLog();
        mIterator = mIncomingCallView.iterator();
        while (mIterator.hasNext()) {
            IIncomingCallView incomingCallView = mIterator.next();
            if (incomingCallView != null) {
                incomingCallView.updateBtnSpeaker(muteStatus);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_INCOMING_CALL_VIEW_NULL);
                mLogUtility.warn(PhoneHmiLogIds.ICP_URMS_INCOMING_CALL_VIEW_NULL);
            }
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Function to accept incoming call when phone button pressed
     */
    @Override
    public void notifyAcceptIncomingCallOnPhone() {
        TraceLog.entryLog();
        if (mIncomingCallView != null) {
            mIterator = mIncomingCallView.iterator();
            while (mIterator.hasNext()) {
                IIncomingCallView incomingCallView = mIterator.next();
                if (incomingCallView != null) {
                    incomingCallView.acceptIncomingCallOnPhoneButton();
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "incomingCallView null");
                    mLogUtility.warn(PhoneHmiLogIds.ICP_NAICONP_INCOMING_CALL_VIEW_NULL);
                }
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.ICP_NOTIFY_INCOMINGCALL_ACCEPT_INCOMINGCALLVIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update ringtone mute status to the view.
     */
    @Override
    public void unMuteRingtone() {
        mIncomingCallModel.unMuteRingtone();
    }

    /**
     * @brief Method to set incoming call display status
     * @param status : Display status true or false
     */
    @Override
    public void setIncomingCallDisplayStatus(boolean status) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_PRESENTER_DISPLAY_STATUS, status);
        mIncomingCallModel.setIncomingCallDisplayStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get call list size except terminated calls.
     * @param callDataList : List of call data.
     * @return int : number of valid calls.
     */
    @Override
    public int getValidCallListSize(List<CallData> callDataList) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIncomingCallModel.getValidCallListSize(callDataList);
    }

    /**
     * @brief Method to get mute button hide status.
     * @return boolean : mute button hide status.
     */
    @Override
    public boolean getMuteButtonHideStatus() {
        TraceLog.entryLog();
        TraceLog.log(PhoneHmiConstants.TAG, "getMuteButtonHideStatus " + mMuteIconHideStatus);
        mLogUtility.info(PhoneHmiLogIds.PH_ICP_GET_MUTE_BUTTON_HIDE_STATUS, mMuteIconHideStatus);
        TraceLog.exitLog();
        return mMuteIconHideStatus;
    }

    /**
     * @brief Method to set mute button hide status.
     * @param status : mute button hide status.
     */
    @Override
    public void setMuteButtonHideStatus(boolean status) {
        TraceLog.entryLog();
        mMuteIconHideStatus = status;
        TraceLog.log(PhoneHmiConstants.TAG, "setMuteButtonHideStatus " + mMuteIconHideStatus);
        mLogUtility.info(PhoneHmiLogIds.PH_ICP_SET_MUTE_BUTTON_HIDE_STATUS, mMuteIconHideStatus);
        TraceLog.exitLog();

    }

    /**
     * @brief Function used to get the status of other call availability in HU
     * @return boolean : Status true or false
     */
    @Override
    public boolean getOtherCallAvailable() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIncomingCallModel.isAnyOtherCallAvailable();
    }
}
