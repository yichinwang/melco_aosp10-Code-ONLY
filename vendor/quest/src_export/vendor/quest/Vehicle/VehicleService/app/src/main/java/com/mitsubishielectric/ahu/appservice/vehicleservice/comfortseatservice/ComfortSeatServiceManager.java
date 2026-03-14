/**
 * @file ComfortSeatServiceManager.java
 * @brief ComfortSeatServiceManager class provides all functionality related to ComfortSeatService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Nagarjuna Sudi
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import static com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants.COMFORT_SEAT_TAG;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants.COMFORT_SHORTCUT_RETRY_DELAY;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants.INVALID_INT_VALUE;

import static com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants.SeatPosition.DRIVER;
import static com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants.SeatPosition.PASS;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.ClimatePopUpController;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.StatusUpdateException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler.ControlNotificationManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortFeature;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants.ComfortSeatFeatureId;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortShortcutOption;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief ComfortSeatServiceManager provides all functionality related to ComfortSeatService.
 */
public class ComfortSeatServiceManager implements IComfortSeatDataChangeNotify {

    /**
     * Constant for value
     */
    private static final String VALUE = "value";

    /**
     * Constant for null Handler
     */
    private static final String NULL_HANDLER = "Handler is null";

    /**
     * Constant for workingStatus
     */
    private static final String WORKING_STATUS = "workingStatus";

    /**
     * Constant for Status
     */
    private static final String STATUS = ", status : ";

    /**
     * Instance of ComfortSeatServiceManager
     */
    private static ComfortSeatServiceManager sComfortSeatServiceManager;

    /**
     * sLockObj is an instance of Object.
     */
    private static Object sLockObj = new Object();

    /**
     * sLockObj is an instance of Object.
     */
    private static final int SEAT_LEVEL_HIGH = 3;

    /**
     * sLockObj is an instance of Object.
     */
    private static final int SEAT_LEVEL_TWO = 2;

    /**
     * sLockObj is an instance of Object.
     */
    private static final int SEAT_LEVEL_ONE = 1;

    /**
     * sLockObj is an instance of Object.
     */
    private static final int SEAT_LEVEL_ZERO = 0;

    /**
     * Member variable holds list of Comfort shortcut widget Ids.
     */
    int[] mAppWidgetIds;

    /**
     * mCallBackMap is an instance of RemoteCallbackList of IComfortSearServiceListener
     */
    private final RemoteCallbackList<IComfortSeatServiceListener> mCallBackMap =
        new RemoteCallbackList<>();

    /**
     * mPropertyRemoteCallbackMap is an instance of RemoteCallbackList
     */
    private final HashMap<Integer, RemoteCallbackList> mPropertyRemoteCallbackMap = new HashMap<Integer,
        RemoteCallbackList>();

    /**
     * Variable to hold the comfort feture key
     */
    private int mFeatureKey;

    /**
     * Variable to hold the comfort feature key
     */
    private int mFeatureValue;

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value of Comfort seat Features.
     */
    private final ComfortSeatCache mSeatCache = ComfortSeatCache.getInstance();

    /**
     * Member variable holds list of Comfort shortcut seat Features.
     */
    private ArrayList<ComfortShortcutOption> mComfortShortcutList = new ArrayList<>();

    /**
     * Member variable to hold Handler.
     */
    private final Handler mDelayHandler = new Handler();

    /**
     * Member variable to hold the instance of ComfortSeatFormatter.
     */
    private ComfortSeatFormatter mComfortSeatFormatter;

    /**
     * Instance of ComfortSeatNotificationHandler.
     */
    private ComfortSeatServiceManager.ComfortSeatNotificationHandler mHandler
        = new ComfortSeatServiceManager.ComfortSeatNotificationHandler();

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of widget visibility.
     */
    private boolean mIsWidgetVisible;

    /**
     * Integer to store shortcut list retry.
     */
    private int mShortcutRetryLimit = 3;

    /**
     * Integer to store FR heated Seat status.
     */
    private  int mFrHeatedSeatNxtLvl = -1;

    /**
     * Integer to store FL heated Seat status.
     */
    private  int mFlHeatedSeatNxtLvl = -1;

    /**
     * Integer to store FR vented Seat status.
     */
    private  int mFrVentedSeatNxtLvl = -1;

    /**
     * Integer to store FL vented Seat status.
     */
    private  int mFlVentedSeatNxtLvl = -1;

    /**
     * Integer to store  heated steering status.
     */
    private  int mHtdStrngWlNxtLvl = -1;

    /**
     * Default constructor
     */
    private ComfortSeatServiceManager() {
        entryLog();
        mIsWidgetVisible = false;
        mComfortSeatFormatter = new ComfortSeatFormatter();
        mComfortSeatFormatter.subscribeComfortSeatDataChangeListener(this);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        exitLog();
    }

    /**
     * @brief Get instance of ComfortSeatServiceManager
     * @return instance of ComfortSeatServiceManager
     */
    public static ComfortSeatServiceManager getInstance() {
        entryLog();
        if (sComfortSeatServiceManager == null) {
            synchronized (ComfortSeatServiceManager.class) {
                sComfortSeatServiceManager = new ComfortSeatServiceManager();
            }
        }
        exitLog();
        return sComfortSeatServiceManager;
    }

