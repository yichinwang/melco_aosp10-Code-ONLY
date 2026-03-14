/**
 * @file HvacServiceInterfaceManager.java
 * @brief HvacServiceInterfaceManager class provides interface to connect with Climate service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Navaneeth K. R.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceInterface;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @biref : Service connection manager class to connect to the HVAC service.
 */
public class HvacServiceInterfaceManager implements ServiceConnection {

    /**
     * Instance of HVAC ServiceInterfaceManager
     */
    private static final HvacServiceInterfaceManager HVAC_SERVICE_INTERFACE_MANAGER =
            new HvacServiceInterfaceManager();

    /**
     * Instance of IClimateServiceInterface.
     */
    private IHvacServiceInterface mHvacServiceInterface = null;

    /**
     * Instance for the HvacServiceInitialState.
     */
    private HvacServiceInitialState mHvacServiceInitialState;

    /**
     * Instance for the Hvac service interface.
     */
    private HvacServiceListener mHvacServiceListener;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the LogUtil.
     */
    private boolean mIsAppForGround;

    /**
     * Instance of the LogUtil.
     */
    private boolean mIsWidgetForGround;

    /**
     * Instance of the LogUtil.
     */
    private boolean mIsFromWidget;

    /**
     * Instance of the LogUtil.
     */
    private boolean mIsVisibilityUpdateRequired;

    /**
     * Instance of the LogUtil.
     */
    private boolean mIsWidgetVisibilityUpdateRequired;

    /**
     * Instance of Handler
     */
    private Handler mHandler;

