/**
 * @file      IpcCpuComServiceListener.java
 * @brief     IpcCpuComServiceListener contains functionality to listen
 *            response from V-CPU.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom;

import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.INVALID_INT_VALUE;
import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.NAV_REPITITION_ABSENT;
import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.NAV_REPITITION_PRESENT;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.DuvTelematicsNavigationRequest;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.NavigationManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.TurnByTurnInfoMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicRequestProvider;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest.TelematicIpcSetting3Request;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest.TelematicIpcSetting4Request;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest.TelematicsIpcSetting2Request;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest.TelematicsIpcSettingRequest;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest.TelematicsIpcSettingRequestDt25;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TurnByTurnInformation;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * @brief This class listen response from V-CPU .
 */
public class IpcCpuComServiceListener extends ICpuComServiceListener.Stub {

    /**
     * Instance of logdog initialization.
     */
    private static IpcCpuComServiceListener sIpcCpuComListener;

    /**
     * Instance of logdog initialization.
     */
    private LogUtility mLogUtility;

    /**
     * Boolean to store ignition status.
     */
    private boolean mRunningStatus;

    /**
     * Boolean to store comfort status.
     */
    private boolean mComfortEnableActStatus;

    /**
     * Member variable to store the instance of list of callbacks.
     */
    private final ArrayList<IIpcCpuComServiceListener> mCallbacks = new ArrayList<>();

    /**
     * Boolean to store working status.
     */
    private boolean mWorkingModeStatus;

    /**
     * Boolean to store SystemStateStatus for 363, 376, 521MCA.
     */
    private boolean mSystemStateStatus;

    /**
     * Integer to store PreviousNavigationStatus
     */
    private int mPreviousNavigationStatus = INVALID_INT_VALUE;

    /**
     * Instance of Util class.
     */
    private Util mUtil;

    /**
     * Int to store Mx last operation status value
     */
    private int mMxOperationModeStatus = INVALID_INT_VALUE;

    /**
     * Int to store Previous last operation status value for carlines other than WL and MX
     */
    private int mPreviousOperationModeStatus = INVALID_INT_VALUE;

    /**
     * Int to store last received Ign status in cmd 8580h
     */
    private int mIgnStatus = INVALID_INT_VALUE;

