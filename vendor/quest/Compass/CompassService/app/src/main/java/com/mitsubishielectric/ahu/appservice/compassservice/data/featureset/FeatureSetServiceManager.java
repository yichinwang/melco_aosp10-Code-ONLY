/**
 * @file       FeatureSetServiceManager.java
 * @brief      This class helps to connect FeatureSetService to get the details of LOFC status features.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Susmita Nayak
 */

package com.mitsubishielectric.ahu.appservice.compassservice.data.featureset;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceConstants;
import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceLogIds;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief This class helps to connect FeatureSetService to get the details of LOFC status features.
 */
public class FeatureSetServiceManager implements ServiceConnection {

    /**
     * Member variable to hold the static instance of FeatureSetServiceManager.
     */
    private static final FeatureSetServiceManager FEATURE_SET_SERVICE_MANAGER = new
            FeatureSetServiceManager();

    /**
     * Member variable to hold the instance on IFeatureSetService.
     */
    private IFeatureSetService mIFeatureSetService = null;

    /**
     * Instance variable for Context.
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of LOFC status
     */
    private boolean mIsLofcEnabled = false;

    /**
     * Instance of LOFC status
     */
    private boolean mIsCompassAvailable = false;

    /**
     * Instance of LOFC status
     */
    private boolean mIsNavEnabled = true;

    /**
     * Costructor of FeatureSetServiceManager.
     */
    private FeatureSetServiceManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get static instance of FeatureSetServiceManager.
     * @return FeatureSetServiceManager : Instance of FeatureSetServiceManager.
     */
    public static FeatureSetServiceManager getInstance() {
        entryLog();
        exitLog();
        return FEATURE_SET_SERVICE_MANAGER;
    }

    /**
     * @brief  Method to bind FeatureSetService.
     * @param  context : instance of Context
     */
    public void bindFeatureSetService(Context context) {
        entryLog();
        mContext = context;
        Intent featureSetServiceIntent = new Intent();
        featureSetServiceIntent.setClassName(
                CompassServiceConstants.FEATURE_SET_SERVICE_PACKAGE_NAME,
                CompassServiceConstants.FEATURE_SET_SERVICE_PACKAGE_NAME
                        + CompassServiceConstants.FEATURE_SET_SERVICE_CLASS_NAME);
        if (context.bindService(featureSetServiceIntent, this, Context.BIND_AUTO_CREATE)) {
            mLoggerInstance.info(CompassServiceLogIds.COMPASS_SRV_FEATURE_SET_SERVICE_CONNECTED_WITH_LOFC_STATUS,
                    "Featureset service bind success");
        } else {
            mLoggerInstance.info(CompassServiceLogIds.COMPASS_SRV_FEATURE_SET_SERVICE_CONNECTED_WITH_LOFC_STATUS,
                    "Featureset service bind failed");
        }
        exitLog();

    }

    /**
     * @brief This method is called when the the FeatureSet service is connected.
     * @param componentName : component name.
     * @param iBinder : binder service.
     */
    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        entryLog();
        mIFeatureSetService = IFeatureSetService.Stub.asInterface(iBinder);

        if (mIFeatureSetService != null) {
            try {
                mIsLofcEnabled = mIFeatureSetService.isAvailable(FeatureSet.FEATURE_SYSTEM_LOFC.getFeatureId());
                mIsCompassAvailable = mIFeatureSetService.isAvailable(FeatureSet.FEATURE_COMPASS_ICON.getFeatureId());
                mIsNavEnabled = mIFeatureSetService.isAvailable(FeatureSet.FEATURE_NAVI_NAV.getFeatureId());
            } catch (RemoteException e) {
                mLoggerInstance.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_GETLOCATION_EXCEPTION, e.toString());
            }
        }

        mLoggerInstance.info(CompassServiceLogIds.COMPASS_SRV_FEATURE_SET_SERVICE_CONNECTED_WITH_LOFC_STATUS,
                "LOFC status and mIFeatureSetService " + mIsLofcEnabled + " " + mIFeatureSetService);
        exitLog();
    }


    /**
     * @brief This method is called when the FeatureSet service is disconnected.
     * @param componentName : component name.
     */
    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        entryLog();
        mIFeatureSetService = null;
        mContext.unbindService(this);
        mLoggerInstance.info(CompassServiceLogIds.COMPASS_SRV_FEATURE_SET_SERVICE_DISCONNECTED);
        exitLog();
    }

    /**
     * @brief This method is used to get the value of LOFC Status
     * @return : boolean value of LOFC status
     */
    public boolean getLofcStatus() {
        return mIsLofcEnabled;
    }

    /**
     * @brief This method is used to get the status of compass availability
     * @return : boolean value of CompassAvailability status
     */
    public boolean isCompassAvailable() {
        return mIsCompassAvailable;
    }

    /**
     * @brief This method is used to get the value of NAV Status
     * @return : boolean value of NAV status
     */
    public boolean getNavStatus() {
        return mIsNavEnabled;
    }
}
