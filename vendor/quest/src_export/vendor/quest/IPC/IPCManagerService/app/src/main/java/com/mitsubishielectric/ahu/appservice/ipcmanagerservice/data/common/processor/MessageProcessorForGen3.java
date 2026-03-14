/**
 * @file      MessageProcessorForGen3.java
 * @brief     MessageProcessorForGen3 to check message type and process the message with the
 *            respective manager for Gen3 car models.
 * @see       RequestQueueManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.processor;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.BhBcm1StatusNotification;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.ClusterDisplayInfoNotificationResponse;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IPriorityDataUpdate;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.ITimerCallBack;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IgnitionStatusNotification;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IgnitionStatusRequest;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.MessageTimer;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.CpuComErrorListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IIpcCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.NavigationManagerForGen3Models;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicInfoMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio.TelematicAudioRequestManagerForGen3;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhonePopupSettingMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.TelematicPhoneRequestManagerForGen3;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 *@brief MessageProcessorForGen3 class to check and verify the message and send message
 *        to respective manager class.
 */
public final class MessageProcessorForGen3 extends MessageProcessor
        implements ITimerCallBack, IIpcCpuComServiceListener, IPriorityDataUpdate {

    /**
     * Instance of NavigationManager.
     */
    private NavigationManagerForGen3Models mNavigationManagerForGen3;

    /**
     * Instance of TelematicAudioRequestManagerForGen3.
     */
    private TelematicAudioRequestManagerForGen3  mTelematicAudioRequestManagerForGen3;

    /**
     * Instance of TelematicPhoneRequestManagerForGen3.
     */
    private TelematicPhoneRequestManagerForGen3 mTelematicPhoneRequestManagerForGen3;

    /**
     * Value of phone popup setting.
     */
    private int mPhonePopupSetting = IpcServiceManagerConstants.DEFAULT_INT_VALUE;

    /**
     * Variable to store last cyclic data type
     */
    private int mLastCyclicSentDataType = 0;


    /**
     * @brief Default constructor of the MessageProcessor class.
     */
    public MessageProcessorForGen3() {
        super();
        mNavigationManagerForGen3 = NavigationManagerForGen3Models.getInstance();
        mTelematicAudioRequestManagerForGen3 = TelematicAudioRequestManagerForGen3.getInstance();
        mTelematicPhoneRequestManagerForGen3 = TelematicPhoneRequestManagerForGen3.getInstance();
        mIpcCpuComListener.addListener(MessageProcessorForGen3.this);
        mPriorityDataHandler.setListener(MessageProcessorForGen3.this);
    }

    /**
     * @brief Method to subscribe cmd listener to VCPU.
     */
    @Override
    protected void subscribeCmdListener() {
        entryLog();
        if (mIpcServiceCpuComManager != null) {
            mIpcServiceCpuComManager.subscribeList(getSubscribeCmdList(), mIpcCpuComListener);
            mIpcServiceCpuComManager.subscribeError(new CpuComErrorListener());

            /*
             * @brief First time sending cmd to check ign state based on vehicle line.*/
            if (mUtil.isVehicleDjD2() || mUtil.isVehicleDt() || mUtil.isVehicleDs() || mUtil.isVehicleRu()) {
                mIpcServiceCpuComManager.sendCommand(new IgnitionStatusRequest());
            } else {
                TraceLog.log(Log.INFO, IpcServiceManagerConstants.TAG, "No command required to be sent");
            }

        } else {
            mLogUtility.debug(IpcServiceManagerConstants.IPC_CPU_COM_INSTANCE_NULL,
                    "method : onCpuComServiceBinderReceived()");
        }
        exitLog();
    }

    /**
     * @brief Method to get list of Cpu command for the subscription of vehicle related features
     * @return List of cpu command.
     */
    @Override
    protected List<CpuCommand> getSubscribeCmdList() {
        entryLog();
        List<CpuCommand> cmdList = new ArrayList<>();
        AbstractCommand cpucmd;

        switch (mUtil.getVehicleModelName()) {
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_DJD2:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_DT:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_DS:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_RU:
                cpucmd = new BhBcm1StatusNotification();
                cmdList.add(cpucmd);
                cpucmd = new ClusterDisplayInfoNotificationResponse();
                cmdList.add(cpucmd);
                cpucmd = new IgnitionStatusNotification();
                cmdList.add(cpucmd);
                break;
            default:
                break;
        }

        exitLog();
        return cmdList;
    }

    /**
     * @brief Method to check and process the next message.
     */
    @Override
    protected void processNext(boolean isReqesutrFromTbt) {
        entryLog();
        // below method is to handle if any previos Navigation data is pending to be sent to VCPU
        boolean workingStatus = getWorkingStatus();
        mLogUtility.debug(IpcServiceManagerConstants.IPC_MANAGER_WORKING_STATUS, workingStatus);
        handleNavigationMsgIfAvailable();

        mLogUtility.debug(IpcServiceManagerConstants.NEXT_MESSAGE_PROCESS_INITIATED);
        if (isNextReqAudioType() && workingStatus) {
            if (mPriorityDataHandler.isActive()) {
                sendPriorityRequest();
            } else {
                if (isCallOngoing() && isPhonePopupEnabled()) {
                    mRequestQueueManager.rearrangeRequestQueueForPhoneCAll();
                    IpcRequestData phoneIpcRequestData = mRequestQueueManager.dequeueLatestPhoneRequest();
                    if (phoneIpcRequestData == null) {
                        processMessage(mCurrentProcessingItem);
                    } else {
                        processMessage(phoneIpcRequestData);
                    }
                } else {
                    processMessage(mRequestQueueManager.dequeueLatestAudioRequest());
                }
            }
        } else if (isNextReqPhoneType() && workingStatus) {
            if (isPhonePopupEnabled()) {
                processMessage(mRequestQueueManager.dequeueLatestPhoneRequest());
            } else if (mProcessingAudioItem != null) {
                processMessage(mProcessingAudioItem);
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.NEXT_MESSAGE_PROCESS_NOT_INITIATED,
                        "Phone Request");
            }
        } else if ((mRequestQueueManager.checkRequestExist() && workingStatus) && !isNextReqPhoneType()) {
            processMessage(mRequestQueueManager.dequeueRequest());
        } else {
            if (!isCallOngoing()
                    && (!mRequestQueueManager.checkRequestExist() && !isNextRequestAudioType())) {
                mIsProcessing = false;
                resetToDefault();
                mLogUtility.debug(IpcServiceManagerConstants.NEXT_MESSAGE_PROCESS_NOT_INITIATED,
                        "RequestQue: " + mRequestQueueManager.checkRequestExist());
            } else if (!isCallOngoing() && !mRequestQueueManager.checkRequestExist()) {
                mIsProcessing = false;
                mLogUtility.debug(IpcServiceManagerConstants.NEXT_MESSAGE_PROCESS_NOT_INITIATED,
                        "Processing next request");
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.NEXT_MESSAGE_PROCESS_NOT_INITIATED,
                        "Call Ongoing");
            }

        }
        exitLog();
    }

    /**
     * @brief Method to get if next request type is audio.
     * @return status.
     */
    private boolean isNextReqAudioType() {
        entryLog();
        boolean isNextReqTypeAudio = false;
        IpcRequestData tempIpcRequestData = mRequestQueueManager.getRequestData(0);
        if (tempIpcRequestData != null) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "Type checkAudio: "
                    + tempIpcRequestData.getRequestType());
        }
        if ((tempIpcRequestData != null) && (tempIpcRequestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO)) {
            isNextReqTypeAudio = true;
        }
        exitLog();
        return isNextReqTypeAudio;
    }

    /**
     * @brief Method to get if next request type is phone.
     * @return status.
     */
    private boolean isNextReqPhoneType() {
        entryLog();
        boolean isNextReqTypePhone = false;
        IpcRequestData tempIpcRequestData = mRequestQueueManager.getRequestData(0);
        if (tempIpcRequestData != null) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "Type checkPhone: "
                    + tempIpcRequestData.getRequestType());
        }
        if (tempIpcRequestData != null && (tempIpcRequestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_TYPE2)) {
            isNextReqTypePhone = true;
        }
        exitLog();
        return isNextReqTypePhone;
    }

    /**
     * @brief Method to process and send Navigation request
     *        if any previos Navigation data is pending to be sent to VCPU.
     */
    @Override
    protected void handleNavigationMsgIfAvailable() {
        entryLog();
        if (mUtil.isVehicleDjD2() || mUtil.isVehicleDt() || mUtil.isVehicleDs() || mUtil.isVehicleRu()) {
            if (mIpcCpuComListener.getNavigationWorkingStatusForDjD2Dt()) {
                if (mNavigationManagerForGen3.getNavigationRequest() != null) {
                    mLogUtility.debug(IpcServiceManagerConstants.MESSAGE_PROCESSOR_HANDLE_NAVIGATION);
                    AbstractCommand requestCmd = mNavigationManagerForGen3.getNavigationRequest();
                    mNavigationManagerForGen3.setNavigationRequest(null);
                    initiateNavigationCpuMessage(requestCmd);
                } else if (mNavigationInfo.getNavigationMsg() != null && mNavigationInfo.isValid()) {
                    mLogUtility.debug(IpcServiceManagerConstants.MESSAGE_PROCESSOR_HANDLE_NAVIGATION);
                    initiateNavigationCpuMessage(mNavigationInfo.getNavigationMsg());
                } else {
                    mLogUtility.debug(IpcServiceManagerConstants
                            .MESSAGE_PROCESSOR_HANDLE_NAVIGATION_NO_PENDING_REQ);
                }
            }
        }
        exitLog();
    }

    /**
     * @brief Method to check type of the request and format the request.
     * @param requestData Message data to process.
     */
    @Override
    protected void processMessage(IpcRequestData requestData) {
        entryLog();
        if (requestData != null) {
            if (requestData.getRequestType()
                    != IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_POPUP_SETTING
                    && requestData.getRequestType() != IpcServiceManagerConstants.MessageDataType.NAVIGATION) {
                mCurrentProcessingItem = requestData;
            }
            mLogUtility.debug(IpcServiceManagerConstants.CURRENT_PROCESSING_MESSAGE_DATA,
                    "Message Process data : " + requestData);
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "Type : "
                    + requestData.getRequestType());
            if (requestData.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.NAVIGATION) {
                AbstractCommand navigationRequest = mNavigationManagerForGen3.prepareNavigationMessage(requestData);
                initiateNavigationCpuMessage(navigationRequest);
                handelCyclicData();
            } else if (requestData.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO) {
                processAndSendAudioRequest(requestData);
            } else if (requestData.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_TYPE2 && isPhonePopupEnabled()) {
                cancelTimer();
                processAndSendPhoneRequest(requestData);
            } else if (requestData.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_POPUP_SETTING) {
                processAndSendPhonePopupSettingRequest(requestData);
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "Type : "
                        + requestData.getRequestType());
                resetToDefault();
                processNext(false);
            }
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "Null value ");
            resetToDefault();
            processNext(false);
        }
        exitLog();
    }

    /**
     * @brief Method to process and send cyclic data.
     */
    private void handelCyclicData() {
        boolean workingStatus = getWorkingStatus();
        mLogUtility.debug(IpcServiceManagerConstants.IPC_NEXT_CYCLIC_DATA_HANDLING, " Last Cyclic type"
                + mLastCyclicSentDataType + " workingStatus" + workingStatus);
        if (!mRequestQueueManager.checkRequestExist() && workingStatus) {
            int timeValue;
            int timerConstant;

            timerConstant = IpcServiceManagerConstants.TimerCallbackStatus.TIMER_STATUS_FOR_D2DJDT;
            timeValue = 100;
            mLogUtility.debug(IpcServiceManagerConstants.TIMER_STATUS_GEN3_MODEL,
                    "Timer started : " + mIsProcessingTimerRunning + "TimerValue : " + timeValue
                            + "TimerConstant : " + timerConstant);
            mIsProcessingTimerRunning = true;

            MessageTimer.getInstance().start(timeValue, timerConstant, this);

        } else {
            processNext(false);
        }
    }


    /**
     * @brief Method to process and send Audio type request.
     * @param requestData Message data to process.
     */
    private void processAndSendAudioRequest(IpcRequestData requestData) {
        entryLog();
        if (requestData != null && !(isSeeking(requestData))) {
            if (requestData.getRequestType() == IpcServiceManagerConstants
                    .MessageDataType.TELEMATIC_PRIORITY_AUDIO) {
                mProcessingPriorityAudioItem = requestData;
            } else {
                mProcessingPriorityAudioItem = null;
                mProcessingAudioItem = requestData;
                mCurrentProcessingItem = requestData;
            }

            AbstractCommand infoCodeRequest = mTelematicAudioRequestManagerForGen3
                    .prepareInfoCodeRequest(requestData, mPhonePopupSetting);
            sendTelematicCpuMessage(infoCodeRequest);
            if (infoCodeRequest != null) {
                AbstractCommand requestCmd = mTelematicAudioRequestManagerForGen3
                        .prepareTelematicRequest(requestData);
                sendTelematicCpuMessage(requestCmd);
            }
            mLastCyclicSentDataType = IpcServiceManagerConstants.CyclicDataType.AUDIO;
        } else {
            resetToDefault();
            processNext(false);
        }
        exitLog();
    }

    /**
     * @brief Method to process and send Phone type request.
     * @param requestData Message data to process.
     */
    private void processAndSendPhoneRequest(IpcRequestData requestData) {
        entryLog();
        if (requestData != null) {
            mProcessingPhoneItem = requestData;
            AbstractCommand infoCodeRequest = mTelematicPhoneRequestManagerForGen3
                    .prepareInfoCodeRequest(requestData);
            sendTelematicCpuMessage(infoCodeRequest);
            if (infoCodeRequest != null) {
                AbstractCommand requestCmd = mTelematicPhoneRequestManagerForGen3
                        .prepareTelematicRequest(requestData);
                sendTelematicCpuMessage(requestCmd);
            }
            mLastCyclicSentDataType = IpcServiceManagerConstants.CyclicDataType.PHONE;
        } else {
            resetToDefault();
            processNext(false);
        }
        exitLog();
    }

    /**
     * @brief Method to process and send Phone type request.
     * @param requestData Message data to process.
     */
    private void processAndSendPhonePopupSettingRequest(IpcRequestData requestData) {
        entryLog();
        if (requestData != null) {
            AbstractCommand request;
            IpcRequestData phonePopupRequestData;
            PhonePopupSettingMessage mMsgRequest = (PhonePopupSettingMessage) requestData;
            mPhonePopupSetting = mMsgRequest.getPhonePopupSetting();
            if (mPriorityDataHandler.isActive()) {
                TelematicInfoMessage command = mPriorityDataHandler.getClusterPriorityRequest();
                if (command != null
                        && command.getInfoCode() == IpcManagerConstants.MediaInfoCode.MUTE) {
                    phonePopupRequestData = command;
                } else if (mProcessingAudioItem != null) {
                    phonePopupRequestData = mProcessingAudioItem;
                } else {
                    phonePopupRequestData = null;
                }
            } else if (mProcessingAudioItem != null) {
                phonePopupRequestData = mProcessingAudioItem;
            } else {
                phonePopupRequestData = null;
            }
            if (phonePopupRequestData != null) {
                request = mTelematicAudioRequestManagerForGen3
                        .prepareInfoCodeRequest(phonePopupRequestData, mPhonePopupSetting);
            } else {
                Byte audioHighPriority = IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.NONE;
                Byte audiMode = IpcServiceManagerConstants.MediaInfoCodeIdDjDtD2.SNA;
                request = mTelematicAudioRequestManagerForGen3
                        .preparePhonePopupSettingRequest(mPhonePopupSetting, audioHighPriority, audiMode);
                mLogUtility.debug(IpcServiceManagerConstants.PHONE_POP_UP_REQ_LATEST_AUDIO_INFO_NULL,
                        "AbstractCommand Request : " + request);
            }
            sendDirectCpuMessage(request);
            /* if (isPhonePopupEnabled()) {
                mRequestQueueManager.rearrangeRequestQueueForPhoneCAll();
            }*/
            handelCyclicData();
        } else {
            resetToDefault();
            processNext(false);
        }
        exitLog();
    }

    /**
     * @brief initiate message sending for Telematic message.
     * @param request Telematic request data.
     */
    private void sendTelematicCpuMessage(AbstractCommand request) {
        entryLog();
        mCurrentProcessingCmd = request;
        if (mIpcServiceCpuComManager != null) {
            if (request != null) {
                mLogUtility.debug(IpcServiceManagerConstants.SEND_TELEMATIC_CPU_MSG_REQ,
                        "AbstractCommand Request : " + request.toString());
                try {
                    mIpcServiceCpuComManager.sendCommand(request);
                    startTimerforVcpuResponse();
                } catch (NullPointerException e) {
                    mIsProcessing = false;
                    mLogUtility.debug(IpcServiceManagerConstants.IPC_CPU_COM_INSTANCE_NULL,
                            "method : sendTelematicCpuMessage(), NullPointerException handled..");
                }
            } else {
                resetToDefault();
                processNext(false);
            }
        } else {
            mIsProcessing = false;
            mLogUtility.debug(IpcServiceManagerConstants.IPC_CPU_COM_INSTANCE_NULL,
                    "method : sendTelematicCpuMessage()");
        }
        exitLog();
    }

    /**
     * @brief Method to start timer for VCPU
     */
    @Override
    protected void startTimerforVcpuResponse() {
        entryLog();
        if (!mIsTimerRunningForVcpu) {
            // constant to hold the timer value for V-Cpu
            int timeValue = IpcServiceManagerConstants.TIMER_FOR_VCPU_RESPONSE;

            // constant to hold the timer status for V-Cpu
            int timerConstant = IpcServiceManagerConstants.TIMER_STATUS_FOR_VCPU;

            MessageTimer.getInstance().start(timeValue, timerConstant, this);

            mIsTimerRunningForVcpu = true;
        }
        exitLog();
    }

    /**
     * @brief Send telematic request to VCPU and process next message after that.
     * @param request Telematic request data.
     */
    @Override
    protected void sendDirectCpuMessage(AbstractCommand request) {
        entryLog();
        if (mIpcServiceCpuComManager != null) {
            if (request != null) {
                mIpcServiceCpuComManager.sendCommand(request);
            }
        } else {
            mIsProcessing = false;
            mLogUtility.debug(IpcServiceManagerConstants.IPC_CPU_COM_INSTANCE_NULL,
                    "method : sendDirectCpuMessage()");
        }
        exitLog();
    }

    /**
     * @brief Method to setting the default value.
     */
    @Override
    protected void resetToDefault() {
        entryLog();
        mCurrentProcessingItem = null;
        mCurrentProcessingCmd = null;
        exitLog();
    }

    /**
     * @brief Method to send priority Request data.
     */
    @Override
    protected void sendPriorityRequest() {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.PRIORITY_DATA_ACTIVE);
        TelematicInfoMessage command = mPriorityDataHandler.getClusterPriorityRequest();
        if (mProcessingPriorityAudioItem != null
                && mRequestQueueManager.isNonPriorityReqAvailableInQueue()) {
            mIsProcessing = true;
            processMessage(mRequestQueueManager.dequeNonPriorityRequestFromQueue());
        } else if (mProcessingPriorityAudioItem != null && mCurrentProcessingItem != null
                && mCurrentProcessingItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_TYPE2 && isCallOngoing()) {
            mIsProcessing = true;
            processMessage(mCurrentProcessingItem);
        } else {
            processAndSendAudioRequest(command);
        }
        exitLog();
    }

    /**
     * @brief Method to provide current status of VCPU response.
     * @param status Current status of VCPU response.
     */
    @Override
    public void notifyStatus(int status) {
        entryLog();
        exitLog();
    }

    /**
     * @brief Method to provide working status.
     * @param workingStatus Current working status.
     */
    @Override
    public void notifyWorkingStatus(boolean workingStatus) {
        entryLog();
        mIsProcessing = false;
        if (workingStatus) {
            initiateMessageSending(false);
        }
        exitLog();
    }

    /**
     * @brief Method to notify data.
     * @param kind : kind
     * @param data : CpuCom data.
     */
    @Override
    public void notifyAllData(int kind, byte[] data) {
        entryLog();
        exitLog();
    }

    /**
     * @brief Method to notify display info.
     * @param data : CpuCom data.
     */
    @Override
    public void notifyDisplayInfo(byte[] data) {
        entryLog();
        exitLog();
    }

    /**
     * @brief This method is to start timer.
     */
    @Override
    public void startTimer() {
        entryLog();
        cancelTimerforVcpu();
        int timeValue;
        int timerConstant;
        timerConstant = IpcServiceManagerConstants.TimerCallbackStatus.TIMER_STATUS_FOR_D2DJDT;
        if (!mIsProcessingTimerRunning) {
            if (!mRequestQueueManager.checkRequestExist() || mCurrentProcessingItem != null) {
                if (mCurrentProcessingItem != null && mCurrentProcessingItem.getRequestType()
                        == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_TYPE2) {
                    timeValue = IpcServiceManagerConstants.TIMER_FOR_PHONE_D2DJDT;
                } else if ((mCurrentProcessingItem != null
                        && mCurrentProcessingItem.getRequestType()
                        == IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO)
                        || mProcessingPriorityAudioItem != null) {
                    timeValue = IpcServiceManagerConstants.TIMER_FOR_AUDIO_D2DJDT;
                } else {
                    timeValue = IpcServiceManagerConstants.TIMER_FOR_PHONE_D2DJDT;
                }
            } else if (mPriorityDataHandler.isActive()) {
                TelematicInfoMessage command = mPriorityDataHandler.getClusterPriorityRequest();
                if (command.getInfoCode() == IpcManagerConstants.MediaInfoCode.MUTE) {
                    timeValue = IpcServiceManagerConstants.TIMER_FOR_AUDIO_D2DJDT;
                } else {
                    timeValue = IpcServiceManagerConstants.DEFAULT_TIMER_VALUE;
                }
            } else if (isCallOngoing()) {
                timeValue = IpcServiceManagerConstants.TIMER_FOR_PHONE_D2DJDT;
            } else {
                timeValue = IpcServiceManagerConstants.DEFAULT_TIMER_VALUE;
            }
            mLogUtility.debug(IpcServiceManagerConstants.TIMER_STATUS_GEN3_MODEL,
                    "Timer started : " + mIsProcessingTimerRunning + "TimerValue : " + timeValue
                            + "TimerConstant : " + timerConstant);
            mIsProcessingTimerRunning = true;
            MessageTimer.getInstance().start(timeValue, timerConstant, this);
        }
        exitLog();
    }

    /**
     * @brief Method to provide working status.
     * @param workingStatus Current working status.
     */
    @Override
    public void notifyNavigationStatus(boolean workingStatus) {
        if (!workingStatus) {
            mNavigationInfo.setValid(true);
        }
    }

    /**
     * @brief This method is to notify blocked state.
     * @param command of type TelematicInfoMesssage
     * @param immediate of type boolean to process immediately.
     */
    @Override
    public void notifyBlockedState(TelematicInfoMessage command, boolean immediate) {
        entryLog();
        if (getWorkingStatus() && !mIsProcessing) {
            mIsProcessing = true;
            processAndSendAudioRequest(command);
        }
        exitLog();
    }

    /**
     * @brief This method is to notify unblocked state.
     * @param immediate of type boolean to process immediately.
     */
    @Override
    public void notifyUnBlockedState(boolean immediate) {
        entryLog();
        if (getWorkingStatus() && mIsProcessingTimerRunning) {
            mIsProcessing = true;
            if (mPriorityDataHandler.isActive()) {
                cancelTimer();
                sendPriorityRequest();
            } else if (mRequestQueueManager.isNextReqAvailableAudioOnly()) {
                startResendingQuedMessage(false);
            } else if (!mRequestQueueManager.checkRequestExist() && getWorkingStatus()) {
                cancelTimer();
                if (isCallOngoing()) {
                    processMessage(mCurrentProcessingItem);
                } else {
                    processAndSendAudioRequest(mProcessingAudioItem);
                }
            } else {
                cancelTimer();
                mIsProcessing = false;
                mLogUtility.debug(IpcServiceManagerConstants.UNBLOCKED_STATE_NOTIFIED_CONDITION_NOT_MET);
            }
        }
        exitLog();
    }

    /**
     * @brief Method to notify E/A call state.
     */
    @Override
    public void notifyEaCallState() {
        entryLog();
        exitLog();
    }

    /**
     * @brief Method to notify non E/A call state.
     */
    @Override
    public void notifyNonEaCallState() {
        entryLog();
        exitLog();
    }

    /**
     * @brief Method to provide current tick time.
     * @param millisLeft contains the current tick time of the MessageTimer.
     */
    @Override
    public void onTick(long millisLeft) {
    }

    /**
     * @brief Method get call back on MessageTimer finish.
     * @param status contains processed item status.
     */
    @Override
    public void onFinish(int status) {
        mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_TIMER_TIME_OUT);
        mIsProcessingTimerRunning = false;
        mIsTimerRunningForVcpu = false;
        boolean workingStatus = getWorkingStatus();
        handleNavigationMsgIfAvailable();
        mLogUtility.debug(IpcServiceManagerConstants.IPC_MANAGER_WORKING_STATUS, workingStatus);
        if (mPriorityDataHandler.isActive() && workingStatus) {
            sendPriorityRequest();
        } else if (status == IpcServiceManagerConstants.TimerCallbackStatus.TIMER_STATUS_FOR_D2DJDT
                && workingStatus) {
            handleNextRequestForD2DjDt();
        } else {
            if (!isCallOngoing()
                    && (!mRequestQueueManager.checkRequestExist() && !isNextRequestAudioType())) {
                resetToDefault();
            }
            processNext(false);
        }
    }

    /**
     * @brief Method to handle next request.
     */
    private void handleNextRequestForD2DjDt() {
        entryLog();
        if (isNextReqPhoneType() && !isPhonePopupEnabled() && mRequestQueueManager.checkPhonePopupPresInQueue()) {
            mRequestQueueManager.rearrangeRequestQueueForPhonePopup();
            processNext(false);
        } else if (mRequestQueueManager.checkPhoneDataPresInQueue() && isPhonePopupEnabled()) {
            mRequestQueueManager.rearrangeRequestQueueForPhoneCAll();
            IpcRequestData phoneIpcRequestData = mRequestQueueManager.dequeueLatestPhoneRequest();
            if (phoneIpcRequestData != null) {
                processMessage(phoneIpcRequestData);
            }
            /* } else if (hasCallEnded() && (!isNextReqAudioType())) {
            processMessage(mProcessingAudioItem);*/
        } else if (!mRequestQueueManager.checkRequestExist()) {
            if (isNextRequestAudioType()) {
                processMessage(mProcessingAudioItem);
            } else {
                if (isPhonePopupEnabled() && !hasCallEnded()) {
                    processMessage(mCurrentProcessingItem);
                } else {
                    processMessage(mProcessingAudioItem);
                }
            }
        } else {
            if (!isCallOngoing()
                    && (!mRequestQueueManager.checkRequestExist() && !isNextRequestAudioType())) {
                resetToDefault();
            }
            processNext(false);
        }
        exitLog();
    }

    /**
     * @brief Method to check Phone Popup setting enabled or not
     * @return Phone popup setting status.
     */
    @Override
    public boolean isPhonePopupEnabled() {
        mLogUtility.debug(IpcServiceManagerConstants.IPC_MANAGER_POPUP_SETTING_VALUE, mPhonePopupSetting);
        return mPhonePopupSetting == IpcServiceManagerConstants.PHONE_POPUP_SETTING_ENABLE_VALUE;
    }





}