/**
 * @file        AlexaVehiclePowerManager.java
 * File used to manage all VPS service related events.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

/**
 * Class used to manage all VPS service related events.
 */
public class VehiclePowerManager {

    /**
     * Variable to store the singleton instance of {@link VehiclePowerManager}
     */
    private static VehiclePowerManager sVehiclePowerManager;

    /**
     * Variable to store VPS manager object.
     */
    private VehiclePowerServiceManager mVehiclePowerServiceManager;

    /**
     * Variable to store VPS service listener object.
     */
    private VehiclePowerServiceListener mVehiclePowerServiceListener;

    /**
     * Variable to store the instance of LogWriter object.
     */
    private final AlexaAdapterLog mLogUtility;

    /**
     * Member variable to store vehicle power status.
     */
    private int mVpsEventStatus = -1;

    /**
     * Constructor of {@link VehiclePowerManager}
     */
    private VehiclePowerManager() {
        mLogUtility = AlexaAdapterLog.getLogInstance();
    }

    /**
     * Method to get the singleton object of alexa power manager.
     * @return singleton object of {@link VehiclePowerManager}
     */
    public static synchronized VehiclePowerManager getInstance() {
        if (sVehiclePowerManager == null) {
            sVehiclePowerManager = new VehiclePowerManager();
        }
        return sVehiclePowerManager;
    }

    /**
     *  Method to initialize Media Power Manager
     * @param vehiclePowerServiceListener : vps event listener callback.
     */
    public void init(VehiclePowerManager.IVehiclePowerServiceListener vehiclePowerServiceListener) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_VPS_MGR_INIT);
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder vehiclePowerServiceManager
                    = extSrvManager.getService(Const.VEHICLE_POWER_SERVICE);
            if (vehiclePowerServiceManager != null) {
                VehiclePowerServiceManager.setBinder(vehiclePowerServiceManager);
                mVehiclePowerServiceManager = VehiclePowerServiceManager.getInstance();

                //Create and VPS callback listener once
                if (mVehiclePowerServiceListener == null) {
                    mVehiclePowerServiceListener = new VehiclePowerServiceListener();
                    mVehiclePowerServiceListener.registerVpsCallbackListener(vehiclePowerServiceListener);
                }
            } else {
                mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "vehiclePowerServiceManager object is null");
            }
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_VPS_MGR_INIT,
                    "VehiclePowerServiceManager initialized...");
        }
    }

    /**
     *  Method to subscribe vehicle power service listener.
     */
    public void subscribe() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_VPS_MGR_SUBSCRIBE);
        if (mVehiclePowerServiceManager != null) {
            try {
                mVehiclePowerServiceManager.subscribeApp(mVehiclePowerServiceListener, Constants.CLASS_NAME);
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_VPS_MGR_SUBSCRIBE_SUCCESS);
            } catch (RemoteException e) {
                mLogUtility.warn(AlexaAdapterServiceLogId.AAS_VPS_MGR_SUBSCRIBE_EXCEPTION,
                        "VehiclePowerManager subscribe", e);
            }
        } else {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_VPS_MGR_SUBSCRIBE_FAILURE,
                    "mVehiclePowerServiceManager");
        }
    }

    /**
     *  Method to unsubscribe vehicle power service listener.
     */
    public void unsubscribeApp() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_VPS_MGR_UN_SUBSCRIBE);
        if (mVehiclePowerServiceManager != null) {
            try {
                mVehiclePowerServiceManager.unsubscribe(mVehiclePowerServiceListener, Constants.CLASS_NAME);
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_VPS_MGR_UN_SUBSCRIBE_SUCCESS);
            } catch (RemoteException e) {
                mLogUtility.warn(AlexaAdapterServiceLogId.AAS_VPS_MGR_UN_SUBSCRIBE_EXCEPTION,
                        "VehiclePowerManager unsubscribeApp", e);
            }
        } else {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_VPS_MGR_UN_SUBSCRIBE_FAILURE,
                    "mVehiclePowerServiceManager : ");
        }
    }

    /**
     * Method to update set vps event value.
     * @param vpsEventStatus : vps event status.
     */
    public void setVpsEventStatus(int vpsEventStatus) {
        mVpsEventStatus = vpsEventStatus;
    }

    /**
     * Method to notify service start completion
     */
    public void notifyStartComplete() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_VPS_MGR_NOTIFY_START_COMPLETE, mVpsEventStatus);
        if (mVehiclePowerServiceManager != null) {
            try {
                if (mVpsEventStatus == Constants.VehiclePowerStatus.START) {
                    mVehiclePowerServiceManager.startComplete(Constants.CLASS_NAME);
                } else if (mVpsEventStatus == Constants.VehiclePowerStatus.RESUME) {
                    mVehiclePowerServiceManager.resumeCompleteApp(Constants.CLASS_NAME);
                } else if (mVpsEventStatus == Constants.VehiclePowerStatus.RESTART) {
                    mVehiclePowerServiceManager.restartCompleteApp(Constants.CLASS_NAME);
                } else {
                    mLogUtility.warn(AlexaAdapterServiceLogId.AAS_VPS_MGR_NOTIFY_START_COMPLETE_EVENT_NOT_HANDLED,
                            "notifyStartComplete: Event not handled");
                }
                mVpsEventStatus = Constants.INVALID_VALUE;
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_VPS_MGR_NOTIFY_START_COMPLETE,
                        "notifyStartComplete done");
            } catch (RemoteException e) {
                mLogUtility.warn(AlexaAdapterServiceLogId.AAS_VPS_MGR_NOTIFY_START_COMPLETE_EXCEPTION,
                        "VehiclePowerManager notifyStartComplete", e);
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "VPS MGR notifyStartComplete mVehiclePowerServiceManager");
        }
    }

    /**
     * Method to notify stop processing completion
     */
    public void stopProcessingComplete() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_VPS_MGR_NOTIFY_STOP_PROCESSING_COMPLETE);
        if (mVehiclePowerServiceManager != null) {
            try {
                mVehiclePowerServiceManager.stopCompleteApp(Constants.CLASS_NAME);
            } catch (RemoteException e) {
                mLogUtility.warn(AlexaAdapterServiceLogId.AAS_VPS_MGR_NOTIFY_STOP_PROCESSING_COMPLETE_EXCEPTION,
                        "VehiclePowerManager stopProcessingComplete", e);
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "VPS MGR stopProcessingComplete mVehiclePowerServiceManager");

        }
    }

    /**
     * This interface used to get VPS events to MediaServiceManager.
     */
    public interface IVehiclePowerServiceListener {
        /**
         * Application start
         */
        void onAppStart();

        /**
         * Application restart
         */
        void onAppRestart();

        /**
         * Application stop
         */
        void onAppStop();

        /**
         * Application resume
         */
        void onAppResume();
    }
}
