/**
 * @file      DefaultMessageProcessor.java
 * @brief     DefaultMessageProcessor to check message type and process the message with the
 *            respective manager for Gen2 car models.
 * @see       RequestQueueManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.processor;

import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.NavigationTbt.VALUE_ONE;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.browsing.BrowsingInfoReqDataManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.browsing.BrowsingTelematicInfoMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.browsing.PhoneBrowsingDetailsMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.BhBcm1StatusNotification;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.BhBcm2RequestNotification;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.BhBcm2StatusNotification;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.ClusterDisplayInfoNotificationResponse;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IPriorityDataUpdate;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.ITimerCallBack;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IgnitionStatusNotification;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IgnitionStatusRequest;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.MessageTimer;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.CpuComErrorListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IIpcCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.ComfortEnableActNotification;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.ComfortEnableActRequest;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.NavigationManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.TurnByTurnInfoMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.TurnByTurnTextNotificationResponse;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicInfoMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicInfoMessageManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicRequestProvider;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio.MetaDataInfoManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio.MetaDataInfoMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneDisplayManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneInfoManagerForCherokee;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneInfoManagerForMx;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneInfoMessageForCherokeeAndMx;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone.PhoneStatusMessageManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest.IpcVehicleSetting2StatusNotification;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest.IpcVehicleSetting3StatusNotification;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest.IpcVehicleSetting4StatusNotification;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest.IpcVehicleSettingStatusNotification;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest.IpcVehicleSettingStatusNotificationDt25;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest.IpcVehicleSettingStatusNotificationWl;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.DisplayInformation;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstantsFor500Bev;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 *@brief DefaultMessageProcessor class to check and verify the message and send message
 *       to respective manager class.
 */
