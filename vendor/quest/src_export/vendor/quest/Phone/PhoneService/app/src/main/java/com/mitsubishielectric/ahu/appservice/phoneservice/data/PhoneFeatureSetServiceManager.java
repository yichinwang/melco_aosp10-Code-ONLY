/**
 * @file        PhoneFeatureSetServiceManager.java
 * @brief       Manager class to bind with FeatureSetService to get MarketArea.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Venkatesh J
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Manager class to bind with FeatureSetService to get MarketType.
 */

public class PhoneFeatureSetServiceManager {

    /**
     * Constant String for RemoteException.
     */
    private static final String LOG_REMOTE_EXCEPTION = "RemoteException has occurred";

    /**
     * Singleton instance of PhoneFeatureSetServiceManager
     */
    private static PhoneFeatureSetServiceManager sInstance = null;

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Instance of IFeatureSetServiceListener.
     */
    private IFeatureSetServiceListener mFeatureSetServiceListener;

    /**
     * Instance of PhoneInfotainmentServiceConnection
     */
    private PhoneFeatureSetServiceConnection mServiceConnection;

    /**
     * Member variable to hold the instance on IFeatureSetService.
     */
    private IFeatureSetService mFeatureSetService = null;

    /**
     * @brief Constructor method of PhoneFeatureSetServiceManager
     * @param context : Instance of Context
     */
    private PhoneFeatureSetServiceManager(Context context) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneFeatureSetServiceManager Constructor");
        sLogerInstance.info(PhoneServiceLogIds
                        .PS_PHONE_FEATURE_SET_MNGR_CONSTRUCTOR);
        if (context != null) {
            mContext = context;
            bindFeatureSetService();
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "PhoneFeatureSetServiceManager"
                    + " constructor context == null");
            sLogerInstance.warn(PhoneServiceLogIds
                    .PS_FEATURESET_SERV_CONSTRUCTOR_CONTEXT_OBJ_REF_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get instance of PhoneFeatureSetServiceManager
     * @param context : Instance of context
     * @return sInstance : singleton instance of PhoneFeatureSetServiceManager
     */
    public static synchronized PhoneFeatureSetServiceManager getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new PhoneFeatureSetServiceManager(context);
        }
        sLogerInstance.info(PhoneServiceLogIds
                        .PS_FSM_GET_INSTANCE,
                "PhoneFeatureSetServiceManager getInstance");
        return sInstance;
    }

    /**
     * @brief Function to set the IFeatureSetServiceListener implemented class instance
     * @param listener : IFeatureSetServiceListener instance
     */
    public void setFeatureSetServiceListener(IFeatureSetServiceListener listener) {
        TraceLog.entryLog();
        mFeatureSetServiceListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind phone service with FeatureSetService.
     */
    private void bindFeatureSetService() {
        TraceLog.entryLog();
        mServiceConnection = new PhoneFeatureSetServiceConnection();
        if (mContext != null) {
            if (mFeatureSetService == null) {
                Intent featureSetServiceIntent = new Intent();
                featureSetServiceIntent.setClassName(
                        PhoneServiceConstants.FEATURE_SET_SERVICE_PACKAGE_NAME,
                        PhoneServiceConstants.FEATURE_SET_SERVICE_PACKAGE_NAME
                                + PhoneServiceConstants.FEATURE_SET_SERVICE_CLASS_NAME);
                if (mContext.bindService(featureSetServiceIntent, mServiceConnection, Context.BIND_AUTO_CREATE)) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "PhoneFeatureSetServiceManager binding success");
                    sLogerInstance.info(PhoneServiceLogIds
                                    .PS_FSS_BIND_SERVICE_SUCCESS);
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "PhoneFeatureSetServiceManager binding failed");
                    sLogerInstance.info(PhoneServiceLogIds
                            .PS_FSS_BIND_SERVICE_FAILED);
                }
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PS_FSS_ALREADY_CONNECTED);
            }

        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "PhoneFeatureSetServiceManager bindFeatureSetService - context == null");
            sLogerInstance.warn(PhoneServiceLogIds
                    .PS_FSS_BIND_FEATURESET_SERV_CONTEXT_OBJ_REF_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Class to handle service connection with FSS Service
     */
    class PhoneFeatureSetServiceConnection implements ServiceConnection {

        /**
         * @brief This method is called when the FSS service is connected.
         * @param componentName : component name.
         * @param service : binder service.
         */
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder service) {
            TraceLog.entryLog();
            if (service != null) {
                mFeatureSetService = IFeatureSetService.Stub.asInterface(service);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "FSS onServiceConnected");
                if (mFeatureSetService != null) {
                    if (mFeatureSetServiceListener != null) {
                        mFeatureSetServiceListener.setFeatureSetServiceBondedStatus();
                    }
                    sLogerInstance.info(PhoneServiceLogIds
                            .PS_FSS_SERVICE_CONN_CONNECTED);

                } else {
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mFeatureSetService == null");
                    sLogerInstance.warn(PhoneServiceLogIds
                            .PS_FSS_ON_SERV_CONN_FEATURESET_SERV_OBJ_REF_IS_NULL);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "service == null");
                sLogerInstance.warn(PhoneServiceLogIds
                        .PS_FSS_ON_SERV_CONN_BINDER_OBJ_REF_IS_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called when the FSS service is disconnected.
         * @param componentName : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneFeatureSetServiceManager "
                    + "onServiceDisconnected");
            sLogerInstance.info(PhoneServiceLogIds
                            .PS_FSS_SERVICE_CONN_DISCONNECTED);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief integer method to get the MarketArea based on feature Id
     * @return marketArea : return marketarea based on feature Id.
     */
    public int getMarketArea() {
        TraceLog.entryLog();
        int featureId = FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId();
        int marketArea = PhoneServiceConstants.DEFAULT_MARKET_TYPE;
        if (mFeatureSetService != null) {
            try {
                int featuresetMarketArea = mFeatureSetService.getIntFeature(featureId);
                if (featuresetMarketArea != PhoneServiceConstants.INVALID_VALUE) {
                    marketArea = featuresetMarketArea;
                }
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getMarketArea -> "
                        + " value from fss = " + featuresetMarketArea);
                sLogerInstance.info(PhoneServiceLogIds
                                .PS_FSS_MARKET_AREA_RETURNED_VALUE,
                        featuresetMarketArea);
            } catch (RemoteException exception) {
                String exceptionMessage = LOG_REMOTE_EXCEPTION + exception;
                TraceLog.exceptionLog(LOG_REMOTE_EXCEPTION, exception);
                sLogerInstance.warn(PhoneServiceLogIds.PS_FEATURE_SET_SERV_GET_MARKET_REMOTE_EXCEPTION,
                        exceptionMessage);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "getMarketArea -> "
                    + "mFeatureSetService is null");
            sLogerInstance.warn(PhoneServiceLogIds
                    .PS_FSS_ON_SERV_GET_MARKET_AREA_SERVICE_IS_NULL);
        }
        sLogerInstance.info(PhoneServiceLogIds
                .PS_FSS_MARKET_AREA, marketArea);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getMarketArea - MarketArea " + marketArea);
        TraceLog.exitLog();
        return marketArea;
    }

    /**
     * @brief integer method to get the Proxy phone information on cluster based on feature Id
     * @return proxyPhoneInformation : return proxy value based on feature Id.
     */
    public int getProxyPhoneInformationOnCluster() {
        TraceLog.entryLog();
        int proxyPhoneInformation = PhoneServiceConstants.DEFAULT_PHONE_INFORMATION_ON_CLUSTER;
        int featureId = FeatureSet.FEATURE_PHONE_INFORMATION_ON_CLUSTER.getFeatureId();
        if (mFeatureSetService != null) {
            try {
                //Get proxy value corresponding to the feature id
                int featuresetProxyPhoneInformation = mFeatureSetService.getIntFeature(featureId);
                if (featuresetProxyPhoneInformation != PhoneServiceConstants.INVALID_VALUE) {
                    proxyPhoneInformation = featuresetProxyPhoneInformation;
                }
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getProxyPhoneInformationOnCluster -> "
                        + " value from fss = " + featuresetProxyPhoneInformation);
                sLogerInstance.info(PhoneServiceLogIds.PS_FSS_PROXY_PHONE_INFORMATION_ON_CLUSTER_RETURNED_VALUE,
                        featuresetProxyPhoneInformation);
            } catch (RemoteException exception) {
                String exceptionMessage = LOG_REMOTE_EXCEPTION + exception;
                TraceLog.exceptionLog(LOG_REMOTE_EXCEPTION, exception);
                sLogerInstance.warn(PhoneServiceLogIds
                                .PS_FSS_GET_PROXY_PHONE_INFORMATION_ON_CLUSTER_REMOTE_EXCEPTION, exceptionMessage);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "getProxyPhoneInformationOnCluster -> "
                    + "mFeatureSetService is null");
            sLogerInstance.warn(PhoneServiceLogIds
                    .PS_FSS_GET_PROXY_PHONE_INFORMATION_ON_CLUSTER_SERVICE_IS_NULL);
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_FSS_PROXY_PHONE_INFORMATION_ON_CLUSTER_SERVICE,
                proxyPhoneInformation);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "getProxyPhoneInformationOnCluster - proxyPhoneInformation " + proxyPhoneInformation);
        TraceLog.exitLog();
        return proxyPhoneInformation;
    }


    /**
     * @brief integer method to get the Proxy tbm presence based on feature Id
     * @return boolean : return proxy value based on feature Id.
     */
    public boolean getProxyTbmPresenceStatus() {
        TraceLog.entryLog();
        boolean tbmPresenceStatus = false;
        int featureId = FeatureSet.FEATURE_SYSTEM_TBM_PRESENCE.getFeatureId();
        if (mFeatureSetService != null) {
            try {
                //Get proxy value corresponding to the feature id
                tbmPresenceStatus = mFeatureSetService.isAvailable(featureId);
            } catch (RemoteException exception) {
                String exceptionMessage = LOG_REMOTE_EXCEPTION + exception;
                TraceLog.exceptionLog(PhoneServiceConstants.TAG, exception);
                sLogerInstance.warn(PhoneServiceLogIds
                        .PS_FSS_GET_TBM_PRESENCE_REMOTE_EXCEPTION, exceptionMessage);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "getProxyTbmPresenceStatus -> "
                    + "mFeatureSetService is null");
            sLogerInstance.warn(PhoneServiceLogIds
                    .PS_FSS_GET_PROXY_TBM_PRESENCE_SERVICE_IS_NULL);
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_FSS_GET_PROXY_TBM_PRESENCE_SERVICE,
                tbmPresenceStatus);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "getProxyTbmPresenceStatus - tbmPresenceStatus " + tbmPresenceStatus);
        TraceLog.exitLog();
        return tbmPresenceStatus;
    }


    /**
     * @brief Method to get presence of proxy navigation status from FeatureSetService
     * @return boolean: boolean value of proxy navigation, true if present else false.
     */
    public boolean isProxiNaviPresenceEnabled() {
        TraceLog.entryLog();
        int keyProxyNavPresence = FeatureSet.FEATURE_NAVI_NAV.getFeatureId();
        boolean proxyNavPresence = PhoneServiceConstants.DEFAULT_PROXY_NAV_PRESENCE;
        if (mFeatureSetService != null) {
            try {
                proxyNavPresence = mFeatureSetService.isAvailable(keyProxyNavPresence);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "proxyNavPresence::"
                        + proxyNavPresence + " keyProxyNavPresence::" + keyProxyNavPresence);
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("isProxiNaviPresenceEnabled - exception : ", remoteException);
                sLogerInstance.warn(PhoneServiceLogIds.PS_FEATURE_SET_SERV_GET_PROXY_NAV_REMOTE_EXCEPTION,
                         remoteException.getMessage());
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_FSS_ON_SERV_GET_PROXY_NAV_SERVICE_IS_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "isProxiNaviPresenceEnabled "
                    + "mFeatureSetService null");
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_FSS_PROXY_NAV_STATUS, proxyNavPresence);
        sLogerInstance.info(PhoneServiceLogIds.PS_FSS_KEY_PROXY_NAV_STATUS, keyProxyNavPresence);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isProxiNaviPresenceEnabled"
                + " - proxyNavPresence :" + proxyNavPresence);
        TraceLog.exitLog();
        return proxyNavPresence;
    }

    /**
     * @brief integer method to get the UniqueCoreSteeringWheel based on feature Id
     * @return int : return UniqueCoreSWC based on feature Id.
     */
    public int getUniqueCoreSteeringWheel() {
        TraceLog.entryLog();
        int featureId = FeatureSet.FEATURE_UNIQUE_CORE_STEERING_WHEEL.getFeatureId();
        int uniqueCoreSwc = PhoneServiceConstants.DEFAULT_VALUE;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getFeatureId -> "
                + " value from fss = " + featureId);
        if (mFeatureSetService != null) {
            try {
                int featureSetUniqueCoreSwc = mFeatureSetService.getIntFeature(featureId);
                if (featureSetUniqueCoreSwc != PhoneServiceConstants.INVALID_VALUE) {
                    uniqueCoreSwc = featureSetUniqueCoreSwc;
                }
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getUniqueCoreSWC -> "
                        + " value from fss = " + featureSetUniqueCoreSwc);
                sLogerInstance.info(PhoneServiceLogIds
                                .PS_FSS_UNIQUE_SWC_RETURNED_VALUE,
                        featureSetUniqueCoreSwc);
            } catch (RemoteException exception) {
                String exceptionMessage = LOG_REMOTE_EXCEPTION + exception;
                TraceLog.exceptionLog("getUniqueCoreSWC - exception : ", exception);
                sLogerInstance.warn(PhoneServiceLogIds.PS_FEATURE_SET_SERV_GET_UNIQUE_SWC_REMOTE_EXCEPTION,
                        exceptionMessage);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "getUniqueCoreSWC -> "
                    + "mFeatureSetService is null");
            sLogerInstance.warn(PhoneServiceLogIds.PS_FSS_GET_UNIQUE_SWC_NULL);
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_FSS_GET_UNIQUE_SWC_VALUE,
                uniqueCoreSwc);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getUniqueCoreSWC - UniqueCoreSWC " + uniqueCoreSwc);
        TraceLog.exitLog();
        return uniqueCoreSwc;
    }

    /**
     * Listener interface to be implemented to notify feature set market area
     * after binding feature set service.
     */
    public interface IFeatureSetServiceListener {

        /**
         * @breif Function is invoked when feature set service is bounded successfully to set market area.
         */
        void setFeatureSetServiceBondedStatus();

    }

}
