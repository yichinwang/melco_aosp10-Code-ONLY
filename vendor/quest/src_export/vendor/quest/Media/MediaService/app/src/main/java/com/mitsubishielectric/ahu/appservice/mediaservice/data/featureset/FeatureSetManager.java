/**
 * @file       FeatureSetManager.java
 * @brief      This class helps to connect FeatureSetService to get the details about current sources.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Archana
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.featureset;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class helps to connect with FeatureSetService and get the availability of the features.
 */
public class FeatureSetManager implements ServiceConnection {

    /**
     * Member variable to hold the static instance of FeatureSetServiceManager.
     */
    private static final FeatureSetManager FEATURE_SET_SERVICE_MANAGER = new
            FeatureSetManager();

    /**
     * Member variable for storing context.
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for storing IFeatureSetServiceListener object.
     */
    private FeatureSetManager.IFeatureSetServiceListener mFeatureSetServiceListener;

    /**
     * Member variable to hold the instance on IFeatureSetService.
     */
    private IFeatureSetService mIFeatureSetService = null;

    /**
     * @brief Default constructor
     */
    private FeatureSetManager() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get static instance of FeatureSetServiceManager.
     * @return FeatureSetServiceManager : Instance of FeatureSetServiceManager.
     */
    public static FeatureSetManager getInstance() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return FEATURE_SET_SERVICE_MANAGER;
    }

    /**
     /**
     * @brief Class initialisation logic will be handled here.
     * @param context : Application context
     * @param fsListener : FeatureSet service callback listener
     */
    public void init(Context context, FeatureSetManager.IFeatureSetServiceListener fsListener) {
        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, Constants.TAG, "FeatureSet Service ");
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_FS_SRV_MGR_INIT);
        mContext = context;
        mFeatureSetServiceListener = fsListener;
        if (mIFeatureSetService == null) {
            bindFeatureSetService();
        } else {
            if (mFeatureSetServiceListener != null) {
                mFeatureSetServiceListener.notifyServiceConnected();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to bind FeatureSetService.
     */
    public void bindFeatureSetService() {
        TraceLog.entryLog();
        Intent featureSetServiceIntent = new Intent(Constants.FEATURE_SET_SERVICE_PACKAGE_NAME);
        featureSetServiceIntent.setClassName(
                Constants.FEATURE_SET_SERVICE_PACKAGE_NAME, Constants.FEATURE_SET_SERVICE_CLASS_NAME);
        if (mContext.bindService(featureSetServiceIntent, this, Context.BIND_AUTO_CREATE)) {
            TraceLog.log(Constants.TAG, "Featureset service bind success");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_FS_SRV_BIND_SUCCESS);
        } else {
            TraceLog.log(Constants.TAG, "Featureset service bind failed");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_FS_SRV_BIND_FAILED);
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
        TraceLog.log(Log.INFO, TAG, "FeatureSet service connected");
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_FS_SRV_CONNECTED);
        mIFeatureSetService = IFeatureSetService.Stub.asInterface(iBinder);
        if (mFeatureSetServiceListener != null) {
            mFeatureSetServiceListener.notifyServiceConnected();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when the FeatureSet service is disconnected.
     * @param componentName : component name.
     */
    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "FeatureSet service disconnected");
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_FS_SRV_DISCONNECTED);
        mIFeatureSetService = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to make check individual feature is available or not.
     */
    public boolean requestFeaturesAvailability(int featureId) {
        TraceLog.entryLog();
        boolean status = false;
        if (mIFeatureSetService != null) {
            try {
                status = mIFeatureSetService.isAvailable(featureId);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_FS_SRV_FEATURE_STATUS,
                        "featureId : " + featureId + " status: " + status);
                TraceLog.log(Log.INFO, TAG, "Status" + status);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException", e);
            }
        } else {
            TraceLog.log(Constants.TAG, "Featureset service interface is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "FeatureSetManager requestFeaturesAvailability serviceInterface");
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to make check individual feature is available or not.
     * @param featureId : feature id to fss
     */
    public int getIntFeature(int featureId) {
        TraceLog.entryLog();
        int marketArea = Constants.MarketArea.NAFTA;
        if (mIFeatureSetService != null) {
            try {
                marketArea = mIFeatureSetService.getIntFeature(featureId);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_FS_SRV_FEATURE_STATUS,
                        "Pnet featureId : " + featureId + " marketArea: " + marketArea);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getIntFeature RemoteException", e);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "FeatureSetManager getIntFeature serviceInterface");
        }
        TraceLog.log(Log.INFO, TAG, "Pnet getIntFeature marketArea" + marketArea);
        TraceLog.exitLog();
        return marketArea;
    }

    /**
     * Listener interface to be implemented for Featureset service connection callbacks
     */
    public interface IFeatureSetServiceListener {
        /**
         * @brief Function which will be invoked when service is connected
         */
        void notifyServiceConnected();
    }
}