    /**
     * @brief Constructor of HvacServiceInterfaceManager Class.
     */
    private HvacServiceInterfaceManager() {
        entryLog();
        mHandler = new Handler(Looper.getMainLooper());
        mIsAppForGround = false;
        mIsWidgetForGround = false;
        mIsWidgetVisibilityUpdateRequired = false;
        mHvacServiceListener = new HvacServiceListener();
        mHvacServiceInitialState = HvacServiceInitialState.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        TraceLog.log(Log.INFO, TAG, "Hvac Service HvacServiceInterfaceManager isAppForground false");
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_HVAC_ISAPPFORGROUND_FALSE);
        exitLog();
    }

    /**
     * @brief Method for retrieving the singleton instance
     of HvacServiceInterfaceManager class.
     * @return HvacServiceInterfaceManager Service interface manager instance.
     */
    public static HvacServiceInterfaceManager getInstance() {
        return HVAC_SERVICE_INTERFACE_MANAGER;
    }

    /**
     * @brief Method to bind with climate service.
     * @param context Current context.
     */
    public void bindService(Context context, boolean isFromWidget) {
        TraceLog.entryLog();
        mIsFromWidget = isFromWidget;
        mLogUtility.info(Constants.LOG_HVACMANAGER_BINDSERVICE, isFromWidget);
        if (mHvacServiceInterface == null) {
            Intent hvacServiceIntent = new Intent();
            hvacServiceIntent.setPackage(Constants.HvacServiceInfo.PACKAGE_NAME);
            hvacServiceIntent.setClassName(Constants.HvacServiceInfo.PACKAGE_NAME,
                    Constants.HvacServiceInfo.CLASS_NAME);
            hvacServiceIntent.putExtra(Constants.BINDER_TYPE, Constants.BINDER_TYPE_VALUE);

            TraceLog.log(Log.INFO, TAG, "Comfort widget binding called");
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_COMFORT_WIDGET_BINDING_CALL);
            if (context.bindService(hvacServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                TraceLog.log(Log.INFO, TAG, "Hvac Service Binding Successful");
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_COMFORT_WIDGET_BINDING_SUCCESSFUL);
            }
        } else {

            /*
             * Service is already bounded by the application*/
            TraceLog.log(TAG, "Hvac Service Binding updateHvacAvailabilityComplete");
            updateHvacAvailabilityComplete();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Climate screen visibility.
     * @param isAppForGround true if this fragment's UI is currently visible to the user,
     *                       false if it is not.
     */
    public void setClimateWidgetVisibility(boolean isAppForGround) {
        mIsWidgetForGround = isAppForGround;
        TraceLog.log(Log.INFO, TAG, "Hvac Service bindService isWidgetForground " + mIsWidgetForGround);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_COMFORT_WIDGET_IS_FORGROUND_STATUS, mIsWidgetForGround);
        if (mHvacServiceInterface != null) {
            TraceLog.log(Log.INFO, TAG, "mHvacServiceInterface is not null isWidgetForground "
                    + mIsWidgetForGround);
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_COMFORT_WIDGET_INTERFACE_NOT_NULL);
            try {
                mHvacServiceInterface.setClimateWidgetAvailability(mIsWidgetForGround);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(TAG, e);
            }
        } else {
            mIsWidgetVisibilityUpdateRequired = true;
        }
    }

    /**
     * @brief Method to update Climate screen visibility.
     */
    public void setClimateVisibility(boolean isAppForGround) {
        mIsAppForGround = isAppForGround;
        TraceLog.log(Log.INFO, TAG, "Hvac Service bindService isAppForground " + mIsAppForGround);
        mLogUtility.info(Constants.LOG_HVACMANAGER_SETCLIMATEVISIBILITY, mIsAppForGround);
        if (mHvacServiceInterface != null) {
            TraceLog.log(Log.INFO, TAG, "mHvacServiceInterface is not null mIsAppForground "
                    + mIsAppForGround);
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_COMFORT_WIDGET_INTERFACE_NOT_NULL);
            try {
                mHvacServiceInterface.setComfortScreenAvailability(mIsAppForGround);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(TAG, e);
            }
        } else {
            mIsVisibilityUpdateRequired = true;
        }
    }

    /**
     * @brief Method to update Climate screen visibility.
     */
    public void setRearScreenVisibility(boolean isRearForGround) {
        TraceLog.log(Log.INFO, TAG, "Hvac Service bindService isRearForGround " + isRearForGround);
        mLogUtility.info(Constants.LOG_HVACMANAGER_SETREARVISIBILITY,
                "Hvac Service bindService isRearForGround " + isRearForGround);

        if (mHvacServiceInterface != null) {
            TraceLog.log(Log.INFO, TAG, "mHvacServiceInterface is not null isRearForGround "
                    + isRearForGround);
            mLogUtility.info(Constants.LOG_HVACMANAGER_SETREARVISIBILITY,
                    "mHvacServiceInterface is not null isRearForGround "
                            + isRearForGround);
            try {
                mHvacServiceInterface.setRearScreenVisibility(isRearForGround);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(TAG, e);
            }
        }
    }

    /**
     * @brief Method to unbind with climate service should be called from widget.
     */
    public void unBindServiceFromWidget(Context context) {
        boolean interfaceNotNull = mHvacServiceInterface != null;
        TraceLog.log(Log.INFO, TAG, "updateApplicationHiddenFromWidget mHvacServiceInterface != null"
                + interfaceNotNull);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_COMFORT_UNBIND_INTERFACE_NOT_NULL, interfaceNotNull);
        if (interfaceNotNull) {
            try {
                context.unbindService(this);
                mHvacServiceInterface = null;
            } catch (IllegalArgumentException exception) {
                TraceLog.log(Log.INFO, TAG, "Service not registered ");
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_SERVICE_NOT_REGISTERED);
            }

        }
    }

    /**
     * @brief Method to unbind and set visibility with climate service should be called from HMI.
     */
    public void unBindServiceFromHmi(Context context) {
        boolean interfaceNotNull = mHvacServiceInterface != null;
        TraceLog.log(Log.INFO, TAG, "updateApplicationHiddenFromHmi mHvacServiceInterface != null " + interfaceNotNull);
        mLogUtility.info(Constants.LOG_HVACMANAGER_UNBINDSERVICEHMI, interfaceNotNull);
        if (interfaceNotNull) {
            try {
                context.unbindService(this);
                mHvacServiceInterface = null;
            } catch (IllegalArgumentException exception) {
                TraceLog.log(Log.WARN, TAG, "Service not registered ");
            }
        }
    }

    /**
     * @brief Method to update the current page index.
     */
    public void updatePageIndexChange(int index, boolean isRearAvailable, boolean seatTabAvailable) {
        try {
            if (mHvacServiceInterface != null) {
                mHvacServiceInterface.setUserCurrentPageIndex(index,
                        isRearAvailable, seatTabAvailable);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to set the press status of AC.
     * @param propertyType A/C type
     * @param pressStatus View press status
     */
    public void setAirCondPressStatus(int propertyType, int pressStatus) {
        TraceLog.entryLog();

        /*
         * Checking working status enable.*/
        if (!mHvacServiceListener.isIgnitionOn()) {
            return;
        }

        try {
            if (mHvacServiceInterface != null) {
                TraceLog.log(Log.INFO, TAG, "setAirCondPressStatus");
                mHvacServiceInterface.setAirCondPressStatus(propertyType, pressStatus);
                mLogUtility.info(Constants.LOG_CLIMATE_PRESS_REQUEST_SENT, "AC press");
            }

        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(TAG, remoteException);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the press status of Recirculation.
     * @param propertyType Recirculation type
     * @param pressStatus View press status
     */
    public void setRecirculationPressStatus(int propertyType, int pressStatus) {
        TraceLog.entryLog();

        /*
         * Checking working status enable.*/
        if (!mHvacServiceListener.isIgnitionOn()) {
            return;
        }

        try {
            if (mHvacServiceInterface != null) {
                TraceLog.log(Log.INFO, TAG, "setRecirculationPressStatus");
                mHvacServiceInterface.setRecirculationPressStatus(pressStatus);
                mLogUtility.info(Constants.LOG_CLIMATE_PRESS_REQUEST_SENT, "Recirc press");
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(TAG, remoteException);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the press status of AC.
     * @param propertyType Property value.
     * @param pressStatus View press status
     */
    public void updateSyncStatus(int propertyType, int pressStatus) {
        TraceLog.entryLog();

        /*
         * Checking working status enable.*/
        if (!mHvacServiceListener.isIgnitionOn()) {
            return;
        }

        try {
            if (mHvacServiceInterface != null) {
                TraceLog.log(Log.INFO, TAG, "setSyncPressStatus");
                mHvacServiceInterface.setSyncPressStatus(propertyType, pressStatus);
                mLogUtility.info(Constants.LOG_CLIMATE_PRESS_REQUEST_SENT, "setSyncPress");
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(TAG, remoteException);
        }

        TraceLog.exitLog();
    }


    /**
     * @brief Method to set the press status of AC.
     * @param propertyType Property value.
     * @param pressStatus View press status
     */
    public void updateDeforest(int propertyType, int pressStatus) {
        TraceLog.entryLog();

        /*
         * Checking working status enable.*/
        if (!mHvacServiceListener.isIgnitionOn()) {
            return;
        }

        try {
            if (mHvacServiceInterface != null) {
                TraceLog.log(Log.INFO, TAG, "setDefrostPressStatus");
                mHvacServiceInterface.setDefrostPressStatus(propertyType, pressStatus);
                mLogUtility.info(Constants.LOG_CLIMATE_PRESS_REQUEST_SENT, "Defrost type" + propertyType);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(TAG, remoteException);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the press status of Auto temp.
     * @param propertyType User current zone.
     * @param pressStatus View press status
     */
    public void updateAuto(int propertyType, int pressStatus) {
        TraceLog.entryLog();

        /*
         * Checking working status enable.*/
        if (!mHvacServiceListener.isIgnitionOn()) {
            return;
        }

        try {
            if (mHvacServiceInterface != null) {
                TraceLog.log(Log.INFO, TAG, "setAutoTempContPressStatus");
                mHvacServiceInterface.setAutoTempContPressStatus(propertyType, pressStatus);
                mLogUtility.info(Constants.LOG_CLIMATE_PRESS_REQUEST_SENT, "Auto");
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(TAG, remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the press status of Auto temp.
     * @param propertyType User current zone.
     * @param pressStatus View press status
     */
    public void toggleClimatePower(int propertyType, int pressStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "toggleClimatePower called");
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_TOGGLE_CLIMATE_POWER);
        /*
         * Checking working status enable.*/
        if (!mHvacServiceListener.isIgnitionOn()) {
            TraceLog.log(Log.INFO, TAG, "toggleClimatePower working condition "
                    + mHvacServiceListener.isIgnitionOn());
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_TOGGLE_CLIMATE_POWER, "toggleClimatePower working condition "
                    + mHvacServiceListener.isIgnitionOn());
            return;
        }

        if (mHvacServiceInterface != null) {

            TraceLog.log(Log.INFO, TAG, "toggleClimatePower mHandler post invoked " + pressStatus);
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_TOGGLE_CLIMATE_POWER_PRESS_STATUS, pressStatus);
            if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {

                try {
                    mHvacServiceInterface.setHvacPowerPressStatus(propertyType, pressStatus);
                } catch (RemoteException remoteException) {
                    TraceLog.log(Log.INFO, TAG, "toggleClimatePower RemoteException " + remoteException.getMessage());
                    mLogUtility.info(Constants.LOG_CLIMATE_HMI_TOGGLE_CLIMATE_POWER,
                            "toggleClimatePower RemoteException " + remoteException.getMessage());
                    TraceLog.exceptionLog(TAG, remoteException);
                }

            } else if (mHandler != null) {

                mHandler.postDelayed(() -> {
                    try {
                        TraceLog.log(Log.INFO, TAG, "toggleClimatePower setHvacPowerPressStatus"
                                + " called pressStatus :" + pressStatus);
                        mLogUtility.info(Constants.LOG_CLIMATE_HMI_TOGGLE_CLIMATE_SET_POWER_PRESS_STATUS, pressStatus);
                        mHvacServiceInterface.setHvacPowerPressStatus(propertyType, pressStatus);
                        TraceLog.log(Log.INFO, TAG, "toggleClimatePower HvacPowerPressStatus sent"
                                + " pressStatus :" + pressStatus);
                        mLogUtility.info(Constants.LOG_CLIMATE_HMI_TOGGLE_CLIMATE_SEND_POWER_PRESS_STATUS, pressStatus);
                    } catch (RemoteException remoteException) {
                        TraceLog.log(Log.INFO, TAG, "toggleClimatePower RemoteException "
                                + remoteException.getMessage());
                        mLogUtility.info(Constants.LOG_CLIMATE_HMI_TOGGLE_CLIMATE_SEND_POWER_PRESS_STATUS,
                                "toggleClimatePower RemoteException " + remoteException.getMessage());

                        TraceLog.exceptionLog(TAG, remoteException);
                    }

                }, Constants.POWER_PRESSED_DELAY);

            } else {
                TraceLog.log(Log.DEBUG, TAG, "toggleClimatePower PressStatus NOT_PRESSED");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "toggleClimatePower : req not send, mHvacServiceInterface : "
                    + mHvacServiceInterface + " mHandler : " + mHandler);
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_COMFORT_INTERFACE_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the press status of Air flow mode.
     * @param propertyType property to update.
     * @param pressStatus View press status
     */
    public void updateAirFlowMode(int propertyType, int pressStatus) {
        TraceLog.entryLog();

        /*
         * Checking working status enable.*/
        if (!mHvacServiceListener.isIgnitionOn()) {
            return;
        }

        try {
            if (mHvacServiceInterface != null) {
                switch (propertyType) {
                    case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_WINDSHIELD:
                    case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_PANEL:
                    case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_FLOOR:
                        mHvacServiceInterface.setTriModePressStatus(propertyType, pressStatus);
                        TraceLog.log(Constants.TAG, "Tri mode" + propertyType
                                + " : " + pressStatus);
                        break;
                    case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_BILVI:
                    case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_FLOOR:
                    case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_MIX:
                    case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_PANEL:
                    case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_WINDSHIELD:
                        mHvacServiceInterface.setAirflowModePressStatus(propertyType, pressStatus);
                        TraceLog.log(Log.INFO, TAG, "setAirflowModePressStatus" + propertyType
                                + " : " + pressStatus);
                        mLogUtility.info(Constants.LOG_CLIMATE_PRESS_REQUEST_SENT, "Airflowmode");
                        break;
                    default:
                        //do nothing
                        break;
                }
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(TAG, remoteException);
        }
    }

    /**
     * @brief Method to set value of Blower fan speed.
     * @param blowerZone Blower zone weather it is front or rear.
     * @param blowerButtonType Button type , Which button it is select or click.
     * @param pressStatus Press status of the button.
     * @param blowerFanSpeed Fan speed.
     */
    public void setBlowerSpeed(int blowerZone, int blowerButtonType, int blowerFanSpeed,
                               int pressStatus) {
        TraceLog.entryLog();

        /*
         * Checking working status enable.*/
        if (!mHvacServiceListener.isIgnitionOn()) {
            return;
        }

        try {
            if (mHvacServiceInterface != null) {
                mHvacServiceInterface.setBlowerPressStatus(blowerZone, blowerButtonType,
                        pressStatus, blowerFanSpeed);
                TraceLog.log(Log.INFO, TAG, "setBlowerSpeed called");
                mLogUtility.info(Constants.LOG_CLIMATE_PRESS_REQUEST_SENT, "blower");
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(TAG, remoteException);
        }
    }

    /**
     * @brief Method to set value of Blower fan speed.
     * @param tempZone Blower zone weather it is front or rear.
     * @param tempButtonType Button type , Which button it is select or click.
     * @param pressStatus Press status of the button.
     * @param temp Temperature data.
     */
    public void setTemperature(int tempZone, int tempButtonType, int pressStatus, TemperatureValue temp) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setTemperature" + temp
                + " tempzone" + tempZone + "tempButtonType" + tempButtonType);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_SET_TEMPERATURE,
                new Integer[]{tempZone, tempButtonType});
        /*
         * Checking working status enable.*/
        if (!mHvacServiceListener.isIgnitionOn()) {
            return;
        }

        try {
            if (mHvacServiceInterface != null) {
                mHvacServiceInterface.setTemperature(tempZone, tempButtonType, pressStatus, temp);
                TraceLog.log(Log.INFO, TAG, "setTemp called" + temp);
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_SET_TEMPERATURE_CALLED,
                        "Celsius : " + temp.getCelsius() + " Fahrenheit " + temp.getFahrenheit()
                                + " Rotating Angle " + temp.getRotationAngle());
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(TAG, remoteException);
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_SET_TEMPERATURE_CALLED,
                    "Celsius : " + temp.getCelsius() + " Fahrenheit " + temp.getFahrenheit()
                            + " Rotating Angle " + temp.getRotationAngle());
        }
    }

    /**
     * @brief Rear Lock feature available.
     */
    public void setRearLock(int pressStatus) {
        TraceLog.entryLog();

        /*
         * Checking working status enable.*/
        if (!mHvacServiceListener.isIgnitionOn()) {
            return;
        }

        try {
            if (mHvacServiceInterface != null) {
                mHvacServiceInterface.setRearLockPressStatus(pressStatus);
                TraceLog.log(Log.INFO, TAG, "setRearLock called");
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_SET_REAR_LOCK_CALLED);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(TAG, remoteException);
        }
    }

    /**
     * @brief Method to update mode status.
     * @param modeZone Button mode zone.
     * @param pressStatus Button Press status.
     */
    public void setRearModePressStatus(int modeZone, int pressStatus) {
        TraceLog.entryLog();

        /*
         * Checking working status enable.*/
        if (!mHvacServiceListener.isIgnitionOn()) {
            return;
        }

        try {
            if (mHvacServiceInterface != null) {
                mHvacServiceInterface.setRearModePressStatus(modeZone, pressStatus);
                TraceLog.log(Log.INFO, TAG, "setPanelState called" + modeZone + "press : " + pressStatus);
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_SET_REAR_MODE_PRESS_STATUS,
                        new Integer[]{modeZone, pressStatus});
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(TAG, remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Collecting all the initial value of all properties.
     */
    public void updatePropertyDetails(List<ClimateProperty> propertyList) {
        try {
            mHvacServiceInitialState.updateCurrentStatus(propertyList);
            TraceLog.log(Log.INFO, TAG, "Collecting all the details of the HVAC property");
        } catch (RemoteException e) {
            TraceLog.exceptionLog(TAG, e);
        }
    }


    /**
     * @breif Method gets called on service connection.
     * @param name Connected component name.
     * @param service Binder service.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        TraceLog.log(TAG, "Comfort onServiceConnected called");
        mLogUtility.debug(Constants.SERVICE_CONNECTED, "Comfort onServiceConnected called");

        TraceLog.entryLog();
        try {
            setBinder(service);
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(TAG, remoteException);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method get called on service disconnected.
     * @param name Component name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "HVAC service connection failed.");
        mHvacServiceInterface = null;
        mLogUtility.debug(Constants.LOG_CLIMATE_SERVICE_DISCONNECTED);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the binder of the HVAC service and extract the listener of the service
         and then subscribe listener.
     * @param service Service binder reference.
     * @throws RemoteException Exception.
     */
    private void setBinder(IBinder service) throws RemoteException {
        mHvacServiceInterface = IHvacServiceInterface.Stub.asInterface(service);
        mHvacServiceInterface.subscribe(mHvacServiceListener);
        getCanArchitecture();
        TraceLog.log(Log.INFO, TAG, "Hvac Service Binding Successful mIsAppForGround"
                + mIsAppForGround);
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_SET_BINDING_CALL_APP_STATE, mIsAppForGround);

        if (mIsVisibilityUpdateRequired) {          /* To block false update from Widget Service Connection*/
            mIsVisibilityUpdateRequired = false;
            mHvacServiceInterface.setComfortScreenAvailability(mIsAppForGround);
        }

        if (mIsFromWidget) {
            mIsWidgetVisibilityUpdateRequired = false;
            mHvacServiceInterface.setClimateWidgetAvailability(mIsWidgetForGround);
        } else {
            mIsWidgetVisibilityUpdateRequired = false;
            mIsWidgetForGround = false;
            mHvacServiceInterface.setClimateWidgetAvailability(mIsWidgetForGround);
        }

        /*
         * Updating the initial state availability details.*/
        mHvacServiceInitialState.setHvacServiceInterface(mHvacServiceInterface);
        updateHvacAvailabilityComplete();
        TraceLog.log(Log.INFO, TAG, "Hvac Service Binding Successful");
        mLogUtility.info(Constants.LOG_CLIMATE_SERVICE_CONNECTED, mIsAppForGround);
    }

    /**
     * @brief Collecting all the initial value of all properties.
     Call this method for the first time when the required to collect all
     climate feature availability the details.
     */
    public void collectFeatureAvailability() {
        try {
            updateVehicleModel();
            updateDriverSide();
            mHvacServiceInitialState.updateAvailabilityState();
            getWorkingCondition();
            TraceLog.log(Log.INFO, TAG, "Collecting all the details of the HVAC property");
        } catch (RemoteException e) {
            TraceLog.exceptionLog(TAG, e);
        }
    }

    /**
     * @breif Method to get the front blower speed.
     * @return Current front blower speed.
     */
    public int getFrontBlowerSpeed() {
        int blowerSpeed = HvacServiceInterfaceConstants.INVALID_VALUE;
        try {
            if (mHvacServiceInterface != null) {
                blowerSpeed = mHvacServiceInterface.getBlowerFanSpeed(HvacServiceInterfaceConstants
                        .FeatureKind.FRONT_BLOWER_CONTROL);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(TAG, e);
        }
        return blowerSpeed;
    }

    /**
     * @breif Method to get the rear blower speed.
     * @return Current rear blower speed.
     */
    public int getRearBlowerSpeed() {
        int blowerSpeed = HvacServiceInterfaceConstants.INVALID_VALUE;
        try {
            if (mHvacServiceInterface != null) {
                blowerSpeed = mHvacServiceInterface.getBlowerFanSpeed(HvacServiceInterfaceConstants
                        .FeatureKind.REAR_BLOWER_CONTROL);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(TAG, e);
        }
        return blowerSpeed;
    }

    /**
     * @brief Method to get Climate Power Status.
     */
    public int getFrontClimatePowerStatus() {
        int status = HvacServiceInterfaceConstants.INVALID_VALUE;
        try {
            if (mHvacServiceInterface != null) {
                status = mHvacServiceInterface
                        .getHvacPowerStatus(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER);
                TraceLog.log(Log.INFO, TAG, "Front power status : " + status);
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_FRONT_POWER_STATE, status);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(TAG, e);
        }
        return status;
    }

    /**
     * @brief Method to get Climate Power Status.
     */
    public int getRearClimatePowerStatus() {
        int status = HvacServiceInterfaceConstants.INVALID_VALUE;
        try {
            if (mHvacServiceInterface != null) {
                status = mHvacServiceInterface
                        .getHvacPowerStatus(HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(TAG, e);
        }
        return status;
    }

    /**
     * @breif Method to check the driver side.
     */
    private void updateDriverSide() {
        int status = HvacServiceInterfaceConstants.DEFAULT_SETTING_VALUE;
        int tempZone = HvacServiceInterfaceConstants.DEFAULT_SETTING_VALUE;
        try {
            if (mHvacServiceInterface != null) {
                status = mHvacServiceInterface.getDriverSide();
                tempZone = mHvacServiceInterface.getTempDriverSide();
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(TAG, e);
        }
        ClimatePropertyPool.getInstance().getSeatObservable(Constants.CLIMATE_DRIVER_SEAT_ZONE)
                .setData(status);
        ClimatePropertyPool.getInstance().getSeatObservable(Constants.CLIMATE_DRIVER_TEMP_ZONE)
                .setData(tempZone);
    }

    /**
     * @brief Method to update vehicle model.
     */
    private void updateVehicleModel() {
        int status = HvacServiceInterfaceConstants.DEFAULT_SETTING_VALUE;
        try {
            if (mHvacServiceInterface != null) {
                status = mHvacServiceInterface.getVehicleModel();
                ScreenConfig.getInstance().setVehicleModel(status);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        TraceLog.log(Log.INFO, Constants.TAG, "Current Vehicle Model in HVAC manager: " + status);
        mLogUtility.info(Constants.LOG_SHORTCUT_COMFORT_VEHICLE_MODEL_HVAC_SM, status);
    }

    /**
     * @breif Method to check the hvac availability complete status.
     */
    public void updateHvacAvailabilityComplete() {
        int status = HvacServiceInterfaceConstants.DEFAULT_SETTING_VALUE;
        try {
            if (mHvacServiceInterface != null) {
                status = mHvacServiceInterface.getHvacAvailabilityComplete();
                TraceLog.log(Log.INFO, TAG, "HvacInterfacemanager updateHvacAvailabilityComplete status " + status);
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_HAVC_AVAILABILITY_COMPLETE_STATUS, status);

            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(TAG, e);
        }
        mLogUtility.debug(Constants.LOG_CLIMATE_FEATURE_AVAILABILITY, status);
        ClimateProperty climateProperty = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind
                        .HVAC_AVAILABILITY_COMPLETE);
        climateProperty.setAvailability(true);
        climateProperty.setData(status);
        TraceLog.log(TAG, "Comfort widget updateHvacAvailabilityComplete"
                + " called status :" + status);
    }

    /**
     * @brief Method to get the working status based on ignition and tlm status.
     */
    public void getWorkingCondition() {
        entryLog();
        try {
            if (mHvacServiceInterface != null) {
                mHvacServiceInterface.getWorkingCondition();
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(TAG, e);
        }
        exitLog();
    }

    /**
     * @brief Method to update the auto mode.
     */
    public void updateAirflowAuto() {
        mHvacServiceInitialState.updateAirFlowAuto();
    }

    /**
     * @brief Method to update the rear auto mode.
     */
    public void updateRearAirflowAuto() {
        mHvacServiceInitialState.updateRearAirFlowAuto();
    }

    /**
     * @brief Method to update the auto mode.
     */
    public void disableAirflowAutoMode() {
        boolean isTriModeAvailable = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE).getAvailability();
        int status;
        if (isTriModeAvailable) {
            status = getTriModeStatus();
        } else {
            status = getAirFlowModeStatus();
        }
        mHvacServiceInitialState.disableAirFlowAuto(status, isTriModeAvailable);
    }

    /**
     * @brief Method to disable the auto mode.
     */
    public void disableRearAirFlowAutoMode() {
        boolean isRearModeAvailable = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE).getAvailability();
        if (isRearModeAvailable) {
            mHvacServiceInitialState.disableRearAirFlowAuto(getRearModeStatus());
        }
    }

    /**
     * @brief Method to get the seat feature available from the proxy.
     */
    public boolean getIsSeatFeatureAvailable() {
        entryLog();
        boolean isTabAvailable = false;
        try {
            if (mHvacServiceInterface != null) {
                isTabAvailable = mHvacServiceInterface.getSeatAvailibilityStatus();
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        exitLog();
        return isTabAvailable;
    }

    /**
     * @breif Method to check whether service is connected or not
     * @return Return status
     */
    public boolean isServiceConnected() {
        boolean isConnected = mHvacServiceInterface != null;
        TraceLog.log(Log.WARN, Constants.TAG, "isServiceConnected " + isConnected);
        return isConnected;
    }

    /**
     * @breif Method to get current rear mode status.
     */
    private int getRearModeStatus() {
        int status = HvacServiceInterfaceConstants.DEFAULT_SETTING_VALUE;
        try {
            if (mHvacServiceInterface != null) {
                status = mHvacServiceInterface.getRearModeStatus();
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(TAG, e);
        }
        return status;
    }

    /**
     * @breif Method to check the driver side.
     */
    private int getTriModeStatus() {
        int status = HvacServiceInterfaceConstants.DEFAULT_SETTING_VALUE;
        try {
            if (mHvacServiceInterface != null) {
                status = mHvacServiceInterface.getTriModeStatus();
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(TAG, e);
        }
        return status;
    }

    /**
     * @breif Method to check the driver side.
     */
    private int getAirFlowModeStatus() {
        int status = HvacServiceInterfaceConstants.DEFAULT_SETTING_VALUE;
        try {
            if (mHvacServiceInterface != null) {
                status = mHvacServiceInterface.getAirflowModeStatus();
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(TAG, e);
        }
        return status;
    }

    /**
     * @breif Method to get CAN Architecture
     */
    public int getCanArchitecture() {
        TraceLog.entryLog();
        int status = HvacServiceInterfaceConstants.DEFAULT_SETTING_VALUE;
        try {
            if (mHvacServiceInterface != null) {
                status = mHvacServiceInterface.getCanArchitecture();
                ScreenConfig.getInstance().setCanArchitectureId(status);
            } else {
                status = ScreenConfig.getInstance().getCanArchitectureId();
                mLogUtility.debug(Constants.LOG_CLIMATE_HMI_GET_CAN_ARCHITECTURE_STATUS,
                        "mHvacServiceInterface is null " + status);
                TraceLog.log(Log.WARN, TAG, "mHvacServiceInterface is null ");
            }

        } catch (RemoteException e) {
            TraceLog.exceptionLog(TAG, e);
        }
        TraceLog.log(Log.INFO, TAG, "getCanArchitecture Pnet " + status);
        mLogUtility.debug(Constants.LOG_CLIMATE_HMI_GET_CAN_ARCHITECTURE_STATUS, status);
        TraceLog.exitLog();
        return status;
    }
}
