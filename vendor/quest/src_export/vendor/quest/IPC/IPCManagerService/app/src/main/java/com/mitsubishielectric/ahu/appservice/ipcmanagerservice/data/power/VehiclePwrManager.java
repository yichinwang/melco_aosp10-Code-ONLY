/**
 * @file VehiclePwrManager.java
 * @brief VehiclePwrManager contains functionality to communicate
 *        between IpcManagerService service and other applications.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.power;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestQueueManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcCpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief This class format Navigation request object for V-CPU .
 */
public class VehiclePwrManager implements IVehiclePwrManager {

    /**
     * Member variable to hold the static instance of VehiclePwrManager.
     */
    private static VehiclePwrManager sVehiclePwrManager;

    /**
     * Instance for String Tag.
     */
    private static final String TAG = "VehiclePowerService";

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member to hold the listeners of IVehiclePwrServiceListener.
     */
    private ArrayList<IVehiclePwrServiceListener> mVehiclePwrServiceListener = new ArrayList<>();

    /**
     * Member variable to hold the instance of Power Service
     */
    private IVehiclePowerServiceListener mVehiclePowerServiceListener = new IVehiclePowerServiceListener.Stub() {
        @Override
        public void onAppStart() throws RemoteException {
            entryLog();
            notifyStartComplete();
            notifyVehiclePwrServiceListener(IpcManagerConstants
                    .VehiclePwrNotifyConstants.APP_START);
            exitLog();
        }

        @Override
        public void onAppRestart() throws RemoteException {
            entryLog();
            try {
                VehiclePowerServiceManager.getInstance().restartCompleteApp(IpcManagerConstants.ServiceInfo.CLASS_NAME);
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("App restart exception", remoteException);
            }
            notifyVehiclePwrServiceListener(IpcManagerConstants
                    .VehiclePwrNotifyConstants.APP_RESTART);
            exitLog();
        }

        @Override
        public void onAppStop() throws RemoteException {
            entryLog();
            stopProcessingComplete();
            notifyVehiclePwrServiceListener(IpcManagerConstants
                    .VehiclePwrNotifyConstants.APP_STOP);
            exitLog();
        }

        @Override
        public void onAppResume() throws RemoteException {
            entryLog();
            try {
                VehiclePowerServiceManager.getInstance().resumeCompleteApp(IpcManagerConstants.ServiceInfo.CLASS_NAME);
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("App resume exception", remoteException);
            }
            notifyVehiclePwrServiceListener(IpcManagerConstants
                    .VehiclePwrNotifyConstants.APP_RESUME);
            exitLog();
        }


        /**
         * @brief Method to notify service start completion
         */
        private void notifyStartComplete() {
            entryLog();
            if (VehiclePowerServiceManager.getInstance() != null) {
                try {
                    VehiclePowerServiceManager.getInstance()
                            .startComplete(IpcManagerConstants.ServiceInfo.CLASS_NAME);
                    mLogUtility.debug(IpcServiceManagerConstants
                                    .IPC_VEHICLE_POWER_MANAGER_STARTED,
                            "notifyStartComplete done");
                } catch (RemoteException e) {
                    TraceLog.exceptionLog(
                            "Remote Exception while sending to notifyStartComplete", e);
                    mLogUtility.error(IpcServiceManagerConstants
                                    .VEHICLE_POWER_MANAGER_SUBSCRIPTION_FAILED,
                            "Remote Exception while sending to notifyStartComplete");
                }
            }
            exitLog();
        }

        /**
         * @brief Method to notify app process completion.
         */
        private void stopProcessingComplete() {
            entryLog();
            try {
                if (VehiclePowerServiceManager.getInstance() != null) {
                    VehiclePowerServiceManager.getInstance()
                            .stopCompleteApp(IpcManagerConstants.ServiceInfo.CLASS_NAME);
                } else {
                    mLogUtility.info(IpcServiceManagerConstants
                                    .VEHICLE_POWER_MANAGER_INSTANTIATION_FAILED,
                            "VehiclePowerServiceManager.getInstance() is null");
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(
                        "Remote Exception while sending to stopProcessingComplete",
                        remoteException);
                mLogUtility.error(IpcServiceManagerConstants
                                .VEHICLE_POWER_MANAGER_SUBSCRIPTION_FAILED,
                        "Remote Exception while sending to stopProcessingComplete");
            }
            exitLog();
        }

        private void notifyVehiclePwrServiceListener(int notifyConstant) {
            entryLog();
            mLogUtility.debug(IpcServiceManagerConstants.VEHICLE_PWR_SERVICE_LISTER_VALUE, notifyConstant);
            switch (notifyConstant) {
                case IpcManagerConstants.VehiclePwrNotifyConstants.APP_START:
                    for (int index = IpcManagerConstants.DEFAULT_INT_VALUE;
                         index < mVehiclePwrServiceListener.size(); index++) {
                        mVehiclePwrServiceListener.get(index).notifyAppStart();
                    }
                    startQueueAndVcpuCommunication();
                    break;
                case IpcManagerConstants.VehiclePwrNotifyConstants.APP_RESTART:
                    for (int index = IpcManagerConstants.DEFAULT_INT_VALUE;
                         index < mVehiclePwrServiceListener.size(); index++) {
                        mVehiclePwrServiceListener.get(index).notifyAppRestart();
                    }
                    startQueueAndVcpuCommunication();
                    break;
                case IpcManagerConstants.VehiclePwrNotifyConstants.APP_STOP:
                    for (int index = IpcManagerConstants.DEFAULT_INT_VALUE;
                         index < mVehiclePwrServiceListener.size(); index++) {
                        mVehiclePwrServiceListener.get(index).notifyAppStop();
                    }
                    clearQueueAndVcpuCommunication();
                    break;
                case IpcManagerConstants.VehiclePwrNotifyConstants.APP_RESUME:
                    for (int index = IpcManagerConstants.DEFAULT_INT_VALUE;
                         index < mVehiclePwrServiceListener.size(); index++) {
                        mVehiclePwrServiceListener.get(index).notifyAppResume();
                    }
                    startQueueAndVcpuCommunication();
                    break;
                default:
                    mLogUtility.debug(IpcServiceManagerConstants.IPC_MANAGER_NOTIFY_VEHICLE_PWR_LISTENER);
                    break;
            }
            exitLog();
        }

        /**
         * @brief Method to start the queue from Request Queue manager and VCPU communication.
         */
        private void startQueueAndVcpuCommunication() {
            entryLog();
            Util.getInstance().getMessageProcessorInstance().startVcpuCommunication();
            mLogUtility.debug(IpcServiceManagerConstants.IPC_APP_RESUME_RECEIVED_VCPU_COM_STARTED);
            exitLog();
        }

        /**
         * @brief Method to clear the queue from Request Queue manager.
         */
        private void clearQueueAndVcpuCommunication() {
            entryLog();
            RequestQueueManager.getInstance().clearTheQueue();
            Util.getInstance().getMessageProcessorInstance().clearVcpuCommunication();
            IpcCpuComServiceListener.getInstance().reset();
            mLogUtility.debug(IpcServiceManagerConstants.IPC_APP_STOP_RECEIVED_CLEAR_QUEUE);
            exitLog();
        }
    };

    /**
     * Default instance
     */
    private VehiclePwrManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get static instance of VehiclePwrManager.
     * @return VehiclePwrManager : Instance of VehiclePwrManager.
     */
    public static VehiclePwrManager getInstance() {
        entryLog();
        if (sVehiclePwrManager == null) {
            sVehiclePwrManager = new VehiclePwrManager();
        }
        exitLog();
        return sVehiclePwrManager;
    }

    /**
     * @brief Method to set binder of VehiclePowerService.
     * @param binder : VehiclePowerService binder
     */
    @Override
    public void setVehiclePowerServiceBinder(IBinder binder) {
        entryLog();
        if (binder != null) {
            VehiclePowerServiceManager.setBinder(binder);
            subscribeService();
        } else {
            mLogUtility.info(IpcServiceManagerConstants
                            .VEHICLE_POWER_MANAGER_BINDING_FAILED,
                    "VehiclePowerService binding failed.");
        }
        exitLog();
    }

    /**
     * @brief Method to subscribe for Vehicle Power Service Listener
     */
    private void subscribeService() {
        entryLog();
        try {
            if (VehiclePowerServiceManager.getInstance() != null) {
                VehiclePowerServiceManager.getInstance().subscribeApp(mVehiclePowerServiceListener,
                        IpcManagerConstants.ServiceInfo.CLASS_NAME);
            } else {
                mLogUtility.info(IpcServiceManagerConstants
                        .VEHICLE_POWER_MANAGER_INSTANTIATION_FAILED);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("Remote Exception while subscribing to VehiclePowerService",
                    remoteException);
            mLogUtility.error(IpcServiceManagerConstants
                            .VEHICLE_POWER_MANAGER_SUBSCRIPTION_FAILED,
                    "Remote Exception while subscribing to VehiclePowerService");
        }
        exitLog();
    }

    /**
     * @brief Method to subscribe for the notification related to VehiclePwrManager.
     * @param vehiclePwrServiceListener : Instance of IVehiclePwrServiceListener.
     */
    @Override
    public void subscribeVehiclePwrManager(IVehiclePwrServiceListener vehiclePwrServiceListener) {
        entryLog();
        if (vehiclePwrServiceListener != null && !mVehiclePwrServiceListener.contains(vehiclePwrServiceListener)) {
            mVehiclePwrServiceListener.add(vehiclePwrServiceListener);
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.IPC_MANAGER_SERVICE_NULL_SUBSCRIBE_PWR_SRV_LISTENER);
        }
        exitLog();
    }

}
