/**
 * @file FeatureSetServiceManager.java
 * @brief This class helps to connect FeatureSetService to get the details about hvac features.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Nagarjuna Sudi
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.featureset;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.HashMap;

/**
 * @brief This class helps to connect with FeatureSetService and get the availability of the features.
 */
public class FeatureSetServiceManager implements ServiceConnection, IFeatureSetServiceManager {

    /**
     * Member variable to hold the static instance of FeatureSetServiceManager.
     */
    private static final FeatureSetServiceManager FEATURE_SET_SERVICE_MANAGER = new
            FeatureSetServiceManager();

    private HashMap<Integer, Object> mSystemSettingServiceMap = new HashMap<>();
    /**
     * Member variable to hold the instance on IFeatureSetService.
     */
    private IFeatureSetService mIFeatureSetService = null;

    /**
     * Instance variable for Context.
     */
    private Context mContext;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Costructor of SystemSettingsFormatter.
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
     * @brief Method to get Vsm availability map.
     * @return HashMap : vsm availability map.
     */
    public HashMap<Integer, Object> getmSystemSettingServiceMap() {
        entryLog();
        exitLog();
        return mSystemSettingServiceMap;
    }

    /**
     * @brief Method to bind FeatureSetService.
     * @param  context : instance of Context
     */

    public void bindFeatureSetService(Context context) {
        entryLog();
        mContext = context;
        Intent featureSetServiceIntent = new Intent();
        featureSetServiceIntent.setClassName(
                SystemSettingServiceConstant.FEATURE_SET_SERVICE_PACKAGE_NAME,
                SystemSettingServiceConstant.FEATURE_SET_SERVICE_PACKAGE_NAME
                        + SystemSettingServiceConstant.FEATURE_SET_SERVICE_CLASS_NAME);
        if (context.bindService(featureSetServiceIntent, this, Context.BIND_AUTO_CREATE)) {
            log(Log.INFO, SystemSettingServiceConstant.TAG, "Featureset service bind success");
        } else {
            log(Log.INFO, SystemSettingServiceConstant.TAG, "Featureset service bind failed");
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

        requestVsmFeaturesAvailability();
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
        if (mContext != null) {
            bindFeatureSetService(mContext);
        }
        exitLog();
    }

    /**
     * @brief Method to get individual vsm features availability.
     */
    public void requestVsmFeaturesAvailability() {
        entryLog();
        try {
            if (mIFeatureSetService != null) {
                TraceLog.log(Log.INFO, "DEFAULT_TIME", "proxiYear : " + mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_SYSTEM_INTIAL_YEAR.getFeatureId()));
                Util.setDefaultYear(mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_SYSTEM_INTIAL_YEAR.getFeatureId()));

                mSystemSettingServiceMap.put(VsmServiceInterfaceConstants.Kind.AUTO_SHOW_OFF_ROAD,
                        mIFeatureSetService.getIntFeature(
                                FeatureSet.FEATURE_VEHICLE_AUTOSHOW_OFF_ROAD_FEATURES.getFeatureId()));

                mSystemSettingServiceMap.put(VsmServiceInterfaceConstants.Kind.GEOLOCATION_POPUP,
                        mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_SYSTEM_GDPR.getFeatureId()));

                boolean svcDelay = mIFeatureSetService.isAvailable(FeatureSet
                        .FEATURE_CAMERA_SURROUND_VIEW_CAMERA_DELAY.getFeatureId());

                mSystemSettingServiceMap.put(VsmServiceInterfaceConstants.Kind.SVC_DELAY, svcDelay);

                boolean svcGuidline = mIFeatureSetService.isAvailable(FeatureSet
                        .FEATURE_CAMERA_SURROUND_VIEW_CAMERA_GUIDELINES.getFeatureId());

                mSystemSettingServiceMap.put(VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES, svcGuidline);

                boolean dynamicGridLine = mIFeatureSetService.isAvailable(FeatureSet
                        .FEATURE_CAMERA_BACKUP_CAMERA_DYNAMIC_GUIDELINES.getFeatureId());
                mSystemSettingServiceMap.put(VsmServiceInterfaceConstants.Kind
                        .PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES, dynamicGridLine);

                boolean staticGridLine = mIFeatureSetService.isAvailable(FeatureSet
                        .FEATURE_CAMERA_BACKUP_CAMERA_STATIC_GUIDELINES.getFeatureId());
                mSystemSettingServiceMap.put(VsmServiceInterfaceConstants.Kind
                        .PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES, staticGridLine);

                boolean chmslDynamicCenterline = mIFeatureSetService.isAvailable(FeatureSet
                        .FEATURE_CAMERA_CHMSL_CAMERE_GUIDELINES.getFeatureId());

                mSystemSettingServiceMap.put(VsmServiceInterfaceConstants.Kind
                        .CAMERA_CHMSL_DYNAMIC_CENTERLINE, chmslDynamicCenterline);

                // Currently CAMERA_CHMSL_GUIDEANCELINE not applicable in Gen3
                boolean chmslGuidelines = mIFeatureSetService.isAvailable(FeatureSet
                        .FEATURE_CAMERA_ANALOG_CHMSL_GUIDELINES.getFeatureId());
                mSystemSettingServiceMap.put(VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_GUIDEANCELINE, false);

                boolean pvcDelay = mIFeatureSetService.isAvailable(FeatureSet
                        .FEATURE_CAMERA_BACKUP_CAMERA_DELAY.getFeatureId());

                mSystemSettingServiceMap.put(VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_DELAY,
                        pvcDelay);

                boolean pvcGuidline = mIFeatureSetService.isAvailable(FeatureSet
                        .FEATURE_CAMERA_BACKUP_CAMERA_GUIDELINES.getFeatureId());
                mSystemSettingServiceMap.put(VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES,
                        pvcGuidline);

                boolean ffcGuidline = mIFeatureSetService.isAvailable(FeatureSet
                        .FEATURE_CAMERA_FORWARD_FACING_CAMERA_GUIDELINES.getFeatureId());

                mSystemSettingServiceMap.put(VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                        ffcGuidline);

                boolean virtualWall = mIFeatureSetService.isAvailable(FeatureSet
                        .FEATURE_CAMERA_VIRTUAL_WALL.getFeatureId());

                mSystemSettingServiceMap.put(VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL, virtualWall);

                boolean sTbmStatus = mIFeatureSetService.isAvailable(FeatureSet
                        .FEATURE_SYSTEM_TBM_PRESENCE.getFeatureId());
                mSystemSettingServiceMap.put(VsmServiceInterfaceConstants.Kind.TBM_STATUS, sTbmStatus);

                boolean rvcSwingDoor = mIFeatureSetService.isAvailable(FeatureSet
                        .FEATURE_CAMERA_RVC_SWING_DOORS_CHECK.getFeatureId());

                mSystemSettingServiceMap.put(VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_REAR_DOOR,
                        rvcSwingDoor);
                mSystemSettingServiceMap.put(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA,
                        mIFeatureSetService.getIntFeature(
                                FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId()));
                int marketArea = mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_PHONE_MARKETAREA
                        .getFeatureId());
                mLoggerInstance.info(SystemSettingServiceLogId.FEATURESET_PHONE_MARKETAREA, marketArea);
                SystemSettingManager.getInstance().updateMarketAreaConfigurationToVcpu(marketArea);