    /**
     * @brief Default constructor of the IpcCpuComServiceListener class.
     */
    private IpcCpuComServiceListener() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
        mUtil = Util.getInstance();
    }

    /**
     * @brief Method to add mListener.
     * @param listener Listener to be added.
     */
    public void addListener(IIpcCpuComServiceListener listener) {
        if (listener != null) {
            mCallbacks.add(listener);
        }
    }

    /**
     * @brief Method to provide instance of IpcCpuComServiceListener class.
     * @return Instance of current class.
     */
    public static synchronized IpcCpuComServiceListener getInstance() {
        if (sIpcCpuComListener == null) {
            sIpcCpuComListener = new IpcCpuComServiceListener();
        }
        return sIpcCpuComListener;
    }

    /**
     * @brief Method to get response from VCPU
     * @param cpuCommand Object of CpuCommand
     */
    @Override
    public void onReceiveCmd(CpuCommand cpuCommand) throws RemoteException {
        entryLog();
        int command = cpuCommand.cmd;
        int subCommand = cpuCommand.subCmd;
        byte[] data = cpuCommand.data;

        Integer[] logs = new Integer[] {command, subCommand};
        mLogUtility.info(IpcServiceManagerConstants.CPU_COM_MESSAGE_RECEIVED, Arrays.toString(logs));
        mLogUtility.info(IpcServiceManagerConstants.CPU_COM_MESSAGE_RECEIVED_DATA, Arrays.toString(data));
        switch (command) {
            case VCpuCommands.CMD_BH_BCM1_STATUS_NOTIFICATION:
                checkBcmNotification(command, subCommand, data);
                break;
            case VCpuCommands.CMD_TELEMATICS_MESSAGE:
                checkTelematicResponse(command, subCommand, data);
                break;
            case VCpuCommands.CMD_NAVIGATION_FUNC:
                if (subCommand == VCpuCommands.SUBCMD_COMFORT_ENABLE_NOTIFICATION) {
                    checkComfortEnableStatus(data);
                } else if (subCommand == VCpuCommands.SUBCMD_CMD_TBT_RESPONSE) {
                    checkTbtAndLaneGuidanceRequest();
                } else {
                    mLogUtility.warn(IpcServiceManagerConstants
                            .UN_IDENTIFY_CPU_COM_MESSAGE_RECEIVED, "Navigation");
                }
                break;
            case VCpuCommands.CMD_TELEMATICS_REQUEST:
                checkIpcVehicleSettingStatusNotification(command, subCommand, data);
                break;
            default:
                Integer[] thirdLog = new Integer[] {command, subCommand};
                mLogUtility.warn(IpcServiceManagerConstants
                        .UN_IDENTIFY_CPU_COM_MESSAGE_RECEIVED, thirdLog);
        }
        exitLog();
    }


    /**
     * @param command    : CpuCommand int.
     * @param subCommand : SubCommand int.
     * @param data       : Data byte array.
     * @brief Method to ipc vehicle setting status notification.
     */
    private void checkIpcVehicleSettingStatusNotification(int command, int subCommand, byte[] data) {
        if (subCommand == VCpuCommands.SUBCMD_IPC_VEHICLE_SETTING_STATUS_NOTIFICATION) {
            checkNavRepitionStatus(data);
            notifyAllData(IpcManagerConstants.IpcCpuComKindConstants
                    .IPC_VEHICLE_SETTING_STATUS, data);
            if (mUtil.getIsSendRequestAfterIgnOn() && mUtil.checkForValidValue(data,
                    IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS)) {
                mLogUtility.info(IpcServiceManagerConstants.START_UP_SEQUENCE_COMPLETED,
                        "for telematic1");
                mUtil.setIsSendRequestAfterIgnOn(false);
                mUtil.setIsTelematicAckReceived(true);
            }
        } else if (subCommand == VCpuCommands.SUBCMD_IPC_VEHICLE_SETTING2_STATUS_NOTIFICATION) {
            notifyAllData(IpcManagerConstants.IpcCpuComKindConstants
                    .IPC_VEHICLE_SETTING2_STATUS, data);
            if (mUtil.getIsSendRequest2AfterIgnOn() && mUtil.checkForValidValueForIpc2(data)) {
                mLogUtility.info(IpcServiceManagerConstants.START_UP_SEQUENCE_COMPLETED,
                        "for telematic2");
                mUtil.setIsSendRequest2AfterIgnOn(false);
                mUtil.setIsTelematicAckReceived(true);
            }
        } else if (subCommand == VCpuCommands.SUBCMD_IPC_VEHICLE_SETTING_STATUS_NOTIFICATION_WL) {
            notifyAllData(IpcManagerConstants.IpcCpuComKindConstants
                    .IPC_VEHICLE_SETTING_STATUS_WL, data);
            if (mUtil.getIsSendRequestAfterIgnOn() && mUtil.checkForValidValue(data,
                    IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL)) {
                mLogUtility.info(IpcServiceManagerConstants.START_UP_SEQUENCE_COMPLETED,
                        "for telematic");
                mUtil.setIsSendRequestAfterIgnOn(false);
                mUtil.setIsTelematicAckReceived(true);
            }
        } else if (subCommand == VCpuCommands.SUBCMD_IPC_VEHICLE_SETTING3_STATUS_NOTIFICATION) {
            notifyAllData(IpcManagerConstants.IpcCpuComKindConstants
                    .IPC_VEHICLE_SETTING3_STATUS, data);
            if (mUtil.getIsSendRequest3AfterIgnOn() && mUtil.checkForValidValue(data,
                    IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING3_STATUS)) {
                mLogUtility.info(IpcServiceManagerConstants.START_UP_SEQUENCE_COMPLETED,
                        "for telematic3");
                mUtil.setIsSendRequest3AfterIgnOn(false);
                mUtil.setIsTelematicAckReceived(true);
            }
        } else if (subCommand == VCpuCommands.SUB_CMD_IPC_VEHICLE_SETTING4_STATUS_NOTIFICATION) {
            notifyAllData(IpcManagerConstants.IpcCpuComKindConstants
                    .IPC_VEHICLE_SETTING4_STATUS, data);
            if (mUtil.getIsSendRequest4AfterIgnOn() && mUtil.checkForValidValue(data,
                    IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING4_STATUS)) {
                mLogUtility.info(IpcServiceManagerConstants.START_UP_SEQUENCE_COMPLETED,
                        "for telematic4");
                mUtil.setIsSendRequest4AfterIgnOn(false);
                mUtil.setIsTelematicAckReceived(true);
            }
        } else if (subCommand == VCpuCommands.SUB_CMD_IPC_VEHICLE_SETTING2_STATUS_NOTIFICATION_DT25) {
            notifyAllData(IpcManagerConstants.IpcCpuComKindConstants
                    .IPC_VEHICLE_SETTING2_STATUS_WL23, data);
            if (mUtil.getIsSendRequest2AfterIgnOn() && mUtil.checkForValidValue(data,
                    IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS_WL23)) {
                mLogUtility.info(IpcServiceManagerConstants.START_UP_SEQUENCE_COMPLETED,
                        "for telematic2 of WL23");
                mUtil.setIsVehicleSettingsProcessing(false);
                mUtil.setIsSendRequest2AfterIgnOn(false);
                mUtil.setIsTelematicAckReceived(true);
            }
        } else {
            Integer[] thirdLog = new Integer[]{command, subCommand};
            mLogUtility.warn(IpcServiceManagerConstants
                    .UN_IDENTIFY_CPU_COM_MESSAGE_RECEIVED, thirdLog);
        }
    }

    /**
     * @param command    : CpuCommand int.
     * @param subCommand : SubCommand int.
     * @param data       : Data byte array.
     * @brief Method to check Telematic notification
     */
    private void checkTelematicResponse(int command, int subCommand, byte[] data) {
        if (subCommand == VCpuCommands.SUBCMD_CMD_TELEMATICS_MESSAGE_RES) {
            checkTelematicInfoResponse(data);
        } else if (subCommand == VCpuCommands.SUBCMD_CMD_PHONE_DETAILS_MESSAGE_NOTIFICATION) {
            notifyDisplayInfo(data);
        } else if (subCommand == VCpuCommands.SUBCMD_CMD_TELEMATIC_RESPONSE_FOR_MX) {
            startTimerforMx();
        } else {
            Integer[] secondLog = new Integer[]{command, subCommand};
            mLogUtility.warn(IpcServiceManagerConstants
                    .UN_IDENTIFY_CPU_COM_MESSAGE_RECEIVED, secondLog);
        }
    }

    /**
     * @param command    : CpuCommand int.
     * @param subCommand : Sub-Command int.
     * @param data       : Data byte array.
     * @brief Method to check BCM notification
     */
    private void checkBcmNotification(int command, int subCommand, byte[] data) {
        if (subCommand == VCpuCommands.SUBCMD_BH_BCM1_STATUS_NOTIFICATION) {
            if (mUtil.isVehicleToro() || mUtil.isVehicleStrada() || mUtil.isVehicleToroMca()
                    || mUtil.isVehicleRenegade() || mUtil.isVehicle376() || mUtil.isVehicle363()
                    || (mUtil.isVehicleBev() || mUtil.isVehicleDucato()) || mUtil.isVehicleTipo()
                    || mUtil.isVehicleDjD2() || mUtil.isVehicleDt()
                    || mUtil.isVehicleDs() || mUtil.isVehicleRu() || mUtil.isVehicleRenegadeMca()
                    || mUtil.isVehiclePromaster()) {
                checkWorkingStatus(data);
            }
            if (mUtil.isVehicleMx() || mUtil.isVehicleDuv()) {
                checkSystemStateForClearNavigation(data);
            }
            sendStartUpRequest(data);
        } else if (subCommand == VCpuCommands.SUBCMD_IGN_STATUS_NOTIFICATION_NAVIGATION) {
            checkWorkingStatusOfNavigation(data);
            if (mUtil.isVehicleDt() || mUtil.isVehicleDjD2() || mUtil.isVehicleDs() || mUtil.isVehicleRu()) {
                checkWorkingStatusOfNavigationForDjD2DtDsRu(data);
            }
            if (mUtil.isVehicleCherokee() || mUtil.isVehicleMx() || mUtil.isVehicleDt25()) {
                checkWorkingStatusForWlAndMx(data);
            }
        } else if (subCommand == VCpuCommands.SUBCMD_BH_BCM2_STATUS_NOTIFICATION) {
            if (mUtil.isVehicleCherokee() || mUtil.isVehicleMx()) {
                checkWorkingStatusForWlAndMx(data);
            }
        } else {
            Integer[] firstLog = new Integer[]{command, subCommand};
            mLogUtility.warn(IpcServiceManagerConstants
                    .UN_IDENTIFY_CPU_COM_MESSAGE_RECEIVED, firstLog);

        }
    }

    /**
     * @param data : response from CPU in byte[] format
     * @brief check NavRepition status
     */
    private void checkNavRepitionStatus(byte[] data) {
        entryLog();
        IpcServiceCpuComManager ipcServiceCpuComManager = IpcServiceCpuComManager.getInstance();
        int navigationStatus = data[IpcManagerConstants.IpcVehicleSettingIndex.NAVIGATION_REPETITION];
        mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                "navRepition data : " + navigationStatus);

        switch (mUtil.getVehicleModelName()) {
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_363:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_376:
            case IpcServiceManagerConstants.VehicleModel.RENEGADE_MCA:

                if (navigationStatus == NAV_REPITITION_ABSENT && mPreviousNavigationStatus == NAV_REPITITION_PRESENT) {
                    mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                            "preparing clearNavigation command : ");
                    byte actualInfo = IpcServiceManagerConstants.NavigationInfoCodeId.CLEAR_NAVIGATION;
                    AbstractCommand telematicRequest = TelematicRequestProvider.Builder.getTelematicBuilder()
                            .setInfoCode(actualInfo)
                            .setmFirstMessage(null)
                            .setmSecondMessage(null)
                            .setmThirdMessage(null)
                            .build();
                    ipcServiceCpuComManager.sendCommand(telematicRequest);
                    mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                            "ClearNavigation command Send : ");
                }
                mPreviousNavigationStatus = navigationStatus;
                mUtil.notifyNavRepetition(navigationStatus);

                break;

            case IpcServiceManagerConstants.VehicleModel.MX:
            case IpcServiceManagerConstants.VehicleModel.DUV598:
                mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                        "navRepition data : " + navigationStatus);

                if (navigationStatus == NAV_REPITITION_ABSENT && mPreviousNavigationStatus == NAV_REPITITION_PRESENT) {
                    mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                            "preparing clearNavigation command : ");

                    TurnByTurnInformation mTurnByTurnInformation = new TurnByTurnInformation(
                            0, "0", 0, 0, 1);
                    TurnByTurnInfoMessage mTurnByTurnInfoMessage = new TurnByTurnInfoMessage(
                            0, "", mTurnByTurnInformation);

                    AbstractCommand telematicRequest = new DuvTelematicsNavigationRequest(
                            mTurnByTurnInfoMessage, true, true);
                    ipcServiceCpuComManager.sendCommand(telematicRequest);

                    mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                            "ClearNavigation command Send : ");
                }
                mPreviousNavigationStatus = navigationStatus;
                mUtil.notifyNavRepetition(navigationStatus);

                break;
            default:
                mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                        "clearNavigation unsupported carline :");
                break;
        }
        exitLog();
    }

    /**
     * @brief send startup cmd based on ignition status.
     * @param data : response from CPU in byte[] format
     */
    private void sendStartUpRequest(byte[] data) {
        entryLog();
        mIgnStatus = data[IpcServiceManagerConstants.IGN_STATUS_INDEX_POSITION];
        mLogUtility.info(IpcServiceManagerConstants.IGNITION_STATUS, "ignition status" + " " + mIgnStatus);
        switch (mIgnStatus) {
            case IpcServiceManagerConstants.OperationModeStatus.IGNITION_ON:
            case IpcServiceManagerConstants.OperationModeStatus.IGNITION_ON_ENGINE_ON:
                if (mUtil.getIsIgnStatusOff() && mWorkingModeStatus) {
                    sendStartupCmds();
                }
                break;
            default:
                mUtil.setIsTelematicAckReceived(false);
                mUtil.setIsIgnStatusOff(true);
                mUtil.setIsSendRequestAfterIgnOn(false);
                mUtil.setIsSendRequest2AfterIgnOn(false);
                mUtil.setIsSendRequest3AfterIgnOn(false);
                mUtil.setIsSendRequest4AfterIgnOn(false);
                break;
        }

    }

    /**
     * @brief send cmd based on Vehicle Model
     */
    private void sendStartupCmds() {
        mLogUtility.info(IpcServiceManagerConstants.IPC_FORMATTER_SEND_REQUEST_AFTER_IGN_ON,
                "send telematic request after IGN_ON");
        mUtil.setIsTelematicAckReceived(false);
        mUtil.setIsIgnStatusOff(false);
        IpcServiceCpuComManager ipcServiceCpuComManager = IpcServiceCpuComManager.getInstance();
        switch (mUtil.getVehicleModelName()) {
            case IpcServiceManagerConstants.VehicleModel.RENEGADE:
            case IpcServiceManagerConstants.VehicleModel.CHEROKEE:
            case IpcServiceManagerConstants.VehicleModel.TORO_MCA:
                ipcServiceCpuComManager.sendCommand(new TelematicsIpcSettingRequest());
                mUtil.setIsSendRequestAfterIgnOn(true);
                break;

            case IpcServiceManagerConstants.VehicleModel.BEV:
            case IpcServiceManagerConstants.VehicleModel.DUCATO:
            case IpcServiceManagerConstants.VehicleModel.TIPO:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_363:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_376:
            case IpcServiceManagerConstants.VehicleModel.DUV598:
            case IpcServiceManagerConstants.VehicleModel.RENEGADE_MCA:
                ipcServiceCpuComManager.sendCommand(new TelematicsIpcSettingRequest());
                ipcServiceCpuComManager.sendCommand(new TelematicsIpcSetting2Request());
                mUtil.setIsSendRequestAfterIgnOn(true);
                mUtil.setIsSendRequest2AfterIgnOn(true);
                break;

            case IpcServiceManagerConstants.VehicleModel.MX:
                ipcServiceCpuComManager.sendCommand(new TelematicsIpcSettingRequest());
                ipcServiceCpuComManager.sendCommand(new TelematicsIpcSetting2Request());
                ipcServiceCpuComManager.sendCommand(new TelematicIpcSetting3Request());
                ipcServiceCpuComManager.sendCommand(new TelematicIpcSetting4Request());
                mUtil.setIsSendRequestAfterIgnOn(true);
                mUtil.setIsSendRequest2AfterIgnOn(true);
                mUtil.setIsSendRequest3AfterIgnOn(true);
                mUtil.setIsSendRequest4AfterIgnOn(true);
                break;

            case IpcServiceManagerConstants.VehicleModel.PROMASTER:
                ipcServiceCpuComManager.sendCommand(new TelematicsIpcSettingRequest());
                ipcServiceCpuComManager.sendCommand(new TelematicsIpcSetting2Request());
                ipcServiceCpuComManager.sendCommand(new TelematicIpcSetting3Request());
                mUtil.setIsSendRequestAfterIgnOn(true);
                mUtil.setIsSendRequest2AfterIgnOn(true);
                mUtil.setIsSendRequest3AfterIgnOn(true);
                break;
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25:
                ipcServiceCpuComManager.sendCommand(new TelematicsIpcSettingRequest());
                ipcServiceCpuComManager.sendCommand(new TelematicsIpcSettingRequestDt25());
                mUtil.setIsSendRequestAfterIgnOn(true);
                mUtil.setIsSendRequest2AfterIgnOn(true);
                break;
            default:
                break;
        }
    }

    /**
     * @brief Method to start timer for Mx
     */
    private void startTimerforMx() {
        for (int index = 0; index < mCallbacks.size(); index++) {
            mCallbacks.get(index).startTimer();
        }
    }

    /**
     * @brief Method to check the Display information
     * @param data : Data byte array.
     */
    private void notifyDisplayInfo(byte[] data) {
        entryLog();
        for (int index = 0; index < mCallbacks.size(); index++) {
            mCallbacks.get(index).notifyDisplayInfo(data);
        }
        exitLog();
    }

    /**
     * @brief Method to check the Display information
     * @param data : Data byte array.
     */
    private void checkSystemStateForClearNavigation(byte[] data) {
        entryLog();
        int systemStatus = data[IpcServiceManagerConstants.SYSTEM_STATE_INDEX_POSITION];
        mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                "systemStatus : " + systemStatus);

        if (isSystemStateWorkingForMxAndDuv(systemStatus)) {
            IpcServiceCpuComManager ipcServiceCpuComManager = IpcServiceCpuComManager.getInstance();

            mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                    "preparing clearNavigation command : ");
            TurnByTurnInformation mTurnByTurnInformation = new TurnByTurnInformation(
                    0, "0", 0, 0, 1);
            TurnByTurnInfoMessage mTurnByTurnInfoMessage = new TurnByTurnInfoMessage(
                    0, "", mTurnByTurnInformation);

            AbstractCommand telematicRequest = new DuvTelematicsNavigationRequest(
                    mTurnByTurnInfoMessage, true, true);
            ipcServiceCpuComManager.sendCommand(telematicRequest);

            mSystemStateStatus = false;
            mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                    "ClearNavigation command Send : ");

        } else {
            mSystemStateStatus = true;
            mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                    "System Status: ClearNavigation condition not met : ");
        }

        exitLog();
    }

    /**
     * @brief Method to check the Operation Mode
     * @param data : Data byte array.
     */
    private void checkWorkingStatus(byte[] data) {
        entryLog();
        IpcServiceCpuComManager ipcServiceCpuComManager = IpcServiceCpuComManager.getInstance();
        int operationModeStatus = data[IpcServiceManagerConstants.IGN_STATUS_INDEX_POSITION];

        int systemStatus = data[IpcServiceManagerConstants.SYSTEM_STATE_INDEX_POSITION];

        if (isSystemStateWorkingForRenegadeMca36And3376(systemStatus)) {
            mSystemStateStatus = true;
            byte actualInfo = IpcServiceManagerConstants.NavigationInfoCodeId.CLEAR_NAVIGATION;
            AbstractCommand telematicRequest = TelematicRequestProvider.Builder.getTelematicBuilder()
                    .setInfoCode(actualInfo)
                    .setmFirstMessage(null)
                    .setmSecondMessage(null)
                    .setmThirdMessage(null)
                    .build();
            ipcServiceCpuComManager.sendCommand(telematicRequest);
        } else {
            mSystemStateStatus = false;
        }
        if (isWorkingForToroAndStrada(systemStatus)) {
            mWorkingModeStatus = true;
        } else if (isWorkingForRenegadeAndToroMcaOr363And376(operationModeStatus)) {
            mWorkingModeStatus = true;
        } else if (isWorkingForBevOrDucatoOrPromaster(operationModeStatus)) {
            mWorkingModeStatus = true;
        } else if (isWorkingForTipo(operationModeStatus)) {
            mWorkingModeStatus = true;
        } else if (isWorkingForDjD2AndDt(operationModeStatus)) {
            mWorkingModeStatus = true;
        } else if (isWorkingForDsAndRu(operationModeStatus)) {
            mWorkingModeStatus = true;
        } else {
            mWorkingModeStatus = false;
        }

        mLogUtility.debug(IpcServiceManagerConstants.IPC_MESSAGE_PROCESSING_OPERATIONAL_MODE_STATUS,
                mWorkingModeStatus);
        mLogUtility.debug(IpcServiceManagerConstants.IPC_MESSAGE_PROCESSING_SYSTEM_STATE_STATUS,
                mSystemStateStatus);

        if (operationModeStatus != mPreviousOperationModeStatus) {
            notifyWorkingStatus(mWorkingModeStatus);
            mPreviousOperationModeStatus = operationModeStatus;
        } else {
            mLogUtility.debug(IpcServiceManagerConstants
                    .IPC_MESSAGE_PROCESSING_PREVIOUS_OPERATIONAL_STATUS_RECEIVED, operationModeStatus);
        }
        exitLog();
    }

    /**
     * @brief Method to check the Operation Mode for Renegade, ToroMCA, 363 and 376 Vehicle Model
     * @param operationModeStatus : Status int.
     */
    private boolean isWorkingForRenegadeAndToroMcaOr363And376(int operationModeStatus) {
        return ((mUtil.isVehicleToroMca() || mUtil.isVehicleRenegade() || mUtil.isVehicle376()
                || mUtil.isVehicle363() || mUtil.isVehicleRenegadeMca())
                && (operationModeStatus == IpcServiceManagerConstants.OperationModeStatus.IGNITION_ON
                || operationModeStatus == IpcServiceManagerConstants.OperationModeStatus.IGNITION_START
                || operationModeStatus == IpcServiceManagerConstants.OperationModeStatus.IGNITION_PRE_START
                || operationModeStatus == IpcServiceManagerConstants.OperationModeStatus.IGNITION_CRANKING
                || operationModeStatus == IpcServiceManagerConstants.OperationModeStatus.IGNITION_ON_ENGINE_ON));

    }

    /**
     * @brief Method to check the Operation Mode for 500BEV, Ducato and Promaster Vehicle Model
     * @param operationModeStatus : Status int.
     */
    private boolean isWorkingForBevOrDucatoOrPromaster(int operationModeStatus) {
        return ((mUtil.isVehicleBev() || mUtil.isVehicleDucato() || mUtil.isVehiclePromaster())
                && (operationModeStatus == IpcServiceManagerConstants.OperationModeStatus.IGNITION_ON
                || operationModeStatus == IpcServiceManagerConstants.OperationModeStatus.IGNITION_START
                || operationModeStatus == IpcServiceManagerConstants.OperationModeStatus
                .IGNITION_ON_ENGINE_ON));
    }

    /**
     * @brief Method to check the Operation Mode for Tipo Vehicle Model
     * @param operationModeStatus : Status int.
     */
    private boolean isWorkingForTipo(int operationModeStatus) {
        return ((mUtil.isVehicleTipo())
                && (operationModeStatus == IpcServiceManagerConstants.OperationModeStatus.IGNITION_ON
                || operationModeStatus == IpcServiceManagerConstants.OperationModeStatus.IGNITION_PRE_START
                || operationModeStatus == IpcServiceManagerConstants.OperationModeStatus.IGNITION_START
                || operationModeStatus == IpcServiceManagerConstants.OperationModeStatus.IGNITION_CRANKING
                || operationModeStatus == IpcServiceManagerConstants.OperationModeStatus
                .IGNITION_ON_ENGINE_ON));
    }


    /**
     * @brief Method to check the Operation Mode for toro and strada vehicle
     * @param operationModeStatus : Status int.
     */
    private boolean isWorkingForToroAndStrada(int operationModeStatus) {
        return ((mUtil.getVehicleModelName().equalsIgnoreCase(IpcServiceManagerConstants
                .VehicleModel.TORO)
                || mUtil.getVehicleModelName().equalsIgnoreCase(IpcServiceManagerConstants
                .VehicleModel.STRADA))
                && (operationModeStatus == IpcServiceManagerConstants.SystemStateStatus.FULL
                || operationModeStatus == IpcServiceManagerConstants.SystemStateStatus.IDLE));
    }

    /**
     * @brief Method to check the Operation Mode for DJ, DT and D2 vehicle
     * @param operationModeStatus : Status int.
     */
    private boolean isWorkingForDjD2AndDt(int operationModeStatus) {
        return ((mUtil.isVehicleDjD2() || mUtil.isVehicleDt())
                && (operationModeStatus == IpcServiceManagerConstants.PowerModeStatus.RUN
                || operationModeStatus == IpcServiceManagerConstants.PowerModeStatus.START));
    }

    /**
     * @brief Method to check the Operation Mode for DS and RU vehicle
     * @param operationModeStatus : Status int.
     */
    private boolean isWorkingForDsAndRu(int operationModeStatus) {
        return ((mUtil.isVehicleDs() || mUtil.isVehicleRu())
                && (operationModeStatus == IpcServiceManagerConstants.PowerModeStatus.RUN
                || operationModeStatus == IpcServiceManagerConstants.PowerModeStatus.START));
    }

    /**
     * @param systemState : Status int.
     * @brief Method to check the System State Mode 363, 376,521MCA
     */
    private boolean isSystemStateWorkingForRenegadeMca36And3376(int systemState) {
        return ((mUtil.getVehicleModelName().equalsIgnoreCase(IpcServiceManagerConstants
                .VehicleModel.VEHICLE_363)
                || mUtil.getVehicleModelName().equalsIgnoreCase(IpcServiceManagerConstants
                .VehicleModel.VEHICLE_376)
                || mUtil.getVehicleModelName().equalsIgnoreCase(IpcServiceManagerConstants
                .VehicleModel.RENEGADE_MCA))
                && (systemState != IpcServiceManagerConstants.SystemStateStatus.FULL));
    }

    /**
     * @param systemState : Status int.
     * @brief Method to check the System State Mode MX, DUV598
     */
    private boolean isSystemStateWorkingForMxAndDuv(int systemState) {
        return ((mUtil.getVehicleModelName().equalsIgnoreCase(IpcServiceManagerConstants
                .VehicleModel.MX)
                || mUtil.getVehicleModelName().equalsIgnoreCase(IpcServiceManagerConstants
                .VehicleModel.DUV598))
                && (systemState != IpcServiceManagerConstants.SystemStateStatus.FULL));
    }

    /**
     * @brief Method to check the Response.
     * @param data : Data byte array.
     */
    private void checkTelematicInfoResponse(byte[] data) {
        entryLog();
        int status = data[IpcServiceManagerConstants.TELEMATIC_INFO_STATUS_POSITION];
        mLogUtility.debug(IpcServiceManagerConstants.CPU_CUM_TELEMATIC_ACKNOWLEDGE_DATA, status);

        notifyStatus(status);
        exitLog();
    }

    /**
     * @brief Method to check the Operation Mode for vehicle line G.Cherokee
     * @param data : Data byte array.
     */
    private void checkWorkingStatusForWlAndMx(byte[] data) {
        entryLog();
        int operationModeStatus = (int) data[IpcServiceManagerConstants.IGN_STATUS_ZERO_INDEX_POSITION];
        if (operationModeStatus == IpcServiceManagerConstants.OperationModeStatusForCherokee.START
                || operationModeStatus == IpcServiceManagerConstants
                .OperationModeStatusForCherokee.RUN) {
            mWorkingModeStatus = true;
        } else {
            mWorkingModeStatus = false;
        }
        mLogUtility.debug(IpcServiceManagerConstants
                .IPC_MESSAGE_PROCESSING_OPERATIONAL_MODE_STATUS_CHEROKEE, mWorkingModeStatus);

        if ((mIgnStatus == IpcServiceManagerConstants.OperationModeStatus.IGNITION_ON
                || mIgnStatus == IpcServiceManagerConstants.OperationModeStatus.IGNITION_ON_ENGINE_ON)
                && mWorkingModeStatus && mUtil.getIsIgnStatusOff()) {

            sendStartupCmds();
        }

        if (operationModeStatus != mMxOperationModeStatus) {
            notifyWorkingStatus(mWorkingModeStatus);
            mMxOperationModeStatus = operationModeStatus;
        } else {
            mLogUtility.debug(IpcServiceManagerConstants
                    .IPC_MESSAGE_PROCESSING_PREVIOUS_OPERATIONAL_STATUS_RECEIVED, operationModeStatus);
        }
        exitLog();
    }

    /**
     * @brief Method to check the Operation Mode of Navigation for vehicle line G.Cherokee
     * @param data : Data byte array.
     */
    private void checkWorkingStatusOfNavigation(byte[] data) {
        entryLog();
        int operationModeStatus = data[IpcServiceManagerConstants.IGN_STATUS_ZERO_INDEX_POSITION];

        if (operationModeStatus == IpcServiceManagerConstants.OperationModeStatusForCherokee.RUN) {
            mRunningStatus = true;
        } else {
            mRunningStatus = false;
        }
        exitLog();
    }

    /**
     * @brief Method to check the Operation Mode of Navigation for vehicle line DJD2, DT, DS and RU
     * @param data : Data byte array.
     */
    private void checkWorkingStatusOfNavigationForDjD2DtDsRu(byte[] data) {
        entryLog();
        int operationModeStatus = data[IpcServiceManagerConstants.IGN_STATUS_ZERO_INDEX_POSITION];
        if (operationModeStatus == IpcServiceManagerConstants.OperationModeStatusForCherokee.RUN
                || operationModeStatus == IpcServiceManagerConstants.OperationModeStatusForCherokee.ACC) {
            mRunningStatus = true;
        } else {
            mRunningStatus = false;
        }
        notifyNavigationStatusOfDjD2Dt(mRunningStatus);
        exitLog();
    }

    /**
     * @brief Method to check the comfort enable act status for vehicle line G.Cherokee
     * @param data : Data byte array.
     */
    private void checkComfortEnableStatus(byte[] data) {
        entryLog();
        int comfortEnableActStatus = data[IpcServiceManagerConstants.IGN_STATUS_ZERO_INDEX_POSITION];

        if (comfortEnableActStatus == IpcServiceManagerConstants.ComfortEnableActStatus.ACTIVE) {
            mComfortEnableActStatus = true;
        } else {
            mComfortEnableActStatus = false;
        }
        exitLog();
    }

    /**
     * @brief Method to check the laneGuidance request
     */
    private void checkTbtAndLaneGuidanceRequest() {
        entryLog();

        switch (mUtil.getVehicleModelName()) {
            case IpcServiceManagerConstants.VehicleModel.MX:
            case IpcServiceManagerConstants.VehicleModel.DUV598:

                NavigationManager navigationManager = NavigationManager.getInstance();
                IpcServiceCpuComManager ipcServiceCpuComManager = IpcServiceCpuComManager.getInstance();

                mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                        "TurnByTurn Response received :");

                if (navigationManager.getTurnByTurnObject() != null) {
                    mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                            "sending Turn By Turn info after TBT response :");

                    ipcServiceCpuComManager.sendCommand(navigationManager.getTurnByTurnObject());
                    navigationManager.setTurnByTurnObject(null);
                } else if (navigationManager.getLaneGuidanceRequest() != null) {
                    mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                            "sending laneGuidance info after TBT response :");

                    ipcServiceCpuComManager.sendCommand(navigationManager.getLaneGuidanceRequest());
                    navigationManager.setLaneGuidanceRequest(null);
                } else {
                    mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                            "Not Processed");
                }

                mUtil.notifyTurnByTurnProcessingStatus(false);


                break;
            default:
                mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_REPITION,
                        "laneguidance unsupported carline :");
                break;
        }

        exitLog();
    }

    /**
     * @brief Method to provide running status.
     * @return Current running status
     */
    public boolean getRunningStatus() {
        return mRunningStatus;
    }

    /**
     * @brief Method to provide running status.
     * @return Current running status
     */
    public boolean getNavigationWorkingStatusForDjD2Dt() {
        return mRunningStatus;
    }

    /**
     * @brief Method to provide working status for vehicle model Cherokee.
     * @return Current running status
     */
    public boolean getNavigationWorkingStatusForCherokee() {
        return mRunningStatus || mComfortEnableActStatus;
    }

    /**
     * @brief Method to provide comfort enable act.
     * @return Status of comfort enable act.
     */
    public boolean getComfortEnableActStatusForCherokee() {
        return mComfortEnableActStatus;
    }

    /**
     * @brief Method to provide working mode status.
     * @return Status of working mode.
     */
    public boolean getWorkingModeStatus() {
        return mWorkingModeStatus;
    }

    /**
     * @return Status of working mode.
     * @brief Method to provide working mode status.
     */
    public boolean getSystemState() {
        return mSystemStateStatus;
    }

    /**
     * @brief Method to provide working mode status.
     * @return Status of working mode.
     */
    public boolean getWorkingStatusOfPhoneForCherokee() {
        boolean workingStatus = false;
        if (mWorkingModeStatus || mComfortEnableActStatus) {
            workingStatus = true;
            mLogUtility.info(IpcServiceManagerConstants.PHONE_WORKING_STATUS_FOR_CHEROKEE,
                    "Working status for phone : " + workingStatus);
        }
        return workingStatus;
    }

    /**
     * @brief Method to notify status.
     * @param status : Current status.
     */
    private void notifyStatus(int status) {
        entryLog();
        for (int index = 0; index < mCallbacks.size(); index++) {
            mCallbacks.get(index).notifyStatus(status);
        }
        exitLog();
    }

    /**
     * @brief Method to provide working status.
     * @param workingStatus Current working status.
     */
    private void notifyWorkingStatus(boolean workingStatus) {
        for (int index = 0; index < mCallbacks.size(); index++) {
            mCallbacks.get(index).notifyWorkingStatus(workingStatus);
        }
    }

    /**
     * @brief Method to provide working status.
     * @param workingStatus Current working status.
     */
    private void notifyNavigationStatusOfDjD2Dt(boolean workingStatus) {
        for (int index = 0; index < mCallbacks.size(); index++) {
            mCallbacks.get(index).notifyNavigationStatus(workingStatus);
        }
    }

    /**
     * @brief method notify all data.
     * @param kind : kind
     * @param data : CpuCom data.
     */
    private void notifyAllData(int kind, byte[] data) {
        for (int index = 0; index < mCallbacks.size(); index++) {
            mCallbacks.get(index).notifyAllData(kind, data);
        }

    }

    /**
     * @brief method to reset values.
     */
    public void reset() {
        mWorkingModeStatus = false;
        mSystemStateStatus = false;
        mRunningStatus = false;
        mComfortEnableActStatus = false;
    }
}
