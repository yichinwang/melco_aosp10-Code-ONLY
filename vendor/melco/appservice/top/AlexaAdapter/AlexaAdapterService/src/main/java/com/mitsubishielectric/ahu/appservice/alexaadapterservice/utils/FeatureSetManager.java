/**
 * @file        FeatureSetManager.java.java
 * This class helps to connect with FeatureSetService and get the availability of the features.
 * @copyright   COPYRIGHT (C) 20/11/21 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

/**
 * This class helps to connect with FeatureSetService and get the availability of the features.
 */
public class FeatureSetManager implements ServiceConnection {

    /**
     * Member variable to hold the static instance of FeatureSetServiceManager.
     */
    private static FeatureSetManager sFeatureSetManager;

    /**
     * Member variable for storing context.
     */
    private Context mContext;

    /**
     * Member variable for storing IFeatureSetServiceListener object.
     */
    private FeatureSetManager.IFeatureSetServiceListener mFeatureSetServiceListener;

    /**
     * Member variable to hold the instance on IFeatureSetService.
     */
    private IFeatureSetService mIFeatureSetService = null;

    /**
     * Variable to store the object of log utility.
     */
    private final AlexaAdapterLog mLogUtility;

    /**
     * Default constructor
     */
    private FeatureSetManager() {
        mLogUtility = AlexaAdapterLog.getLogInstance();
    }

    /**
     * Method to get static instance of FeatureSetServiceManager.
     * @return FeatureSetServiceManager : Instance of FeatureSetServiceManager.
     */
    public static synchronized FeatureSetManager getInstance() {
        if (sFeatureSetManager == null) {
            sFeatureSetManager = new FeatureSetManager();
        }
        return sFeatureSetManager;
    }

    /**
     /**
     * Class initialisation logic will be handled here.
     * @param context : Application context
     * @param fsListener : FeatureSet service callback listener
     */
    public void init(Context context, FeatureSetManager.IFeatureSetServiceListener fsListener) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_FSS_INIT);
        mContext = context;
        mFeatureSetServiceListener = fsListener;
        if (mIFeatureSetService == null) {
            bindFeatureSetService();
        } else {
            if (mFeatureSetServiceListener != null) {
                mFeatureSetServiceListener.notifyServiceConnected();
            } else {
                mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "FeatureSetManager init mFeatureSetServiceListener");
            }
        }
    }

    /**
     *  Method to bind FeatureSetService.
     */
    private void bindFeatureSetService() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_FSS_BIND_FEATURE_SET_SERVICE);
        Intent featureSetServiceIntent = new Intent(Constants.FEATURE_SET_SERVICE_PACKAGE_NAME);
        featureSetServiceIntent.setClassName(
                Constants.FEATURE_SET_SERVICE_PACKAGE_NAME, Constants.FEATURE_SET_SERVICE_CLASS_NAME);
        if (mContext.bindService(featureSetServiceIntent, this, Context.BIND_AUTO_CREATE)) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_FSS_BIND_FEATURE_SET_SERVICE,
                    "Featureset service bind success");
        } else {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_FSS_BIND_FEATURE_SET_SERVICE,
                    "Featureset service bind failed");
        }
    }

    /**
     * This method is called when the the FeatureSet service is connected.
     * @param componentName : component name.
     * @param iBinder : binder service.
     */
    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_FSS_ON_SERVICE_CONNECTED);
        mIFeatureSetService = IFeatureSetService.Stub.asInterface(iBinder);
        if (mFeatureSetServiceListener != null) {
            mFeatureSetServiceListener.notifyServiceConnected();
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "FeatureSetManager onServiceConnected mFeatureSetServiceListener");
        }
    }

    /**
     * This method is called when the FeatureSet service is disconnected.
     * @param componentName : component name.
     */
    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_FSS_ON_SERVICE_DISCONNECTED);
        mIFeatureSetService = null;
    }

    /**
     * Method to make check individual feature is available or not.
     */
    public boolean requestFeaturesAvailability(int featureId) {
        boolean status = false;
        if (mIFeatureSetService != null) {
            try {
                status = mIFeatureSetService.isAvailable(featureId);
            } catch (RemoteException e) {
                mLogUtility.warn(AlexaAdapterServiceLogId.AAS_FSS_REQUEST_FEATURES_AVAILABILITY_EXCEPTION,
                        "FeatureSetManager requestFeaturesAvailability", e);
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "Featureset service interface is null");
        }
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_FSS_REQUEST_FEATURES_AVAILABILITY,
                "Status :" + status + "featureId :" + featureId);
        return status;
    }

    /**
     * Method to make check individual feature is available or not.
     * @param featureId : feature id to fss
     */
    public int getIntFeature(int featureId) {
        int featureValue = -1;
        if (mIFeatureSetService != null) {
            try {
                featureValue = mIFeatureSetService.getIntFeature(featureId);
            } catch (RemoteException e) {
                mLogUtility.warn(AlexaAdapterServiceLogId.AAS_FSS_GET_INT_FEATURE_EXCEPTION,
                        "FeatureSetManager getIntFeature", e);
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "Featureset service interface is null");
        }
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_FSS_GET_INT_FEATURE, "featureValue" + featureValue
                + "featureId:" + featureId);
        return featureValue;
    }

    /**
     * Method to check if feature is available or not.
     * @param featureSet : feature value.
     */
    public boolean isFeatureAvailable(FeatureSet featureSet) {
        boolean isAvailable = false;
        if (mIFeatureSetService != null) {
            try {
                isAvailable = mIFeatureSetService.isAvailable(featureSet.getFeatureId());
            } catch (RemoteException e) {
                mLogUtility.warn(AlexaAdapterServiceLogId.AAS_FSS_IS_FEATURE_AVAILABLE_EXCEPTION,
                        "FeatureSetManager isFeatureAvailable", e);
            }
        }
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_FSS_IS_FEATURE_AVAILABLE, isAvailable);
        return isAvailable;
    }

    /**
     * Listener interface to be implemented for Featureset service connection callbacks
     */
    public interface IFeatureSetServiceListener {
        /**
         * Function which will be invoked when service is connected
         */
        void notifyServiceConnected();
    }
}