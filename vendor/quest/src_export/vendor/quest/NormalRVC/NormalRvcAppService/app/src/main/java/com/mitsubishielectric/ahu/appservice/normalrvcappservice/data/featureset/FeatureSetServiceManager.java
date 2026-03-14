/**
 * @file       FeatureSetServiceManager.java
 * @brief      This class helps to connect FeatureSetService to get the details about hvac features.
 *             class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Revathy
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.featureset;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ILaunchCameraType.AUX_CAMERA_1;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ILaunchCameraType.AUX_CAMERA_2;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.TAG;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.FEATURE_SET_SERVICE_ALREADY_CONNECTED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.FEATURE_SET_SERVICE_BIND_FAILED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.FEATURE_SET_SERVICE_BIND_SUCCESS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.FEATURE_SET_SERVICE_INTERFACE_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_FEATURE_SET_ON_SERVICE_CONNECTED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_FEATURE_SET_ON_SERVICE_DISCONNECTED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_AUX_CAMERA_AVAILABILITY;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_BACKUP_CAM_AVAILABILITY;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_CHMSL_CAM_AVAILABILITY;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_FORWARD_CAM_AVAILABILITY;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_SURROUND_CAM_AVAILABILITY;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_TRAILER_SVC_AVAILABILITY;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_TRG_AVAILABILITY;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief This class helps to connect with FeatureSetService and get the availability of the features.
 */
public class FeatureSetServiceManager implements ServiceConnection {

    /**
     * Constant defining package for FeatureSetService.
     */
    private static final String FEATURE_SET_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.featuresetservice";
    /**
     * Constant defining class name for FeatureSetService.
     */
    private static final String FEATURE_SET_SERVICE_CLASS_NAME = ".FeatureSetService";
    /**
     * Member variable to hold the static instance of FeatureSetServiceManager.
     */
    private static final FeatureSetServiceManager FEATURE_SET_SERVICE_MANAGER = new
            FeatureSetServiceManager();
    /**
     * Member variable to store {@link NormalRvcAppServiceManager} object.
     */
    private final NormalRvcAppServiceManager mNormalRvcAppServiceManager
            = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();
    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLogUtility;
    /**
     * Variable to hold the application context
     */
    private Context mContext;
    /**
     * Member variable to hold the instance on IFeatureSetService.
     */
    private IFeatureSetService mIFeatureSetService = null;
    /**
     * Member variable to hold  mPnetVehicleModel.
     */
    private int mPnetVehicleModel;
    /**
     * Member variable to store vehicle model is supported or not
     */
    private boolean mIsVehicleModelSupported = false;
    /**
     * Member variable to hold  feature set service initialization status.
     */
    private boolean mIsFeatureSetServiceInitialized = false;

