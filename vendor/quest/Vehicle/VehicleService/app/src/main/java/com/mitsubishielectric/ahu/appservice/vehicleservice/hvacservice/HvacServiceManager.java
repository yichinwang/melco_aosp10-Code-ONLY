/**
 * @file HvacServiceManager.java
 * @brief HvacServiceManager class provides all functionality related to HvacService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Nagarjuna Sudi
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.ClimatePopUpController;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.StatusUpdateException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacCache;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.menubar.ComfortMenuBarSupport;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacSubfunction;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceListener;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief HvacServiceManager provides all functionality related to HvacService.
 */
public class HvacServiceManager implements IHvacDataChangeNotify, MenuBarSupport.OnInitializedListener {

    /**
     * Constant for value
     */
    private static final String VALUE = "value";

    /**
     * Constant for null Handler
     */
    private static final String NULL_HANDLER = "Handler is null";

    /**
     * Constant for Status
     */
    private static final String STATUS = ", status : ";

    /**
     * Instance of HvacServiceManager
     */
    private static HvacServiceManager sHvacServiceManager;

    /**
     * sLockObj is an instance of Object.
     */
    private static Object sLockObj = new Object();

    /**
     * mCallbacks is an instance of RemoteCallbackList
     */
    private final RemoteCallbackList<IHvacServiceListener> mCallbacks =
        new RemoteCallbackList<>();

    /**
     * mPropertyCallBackHashMap is an instance of RemoteCallbackList
     */
    private final HashMap<Integer, RemoteCallbackList> mPropertyCallBackHashMap = new HashMap<Integer,
        RemoteCallbackList>();

    /**
     * Instance of HvacNotificationHandler.
     */
    private HvacServiceManager.HvacNotificationHandler mHandler = new HvacServiceManager.HvacNotificationHandler();

    /**
     * Member variable to hold the instance of HvacFormatter.
     */
    private HvacFormatter mHvacFormatter;

    /**
     * Member variable holds the instance of HvacUtil.
     */
    private HvacUtil mHvacUtil = new HvacUtil();

    /**
     * Member variable holds list of mapping data
     * between property name and corresponding property
     * value of Climate Features.
     */
    private final HvacCache mHvacCache = HvacCache.getInstance();

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable contains reference of ClimatePopUpController.
     */
    private ClimatePopUpController mClimatePopUpController;

    /**
     * Variable contains reference of ComfortMenuBarSupport.
     */
    private ComfortMenuBarSupport mComfortMenuBarSupport;

    /**
     * Instance for climate for ground change.
     */
    private boolean mIsClimateInForeGround = false;


    /**
     * Instance for climate for ground change.
     */
    private boolean mIsWidgetClimateInForeGround = false;

    /**
     * Instance for climate for ground change.
     */
    private int mHvacPowerStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;

    /**
     * Variable for AC status
     */
    private int mHvacAcStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;

    /**
     * Variable for Recirculation status
     */
    private int mHvacRecirculationStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;

    /**
     * Variable for Sync status
     */
    private int mHvacSyncStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;

    /**
     * Variable for Auto status
     */
    private int mHvacAutoStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;

    /**
     * Variable for Max AC status
     */
    private int mHvacMaxAcStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;

    /**
     * Variable for Rear Lock status
     */
    private int mRearLockStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;

    /**
     * Variable for front Defrost
     */
    private int mFrontDefrostStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;

    /**
     * Variable for max defrost
     */
    private int mMaxDefrostStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;

    /**
     * Variable for rear defrost
     */
    private int mRearDefrostStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * Default constructor
     */
    private HvacServiceManager() {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mHvacFormatter = new HvacFormatter();
        mHvacFormatter.subscribeHvacDataChangeListener(this);
        mClimatePopUpController = ClimatePopUpController.getInstance();
        mComfortMenuBarSupport = ComfortMenuBarSupport.getInstance();
        exitLog();
    }

    /**
     * @brief Get instance of HvacServiceManager
     * @return instance of HvacServiceManager
     */
    public static HvacServiceManager getInstance() {
        TraceLog.entryLog();
        if (sHvacServiceManager == null) {
            synchronized (HvacServiceManager.class) {
                sHvacServiceManager = new HvacServiceManager();
            }
        }
        TraceLog.exitLog();
        return sHvacServiceManager;
    }

