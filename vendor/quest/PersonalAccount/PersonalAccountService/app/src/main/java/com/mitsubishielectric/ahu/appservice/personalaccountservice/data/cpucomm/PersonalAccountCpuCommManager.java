/**
 * @file        PersonalAccountCpuCommManager.java
 * @brief       This PersonalAccountCpuCommManager class is receive responses from vcpu.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ACTIVE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ACTIVE_REQUEST;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_NINE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DELAY_BEFORE_TASK_EXECUTION_FOR_NOT_PRESSED;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.IN_ACTIVE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.NOTIFY_DEFAULT_ACTION_RESPONSE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.NOTIFY_DRIVER_ACTION_RESPONSE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.NOTIFY_PASSENGER_ACTION_RESPONSE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.NOTIFY_RECALL_RESPONSE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.NOT_ACTIVE_REQUEST;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.STARTING_INDEX_ZERO;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountCpuCommands;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.command.PersonalAccountDataChangeRequest;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.command.PersonalAccountProfileManagementRequest;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.command.RecallDriverDataRequest;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.command.RecallDriverDataResponse;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountVehicleConfigManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Timer;
import java.util.TimerTask;


public class PersonalAccountCpuCommManager implements ICpuCommunicationManager {

    private static PersonalAccountCpuCommManager sPersonalAccountCpuCommManager = null;
    /**
     * Member to hold the listeners of IVehicleCpuComServiceListener.
     */
    private ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
            new ArrayList<>();
    private boolean mCpuServiceConnected;

    /**
     * Instance of Timer for memory call timer for not pressed state.
     */
    private Timer mMemoryCallTimerForNotPressed;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility
            .getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);


    private ICpuComServiceListener mCpuComServiceListener = new ICpuComServiceListener.Stub() {
        @Override
        public void onReceiveCmd(CpuCommand cpuCommand) throws RemoteException {
            int subCommand = cpuCommand.subCmd;
            byte[] data = cpuCommand.data;

            if (data != null) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_CPU_COMM_MANAGER_ON_RECEIVE_CMD_SUB_COMMAND, subCommand);
                switch (subCommand) {
                    case NOTIFY_RECALL_RESPONSE:
                        notifyRecallResponse(data[DATA_VALUE_ZERO]);
                        break;
                    case NOTIFY_PASSENGER_ACTION_RESPONSE:
                        notifyPassengerActionResponse(data);
                        break;
                    case NOTIFY_DRIVER_ACTION_RESPONSE:
                        notifyDriverActionResponse(data);
                        break;
                    case NOTIFY_DEFAULT_ACTION_RESPONSE:
                        //for future process
                        break;
                    case PersonalAccountCpuCommands.SUB_CMD_BATTERY_RESET_RESPONSE:
                        notifyBatteryRemovalStatus(data);
                        break;
                    default:
                        break;

                }
            }
        }
    };



    /**
     * Member variable to store instance of Cpu Com Service Error Listener.
     */
    private ICpuComServiceErrorListener mCpuComServiceErrorListener = new ICpuComServiceErrorListener.Stub() {
        @Override
        public void onError(int i, CpuCommand cpuCommand) throws RemoteException {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_CPU_COMM_MANAGER_SERVICE_ERROR_LISTNER_ERROR);
        }
    };


    /**
     * @param data     : hard key response from vehicle
     * @param carModel : car model
     */
    private void notifyPersonalAccountDataChangeResponse(byte[] data, int carModel) {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_CPU_COMM_MANAGER_NOTI_PA_DATA_CHANGE_RES_MODEL, carModel);
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_CPU_COMM_MANAGER_NOTI_PA_DATA_CHANGE_RES_DATA, Arrays.toString(data));
        if (mPersonalAccountCpuComServiceListeners != null) {
            for (int i = 0; i < mPersonalAccountCpuComServiceListeners.size(); i++) {
                mPersonalAccountCpuComServiceListeners.get(i).clearRestoreClearPersonalDataFlag();
                if (carModel == PersonalAccountConstants.NON_WL_DEVICES_FOR_TELEMATICS
                        && data.length > PersonalAccountServiceConstants.MIN_DATA_CLEAR_RESTORE) {
                    boolean isPNetArchitecture = PersonalAccountVehicleConfigManager
                            .getInstance().isPNetArchitecture();
                    if (data.length > PersonalAccountServiceConstants.MAX_DATA_CLEAR_RESTORE
                            && data[5] == ACTIVE) {
                        mPersonalAccountCpuComServiceListeners.get(i).notifyClearRestoreNonReceptionStatus(carModel);
                    } else if (data[1] == ACTIVE) {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_CLEAR_PERSONAL_DATA_NON_WL_COMMAND_RECIEVE);
                        if (!isPNetArchitecture && data[0] == PersonalAccountServiceConstants.ACK_KO) {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_CPU_COMM_MANAGER_CLEAR_PERSONAL_DATA_TELEMATIC_ERROR_NON_WL);
                            //ACK_KO
                            mPersonalAccountCpuComServiceListeners.get(i).notifyTelematicErrorStatus(
                                    PersonalAccountServiceConstants.CLEAR_PERSONAL_DATA, carModel);
                        } else if (isPNetArchitecture || data[0] == PersonalAccountServiceConstants.ACK_OK) {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_CPU_COMM_MANAGER_CLEAR_PERSONAL_DATA_NON_WL, DATA_VALUE_NINE);
                            //ClearPersonalData, reset request is send after HMI APP RTN.
                            //clear personal account data not applicable at this point
                            /*mPersonalAccountCpuComServiceListeners.get(i)
                                    .processTimeHandlerForClearPersonalData(carModel);*/
                        } else {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_CPU_COMM_MANAGER_CAN35_CLEAR_PERSONAL_DATA_NO_ACK);
                        }
                    } else if (data[4] == ACTIVE) {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_RESTORE_DEFAULT_SETTINGS_NON_WL_COMMAND_RECIEVE);
                        if (!isPNetArchitecture && data[0] == PersonalAccountServiceConstants.ACK_KO) {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_CPU_COMM_MANAGER_RESTORE_DEFAULT_SETTING_TELEMATIC_ERROR_NON_WL);
                            //ACK_KO
                            mPersonalAccountCpuComServiceListeners.get(i).notifyTelematicErrorStatus(
                                    PersonalAccountServiceConstants.RESTORE_DEFAULT_SETTING, carModel);
                        } else if (isPNetArchitecture || data[0] == PersonalAccountServiceConstants.ACK_OK) {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_CPU_COMM_MANAGER_RESTORE_DEFAULT_SETTING_NON_WL);
                            //RestoreDefaultSetting
                            mPersonalAccountCpuComServiceListeners.get(i)
                                    .notifyRestoreDefaultSettingResponse(carModel);
                            sendResetForClearRestore();
                        } else {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_CPU_COMM_MANAGER_CAN35_RESTORE_SETTINGS_NO_ACK);
                        }
                    } else {
                        mLogUtility.warn(PersonalAccountLogUtilityConstants
                                .PA_CPU_COMM_MANAGER_CLEAR_OTHERS);
                    }
                } else if (carModel == PersonalAccountConstants.VehicleModel.G_CHEROKEE
                        && data.length > PersonalAccountServiceConstants.MAX_DATA_CLEAR_RESTORE) {
                    if (data[5] == ACTIVE) {
                        mPersonalAccountCpuComServiceListeners.get(i).notifyClearRestoreNonReceptionStatus(carModel);
                    } else if (data[2] == ACTIVE) {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_CLEAR_PERSONAL_DATA_WL_COMMAND_RECIEVE);
                        if (data[4] == PersonalAccountServiceConstants.ACK_KO) {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_CPU_COMM_MANAGER_CLEAR_PERSONAL_DATA_TELEMATIC_ERROR_WL);
                            //ACK_KO
                            mPersonalAccountCpuComServiceListeners.get(i).notifyTelematicErrorStatus(
                                    PersonalAccountServiceConstants.CLEAR_PERSONAL_DATA, carModel);
                        } else if (data[4] == PersonalAccountServiceConstants.ACK_OK) {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_CPU_COMM_MANAGER_CLEAR_PERSONAL_DATA_WL, DATA_VALUE_NINE);
                            //ClearPersonalData
                            //clear personal account data not applicable at this point
                            /*mPersonalAccountCpuComServiceListeners.get(i)
                                    .processTimeHandlerForClearPersonalData(carModel);*/
                        } else {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_CPU_COMM_MANAGER_CLEAR_PERSONAL_DATA_WL_NO_ACK);
                        }
                    } else if (data[3] == ACTIVE) {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_RESTORE_DEFAULT_SETTINGS_WL_COMMAND_RECIEVE);
                        if (data[4] == PersonalAccountServiceConstants.ACK_KO) {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_CPU_COMM_MANAGER_RESTORE_DEFAULT_SETTING_TELEMATIC_ERROR_WL);
                            //ACK_KO
                            mPersonalAccountCpuComServiceListeners.get(i).notifyTelematicErrorStatus(
                                    PersonalAccountServiceConstants.RESTORE_DEFAULT_SETTING, carModel);
                        } else if (data[4] == PersonalAccountServiceConstants.ACK_OK) {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_CPU_COMM_MANAGER_RESTORE_DEFAULT_SETTING_WL);
                            //RestoreDefaultSetting
                            mPersonalAccountCpuComServiceListeners.get(i)
                                    .notifyRestoreDefaultSettingResponseWl();
                        } else {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_CPU_COMM_MANAGER_RESTORE_SETTINGS_WL_NO_ACK);
                        }
                    } else {
                        mLogUtility.warn(PersonalAccountLogUtilityConstants
                                .PA_CPU_COMM_MANAGER_CLEAR_OTHERS);
                    }
                } else {
                    mLogUtility.warn(PersonalAccountLogUtilityConstants
                            .PA_CPU_COMM_MANAGER_OTHERS);
                }
            }
        }
    }

    /**
     * @param data : hard key response from vehicle
     */
    private void notifyDriverActionResponse(byte[] data) {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_CPU_COMM_MANAGER_NOTIFY_DRIVER_ACTION_RESPONSE_ENTRY);
        if (mPersonalAccountCpuComServiceListeners != null) {
            for (int i = 0; i < mPersonalAccountCpuComServiceListeners.size(); i++) {
                mPersonalAccountCpuComServiceListeners.get(i).notifyDriverActionResponse(data);
            }
        }
    }

    /**
     *
     * @param data : response of passenger action
     */
    private void notifyPassengerActionResponse(byte[] data) {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_CPU_COMM_MANAGER_NOTIFY_PASSENGER_ACTION_RESPONSE_ENTRY);
        if (mPersonalAccountCpuComServiceListeners != null) {
            for (int i = 0; i < mPersonalAccountCpuComServiceListeners.size(); i++) {
                mPersonalAccountCpuComServiceListeners.get(i).notifyPassengerActionResponse(data);
            }
        }
    }

    /**
     *
     * @param data : response from vcpu
     */
    private void notifyRecallResponse(byte data) {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_CPU_COMM_MANAGER_NOTIFY_RECALL_RESPONSE_ENTRY);
        if (mPersonalAccountCpuComServiceListeners != null) {
            for (int i = 0; i < mPersonalAccountCpuComServiceListeners.size(); i++) {
                mPersonalAccountCpuComServiceListeners.get(i).notifyDriverRecallResponse(Byte.toUnsignedInt(data));
            }
        }
    }

    /**
     * @param data : battery removal status
     */
    private void notifyBatteryRemovalStatus(byte[] data) {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_CPU_COMM_MANAGER_NOTIFY_BATTERY_REMOVAL);
        if (mPersonalAccountCpuComServiceListeners != null && data != null && data.length > 0) {
            for (int i = 0; i < mPersonalAccountCpuComServiceListeners.size(); i++) {
                mPersonalAccountCpuComServiceListeners.get(i).notifyBatteryRemovalStatus(data[STARTING_INDEX_ZERO]);
            }
        }
    }


    /**
     *
     * @return Instance of PersonalAccountCpuCommManager
     */
    public static PersonalAccountCpuCommManager getInstance() {
        if (sPersonalAccountCpuCommManager == null) {
            sPersonalAccountCpuCommManager = new PersonalAccountCpuCommManager();
        }
        return sPersonalAccountCpuCommManager;
    }




    @Override
    public void startSubcription(IBinder cpuComManagerBinder) {
        CpuComManager.setBinder(cpuComManagerBinder);

        if (CpuComManager.getInstance() != null) {
            mCpuServiceConnected = true;
            CpuComManager.getInstance().subscribeCB(getDriverCommand(), mCpuComServiceListener);
            int vehicleModel = PersonalAccountVehicleConfigManager.getInstance()
                    .getVehicleModelString();
            if (vehicleModel == PersonalAccountConstants.VehicleModel.G_CHEROKEE) {
                CpuComManager.getInstance().subscribeCB(getPassengerCommand(), mCpuComServiceListener);
            }
            CpuComManager.getInstance().subscribeCB(getDriverRecallResponse(), mCpuComServiceListener);
            CpuComManager.getInstance().subscribeCB(getBatteryResetResponseCommand(), mCpuComServiceListener);
            CpuComManager.getInstance().subscribeErrorCB(mCpuComServiceErrorListener);
        } else {
            mCpuServiceConnected = false;
        }
    }

    private RecallDriverDataResponse getDriverRecallResponse() {
        return new RecallDriverDataResponse();
    }

    @Override
    public void sendCommand(CpuCommand cmd) {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_CPU_COMM_MANAGER_SEND_COMMAND_ENTRY);
        if (CpuComManager.getInstance() != null && isCpuServiceConnected()) {
            if (cmd != null) {
                if (!PersonalAccountManager.getAccountManagerInstance().getOnAppStopStatus()) {
                    CpuComManager.getInstance().sendCmd(cmd);
                }
            } else {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_CPU_COMM_MANAGER_SEND_COMMAND_INVALID);

            }
        } else {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_CPU_COMM_MANAGER_SEND_COMMAND_INSTANCE_NULL);
        }
    }


    /**
     *
     * @param cpuComServiceListener : Instance of ICpuComServiceListener.
     */
    @Override
    public void subscribeVehicleCpuComListener(IPersonalAccountCpuComServiceListener cpuComServiceListener) {
        if (mPersonalAccountCpuComServiceListeners != null && cpuComServiceListener != null) {
            mPersonalAccountCpuComServiceListeners.add(cpuComServiceListener);
        } else {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_CPU_COMM_MANAGER_SUBSCRIBE_VEHICLE_CPUCOM_LISTNER_NULL);
        }
    }

    @Override
    public void getMemorySeatNotification() {
        // Notification feature not available
    }

    /**
     * @brief Interface to get Notification related to Memory Seat from CpuComService.
     * @param seatPosData : seat position
     */
    @Override
    public void sendMemorySeatActivationRequest(int seatPosData) {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_CPU_COMM_MANAGER_SEND_MEMORY_SEAT_ACTIVATION_REQUEST_SEATPOSDATA, seatPosData);
        sendCommand(new RecallDriverDataRequest(seatPosData));
        if (seatPosData != DATA_VALUE_ZERO) {
            timerForMemorySeatNotPressed();
        }
    }

    /**
     * @brief method to start timer for sending memory seat not pressed signal
     */
    public void timerForMemorySeatNotPressed() {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_CPU_COMM_MANAGER_TIMER_FOR_MEMORY_SEAT_NOT_PRESSED, "entering timer");
        if (mMemoryCallTimerForNotPressed == null) {
            mMemoryCallTimerForNotPressed = new Timer();
            mMemoryCallTimerForNotPressed.schedule(new TimerTask() {
                @Override
                public void run() {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_CPU_COMM_MANAGER_TIMER_FOR_MEMORY_SEAT_NOT_PRESSED, "inside run");
                    sendCommand(new RecallDriverDataRequest(DATA_VALUE_ZERO));
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_CPU_COMM_MANAGER_TIMER_FOR_MEMORY_SEAT_NOT_PRESSED, "after send command");
                    cancelTimerMemorySeatNotPressed();
                }
            }, DELAY_BEFORE_TASK_EXECUTION_FOR_NOT_PRESSED);
        }
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_CPU_COMM_MANAGER_TIMER_FOR_MEMORY_SEAT_NOT_PRESSED, "outside run");
    }

    /**
     * @brief method to cancel timer
     */
    public int cancelTimerMemorySeatNotPressed() {
        int count = DATA_VALUE_ZERO;
        if (mMemoryCallTimerForNotPressed != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_TIMER_HANDLER_CLEAR_CANCEL_TIMER);
            mMemoryCallTimerForNotPressed.cancel();
            count = mMemoryCallTimerForNotPressed.purge();
            mMemoryCallTimerForNotPressed = null;
        }
        return count;
    }

    @Override
    public void sendClearPersonalDataReq() {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CLEAR_PERSONAL_DATA);
        sendCommand(new PersonalAccountDataChangeRequest(PersonalAccountServiceConstants.CLEAR_PERSONAL_DATA,
                getGeolocationValue(VehicleFuncServiceManager.getInstance().getGeoLocation())));
    }

    /**
     * Method to get geolocation value
     * @param geolocationValue geolocationValue 0 or 1
     * @return Active or not active signal for geolocationValue
     */
    private int getGeolocationValue(int geolocationValue) {
        int geolocationReturnValue = NOT_ACTIVE_REQUEST;
        switch (geolocationValue) {
            case IN_ACTIVE:
                geolocationReturnValue = ACTIVE_REQUEST;
                break;

            case ACTIVE:
                geolocationReturnValue = NOT_ACTIVE_REQUEST;
                break;
            default:
                break;
        }
        return geolocationReturnValue;
    }

    @Override
    public void sendResetForClearRestore() {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_CPU_COMM_MANAGER_SEND_CLEAR_RESTORE_ENTRY);
        sendCommand(new PersonalAccountDataChangeRequest(PersonalAccountServiceConstants.RESET_CLEAR_RESTORE,
                getGeolocationValue(VehicleFuncServiceManager.getInstance().getGeoLocation())));

    }

    @Override
    public void sendRestoreSettingstoDefaultReq() {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_RESTORE_DEFAULT_SETTINGS);
        sendCommand(new PersonalAccountDataChangeRequest(PersonalAccountServiceConstants.RESTORE_DEFAULT_SETTING,
                getGeolocationValue(VehicleFuncServiceManager.getInstance().getGeoLocation())));
    }

    /**
     * @brief Send the Profile Account management request.
     * @param operation : Operation type
     * @param value : value
     */
    @Override
    public void sendPersonalAccountProfileManagementReq(int operation, int value) {
        int vehicleModel = PersonalAccountVehicleConfigManager.getInstance()
                .getVehicleModelString();
        if (vehicleModel == PersonalAccountConstants.VehicleModel.BEV
                || vehicleModel == PersonalAccountConstants.VehicleModel.COMPASS
                || vehicleModel == PersonalAccountConstants.VehicleModel.G_CHEROKEE
                || vehicleModel == PersonalAccountConstants.VehicleModel.PRO_MASTER
                || vehicleModel == PersonalAccountConstants.VehicleModel.DT25) {
            sendCommand(new PersonalAccountProfileManagementRequest(operation, value, vehicleModel));
        }
    }

    /**
     * @brief Clear the listeners from list.
     */
    @Override
    public void clearVehicleCpuComListener() {
        if (mPersonalAccountCpuComServiceListeners != null) {
            mPersonalAccountCpuComServiceListeners.clear();
        } else {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_CPU_COM_MANAGER_CLEAR_VEHICLE_CPUCOM_LISTNER_NULL);
        }
    }

    @Override
    public void sendBatteryResetReq() {
        sendCommand(new PersonalAccountBatteryResetCommand());
    }

    /**
     *
     * @return CpuCommand for driver
     */
    public CpuCommand getDriverCommand() {
        return new IDriverCommand();
    }

    /**
     *
     * @return CpuCommand for PersonalAccountDataChange
     */
    public CpuCommand getPersonalAccountDataChangeCommand() {
        return new IPersonalAccountDataChangeCommand();
    }

    /**
     *
     * @return CpuCommand for PersonalAccountProfileManagement
     */
    public CpuCommand getPersonalAccountProfileManagementCommand() {
        return new IPersonalAccountProfileManagementCommand();
    }

    /**
     *
     * @return CpuCommand for BatteryReset
     */
    public CpuCommand getBatteryResetResponseCommand() {
        return new PersonalAccountBatteryResetResponseCommand();
    }

    /**
     *
     * @return CpuCommand for PersonalAccountDataChange for WL
     */
    public CpuCommand getPersonalAccountDataChangeCommandWl() {
        return new IPersonalAccountDataChangeCommandWl();
    }

    /**
     *
     * @return CpuCommand for passenger
     */
    public CpuCommand getPassengerCommand() {
        return new IPassengerCommand();
    }

    /**
     * @brief method return cpu service connection status
     * @return mCpuServiceConnected return the cpu service connected status
     */
    private boolean isCpuServiceConnected() {
        return mCpuServiceConnected;
    }
}
