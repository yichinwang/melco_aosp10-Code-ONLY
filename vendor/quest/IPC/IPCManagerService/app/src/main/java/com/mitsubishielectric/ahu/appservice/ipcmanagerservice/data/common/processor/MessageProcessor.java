/**
 * @file      MessageProcessor.java
 * @brief     MessageProcessor is an abstract class to provide support implementation, to
 *            process the message, to child classes.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.processor;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.MessageTimer;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.PriorityDataHandler;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestQueueManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcServiceCpuComManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.NavigationInfo;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicInfoMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneInfoMessageForCherokeeAndMx;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;

/**
 *@brief MessageProcessor class is an abstract class to provide support for processing.
 */
public abstract class MessageProcessor {

    /**
     * Instance of IpcCpuComServiceListener class.
     */
    protected final IpcCpuComServiceListener mIpcCpuComListener;

    /**
     * Member variable to store instance of IpcServiceCpuComManager.
     */
    protected IpcServiceCpuComManager mIpcServiceCpuComManager;

    /**
     * Instance of RequestQueueManager.
     */
    protected RequestQueueManager mRequestQueueManager;

    /**
     * Instance of NavigationInfo.
     */
    protected NavigationInfo mNavigationInfo;

    /**
     * Instance of PriorityDataHandler.
     */
    protected PriorityDataHandler mPriorityDataHandler;

    /**
     * Instance of Util class.
     */
    protected Util mUtil;

    /**
     * Instance of logdog initialization.
     */
    protected LogUtility mLogUtility;

    /**
     * Current processing item.
     */
    protected IpcRequestData mCurrentProcessingItem;

    /**
     * Current processing Telematic item.
     */
    protected AbstractCommand mCurrentProcessingCmd;

    /**
     * Current processing item.
     */
    protected IpcRequestData mProcessingPriorityAudioItem;

    /**
     * Current processing item.
     */
    protected IpcRequestData mProcessingAudioItem;

    /**
     * Boolean already processing message or not.
     */
    protected boolean mIsProcessing;

    /**
     * Boolean already processing message or not.
     */
    protected boolean mIsProcessingTimerRunning;

    /**
     * Variable to store status if VCPU communication is stopped by VPS.
     */
    protected boolean mIsVcpuCommunicationStopped;

    /**
     * Boolean timer running for V-Cpu or not.
     */
    protected boolean mIsTimerRunningForVcpu;

    /**
     * Current processing phone item.
     */
    protected IpcRequestData mProcessingPhoneItem;


