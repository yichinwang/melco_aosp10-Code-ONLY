/**
 * @file       PhoneDisplayManager.java
 * @brief      PhoneDisplayManager provide the interface to the IPCMangerService
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcServiceCpuComManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.power.IVehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.power.IVehiclePwrServiceListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.DisplayInformation;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IIpcDisplayListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @breif Class to handle phone details management.
 */
public class PhoneDisplayManager {

    /**
     * Instance of the class .
     */
    private static PhoneDisplayManager sPhoneDisplayManager;

    /**
     * Member variable to store instance of IpcServiceCpuComManager.
     */
    private IpcServiceCpuComManager mIpcServiceCpuComManager;

    /**
     * Variable contains reference of VehiclePwrManager.
     */
    private IVehiclePwrManager mVehiclePwrManager;

    /**
     * @biref Instance of the Listener list.
     */
    private ArrayList<IIpcDisplayListener> mListenerList;

    /**
     * @biref Instance of the DisplayInformation.
     */
    private DisplayInformation mDisplayInformation;

    /**
     * Instance of logdog initialization.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of IVehiclePwrServiceListener.
     */
    private IVehiclePwrServiceListener mVehiclePwrServiceListener = new IVehiclePwrServiceListener() {
        /**
         * @brief Interface to notify App Start notification.
         */
        @Override
        public void notifyAppStart() {
            entryLog();
            mIpcServiceCpuComManager.getDisplayInformation();
            exitLog();
        }

        /**
         * @brief Interface to notify App Restart notification.
         */
        @Override
        public void notifyAppRestart() {
            entryLog();
            mIpcServiceCpuComManager.getDisplayInformation();
            exitLog();
        }

        /**
         * @brief Interface to notify App Stop notification.
         */
        @Override
        public void notifyAppStop() {
            entryLog();
            exitLog();
        }

        /**
         * @brief Interface to notify App Resume notification.
         */
        @Override
        public void notifyAppResume() {
            entryLog();
            mIpcServiceCpuComManager.getDisplayInformation();
            exitLog();
        }
    };

    /**
     * @brief Default constructor.
     */
    private PhoneDisplayManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
        mListenerList = new ArrayList<>();
        mIpcServiceCpuComManager = IpcServiceCpuComManager.getInstance();
        mVehiclePwrManager = VehiclePwrManager.getInstance();
        mVehiclePwrManager.subscribeVehiclePwrManager(mVehiclePwrServiceListener);
    }

    /**
     * @return Class instance.
     * @brief Method to get the phone details mananger.
     */
    public static PhoneDisplayManager getInstance() {
        synchronized (PhoneDisplayManager.class) {
            if (sPhoneDisplayManager == null) {
                sPhoneDisplayManager = new PhoneDisplayManager();
            }
            return sPhoneDisplayManager;
        }
    }

    /**
     * @param listener Update listener.
     * @breif Method to add the listener.
     */
    public void subscribeListener(IIpcDisplayListener listener) {
        if (listener != null) {
            mLogUtility.debug(IpcServiceManagerConstants.SUBSCRIBE_STATUS_LISTENER,
                    "Added listener" + listener);
            mListenerList.add(listener);

            //notify data to listener for the first time
            try {
                if (mDisplayInformation != null) {
                    listener.notifyDisplayInfo(mDisplayInformation);
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("subscribeListener() exception occured", e);
            }

        } else {
            mLogUtility.debug(IpcServiceManagerConstants.SUBSCRIBE_STATUS_LISTENER,
                    "Did Not add listener is null" + listener);
        }

    }

    /**
     * @param listener Update listener.
     * @breif Method to remove the listener.
     */
    public void removeListener(IIpcDisplayListener listener) {
        entryLog();
        if (!mListenerList.isEmpty()) {
            mListenerList.remove(listener);
        }
        exitLog();
    }

    /**
     * @param status Current status of VCPU response.
     * @brief Method to notify current status of VCPU response.
     */
    public void notifyStatus(int status) {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.PHONE_DISP_MNGR_NOTIFY_STATUS,
                "Phone Display Manager NotifyStatus" + status + "proccessing item"
                        + mListenerList.size());
        try {
            for (IIpcDisplayListener listener : mListenerList) {
                if (listener != null) {
                    listener.notifyStatus(status);
                }
                mLogUtility.debug(IpcServiceManagerConstants.PHONE_DISP_MNGR_NOTIFY_STATUS,
                        "Phone Display Manager NotifyStatus() called on listener"
                                + listener);
            }

        } catch (RemoteException e) {
            mLogUtility.debug(IpcServiceManagerConstants.PHONE_DISP_MNGR_NOTIFY_STATUS,
                    "Phone Display Manager NotifyStatus() exception"
                            + e);
            TraceLog.exceptionLog(IpcServiceManagerConstants.TAG, e);
        }
        exitLog();
    }

    /**
     * @param displayInformation : Display information data.
     * @brief Method to notify display info.
     */
    public void notifyDisplayInfo(DisplayInformation displayInformation) {
        entryLog();
        mDisplayInformation = displayInformation;
        mLogUtility.debug(IpcServiceManagerConstants.PHONE_DISP_MNGR_NOTIFY_STATUS,
                "Phone Display Manager notifyDisplayInfo() called"
                        + mListenerList.size());
        try {
            for (IIpcDisplayListener listener : mListenerList) {
                if (listener != null) {
                    listener.notifyDisplayInfo(displayInformation);
                }
            }

        } catch (RemoteException e) {
            TraceLog.exceptionLog(IpcServiceManagerConstants.TAG, e);
        }
        exitLog();
    }

}