    /**
     * @brief Default constructor
     */
    public FeatureSetServiceManager() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get static instance of FeatureSetServiceManager.
     * @return FeatureSetServiceManager : Instance of FeatureSetServiceManager.
     */
    public static FeatureSetServiceManager getInstance() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return FEATURE_SET_SERVICE_MANAGER;
    }

    /**
     * @brief  Method to bind FeatureSetService.
     * @param  context : instance of Context
     */
    public void bindFeatureSetService(Context context) {
        TraceLog.entryLog();
        mContext = context;
        if (mIFeatureSetService == null) {
            Intent featureSetServiceIntent = new Intent();
            featureSetServiceIntent.setClassName(FEATURE_SET_SERVICE_PACKAGE_NAME,
                    FEATURE_SET_SERVICE_PACKAGE_NAME + FEATURE_SET_SERVICE_CLASS_NAME);
            if (context.bindService(featureSetServiceIntent, this, Context.BIND_AUTO_CREATE)) {
                TraceLog.log(Log.INFO, TAG, "Featureset service bind success");
                mLogUtility.info(FEATURE_SET_SERVICE_BIND_SUCCESS);
            } else {
                mLogUtility.warn(FEATURE_SET_SERVICE_BIND_FAILED);
            }
        } else {
            mLogUtility.info(FEATURE_SET_SERVICE_ALREADY_CONNECTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when the the FeatureSet service is connected.
     * @param componentName : component name.
     * @param iBinder : binder service.
     */
    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        TraceLog.entryLog();
        mIsFeatureSetServiceInitialized = true;
        mIFeatureSetService = IFeatureSetService.Stub.asInterface(iBinder);
        mPnetVehicleModel = mNormalRvcAppServiceManager.getPnetVehicleModel();
        mIsVehicleModelSupported = mNormalRvcAppServiceManager.isVehicleModelSupported();
        mNormalRvcAppServiceManager.addMoreCamsAuxTrailerSvcEventListeners();
        mNormalRvcAppServiceManager.updatePendingCameraIconStatus();
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_FEATURE_SET_ON_SERVICE_CONNECTED);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when the FeatureSet service is disconnected.
     * @param componentName : component name.
     */
    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        TraceLog.entryLog();
        mIFeatureSetService = null;
        mIsFeatureSetServiceInitialized = false;
        if (mContext != null) {
            bindFeatureSetService(mContext);
            mLogUtility.info(NORMAL_RVC_APP_SERVICE_FEATURE_SET_ON_SERVICE_DISCONNECTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get feature set service initialization status
     * @return boolean : feature set service initialization status
     */
    public boolean isFeatureSetServiceInitialized() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIsFeatureSetServiceInitialized;
    }

    /**
     * @brief Method to check feature availability.
     * @param featureId : feature id value
     * @return boolean : boolean value to denote availability
     */
    public boolean isFeatureAvailable(int featureId) {
        TraceLog.entryLog();
        boolean isFeatureAvailable = false;
        try {
            if (mIFeatureSetService != null) {
                if (mIsVehicleModelSupported) {
                    isFeatureAvailable = mIFeatureSetService.isAvailable(featureId);
                } else {
                    TraceLog.log(Log.INFO, TAG, "feature not supported");
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "Feature set service interface is null");
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("Remote Exception", exception);
            mLogUtility.warn(FEATURE_SET_SERVICE_INTERFACE_NULL);
        }
        TraceLog.exitLog();
        return isFeatureAvailable;
    }

    /**
     * @brief Method to get aux camera availability.
     * @return HashMap : values to denote aux1, aux2 availability
     */
    public HashMap requestAuxCameraAvailability() {
        TraceLog.entryLog();
        HashMap<Integer, Boolean> auxAvailabilityMap = new HashMap<>();
        try {
            if (mIFeatureSetService != null) {
                if (mIsVehicleModelSupported) {
                    auxAvailabilityMap.put(AUX_CAMERA_1, mIFeatureSetService.isAvailable(
                            FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId()));
                    auxAvailabilityMap.put(AUX_CAMERA_2, mIFeatureSetService.isAvailable(
                            FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2.getFeatureId()));
                } else {
                    TraceLog.log(Log.INFO, TAG, "AUX feature not supported");
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "Feature set service interface is null");
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("Remote Exception", exception);
            mLogUtility.warn(FEATURE_SET_SERVICE_INTERFACE_NULL);
        }
        TraceLog.log(Log.INFO, TAG, "AuxCameraAvailability: " + auxAvailabilityMap.toString());
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_AUX_CAMERA_AVAILABILITY, auxAvailabilityMap.toString());
        TraceLog.exitLog();
        return auxAvailabilityMap;
    }

    /**
     * @brief Method to get Trailer SVC availability.
     * @return boolean : Trailer SVC availability status
     */
    public boolean getTrailerSvcAvailability() {
        TraceLog.entryLog();
        boolean isTrailerSvcAvailable = false;
        try {
            if (mIFeatureSetService != null) {
                if ((mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.D2
                        || mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.DJ
                        || mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT)
                        && getSurroundCamAvailability()) {
                    isTrailerSvcAvailable = mIFeatureSetService.isAvailable(
                            FeatureSet.FEATURE_CAMERA_TRAILER_SVC_CAMERA.getFeatureId());
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "Feature set service interface is null");
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("Remote Exception", exception);
            mLogUtility.warn(FEATURE_SET_SERVICE_INTERFACE_NULL);
        }
        TraceLog.log(Log.INFO, TAG, "TrailerSvcAvailability: " + isTrailerSvcAvailable);
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_TRAILER_SVC_AVAILABILITY, isTrailerSvcAvailable);
        TraceLog.exitLog();
        return isTrailerSvcAvailable;
    }

    /**
     * @brief Method to get Surround cam availability.
     * @return boolean : Surround cam availability status
     */
    public boolean getSurroundCamAvailability() {
        TraceLog.entryLog();
        boolean isSurroundCamAvailable = false;
        try {
            if (mIFeatureSetService != null) {
                isSurroundCamAvailable = mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());
            } else {
                TraceLog.log(Log.WARN, TAG, "Feature set service interface is null");
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("Remote Exception", exception);
            mLogUtility.info(FEATURE_SET_SERVICE_INTERFACE_NULL);
        }
        TraceLog.log(Log.INFO, TAG, "SurroundCamAvailability: " + isSurroundCamAvailable);
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_SURROUND_CAM_AVAILABILITY, isSurroundCamAvailable);
        TraceLog.exitLog();
        return isSurroundCamAvailable;
    }

    /**
     * @brief Method to get CHMSL/Cargo cam availability.
     * @return boolean : Chmsl cam availability status
     */
    public boolean getChmslCameraAvailability() {
        TraceLog.entryLog();
        boolean isChmslCamAvailable = false;
        try {
            if (mIFeatureSetService != null) {
                isChmslCamAvailable = mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_CAMERA_CHMSL_CAMERE.getFeatureId());
            } else {
                TraceLog.log(Log.WARN, TAG, "Feature set service interface is null");
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("Remote Exception", exception);
            mLogUtility.info(FEATURE_SET_SERVICE_INTERFACE_NULL);
        }
        TraceLog.log(Log.INFO, TAG, "Chmsl Camera Availability: " + isChmslCamAvailable);
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_CHMSL_CAM_AVAILABILITY, isChmslCamAvailable);
        TraceLog.exitLog();
        return isChmslCamAvailable;
    }

    /**
     * @brief Method to get Backup Cam availability.
     * @return boolean : Backup Cam availability status
     */
    public boolean getBackupCamAvailability() {
        TraceLog.entryLog();
        boolean isBackupCamAvailable = false;
        try {
            if (mIFeatureSetService != null) {
                isBackupCamAvailable = mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());
            } else {
                TraceLog.log(Log.WARN, TAG, "Feature set service interface is null");
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("Remote Exception", exception);
            mLogUtility.info(FEATURE_SET_SERVICE_INTERFACE_NULL);
        }
        TraceLog.log(Log.INFO, TAG, "BackupCamAvailability: " + isBackupCamAvailable);
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_BACKUP_CAM_AVAILABILITY, isBackupCamAvailable);
        TraceLog.exitLog();
        return isBackupCamAvailable;
    }

    /**
     * @brief Method to get Trailer Reverse Guidance availability.
     * @return boolean : TRG availability status
     */
    public boolean getTrgAvailability() {
        TraceLog.entryLog();
        boolean isTrgAvailable = false;
        try {
            if (mIFeatureSetService != null) {
                if (mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.D2
                        || mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.DJ
                        || mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT) {
                    isTrgAvailable = mIFeatureSetService.isAvailable(
                            FeatureSet.FEATURE_CAMERA_TRG_CAMERA.getFeatureId());
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "Feature set service interface is null");
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("Remote Exception", exception);
            mLogUtility.info(FEATURE_SET_SERVICE_INTERFACE_NULL);
        }
        TraceLog.log(Log.INFO, TAG, "TrgAvailability: " + isTrgAvailable);
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_TRG_AVAILABILITY, isTrgAvailable);
        TraceLog.exitLog();
        return isTrgAvailable;
    }

    /**
     * @brief Method to get Forward Cam availability.
     * @return boolean : Forward Cam availability status
     */
    public boolean getForwardCamAvailability() {
        TraceLog.entryLog();
        boolean isForwardCamAvailable = false;
        try {
            if (mIFeatureSetService != null) {
                isForwardCamAvailable = mIFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId());
            } else {
                TraceLog.log(Log.WARN, TAG, "Feature set service interface is null");
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("Remote Exception", exception);
            mLogUtility.info(FEATURE_SET_SERVICE_INTERFACE_NULL);
        }
        TraceLog.log(Log.INFO, TAG, "ForwardCamAvailability: " + isForwardCamAvailable);
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_FORWARD_CAM_AVAILABILITY, isForwardCamAvailable);
        TraceLog.exitLog();
        return isForwardCamAvailable;
    }
}