    /**
     * @brief Method to set application context.
     */
    public void setContext(Context context) {
        entryLog();
        if (context != null) {
            mContext = context;
            mComfortSeatFormatter.setContext(context);
        } else {
            log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "Context is null");
            mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_CONTEXT_IS_NULL);

        }
        exitLog();
    }

    /**
     * @brief Method to subscribe IComfortSeatServiceListener
     * @param comfortSeatServiceListener : IComfortSearServiceListener type
     */
    public void subscribeComfortSeatListener(IComfortSeatServiceListener comfortSeatServiceListener) {
        entryLog();
        if (comfortSeatServiceListener != null) {
            mCallBackMap.register(comfortSeatServiceListener);
        } else {
            log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "Invalid comfortSeatServiceListener");
            mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_INVALID_LISTENER);
        }
        exitLog();
    }

    /**
     * @brief Method to unsubscribe IComfortSeatServiceListener
     * @param comfortSeatServiceListener : IComfortSeatServiceListener type
     */
    public void unsubscribeComfortSeatListener(IComfortSeatServiceListener comfortSeatServiceListener) {
        entryLog();
        if (comfortSeatServiceListener != null) {
            mCallBackMap.unregister(comfortSeatServiceListener);
        } else {
            log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "Invalid comfortSeatServiceListener");
            mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_INVALID_LISTENER);
        }
        exitLog();
    }

    /**
     * @brief Method subscribe the listener of IComfortSeatServiceListener for specific property.
     * @param  propertyKind : Instance of propertyKind.
     * @param  comfortSeatServiceListener : Instance of IComfortSeatServiceListener.
     */
    public void subscribeComfortSeatPropertyListener(int propertyKind,
                                                     IComfortSeatServiceListener comfortSeatServiceListener) {
        entryLog();
        if (propertyKind > ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE) {
            int hashMapKey = propertyKind;

            if (mPropertyRemoteCallbackMap.containsKey(hashMapKey)) {
                RemoteCallbackList remoteCallbackList = mPropertyRemoteCallbackMap.get(hashMapKey);
                remoteCallbackList.register(comfortSeatServiceListener);
                mPropertyRemoteCallbackMap.put(hashMapKey, remoteCallbackList);
            } else {
                RemoteCallbackList<IComfortSeatServiceListener> remoteCallbackList = new
                    RemoteCallbackList<IComfortSeatServiceListener>();
                remoteCallbackList.register(comfortSeatServiceListener);
                mPropertyRemoteCallbackMap.put(hashMapKey, remoteCallbackList);
            }

        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "Invalid feature id");
            mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_INVALID_FEATURE_ID);
        }
        exitLog();
    }

    /**
     * @brief Method unsubscribe the listener of IComfortSeatServiceListener for specific property.
     * @param  propertyKind : Instance of propertyKind.
     * @param  comfortSeatServiceListener : Instance of IComfortSeatServiceListener.
     */
    public void unsubscribeComfortSeatPropertyListener(int propertyKind,
                                                       IComfortSeatServiceListener comfortSeatServiceListener) {
        entryLog();
        if (propertyKind > ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE) {

            int hashMapKey = propertyKind;

            if (mPropertyRemoteCallbackMap.containsKey(hashMapKey)) {
                RemoteCallbackList remoteCallbackList = mPropertyRemoteCallbackMap.get(hashMapKey);
                remoteCallbackList.unregister(comfortSeatServiceListener);

                int listenerNumber;
                synchronized (sLockObj) {
                    listenerNumber = remoteCallbackList.beginBroadcast();
                    remoteCallbackList.finishBroadcast();
                }

                if (listenerNumber != 0) {
                    mPropertyRemoteCallbackMap.put(hashMapKey, remoteCallbackList);
                } else {
                    mPropertyRemoteCallbackMap.remove(hashMapKey);
                }

            } else {
                log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "Value not Found in HashMap");
                mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_VALUE_NOT_FOUND_IN_MAP);
            }
        } else {
            log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "Invalid feature id");
            mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_INVALID_FEATURE_ID);
        }
        exitLog();
    }

    /**
     * @brief Method to get the heated seat status.
     * @param seatZone : seat zone.
     * @return int : heated seat status.
     */
    public int getHeatedSeatStatus(int seatZone) {
        entryLog();
        mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_GET_HEATED_SEAT_STATUS,
            seatZone);
        int status = ComfortSeatInterfaceConstants.INVALID_VALUE;
        if (mSeatCache.containsKey(seatZone)) {
            status = mSeatCache.get(seatZone);
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "heated seat get status seat zone not found in map");
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_GET_HEATED_SEAT_ZONE_NOT_FOUND_IN_MAP);
        }
        exitLog();
        return status;
    }

    /**
     * @brief Method to get the heated seat status.
     */
    public void updateWidgetVisibility(boolean isWidgetVisible) {
        entryLog();
        mIsWidgetVisible = isWidgetVisible;
        exitLog();
    }

    /**
     * @brief Method to get the heated seat status.
     */
    public boolean getSeatWidgetVisibility() {
        entryLog();
        exitLog();
        return mIsWidgetVisible;
    }

    /**
     * @brief Method to set the heated seat status.
     * @param seatZone : seat zone.
     * @param heatedSeatStatus : heated seat status.
     * @param isAckRequired required callback for the ack.
     */
    public void setHeatedSeatStatus(int seatZone, int heatedSeatStatus, boolean isAckRequired) {
        entryLog();
        mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_SET_HEATED_SEAT_STATUS,
            new Integer[]{seatZone, heatedSeatStatus});

        int currentLevel = getHeatedSeatLevel(seatZone);
        if (mUtil.isPNetArchitecture()) {
            if (heatedSeatStatus == ComfortSeatInterfaceConstants.PressStatus.PRESSED) {
                /* No need to show popup in Not Pressed case*/
                int nextLevel = getNextSeatLevel(getHeatedSeatStatus(seatZone), currentLevel);
                setNextLevelSeatValue(seatZone, nextLevel);
                mLoggerInstance.warn(ComfortSeatServiceLogId
                        .COMFORT_SEAT_SERVICE_SET_HEATED_SEAT_STATUS_NEXT_LEVEL, nextLevel);
                notifyHeatedSeatStatus(seatZone, nextLevel, false, true);
                notifyShortcutHeatedSeatStatus(seatZone, nextLevel, false);
                mComfortSeatFormatter.setHeatedPressedNotPressed(seatZone, heatedSeatStatus);
            }
        } else {
            if ((ScreenConfig.getInstance().isBevVehicle() && currentLevel == SEAT_LEVEL_ONE)) {
                if (heatedSeatStatus != ComfortSeatInterfaceConstants.PressStatus.NOT_PRESSED) {
                    /* No need to show popup in Not Pressed case*/
                    int nextLevel = getNextSeatLevel(getHeatedSeatStatus(seatZone), currentLevel);
                    notifyHeatedSeatStatus(seatZone, nextLevel, false, true);
                    notifyShortcutHeatedSeatStatus(seatZone, nextLevel, false);
                }
                mComfortSeatFormatter.setHeatedPressedNotPressed(seatZone, heatedSeatStatus);
            } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                if (heatedSeatStatus == ComfortSeatInterfaceConstants.PressStatus.PRESSED) {
                    /* No need to show popup in Not Pressed case*/
                    int nextLevel = getNextSeatLevel(getHeatedSeatStatus(seatZone), currentLevel);
                    notifyHeatedSeatStatus(seatZone, nextLevel, false, true);
                    mComfortSeatFormatter.setHeatedSeatStatus(seatZone, heatedSeatStatus, isAckRequired);
                }
            } else {
                notifyHeatedSeatStatus(seatZone, heatedSeatStatus, false, true);
                mComfortSeatFormatter.setHeatedSeatStatus(seatZone, heatedSeatStatus, isAckRequired);
            }
        }
        exitLog();
    }

    /**
     * @brief Method to get the heated seat error status.
     * @param seatZone : seat zone.
     * @return int : error status.
     */
    public int getHeatedSeatErrorStatus(int seatZone) {
        entryLog();
        mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_GET_HEATED_SEAT_ERROR_STATUS,
            seatZone);
        int status = ComfortSeatInterfaceConstants.INVALID_VALUE;
        if (mSeatCache.containsKey(seatZone)) {
            status = mSeatCache.get(seatZone);
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "heated seat error status seat zone not found in map");
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_GET_HEATED_SEAT_ERROR_ZONE_NOT_FOUND_IN_MAP);
        }
        exitLog();
        return status;
    }

    /**
     * @brief Method to get heated seat working condition.
     * @return int : heated seat working condition.
     */
    public boolean getHeatedSeatWorkingCondition() {
        entryLog();
        exitLog();
        return mComfortSeatFormatter.getFeatureWorkingStatus();
    }

    /**
     * @broef Method to get the vented seat status.
     * @param seatZone : seat zone.
     * @return int : vented seat status.
     */
    public int getVentedSeatStatus(int seatZone) {
        entryLog();
        mLoggerInstance.info(ComfortSeatServiceLogId
            .COMFORT_SEAT_SERVICE_GET_VENTED_SEAT_STATUS, seatZone);
        int status = ComfortSeatInterfaceConstants.INVALID_VALUE;
        if (mSeatCache.containsKey(seatZone)) {
            status = mSeatCache.get(seatZone);
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "vented get status seat zone not found in map");
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_GET_VENTED_SEAT_ZONE_NOT_FOUND_IN_MAP);
        }
        exitLog();
        return status;
    }

    /**
     * @brief Method to set the vented seat status.
     * @param seatZone : seat zone.
     * @param ventedSeatStatus : vented seat status.
     */
    public void setVentedSeatStatus(int seatZone, int ventedSeatStatus, boolean isAckRequired) {
        entryLog();
        mLoggerInstance.info(ComfortSeatServiceLogId
            .COMFORT_SEAT_SERVICE_SET_VENTED_SEAT_STATUS, new Integer[]{seatZone, ventedSeatStatus});

        int currentLevel = getVentedSeatLevel(seatZone);
        if (mUtil.isPNetArchitecture()) {
            if (ventedSeatStatus == ComfortSeatInterfaceConstants.PressStatus.PRESSED) {
                /* No need to show popup in Not Pressed case*/
                int nextLevel = getNextSeatLevel(getVentedSeatStatus(seatZone), currentLevel);
                setNextLevelSeatValue(seatZone, nextLevel);
                mLoggerInstance.warn(ComfortSeatServiceLogId
                        .COMFORT_SEAT_SERVICE_SET_VENTED_SEAT_STATUS_NEXT_LEVEL, nextLevel);
                notifyVentedSeatStatus(seatZone, nextLevel, false, true);
                notifyShortcutVentedSeatStatus(seatZone, nextLevel, false);
                mComfortSeatFormatter.setVentedPressedNotPressed(seatZone, ventedSeatStatus);
            }
        } else {
            if (ScreenConfig.getInstance().isBevVehicle() && currentLevel == SEAT_LEVEL_ONE) {
                if (ventedSeatStatus != ComfortSeatInterfaceConstants.PressStatus.NOT_PRESSED) {
                    /* No need to show popup in Not Pressed case*/
                    int nextLevel = getNextSeatLevel(getVentedSeatStatus(seatZone), currentLevel);
                    notifyVentedSeatStatus(seatZone, nextLevel, false, true);
                    notifyShortcutVentedSeatStatus(seatZone, nextLevel, false);
                }
                mComfortSeatFormatter.setVentedSeatStatus(seatZone, ventedSeatStatus, isAckRequired);

            } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                if (ventedSeatStatus == ComfortSeatInterfaceConstants.PressStatus.PRESSED) {
                    /* No need to show popup in Not Pressed case*/
                    int nextLevel = getNextSeatLevel(getVentedSeatStatus(seatZone), currentLevel);
                    notifyVentedSeatStatus(seatZone, nextLevel, false, true);
                    notifyShortcutVentedSeatStatus(seatZone, nextLevel, false);
                    mComfortSeatFormatter.setVentedSeatStatus(seatZone, ventedSeatStatus, isAckRequired);
                }
            } else {
                notifyVentedSeatStatus(seatZone, ventedSeatStatus, false, true);
                notifyShortcutVentedSeatStatus(seatZone, ventedSeatStatus, false);
                mComfortSeatFormatter.setVentedSeatStatus(seatZone, ventedSeatStatus, isAckRequired);
            }
        }
        exitLog();
    }

    /**
     * @brief Method to get the vented seat error status.
     * @param seatZone : seat zone.
     * @return int : error status.
     */
    public int getVentedSeatErrorStatus(int seatZone) {
        entryLog();
        mLoggerInstance.info(ComfortSeatServiceLogId
            .COMFORT_SEAT_SERVICE_GET_VENTED_SEAT_ERROR_STATUS, seatZone);
        int status = ComfortSeatInterfaceConstants.INVALID_VALUE;
        if (mSeatCache.containsKey(seatZone)) {
            status = mSeatCache.get(seatZone);
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "vented error status seat zone not found in map");
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_GET_VENTED_SEAT_ERROR_ZONE_NOT_FOUND_IN_MAP);
        }
        exitLog();
        return status;
    }

    /**
     * @brief Method to get the vented seat working condition.
     * @return boolean : working status.
     */
    public boolean getVentedSeatWorkingCondition() {
        entryLog();
        exitLog();
        return mComfortSeatFormatter.getFeatureWorkingStatus();
    }

    /**
     * @brief Method to get heated steering wheel status.
     * @return int : heated steering status.
     */
    public int getHeatedSteeringStatus() {
        entryLog();
        exitLog();
        return mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_WHEEL);
    }

    /**
     * @brief Method to set the heated steering wheel status.
     * @param heatedSteeringStatus : heated steering wheel status.
     */
    public void setHeatedSteeringStatus(int heatedSteeringStatus, boolean isAckRequired) {
        entryLog();
        log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "set heated steering status" + STATUS + heatedSteeringStatus);
        mLoggerInstance.info(ComfortSeatServiceLogId
            .COMFORT_SEAT_SERVICE_SET_HEATED_STEERING_STATUS, heatedSteeringStatus);

        int currentLevel = getHeatedSteeringWheelLevel();
        if (mUtil.isPNetArchitecture()) {
            if (heatedSteeringStatus == ComfortSeatInterfaceConstants.PressStatus.PRESSED) {
                /* No need to show popup in Not Pressed case*/
                int nextLevel = getNextSteeringLevel(getHeatedSteeringStatus(), currentLevel);
                mHtdStrngWlNxtLvl = nextLevel;
                mLoggerInstance.warn(ComfortSeatServiceLogId
                        .COMFORT_SEAT_SERVICE_SET_HEATED_STEERING_STATUS_NEXT_LEVEL, mHtdStrngWlNxtLvl);

                notifyHeatedSteeringStatus(nextLevel, true);
                notifyShortcutSteeringWheelStatus(ComfortSeatFeatureId
                    .HEATED_STEERING_WHEEL, nextLevel, false);
                mComfortSeatFormatter.setHeatedSteeringWheelPressedNotPressed(heatedSteeringStatus, isAckRequired);
            }
        } else {
            if (ScreenConfig.getInstance().isBevVehicle() && currentLevel == SEAT_LEVEL_ONE) {
                if (heatedSteeringStatus != ComfortSeatInterfaceConstants.PressStatus.NOT_PRESSED) {
                    /* No need to show popup in Not Pressed case*/
                    int nextLevel = getNextSteeringLevel(getHeatedSteeringStatus(), currentLevel);
                    notifyHeatedSteeringStatus(nextLevel, true);
                    notifyShortcutSteeringWheelStatus(ComfortSeatFeatureId
                        .HEATED_STEERING_WHEEL, nextLevel, false);
                }
                mComfortSeatFormatter.setHeatedSteeringStatus(heatedSteeringStatus, isAckRequired);
            } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                if (heatedSteeringStatus == ComfortSeatInterfaceConstants.PressStatus.PRESSED) {
                    /* No need to show popup in Not Pressed case*/
                    int nextLevel = getNextSteeringLevel(getHeatedSteeringStatus(), currentLevel);
                    notifyHeatedSteeringStatus(nextLevel, true);
                    notifyShortcutSteeringWheelStatus(ComfortSeatFeatureId
                        .HEATED_STEERING_WHEEL, nextLevel, false);
                    mComfortSeatFormatter.setHeatedSteeringStatus(heatedSteeringStatus, isAckRequired);
                }
            } else {
                notifyHeatedSteeringStatus(heatedSteeringStatus, true);
                notifyShortcutSteeringWheelStatus(ComfortSeatFeatureId
                    .HEATED_STEERING_WHEEL, heatedSteeringStatus, false);
                mComfortSeatFormatter.setHeatedSteeringStatus(heatedSteeringStatus, isAckRequired);
            }
        }
        exitLog();
    }

    /**
     * @brief Method to get the heated steering wheel error status.
     * @return int : error status.
     */
    public int getHeatedSteeringErrorStatus() {
        entryLog();
        exitLog();
        return mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS);
    }

    /**
     * @brief Method to get the heated steering wheel working condition.
     * @return boolean : heated steering wheel working condition.
     */
    public boolean getHeatedSteeringWorkingCondition() {
        entryLog();
        exitLog();
        return mComfortSeatFormatter.getFeatureWorkingStatus();
    }

    /**
     * @brief Method to get the driver side proxi.
     * @return int : driver side status.
     */
    public int getSeatDriverSide() {
        entryLog();
        exitLog();
        /*As per the CFTS044-3558: requirement no need to shift/rotate the drv/psg seat icons based on the driver side
        proxi LHD/RHD */
        return ComfortSeatInterfaceConstants.SeatZone.LEFT;
    }

    /**
     * @brief Method to get driver side for temperature popups
     * @return int : driver side status
     */
    public int getTempDriverSide() {
        entryLog();
        exitLog();
        return mSeatCache.get(VsmServiceInterfaceConstants.Kind.PROXI_DRIVER_SIDE);
    }

    /**
     * @brief Method to get the heated seat level.
     * @param seatSide For which side level is required.
     * @return int : heated seat level.
     */
    public int getHeatedSeatLevel(int seatSide) {
        entryLog();
        exitLog();
        int level;
        if (seatSide == DRIVER) {
            level = FeatureSetServiceManager.getInstance().getComfortIntFeature(ComfortSeatFeatureId
                .DRIVER_HEATED_SEAT_LEVELS);
        } else {
            level = FeatureSetServiceManager.getInstance().getComfortIntFeature(ComfortSeatFeatureId
                .PASS_HEATED_SEAT_LEVELS);
        }
        return level;
    }

    /**
     * @brief Method to get the vented seat level.
     * @param seatSide For which side level is required.
     * @return int : vented seat level.
     */
    public int getVentedSeatLevel(int seatSide) {
        entryLog();
        exitLog();
        int level;
        if (seatSide == DRIVER) {
            level = FeatureSetServiceManager.getInstance().getComfortIntFeature(ComfortSeatFeatureId
                .DRIVER_VENTED_SEAT_LEVELS);
        } else {
            level = FeatureSetServiceManager.getInstance().getComfortIntFeature(ComfortSeatFeatureId
                .PASS_VENTED_SEAT_LEVELS);
        }
        return level;
    }

    /**
     * @brief Method to get the heated steering level.
     * @return int : heated steering level.
     */
    public int getHeatedSteeringWheelLevel() {
        entryLog();
        exitLog();
        return FeatureSetServiceManager.getInstance().getComfortIntFeature(ComfortSeatFeatureId
            .HEATED_STEERING_WHEEL_LEVELS);
    }

    /**
     * @brief This method is to set comfortId and widgetId values.
     * @param  comfortId : comfort Id of item.
     * @param  widgetId : widget Id of shortCut
     */
    public void saveComfortShortCut(int comfortId, int widgetId) {
        entryLog();
        mSeatCache.put(comfortId, widgetId);
        mComfortSeatFormatter.saveComfortShortCut(comfortId, widgetId);
        updateWidgetId(comfortId, widgetId);
        exitLog();
    }

    /**
     * @brief This method is to update the shortcut list with widget Id.
     * @param  comfortId : comfort Id of shortCut
     * @param  widgetId : widgetId of shortCut
     */
    private void updateWidgetId(int comfortId, int widgetId) {
        if (mComfortShortcutList != null && !mComfortShortcutList.isEmpty()) {
            for (int i = 0; i < mComfortShortcutList.size(); i++) {
                if (mComfortShortcutList.get(i) != null && mComfortShortcutList.get(i).getComfortId() == comfortId) {
                    mComfortShortcutList.get(i).setWidgetId(widgetId);
                }
            }
        }
    }

    /**
     * @brief This method is to update the shortcut list with widget Id.
     * @param  comfortId : comfort Id of shortCut
     * @param  status : status of Comfort feature
     */
    private ComfortShortcutOption getUpdatedShortcutListItem(int comfortId, int status) {
        entryLog();
        ComfortShortcutOption comfortShortcutOption = null;
        ArrayList<ComfortShortcutOption> shortcutList = new ArrayList<>();
        shortcutList.addAll(mComfortShortcutList);
        if (shortcutList != null && !shortcutList.isEmpty()) {
            for (int i = 0; i < shortcutList.size(); i++) {
                if ((shortcutList.get(i) != null) && shortcutList.get(i).getComfortId() == comfortId
                    && shortcutList.get(i).getWidgetId() != ComfortSeatInterfaceConstants.INVALID_VALUE) {
                    shortcutList.get(i).setComfortStatus(status);
                    comfortShortcutOption = shortcutList.get(i);
                }
            }
        } else {
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "shortcutList is empty");
        }
        exitLog();
        return comfortShortcutOption;
    }

    /**
     * @brief This interface is to delete the shortcut.
     * @param  widgetIdList : widgetId of shortCut
     */
    public void deleteComfortShortCut(int[] widgetIdList) {
        entryLog();
        for (Map.Entry<Integer, Integer> entry : mSeatCache.getComfortSeatCacheMap().entrySet()) {
            for (int widgetId : widgetIdList) {
                if (isComfortSeatShortcutKind(entry.getKey()) && entry.getValue().equals(widgetId)) {
                    mComfortSeatFormatter.deleteComfortShortCut(entry.getKey());
                    mSeatCache.put(entry.getKey(), ComfortSeatInterfaceConstants.INVALID_VALUE);
                    getComfortShortcutList();
                }
            }
        }
        exitLog();
    }

    /**
     * @brief This interface used to update the new widget id.
     * @param comfortId : Shortcut Comfort Id
     * @param widgetId : updated widgetId
     */
    public void updateShortcutWidgetId(int comfortId, int widgetId) {
        if (mContext != null) {
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "updateShortcutWidgetId "
                + widgetId + " comfort Id " + comfortId);
            saveComfortShortCut(comfortId, widgetId);
            getComfortShortcutList();
            mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_SHORTCUT_NOTIFY_UPDATE_LIST,
                    "ComfortId " + comfortId + " widgetId "
                            + widgetId + " size : " + mComfortShortcutList.size());
            int[] widgetIdArr = new int[]{widgetId};
            Bundle bundle = new Bundle();
            bundle.putString(ComfortSeatInterfaceConstants.KEY_COMFORT_UPDATE_ACTION,
                ComfortSeatInterfaceConstants.ACTION_COMFORT_UPDATE_LIST);
            bundle.putSerializable(ComfortSeatInterfaceConstants.KEY_COMFORT_SHORTCUT_LIST,
                mComfortShortcutList);
            bundle.putIntArray(ComfortSeatInterfaceConstants.KEY_WIDGET_IDS, widgetIdArr);
            bundle.putInt(ComfortSeatInterfaceConstants.KEY_VEHICLE_MODEL, getVehicleModel());
            bundle.putInt(ComfortSeatInterfaceConstants.KEY_DRIVER_SIDE, getSeatDriverSide());
            sendBroadcastToHmi(mContext, bundle);
        } else {
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "Context is null in updateShortcutWidgetId " + widgetId + " comfort Id " + comfortId);
        }
        exitLog();
    }

    /**
     * @brief This interface used to update the shortcut status value.
     * @param comfortId : Comfort Shortcut feature Id
     * @param seatStatus : Seat feature status
     * @param isDriverDistractionStatus : Boolean to know whether status is DD
     */
    public void updateSeatShortcutStatus(int comfortId, int seatStatus, boolean isDriverDistractionStatus) {
        entryLog();

        mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_SHORTCUT_NOTIFY_STATUS,
                "ComfortId " + comfortId + " seatStatus " + seatStatus);

        getComfortShortcutList();
        if (!mComfortShortcutList.isEmpty() && !isSeatFailedStatus(comfortId)) {
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "updateSeatShortcutStatus" + comfortId);

            switch (comfortId) {
                case ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT:
                case ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT:
                case ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT:
                case ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT:
                case ComfortSeatFeatureId.HEATED_STEERING_WHEEL:
                    comfortId = getComfortShortcutFeatureId(comfortId);
                    break;
                case ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS:
                case ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS:
                case ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS:
                case ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS:
                case ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS:
                    comfortId = getComfortShortcutFeatureId(comfortId);
                    seatStatus = (seatStatus == ComfortSeatServiceConstants.DEFAULT_INITIAL_VALUE_ONE
                        ? ComfortSeatServiceConstants.COMFORT_SHORTCUT_FAIL_STATUS
                        : getComfortSeatStatus(comfortId));
                    TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "updateSeatShortcutStatus seatStatus:" + seatStatus);
                    break;
                default:
                    TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        " Invalid Comfort Feature Id");
            }

            ComfortShortcutOption comfortShortcutOption = getUpdatedShortcutListItem(comfortId, seatStatus);

            if (comfortShortcutOption != null && mContext != null) {
                int maxLevel = getComfortSeatMaxLevel(comfortId);
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "send Broadcast ACTION_SHORTCUT_UPDATE_VIEW maxLevel " + maxLevel + "isDriverDistractionStatus "
                                                     + isDriverDistractionStatus);

                mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_SHORTCUT_NOTIFY_UPDATE_ITEM,
                        "ComfortId " + comfortId + " seatStatus "
                                + seatStatus + " comfortShortcutOption : "
                                + comfortShortcutOption.getComfortStatus());
                Bundle bundle = new Bundle();
                bundle.putString(ComfortSeatInterfaceConstants.KEY_COMFORT_UPDATE_ACTION,
                    ComfortSeatInterfaceConstants.ACTION_COMFORT_UPDATE_ITEM);
                bundle.putParcelable(ComfortSeatInterfaceConstants.KEY_COMFORT_SHORTCUT_LIST_ITEM,
                    comfortShortcutOption);
                bundle.putInt(ComfortSeatInterfaceConstants.KEY_VEHICLE_MODEL, getVehicleModel());
                bundle.putInt(ComfortSeatInterfaceConstants.KEY_COMFORT_MAX_LEVEL, maxLevel);
                bundle.putBoolean(ComfortSeatInterfaceConstants.KEY_COMFORT_SHORTCUT_IS_DD_STATUS,
                    isDriverDistractionStatus);
                bundle.putInt(ComfortSeatInterfaceConstants.KEY_DRIVER_SIDE, getSeatDriverSide());
                sendBroadcastToHmi(mContext, bundle);
            } else if (mContext == null) {
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "Context is null in updateSeatShortcutStatus comfort Id "
                        + comfortId + " seatStatus " + seatStatus);
            } else {
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "comfortShortcutOption is null");
            }
        } else if (mComfortShortcutList.isEmpty() && mShortcutRetryLimit > 0) {
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "mComfortShortcutList is empty");
            mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_SHORTCUT_NOTIFY_UPDATE_ITEM,
                    " Comfort shortcut list is empty ");
            /*Handling reboot delay*/
            int finalComfortId = comfortId;
            int finalSeatStatus = seatStatus;
            mDelayHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    updateSeatShortcutStatus(finalComfortId, finalSeatStatus, isDriverDistractionStatus);
                    mShortcutRetryLimit--;
                }
            }, COMFORT_SHORTCUT_RETRY_DELAY);
        } else {
            if (mShortcutRetryLimit <= 0) {
                mLoggerInstance.warn(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_SHORTCUT_RETRY_LIMIT_REACHED);
            }
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "case not handled");
        }
        exitLog();
    }


    /**
     * @brief Method to check whether the Kind is Comfort feature property
     * @param kind : Setting Id.
     * @return boolean Comfort Seats feature or not
     */
    private boolean isComfortSeatShortcutKind(int kind) {
        return kind == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT
            || kind == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT
            || kind == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT
            || kind == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT
            || kind == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL;
    }


    /**
     * @brief Method to check whether Error status is true for Seat Property. This is to prevent
     *        shortcut from getting updated with Seat property status while Error status is received as 1.
     * @return boolean : Error status.
     */
    public boolean isSeatFailedStatus(int comfortId) {
        entryLog();
        boolean isErrorStatus = false;
        int comfortErrorProperty = ComfortSeatServiceConstants.INVALID_INT_VALUE;
        switch (comfortId) {
            case ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT:
                comfortErrorProperty = ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS;
                break;
            case ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT:
                comfortErrorProperty = ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS;
                break;
            case ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT:
                comfortErrorProperty = ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS;
                break;
            case ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT:
                comfortErrorProperty = ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS;
                break;
            case ComfortSeatFeatureId.HEATED_STEERING_WHEEL:
                comfortErrorProperty = ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS;
                break;
            default:
                TraceLog.log(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, " Invalid seat property");
        }
        if (comfortErrorProperty != ComfortSeatServiceConstants.INVALID_INT_VALUE) {
            isErrorStatus = (mSeatCache.get(comfortErrorProperty)
                == ComfortSeatServiceConstants.DEFAULT_INITIAL_VALUE_ONE);
        }
        exitLog();
        return isErrorStatus;
    }

    /**
     * @brief Method to get the vehicle model.
     * @return int : vehicle model.
     */
    public int getVehicleModel() {
        entryLog();
        exitLog();
        return mSeatCache.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
    }

    /**
     * @brief Method to get the vehicle model.
     * @return int : vehicle model.
     */
    public int getCanArchitecture() {
        entryLog();
        exitLog();
        return mSeatCache.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE);
    }

    /**
     * @brief Method to set Shortcut appWidgetIds
     */
    public void updateAppWidgetIds(int[] appWidgetIds) {
        entryLog();
        mAppWidgetIds = appWidgetIds;
        TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "updateAppWidgetIds "
                + Arrays.toString(mAppWidgetIds));
        exitLog();
    }

    /**
     * @brief Method to notify Shortcut Receiver after init complete event
     */
    public void updateInitialListToHmi() {
        entryLog();
        getComfortShortcutList();
        if (mContext != null) {
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "send Broadcast ACTION_COMFORT_INIT_COMPLETED ");
            mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_SHORTCUT_NOTIFY_INIT_COMPLETE,
                    "send Broadcast ACTION_COMFORT_INIT_COMPLETED list status : ");
            Bundle bundle = new Bundle();
            bundle.putString(ComfortSeatInterfaceConstants.KEY_COMFORT_UPDATE_ACTION,
                    ComfortSeatInterfaceConstants.ACTION_COMFORT_INIT_COMPLETED);
            bundle.putSerializable(ComfortSeatInterfaceConstants.KEY_COMFORT_SHORTCUT_LIST,
                    mComfortShortcutList);
            bundle.putIntArray(ComfortSeatInterfaceConstants.KEY_WIDGET_IDS, mAppWidgetIds);
            bundle.putInt(ComfortSeatInterfaceConstants.KEY_VEHICLE_MODEL, getVehicleModel());
            bundle.putInt(ComfortSeatInterfaceConstants.KEY_DRIVER_SIDE, getSeatDriverSide());
            sendBroadcastToHmi(mContext, bundle);
        } else {
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "Context is null in updateInitialisationComplete ");
            mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_SHORTCUT_NOTIFY_INIT_FAILED);
        }
        exitLog();
    }

    /**
     * @brief Method to notify the heated seat status.
     * @param seatZone : seat zone.
     * @param heatedSeatStatus : Value of the status.
     */
    @Override
    public void notifyHeatedSeatStatus(int seatZone, int heatedSeatStatus, boolean isHeatandVentChanged,
                                       boolean isPopupRequired) {
        entryLog();
        log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "notify heated seat status seat zone: " + seatZone + STATUS + heatedSeatStatus);
        mLoggerInstance.info(ComfortSeatServiceLogId
            .COMFORT_SEAT_SERVICE_NOTIFY_HEATED_SEAT_STATUS, new Integer[]{seatZone, heatedSeatStatus});
        TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "notifyHeatedSeatStatus seat zone: " + seatZone + STATUS
                        + heatedSeatStatus + " isPopupRequired " + isPopupRequired);
        int ventedSts;
        if (seatZone == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT) {
            ventedSts = getVentedSeatStatus(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT);
        } else {
            ventedSts = getVentedSeatStatus(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT);
        }

        try {
            if (isHeatandVentChanged && !ClimatePopUpController.getInstance().isSeatStatusBarPopup()) {
                handleSeatChangeOnPopup(seatZone, heatedSeatStatus, ventedSts, isPopupRequired);
            } else {
                ClimatePopUpController.getInstance().notifyHeatedSeatStatus(seatZone,
                        heatedSeatStatus, isPopupRequired);
            }
        } catch (StatusUpdateException e) {
            e.printStackTrace();
        }
        Bundle bundle = new Bundle();
        bundle.putInt("kind", seatZone);
        bundle.putInt(VALUE, heatedSeatStatus);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallBackMap);
            mHandler.sendMessage(msg);
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, NULL_HANDLER);
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_NOTIFY_HEATED_SEAT_STATUS_HANDLER_NULL);
        }

        RemoteCallbackList<IComfortSeatServiceListener> remoteCallbackList = mPropertyRemoteCallbackMap
            .get(seatZone);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = ComfortSeatServiceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyHeatedSeatStatus(seatZone, heatedSeatStatus);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        }

        /*
         * Notifying the data details to control interface.*/
        if (ControlNotificationManager.getNotifier() != null) {
            ControlNotificationManager.getNotifier()
                .notifyHeatedSeatStatus(seatZone, heatedSeatStatus);
        } else {
            TraceLog.log(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "getNotifier is null");
        }
        exitLog();
    }

    /**
     * @brief This interface notify the change in heated seat status.
     * @param comfortId         : seat zone.
     * @param heatedSeatStatus : Value of the status.
     * @param isDriverDistractionStatus : Boolean to know whether status is DD
     */
    @Override
    public void notifyShortcutHeatedSeatStatus(int comfortId, int heatedSeatStatus, boolean isDriverDistractionStatus) {
        entryLog();
        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "notifyShortcutHeatedSeatStatus");
        updateSeatShortcutStatus(comfortId, heatedSeatStatus, isDriverDistractionStatus);
        exitLog();
    }

    /**
     * @brief This interface notify the change in vented seat status.
     * @param comfortId    : seat zone.
     * @param status : error status.
     * @param isDriverDistractionStatus : Boolean to know whether status is DD
     */
    @Override
    public void notifyShortcutVentedSeatStatus(int comfortId, int status, boolean isDriverDistractionStatus) {
        entryLog();
        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "notifyShortcutVenedSeatStatus");
        updateSeatShortcutStatus(comfortId, status, isDriverDistractionStatus);
        exitLog();
    }

    /**
     * @brief This interface notify the change in vented seat status.
     * @param comfortId : Comfort property id
     * @param status : error status.
     * @param isDriverDistractionStatus : Boolean to know whether status is DD
     */
    @Override
    public void notifyShortcutSteeringWheelStatus(int comfortId, int status, boolean isDriverDistractionStatus) {
        entryLog();
        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "notifyShortcutHeatedSteeringWheelStatus");
        updateSeatShortcutStatus(comfortId, status, isDriverDistractionStatus);
        exitLog();
    }

    /**
     * @brief Method to notify the heated seat error status.
     * @param seatZone : seat zone.
     * @param errorStatus : error status.
     */
    @Override
    public void notifyHeatedSeatErrorStatus(int seatZone, int errorStatus) {
        entryLog();
        log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "notify heated seat error status seat zone: " + seatZone + STATUS + errorStatus);
        mLoggerInstance.info(ComfortSeatServiceLogId
            .COMFORT_SEAT_SERVICE_NOTIFY_HEATED_SEAT_ERROR_STATUS, new Integer[]{seatZone, errorStatus});

        /**
         * Notifying the data details.*/
        try {
            ClimatePopUpController.getInstance().notifyHeatedSeatErrorStatus(seatZone, errorStatus);
        } catch (StatusUpdateException e) {
            mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_STATUS_UPDATE_EXCEPTION,
                "Zone " + seatZone + " Status " + errorStatus);
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, e.getMessage());
        }

        Bundle bundle = new Bundle();
        bundle.putInt("kind", seatZone);
        bundle.putInt(VALUE, errorStatus);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallBackMap);
            mHandler.sendMessage(msg);
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, NULL_HANDLER);
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_NOTIFY_HEATED_SEAT_ERROR_STATUS_HANDLER_NULL);
        }

        RemoteCallbackList<IComfortSeatServiceListener> remoteCallbackList = mPropertyRemoteCallbackMap
            .get(seatZone);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = ComfortSeatServiceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyHeatedSeatErrorStatus(seatZone, errorStatus);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        }


        /*
         * Notifying the data details to control interface.*/
        if (ControlNotificationManager.getNotifier() != null) {
            ControlNotificationManager.getNotifier()
                .notifyHeatedSeatErrorStatus(seatZone, errorStatus);
        } else {
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "Notification Handler is null");
            mLoggerInstance.info(ComfortSeatServiceLogId
                    .COMFORT_SEAT_SERVICE_NOTIFICATION_HANDLER_NULL, "Notification Handler is null");
        }
        exitLog();
    }

    /**
     * @brief Method to notify the heated seat working condition.
     * @param workingStatus : working status.
     */
    @Override
    public void notifyHeatedSeatWorkingCondition(boolean workingStatus) {
        entryLog();
        log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "notify heated seat working condition status: " + workingStatus);
        mLoggerInstance.info(ComfortSeatServiceLogId
            .COMFORT_SEAT_SERVICE_NOTIFY_HEATED_SEAT_WORKING_CONDITION, workingStatus);
        Bundle bundle = new Bundle();
        bundle.putInt("kind", ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS);
        bundle.putInt(VALUE, ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS);
        bundle.putBoolean(WORKING_STATUS, workingStatus);

        /*
         * Updating the working condition for popup and statusbar*/

        try {
            ClimatePopUpController.getInstance().notifyHeatedSeatErrorStatus(ComfortSeatFeatureId
                    .FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS,
                mSeatCache.get(ComfortSeatFeatureId
                    .FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS));
            ClimatePopUpController.getInstance().notifyHeatedSeatErrorStatus(ComfortSeatFeatureId
                    .FRONT_LEFT_HEATED_SEAT_ERROR_STATUS,
                mSeatCache.get(ComfortSeatFeatureId
                    .FRONT_LEFT_HEATED_SEAT_ERROR_STATUS));
        } catch (StatusUpdateException e) {
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, e.getMessage());
        }


        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallBackMap);
            mHandler.sendMessage(msg);
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, NULL_HANDLER);
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_NOTIFY_HEATED_SEAT_WORKING_CONDITION_HANDLER_NULL);
        }

        RemoteCallbackList<IComfortSeatServiceListener> remoteCallbackList = mPropertyRemoteCallbackMap
            .get(ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = ComfortSeatServiceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyHeatedSeatWorkingCondition(workingStatus);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        }

        /*
         * Notifying the data details to control interface.*/
        if (ControlNotificationManager.getNotifier() != null) {
            ControlNotificationManager.getNotifier()
                .notifyHeatedSeatWorkingCondition(workingStatus);
        } else {
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "Notification Handler is null");
            mLoggerInstance.info(ComfortSeatServiceLogId
                    .COMFORT_SEAT_SERVICE_NOTIFICATION_HANDLER_NULL, "Notification Handler is null");
        }

        exitLog();
    }

    /**
     * @brief Method to notify the vented seat status.
     * @param seatZone : seat zone.
     * @param ventedSeatStatus : vented status.
     * @param isPopupRequired : Value to show popup.
     */
    @Override
    public void notifyVentedSeatStatus(int seatZone, int ventedSeatStatus,
                                       boolean isHeatandVentChanged, boolean isPopupRequired) {
        entryLog();
        log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "notify vented seat status seatZone: " + seatZone + STATUS + ventedSeatStatus);
        mLoggerInstance.info(ComfortSeatServiceLogId
            .COMFORT_SEAT_SERVICE_NOTIFY_VENTED_SEAT_STATUS, new Integer[]{seatZone, ventedSeatStatus});

        TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "notify vented seat status seat zone: " + seatZone + STATUS
                        + ventedSeatStatus + " isPopupRequired " + isPopupRequired);
        int heatedSts;
        if (seatZone == ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT) {
            heatedSts = getHeatedSeatStatus(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT);
        } else {
            heatedSts = getHeatedSeatStatus(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT);
        }

        try {
            if (isHeatandVentChanged && !ClimatePopUpController.getInstance().isSeatStatusBarPopup()) {
                handleSeatChangeOnPopup(seatZone, heatedSts, ventedSeatStatus, isPopupRequired);
            } else {
                ClimatePopUpController.getInstance().notifyVentedSeatStatus(seatZone,
                        ventedSeatStatus, isPopupRequired);
            }
        } catch (StatusUpdateException e) {
            e.printStackTrace();
            mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_STATUS_UPDATE_EXCEPTION,
                "Zone " + seatZone + " Status " + ventedSeatStatus);
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, e.getMessage());
        }

        Bundle bundle = new Bundle();
        bundle.putInt("kind", seatZone);
        bundle.putInt(VALUE, ventedSeatStatus);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallBackMap);
            mHandler.sendMessage(msg);
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, NULL_HANDLER);
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_NOTIFY_VENTED_SEAT_STATUS_HANDLER_NULL);
        }

        RemoteCallbackList<IComfortSeatServiceListener> remoteCallbackList = mPropertyRemoteCallbackMap
            .get(seatZone);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = ComfortSeatServiceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyVentedSeatStatus(seatZone, ventedSeatStatus);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        }

        /*
         * Notifying the data details to control interface.*/
        if (ControlNotificationManager.getNotifier() != null) {
            ControlNotificationManager.getNotifier()
                .notifyVentedSeatStatus(seatZone, ventedSeatStatus);
        } else {
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "Notification Handler is null");
            mLoggerInstance.info(ComfortSeatServiceLogId
                    .COMFORT_SEAT_SERVICE_NOTIFICATION_HANDLER_NULL, "Notification Handler is null");
        }

        exitLog();
    }

    /**
     * @brief Method to notify the vented seat error status.
     * @param seatZone : seat zone.
     * @param errorStatus : error status.
     */
    @Override
    public void notifyVentedSeatErrorStatus(int seatZone, int errorStatus) {
        entryLog();
        log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "notify vented seat error status seat zone: " + seatZone + STATUS + errorStatus);
        mLoggerInstance.info(ComfortSeatServiceLogId
            .COMFORT_SEAT_SERVICE_NOTIFY_VENTED_SEAT_ERROR_STATUS, new Integer[]{seatZone, errorStatus});

        Bundle bundle = new Bundle();
        bundle.putInt("kind", seatZone);
        bundle.putInt(VALUE, errorStatus);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallBackMap);
            mHandler.sendMessage(msg);
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, NULL_HANDLER);
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_NOTIFY_VENTED_SEAT_ERROR_STATUS_HANDLER_NULL);
        }

        RemoteCallbackList<IComfortSeatServiceListener> remoteCallbackList = mPropertyRemoteCallbackMap
            .get(seatZone);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = ComfortSeatServiceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyVentedSeatErrorStatus(seatZone, errorStatus);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        }

        /*
         * Notifying the data details to control interface.*/
        if (ControlNotificationManager.getNotifier() != null) {
            ControlNotificationManager.getNotifier()
                .notifyVentedSeatErrorStatus(seatZone, errorStatus);
        } else {
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "Notification Handler is null");
            mLoggerInstance.info(ComfortSeatServiceLogId
                    .COMFORT_SEAT_SERVICE_NOTIFICATION_HANDLER_NULL, "Notification Handler is null");
        }

        /**
         * Notifying the data details.*/
        try {
            ClimatePopUpController.getInstance().notifyVentedSeatErrorStatus(seatZone, errorStatus);
        } catch (StatusUpdateException e) {
            mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_STATUS_UPDATE_EXCEPTION,
                "Zone " + seatZone + " Status " + errorStatus);
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, e.getMessage());
        }
        exitLog();
    }

    /**
     * @brief Method to notify the vented seat working condition.
     * @param workingStatus : working status.
     */
    @Override
    public void notifyVentedSeatWorkingCondition(boolean workingStatus) {
        entryLog();
        log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "notify vented seat working condition status: " + workingStatus);
        mLoggerInstance.info(ComfortSeatServiceLogId
            .COMFORT_SEAT_SERVICE_NOTIFY_VENTED_SEAT_WORKING_CONDITION, workingStatus);
        Bundle bundle = new Bundle();
        bundle.putInt("kind", ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS);
        bundle.putInt(VALUE, ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS);
        bundle.putBoolean(WORKING_STATUS, workingStatus);

        /*
         * Updating the working condition for popup and statusbar*/

        try {
            ClimatePopUpController.getInstance().notifyVentedSeatErrorStatus(ComfortSeatFeatureId
                    .FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS,
                mSeatCache.get(ComfortSeatFeatureId
                    .FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS));
            ClimatePopUpController.getInstance().notifyVentedSeatErrorStatus(ComfortSeatFeatureId
                    .FRONT_LEFT_VENTED_SEAT_ERROR_STATUS,
                mSeatCache.get(ComfortSeatFeatureId
                    .FRONT_LEFT_VENTED_SEAT_ERROR_STATUS));
        } catch (StatusUpdateException e) {
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, e.getMessage());
        }


        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallBackMap);
            mHandler.sendMessage(msg);
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, NULL_HANDLER);
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_NOTIFY_VENTED_SEAT_WORKING_CONDITION_HANDLER_NULL);
        }

        RemoteCallbackList<IComfortSeatServiceListener> remoteCallbackList = mPropertyRemoteCallbackMap
            .get(ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = ComfortSeatServiceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyVentedSeatWorkingCondition(workingStatus);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        }

        /*
         * Notifying the data details to control interface.*/
        if (ControlNotificationManager.getNotifier() != null) {
            ControlNotificationManager.getNotifier()
                .notifyVentedSeatWorkingCondition(workingStatus);
        } else {
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "Notification Handler is null");
            mLoggerInstance.info(ComfortSeatServiceLogId
                    .COMFORT_SEAT_SERVICE_NOTIFICATION_HANDLER_NULL, "Notification Handler is null");
        }
        exitLog();
    }

    /**
     * @brief Method to notify the heated steering status.
     * @param heatedSteeringStatus : status value.
     * @param isPopupRequired : Value to show popup.
     */
    @Override
    public void notifyHeatedSteeringStatus(int heatedSteeringStatus, boolean isPopupRequired) {
        entryLog();
        log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "notify heated steering status : " + heatedSteeringStatus);
        mLoggerInstance.info(ComfortSeatServiceLogId
            .COMFORT_SEAT_SERVICE_NOTIFY_HEATED_STEERING_STATUS, heatedSteeringStatus);
        TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "notifyHeatedSteeringStatus: " + heatedSteeringStatus + " isPopupRequired " + isPopupRequired);

        /**
         * Notifying vented the data details.
         *
         */
        try {
            ClimatePopUpController.getInstance().notifyHeatedSteeringStatus(heatedSteeringStatus, isPopupRequired);
        } catch (StatusUpdateException e) {
            mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_STATUS_UPDATE_EXCEPTION,
                "Status " + heatedSteeringStatus);
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, e.getMessage());
        }

        Bundle bundle = new Bundle();
        bundle.putInt("kind", ComfortSeatFeatureId.HEATED_STEERING_WHEEL);
        bundle.putInt(VALUE, heatedSteeringStatus);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallBackMap);
            mHandler.sendMessage(msg);
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, NULL_HANDLER);
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_NOTIFY_HEATED_STEERING_STATUS_HANDLER_NULL);
        }

        RemoteCallbackList<IComfortSeatServiceListener> remoteCallbackList = mPropertyRemoteCallbackMap
            .get(ComfortSeatFeatureId.HEATED_STEERING_WHEEL);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = ComfortSeatServiceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyHeatedSteeringStatus(heatedSteeringStatus);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        }

        /*
         * Notifying the data details to control interface.*/
        if (ControlNotificationManager.getNotifier() != null) {
            ControlNotificationManager.getNotifier()
                .notifyHeatedSteeringStatus(heatedSteeringStatus);
        } else {
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "Notification Handler is null");
            mLoggerInstance.info(ComfortSeatServiceLogId
                    .COMFORT_SEAT_SERVICE_NOTIFICATION_HANDLER_NULL, "Notification Handler is null");
        }

        exitLog();
    }

    /**
     * @brief Method to notify the heated steering error status.
     * @param errorStatus : error status.
     */
    @Override
    public void notifyHeatedSteeringErrorStatus(int errorStatus) {
        entryLog();
        log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "notify heated steering error status" + STATUS + errorStatus);
        mLoggerInstance.info(ComfortSeatServiceLogId
            .COMFORT_SEAT_SERVICE_NOTIFY_HEATED_STEERING_ERROR_STATUS, errorStatus);

        /**
         * Notifying the data details.*/
        try {
            ClimatePopUpController.getInstance().notifyHeatedSteeringErrorStatus(errorStatus);
        } catch (StatusUpdateException e) {
            mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_STATUS_UPDATE_EXCEPTION,
                "Status " + errorStatus);
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, e.getMessage());
        }


        Bundle bundle = new Bundle();
        bundle.putInt("kind", ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS);
        bundle.putInt(VALUE, errorStatus);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallBackMap);
            mHandler.sendMessage(msg);
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, NULL_HANDLER);
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_NOTIFY_HEATED_STEERING_ERROR_STATUS_HANDLER_NULL);
        }

        RemoteCallbackList<IComfortSeatServiceListener> remoteCallbackList = mPropertyRemoteCallbackMap
            .get(ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = ComfortSeatServiceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyHeatedSteeringErrorStatus(errorStatus);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        }

        /*
         * Notifying the data details to control interface.*/
        if (ControlNotificationManager.getNotifier() != null) {
            ControlNotificationManager.getNotifier()
                .notifyHeatedSteeringErrorStatus(errorStatus);
        } else {
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "Notification Handler is null");
            mLoggerInstance.info(ComfortSeatServiceLogId
                    .COMFORT_SEAT_SERVICE_NOTIFICATION_HANDLER_NULL, "Notification Handler is null");
        }

        exitLog();
    }

    /**
     * @brief Method to notify the heated steering working condition.
     * @param workingCondition : working status.
     */
    @Override
    public void notifyHeatedSteeringWorkingCondition(boolean workingCondition) {
        entryLog();
        log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "notify heated steering working condition status: " + workingCondition);
        mLoggerInstance.info(ComfortSeatServiceLogId
            .COMFORT_SEAT_SERVICE_NOTIFY_HEATED_STEERING_WORKING_CONDITION, workingCondition);
        Bundle bundle = new Bundle();
        bundle.putInt("kind", ComfortSeatFeatureId.HEATED_STEERING_WHEEL_WORKING_STATUS);
        bundle.putInt(VALUE, ComfortSeatFeatureId.HEATED_STEERING_WHEEL_WORKING_STATUS);
        bundle.putBoolean(WORKING_STATUS, workingCondition);

        /*
         * @brief Method to update the working condition.*/
        try {
            ClimatePopUpController.getInstance().notifyHeatedSteeringErrorStatus(
                mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS));
        } catch (StatusUpdateException e) {
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, e.getMessage());
        }

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallBackMap);
            mHandler.sendMessage(msg);
        } else {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, NULL_HANDLER);
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_NOTIFY_HEATED_STEERING_WORKING_CONDITION_HANDLER_NULL);
        }

        RemoteCallbackList<IComfortSeatServiceListener> remoteCallbackList = mPropertyRemoteCallbackMap
            .get(ComfortSeatFeatureId.HEATED_STEERING_WHEEL_WORKING_STATUS);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = ComfortSeatServiceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyHeatedSteeringWorkingCondition(
                            workingCondition);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        }

        /*
         * Notifying the data details to control interface.*/

        if (ControlNotificationManager.getNotifier() != null) {
            ControlNotificationManager.getNotifier()
                .notifyHeatedSteeringWorkingCondition(workingCondition);
        } else {
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "Notification Handler is null");
            mLoggerInstance.info(ComfortSeatServiceLogId
                    .COMFORT_SEAT_SERVICE_NOTIFICATION_HANDLER_NULL, "Notification Handler is null");
        }

        exitLog();
    }

    /**
     * @brief This interface notify the change in status bar vented seat .
     * @param seatZone         : seat zone.
     * @param ventedSeatStatus : value of the status.
     */
    @Override
    public void notifyStatusBarVentedSeatStatus(int seatZone, int ventedSeatStatus) {
        entryLog();
        log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "notify status bar vented seat status seatZone: " + seatZone + STATUS + ventedSeatStatus);

        /*Notifying vented the data details.*/
        try {
            ClimatePopUpController.getInstance().notifyStatusBarVentedSeatStatus(seatZone, ventedSeatStatus);
        } catch (StatusUpdateException e) {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "Exception in notify status bar vented seat status seatZone: " + seatZone
                    + STATUS + ventedSeatStatus);
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, e.getMessage());
        }
    }

    /**
     * @brief This interface notify the change in status bar heated seat .
     * @param seatZone         : seat zone.
     * @param heatedSeatStatus : value of the status.
     */
    @Override
    public void notifyStatusBarHeatedSeatStatus(int seatZone, int heatedSeatStatus) {
        entryLog();
        log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "notify status bar heated seat status seat zone: " + seatZone + STATUS
                + heatedSeatStatus);

        /**
         * Notifying the data details.*/
        try {
            ClimatePopUpController.getInstance().notifyStatusBarHeatedSeatStatus(seatZone, heatedSeatStatus);
        } catch (StatusUpdateException e) {
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "Exception in notify status bar heated seat status seat zone: " + seatZone
                    + STATUS + heatedSeatStatus);
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, e.getMessage());
        }

    }

    /**
     * @brief This interface notify the change in screen off .
     * @param status : status of screen.
     */
    @Override
    public void notifyScreenOff(int status) {
        entryLog();
        log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "notify screen off status: " + ComfortSeatInterfaceConstants.SCREEN_OFF + STATUS + status);
        Bundle bundle = new Bundle();
        bundle.putInt("kind", ComfortSeatInterfaceConstants.SCREEN_OFF);
        bundle.putInt(VALUE, status);


        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallBackMap);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, NULL_HANDLER);
        }

        RemoteCallbackList<IComfortSeatServiceListener> remoteCallbackList = mPropertyRemoteCallbackMap
            .get(ComfortSeatFeatureId.HEATED_STEERING_WHEEL_WORKING_STATUS);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = ComfortSeatServiceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyScreenOff(
                            ComfortSeatInterfaceConstants.SCREEN_OFF, status);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        }

        exitLog();
    }

    /**
     * Notifies state change in driver distraction
     * @param judgementType : Judgement type.
     * @param value : value of the status.
     */
    @Override
    public void notifyDriverDistractionStatus(int judgementType, int value) {
        entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt("kind", judgementType);
        bundle.putInt(VALUE, value);

        log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "notifyDriverDistractionStatus: " + judgementType + STATUS
                + value);

        Message msg = new Message();
        msg.setData(bundle);
        if (mHandler != null) {
            mHandler.setCallbackListener(mCallBackMap);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, NULL_HANDLER);
        }

        RemoteCallbackList<IComfortSeatServiceListener> remoteCallbackList = mPropertyRemoteCallbackMap
            .get(judgementType);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = ComfortSeatServiceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyDriverDistractionStatus(judgementType, value);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        }
        exitLog();
    }

    /**
     * @brief Handler class for Comfort Seat service Notification
     */
    private static class ComfortSeatNotificationHandler extends Handler {

        /**
         * Variable contains reference of LogUtility.
         */
        private LogUtility mLoggerInstance;

        /**
         * Weak reference object
         */
        private WeakReference<RemoteCallbackList<IComfortSeatServiceListener>> mCallback;

        /**
         * @brief Method to set callback reference of list of IComfortSeatServiceListener.
         * @param callback : IComfortSeatServiceListener callback list.
         */
        public void setCallbackListener(RemoteCallbackList<IComfortSeatServiceListener> callback) {
            mCallback = new WeakReference<>(callback);
        }

        /**
         * @breif This method executes handler specified task
         * @param msg : Instance of message bundle.
         */
        @Override
        public void handleMessage(Message msg) {
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
            Bundle bundle = msg.getData();
            int kind = bundle.getInt("kind");
            int status = bundle.getInt(VALUE);
            log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "notification handler, handle message key : " + kind + ",status : " + status);
            mLoggerInstance.info(ComfortSeatServiceLogId
                .COMFORT_SEAT_SERVICE_NOTIFY_HANDLER_MESSAGE);
            RemoteCallbackList<IComfortSeatServiceListener> callback = mCallback.get();

            if (callback != null) {
                int broadcastCount = callback.beginBroadcast();
                for (int index = 0; index < broadcastCount; index++) {
                    try {
                        switch (kind) {
                            case ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT:
                            case ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT:
                                callback.getBroadcastItem(index).notifyHeatedSeatStatus(kind, status);
                                break;
                            case ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS:
                            case ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS:
                                callback.getBroadcastItem(index).notifyHeatedSeatErrorStatus(kind, status);
                                break;
                            case ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT:
                            case ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT:
                                callback.getBroadcastItem(index).notifyVentedSeatStatus(kind, status);
                                break;
                            case ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS:
                            case ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS:
                                callback.getBroadcastItem(index).notifyVentedSeatErrorStatus(kind, status);
                                break;
                            case ComfortSeatFeatureId.HEATED_STEERING_WHEEL:
                                callback.getBroadcastItem(index).notifyHeatedSteeringStatus(status);
                                break;
                            case ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS:
                                callback.getBroadcastItem(index).notifyHeatedSteeringErrorStatus(status);
                                break;
                            case ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS:
                                callback.getBroadcastItem(index).notifyHeatedSeatWorkingCondition(
                                    bundle.getBoolean(WORKING_STATUS));
                                break;
                            case ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS:
                                callback.getBroadcastItem(index).notifyVentedSeatWorkingCondition(
                                    bundle.getBoolean(WORKING_STATUS));
                                break;
                            case ComfortSeatFeatureId.HEATED_STEERING_WHEEL_WORKING_STATUS:
                                callback.getBroadcastItem(index).notifyHeatedSteeringWorkingCondition(
                                    bundle.getBoolean(WORKING_STATUS));
                                break;
                            case ComfortSeatInterfaceConstants.SCREEN_OFF:
                                log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                                    "SCREEN_OFF broadcased");
                                callback.getBroadcastItem(index).notifyScreenOff(kind, status);
                                break;
                            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId
                                .DRIVER_DISTRACTION_JUDGEMENT_TYPE_1:
                            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId
                                .DRIVER_DISTRACTION_JUDGEMENT_TYPE_3:
                            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId
                                .DRIVER_DISTRACTION_JUDGEMENT_TYPE_4:
                                callback.getBroadcastItem(index).notifyDriverDistractionStatus(kind, status);
                                break;
                            default:
                                break;
                        }
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                            remoteException);
                        mLoggerInstance.info(ComfortSeatServiceLogId
                            .COMFORT_SEAT_SERVICE_NOTIFY_HANDLER_REMOTE_EXCEPTION);
                    }
                }
                callback.finishBroadcast();
            } else {
                log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "handle message Call back is null");
                mLoggerInstance.info(ComfortSeatServiceLogId
                    .COMFORT_SEAT_SERVICE_NOTIFY_HANDLER_CALLBACK_NULL);
            }
        }
    }

    /**
     * @brief Method to get the comfort features available or not and prepare as enum and send.
     * @return List : list with all comfort functions availability status.
     */
    public List<ComfortFeature> getComfortFeatureAvailability() {
        entryLog();
        List<ComfortFeature> havcAvailability = new ArrayList<>();
        ConcurrentHashMap<Integer, Object> featureAvailableMap = FeatureSetServiceManager.getInstance()
            .getComfortFeatureMap();
        // CACDF-104230 - fix for concurrent exception.
        synchronized (sLockObj) {
            for (Map.Entry<Integer, Object> entry : featureAvailableMap.entrySet()) {
                if (entry.getValue() instanceof Boolean) {
                    havcAvailability.add(new ComfortFeature(entry.getKey(), (Boolean) entry.getValue()));
                }
            }
        }
        exitLog();
        return havcAvailability;
    }

    /**
     * @brief Method to get the comfort features available or not and prepare as enum and send.
     * @return List : list with all comfort functions availability status.
     */
    public List<ComfortShortcutOption> getComfortShortcutList() {
        entryLog();
        ConcurrentHashMap<Integer, Object> featureAvailableMap = FeatureSetServiceManager.getInstance()
            .getComfortFeatureMap();
        mComfortShortcutList.clear();
        for (Map.Entry<Integer, Object> entry : featureAvailableMap.entrySet()) {
            int comfortShortcutId = getComfortShortcutFeatureId(entry.getKey());
            if (comfortShortcutId != ComfortSeatInterfaceConstants.INVALID_VALUE
                && entry.getValue() instanceof Boolean && (boolean) entry.getValue()) {
                int maxLevel = getComfortSeatMaxLevel(comfortShortcutId);
                mComfortShortcutList.add(new ComfortShortcutOption(comfortShortcutId,
                    (Boolean) entry.getValue(), mSeatCache.get(comfortShortcutId),
                    getComfortSeatStatus(comfortShortcutId),
                    ComfortSeatInterfaceConstants.WorkingConditionStatus.VALID, maxLevel));
            }
        }
        exitLog();
        return (List<ComfortShortcutOption>) mComfortShortcutList.clone();
    }

    /**
     * @brief Method to get driver distraction status
     */
    public boolean getDriverDistractionStatus() {
        return mComfortSeatFormatter.getDriverDistractionStatus();
    }

    /**
     * @brief Method to set current screen
     */
    public void setShortcutScreenVisible(boolean screenVisible) {
        mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_FORMATTER_SSV_STATUS, screenVisible);
        mComfortSeatFormatter.setShortcutScreenVisible(screenVisible);
    }

    /**
     * @brief This interface will notify the availability complete.
     */
    public void notifyComfortAvailabilityComplete() {
        entryLog();
        mComfortSeatFormatter.notifyComfortAvailabilityComplete();
        exitLog();
    }

    /**
     * @brief  This interface will notify the availability complete.
     * @return boolean : return true if no valid shortcut entry in list
     */
    public boolean isSeatsShortcutsEmpty() {
        boolean isValidShortcutPresent = false;
        if (!mComfortShortcutList.isEmpty()) {
            for (ComfortShortcutOption comfortShortcutOption : mComfortShortcutList) {
                if (comfortShortcutOption.getWidgetId() != INVALID_INT_VALUE) {
                    isValidShortcutPresent = true;
                    break;
                }
            }
        }
        return !isValidShortcutPresent;
    }


    /**
     * @brief Method to get the comfort feature values.
     * @return int : comfort seat feature values.
     */
    public int[] getComfortSeatFeatureValues() {
        entryLog();
        int[] comfortSeatFeatureValues = new int[]{
            mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT),
            mSeatCache.get(ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT),
            mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT),
            mSeatCache.get(ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT),
            mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_WHEEL)};
        exitLog();
        return comfortSeatFeatureValues;
    }

    /**
     * @brief Method to get the comfort shortcut feature Id.
     * @return int : comfort seat shortcut feature values.
     */
    public int getComfortShortcutFeatureId(int comfortId) {
        entryLog();
        int comfortShortcutId = ComfortSeatInterfaceConstants.INVALID_VALUE;
        if (getSeatDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            switch (comfortId) {
                case ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT:
                case ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS:
                    comfortShortcutId = ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT;
                    break;
                case ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT:
                case ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS:
                    comfortShortcutId = ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT;
                    break;
                case ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT:
                case ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS:
                    comfortShortcutId = ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT;
                    break;
                case ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT:
                case ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS:
                    comfortShortcutId = ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT;
                    break;
                case ComfortSeatFeatureId.HEATED_STEERING_WHEEL:
                case ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS:
                    comfortShortcutId = ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL;
                    break;
                default:
                    TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        " Invalid Comfort Feature Id");
            }
        } else {
            switch (comfortId) {
                case ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT:
                case ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS:
                    comfortShortcutId = ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT;
                    break;
                case ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT:
                case ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS:
                    comfortShortcutId = ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT;
                    break;
                case ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT:
                case ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS:
                    comfortShortcutId = ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT;
                    break;
                case ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT:
                case ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS:
                    comfortShortcutId = ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT;
                    break;
                case ComfortSeatFeatureId.HEATED_STEERING_WHEEL:
                case ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS:
                    comfortShortcutId = ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL;
                    break;
                default:
                    TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        " Invalid Comfort Feature Id");
            }
        }

        exitLog();
        return comfortShortcutId;
    }


    /**
     * @brief Method to get the max level from comfort shortcut feature Id.
     * @return int : Driver zone.
     */
    public int getComfortSeatMaxLevel(int comfortId) {
        entryLog();
        int maxLevel = ComfortSeatInterfaceConstants.INVALID_VALUE;

        log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
            "getComfortSeatMaxLevel" + comfortId);
        switch (comfortId) {
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT:
                maxLevel = getHeatedSeatLevel(DRIVER);
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT:
                maxLevel = getVentedSeatLevel(DRIVER);
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT:
                maxLevel = getHeatedSeatLevel(PASS);
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT:
                maxLevel = getVentedSeatLevel(PASS);
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL:
                maxLevel = getHeatedSteeringWheelLevel();
                break;
            default:
                TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    " Invalid Comfort Feature Id");
        }

        exitLog();
        return maxLevel;
    }

    /**
     * @brief Method to get the comfort shortcut status.
     * @param  comfortId : Comfort Shortcut Id.
     * @return int : comfort seat shortcut status.
     */
    public int getComfortSeatStatus(int comfortId) {
        entryLog();
        int status = ComfortSeatInterfaceConstants.INVALID_VALUE;
        boolean workingCondition = mComfortSeatFormatter.getFeatureWorkingStatus();
        TraceLog.log(Log.INFO, COMFORT_SEAT_TAG, "workingCondition " + workingCondition);
        if (workingCondition) {
            switch (comfortId) {
                case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT:
                    status = mSeatCache.get(getDrvHeatedSeatConstant());
                    break;
                case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT:
                    status = mSeatCache.get(getDrvVentedSeatConstant());
                    break;
                case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT:
                    status = mSeatCache.get(getPsgHeatedSeatConstant());
                    break;
                case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT:
                    status = mSeatCache.get(getPsgVentedSeatConstant());
                    break;
                case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL:
                    status = mSeatCache.get(ComfortSeatFeatureId.HEATED_STEERING_WHEEL);
                    break;
                default:
                    TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        " Invalid Comfort Feature Id");
            }
        } else {
            status = ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS;
        }
        exitLog();
        TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "getComfortSeatStatus-status comfortId " + comfortId + "  status " + status);
        return status;
    }

    /**
     * @breif Method to get the next level status for the
     *        Gcheroke vehicle.
     * @param currentStatus Current status.
     * @param maxLevel Max level data.
     * @return next status.
     */
    private int getNextSeatLevel(int currentStatus, int maxLevel) {
        int nextStatus;
        if (maxLevel == SEAT_LEVEL_ONE) {
            nextStatus = getLevelOneNextMode(currentStatus);
        } else {
            nextStatus = getNextSteeringLevel(currentStatus, maxLevel);
        }
        return nextStatus;
    }

    /**
     * @breif Method to get the next level status for the
     *        Gcheroke vehicle.
     * @param currentStatus Current status.
     * @param maxLevel Max level data.
     * @return next status.
     */
    private int getNextSteeringLevel(int currentStatus, int maxLevel) {
        int nextStatus;
        if (maxLevel == SEAT_LEVEL_TWO) {
            nextStatus = getLevelTwoNextMode(currentStatus);
        } else {
            nextStatus = getNextMode(currentStatus, maxLevel);
        }
        return nextStatus;
    }

    /**
     * @breif Method to get the next level for the level 3 and level 1.
     *        Level three case we need to show Off-High-Mid-Low
     *        for level one case Off-On
     * @param currentMode Current mode.
     * @return Next selected mode.
     */
    private int getNextMode(int currentMode, int maxLevel) {
        int nextMode;
        if (currentMode <= SEAT_LEVEL_ZERO) {
            nextMode = maxLevel;
        } else {
            nextMode = currentMode - SEAT_LEVEL_ONE;
        }
        return nextMode;
    }

    /**
     * @breif Method to get the next level for the level 2.
     *        Level two case we need to show Off-High-Low
     * @param currentMode Current mode.
     * @return Next selected mode.
     */
    private int getLevelTwoNextMode(int currentMode) {
        int nextMode;
        if (currentMode <= SEAT_LEVEL_ZERO) {
            nextMode = SEAT_LEVEL_HIGH;
        } else {
            if (currentMode == SEAT_LEVEL_HIGH) {
                nextMode = currentMode - SEAT_LEVEL_TWO;
            } else {
                nextMode = currentMode - SEAT_LEVEL_ONE;
            }
        }
        return nextMode;
    }

    /**
     * @breif Method to get the next level for the level 2.
     *        Level two case we need to show Off-High-Low
     * @param currentMode Current mode.
     * @return Next selected mode.
     */
    private int getLevelOneNextMode(int currentMode) {
        int nextMode;
        if (currentMode <= SEAT_LEVEL_ZERO) {
            nextMode = SEAT_LEVEL_HIGH;
        } else {
            nextMode = SEAT_LEVEL_ZERO;
        }
        return nextMode;
    }

    /**
     * @breif Method to handle the heat and seat popup
     * @param seatZone Seat zone
     * @param heatedStatus Heated status
     * @param ventedStatus Vented status
     * @param isPopupRequired Vented status
     */
    private void handleSeatChangeOnPopup(int seatZone, int heatedStatus,
                                         int ventedStatus, boolean isPopupRequired) throws StatusUpdateException {
        TraceLog.entryLog();
        switch (seatZone) {
            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT:
                if (heatedStatus > ventedStatus) {
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Notify left heated seat popup");
                    ClimatePopUpController.getInstance().notifyHeatedSeatStatus(ComfortSeatFeatureId
                            .FRONT_LEFT_HEATED_SEAT, heatedStatus, isPopupRequired);
                }
                break;
            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT:
                if (ventedStatus > heatedStatus) {
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Notify left vented seat popup");
                    ClimatePopUpController.getInstance().notifyVentedSeatStatus(ComfortSeatFeatureId
                            .FRONT_LEFT_VENTED_SEAT, ventedStatus, isPopupRequired);
                }
                break;
            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT:
                if (heatedStatus > ventedStatus) {
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Notify right heated seat popup");
                    ClimatePopUpController.getInstance().notifyHeatedSeatStatus(ComfortSeatFeatureId
                            .FRONT_RIGHT_HEATED_SEAT, heatedStatus, isPopupRequired);
                }
                break;
            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT:
                if (ventedStatus > heatedStatus) {
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Notify right vented seat popup");
                    ClimatePopUpController.getInstance().notifyVentedSeatStatus(ComfortSeatFeatureId
                            .FRONT_RIGHT_VENTED_SEAT, ventedStatus, isPopupRequired);
                }
                break;
            default:
                TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "Invalid seat zone");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to get the Drv comfort details available or not.
     * @return Tru if any one is available or false.
     */
    public boolean getDrvAvailability() {
        ConcurrentHashMap<Integer, Object> featureAvailableMap = FeatureSetServiceManager
            .getInstance().getComfortFeatureMap();
        boolean heatedAvailable = false;
        boolean ventedAvailable = false;
        boolean steeringAvailable = false;
        try {
            heatedAvailable = (Boolean) featureAvailableMap.get(getDrvHeatedSeatConstant());
            ventedAvailable = (Boolean) featureAvailableMap.get(getDrvVentedSeatConstant());
            steeringAvailable = (Boolean) featureAvailableMap.get(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.HEATED_STEERING_WHEEL);
        } catch (NullPointerException ex) {
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, ex);
        }
        return heatedAvailable || ventedAvailable || steeringAvailable;
    }

    /**
     * @breif Method to get the Psg comfort details available or not.
     * @return Tru if any one is available or false.
     */
    public boolean getPsgAvailability() {
        ConcurrentHashMap<Integer, Object> featureAvailableMap = FeatureSetServiceManager
            .getInstance().getComfortFeatureMap();
        boolean heatedAvailable = (Boolean) featureAvailableMap.get(getPsgHeatedSeatConstant());
        boolean ventedAvailable = (Boolean) featureAvailableMap.get(getPsgVentedSeatConstant());
        return heatedAvailable || ventedAvailable;
    }

    /**
     * @brief Method to update the driver heated seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    public int getDrvHeatedSeatConstant() {
        int driverZone;
        if (getSeatDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            driverZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT;
        } else {
            driverZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT;
        }
        return driverZone;
    }

    /**
     * @brief Method to update the driver vented seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    public int getDrvVentedSeatConstant() {
        int driverZone;
        if (getSeatDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            driverZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT;
        } else {
            driverZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT;
        }
        return driverZone;
    }

    /**
     * @brief Method to update the passenger heated seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    public int getPsgHeatedSeatConstant() {
        int passengerZone;
        if (getSeatDriverSide() == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
            passengerZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT;
        } else {
            passengerZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT;
        }
        return passengerZone;
    }

    /**
     * @brief Method to send the broadcast to Climate HMI.
     * @param context constant.
     * @param bundle Bundle.
     */
    public void sendBroadcastToHmi(Context context, Bundle bundle) {
        TraceLog.entryLog();
        Intent intent = new Intent(ComfortSeatInterfaceConstants.ACTION_SHORTCUT_UPDATE_VIEW);
        intent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
        if (bundle != null) {
            intent.putExtra(ComfortSeatServiceConstants.BROADCAST_HMI_EXTRA, bundle);
        }
        Intent explicitIntent;
        PackageManager pm = context.getPackageManager();
        if (pm != null) {
            List<ResolveInfo> resolveInfoList = new ArrayList<>();
            resolveInfoList.addAll(pm.queryBroadcastReceivers(intent, 0));
            if (resolveInfoList == null || resolveInfoList.size() != 1) {
                TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "No Receivers found");
                mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_BROADCAST_RECEIVERS_EMPTY);
            } else {
                for (ResolveInfo resolveInfo : resolveInfoList) {
                    explicitIntent = new Intent(intent);
                    ComponentName componentName = new
                            ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                            resolveInfo.activityInfo.name);
                    explicitIntent.setComponent(componentName);
                    mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_BROADCAST_RECEIVERS,
                            " package name :" + resolveInfo.activityInfo.applicationInfo.packageName
                                    + " activity info name " + resolveInfo.activityInfo.name);
                    context.sendBroadcast(explicitIntent, ComfortSeatServiceConstants.BROADCAST_PERMISSION_COMFORT);
                }
            }
        } else {
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "List is empty");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the passenger vented seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    public int getPsgVentedSeatConstant() {
        int passengerZone;
        if (getSeatDriverSide() == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
            passengerZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT;
        } else {
            passengerZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT;
        }
        return passengerZone;
    }


    /**
     * @brief Method to set the seat status.
     * @param seatZone : seat zone.
     * @param  nextLevel : next level.
     */
    public void setNextLevelSeatValue(int seatZone, int nextLevel) {
        TraceLog.entryLog();
        switch (seatZone) {
            case ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT:
                mFlHeatedSeatNxtLvl = nextLevel;
                break;
            case ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT:
                mFrHeatedSeatNxtLvl = nextLevel;
                break;
            case ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT:
                mFlVentedSeatNxtLvl = nextLevel;
                break;
            case ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT:
                mFrVentedSeatNxtLvl = nextLevel;
                break;
            default:
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the seat status.
     * @param seatZone : seat zone.
     * @return nextLevel : next level.
     */
    public int getNextLevelSeatValue(int seatZone) {
        TraceLog.entryLog();
        int nextLevel = -1;
        switch (seatZone) {
            case ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT:
                nextLevel = mFlHeatedSeatNxtLvl;
                break;
            case ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT:
                nextLevel = mFrHeatedSeatNxtLvl;
                break;
            case ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT:
                nextLevel = mFlVentedSeatNxtLvl;
                break;
            case ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT:
                nextLevel = mFrVentedSeatNxtLvl;
                break;
            case ComfortSeatFeatureId.HEATED_STEERING_WHEEL:
                nextLevel = mHtdStrngWlNxtLvl;
                break;
            default: break;
        }
        TraceLog.exitLog();
        return nextLevel;
    }

    /**
     * @brief Method to get the seat workig condition
     * @return boolean : Working status
     */
    public boolean getComfortSeatWorkingCondition() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mComfortSeatFormatter.getFeatureWorkingStatus();
    }

}