                int sPhoneRepetition = mIFeatureSetService.getIntFeature(FeatureSet.FEATURE_PHONE_INFORMATION_ON_CLUSTER
                        .getFeatureId());
                mLoggerInstance.info(SystemSettingServiceLogId.FEATURESET_PHONE_REPETITION_MENU, sPhoneRepetition);
                mSystemSettingServiceMap.put(VsmServiceInterfaceConstants.Kind.PHONE_INFORMATION_IN_CLUSTER_ENABLED,
                        sPhoneRepetition);

                mSystemSettingServiceMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_SURROUND_CAMERA,
                        mIFeatureSetService.isAvailable(FeatureSet.FEATURE_CAMERA_TRAILER_SVC_CAMERA.getFeatureId()));

                Log.e("Gen3_VF_FSS", "FEATURE_FUEL_SAVER_DISPLAY:" + mIFeatureSetService.getIntFeature(
                        FeatureSet.FEATURE_FUEL_SAVER_DISPLAY.getFeatureId()));

                boolean fuelSaverDuisplayInCluster = (mIFeatureSetService.getIntFeature(FeatureSet
                        .FEATURE_FUEL_SAVER_DISPLAY.getFeatureId()) == 1 ? true : false);
                mSystemSettingServiceMap.put(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                        fuelSaverDuisplayInCluster);

                String[] camerStatus = {
                    " svcDealy " + svcDelay,
                    " svcGuiideline " + svcGuidline,
                    " pvcDelay " + pvcDelay,
                    " pvsGuideline " + pvcGuidline,
                    " virtualWall " + virtualWall,
                    " ffcDelay " + ffcGuidline,
                    " rvcRearDoorStatus " + rvcSwingDoor};

                mLoggerInstance.debug(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CAMERA_STATUS_FROM_FSS_STRING,
                        camerStatus.toString());

                if (!SystemSettingManager.getInstance().isPrivacyListenerAdded()) {
                    SystemSettingManager.getInstance().handleGeolocationPopup();
                }
            } else {
                mLoggerInstance.info(SystemSettingServiceLogId.FEATURESET_FEATURE_NOT_AVAILABLE);
            }
        } catch (RemoteException exception) {
            mLoggerInstance.info(SystemSettingServiceLogId.FEATURESET_FEATURE_NOT_AVAILABLE_EXCEPTION);
        }
        exitLog();
    }

    /**
     * @brief Boolean method to verify the availability of feature based on
     *        feature Id
     * @param featureId : feature id
     * @return boolean : true if feature available else false
     */

    @Override
    public int getVsmIntFeature(int featureId) {
        int featureValue = VsmServiceInterfaceConstants.INVALID_VALUE;
        if (mSystemSettingServiceMap.size() > SystemSettingServiceConstant.INDEX_ZERO
                && mSystemSettingServiceMap.containsKey(featureId)) {
            if (mSystemSettingServiceMap.get(featureId) instanceof Integer) {
                featureValue = (int) mSystemSettingServiceMap.get(featureId);
            }
        } else {
            mLoggerInstance.info(SystemSettingServiceLogId.FEATURESET_VSM_OPTION_SIZE_ZERO);
        }
        return featureValue;
    }

    /**
     * @brief Boolean method to verify the availability of Vsm feature based on
     *        option Id
     * @param controlId : control option id
     * @return boolean : true if feature available else false
     */
    @Override
    public boolean isVsmFeatureAvailable(int controlId) {
        boolean controlStatus = false;
        if (mSystemSettingServiceMap.size() > SystemSettingServiceConstant.INDEX_ZERO) {
            if (mSystemSettingServiceMap.get(controlId) instanceof Boolean) {
                controlStatus = (boolean) mSystemSettingServiceMap.get(controlId);
            }
        } else {
            mLoggerInstance.info(SystemSettingServiceLogId.FEATURESET_VSM_FEATURE_OPTION_SIZE_ZERO);
        }
        return controlStatus;
    }

    /**
     * @brief Interface to check if Geo Location is initialized
     * @return boolean : true
     */
    @Override
    public boolean isFeatureSetInitialized() {
        return mIFeatureSetService != null;
    }
}