    /**
     * @brief Method to set application context.
     * @param context : Context.
     */
    public void setContext(Context context) {
        entryLog();
        if (context != null) {
            mHvacFormatter.setContext(context);
            mClimatePopUpController.setContext(context);
            mComfortMenuBarSupport.setContext(context);
            ScreenManager.getInstance().init(context);

            MenuBarSupport.init(context);
            MenuBarSupport.getInstance(this);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, "Context is null");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_CONTEXT_NULL);
        }
        exitLog();
    }

    /**
     * @brief Method to subscribe HvacServiceListener
     * @param hvacServiceListener : IHvacServiceListener type
     */
    public void subscribe(IHvacServiceListener hvacServiceListener) {
        entryLog();
        if (hvacServiceListener != null) {
            mCallbacks.register(hvacServiceListener);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, "Invalid hvacServiceListener");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_SUBSCRIBE_INVALID_LISTENER);
        }
        exitLog();
    }

    /**
     * @brief Method to unsubscribe HvacServiceListener
     * @param hvacServiceListener : IHvacServiceListener type
     */
    public void unsubscribe(IHvacServiceListener hvacServiceListener) {
        entryLog();
        if (hvacServiceListener != null) {
            mCallbacks.unregister(hvacServiceListener);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, "Invalid hvacServiceListener");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_UNSUBSCRIBE_INVALID_LISTENER);
        }
        exitLog();
    }

    /**
     * @brief  Method subscribes the listener of IHvacServiceListener.
     * @param  propertyKind : Instance of propertyKind.
     * @param  hvacServiceListener : Instance of IHvacServiceListener.
     */
    public void subscribeHvacServiceListener(int propertyKind, IHvacServiceListener hvacServiceListener) {
        entryLog();
        if (propertyKind > HvacServiceInterfaceConstants.DEFAULT_SETTING_VALUE) {
            int hashMapKey = propertyKind;

            if (mPropertyCallBackHashMap.containsKey(hashMapKey)) {
                RemoteCallbackList remoteCallbackList = mPropertyCallBackHashMap.get(hashMapKey);
                remoteCallbackList.register(hvacServiceListener);
                mPropertyCallBackHashMap.put(hashMapKey, remoteCallbackList);
            } else {
                RemoteCallbackList<IHvacServiceListener> remoteCallbackList = new
                    RemoteCallbackList<IHvacServiceListener>();
                remoteCallbackList.register(hvacServiceListener);
                mPropertyCallBackHashMap.put(hashMapKey, remoteCallbackList);
            }

        } else {
            log(Log.INFO, HvacServiceConstants.TAG, "Invalid feature id");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_SUBSCRIBE_INVALID_FEATURE_ID);
        }
        exitLog();
    }

    /**
     * @brief  Method unsubscribes the listener of IHvacServiceListener.
     * @param  propertyKind : Instance of propertyKind.
     * @param  hvacServiceListener : Instance of IHvacServiceListener.
     */
    public void unsubscribeHvacServiceListener(int propertyKind, IHvacServiceListener hvacServiceListener) {
        entryLog();
        if (propertyKind > HvacServiceInterfaceConstants.DEFAULT_SETTING_VALUE) {

            int hashMapKey = propertyKind;

            if (mPropertyCallBackHashMap.containsKey(hashMapKey)) {
                RemoteCallbackList remoteCallbackList = mPropertyCallBackHashMap.get(hashMapKey);
                remoteCallbackList.unregister(hvacServiceListener);

                int listenerNumber;
                synchronized (sLockObj) {
                    listenerNumber = remoteCallbackList.beginBroadcast();
                    remoteCallbackList.finishBroadcast();
                }

                if (listenerNumber != 0) {
                    mPropertyCallBackHashMap.put(hashMapKey, remoteCallbackList);
                } else {
                    mPropertyCallBackHashMap.remove(hashMapKey);
                }

            } else {
                log(Log.INFO, HvacServiceConstants.TAG, "Value not Found in HashMap");
                mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_UNSUBSCRIBE_NOT_FOUND_IN_MAP);
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, "Invalid feature id");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_UNSUBSCRIBE_INVALID_FEATURE_ID);
        }
        exitLog();
    }

    /**
     * @brief Method to provide value of the Air Condition.
     * @param airCondType : Air Condition type.
     * @return int : Value of the status.
     */
    public int getAirCondStatus(int airCondType) {
        entryLog();
        int value = HvacServiceInterfaceConstants.INVALID_VALUE;
        if (mHvacCache.containsKey(airCondType)) {
            value = mHvacCache.get(airCondType);
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, "air cond type not found in map");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_GET_AC_NOT_FOUND_IN_MAP);
        }
        exitLog();
        return value;
    }

    /**
     * @brief Method to set status of Air Condition.
     * @param airCondType : Air Condition type.
     * @param pressStatus : Value of the pressed status.
     */
    public void setAirCondPressStatus(int airCondType, int pressStatus) {
        entryLog();
        TraceLog.log(HvacServiceConstants.TAG,
            "HvacServiceManager setAirCondPressStatus" + airCondType
                + "pressstatus" + pressStatus);
        mHvacFormatter.setAirCondPressStatus(airCondType, pressStatus, false);

        if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
            log(Log.INFO, HvacServiceConstants.TAG, "AC not_pressed status");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_AC_NOT_PRESSED_STATUS);
            if (airCondType == HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION) {
                if (mHvacAcStatus != HvacServiceInterfaceConstants.IndicationStatus.BLINK) {
                    notifyAirCondStatus(airCondType, mHvacAcStatus);
                } else {
                    log(Log.WARN, HvacServiceConstants.TAG, "AC not updated BLINK");
                }
            } else {
                if (mHvacMaxAcStatus != HvacServiceInterfaceConstants.IndicationStatus.BLINK) {
                    notifyAirCondStatus(airCondType, mHvacMaxAcStatus);
                } else {
                    log(Log.WARN, HvacServiceConstants.TAG, "Max AC not updated BLINK");
                }
            }

        } else {
            if (mHvacCache.get(airCondType) == HvacServiceInterfaceConstants.IndicationStatus.OFF
                || mHvacCache.get(airCondType) == HvacServiceInterfaceConstants.IndicationStatus.SNA) {
                if (airCondType == HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION) {
                    mHvacAcStatus = HvacServiceInterfaceConstants.IndicationStatus.ON;
                } else {
                    mHvacMaxAcStatus = HvacServiceInterfaceConstants.IndicationStatus.ON;
                }
            } else if (mHvacCache.get(airCondType) == HvacServiceInterfaceConstants.IndicationStatus.ON) {
                if (airCondType == HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION) {
                    mHvacAcStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;
                } else {
                    mHvacMaxAcStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;
                }
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "AC Indication Status BLINK");
            }

            log(Log.INFO, HvacServiceConstants.TAG, "AC pressed status");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_AC_PRESSED_STATUS);
        }
        exitLog();
    }

    /**
     * @brief Method to provide status of the AUTO Temperature zone.
     * @param autoTempContZone : AUTO Temperature zone.
     * @return int : Value of the status.
     */
    public int getAutoTempContStatus(int autoTempContZone) {
        entryLog();
        int value = HvacServiceInterfaceConstants.INVALID_VALUE;
        if (mHvacCache.containsKey(autoTempContZone)) {
            value = mHvacCache.get(autoTempContZone);
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, "auto zone not found in map");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_AUTO_NOT_FOUND_IN_MAP);
        }
        exitLog();
        return value;
    }

    /**
     * @brief Method to set status of AUTO Temperature zone.
     * @param autoTempContZone : AUTO Temperature zone.
     * @param pressStatus : Value of the pressed status.
     */
    public void setAutoTempContPressStatus(int autoTempContZone, int pressStatus) {
        entryLog();
        mHvacFormatter.setAutoTempContPressStatus(autoTempContZone, pressStatus, false);
        if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
            log(Log.INFO, HvacServiceConstants.TAG, "Auto not_pressed status");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_AUTO_NOT_PRESSED_STATUS);
            if (mHvacAcStatus != HvacServiceInterfaceConstants.IndicationStatus.BLINK) {
                notifyAutoTempContStatus(autoTempContZone, mHvacAutoStatus, false);
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "NOT PRESSED AUTO not updated BLINK");
            }
        } else {
            if (mHvacCache.get(autoTempContZone) == HvacServiceInterfaceConstants.IndicationStatus.OFF) {
                mHvacAutoStatus = HvacServiceInterfaceConstants.IndicationStatus.ON;
            } else if (mHvacCache.get(autoTempContZone) == HvacServiceInterfaceConstants.IndicationStatus.ON) {
                mHvacAutoStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "PRESSED AUTO not updated BLINK");
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Auto pressed status");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_AUTO_PRESSED_STATUS);
        }
        exitLog();
    }

    /**
     * @brief Method to provide status of the Defrost type.
     * @param defrostType : Defrost Type.
     * @return int : Value of the status.
     */
    public int getDefrostStatus(int defrostType) {
        entryLog();
        int defroststatus = HvacServiceInterfaceConstants.INVALID_VALUE;
        if (mHvacCache.containsKey(defrostType)) {
            switch (defrostType) {
                case HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST:
                    defroststatus =
                            mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST:
                    defroststatus =
                            mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST:
                    defroststatus =
                            mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST);
                    break;
                default:
                    break;
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, "defrost type not found in map");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_DEFROST_NOT_FOUND_IN_MAP);
        }
        exitLog();
        return defroststatus;
    }

    /**
     * @brief Method to set status of Defrost Type.
     * @param defrostType : Defrost Type.
     * @param pressStatus : Value of the pressed status.
     */
    public void setDefrostPressStatus(int defrostType, int pressStatus) {
        entryLog();
        mHvacFormatter.setDefrostPressStatus(defrostType, pressStatus, false);

        if (defrostType == HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST) {
            setFrontDefrost(defrostType, pressStatus);
        } else if (defrostType == HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST) {
            setRearDefrost(defrostType, pressStatus);
        } else {
            setMaxDefrost(defrostType, pressStatus);
        }

        exitLog();
    }

    /**
     * @brief Method to set front defrost status
     * @param defrostType : Defrost type
     * @param pressStatus  : Press status
     */
    private void setFrontDefrost(int defrostType, int pressStatus) {
        if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_DEFROST_NOT_PRESSED_STATUS);
            if (mFrontDefrostStatus != HvacServiceInterfaceConstants.IndicationStatus.BLINK) {
                notifyDefrostStatus(defrostType, mFrontDefrostStatus, false);
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "NOT PRESSED DEFROST not updated BLINK");
            }

        } else {
            if (mHvacCache.get(defrostType) == HvacServiceInterfaceConstants.IndicationStatus.OFF
                    || mHvacCache.get(defrostType) == HvacServiceInterfaceConstants.IndicationStatus.SNA) {
                mFrontDefrostStatus = HvacServiceInterfaceConstants.IndicationStatus.ON;
            } else if ((mHvacCache.get(defrostType) == HvacServiceInterfaceConstants.IndicationStatus.ON)) {
                mFrontDefrostStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;
            } else {
                mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_DEFROST_PRESSED_STATUS);
            }
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_DEFROST_PRESSED_STATUS);
        }
    }

    /**
     * @brief Method to set Rear defrost status
     * @param defrostType : Defrost type
     * @param pressStatus : Press status
     */
    private void setRearDefrost(int defrostType, int pressStatus) {
        if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_DEFROST_NOT_PRESSED_STATUS);
            if (mRearDefrostStatus != HvacServiceInterfaceConstants.IndicationStatus.BLINK) {
                notifyDefrostStatus(defrostType, mRearDefrostStatus, false);
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "NOT PRESSED DEFROST not updated BLINK");
            }

        } else {
            if (mHvacCache.get(defrostType) == HvacServiceInterfaceConstants.IndicationStatus.OFF
                    || mHvacCache.get(defrostType) == HvacServiceInterfaceConstants.IndicationStatus.SNA) {
                mRearDefrostStatus = HvacServiceInterfaceConstants.IndicationStatus.ON;
            } else if ((mHvacCache.get(defrostType) == HvacServiceInterfaceConstants.IndicationStatus.ON)) {
                mRearDefrostStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "PRESSED DEFROST not updated BLINK");
            }
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_DEFROST_PRESSED_STATUS);
        }
    }

    /**
     * @brief Method to ser max defrost status
     * @param defrostType : Defrost type
     * @param pressStatus : Press status
     */
    private void setMaxDefrost(int defrostType, int pressStatus) {
        if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_DEFROST_NOT_PRESSED_STATUS);
            if (mMaxDefrostStatus != HvacServiceInterfaceConstants.IndicationStatus.BLINK) {
                notifyDefrostStatus(defrostType, mMaxDefrostStatus, false);
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "NOT PRESSED DEFROST not updated BLINK");
            }

        } else {
            if (mHvacCache.get(defrostType) == HvacServiceInterfaceConstants.IndicationStatus.OFF
                    || mHvacCache.get(defrostType) == HvacServiceInterfaceConstants.IndicationStatus.SNA) {
                mMaxDefrostStatus = HvacServiceInterfaceConstants.IndicationStatus.ON;
            } else if ((mHvacCache.get(defrostType) == HvacServiceInterfaceConstants.IndicationStatus.ON)) {
                mMaxDefrostStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "PRESSED DEFROST not updated BLINK");
            }
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_DEFROST_PRESSED_STATUS);
        }
    }

    /**
     * @brief  This interface provides status of rear lock.
     * @return int : Value of the status.
     */
    public int getRearLockStatus(int rearLock) {
        int value = HvacServiceInterfaceConstants.INVALID_VALUE;
        entryLog();
        if (mHvacCache.containsKey(rearLock)) {
            value = mHvacCache.get(rearLock);
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, "rear lock not found in map");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_REAR_LOCK_NOT_FOUND_IN_MAP);
        }
        exitLog();
        return value;
    }

    /**
     * @brief  This interface is used to set rear lock status.
     * @param rearLock : Rear lock id.
     * @param pressStatus : Value of the pressed status.
     */
    public void setRearLockStatus(int rearLock, int pressStatus) {
        entryLog();
        mHvacFormatter.setRearLockStatus(rearLock, pressStatus, false);
        if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
            log(Log.INFO, HvacServiceConstants.TAG, "rear lock not_pressed status");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_REAR_LOCK_NOT_PRESSED_STATUS);
            notifyRearLockStatus(mRearLockStatus);
        } else {

            if (mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK)
                == HvacServiceInterfaceConstants.IndicationStatus.OFF) {
                mRearLockStatus = HvacServiceInterfaceConstants.IndicationStatus.ON;
            } else {
                mRearLockStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;
            }
            log(Log.INFO, HvacServiceConstants.TAG, "rear lock pressed status");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_REAR_LOCK_PRESSED_STATUS);

        }
        exitLog();
    }

    /**
     * @brief  This interface provides status of sync.
     * @param syncZone : sync zone.
     * @return int : Value of the status.
     */
    public int getSyncStatus(int syncZone) {
        int value = HvacServiceInterfaceConstants.INVALID_VALUE;
        entryLog();
        if (mHvacCache.containsKey(syncZone)) {
            value = mHvacCache.get(syncZone);
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, "sync not found in map");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_SYNC_NOT_FOUND_IN_MAP);
        }
        exitLog();
        return value;
    }

    /**
     * @brief  This interface is used to set sync status.
     * @param syncZone : sync zone.
     * @param pressStatus : Value of the pressed status.
     */
    public void setSyncPressStatus(int syncZone, int pressStatus) {
        entryLog();
        log(Log.WARN, HvacServiceConstants.TAG, " syncZone " + syncZone + " pressStatus :" + pressStatus);

        mHvacFormatter.setSyncPressStatus(syncZone, pressStatus, false);
        if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
            log(Log.INFO, HvacServiceConstants.TAG, "sync not_pressed status");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_SYNC_NOT_PRESSED_STATUS);
            notifySyncStatus(syncZone, mHvacSyncStatus);
        } else {
            if (mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.SYNC)
                == HvacServiceInterfaceConstants.IndicationStatus.OFF
                || mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC)
                == HvacServiceInterfaceConstants.IndicationStatus.OFF) {
                mHvacSyncStatus = HvacServiceInterfaceConstants.IndicationStatus.ON;
            } else {
                mHvacSyncStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;
            }
            log(Log.INFO, HvacServiceConstants.TAG, "sync pressed status");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_SYNC_PRESSED_STATUS);
        }
        exitLog();
    }

    /**
     * @brief  This interface provides status of HVAC Power.
     * @param hvacPowerZone : power zone value.
     * @return int : Value of the status.
     */
    public int getHvacPowerStatus(int hvacPowerZone) {
        int value = HvacServiceInterfaceConstants.INVALID_VALUE;
        entryLog();

        if (mHvacCache.containsKey(hvacPowerZone)) {
            value = mHvacCache.get(hvacPowerZone);
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, "power zone not found in map");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_POWER_NOT_FOUND_IN_MAP);
        }
        exitLog();
        return value;
    }

    /**
     * @brief  This interface provides status of Auto.
     * @param autoTempZone : Zone value
     * @return int : Value of the status.
     */
    public boolean isAutoStatus(int autoTempZone) {
        int autoStatus = HvacServiceInterfaceConstants.INVALID_VALUE;
        entryLog();

        int powerStatus = getHvacPowerStatus(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER);

        if (mHvacCache.containsKey(autoTempZone)) {
            autoStatus = mHvacCache.get(autoTempZone);
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, "Auto zone not found in map");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_POWER_NOT_FOUND_IN_MAP);
        }
        exitLog();
        return powerStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
            || powerStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
            || autoStatus == HvacServiceInterfaceConstants.AutoTempStatus.ON;
    }

    /**
     * @brief  This interface is used to set HVAC power status.
     * @param hvacPowerZone : HVAC Power zone
     * @param pressStatus   : Value of the pressed status.
     * @brief This interface is used to set HVAC power status.
     */
    public void setHvacPowerPressStatus(int hvacPowerZone, int pressStatus) {
        entryLog();
        mHvacFormatter.setHvacPowerPressStatus(hvacPowerZone, pressStatus, false);

        if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
            log(Log.INFO, HvacServiceConstants.TAG, "power not_pressed status");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_POWER_NOT_PRESSED_STATUS);

            int mode = mHvacFormatter.getAltRearModeStatus();
            if (hvacPowerZone == HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS
                && (mode != HvacServiceInterfaceConstants.ModeStatus.PANEL
                && mode != HvacServiceInterfaceConstants.ModeStatus.BILVI)) {
                log(Log.WARN, HvacServiceConstants.TAG, "AltRearPowerStatus Do nothing");
            } else {
                notifyHvacPowerStatus(hvacPowerZone, mHvacPowerStatus);
            }
        } else {

            if (hvacPowerZone == HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS) {
                if (mHvacCache.get(hvacPowerZone) == HvacServiceInterfaceConstants.IndicationStatus.OFF) {
                    mHvacPowerStatus = HvacServiceInterfaceConstants.IndicationStatus.ON;
                } else {
                    mHvacPowerStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;
                }
            } else if (mHvacCache.get(hvacPowerZone) == HvacServiceInterfaceConstants.IndicationStatus.OFF) {
                if (mHvacFormatter.getLastHvacOnStatus()
                    != HvacServiceInterfaceConstants.PowerIndicationStatus.INVALID) {
                    mHvacPowerStatus = mHvacFormatter.getLastHvacOnStatus();
                } else {
                    int climateType;
                    if (FeatureSetServiceManager.getInstance()
                        .isHvacFeatureAvailable(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE)) {
                        climateType = HvacServiceInterfaceConstants.TemperatureType.AUTOMATIC;
                    } else {
                        climateType = HvacServiceInterfaceConstants.TemperatureType.MANUAL;
                    }
                    if (climateType == HvacServiceInterfaceConstants.TemperatureType.MANUAL) {
                        mHvacPowerStatus = HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN;
                    } else {
                        mHvacPowerStatus = HvacServiceInterfaceConstants.IndicationStatus.ON;
                    }
                }

            } else {
                mHvacPowerStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;
            }
            log(Log.INFO, HvacServiceConstants.TAG, "Set Hvac power status:" + mHvacPowerStatus);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_POWER_PRESSED_STATUS);
        }
        exitLog();
    }


    /**
     * @param availableStatus : HVAC Power zone
     */
    public void updateClimateWidgetVisibility(boolean availableStatus) {
        entryLog();
        mIsWidgetClimateInForeGround = availableStatus;
        exitLog();
    }

    /**
     * @brief This interface is used to set Comfort screen availability.
     */
    public boolean getClimateWidgetVisibility() {
        entryLog();
        exitLog();
        return mIsWidgetClimateInForeGround;
    }

    /**
     * @param availableStatus : HVAC Power zone
     * @brief This interface is used to set Comfort screen availability.
     */
    public void setComfortScreenAvailability(boolean availableStatus) {
        entryLog();
        mIsClimateInForeGround = availableStatus;
        TraceLog.log(Log.INFO, "MENU_BAR", "mIsClimateInForeGround " + mIsClimateInForeGround);
        mComfortMenuBarSupport.onAppVisibilityChanged(availableStatus);
        mClimatePopUpController.setClimateVisibility(availableStatus);
        if (mIsClimateInForeGround) {

            try {
                TemperatureValue tempValue = getTemperature(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL);
                int temp = ClimatePopupUtil.getInstance().getTempIndex(tempValue);
                if (temp != ClimatePopUpConstant.INVALID_DATA_VALUE) {
                    mClimatePopUpController.onTempChanged(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL,
                        temp, true);
                }
            } catch (StatusUpdateException e) {
                mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                    "DRIVER_TEMP_CTRL_VALUE");
                TraceLog.log(Log.WARN, HvacServiceConstants.TAG, e.getMessage());
            }

            try {
                TemperatureValue tmpValue = getTemperature(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL);
                int temp = ClimatePopupUtil.getInstance().getTempIndex(tmpValue);
                if (temp != ClimatePopUpConstant.INVALID_DATA_VALUE) {
                    mClimatePopUpController.onTempChanged(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL,
                        temp, true);
                }
            } catch (StatusUpdateException e) {
                mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                    "PASSENGER_TEMP_CTRL_VALUE");
                TraceLog.log(Log.WARN, HvacServiceConstants.TAG, e.getMessage());
            }
        }
        exitLog();
    }

    /**
     * @brief  This interface is used to set Comfort screen availability.
     * @param availableStatus : HVAC Power zone
     */
    public void setRearScreenVisibility(boolean availableStatus) {
        mClimatePopUpController.setRearScreenVisibility(availableStatus);
    }

    /**
     * @brief Method to get the Hvac feature availability complete status.
     * @return int : Position of the driver.
     */
    public int getHvacAvailabilityComplete() {
        entryLog();
        exitLog();
        return mHvacFormatter.getHvacAvailabilityComplete();
    }

    /**
     * @brief Method to provide status of the Recirculation.
     * @param recirculation : recirculation id.
     * @return int : Value of the status.
     */
    public int getRecirculationStatus(int recirculation) {
        entryLog();
        int value = HvacServiceInterfaceConstants.INVALID_VALUE;
        if (mHvacCache.containsKey(recirculation)) {
            value = mHvacCache.get(recirculation);
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, "recirculation not found in map");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_RECIRC_NOT_FOUND_IN_MAP);
        }
        exitLog();
        return value;
    }

    /**
     * @brief Method to set status of Recirculation.
     * @param recric : recric id.
     * @param pressStatus : Value of the pressed status.
     */
    public void setRecirculationPressStatus(int recric, int pressStatus) {
        entryLog();
        mHvacFormatter.setRecirculationPressStatus(recric, pressStatus, false);
        if (pressStatus == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
            log(Log.INFO, HvacServiceConstants.TAG, "recirculation not_pressed status");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_RECIRC_NOT_PRESSED_STATUS);
            notifyRecirculationStatus(recric, mHvacRecirculationStatus);
        } else {
            if (mHvacCache.get(recric) == HvacServiceInterfaceConstants.IndicationStatus.OFF) {
                mHvacRecirculationStatus = HvacServiceInterfaceConstants.IndicationStatus.ON;
            } else {
                mHvacRecirculationStatus = HvacServiceInterfaceConstants.IndicationStatus.OFF;
            }
            log(Log.INFO, HvacServiceConstants.TAG, "recirculation pressed status");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_RECIRC_PRESSED_STATUS);
        }
        exitLog();
    }

    /**
     * @brief Method to provide status of the Tri-Mode.
     * @param triMode : tri mode id.
     * @return int : Value of the status.
     */
    public int getTriModeStatus(int triMode) {
        entryLog();
        int value = HvacServiceInterfaceConstants.INVALID_VALUE;
        if (mHvacCache.containsKey(triMode)) {
            value = mHvacCache.get(triMode);
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, "tri-mode not found in map");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_TRI_MODE_NOT_FOUND_IN_MAP);
        }
        exitLog();
        return value;
    }

    /**
     * @brief Method to set status of Tri-Mode.
     * @param triModeButtonType : tri mode button type.
     * @param pressStatus : Value of the pressed status.
     */
    public void setTriModePressStatus(int triModeButtonType, int pressStatus) {
        entryLog();
        mHvacFormatter.setTriModePressStatus(triModeButtonType, pressStatus, false);
        exitLog();
    }

    /**
     * @brief Method to provide status of the Air flow mode.
     * @param airFlowMode : air flow mode id.
     * @return int : Value of the status.
     */
    public int getAirflowModeStatus(int airFlowMode) {
        entryLog();
        int value = HvacServiceInterfaceConstants.INVALID_VALUE;
        if (mHvacCache.containsKey(airFlowMode)) {
            value = mHvacCache.get(airFlowMode);
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, "air flow mode not found in map.");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_AIR_FLOW_MODE_NOT_FOUND_IN_MAP);
        }
        exitLog();
        return value;
    }

    /**
     * @brief Method to set status of Airflow mode.
     * @param airflowModeButtonType : airflow mode button type.
     * @param pressStatus : Value of the pressed status.
     */
    public void setAirflowModePressStatus(int airflowModeButtonType, int pressStatus) {
        entryLog();
        mHvacFormatter.setAirflowModePressStatus(airflowModeButtonType, pressStatus, false);
        exitLog();
    }

    /**
     * @brief Method to provide status of the Blower control.
     * @param blowerZone : blower zone.
     * @return int : Value of the status.
     */
    public int getBlowerFanSpeed(int blowerZone) {
        entryLog();
        int value = HvacServiceInterfaceConstants.INVALID_VALUE;
        if (mHvacCache.containsKey(blowerZone)) {
            value = mHvacCache.get(blowerZone);
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, "blower zone not found in map");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_BLOWER_NOT_FOUND_IN_MAP);
        }
        log(Log.WARN, HvacServiceConstants.TAG, "147289 aravind line 904 val:" + value);
        exitLog();
        return value;
    }

    /**
     * @brief  Method is used to set status to Blower control.
     * @param blowerZone : blower zone.
     * @param blowerButtonType : blower button type.
     * @param pressStatus : press status.
     * @param blowerFanSpeed : blower speed value.
     */
    public void setBlowerPressStatus(int blowerZone, int blowerButtonType, int pressStatus, int blowerFanSpeed) {
        entryLog();
        mHvacFormatter.setBlowerPressStatus(blowerZone, blowerButtonType, pressStatus, blowerFanSpeed);
        exitLog();
    }

    /**
     * @brief  Method to provide status of the rear mode.
     * @return  int : Value of the status.
     */
    public int getRearModeStatus(int rearMode) {
        entryLog();
        int value = HvacServiceInterfaceConstants.INVALID_VALUE;
        if (mHvacCache.containsKey(rearMode)) {
            value = mHvacCache.get(rearMode);
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, "rear mode not found in map");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_REAR_MODE_NOT_FOUND_IN_MAP);
        }
        exitLog();
        return value;
    }

    /**
     * @brief  Method is used to set status to Rear Mode status.
     * @param rearModeButtonType : Rear mode button type.
     * @param pressStatus : value of Press status
     */
    public void setRearModePressStatus(int rearModeButtonType, int pressStatus) {
        entryLog();
        mHvacFormatter.setRearModePressStatus(rearModeButtonType, pressStatus, false);
        exitLog();
    }

    /**
     * @brief Method is used to set temperature.
     * @param tempZone : temperature
     * @param tempButtonType : temperature button type
     * @param pressStatus : press status
     * @param tempValue : temperature value
     */
    public void setTemperature(int tempZone, int tempButtonType,
                               int pressStatus, TemperatureValue tempValue) {
        entryLog();
        mHvacFormatter.setTemperature(tempZone, tempButtonType, pressStatus, tempValue);
        exitLog();
    }

    /**
     * @brief Method is used to set status to Rear Mode status.
     * @param tempZone : temperature zone
     * @return int : temperature.
     */
    public TemperatureValue getTemperature(int tempZone) {
        entryLog();
        TemperatureValue temperatureValue = new TemperatureValue();
        int temp = HvacServiceConstants.INITIAL_VALUE;
        if (mHvacCache.containsKey(tempZone)) {
            temp = mHvacCache.get(tempZone);
            log(Log.WARN, HvacServiceConstants.TAG, "temperature zone in map tempzone: "
                    + tempZone + "value: " + temp);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, "temperature zone not found in map");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_TEMPERATURE_NOT_FOUND_IN_MAP);
        }
        if (ClimatePopupUtil.getInstance().isValidTemp(tempZone) != HvacServiceInterfaceConstants.VALID_VALUE) {
            if (tempZone == HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL) {
                temp = mHvacFormatter.getValueFromSharedPreference(HvacServiceConstants.DRV_TEMP);
            } else if (tempZone == HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL) {
                temp = mHvacFormatter.getValueFromSharedPreference(HvacServiceConstants.PSG_TEMP);
            } else if (tempZone == HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE
                    || tempZone == HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL) {
                temp = mHvacFormatter.getValueFromSharedPreference(HvacServiceConstants.REAR_LEFT);
            } else {
                temp = mHvacFormatter.getValueFromSharedPreference(HvacServiceConstants.REAR_RIGHT);
            }
            mLoggerInstance.info(HvacServiceLogId.GET_PREF_TEMP, temp);
        }

        if (mUtil.isPNetArchitecture()) {
            temperatureValue = mHvacUtil.getIndicationValueOfCpuComPnet((byte) temp);
        } else {
            temperatureValue = mHvacUtil.getIndicationValueOfCpuCom((byte) temp);
        }

        temperatureValue.setValidTemp(ClimatePopupUtil.getInstance().isValidTemp(tempZone));

        log(Log.WARN, HvacServiceConstants.TAG, "GET temp "
                + temperatureValue);
        exitLog();
        return temperatureValue;
    }

    /**
     * @brief Method is used to get temperature unit.
     * @return int : temp unit.
     */
    public int getTempUnit() {
        entryLog();
        exitLog();
        return mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT);
    }

    /**
     * @brief Method is used to set status to Rear Mode status.
     * @param tempZone : temperature zone.
     * @return int : Working condition status
     */
    public int getTempWorkingCondition(int tempZone) {
        entryLog();
        exitLog();
        return mHvacCache.get(tempZone);
    }

    /**
     * @brief This interface is used to get the working condition.
     */
    public void getWorkingCondition() {
        entryLog();
        exitLog();
        mHvacFormatter.getWorkingCondition();
    }

    /**
     * @brief  This interface notify the change in Air Condition.
     * @param  airCondType : Air Condition type.
     * @param airCondStatus : Value of the status.
     */
    @Override
    public void notifyAirCondStatus(int airCondType, int airCondStatus) {
        entryLog();
        log(Log.INFO, HvacServiceConstants.TAG,
            "notify air condition status type : " + airCondType + STATUS + airCondStatus);
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_AIR_CONDITION_NOTIFY,
            new Integer[]{airCondType, airCondStatus});

        Bundle bundle = new Bundle();
        bundle.putInt("kind", airCondType);
        bundle.putInt(VALUE, airCondStatus);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, NULL_HANDLER);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_AIR_CONDITION_HANDLER_NULL);
        }

        RemoteCallbackList<IHvacServiceListener> remoteCallbackList = mPropertyCallBackHashMap.get(airCondType);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = HvacServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyAirCondStatus(airCondType, airCondStatus);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, HvacServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_AIR_CONDITION_REMOTE_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @brief  This interface notify the change in Auto Temperature.
     * @param  autoTempContZone : Auto Temperature zone.
     * @param autoTempContStatus : value of the status.
     * @param showPopup Whether popup needed
     */
    @Override
    public void notifyAutoTempContStatus(int autoTempContZone, int autoTempContStatus, boolean showPopup) {
        entryLog();
        log(Log.INFO, HvacServiceConstants.TAG,
            "notify auto temperature status zone : " + autoTempContZone + STATUS + autoTempContStatus);
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_AUTO_TEMPERATURE_NOTIFY,
            new Integer[]{autoTempContZone, autoTempContStatus});
        // FRQA-6582 - There is no PopUp expected, When user changes settings using Rear Hard Controls.
        if (showPopup && autoTempContZone != HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE) {
            /*
             * Updating climate sync change pop up.*/
            if (autoTempContStatus == HvacServiceInterfaceConstants.AutoTempStatus.ON) {
                try {
                    mClimatePopUpController.onAutoStatusChanged(autoTempContZone, autoTempContStatus);
                } catch (StatusUpdateException e) {
                    mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                        "Zone " + autoTempContZone + " Status " + autoTempContStatus);
                    TraceLog.log(Log.WARN, HvacServiceConstants.TAG, e.getMessage());
                }
            } else if (autoTempContStatus == HvacServiceInterfaceConstants.AutoTempStatus.OFF) {
                int modeStatus;
                int zone;
                int fanSpeed;


                /* Show Auto popup if Auto mode enabled */
                if (isAutoStatus(autoTempContZone)) {
                    try {
                        mClimatePopUpController.onAutoStatusChanged(autoTempContZone,
                            HvacServiceInterfaceConstants.AutoTempStatus.ON);
                    } catch (StatusUpdateException e) {
                        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                            "Zone " + autoTempContZone + " Status "
                                + HvacServiceInterfaceConstants.AutoTempStatus.ON);
                        TraceLog.log(Log.WARN, HvacServiceConstants.TAG, e.getMessage());
                    }
                } else {

                    Boolean value = FeatureSetServiceManager.getInstance().getHvacSubfunctionMap()
                            .get(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE);
                    if (value != null && value) {
                        zone = HvacServiceInterfaceConstants.FeatureKind.TRI_MODE;
                        modeStatus = getTriModeStatus(zone);
                    } else {
                        zone = HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE;
                        modeStatus = getAirflowModeStatus(zone);
                    }
                    fanSpeed = getBlowerFanSpeed(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL);

                    /*
                     * Updating climate mode change pop up.*/
                    try {
                        log(Log.INFO, HvacServiceConstants.TAG,
                                "notify auto temperature status zone_1 : : " + zone + "ModeStatus" + modeStatus);
                        mClimatePopUpController.onBlowerModeChanged(zone, modeStatus, fanSpeed);
                    } catch (StatusUpdateException e) {
                        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                                "Zone " + zone + " Mode Status " + modeStatus + " Fan Speed " + fanSpeed);
                        //TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
                    }

                }
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "notifyAutoTempContStatus, autoTempContStatus :" + autoTempContStatus);
            }
        }

        if (autoTempContZone == HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE) {
            /*
             * Updating comfort icon in menu bar.*/
            try {
                mComfortMenuBarSupport.onAutoOn(autoTempContStatus);
            } catch (StatusUpdateException e) {
                TraceLog.log(ClimatePopUpConstant.TAG, e.getMessage());
                TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
            }
        }

        Bundle bundle = new Bundle();
        bundle.putInt("kind", autoTempContZone);
        bundle.putInt(VALUE, autoTempContStatus);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, NULL_HANDLER);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_AUTO_TEMPERATURE_HANDLER_NULL);
        }

        RemoteCallbackList<IHvacServiceListener> remoteCallbackList = mPropertyCallBackHashMap.get(autoTempContZone);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = HvacServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyAutoTempContStatus(
                            autoTempContZone, autoTempContZone);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, HvacServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_AUTO_TEMPERATURE_REMOTE_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @param recricId     : recric id.
     * @param recircStatus : value of the status.
     * @brief This interface notify the change in Recirculation.
     */
    @Override
    public void notifyRecirculationStatus(int recricId, int recircStatus) {
        entryLog();
        log(Log.INFO, HvacServiceConstants.TAG,
            "notify recirculation status recirculation_id : " + recricId + STATUS + recircStatus);
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_RECIRCULATION_NOTIFY,
            new Integer[]{recricId, recircStatus});
        Bundle bundle = new Bundle();
        bundle.putInt("kind", recricId);
        bundle.putInt(VALUE, recircStatus);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, NULL_HANDLER);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_RECIRCULATION_HANDLER_NULL);
        }

        RemoteCallbackList<IHvacServiceListener> remoteCallbackList = mPropertyCallBackHashMap.get(recricId);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = HvacServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyRecirculationStatus(recircStatus);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, HvacServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_RECIRCULATION_REMOTE_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @param triMode       : tri mode id.
     * @param triModeStatus : value of the status.
     * @brief This interface notify the change in Tri-Mode.
     */
    @Override
    public void notifyTriModeStatus(int triMode, int triModeStatus) {
        entryLog();
        log(Log.INFO, HvacServiceConstants.TAG,
            "notify tri-mode status mode : " + triMode + STATUS + triModeStatus);
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_TRI_MODE_NOTIFY, new Integer[]{triMode, triModeStatus});

        /*
         * Updating climate mode change pop up.*/
        try {
            mClimatePopUpController.onBlowerModeChanged(triMode, triModeStatus,
                getBlowerFanSpeed(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL));
        } catch (StatusUpdateException e) {
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                "Tri Mode " + triMode + " Status " + triModeStatus);
            TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
        }

        /*
         * Updating comfort icon in menu bar.*/
        try {
            TraceLog.log(Log.INFO, "MENU_BAR", "onTriModeChanged");
            mComfortMenuBarSupport.onTriModeChanged(triModeStatus);
        } catch (StatusUpdateException e) {
            TraceLog.log(ClimatePopUpConstant.TAG, e.getMessage());
            TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
        }

        Bundle bundle = new Bundle();
        bundle.putInt("kind", triMode);
        bundle.putInt(VALUE, triModeStatus);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, NULL_HANDLER);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_TRI_MODE_HANDLER_NULL);
        }

        RemoteCallbackList<IHvacServiceListener> remoteCallbackList = mPropertyCallBackHashMap.get(triMode);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = HvacServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyTriModeStatus(triModeStatus);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, HvacServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_TRI_MODE_REMOTE_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @param airFlowMode       : air flow id.
     * @param airflowModeStatus : value of the status.
     * @brief This interface notify the change in Air flow Mode.
     */
    @Override
    public void notifyAirflowModeStatus(int airFlowMode, int airflowModeStatus) {
        entryLog();
        log(Log.INFO, HvacServiceConstants.TAG,
            "notify air flow status mode : " + airFlowMode + STATUS + airflowModeStatus);
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_AIR_FLOW_MODE_NOTIFY,
            new Integer[]{airFlowMode, airflowModeStatus});

        /*
         * Updating climate mode change pop up.*/
        try {
            mClimatePopUpController.onBlowerModeChanged(airFlowMode, airflowModeStatus,
                    getBlowerFanSpeed(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL));
        } catch (StatusUpdateException e) {
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                    "AirFlow Mode " + airFlowMode + " Status " + airflowModeStatus);
            //TraceLog.exceptionLog(HvacServiceConstants.TAG,e);
        }

        /*
         * Updating comfort icon in menu bar.*/
        try {
            mComfortMenuBarSupport.onAirflowModeChanged(airflowModeStatus);
        } catch (StatusUpdateException e) {
            TraceLog.log(ClimatePopUpConstant.TAG, e.getMessage());
            TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
        }

        Bundle bundle = new Bundle();
        bundle.putInt("kind", airFlowMode);
        bundle.putInt(VALUE, airflowModeStatus);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, NULL_HANDLER);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_AIR_FLOW_MODE_HANDLER_NULL);
        }

        RemoteCallbackList<IHvacServiceListener> remoteCallbackList = mPropertyCallBackHashMap.get(airFlowMode);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = HvacServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyAirflowModeStatus(airflowModeStatus);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, HvacServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_AIR_FLOW_MODE_REMOTE_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @brief  This interface notify the change in Blower Control.
     * @param blowerZone : blower zone.
     * @param blowerFanSpeed : blower speed.
     */
    @Override
    public void notifyBlowerFanSpeed(int blowerZone, int blowerFanSpeed) {
        entryLog();
        log(Log.INFO, HvacServiceConstants.TAG,
            "notify blower speed zone : " + blowerZone + ", speed : " + blowerFanSpeed);
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_BLOWER_NOTIFY, new Integer[]{blowerZone, blowerFanSpeed});

        // There is no PopUp expected, When user changes settings using Rear Hard Controls.
        if (blowerZone == HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_CONTROL) {
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "No need to update MenuBar and Popup");
        } else {
            // Updating climate mode change pop up.
            if (blowerFanSpeed != HvacServiceInterfaceConstants.BlowerFanSpeed.AUTO) {  //Empty blower popup fix
                try {
                    mClimatePopUpController.onBlowerSpeedChanged(blowerZone, blowerFanSpeed);
                } catch (StatusUpdateException e) {
                    mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                        "BLower Zone " + blowerZone + " Fan Speed " + blowerFanSpeed);
                    TraceLog.log(Log.WARN, HvacServiceConstants.TAG, e.getMessage());
                }
            }
        }

        // Updating comfort icon in menu bar.
        if (blowerZone == HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL) {
            TraceLog.log(Log.INFO, "MENU_BAR", "blowerZone " + blowerZone
                + ", blowerFanSpeed " + blowerFanSpeed);
            try {
                TraceLog.log(Log.INFO, "MENU_BAR", "blowerFanSpeed " + blowerFanSpeed);
                mComfortMenuBarSupport.onFanSpeedChanged(blowerFanSpeed);
            } catch (StatusUpdateException e) {
                TraceLog.log(ClimatePopUpConstant.TAG, e.getMessage());
                TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
            }
        }

        Bundle bundle = new Bundle();
        bundle.putInt("kind", blowerZone);
        bundle.putInt(VALUE, blowerFanSpeed);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, NULL_HANDLER);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_BLOWER_HANDLER_NULL);
        }

        RemoteCallbackList<IHvacServiceListener> remoteCallbackList = mPropertyCallBackHashMap.get(blowerZone);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = HvacServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyBlowerFanSpeed(blowerZone, blowerFanSpeed);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, HvacServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_BLOWER_REMOTE_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @brief This interface notify the change in Rear Mode status.
     * @param rearMode : Rear mode value.
     * @param rearModeStatus : Rear moe status.
     */
    @Override
    public void notifyRearModeStatus(int rearMode, int rearModeStatus) {
        entryLog();
        log(Log.INFO, HvacServiceConstants.TAG,
            "notify rear mode status mode : " + rearMode + STATUS + rearModeStatus);
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_REAR_MODE_NOTIFY,
            new Integer[]{rearMode, rearModeStatus});

        /*
         * Updating climate mode change pop up.*/
        // FRQA-6582 - When user changes settings using Rear Hard Controls ,there is no PopUp
        // expected as per Spec when user is in Climate Front Tab or Climate Rear Tab or any other
        // applications.
        /*try {
            mClimatePopUpController.onBlowerModeChanged(rearMode, rearModeStatus,
                    getBlowerFanSpeed(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_CONTROL));
        } catch (StatusUpdateException e) {
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                    "Rear mode " + rearMode + " Status " + rearModeStatus);
            //TraceLog.exceptionLog(HvacServiceConstants.TAG,e);
        }
        }*/

        Bundle bundle = new Bundle();
        bundle.putInt("kind", rearMode);
        bundle.putInt(VALUE, rearModeStatus);

        Message msg = new Message();
        msg.setData(bundle);


        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, NULL_HANDLER);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_REAR_MODE_HANDLER_NULL);
        }

        RemoteCallbackList<IHvacServiceListener> remoteCallbackList = mPropertyCallBackHashMap.get(rearMode);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = HvacServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyRearModeStatus(rearModeStatus);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, HvacServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_REAR_MODE_REMOTE_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @brief This interface notify the change in Temperature.
     * @param tempZone :Temperature zone
     * @param tempValue :Temperature value.
     */
    @Override
    public void notifyTemperature(int tempZone, TemperatureValue tempValue) {
        entryLog();
        log(Log.WARN, HvacServiceConstants.TAG,
            "notify temperature zone : " + tempZone + ", celsius value : "
                + tempValue.getCelsius() + ", fahrenheit value : " + tempValue.getFahrenheit()
                + ", rotation angle : " + tempValue.getRotationAngle());
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_TEMPERATURE_NOTIFY,
            new Integer[]{tempZone, tempValue.getFahrenheit(), tempValue.getRotationAngle()});
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_NOTIFY_TEMPERATURE_CELSIUS_VALUE,
                "notify temperature zone : " + tempZone + ", celsius value : "
                        + tempValue.getCelsius() + ", fahrenheit value : " + tempValue.getFahrenheit()
                        + ", rotation angle : " + tempValue.getRotationAngle());

        /*
         * Updating climate sync change pop up.*/
        try {
            mClimatePopUpController.onTempChanged(tempZone, ClimatePopupUtil.getInstance()
                .getTempIndex(tempValue), false);
        } catch (StatusUpdateException e) {
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                "Zone " + tempZone + " Value " + tempValue);
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, e.getMessage());
        }


        Bundle bundle = new Bundle();
        bundle.putInt("kind", tempZone);
        bundle.putInt(VALUE, tempZone);
        bundle.putParcelable("tempValue", tempValue);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, NULL_HANDLER);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_TEMPERATURE_HANDLER_NULL);
        }

        RemoteCallbackList<IHvacServiceListener> remoteCallbackList = mPropertyCallBackHashMap.get(tempZone);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = HvacServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyTemperature(tempZone, tempValue);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, HvacServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_TEMPERATURE_REMOTE_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @brief This interface notify the change in Rear Mode status.
     * @param tempZone : Temperature zone.
     * @param hvacWorkingCondition : Working condition status.
     */
    @Override
    public void notifyTempWorkingCondition(int tempZone, int hvacWorkingCondition) {
        entryLog();
        log(Log.INFO, HvacServiceConstants.TAG,
            "notify temperature working condition zone : " + tempZone
                + ",working condition : " + hvacWorkingCondition);
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_TEMPERATURE_WORKING_NOTIFY,
            new Integer[]{tempZone, hvacWorkingCondition});
        Bundle bundle = new Bundle();
        bundle.putInt("kind", tempZone);
        bundle.putInt(VALUE, hvacWorkingCondition);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, NULL_HANDLER);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_TEMPERATURE_WORKING_HANDLER_NULL);
        }

        RemoteCallbackList<IHvacServiceListener> remoteCallbackList = mPropertyCallBackHashMap.get(tempZone);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = HvacServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount)
                            .notifyTempWorkingCondition(tempZone, hvacWorkingCondition);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, HvacServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_TEMPERATURE_WORKING_REMOTE_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @brief This interface notify the change in temperature unit.
     * @param tempUnit : Temperature unit.
     */
    @Override
    public void notifyTempUnit(int tempUnit) {
        entryLog();
        log(Log.INFO, HvacServiceConstants.TAG, "notify temperature unit unit : " + tempUnit);
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_TEMPERATURE_UNIT_NOTIFY, tempUnit);
        Bundle bundle = new Bundle();
        bundle.putInt("kind", HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT);
        bundle.putInt(VALUE, tempUnit);

        Message msg = new Message();
        msg.setData(bundle);

        /**
         * Method to update status bar temperature.
         */
        updateUnitChangeTemp();

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, NULL_HANDLER);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_TEMPERATURE_UNIT_HANDLER_NULL);
        }

        RemoteCallbackList<IHvacServiceListener> remoteCallbackList = mPropertyCallBackHashMap
                .get(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = HvacServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyTempUnit(tempUnit);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, HvacServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_TEMPERATURE_UNIT_REMOTE_LIST_EMPTY);
        }
        exitLog();
    }




    /**
     * @brief  This interface notify the change in rear lock.
     * @param  rearLockStatus : rear lock status.
     */
    @Override
    public void notifyRearLockStatus(int rearLockStatus) {
        entryLog();
        log(Log.INFO, HvacServiceConstants.TAG, "notify rear lock status : " + rearLockStatus);
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_REAR_LOCK_NOTIFY, rearLockStatus);
        Bundle bundle = new Bundle();
        bundle.putInt("kind", HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK);
        bundle.putInt(VALUE, rearLockStatus);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, NULL_HANDLER);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_REAR_LOCK_HANDLER_NULL);
        }

        RemoteCallbackList<IHvacServiceListener> remoteCallbackList = mPropertyCallBackHashMap
                .get(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = HvacServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyRearLockStatus(rearLockStatus);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, HvacServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_REAR_LOCK_REMOTE_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @brief  This interface notify the change in rear hvac auto stat.
     * @param  rearHvacAutoStat : rear hav auto stat.
     */
    @Override
    public void notifyRearHvacAutoStat(int rearHvacAutoStat) {
        entryLog();
        log(Log.INFO, HvacServiceConstants.TAG, "notify rear hvac auto stat status : " + rearHvacAutoStat);
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_REAR_AUTO_STAT_NOTIFY, rearHvacAutoStat);
        Bundle bundle = new Bundle();
        bundle.putInt("kind", HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_AUTO_STAT);
        bundle.putInt(VALUE, rearHvacAutoStat);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, NULL_HANDLER);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_REAR_AUTO_STAT_HANDLER_NULL);
        }

        RemoteCallbackList<IHvacServiceListener> remoteCallbackList = mPropertyCallBackHashMap
                .get(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_AUTO_STAT);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = HvacServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyRearHvacAutoStat(rearHvacAutoStat);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, HvacServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_REAR_AUTO_STAT_REMOTE_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @brief  This interface notify the change in Defrost.
     * @param  defrostType : Defrost Type.
     * @param defrostStatus : value of the status.
     * @param showPopup Whether popup needed
     */
    @Override
    public void notifyDefrostStatus(int defrostType, int defrostStatus, boolean showPopup) {
        entryLog();
        log(Log.INFO, HvacServiceConstants.TAG,
            "notify defrost status type : " + defrostType + STATUS + defrostStatus);
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_DEFROST_NOTIFY,
            new Integer[]{defrostType, defrostStatus});

        if (showPopup && defrostType != HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST) {
            if (defrostStatus == HvacServiceInterfaceConstants.DefrostStatus.ON) {
                try {
                    if (defrostType != HvacServiceInterfaceConstants.FeatureKind
                        .FRONT_DEFROST) {
                        mClimatePopUpController.onMaxDefStatusChanged(defrostType);
                    }
                } catch (StatusUpdateException e) {
                    mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                        "Defrost Type " + defrostType + " Status " + defrostStatus);
                    TraceLog.log(Log.WARN, HvacServiceConstants.TAG, e.getMessage());
                }
            } else if (defrostStatus == HvacServiceInterfaceConstants.DefrostStatus.BLINK
                || defrostStatus == HvacServiceInterfaceConstants.DefrostStatus.OFF) {
                int modeStatus;
                int zone;
                int fanSpeed;

                int autoTempZone = HvacServiceInterfaceConstants.FeatureKind
                    .FRONT_AUTO_TEMPERATURE;
                if (ScreenConfig.getInstance().isGChreokeeVehicle()
                    && defrostType == HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST) {
                    autoTempZone = HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE;
                }

                /* Show Auto popup if Auto mode enabled */
                if (defrostType != HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST
                    && isAutoStatus(autoTempZone)) {
                    try {
                        mClimatePopUpController.onAutoStatusChanged(autoTempZone,
                            HvacServiceInterfaceConstants.AutoTempStatus.ON);
                    } catch (StatusUpdateException e) {
                        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                            "Zone " + autoTempZone + " Status "
                                + HvacServiceInterfaceConstants.AutoTempStatus.ON);
                        TraceLog.log(Log.WARN, HvacServiceConstants.TAG, e.getMessage());
                    }
                } else {
                    /* Rear mode support is only for WL models*/
                    if (ScreenConfig.getInstance().isGChreokeeVehicle()
                        && defrostType == HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST) {

                        zone = HvacServiceInterfaceConstants.FeatureKind.REAR_MODE;
                        modeStatus = getRearModeStatus(zone);
                        fanSpeed = getBlowerFanSpeed(HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_CONTROL);
                    } else {
                        Boolean value = FeatureSetServiceManager.getInstance().getHvacSubfunctionMap()
                            .get(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE);
                        if (value != null && value) {
                            zone = HvacServiceInterfaceConstants.FeatureKind.TRI_MODE;
                            modeStatus = getTriModeStatus(zone);
                        } else {
                            zone = HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE;
                            modeStatus = getAirflowModeStatus(zone);
                        }
                        fanSpeed = getBlowerFanSpeed(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL);
                    }

                    /*
                     * Updating climate mode change pop up.*/
                    try {
                        log(Log.INFO, HvacServiceConstants.TAG,
                                "notify defrost status type_1 : " + zone + "ModeStatus" + modeStatus);
                        mClimatePopUpController.onBlowerModeChanged(zone, modeStatus, fanSpeed);
                    } catch (StatusUpdateException e) {
                        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                                "Zone " + zone + " Status " + modeStatus + " Fan Speed " + fanSpeed);
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "Defrost Status: " + defrostStatus);
            }
        }

        Bundle bundle = new Bundle();
        bundle.putInt("kind", defrostType);
        bundle.putInt(VALUE, defrostStatus);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, NULL_HANDLER);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_DEFROST_HANDLER_NULL);
        }

        RemoteCallbackList<IHvacServiceListener> remoteCallbackList = mPropertyCallBackHashMap.get(defrostType);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = HvacServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyDefrostStatus(defrostType, defrostStatus);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, HvacServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_DEFROST_REMOTE_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @brief  This interface notify the change in Sync.
     * @param  syncMode : Sync mode.
     * @param  syncStatus : Sync status.
     */
    @Override
    public void notifySyncStatus(int syncMode, int syncStatus) {
        entryLog();
        log(Log.INFO, HvacServiceConstants.TAG, "notify sync status status : " + syncStatus);
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SYNC_NOTIFY, syncStatus);

        // FRQA-6582 - There is no PopUp expected, When user changes settings using Rear Hard Controls.
        if (syncMode != HvacServiceInterfaceConstants.FeatureKind.REAR_SYNC) {
            /*
             * Updating climate sync change pop up.*/
            try {
                mClimatePopUpController.onSyncStateChange(syncStatus);
            } catch (StatusUpdateException e) {
                mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                    "Sync Status " + syncStatus);
            }
        }

        Bundle bundle = new Bundle();
        bundle.putInt("kind", HvacServiceInterfaceConstants.FeatureKind.SYNC);
        bundle.putInt(VALUE, syncStatus);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, NULL_HANDLER);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_SYNC_HANDLER_NULL);
        }

        RemoteCallbackList<IHvacServiceListener> remoteCallbackList = mPropertyCallBackHashMap
            .get(HvacServiceInterfaceConstants.FeatureKind.SYNC);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = HvacServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifySyncStatus(syncStatus);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, HvacServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_SYNC_REMOTE_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @brief This interface notify the change in HVAC Power.
     * @param hvacPowerZone : HVAC Power Zone.
     * @param hvacPowerStatus : value of the HVAC Power status.
     */
    @Override
    public void notifyHvacPowerStatus(int hvacPowerZone, int hvacPowerStatus) {
        entryLog();
        log(Log.INFO, HvacServiceConstants.TAG,
            "notify hvac power zone : " + hvacPowerZone + STATUS + hvacPowerStatus);
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_POWER_NOTIFY,
            new Integer[]{hvacPowerZone, hvacPowerStatus});

        if (hvacPowerZone == HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER) {
            /* Updating climate power change pop up. */
            try {
                mClimatePopUpController.onClimatePowerStatusChanged(hvacPowerZone, hvacPowerStatus,
                    mHvacFormatter.getPreviousPowerStatus());
            } catch (StatusUpdateException e) {
                mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                    "Hvac-Power Zone " + hvacPowerZone + " Status " + hvacPowerStatus);
                TraceLog.log(Log.WARN, HvacServiceConstants.TAG, e.getMessage());
            }

            /*
             * Updating in menu bar.*/
            if (hvacPowerZone == HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER) {
                try {
                    mComfortMenuBarSupport.onClimateHvacPowerUpdate(hvacPowerStatus);

                } catch (StatusUpdateException e) {
                    TraceLog.log(ClimatePopUpConstant.TAG, e.getMessage());
                    TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
                }
            }
        } else {
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "No need to update MenuBar and Popup");
        }

        Bundle bundle = new Bundle();
        bundle.putInt("kind", hvacPowerZone);
        bundle.putInt(VALUE, hvacPowerStatus);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, NULL_HANDLER);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_POWER_HANDLER_NULL);
        }

        RemoteCallbackList<IHvacServiceListener> remoteCallbackList = mPropertyCallBackHashMap.get(hvacPowerZone);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = HvacServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyHvacPowerStatus(hvacPowerZone,
                            hvacPowerStatus);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, HvacServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_POWER_REMOTE_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @brief  This interface to notify the working condition.
     * @param workingCondition : working condition.
     */
    @Override
    public void notifyWorkingCondition(boolean workingCondition) {
        entryLog();
        log(Log.INFO, HvacServiceConstants.TAG,
                "notify working condition : " + workingCondition);
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_NOTIFY_WORKING_CONDITION, workingCondition);

        /*
         * Updating working condition.*/
        mClimatePopUpController.notifyHvacWorkingStatus(workingCondition);
        Bundle bundle = new Bundle();
        bundle.putInt("kind", HvacServiceInterfaceConstants.FeatureKind.WORKING_CONDITION);
        bundle.putInt(VALUE, HvacServiceInterfaceConstants.FeatureKind.WORKING_CONDITION);
        bundle.putBoolean("working_status", workingCondition);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, NULL_HANDLER);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_NOTIFY_WORKING_CONDITION_HANDLER_NULL);
        }

        RemoteCallbackList<IHvacServiceListener> remoteCallbackList =
                mPropertyCallBackHashMap.get(HvacServiceInterfaceConstants.FeatureKind.WORKING_CONDITION);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = HvacServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyWorkingCondition(workingCondition);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, HvacServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_NOTIFY_WORKING_CONDITION_REMOTE_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @param status : hvac availability status.
     * @brief This interface to notify the feature availability complete.
     */
    @Override
    public void notifyHvacAvailabilityComplete(int status) {
        entryLog();
        log(Log.INFO, HvacServiceConstants.TAG, "notifyHvacAvailabilityComplete");
        mLoggerInstance.info(HvacServiceLogId.NOTIFY_HVAC_AVAILABILITY_COMPLETE);
        Bundle bundle = new Bundle();
        bundle.putInt("kind", HvacServiceInterfaceConstants.FeatureKind.HVAC_AVAILABILITY_COMPLETE);
        bundle.putInt(VALUE, status);

        Message msg = new Message();
        msg.setData(bundle);
        mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_NOTIFY_HVAC_AVAILABILITY_COMPLETE, status);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, NULL_HANDLER);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_POWER_HANDLER_NULL);
        }

        RemoteCallbackList<IHvacServiceListener> remoteCallbackList = mPropertyCallBackHashMap
            .get(HvacServiceInterfaceConstants.FeatureKind.HVAC_AVAILABILITY_COMPLETE);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = HvacServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyHvacAvailabilityComplete(status);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, HvacServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_POWER_REMOTE_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @brief This interface will notify the availability complete.
     */
    public void notifyHvacAvailabilityComplete() {
        entryLog();
        mHvacFormatter.notifyHvacAvailabilityComplete();

        exitLog();
    }

    /**
     * @brief This interface will notify the OperationModeStatus related to Ignition.
     */
    @Override
    public void notifyWorkingStatus(boolean ignStatus) {
        entryLog();
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_IGNITION_STATUS,
            "notifyWorkingStatus " + ignStatus);
        TraceLog.log(Log.INFO, HvacServiceConstants.TAG, "Ignition Off Status: " + ignStatus);
        mClimatePopUpController.notifyCurrentIgnitionStatus(ignStatus);
        exitLog();
    }

    /**
     * @brief  This interface will notify the status temp update.
     * @param tempButtonType :Temprature button type
     * @param tempZone : Current zone.
     * @param tempValue : Updated temp value.
     */
    @Override
    public void notifyStatusTemperature(int tempButtonType, int tempZone, TemperatureValue tempValue) {
        entryLog();
        TraceLog.log(Log.INFO, "BUTTON TYPE VALUE", "###tempButtonType Value#### " + tempValue);
        log(Log.INFO, HvacServiceConstants.TAG,
            "notify temperature zone : " + tempZone + ", celsius value : "
                + tempValue.getCelsius() + ", fahrenheit value : " + tempValue.getFahrenheit()
                + ", rotation angle : " + tempValue.getRotationAngle());
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_TEMPERATURE_NOTIFY,
            new Integer[]{tempZone, tempValue.getFahrenheit(), tempValue.getRotationAngle()});
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_NOTIFY_TEMPERATURE_CELSIUS_VALUE,
            String.valueOf(tempValue.getCelsius()));

        /*
         * Updating climate sync change pop up.*/
        try {
            mClimatePopUpController.onStatusTempChanged(tempZone, ClimatePopupUtil.getInstance()
                .getTempIndex(tempValue));
        } catch (StatusUpdateException e) {
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                "Zone " + tempZone + " Value " + tempValue);
            TraceLog.log(Log.INFO, HvacServiceConstants.TAG, e.getMessage());
        }

        if (tempButtonType == HvacServiceInterfaceConstants.FeatureKind.REAR_TEMPERATURE_SELECT
            || tempButtonType == HvacServiceInterfaceConstants.FeatureKind.FRONT_TEMPERATURE_SELECT) {

            Bundle bundle = new Bundle();
            bundle.putInt("kind", tempZone);
            bundle.putInt(VALUE, tempZone);
            bundle.putParcelable("tempValue", tempValue);

            Message msg = new Message();
            msg.setData(bundle);

            if (mHandler != null) {
                mHandler.setCallbackListener(mCallbacks);
                mHandler.sendMessage(msg);
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, NULL_HANDLER);
                mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_TEMPERATURE_HANDLER_NULL);
            }

            RemoteCallbackList<IHvacServiceListener> remoteCallbackList = mPropertyCallBackHashMap.get(tempZone);
            if (remoteCallbackList != null) {
                synchronized (sLockObj) {
                    int callbackNum = remoteCallbackList.beginBroadcast();
                    for (int iCount = HvacServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                        try {
                            remoteCallbackList.getBroadcastItem(iCount).notifyTemperature(tempZone, tempValue);
                        } catch (RemoteException remoteException) {
                            TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                        }
                    }
                    remoteCallbackList.finishBroadcast();
                }
            } else {
                log(Log.INFO, HvacServiceConstants.TAG, HvacServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
                mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_TEMPERATURE_REMOTE_LIST_EMPTY);
            }
        }
        exitLog();
    }

    /**
     * @brief  This interface will notify the System State Status.
     * @param systemStateModeStatus : Current system statue status.
     */
    @Override
    public void notifySystemStateStatus(boolean systemStateModeStatus) {
        entryLog();
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_SYSTEM_STATE_STATUS,
            "notifySystemStateStatus " + systemStateModeStatus);
        TraceLog.log(Log.INFO, HvacServiceConstants.TAG, "SystemStateStatus: " + systemStateModeStatus);
        mClimatePopUpController.notifyCurrentSystemStateStatus(systemStateModeStatus);
        exitLog();
    }

    /**
     * @param featureId : feature id.
     * @param status    : status value.
     * @brief Interface to notify rear blower increment button status.
     */
    @Override
    public void notifyRearBlowerIncrementDecrement(int featureId, int status, int modeStatus, int lockStatus) {
        log(Log.WARN, HvacServiceConstants.TAG,
            "notify rear blower increment featureId : " + featureId + STATUS + status
                + " mode " + modeStatus + " lock " + lockStatus + " popupFlag "
                + mHvacFormatter.getRearComfortPopupFlag());
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_REAR_BLOWER_INCREMENT_NOTIFY,
            new Integer[]{featureId, status});

        if (status == HvacServiceConstants.PRESSED) {
            try {
                if ((modeStatus != HvacServiceInterfaceConstants.ModeStatus.PANEL
                    && modeStatus != HvacServiceInterfaceConstants.ModeStatus.BILVI)
                    && mHvacFormatter.getRearComfortPopupFlag() == VehicleServiceConstants.POPUP_FLAG_OFF) {
                    mHvacFormatter.setRearComfortPopupFlag(VehicleServiceConstants.POPUP_FLAG_ON);
                    mClimatePopUpController.onRearComfortActivationStatusChanged();
                } else if (lockStatus == VehicleServiceConstants.REAR_LOCK
                    && mHvacFormatter.getRearComfortPopupFlag() == VehicleServiceConstants.POPUP_FLAG_OFF) {
                    mHvacFormatter.setRearComfortPopupFlag(VehicleServiceConstants.POPUP_FLAG_ON);
                    mClimatePopUpController.onRearComfortLockStatusChanged();
                } else {
                    log(Log.WARN, HvacServiceConstants.TAG, "notifyRearBlowerIncrementDecrement unhandled case");
                }
            } catch (StatusUpdateException e) {
                mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                    "notifyRearBlowerIncrement ");
                TraceLog.log(Log.WARN, HvacServiceConstants.TAG, e.getMessage());
            }
        }

    }

    /**
     * @brief Interface to notify alternate rear blower availability
     * @param status : status value
     */
    @Override
    public void notifyAlternateRearBlowerAvailability(boolean status) {
        try {
            if (status) {
                mClimatePopUpController.notifyAlternateRearBlowerAvailability();
            } else {
                mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_REAR_BLOWER_NOT_AVAILABLE);
            }
        } catch (StatusUpdateException e) {
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                    "ALTERNATE REAR BLOWER POPUP");
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, e.getMessage());
        }

    }

    /**
     * @breif Method to handle the action created from the rear comfort popup.
     */
    @Override
    public void notifyRearComfortPopup() {
        TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "notifyRearComfortPopup ");

        /*
         * Updating rear comfort pop up.*/
        try {
            mClimatePopUpController.onRearClimateStatusChanged();
        } catch (StatusUpdateException e) {
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION, "notifyRearComfortPopup");
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, e.getMessage());
        }
    }

    /**
     * @breif Menu bar initialization.
     * @param menuBarSupport Instance object.
     */
    @Override
    public void onReady(MenuBarSupport menuBarSupport) {
        TraceLog.log(Log.WARN, "MENU_POS", "onReady called");
        ScreenConfig.getInstance().setMenuBarInstance(menuBarSupport);
    }

    /**
     * @breif Temperature value update from Language change.
     */
    public void updateTempFromLanguageChange() {
        try {
            TemperatureValue tempValue = getTemperature(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL);
            mClimatePopUpController.onTempChanged(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL,
                ClimatePopupUtil.getInstance().getTempIndex(tempValue), true);
        } catch (StatusUpdateException e) {
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                "DRIVER_TEMP_CTRL_VALUE");
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, e.getMessage());
        }

        try {
            TemperatureValue tmpValue = getTemperature(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL);
            mClimatePopUpController.onTempChanged(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL,
                ClimatePopupUtil.getInstance().getTempIndex(tmpValue), true);
        } catch (StatusUpdateException e) {
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION,
                "PASSENGER_TEMP_CTRL_VALUE");
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Handler class for HVAC Notification
     */
    private static class HvacNotificationHandler extends Handler {

        /**
         * Variable contains reference of LogUtility.
         */
        private LogUtility mLoggerInstance;

        /**
         * Weak reference object
         */
        private WeakReference<RemoteCallbackList<IHvacServiceListener>> mCallback;

        /**
         * @brief Method to set callback reference of list of IHvacServiceListener.
         * @param callback : IHvacServiceListener callback list.
         */
        public void setCallbackListener(RemoteCallbackList<IHvacServiceListener> callback) {
            mCallback = new WeakReference<>(callback);
        }

        /**
         * @breif This method executes handler specified task
         * @param msg : Inastance of message bundle.
         */
        @Override
        public void handleMessage(Message msg) {
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
            Bundle bundle = msg.getData();
            int kind = bundle.getInt("kind");
            int status = bundle.getInt(VALUE);
            log(Log.INFO, HvacServiceConstants.TAG,
                "notification handler, handle message key : " + kind + STATUS + status);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_NOTIFY_DATA, new Integer[]{kind, status});
            RemoteCallbackList<IHvacServiceListener> callback = mCallback.get();

            if (callback != null) {
                int broadcastCount = callback.beginBroadcast();
                for (int index = 0; index < broadcastCount; index++) {
                    try {
                        if ((callback.getBroadcastItem(index)) != null) {
                            switch (kind) {
                                case HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION:
                                case HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION:
                                    callback.getBroadcastItem(index).notifyAirCondStatus(kind, status);
                                    break;
                                case HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE:
                                case HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE:
                                    callback.getBroadcastItem(index).notifyAutoTempContStatus(kind, status);
                                    break;
                                case HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION:
                                    callback.getBroadcastItem(index).notifyRecirculationStatus(status);
                                    break;
                                case HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST:
                                case HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST:
                                case HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST:
                                    callback.getBroadcastItem(index).notifyDefrostStatus(kind, status);
                                    break;
                                case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE:
                                    callback.getBroadcastItem(index).notifyTriModeStatus(status);
                                    break;
                                case HvacServiceInterfaceConstants.FeatureKind.SYNC:
                                    callback.getBroadcastItem(index).notifySyncStatus(status);
                                    break;
                                case HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER:
                                case HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER:
                                case HvacServiceInterfaceConstants.FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS:
                                    callback.getBroadcastItem(index).notifyHvacPowerStatus(kind, status);
                                    break;
                                case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE:
                                    callback.getBroadcastItem(index).notifyAirflowModeStatus(status);
                                    break;
                                case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE:
                                    callback.getBroadcastItem(index).notifyRearModeStatus(status);
                                    break;
                                case HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL:
                                case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_CONTROL:
                                    callback.getBroadcastItem(index).notifyBlowerFanSpeed(kind, status);
                                    break;
                                case HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT:
                                    callback.getBroadcastItem(index).notifyTempUnit(status);
                                    break;
                                case HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL:
                                case HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL:
                                case HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL:
                                case HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL:
                                case HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE:
                                    TemperatureValue temperatureValue = bundle.getParcelable("tempValue");
                                    callback.getBroadcastItem(index).notifyTemperature(kind, temperatureValue);
                                    TraceLog.log(Log.WARN, HvacServiceConstants.TAG,
                                        "Feature_Rear_Zone_Temp" + kind + "TempValue" + temperatureValue);
                                    break;
                                case HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK:
                                    callback.getBroadcastItem(index).notifyRearLockStatus(status);
                                    break;
                                case HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_AUTO_STAT:
                                    callback.getBroadcastItem(index).notifyRearHvacAutoStat(status);
                                    break;
                                case HvacServiceInterfaceConstants.FeatureKind.WORKING_CONDITION:
                                    callback.getBroadcastItem(index).notifyWorkingCondition(
                                        bundle.getBoolean("working_status"));
                                    break;
                                case HvacServiceInterfaceConstants.FeatureKind.HVAC_AVAILABILITY_COMPLETE:
                                    callback.getBroadcastItem(index).notifyHvacAvailabilityComplete(status);
                                    break;
                                case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_DECREMENT:
                                    //callback.getBroadcastItem(index).notifyRearBlowerDecrement(status);
                                    break;
                                case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_INCREMENT:
                                    //callback.getBroadcastItem(index).notifyRearBlowerIncrement(status);
                                    break;
                                default:
                                    break;
                            }
                        } else {
                            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_NOTIFY_NULL_ERROR);
                        }
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, remoteException);
                        mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_NOTIFY_BROADCAST_ERROR);
                    } catch (IllegalStateException illegalStateException) {
                        TraceLog.exceptionLog(HvacServiceConstants.TAG, illegalStateException);
                        mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_NOTIFY_ILLEGAL_STATE_ERROR);
                    }
                }
                callback.finishBroadcast();
            } else {
                log(Log.INFO, HvacServiceConstants.TAG, "handle message Call back is null");
                mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_NOTIFY_CALL_BACK_NULL);
            }
        }
    }

    /**
     * @brief Method to get the hvac sub features available or not and prepare as enum and send.
     * @return List : list with all hvac functions availability status.
     */
    public List<HvacSubfunction> getHvacSubfunction() {
        entryLog();
        List<HvacSubfunction> havcAvailability = new ArrayList<>();
        HashMap<Integer, Boolean> featureAvailableMap = FeatureSetServiceManager.getInstance().getHvacSubfunctionMap();
        for (Map.Entry<Integer, Boolean> entry : featureAvailableMap.entrySet()) {
            havcAvailability.add(new HvacSubfunction(entry.getKey(), entry.getValue()));
        }
        exitLog();
        return havcAvailability;
    }

    /**
     * @brief Method to check the rear tab availability details.
     * @return List : list with all comfort functions availability status.
     */
    public boolean getSeatFeatureAvailable() {
        entryLog();
        boolean isAvailable = false;
        ConcurrentHashMap<Integer, Object> featureAvailableMap = FeatureSetServiceManager.getInstance()
            .getComfortFeatureMap();
        for (Map.Entry<Integer, Object> entry : featureAvailableMap.entrySet()) {
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                "SeatFeatureAvailable Key : " + entry.getKey() + "value : " + entry.getValue());
            if (entry.getValue() instanceof Boolean) {
                boolean status = (Boolean) entry.getValue();
                if (status) {
                    isAvailable = true;
                    break;
                } else {
                    isAvailable = false;
                }
            }
        }
        exitLog();
        TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "getSeatFeatureAvailable" + isAvailable);
        return isAvailable;
    }

    /**
     * @brief This interface update status bar temp.
     */
    private void updateUnitChangeTemp() {
        try {
            Integer value = mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL);
            mClimatePopUpController.onUnitChanged(HvacServiceInterfaceConstants.FeatureKind
                .DRIVER_TEMP_CTRL, ClimatePopupUtil.getInstance()
                .getTempIndex(mHvacUtil.getIndicationValueOfCpuCom(value.byteValue())));
        } catch (StatusUpdateException e) {
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION, "DRIVER_TEMP_CTRL");
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, e.getMessage());
        }

        try {
            Integer value = mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL);
            mClimatePopUpController.onUnitChanged(HvacServiceInterfaceConstants
                .FeatureKind.PASS_TEMP_CTRL, ClimatePopupUtil.getInstance()
                .getTempIndex(mHvacUtil.getIndicationValueOfCpuCom(value.byteValue())));
        } catch (StatusUpdateException e) {
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION, "PASS_TEMP_CTRL");
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, e.getMessage());
        }

        try {
            Integer value = mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL);
            mClimatePopUpController.onUnitChanged(HvacServiceInterfaceConstants
                .FeatureKind.REAR_LEFT_TEMP_CTRL, ClimatePopupUtil.getInstance()
                .getTempIndex(mHvacUtil.getIndicationValueOfCpuCom(value.byteValue())));
        } catch (StatusUpdateException e) {
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION, "REAR_LEFT_TEMP_CTRL");
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, e.getMessage());
        }

        try {
            Integer value = mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL);
            mClimatePopUpController.onUnitChanged(HvacServiceInterfaceConstants
                .FeatureKind.REAR_RIGHT_TEMP_CTRL, ClimatePopupUtil.getInstance()
                .getTempIndex(mHvacUtil.getIndicationValueOfCpuCom(value.byteValue())));
        } catch (StatusUpdateException e) {
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_STATUS_UPDATE_EXCEPTION, "REAR_RIGHT_TEMP_CTRL");
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method to get the driver side proxi.
     * @return int : driver side status.
     */
    public int getDriverSide() {
        entryLog();
        exitLog();
        return ComfortSeatServiceManager.getInstance().getSeatDriverSide();
    }

    /**
     * @brief Method to get the driver side proxi.
     * @return int : driver side status.
     */
    public int getTempDriverSide() {
        entryLog();
        exitLog();
        return ComfortSeatServiceManager.getInstance().getTempDriverSide();
    }

    /**
     * @brief This interface returns the rear blower status
     * @return int : rear blower status
     */
    public int getAlternateRearBlowerStatus(int kind) throws RemoteException {
        log(Log.INFO, HvacServiceConstants.TAG, "get rear blower status");
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_GET_REAR_BLOWER_STATUS);
        int value = HvacServiceInterfaceConstants.INVALID_VALUE;
        entryLog();
        if (mHvacCache.containsKey(kind)) {
            value = mHvacCache.get(kind);
        } else {
            log(Log.WARN, HvacServiceConstants.TAG, "rear blower not found in map");
            mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_REAR_BLOWER_NOT_FOUND_IN_MAP);
        }
        exitLog();
        return value;
    }

    /**
     * @return True if feature available or else false.
     * @breif Method to check the availability of feature from FeatureSetService.
     */
    private boolean isAltRearBlowerFeatureAvailable() {
        return FeatureSetServiceManager.getInstance().isHvacFeatureAvailable(
            HvacServiceInterfaceConstants.FeatureKind.ALTERNATE_REAR_BLOWER_STATUS);
    }

    /**
     * @return int : vehicle model.
     * @brief Method to get the vehicle model.
     */
    public int getCanArchitecture() {
        entryLog();
        exitLog();
        int value = mHvacCache.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE);
        TraceLog.log(Log.WARN, "PROXI_VEHICLE_CAN_ARCHITECTURE", "getCanArchitecture Value: " + value);
        return value;
    }
}