    /**
     * @brief Default constructor of the MessageProcessor class.
     */
    MessageProcessor() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
        mRequestQueueManager = RequestQueueManager.getInstance();
        mIpcServiceCpuComManager = IpcServiceCpuComManager.getInstance();
        mIpcCpuComListener = IpcCpuComServiceListener.getInstance();
        mNavigationInfo = new NavigationInfo();
        mPriorityDataHandler = new PriorityDataHandler();
        mUtil = Util.getInstance();
        mLogUtility.debug(IpcServiceManagerConstants.MESSAGE_PROCESSOR,
                "MessageProcessor class created");
    }

    /**
     * @brief Method to initiate process of message sending. Before initiate check if
     *        any message is in process state or timer is in running state. if not then
     *        initiate.
     */
    public void initiateMessageSending(boolean isTbtOrLaneGuidanceReq) {
        if (!mIsProcessing) {
            mIsProcessing = true;
            if (!isCallOngoing() && (!mRequestQueueManager.checkRequestExist() && !isNextRequestAudioType())) {
                resetToDefault();
            }
            processNext(false);
        } else if (isTbtOrLaneGuidanceReq) {
            processNext(true);
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.INITIATE_SENDING_PROCESSING_IS_TRUE);
        }
    }

    /**
     * @brief Method to start processing and sending of message from queue.
     */
    public void startResendingQuedMessage(boolean isTbtOrLaneGuidanceReq) {
        entryLog();
        if (getProcessingStatus() && mIsProcessingTimerRunning) {
            if (!isTbtOrLaneGuidanceReq) {
                cancelTimer();
            }
            mIsProcessing = true;
            if (!isCallOngoing() && (!mRequestQueueManager.checkRequestExist() && !isNextRequestAudioType())) {
                resetToDefault();
            }
            processNext(false);
        }
        exitLog();
    }

    /**
     * @brief Method to notify onBind service.
     */
    public void onCpuComServiceBinderReceived() {
        entryLog();
        subscribeCmdListener();
        exitLog();
    }

    /**
     * @brief Method to subscribe cmd listener to VCPU.
     */
    protected abstract void subscribeCmdListener();

    /**
     * @brief Method to get list of Cpu command for the subscription of vehicle related features
     * @return List of cpu command.
     */
    protected abstract List<CpuCommand> getSubscribeCmdList();

    /**
     * @brief Method provide working status.
     * @return status.
     */
    public boolean getWorkingStatus() {
        return mIpcCpuComListener.getWorkingModeStatus();
    }

    /**
     * @brief Method provide working status.
     * @return status.
     */
    public boolean getVcpuCommunicationStopped() {
        return mIsVcpuCommunicationStopped;
    }

    /**
     * @brief Method to get the processing status.
     * @return processing or not.
     */
    public boolean getProcessingStatus() {
        return mIsProcessing;
    }

    /**
     * @brief Method to get the timer status for vehicle line G.Cherokee.
     * @return timer is running or not.
     */
    public boolean getTimerStatusForWlOrMx() {
        return mIsProcessingTimerRunning;
    }

    /**
     * @brief Method to get the timer status for V-Cpu.
     * @return timer is running or not.
     */
    boolean getTimerStatusForVcpu() {
        return mIsTimerRunningForVcpu;
    }

    /**
     * @brief Method to check and process the next message.
     */
    protected abstract void processNext(boolean isTbtOrLaneGuidanceReq);

    /**
     * @brief Method to process and send Navigation request.
     */
    protected abstract void handleNavigationMsgIfAvailable();

    /**
     * @brief Method to check type of the request and format the request.
     * @param requestData Message data to process.
     */
    protected abstract void processMessage(IpcRequestData requestData);

    /**
     * @brief Method to strat timer to wait for VCPU response.
     */
    protected abstract void startTimerforVcpuResponse();

    /**
     * @brief This method is to start timer of 1000ms for vehicle line G.Cherokee.
     */
    protected void cancelTimer() {
        entryLog();
        MessageTimer.getInstance().cancel();
        mIsProcessingTimerRunning = false;
        mLogUtility.debug(IpcServiceManagerConstants.TIMER_STATUS_CHEROKEE,
                "Timer stopped : " + mIsProcessingTimerRunning);
        exitLog();
    }

    /**
     * @brief This method is to start timer of 1000ms for vehicle line G.Cherokee.
     */
    protected void cancelTimerforVcpu() {
        entryLog();
        MessageTimer.getInstance().cancel();
        mIsTimerRunningForVcpu = false;
        mLogUtility.debug(IpcServiceManagerConstants.TIMER_STATUS_VCPU,
                "Timer stopped : " + mIsTimerRunningForVcpu);
        exitLog();
    }

    /**
     * @brief initiate message navigation sending.
     * @param cmd Navigation request data.
     */
    protected void initiateNavigationCpuMessage(AbstractCommand cmd) {
        entryLog();
        mCurrentProcessingCmd = null;
        if (mIpcServiceCpuComManager != null) {
            if (cmd != null) {
                mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_NAVIGATION_MESSAGE_DATA,
                        "Message Navigation : " + cmd.getData());
                mIpcServiceCpuComManager.sendCommand(cmd);
                mNavigationInfo.setNavigationMsg(cmd);
                mNavigationInfo.setValid(false);
            } else {
                mIsProcessing = false;
                mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_NAVIGATION_MESSAGE_DATA,
                        "Message Navigation : CMD value null");
            }
        } else {
            mIsProcessing = false;
            mLogUtility.debug(IpcServiceManagerConstants.IPC_CPU_COM_INSTANCE_NULL,
                    "method : initiateNavigationCpuMessage()");
        }
        exitLog();
    }

    /**
     * @brief This method is to check if seeking is enabled.
     * @return boolean value of Seeking.
     */
    public boolean isSeeking(IpcRequestData requestData) {
        entryLog();
        boolean isSeeking = false;
        if (requestData != null && requestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO)  {
            TelematicInfoMessage mMsgRequest = (TelematicInfoMessage) requestData;
            if (mMsgRequest.getInfoCode() == IpcManagerConstants.MediaInfoCode.SEEKING) {
                isSeeking = true;
                mLogUtility.debug(IpcServiceManagerConstants.IPC_SEEKING_IS_ENABLED);
            }
        }
        exitLog();
        return isSeeking;
    }

    /**
     * @brief Send telematic request to VCPU and process next message after that.
     * @param request Telematic request data.
     */
    protected abstract void sendDirectCpuMessage(AbstractCommand request);

    /**
     * @brief Method to setting the default value.
     */
    protected abstract void resetToDefault();

    /**
     * @brief Method to send priority Request data.
     */
    protected abstract void sendPriorityRequest();

    /**
     * @brief Method to check whether call has ended or not.
     */
    protected boolean hasCallEnded() {
        boolean hasCallEnded = false;
        if (mCurrentProcessingItem != null && (mCurrentProcessingItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE
                || mCurrentProcessingItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX
                || mCurrentProcessingItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_TYPE2)) {
            PhoneInfoMessageForCherokeeAndMx mPhoneInfoMessage
                    = (PhoneInfoMessageForCherokeeAndMx) mCurrentProcessingItem;
            if ((mPhoneInfoMessage.getPhoneData2() == null
                    && mPhoneInfoMessage.getPhoneData3() == null
                    && mPhoneInfoMessage.getPhoneData1().getInfoCode()
                    == IpcManagerConstants.PhoneInfoCodeForCherokee.NO_TEXT)
                    && (mPhoneInfoMessage.getPhoneData1().getTextData() == null)) {
                hasCallEnded = true;
            }
        }
        return hasCallEnded;
    }

    /**
     * @brief Method to check whether call has ended or not.
     */
    protected boolean isCallOngoing() {
        boolean isCallOngoing = false;
        mLogUtility.debug(IpcServiceManagerConstants.AUDIO_IS_CALL_ONGOING_ENTRY);
        if (mCurrentProcessingItem != null && (mCurrentProcessingItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE
                || mCurrentProcessingItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX
                || mCurrentProcessingItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_TYPE2)) {
            mLogUtility.debug(IpcServiceManagerConstants.AUDIO_IS_CALL_ONGOING_MX_WL);
            PhoneInfoMessageForCherokeeAndMx mPhoneInfoMessage
                    = (PhoneInfoMessageForCherokeeAndMx) mCurrentProcessingItem;
            if ((mPhoneInfoMessage.getPhoneData1().getInfoCode()
                    != IpcManagerConstants.PhoneInfoCodeForCherokee.NO_TEXT)) {
                mLogUtility.debug(IpcServiceManagerConstants.AUDIO_IS_CALL_ONGOING_ACTIVE);
                isCallOngoing = true;
            }
        }
        return isCallOngoing;
    }

    /**
     * @brief Method to check Phone Popup setting enabled or not
     * @return Phone popup setting status.
     */
    public abstract boolean isPhonePopupEnabled();

    /**
     * @brief Method to clear Vcpu Communication
     */
    public void clearVcpuCommunication() {
        entryLog();
        stopVcpuCommunication();
        unsubscribeVcpuListener();
        exitLog();
    }

    /**
     * @brief Method to start Vcpu Communication
     */
    public void startVcpuCommunication() {
        entryLog();
        if (mIsVcpuCommunicationStopped) {
            mIsVcpuCommunicationStopped = false;
            mIpcServiceCpuComManager = IpcServiceCpuComManager.getInstance();
            subscribeCmdListener();
            mLogUtility.debug(IpcServiceManagerConstants.IPC_MSG_PROCESS_APP_RESUME_CALLED);
            exitLog();
        }
    }

    /**
     * @brief Method to stop Vcpu Communication
     */
    protected void stopVcpuCommunication() {
        entryLog();
        mIsVcpuCommunicationStopped = true;
        mIsProcessing = false;
        resetToDefault();
        mLogUtility.debug(IpcServiceManagerConstants.RESET_CALLED_FROM_APP_STOP);
        exitLog();
    }

    /**
     * @brief Method to stop Vcpu notification
     */
    protected void unsubscribeVcpuListener() {
        entryLog();
        if (mIpcServiceCpuComManager != null) {
            mIpcServiceCpuComManager.unsubscribeList(getSubscribeCmdList(), mIpcCpuComListener);
            mIpcServiceCpuComManager = null;
            mLogUtility.debug(IpcServiceManagerConstants.IPC_CPU_COM_INSTANCE_NULL,
                    "unsubscribeVcpuListener() called");

        } else {
            mLogUtility.debug(IpcServiceManagerConstants.IPC_CPU_COM_INSTANCE_NULL,
                    "method : unsubscribeVcpuListener()");
        }
        exitLog();
    }

    /**
     * @brief Method to check whether next request should be audio or not.
     */
    protected boolean isNextRequestAudioType() {
        entryLog();
        boolean isNextReqAudio;
        if ((mCurrentProcessingItem != null && mCurrentProcessingItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO)
                || (mProcessingPriorityAudioItem != null)) {
            isNextReqAudio = true;
        } else {
            isNextReqAudio = false;
        }
        mLogUtility.debug(IpcServiceManagerConstants.NEXT_REQUEST_TYPE,
                "Is next item audio : " + isNextReqAudio);
        exitLog();
        return isNextReqAudio;
    }
}