public final class DefaultMessageProcessor extends MessageProcessor
        implements IIpcCpuComServiceListener, IPriorityDataUpdate {

    /**
     * Instance of TelematicInfoMessageManager.
     */
    private TelematicInfoMessageManager mTelematicInfoMsgManager;

    /**
     * Manager class for the Browsing message.
     */
    private BrowsingInfoReqDataManager mBrowsingDataManager;

    /**
     * Phone Manager class instance.
     */
    private PhoneDisplayManager mPhoneDisplayManager;

    /**
     * Member variable to store instance of MetaDataInfoManager.
     */
    private MetaDataInfoManager mMetaDataInfoManager;

    /**
     * Instance of NavigationManager.
     */
    private NavigationManager mNavigationManager;

    /**
     * Current processing Turn by Turn item.
     */
    private IpcRequestData mCurrentProcessingTbtItem;

    /**
     * Current processing item.
     */
    private IpcRequestData mProcessingAudioItem;

    /**
     * Last sent processing item.
     */
    private IpcRequestData mLastProcessedItem;

    /**
     * Current processing Tbt Telematic item.
     */
    private AbstractCommand mCurrentProcessingTbtCmd;

    /**
     * Variable to store status if E/A call has been notified and no action has been taken.
     */
    private boolean mIsEaCallNotified;

    /**
     * variable to store the ack timer in Acknowledgment
     */
    private int mAckCounter = IpcServiceManagerConstants.MESSAGE_ACK_COUNT_DEFAULT;

    /**
     * variable to store the clear cmd counter value.
     */
    private int mClearCmdCounter = IpcServiceManagerConstants.MESSAGE_ACK_COUNT_DEFAULT;


    /**
     * @brief Member variable to store instance of Timer callback.
     */
    private ITimerCallBack mTimerCallBack = new ITimerCallBack() {

        /**
         * @brief Method to provide current tick time.
         * @param millisLeft contains the current tick time of the MessageTimer.
         */
        @Override
        public void onTick(long millisLeft) {
        }

        /**
         * @brief Method get call on MessageTimer finish.
         * @param status contains processed item status.
         */
        @Override
        public void onFinish(int status) {
            mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_TIMER_TIME_OUT);
            mIsProcessingTimerRunning = false;
            mIsTimerRunningForVcpu = false;

            if (status == IpcServiceManagerConstants.ReceiveStatus.RECEIVED
                    && Util.getInstance().getMetaDataProcessingStatus()) {
                Util.getInstance().notifyMetaDataProcessingStatus(false);
            }

            // below method is to handle if any previos Navigation data is pending to be sent to VCPU
            handleNavigationMsgIfAvailable();

            if ((mPriorityDataHandler.isActive()) && (status == IpcServiceManagerConstants
                    .TIMER_STATUS_FOR_MX || status == IpcServiceManagerConstants
                    .TIMER_STATUS_FOR_CHEROKEE || isVehicleRenegadeOrToroMca()
                    || mUtil.isVehicleBev() || isVehicleDucatoOrTipo()
                    || mUtil.isVehicle376() || mUtil.isVehicle363())
                    && mNavigationManager.getNavigationRequest() == null) {
                notifyStatusToPhoneService();
                sendPriorityRequest();
            } else if (mIsEaCallNotified && getWorkingStatus()
                    && (!mRequestQueueManager.checkRequestExist())) {
                prepareProcessingEaCallRequest();
            } else if (mCurrentProcessingItem != null && mCurrentProcessingItem.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA) {
                sendNextMetaData(status);
            } else if (status == IpcServiceManagerConstants.ReceiveStatus.RECEIVED) {
                notifyStatusToPhoneService();
                checkPendingMsgPart();
            } else if (status == IpcServiceManagerConstants.ReceiveStatus.NOT_RECEIVED
                    || (status == IpcServiceManagerConstants.TIMER_STATUS_FOR_VCPU
                    && !(mUtil.isVehicleMx()))) {
                checkAndRetry();
            } else if (status == IpcServiceManagerConstants.TIMER_STATUS_FOR_CHEROKEE) {
                handleNextRequestForWl();
            } else if ((status == IpcServiceManagerConstants.TIMER_STATUS_FOR_MX
                    || status == IpcServiceManagerConstants.TIMER_STATUS_FOR_VCPU)) {
                handleNextRequestForMx();
            } else if (status == IpcServiceManagerConstants.EXECUTE_PRIORITY_REQ
                    && !(mRequestQueueManager.checkRequestExist())) {
                if (mPriorityDataHandler.isActive()) {
                    sendPriorityRequest();
                } else {
                    processAndSendAudioMsg(mProcessingAudioItem,
                            mUtil.getVehicleModelName() == IpcServiceManagerConstants
                                    .VehicleModel.CHEROKEE);
                }
            } else {
                if (!isCallOngoing()) {
                    resetToDefault();
                }
                processNext(false);
            }
        }

        /**
         * @brief : Check for next request to be processed.
         */
        private void handleNextRequestForWl() {
            entryLog();
            if (!mRequestQueueManager.checkRequestExist()) {
                if (isNextProceesingItemAudio()) {
                    processMessage(mProcessingAudioItem);
                } else if (mCurrentProcessingItem != null
                        && mCurrentProcessingItem.getRequestType() == IpcServiceManagerConstants
                        .MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE) {
                    processPhoneMsgForCherokee(mCurrentProcessingItem);
                    startTimer();
                } else {
                    reSendMessage();
                    startTimer();
                }
            } else if (hasCallEnded() && !isNextReqAudioType()) {
                processMessage(mProcessingAudioItem);
            } else {
                if (!isCallOngoing()) {
                    resetToDefault();
                }
                processNext(false);
            }
            exitLog();
        }

        /**
         * @brief : Check for next request to be processed.
         */
        private void handleNextRequestForMx() {
            entryLog();
            if (!mRequestQueueManager.checkRequestExist()) {
                if (isNextProceesingItemAudio()) {
                    processMessage(mProcessingAudioItem);
                } else if (mCurrentProcessingItem != null
                        && mCurrentProcessingItem.getRequestType() == IpcServiceManagerConstants
                        .MessageDataType.TELEMATIC_PHONE_FOR_MX && !hasCallEnded()) {
                    processPhoneMsgForMx(mCurrentProcessingItem);
                } else if (hasCallEnded() && mProcessingAudioItem != null) {
                    processMessage(mProcessingAudioItem);
                } else {
                    reSendMessage();
                }
            } else if (hasCallEnded() && !isNextReqAudioType()) {
                processMessage(mProcessingAudioItem);
            } else if (!isNextReqAudioType() && mProcessingAudioItem != null && !isNextReqPhoneTypeForMx()) {
                processMessage(mProcessingAudioItem);
            } else {
                if (!isCallOngoing()) {
                    resetToDefault();
                }
                processNext(false);
            }
            exitLog();
        }

        /**
         * @brief : Check for pending working status.
         */
        private void checkPendingMsgPart() {
            mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG,
                    "Navigation working status is : " + mIpcCpuComListener.getNavigationWorkingStatusForCherokee());

            if (mNavigationManager.getNavigationRequest() != null) {
                mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG,
                        "Navigation data is : " + mNavigationManager.getNavigationRequest());
            }

            if (mCurrentProcessingTbtItem != null) {
                mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG,
                        "mCurrentProcessingTbtItem data is : " + mCurrentProcessingTbtItem.getRequestType());
            }

            if (mCurrentProcessingTbtItem != null && mCurrentProcessingTbtItem.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN
                    && mNavigationManager.getNavigationRequest() != null) {

                AbstractCommand requestCmd = mNavigationManager.getNavigationRequest();
                sendTelematicCpuMessage(requestCmd, false);
                mNavigationManager.setNavigationRequest(null);
                mCurrentProcessingTbtItem = null;

                resetTbtToDefault();
                processNext(true);

            }

            if (mCurrentProcessingItem != null && mCurrentProcessingItem.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_BROWSER) {
                sendTelematicCpuMessage(mBrowsingDataManager.getNextDataPart(), true);
            } else {
                resetToDefault();
                processNext(false);
            }
        }

        /**
         * @brief Method to check AckCounter and retry the message sending.
         *        Method send clear cmd if counter is more then three.
         */
        private void checkAndRetry() {
            entryLog();
            if (mAckCounter == IpcServiceManagerConstants.MESSAGE_ACK_COUNT_DEFAULT
                    && mCurrentProcessingTbtItem == null && mCurrentProcessingItem != null
                    && mCurrentProcessingItem.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO && isNextReqAudioType()) {
                resetToDefault();
                processNext(false);
            } else if (mAckCounter < IpcServiceManagerConstants.MESSAGE_ACK_COUNT_MAX
                    && mClearCmdCounter < IpcServiceManagerConstants.MESSAGE_ACK_COUNT_MAX) {
                mAckCounter++;
                reSendMessage();
                mLogUtility.debug(IpcServiceManagerConstants.CPU_CUM_TELEMATIC_ACK_COUNTER_DATA, mAckCounter);
            } else if (isClearCmdApplicable()) {
                mClearCmdCounter++;
                sendClearCmd();
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.RE_TRY_COUNTER_LAPSE_STATUS);
                notifyStatusToPhoneService();

                mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG,
                        "Navigation working status is : " + mIpcCpuComListener.getNavigationWorkingStatusForCherokee());

                if (mNavigationManager.getNavigationRequest() != null) {
                    mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG,
                            "Navigation data is : " + mNavigationManager.getNavigationRequest());
                }

                if (mCurrentProcessingTbtItem != null) {
                    mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG,
                            "mCurrentProcessingTbtItem data is : " + mCurrentProcessingTbtItem.getRequestType());
                }

                if (mCurrentProcessingTbtItem != null && mCurrentProcessingTbtItem.getRequestType()
                        == IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN
                        && mNavigationManager.getNavigationRequest() != null) {
                    AbstractCommand requestCmd = mNavigationManager.getNavigationRequest();
                    sendTelematicCpuMessage(requestCmd, false);
                    mNavigationManager.setNavigationRequest(null);
                    mCurrentProcessingTbtItem = null;
                } else {
                    mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_DATA_DISCARDED,
                            "NavigationRequest is null");
                }

                resetToDefault();
                processNext(false);
            }
            exitLog();
        }

        /**
         * @brief Method to check whether next request should be clear cmd or not.
         */
        private boolean isClearCmdApplicable() {
            entryLog();
            boolean isClearCmd;
            if ((mClearCmdCounter < IpcServiceManagerConstants.MESSAGE_ACK_COUNT_MAX)
                    && ((mCurrentProcessingItem != null) && (mCurrentProcessingItem.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_BROWSER
                    || mCurrentProcessingItem.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_DETAILS_BROWSER))) {
                isClearCmd = true;
            } else {
                isClearCmd = false;
            }
            exitLog();
            return isClearCmd;
        }

        /**
         * @brief Method to check whether next request should be audio or not.
         */
        private boolean isNextProceesingItemAudio() {
            entryLog();
            boolean isNextItemAudio;
            if (hasCallEnded()) {
                isNextItemAudio = true;
            } else {
                isNextItemAudio = mCurrentProcessingItem != null && mCurrentProcessingItem.getRequestType()
                        == IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO;
            }
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_PROCESSING_ITEM_TYPE_CHEROKEE,
                    "Is next item audio : " + isNextItemAudio);
            exitLog();
            return isNextItemAudio;
        }


        /**
         * @brief Method to process the same message again.
         */
        private void reSendMessage() {

            if (mCurrentProcessingCmd != null) {
                mLogUtility.debug(IpcServiceManagerConstants.RESENDING_DATA,
                        "Message resend Telematic : " + mCurrentProcessingCmd.getData().length);
                sendTelematicCpuMessage(mCurrentProcessingCmd, true);
            } else if (mCurrentProcessingTbtCmd != null) {
                mLogUtility.debug(IpcServiceManagerConstants.RESENDING_DATA,
                        "Message resend Telematic : " + mCurrentProcessingTbtCmd.getData().length);
                sendTelematicCpuMessage(mCurrentProcessingTbtCmd, true);
            } else {
                cancelTimer();
                resetToDefault();
                processNext(false);
            }
        }

        /**
         * @brief Method to send next Meta data request.
         * @param status contains processed item status.
         */
        private void sendNextMetaData(int status) {
            entryLog();
            mLogUtility.debug(IpcServiceManagerConstants.SEND_NEXT_META_DATA);

            Util.getInstance().notifyMetaDataProcessingStatus(false);
            if (status == IpcServiceManagerConstants.ReceiveStatus.RECEIVED) {

                if (mMetaDataInfoManager.getProcessingMetaData() != null) {
                    AbstractCommand requestCmd = mMetaDataInfoManager.getProcessingMetaData();
                    mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_TELEMATIC_MESSAGE_DATA,
                            "MetaData Start processing new additional meta data: " + requestCmd);
                    sendTelematicCpuMessage(requestCmd, true);
                    mMetaDataInfoManager.setProcessingMetaData(null);
                } else {
                    AbstractCommand requestCmd = mMetaDataInfoManager.getMetaDataRequest();
                    sendTelematicCpuMessage(requestCmd, true);

                    if (requestCmd != null) {
                        requestCmd = mMetaDataInfoManager.getMetaDataRequest();
                        sendTelematicCpuMessage(requestCmd, true);
                    }
                }
            } else {
                AbstractCommand requestCmd = mMetaDataInfoManager.prepareSourceChangeMetaDataRequest();
                sendTelematicCpuMessage(requestCmd, true);
                mMetaDataInfoManager.resetRequestList();
                resetToDefault();
                processNext(false);
            }
            exitLog();
        }

        /**
         * @brief Method to send clear cmd.
         */
        private void sendClearCmd() {
            entryLog();
            if (mCurrentProcessingItem != null) {
                AbstractCommand request
                        = getTelematicClearCmd(mCurrentProcessingItem.getRequestType());

                if (request != null && mIpcServiceCpuComManager != null) {
                    mCurrentProcessingCmd = request;
                    mIpcServiceCpuComManager.sendCommand(request);
                    startTimerforVcpuResponse();

                } else {
                    mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_ITEM_IS_NULL);
                    resetToDefault();
                    processNext(false);
                }
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_ITEM_IS_NULL);
                resetToDefault();
                processNext(false);
            }
            exitLog();
        }

        /**
         * @brief Method to send clear audio cmd.
         */
        private AbstractCommand getTelematicClearCmd(int type) {
            entryLog();
            AbstractCommand request;
            if (type == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_BROWSER) {
                request = mBrowsingDataManager.getClearCommand(type);
            } else {
                request = mTelematicInfoMsgManager.getClearCommand(type);
            }
            exitLog();
            return request;
        }

    };

    /**
     * @brief Default constructor of the MessageProcessor class.
     */
    public DefaultMessageProcessor() {
        super();
        mTelematicInfoMsgManager = TelematicInfoMessageManager.getInstance();
        mBrowsingDataManager = BrowsingInfoReqDataManager.getInstance();
        mPhoneDisplayManager = PhoneDisplayManager.getInstance();
        mMetaDataInfoManager = MetaDataInfoManager.getInstance();
        mNavigationManager = NavigationManager.getInstance();
        mPriorityDataHandler.setListener(DefaultMessageProcessor.this);
        mIpcCpuComListener.addListener(DefaultMessageProcessor.this);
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
            if (mUtil.isVehicleCherokee() || mUtil.isVehicleDt25()) {
                mIpcServiceCpuComManager.sendCommand(new IgnitionStatusRequest());
                mIpcServiceCpuComManager.sendCommand(new ComfortEnableActRequest());
            } else if (mUtil.isVehicleMx() || mUtil.isVehicleDuv()) {
                mIpcServiceCpuComManager.sendCommand(new BhBcm2RequestNotification());
            } else {
                TraceLog.log("No command required to be sent");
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

        cpucmd = TelematicRequestProvider.Builder
                .getTelematicBuilder()
                .setSubCmd(VCpuCommands.SUBCMD_CMD_TELEMATICS_MESSAGE_RES)
                .build();
        cmdList.add(cpucmd);

        cpucmd = TelematicRequestProvider.Builder
                .getPhoneDetailsBuilder()
                .setSubCmd(VCpuCommands.SUBCMD_CMD_PHONE_DETAILS_MESSAGE_NOTIFICATION)
                .build();
        cmdList.add(cpucmd);
        cpucmd = new BhBcm1StatusNotification();
        cmdList.add(cpucmd);

        switch (mUtil.getVehicleModelName()) {
            case IpcServiceManagerConstants.VehicleModel.BEV:
            case IpcServiceManagerConstants.VehicleModel.DUCATO:
            case IpcServiceManagerConstants.VehicleModel.TIPO:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_363:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_376:
            case IpcServiceManagerConstants.VehicleModel.RENEGADE_MCA:
                cpucmd = new IpcVehicleSettingStatusNotification();
                cmdList.add(cpucmd);
                cpucmd = new IpcVehicleSetting2StatusNotification();
                cmdList.add(cpucmd);
                break;

            case IpcServiceManagerConstants.VehicleModel.TORO_MCA:
            case IpcServiceManagerConstants.VehicleModel.RENEGADE:
                cpucmd = new IpcVehicleSettingStatusNotification();
                cmdList.add(cpucmd);
                break;

            case IpcServiceManagerConstants.VehicleModel.CHEROKEE:
                cpucmd = new IgnitionStatusNotification();
                cmdList.add(cpucmd);
                cpucmd = new ComfortEnableActNotification();
                cmdList.add(cpucmd);
                cpucmd = new IpcVehicleSettingStatusNotificationWl();
                cmdList.add(cpucmd);
                break;
            case IpcServiceManagerConstants.VehicleModel.MX:
            case IpcServiceManagerConstants.VehicleModel.DUV598:
                cpucmd = new IpcVehicleSettingStatusNotification();
                cmdList.add(cpucmd);
                cpucmd = new IpcVehicleSetting2StatusNotification();
                cmdList.add(cpucmd);
                cpucmd = new IpcVehicleSetting3StatusNotification();
                cmdList.add(cpucmd);
                cpucmd = new IpcVehicleSetting4StatusNotification();
                cmdList.add(cpucmd);
                cpucmd = new BhBcm2StatusNotification();
                cmdList.add(cpucmd);
                cpucmd = new ClusterDisplayInfoNotificationResponse();
                cmdList.add(cpucmd);
                cpucmd = new TurnByTurnTextNotificationResponse();
                cmdList.add(cpucmd);
                break;
            case IpcServiceManagerConstants.VehicleModel.PROMASTER:
                cpucmd = new IpcVehicleSettingStatusNotification();
                cmdList.add(cpucmd);
                cpucmd = new IpcVehicleSetting2StatusNotification();
                cmdList.add(cpucmd);
                cpucmd = new IpcVehicleSetting3StatusNotification();
                cmdList.add(cpucmd);
                cpucmd = new BhBcm1StatusNotification();
                cmdList.add(cpucmd);
                break;
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25:
                cpucmd = new IgnitionStatusNotification();
                cmdList.add(cpucmd);
                cpucmd = new ComfortEnableActNotification();
                cmdList.add(cpucmd);
                cpucmd = new IpcVehicleSettingStatusNotificationWl();
                cmdList.add(cpucmd);
                cpucmd = new IpcVehicleSettingStatusNotificationDt25();
                cmdList.add(cpucmd);
                break;
            default:
                break;
        }

        exitLog();
        return cmdList;
    }

    /**
     * @return status.
     * @brief Method provide working status.
     */
    boolean getSystemState() {
        return mIpcCpuComListener.getSystemState();
    }

    /**
     * @brief Method to check and process the next message.
     * @param isReqesutrFromTbt boolean value to know request from Tbt
     */
    @Override
    protected void processNext(boolean isReqesutrFromTbt) {
        entryLog();
        // below method is to handle if any previos Navigation data is pending to be sent to VCPU
        handleNavigationMsgIfAvailable();

        if (mRequestQueueManager.checkRequestExist() && isNextReqPhoneTypeForCherokee()
                && mIpcCpuComListener.getWorkingStatusOfPhoneForCherokee()) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_MESSAGE_PROCESS_INITIATED);
            processMessage(mRequestQueueManager.dequeueRequest());
        } else if (mRequestQueueManager.checkRequestExist()
                && mRequestQueueManager.isNavItemAvailable()
                && mIpcCpuComListener.getNavigationWorkingStatusForCherokee()) {
            processNextMsg();
        } else if (mRequestQueueManager.checkRequestExist() && !isNextReqPhoneTypeForCherokee()
                && getWorkingStatus()) {
            processNextMsg();
        } else if (isReqesutrFromTbt) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_MESSAGE_PROCESS_NOT_INITIATED,
                    "resetTbtToDefault: " + mRequestQueueManager.checkRequestExist());

            mIsProcessing = false;
            resetTbtToDefault();

        } else {
            if (!isCallOngoing()) {
                mIsProcessing = false;
                resetToDefault();
                mLogUtility.debug(IpcServiceManagerConstants.NEXT_MESSAGE_PROCESS_NOT_INITIATED,
                        "RequestQue: " + mRequestQueueManager.checkRequestExist());
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.NEXT_MESSAGE_PROCESS_NOT_INITIATED,
                        "Call Ongoing");
            }
        }
        exitLog();
    }

    /**
     * @brief Method to process and send Navigation request.
     */
    @Override
    protected void handleNavigationMsgIfAvailable() {
        entryLog();
        if ((mUtil.isVehicleCherokee() || mUtil.isVehicleDt25())
                && mIpcCpuComListener.getNavigationWorkingStatusForCherokee()
                && mNavigationManager.getNavigationRequest() != null) {
            AbstractCommand requestCmd = mNavigationManager.getNavigationRequest();
            mNavigationManager.setNavigationRequest(null);
            initiateNavigationCpuMessage(requestCmd);
        } else if ((mNavigationInfo.getNavigationMsg() != null && mNavigationInfo.isValid())
                && (getWorkingStatus())) {
            initiateNavigationCpuMessage(mNavigationInfo.getNavigationMsg());
        } else {
            TraceLog.log("Navigation req not available");
        }
        exitLog();
    }

    /**
     * @brief Method to check and process the next message.
     */
    private void processNextMsg() {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.NEXT_MESSAGE_PROCESS_INITIATED);
        if (mRequestQueueManager.isNavItemAvailable()) {
            if (isNextReqNavigationType()) {
                processMessage(mRequestQueueManager.dequeueLatestNavigationRequest());
            } else if (isNextReqLaneGuidanceType()) {
                processMessage(mRequestQueueManager.dequeueLatestLaneGuidance());
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.NEXT_MESSAGE_PROCESS_NOT_INITIATED,
                        "No navigation item available");
            }
        } else if (isNextReqAudioType()) {
            if (mPriorityDataHandler.isActive()) {
                sendPriorityRequest();
            } else {
                if (!isCallOngoing()) {
                    processMessage(mRequestQueueManager.dequeueLatestAudioRequest());
                } else {
                    mRequestQueueManager.rearrangeRequestQueueForPhoneCAll();
                    processMessage(mCurrentProcessingItem);
                }
            }
        } else if (isNextReqPhoneType()) {
            processMessage(mRequestQueueManager.dequeueLatestPhoneRequest());
        } else if ((mUtil.isVehicleMx() || mUtil.isVehicleDuv()) && isNextReqPhoneTypeForMx()) {
            processMessage(mRequestQueueManager.dequeueLatestPhoneRequestForMx());
        } else if (isNextReqNavigationType()) {
            processMessage(mRequestQueueManager.dequeueLatestNavigationRequest());
        } else if (isNextReqLaneGuidanceType()) {
            processMessage(mRequestQueueManager.dequeueLatestLaneGuidance());
        } else {
            processMessage(mRequestQueueManager.dequeueRequest());
        }
        exitLog();
    }

    /**
     * @brief Method to get if next request type is audio.
     * @return status.
     */
    private boolean isNextReqPhoneTypeForMx() {
        entryLog();
        boolean isNextReqTypePhone = false;
        IpcRequestData tempIpcRequestData = mRequestQueueManager.getRequestData(0);
        if (tempIpcRequestData != null) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "Type checkPhone: "
                    + tempIpcRequestData.getRequestType());
        }
        if (tempIpcRequestData != null && tempIpcRequestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX) {
            isNextReqTypePhone = true;
        }
        exitLog();
        return isNextReqTypePhone;
    }

    /**
     * @brief Method to check type of the request and format the request.
     * @param requestData Message data to process.
     */
    @Override
    protected void processMessage(IpcRequestData requestData) {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.CURRENT_PROCESSING_MESSAGE_DATA,
                "Message Process data : " + requestData);
        mIsEaCallNotified = false;
        if (requestData != null) {

            if (requestData.getRequestType()
                    != IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN
                    && requestData.getRequestType()
                    != IpcServiceManagerConstants.MessageDataType.TELEMATIC_LANE_GUIDANCE
                    && requestData.getRequestType()
                    != IpcServiceManagerConstants.MessageDataType.NAVIGATION) {

                cancelTimer();
            }

            if (requestData.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN
                    || requestData.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_LANE_GUIDANCE
                    || requestData.getRequestType() == IpcServiceManagerConstants.MessageDataType.NAVIGATION) {

                mCurrentProcessingTbtItem = requestData;
            } else {
                mCurrentProcessingTbtItem = null;
                mCurrentProcessingItem = requestData;
            }


            if (requestData.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.NAVIGATION) {

                AbstractCommand navigationRequest =
                        mNavigationManager.prepareNavigationMessage(requestData);
                initiateNavigationCpuMessage(navigationRequest);
                processNext(true);
            } else if (requestData.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN) {

                if (Util.getInstance().isVehicleDuv() || Util.getInstance().isVehicleMx()) {

                    mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_NAVIGATION_TURN_BY_TURN_DUV);

                    if (getSystemState()) {
                        mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                                "SystemState is FullOperation");

                        TurnByTurnInfoMessage mTurnByTurnInfoMessage = (TurnByTurnInfoMessage) requestData;

                        AbstractCommand requestCmd
                                = mNavigationManager.prepareNavigationInformationNotification(requestData, false);
                        if (requestCmd != null) {
                            sendTelematicCpuMessage(requestCmd, false);
                        } else {
                            mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                                    "NavigationInformationNotification is null");
                        }

                        if (mTurnByTurnInfoMessage.getTurnComplete() == VALUE_ONE) {
                            requestCmd
                                    = mNavigationManager.prepareNavigationInformationNotification(requestData, true);
                            if (requestCmd != null) {
                                sendTelematicCpuMessage(requestCmd, false);
                            } else {
                                mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                                        "NavigationInformationNotification TurnComplete is null");
                            }
                        }

                        requestCmd = mNavigationManager.prepareTelematicsInformationRequest(requestData);

                        if (requestCmd != null) {
                            mNavigationManager.setTurnByTurnObject(requestCmd);

                            if (!Util.getInstance().getTurnByTurnProcessingStatus()) {
                                Util.getInstance().notifyTurnByTurnProcessingStatus(true);
                                sendTelematicCpuMessage(requestCmd, false);
                                mNavigationManager.setTurnByTurnObject(null);
                                mNavigationManager.setNavigationRequest(null);
                            }
                        } else {
                            mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                                    "TelematicsInformationRequest is null");

                        }
                    } else {
                        mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                                "Tbt request discarded, SystemState is other than FullOperation");
                    }

                    if (!getTimerStatusForWlOrMx()) {
                        resetTbtToDefault();
                        processNext(true);
                    }

                } else {

                    mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_NAVIGATION_TURN_BY_TURN);

                    AbstractCommand requestCmd
                            = mNavigationManager.prepareNavigationMessageForTurnByTurn(requestData, getSystemState());
                    if (requestCmd != null) {
                        sendTelematicCpuMessage(requestCmd, true);
                    } else {
                        mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                                "NavigationMessageForTurnByTurn is null");

                        resetTbtToDefault();
                        processNext(true);
                    }

                }
            } else if (requestData.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_LANE_GUIDANCE) {

                if (Util.getInstance().isVehicleDuv() || Util.getInstance().isVehicleMx()) {
                    mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_LANE_GUIDANCE);
                    AbstractCommand requestCmd;
                    requestCmd = mNavigationManager.prepareTelematicsInformationRequestForLaneGuidance(requestData);

                    if (requestCmd != null) {
                        mNavigationManager.setLaneGuidanceRequest(requestCmd);

                        if (!Util.getInstance().getTurnByTurnProcessingStatus()) {
                            sendTelematicCpuMessage(requestCmd, false);
                            mNavigationManager.setLaneGuidanceRequest(null);
                            mNavigationManager.setNavigationRequest(null);
                        }
                    } else {
                        mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                                "LaneGuidance is null");
                    }

                    if (!getTimerStatusForWlOrMx()) {
                        resetTbtToDefault();
                        processNext(true);
                    }

                } else {
                    resetTbtToDefault();
                    processNext(true);
                }
            } else if (requestData.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_BROWSER) {

                AbstractCommand requestCmd
                        = mBrowsingDataManager.preparePhoneBrowsingData(requestData);

                mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_TELEMATIC_MESSAGE_DATA,
                        "Message Telematic PhoneBrowsing : " + requestCmd);
                sendTelematicCpuMessage(requestCmd, true);

            } else if (requestData.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_DETAILS) {
                processMsgForPhoneDetails(requestData);

            } else if (requestData.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_DETAILS_BROWSER) {
                processMsgForPhoneDetailsBrowsing(requestData);
            } else {
                processMessageNext(requestData);
            }
        } else {
            resetToDefault();
            processNext(false);
        }
        exitLog();
    }

    /**
     * @brief Method to check type of the request and format the request.
     * @param requestData Message data to process.
     */
    private void processMessageNext(IpcRequestData requestData) {
        entryLog();
        if ((mUtil.isVehicleCherokee() || mUtil.isVehicleDt25()) && requestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO) {
            mLastProcessedItem = requestData;
            processAndSendAudioMsg(requestData, true);
        } else if ((mUtil.isVehicleCherokee() || mUtil.isVehicleDt25()) && requestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE) {
            mLastProcessedItem = requestData;
            processPhoneMsgForCherokee(requestData);
        } else if ((mUtil.isVehicleMx() || mUtil.isVehicleDuv()) && (requestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO
                || requestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO)) {
            mLastProcessedItem = requestData;
            processAndSendAudioMsg(requestData, false);
        } else if ((mUtil.isVehicleMx() || mUtil.isVehicleDuv())  && requestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX) {
            mLastProcessedItem = requestData;
            processPhoneMsgForMx(requestData);
        } else if (requestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA) {
            processMetaDataMsg(requestData);
            mMetaDataInfoManager.setLastRecMetadata((MetaDataInfoMessage) requestData);
        } else if (requestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_CURR_TIME_META_DATA) {
            AbstractCommand request = null;
            if ((mMetaDataInfoManager.isSupportedDisplayTypeForTipo())
                    || (!isVehicleTipo())) {
                mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_TELEMATIC_META_DATA_TA,
                        "Telematic Current Time Meta Data is processing");
                int trafficAnnouncement = mMetaDataInfoManager.getLastRecTrafficAnnouncement();
                updateLastSentAudioMetaData(requestData);
                request = mMetaDataInfoManager
                        .getAbstractCommandForRadioOrDlsText((MetaDataInfoMessage) requestData,
                                IpcManagerConstantsFor500Bev.Dls.NO_INFO,
                                IpcManagerConstantsFor500Bev.RadioText.NO_INFO, trafficAnnouncement);
                mMetaDataInfoManager.setLastRecMetadata((MetaDataInfoMessage) requestData);
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_TELEMATIC_META_DATA_TA,
                        "Telematic Current Time Meta Data NO_INFO not send");
            }

            sendDirectCpuMessage(request);
        } else if (requestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_TRAFFIC_ANNOUNCEMENT_META_DATA) {
            AbstractCommand request = null;
            if ((mMetaDataInfoManager.isSupportedDisplayTypeForTipo())
                    || isVehicleDucato() || mUtil.isVehiclePromaster()) {
                mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_TELEMATIC_META_DATA_TA,
                        "Telematic Traffic Announcement is processing");

                MetaDataInfoMessage metaDataInfoMessage = (MetaDataInfoMessage) requestData;
                int trafficAnnouncement = metaDataInfoMessage.getTrafficAnnouncement();

                mMetaDataInfoManager.setLastRecTrafficAnnouncement(trafficAnnouncement);

                request = mMetaDataInfoManager
                        .getAbstractCommandForRadioOrDlsText(mMetaDataInfoManager.getLastRecMetadata(),
                                IpcManagerConstantsFor500Bev.Dls.NO_INFO,
                                IpcManagerConstantsFor500Bev.RadioText.NO_INFO, trafficAnnouncement);
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_TELEMATIC_META_DATA_TA,
                        "Telematic Traffic Announcement Meta Data NO_INFO not send");

            }
            sendDirectCpuMessage(request);

        } else {
            processAndSendTelematicData(requestData);
        }
        exitLog();
    }

    /**
     * @brief Method to update metadata.
     * @param requestData Message data to process.
     */
    private void updateLastSentAudioMetaData(IpcRequestData requestData) {
        entryLog();
        if (mProcessingAudioItem != null && mProcessingAudioItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA) {
            MetaDataInfoMessage currentTimeMetaData = (MetaDataInfoMessage) requestData;
            MetaDataInfoMessage lastUpdatedMetaData = (MetaDataInfoMessage) mProcessingAudioItem;
            lastUpdatedMetaData.updateCurrentTimeMetaData(currentTimeMetaData);
            mProcessingAudioItem = lastUpdatedMetaData;
        }
        exitLog();
    }

    /**
     * @brief Method to format telematic request.
     * @param requestData Message data to process.
     */
    private void processAndSendTelematicData(IpcRequestData requestData) {
        entryLog();
        if (requestData != null && requestData.getRequestType() == IpcServiceManagerConstants
                .MessageDataType.TELEMATIC_AUDIO) {
            mProcessingAudioItem = requestData;
        }
        AbstractCommand requestCmd = mTelematicInfoMsgManager.prepareTelematicMsg(requestData);
        mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_TELEMATIC_MESSAGE_DATA,
                "Message Telematic : " + requestCmd);
        sendTelematicCpuMessage(requestCmd, true);
        exitLog();
    }

    /**
     * @brief Method to check type of the request and format the request.
     * @param requestData Message data to process.
     */
    private void processMsgForPhoneDetails(IpcRequestData requestData) {
        entryLog();
        AbstractCommand requestCmd = PhoneStatusMessageManager.getInstance().preparePhoneDetailRequest(requestData);
        mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_TELEMATIC_MESSAGE_DATA,
                "Message Phone details : " + requestCmd);
        sendTelematicCpuMessage(requestCmd, false);
        if (requestCmd != null) {
            sendTelematicCpuMessage(PhoneStatusMessageManager.getInstance().getTelematicRequest(),
                    true);
            PhoneStatusMessageManager.getInstance().setTelematicRequest(null);
        }
        exitLog();
    }

    /**
     * @brief Method to check type of the request and format the request.
     * @param requestData Message data to process.
     */
    private void processMsgForPhoneDetailsBrowsing(IpcRequestData requestData) {
        entryLog();
        AbstractCommand requestCmd = PhoneStatusMessageManager.getInstance()
                .preparePhoneBrowsingDetailRequest(requestData);
        mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_TELEMATIC_MESSAGE_DATA,
                "Message Phone details : " + requestCmd);
        sendTelematicCpuMessage(requestCmd, false);
        if (requestCmd != null) {
            PhoneBrowsingDetailsMessage message = (PhoneBrowsingDetailsMessage) requestData;
            BrowsingTelematicInfoMessage mBrowsingInfoMessage
                    = new BrowsingTelematicInfoMessage(message.getInfoCode(), message.getCallList());
            mBrowsingInfoMessage.setRequestType(IpcServiceManagerConstants
                    .MessageDataType.TELEMATIC_PHONE_BROWSER);
            processMessage(mBrowsingInfoMessage);
        }
        exitLog();
    }

    /**
     * @brief Method to check type of the request and format the request.
     * @param requestData Message data to process.
     */
    private void processMetaDataMsg(IpcRequestData requestData) {
        mProcessingAudioItem = requestData;

        mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_TELEMATIC_META_DATA);
        AbstractCommand requestCmd = mMetaDataInfoManager.prepareMetaDataRequest(requestData);

        //If audio source is identified then send source change request first.
        if (mMetaDataInfoManager.getSourceChange() != null) {
            AbstractCommand sourceChangeCmd = mMetaDataInfoManager.getSourceChange();
            sendTelematicCpuMessage(sourceChangeCmd, false);
            mMetaDataInfoManager.setSourceChange(null);
        }

        sendTelematicCpuMessage(requestCmd, true);

        AbstractCommand metaDataRequestCmd = mMetaDataInfoManager.getMetaDataRequest();
        if (requestCmd != null && metaDataRequestCmd != null) {
            mMetaDataInfoManager.setProcessingMetaData(metaDataRequestCmd);
            if (!Util.getInstance().getMetaDataProcessingStatus()) {
                Util.getInstance().notifyMetaDataProcessingStatus(true);
                sendTelematicCpuMessage(metaDataRequestCmd, true);
                mMetaDataInfoManager.setProcessingMetaData(null);
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_TELEMATIC_MESSAGE_DATA,
                        "MetaData already in processing: " + metaDataRequestCmd);
            }
        }

    }

    /**
     * @brief Method to check type of the request and format the request.
     * @param requestData Message data to process.
     */
    private void processPhoneMsgForMx(IpcRequestData requestData) {
        entryLog();
        AbstractCommand clusterButtonRequest = PhoneInfoManagerForMx.getInstance()
                .prepareClusterButtonInfoCode(requestData);

        AbstractCommand requestCmd = PhoneInfoManagerForMx.getInstance()
                .preparePhoneMsgForMx(requestData);

        //send NO_TEXT data first if available
        if (PhoneInfoManagerForMx.getInstance().getNoTextReq() != null) {
            sendTelematicCpuMessage(PhoneInfoManagerForMx.getInstance().getNoTextReq(), false);
            PhoneInfoManagerForMx.getInstance().setNoTextReq(null);
        }

        //send cluster button info
        if (clusterButtonRequest != null) {
            sendTelematicCpuMessage(clusterButtonRequest, false);
        }

        //send telematic data
        sendTelematicCpuMessage(requestCmd, true);
        startTimer();

        mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_TELEMATIC_MESSAGE_DATA_FOR_CHEROKEE,
                "Message Phone of cherokee : " + requestCmd);
        exitLog();
    }

    /**
     * @brief Method to check type of the request and format the request.
     * @param requestData Message data to process.
     */
    private void processPhoneMsgForCherokee(IpcRequestData requestData) {
        entryLog();
        AbstractCommand clusterButtonRequest = PhoneInfoManagerForCherokee.getInstance()
                .prepareClusterButtonInfoCode(requestData);

        AbstractCommand requestCmd = PhoneInfoManagerForCherokee.getInstance()
                .preparePhoneMsgForCherokee(requestData);

        //send NO_TEXT data first if available
        if (PhoneInfoManagerForCherokee.getInstance().getNoTextReq() != null) {
            sendTelematicCpuMessage(PhoneInfoManagerForCherokee.getInstance().getNoTextReq(), true);
            PhoneInfoManagerForCherokee.getInstance().setNoTextReq(null);
        }

        //send cluster button info
        if (clusterButtonRequest != null) {
            sendTelematicCpuMessage(clusterButtonRequest, true);
        }

        //send telematic data
        sendTelematicCpuMessage(requestCmd, true);
        startTimer();

        mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_TELEMATIC_MESSAGE_DATA_FOR_CHEROKEE,
                "Message Phone of cherokee : " + requestCmd);
        exitLog();
    }

    /**
     * @brief Method to format the request of Audio type fo vehicle line G.Cherokee and MX.
     * @param requestData Message data to process.
     */
    private void processAndSendAudioMsg(IpcRequestData requestData, boolean runTimer) {
        entryLog();

        if ((requestData != null) && !(isSeeking(requestData))) {
            if (requestData.getRequestType() == IpcServiceManagerConstants.MessageDataType
                    .TELEMATIC_PRIORITY_AUDIO) {
                mProcessingPriorityAudioItem = requestData;
            } else {
                mProcessingPriorityAudioItem = null;
                mProcessingAudioItem = requestData;
            }
            AbstractCommand requestInfoCmd = mTelematicInfoMsgManager.prepareInfoCode(requestData);
            if (requestInfoCmd != null) {
                sendTelematicCpuMessage(requestInfoCmd, false);

                //send cluster button info
                AbstractCommand clusterButtonRequest = mTelematicInfoMsgManager
                        .prepareClusterButtonInfoCode(requestData);
                if (clusterButtonRequest != null) {
                    sendTelematicCpuMessage(clusterButtonRequest, false);
                }

                AbstractCommand requestCmd = mTelematicInfoMsgManager
                        .prepareTelematicMsg(requestData);
                sendTelematicCpuMessage(requestCmd, true);
                if (runTimer) {
                    startTimer();
                }
                mLogUtility.debug(IpcServiceManagerConstants.PROCESSING_TELEMATIC_MESSAGE_DATA_FOR_CHEROKEE,
                        "Message Audio of cherokee : " + requestCmd);
            } else {
                resetToDefault();
                processNext(false);
            }
        } else {
            resetToDefault();
            processNext(false);
        }
        exitLog();
    }

    @Override
    protected void startTimerforVcpuResponse() {

        if (!mIsTimerRunningForVcpu) {
            // constant to hold the timer value for V-Cpu
            int timeValue = IpcServiceManagerConstants.TIMER_FOR_VCPU_RESPONSE;

            // constant to hold the timer status for V-Cpu
            int timerConstant = IpcServiceManagerConstants.TIMER_STATUS_FOR_VCPU;

            if (!(mUtil.isVehicleDt25() || mUtil.isVehicleCherokee())) {
                MessageTimer.getInstance().start(timeValue, timerConstant, mTimerCallBack);
            }

            mIsTimerRunningForVcpu = true;
        }
    }

    /**
     * @brief initiate message sending for Telematic message.
     * @param request Telematic request data.
     */
    private void sendTelematicCpuMessage(AbstractCommand request, boolean isVcpuTimer) {
        entryLog();
        if (!isNavigationRequest()) {
            mCurrentProcessingCmd = request;
        } else {
            mCurrentProcessingTbtCmd = request;
        }
        if (mIpcServiceCpuComManager != null) {
            if (request != null) {
                try {
                    mLogUtility.debug(IpcServiceManagerConstants.SEND_TELEMATIC_CPU_MSG_REQ,
                            "AbstractCommand Request : " + request.toString());
                    mIpcServiceCpuComManager.sendCommand(request);
                } catch (NullPointerException exception) {
                    mIpcServiceCpuComManager = null;
                }
                if (isVcpuTimer) {
                    startTimerforVcpuResponse();
                }
            } else {
                Util.getInstance().notifyTurnByTurnProcessingStatus(false);
                Util.getInstance().notifyMetaDataProcessingStatus(false);
                cancelTimer();
                resetToDefault();
                processNext(false);
            }
        } else {
            mIsProcessing = false;
            Util.getInstance().notifyTurnByTurnProcessingStatus(false);
            Util.getInstance().notifyMetaDataProcessingStatus(false);
            mLogUtility.debug(IpcServiceManagerConstants.IPC_CPU_COM_INSTANCE_NULL,
                    "method : sendTelematicCpuMessage()");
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
        mCurrentProcessingCmd = request;
        if (mIpcServiceCpuComManager != null) {
            if (request != null) {
                mIpcServiceCpuComManager.sendCommand(request);
            }
            resetToDefault();
            processNext(false);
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
        mLogUtility.debug(IpcServiceManagerConstants.RESET_TO_DEFAULT);
        mCurrentProcessingItem = null;
        mCurrentProcessingCmd = null;
        mAckCounter = IpcServiceManagerConstants.MESSAGE_ACK_COUNT_DEFAULT;
        mClearCmdCounter = IpcServiceManagerConstants.MESSAGE_ACK_COUNT_DEFAULT;
        exitLog();
    }

    /**
     * @brief Method to setting the default value.
     */
    private void resetTbtToDefault() {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.RESET_TO_DEFAULT_TBT);
        mCurrentProcessingTbtItem = null;
        mCurrentProcessingTbtCmd = null;
        mAckCounter = IpcServiceManagerConstants.MESSAGE_ACK_COUNT_DEFAULT;
        mClearCmdCounter = IpcServiceManagerConstants.MESSAGE_ACK_COUNT_DEFAULT;
        exitLog();
    }

    /**
     * @brief : check whether current item is tbt reqesut
     * @return boolean flag for current tbt item
     */
    private boolean isNavigationRequest() {
        return (mCurrentProcessingTbtItem != null);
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
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO
                || tempIpcRequestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA
                || tempIpcRequestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_CURR_TIME_META_DATA)) {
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
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE
                || tempIpcRequestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_DETAILS)) {
            isNextReqTypePhone = true;
        }
        exitLog();
        return isNextReqTypePhone;
    }

    /**
     * @return status.
     * @brief Method to get if next request type is navigation related.
     */
    private boolean isNextReqNavigationType() {
        entryLog();
        boolean isNextReqTypePhone = false;
        IpcRequestData tempIpcRequestData = mRequestQueueManager.getRequestData(0);
        if (tempIpcRequestData != null) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "Type checkNav: "
                    + tempIpcRequestData.getRequestType());
        }
        if (tempIpcRequestData != null && (tempIpcRequestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.NAVIGATION
                || tempIpcRequestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN)) {
            isNextReqTypePhone = true;
        }
        exitLog();
        return isNextReqTypePhone;
    }

    /**
     * @return status.
     * @brief Method to get if next request type is laneguidance
     */
    private boolean isNextReqLaneGuidanceType() {
        entryLog();
        boolean isNextReqTypeLaneGuidance = false;
        IpcRequestData tempIpcRequestData = mRequestQueueManager.getRequestData(0);
        if (tempIpcRequestData != null) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "Type checkLanGui: "
                    + tempIpcRequestData.getRequestType());
        }
        if (tempIpcRequestData != null && (tempIpcRequestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_LANE_GUIDANCE)) {
            isNextReqTypeLaneGuidance = true;
        }
        exitLog();
        return isNextReqTypeLaneGuidance;
    }

    /**
     * @brief Method to get if next request type is audio.
     * @return status.
     */
    private boolean isNextReqPhoneTypeForCherokee() {
        entryLog();
        boolean isNextReqTypePhone = false;
        IpcRequestData tempIpcRequestData = mRequestQueueManager.getRequestData(0);
        if (tempIpcRequestData != null) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "Type Cherokee: "
                    + tempIpcRequestData.getRequestType());
        }
        if (tempIpcRequestData != null && tempIpcRequestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE) {
            isNextReqTypePhone = true;
        }
        exitLog();
        return isNextReqTypePhone;
    }

    /**
     * @brief Method to get if next request type is phone browser.
     * @return status.
     */
    private boolean isNextReqPhoneBrowserType() {
        entryLog();
        boolean isNextReqTypePhoneBrowser = false;
        IpcRequestData tempIpcRequestData = mRequestQueueManager.getRequestData(0);
        if (tempIpcRequestData != null) {
            mLogUtility.debug(IpcServiceManagerConstants.NEXT_DATA_TYPE, "Type PhoneBrows: "
                    + tempIpcRequestData.getRequestType());
        }
        if (tempIpcRequestData != null && (tempIpcRequestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_BROWSER
                || tempIpcRequestData.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_DETAILS_BROWSER)) {
            isNextReqTypePhoneBrowser = true;
        }
        exitLog();
        return isNextReqTypePhoneBrowser;
    }

    /**
     * @brief Method to provide current status of VCPU response.
     * @param status Current status of VCPU response.
     */
    @Override
    public void notifyStatus(int status) {
        //notify the ack received from VCPU to phone service.
        mLogUtility.debug(IpcServiceManagerConstants.NOTIFY_STATUS,
                "NotifyStatus" + status + "proccessing item" + mCurrentProcessingItem);
        mLogUtility.debug(IpcServiceManagerConstants.NOTIFY_STATUS,
                "NotifyStatus" + status + "proccessing Tbt item" + mCurrentProcessingTbtItem);
        cancelTimerforVcpu();

        if (mCurrentProcessingCmd != null) {
            MessageTimer.getInstance().start(mCurrentProcessingCmd.getFrameTime(),
                    status, mTimerCallBack);
        } else if (mCurrentProcessingTbtCmd != null) {
            MessageTimer.getInstance().start(mCurrentProcessingTbtCmd.getFrameTime(),
                    status, mTimerCallBack);
        } else {
            Util.getInstance().notifyMetaDataProcessingStatus(false);
            resetToDefault();
            processNext(false);
        }
    }

    /**
     * @brief Method to notify ACK to PhoneService.
     */
    private void notifyStatusToPhoneService() {
        if ((mCurrentProcessingItem != null) && (mCurrentProcessingItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE
                || mCurrentProcessingItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_DETAILS
                || mCurrentProcessingItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_BROWSER
                || mCurrentProcessingItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_DETAILS_BROWSER)) {
            mPhoneDisplayManager.notifyStatus(IpcServiceManagerConstants.ReceiveStatus.RECEIVED);
        }
    }

    /**
     * @brief Method to provide working status.
     * @param workingStatus Current working status.
     */
    @Override
    public void notifyWorkingStatus(boolean workingStatus) {
        mIsProcessing = false;
        if (workingStatus) {
            initiateMessageSending(false);
        } else {
            mNavigationInfo.setValid(true);
        }
    }

    /**
     * @brief Method to provide working status.
     * @param workingStatus Current working status.
     */
    @Override
    public void notifyNavigationStatus(boolean workingStatus) {
        entryLog();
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
        if (data != null && data.length > 0) {
            DisplayInformation displayInformation = new DisplayInformation();
            displayInformation.setFocus(data[IpcServiceManagerConstants.PHONE_DETAILS_RESPONSE_INDEX_ZERO]);
            displayInformation.setList(data[IpcServiceManagerConstants.PHONE_DETAILS_RESPONSE_INDEX_ONE]);
            displayInformation.setSelectedPhoneId(data[IpcServiceManagerConstants.PHONE_DETAILS_RESPONSE_INDEX_TWO]);
            displayInformation.setStatusOk(data[IpcServiceManagerConstants.PHONE_DETAILS_RESPONSE_INDEX_THREE]);
            mPhoneDisplayManager.notifyDisplayInfo(displayInformation);
        }
        exitLog();
    }

    /**
     * @brief This method is to start timer for 1000ms for G.Cherokee and Mx.
     */
    @Override
    public void startTimer() {
        entryLog();
        int timeValue;
        int timerConstant;
        if (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants
                .VehicleModel.MX) || mUtil.getVehicleModelName().equals(IpcServiceManagerConstants
                .VehicleModel.DUV598)) {
            cancelTimerforVcpu();
            timerConstant = IpcServiceManagerConstants.TIMER_STATUS_FOR_MX;
        } else {
            timerConstant = IpcServiceManagerConstants.TIMER_STATUS_FOR_CHEROKEE;
        }

        if ((mIsEaCallNotified) && !(mPriorityDataHandler.isActive())) {
            timeValue = IpcServiceManagerConstants.DEFAULT_TIMER_VALUE;
        } else if (mCurrentProcessingItem != null && mCurrentProcessingItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE) {
            mLogUtility.debug(IpcServiceManagerConstants.TIMER_STATUS_CHEROKEE,
                    "Phone Timer  : ");

            timeValue = IpcServiceManagerConstants.TIMER_FOR_CHEROKEE;
        } else if (mCurrentProcessingItem != null && mCurrentProcessingItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO) {
            mLogUtility.debug(IpcServiceManagerConstants.TIMER_STATUS_CHEROKEE,
                    "Audio Timer  : ");

            timeValue = IpcServiceManagerConstants.TIMER_FOR_CHEROKEE;
        } else if (mCurrentProcessingItem != null && mCurrentProcessingItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX) {
            mLogUtility.debug(IpcServiceManagerConstants.TIMER_STATUS_CHEROKEE,
                    "Timer for MX : ");

            timeValue = IpcServiceManagerConstants.TIMER_FOR_CHEROKEE;
        } else if (!mRequestQueueManager.checkRequestExist()
                || (mProcessingPriorityAudioItem != null && mProcessingPriorityAudioItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO)) {
            timeValue = IpcServiceManagerConstants.TIMER_FOR_CHEROKEE;
        } else if (!mRequestQueueManager.checkRequestExist() && mPriorityDataHandler.isActive()) {
            timerConstant = IpcServiceManagerConstants.EXECUTE_PRIORITY_REQ;
            timeValue = IpcServiceManagerConstants.DEFAULT_TIMER_VALUE;
        } else {
            timeValue = IpcServiceManagerConstants.DEFAULT_TIMER_VALUE;
        }

        mLogUtility.debug(IpcServiceManagerConstants.TIMER_STATUS_CHEROKEE,
                "Timer started : " + mIsProcessingTimerRunning + "TimerValue : " + timeValue
                        + "TimerConstant : " + timerConstant);
        mIsProcessingTimerRunning = true;
        MessageTimer.getInstance().start(timeValue, timerConstant, mTimerCallBack);
        exitLog();
    }

    /**
     * @brief This method is to notify blocked state.
     * @param command of type TelematicInfoMesssage
     * @param immediate of type boolean to process immediately.
     */
    @Override
    public void notifyBlockedState(TelematicInfoMessage command, boolean immediate) {
        mLogUtility.debug(IpcServiceManagerConstants.MESSAGE_PROCCESSOR_BLOCKED_STATE_NOTIFIED);
        if ((isVehicleRenegadeOrToroMca() || mUtil.isVehicleBev() || isVehicleDucatoOrTipo()
                || mUtil.isVehicle363() || mUtil.isVehicle376()) && (getWorkingStatus())
                && (!mIsProcessing)) {
            prepareAndSendTelematicRequest(command);
        } else if (getWorkingStatus() && !mIsProcessing) {
            cancelTimer();
            mIsProcessing = true;
            processAndSendAudioMsg(command, immediate);
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.BLOCKED_STATE_NOTIFIED_CONDITION_NOT_MET);
        }
    }

    /**
     * @brief This method is to notify unblocked state.
     * @param immediate of type boolean to process immediately.
     */
    @Override
    public void notifyUnBlockedState(boolean immediate) {
        mLogUtility.debug(IpcServiceManagerConstants.MESSAGE_PROCCESSOR_UNBLOCKED_STATE_NOTIFIED);
        if (isVehicleRenegadeOrToroMca() || mUtil.isVehicleBev() || isVehicleDucatoOrTipo()
                || mUtil.isVehicle363() || mUtil.isVehicle376() || mUtil.isVehicleRenegadeMca()) {
            if (mRequestQueueManager.checkAudioRequestExist()) {
                mIsProcessing = true;
                mRequestQueueManager.rearrangeRequestQueueForAudio();
                processMessage(mRequestQueueManager.dequeueLatestAudioRequest());
            } else if (!mIsProcessing && !(mRequestQueueManager.isNextReqAvailableAudioOnly())
                    && mProcessingAudioItem != null) {
                mIsProcessing = true;
                processMessage(mProcessingAudioItem);
            } else  {
                if (!(mRequestQueueManager.isNextReqAvailableAudioOnly())
                        && mProcessingAudioItem != null) {
                    mIsProcessing = true;
                    processMessage(mProcessingAudioItem);
                } else {
                    initiateMessageSending(false);
                }
            }
        } else if (immediate) {
            if (mPriorityDataHandler.isActive() && getWorkingStatus()) {
                cancelTimer();
                mIsProcessing = true;
                sendPriorityRequest();
            } else if (mRequestQueueManager.isNextReqAvailableAudioOnly()) {
                startResendingQuedMessage(false);
            } else if (!mRequestQueueManager.checkRequestExist() && getWorkingStatus()) {
                cancelTimer();
                mIsProcessing = true;
                processAndSendAudioMsg(mProcessingAudioItem, immediate);
            } else {
                TraceLog.log("Invalid state");
            }
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.UNBLOCKED_STATE_NOTIFIED_CONDITION_NOT_MET);
        }
    }

    /**
     * @brief Method to notify E/A call state.
     */
    @Override
    public void notifyEaCallState() {
        entryLog();
        mIsEaCallNotified = true;
        mLogUtility.debug(IpcServiceManagerConstants.IPC_MSG_PROCESSOR_EA_CALL_NOTIOFIED);
        if (getWorkingStatus() && mIsProcessingTimerRunning) {
            prepareProcessingEaCallRequest();
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.BLOCKED_STATE_NOTIFIED_CONDITION_NOT_MET);
        }
        exitLog();
    }

    /**
     * @brief Method to prepare processing E/A Call request.
     */
    private void prepareProcessingEaCallRequest() {
        cancelTimer();
        processMessage(mLastProcessedItem);
        mIsProcessing = true;
    }

    /**
     * @brief Method to notify non E/A call state.
     */
    @Override
    public void notifyNonEaCallState() {
        entryLog();
        mIsEaCallNotified = true;
        mLogUtility.debug(IpcServiceManagerConstants.IPC_MSG_PROCESSOR_NON_EA_CALL_NOTIOFIED);
        if (getWorkingStatus() && mIsProcessingTimerRunning) {
            prepareProcessingEaCallRequest();
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.UNBLOCKED_STATE_NOTIFIED_CONDITION_NOT_MET);
        }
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
        if (isVehicleRenegadeOrToroMca() || mUtil.isVehicleBev() || isVehicleDucatoOrTipo()
                || mUtil.isVehicle363() || mUtil.isVehicle376()) {
            prepareAndSendTelematicRequest(command);
        } else {
            if (mProcessingPriorityAudioItem != null && mProcessingPriorityAudioItem.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO
                    && mRequestQueueManager.checkRequestExist()
                    && mRequestQueueManager.isNonPriorityReqAvailableInQueue()) {
                mIsProcessing = true;
                processMessage(mRequestQueueManager.dequeNonPriorityRequestFromQueue());
            } else if (mProcessingPriorityAudioItem != null && mCurrentProcessingItem != null
                    && (mCurrentProcessingItem.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX
                    || mCurrentProcessingItem.getRequestType()
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE)
                    && (!hasCallEnded())) {
                mIsProcessing = true;
                processMessage(mCurrentProcessingItem);
            } else {
                processAndSendAudioMsg(command, mUtil.isVehicleCherokee() || mUtil.isVehicleDt25());
            }
        }
        exitLog();
    }

    @Override
    public boolean isPhonePopupEnabled() {
        return true;
    }

    /**
     * @brief Method to check whether call has ended or not.
     */
    protected boolean hasCallEnded() {
        boolean hasCallEnded = false;
        if (mCurrentProcessingItem != null && (mCurrentProcessingItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE
                || mCurrentProcessingItem.getRequestType()
                == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX)) {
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
        if (mCurrentProcessingItem != null) {
            int currentProcessingItem = mCurrentProcessingItem.getRequestType();
            if (currentProcessingItem
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE
                    || currentProcessingItem
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX
                    || currentProcessingItem
                    == IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_TYPE2) {
                mLogUtility.debug(IpcServiceManagerConstants.AUDIO_IS_CALL_ONGOING_MX_WL);
                PhoneInfoMessageForCherokeeAndMx mPhoneInfoMessage
                        = (PhoneInfoMessageForCherokeeAndMx) mCurrentProcessingItem;
                if ((mPhoneInfoMessage.getPhoneData1().getInfoCode()
                        != IpcManagerConstants.PhoneInfoCodeForCherokee.NO_TEXT)) {
                    mLogUtility.debug(IpcServiceManagerConstants.AUDIO_IS_CALL_ONGOING_ACTIVE);
                    isCallOngoing = true;
                }
            }
        }
        return isCallOngoing;
    }

    /**
     * @brief Method to prepare telematic request and send it for priority data.
     * @param telematicInfoMessage : Telematic request to be sent to VCPU.
     */
    private void prepareAndSendTelematicRequest(TelematicInfoMessage telematicInfoMessage) {
        entryLog();
        if (telematicInfoMessage != null) {
            mLogUtility.debug(IpcServiceManagerConstants.SEND_MUTE_REQ);
            mIsProcessing = true;
            AbstractCommand requestCmd = mTelematicInfoMsgManager.prepareTelematicMsg(telematicInfoMessage);
            sendTelematicCpuMessage(requestCmd, true);
            mPriorityDataHandler.releaseAudioMute();
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.MUTE_REQ_NOT_AVAILABLE);
            if (mRequestQueueManager.checkRequestExist()
                    && mRequestQueueManager.isNonPriorityReqAvailableInQueue()) {
                mIsProcessing = true;
                if (isNextReqPhoneBrowserType()) {
                    processMessage(mRequestQueueManager.dequeueRequest());
                } else {
                    processMessage(mRequestQueueManager.dequeNonPriorityRequestFromQueue());
                }
            } else {
                mIsProcessing = false;
                resetToDefault();
            }
        }
        exitLog();
    }

    /**
     * @brief Method to check if vehicle model is Renegade or ToroMca
     * @return boolean
     */
    private boolean isVehicleRenegadeOrToroMca() {
        return (mUtil.isVehicleRenegade() || mUtil.isVehicleToroMca());
    }

    /**
     * @brief Method to check if vehicle model is Ducato or Tipo or Promaster
     * @return boolean
     */
    private boolean isVehicleDucatoOrTipo() {
        return (mUtil.isVehicleDucato() || mUtil.isVehicleTipo() || mUtil.isVehiclePromaster());
    }

    /**
     * @brief Method to check if vehicle model is Ducato
     * @return boolean
     */
    private boolean isVehicleDucato() {
        return (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.DUCATO));
    }

    /**
     * @brief Method to check if vehicle model is Ducato or Tipo
     * @return boolean
     */
    private boolean isVehicleTipo() {
        return (mUtil.getVehicleModelName().equals(IpcServiceManagerConstants.VehicleModel.TIPO));
    }

}
