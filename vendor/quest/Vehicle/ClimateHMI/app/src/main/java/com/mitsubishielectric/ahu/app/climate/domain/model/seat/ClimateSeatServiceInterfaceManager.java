/**
 * @file        ClimateSeatServiceInterfaceManager.java
 * @brief       ClimateSeatServiceInterfaceManager class base class to update the data according
 *              to the seat position.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.domain.model.shortcut.ComfortShortcutModel;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortShortcutOption;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceInterface;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @breif Class to provide the actual service communication on update of the heated, vented or steering
 *        on user data change.
 */
public class ClimateSeatServiceInterfaceManager implements ServiceConnection {

    /**
     * Instance of Climate SeatServiceInterface Manager.
     */
    private static final ClimateSeatServiceInterfaceManager CLIMATE_SEAT_SERVICE_INTERFACE_MANAGER =
            new ClimateSeatServiceInterfaceManager();

    /**
     * Instance of ClimateSeatServiceListener.
     */
    private ClimateSeatServiceListener mSeatServiceListener;

    /**
     * Instance of IComfortSeatServiceInterface.
     */
    private IComfortSeatServiceInterface mIComfortSeatServiceInterface;


    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of ComfortServiceInitialState.
     */
    private ComfortServiceInitialState mComfortServiceInitialState;

    /**
     * Instance of VehicleControlModel
     */
    private ComfortShortcutModel mComfortShortcutModel;

    /**
     * Variable to hold the application context
     */
    private Context mContext;

    /**
     * Variable to hold the application context
     */
    private boolean mIsFromWidget;

    /**
     * Boolean for service binding
     */
    private boolean mIsServiceBinded = false;

    /**
     * Instance of the LogUtil.
     */
    private boolean mIsWidgetVisibilityUpdateRequired;

    /**
     * Variable to hold the application context
     */
    private boolean mIsWidgetVisible;

    /**
     * variable to hold shortcut screen availability
     */
    private boolean mShortcutFragmentAvailable;

    /**
     * @brief Constructor of ClimateSeatServiceInterfaceManager Class.
     */
    private ClimateSeatServiceInterfaceManager() {
        mIsFromWidget = false;
        mIsWidgetVisible = false;
        mSeatServiceListener = new ClimateSeatServiceListener();
        mComfortServiceInitialState = ComfortServiceInitialState.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @brief Get Instance of ComfortShortcutModel
     * @param comfortShortcutModel : Instance of ComfortShortcutModel.
     */
    public void addShortcutComfortModelNotifyListener(ComfortShortcutModel comfortShortcutModel) {
        TraceLog.entryLog();
        mComfortShortcutModel = comfortShortcutModel;
        TraceLog.exitLog();
    }

    /**
     * @brief Method for retrieving the singleton instance
     *        of ClimateSeatServiceInterfaceManager class.
     * @return ClimateSeatServiceInterfaceManager Service interface manager instance.
     */
    public static ClimateSeatServiceInterfaceManager getInstance() {
        return CLIMATE_SEAT_SERVICE_INTERFACE_MANAGER;
    }

    /**
     * @breif Method to update the seat heated status with given zone.
     * @param mode Heated level.
     * @param seatZone Seat left or right seat.
     * @param pressStatus Button press status.
     */
    public void setHeatedSeatStatus(int mode, int seatZone, int pressStatus) {
        TraceLog.entryLog();
        try {
            if (mIComfortSeatServiceInterface != null) {
                if ((ScreenConfig.getInstance().isBevVehicle() &&  getHeatedSeatCurrentLevel()
                        == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE)
                        || Util.getInstance().isPnetArchitecture()) {
                    mIComfortSeatServiceInterface.setHeatedSeatStatus(seatZone, pressStatus);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()
                        && pressStatus == ComfortSeatInterfaceConstants.PressStatus.PRESSED) {
                    mIComfortSeatServiceInterface.setHeatedSeatStatus(seatZone, pressStatus);
                } else if (pressStatus == ComfortSeatInterfaceConstants.PressStatus.PRESSED) {
                    mIComfortSeatServiceInterface.setHeatedSeatStatus(seatZone, mode);
                }  else {
                    TraceLog.log(Log.INFO, Constants.TAG, "Heated seat status not pressed");
                }
                TraceLog.log(Log.INFO, Constants.TAG, "Update heated seat status"
                        + mode + pressStatus);
                mLogUtility.info(Constants.LOG_CLIMATE_ON_SET_HEATED_SEAT_STATUS);
            }
        } catch (RemoteException remoteException) {
            TraceLog.log(Constants.TAG, "Error on air status update: " + remoteException);
        }

        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the seat Vented status with given zone.
     * @param mode Vented level.
     * @param seatZone Seat left or right seat.
     * @param pressStatus Button press status.
     */
    public void setVentedSeatStatus(int mode, int seatZone, int pressStatus) {
        TraceLog.entryLog();
        try {
            if (mIComfortSeatServiceInterface != null) {
                if ((ScreenConfig.getInstance().isBevVehicle() &&  getVentedSeatCurrentLevel()
                        == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE)
                        || Util.getInstance().isPnetArchitecture()) {
                    mIComfortSeatServiceInterface.setVentedSeatStatus(seatZone, pressStatus);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()
                        && pressStatus == ComfortSeatInterfaceConstants.PressStatus.PRESSED) {
                    mIComfortSeatServiceInterface.setVentedSeatStatus(seatZone, pressStatus);
                } else if (pressStatus == ComfortSeatInterfaceConstants.PressStatus.PRESSED) {
                    mIComfortSeatServiceInterface.setVentedSeatStatus(seatZone, mode);
                }  else {
                    TraceLog.log(Log.INFO, Constants.TAG, "Vented seat status not pressed");
                }
                TraceLog.log(Log.INFO, Constants.TAG, "Update vented seat status"
                        + mode + pressStatus);
                mLogUtility.info(Constants.LOG_CLIMATE_SET_VENTED_SEAT_STATUS);
            }

        } catch (RemoteException remoteException) {
            TraceLog.log(Constants.TAG, "Error on air status update: " + remoteException);
        }

        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the Heated Steering status with given zone.
     * @param mode heated level.
     * @param pressStatus Button press status.
     */
    public void setHeatedStaringStatus(int mode, int pressStatus) {
        TraceLog.entryLog();
        try {
            if (mIComfortSeatServiceInterface != null) {
                if ((ScreenConfig.getInstance().isBevVehicle() &&  getHeatedSteeringCurrentLevel()
                        == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE)
                        || Util.getInstance().isPnetArchitecture()) {
                    mIComfortSeatServiceInterface.setHeatedSteeringStatus(pressStatus);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()
                        && pressStatus == ComfortSeatInterfaceConstants.PressStatus.PRESSED) {
                    mIComfortSeatServiceInterface.setHeatedSteeringStatus(pressStatus);
                } else if (pressStatus == ComfortSeatInterfaceConstants.PressStatus.PRESSED) {
                    mIComfortSeatServiceInterface.setHeatedSteeringStatus(mode);
                }  else {
                    TraceLog.log(Log.INFO, Constants.TAG, "Heated Steering seat status not pressed");
                }
                TraceLog.log(Log.INFO, Constants.TAG, "Update heated Steering status"
                        + mode + pressStatus);
            }
        } catch (RemoteException remoteException) {
            TraceLog.log(Constants.TAG, "Error on air status update: " + remoteException);
            mLogUtility.info(Constants.LOG_CLIMATE_SET_HEATED_SEERING_STATUS);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the list of property details.
     * @param featureList Feature list details.
     */
    public void updateCurrentStatus(List<ClimateProperty> featureList) {
        try {
            mComfortServiceInitialState.updateCurrentState(featureList);
            TraceLog.log(Log.INFO, Constants.TAG, "Collecting all the"
                    + " details of the Comfort property");
            mLogUtility.info(Constants.LOG_CLIMATE_ON_UPDATE_CURRENT_STATUS);
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Unable to set Climate all status.", e);
        }
    }

    /**
     * @brief Method to bind with climate service.
     * @param context Current context.
     */
    public void bindService(Context context, boolean isFromWidget) {
        TraceLog.entryLog();
        mIsFromWidget = isFromWidget;
        mContext = context.getApplicationContext();
        if (mContext != null) {
            mLogUtility.info(Constants.LOG_SHORTCUT_COMFORT_NOTIFY_EVENT,
                    " Climate ServiceInterface Context " + mContext);
        }
        if (mIComfortSeatServiceInterface  ==  null) {
            bindSeatService(mContext, isFromWidget);
        } else if (mComfortShortcutModel != null) {
            TraceLog.log(Log.WARN, Constants.TAG,
                    "ClimateSeatInterfaceManager onComfortServiceConnected called in bindService");
            mComfortShortcutModel.onComfortServiceConnected();
            updateDriverSide();
            updateVehicleModel();
            getCanArchitecture();
        } else {
            /*
             * Collecting the initial details.*/
            TraceLog.log(Log.WARN, Constants.TAG,
                    "ClimateSeatInterfaceManager updateAvailabilityState called in bindService");
            try {
                mComfortServiceInitialState.updateAvailabilityState();
            } catch (RemoteException e) {
                TraceLog.log(Constants.TAG, "Update intial state failed.");
            }
            updateDriverSide();
            updateVehicleModel();
            getCanArchitecture();
            ClimatePropertyPool.getInstance()
                    .getSeatObservable(Constants.CLIMATE_SEAT_SERVICE_INITIALIZED)
                    .setData(Constants.SERVICE_CONNECTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind with climate service.
     * @param context Current context.*/
    public void unBindService(Context context) {
        TraceLog.log(Log.INFO, Constants.TAG, "Climate Seat Service unbind Service called mIsServiceBinded "
                + mIsServiceBinded + " mIComfortSeatServiceInterface " + mIComfortSeatServiceInterface);
        if (mIsServiceBinded && mIComfortSeatServiceInterface != null) {
            try {
                mIComfortSeatServiceInterface = null;
                mIsServiceBinded = false;
                context.getApplicationContext().unbindService(this);
            } catch (IllegalArgumentException exception) {
                TraceLog.log(Log.INFO, TAG, "Service not registered ");
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_SERVICE_NOT_REGISTERED,
                        "SeatServiceManager");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind with seat service.
     * @param context : Class context.
     * @param isFromWidget : Flag to check call from widget or not.
     */
    public void bindSeatService(Context context, boolean isFromWidget) {
        mIsFromWidget = isFromWidget;
        TraceLog.log(Log.WARN, Constants.TAG, "bindSeatService interface: " + mIComfortSeatServiceInterface);
        Intent hvacServiceIntent = new Intent();
        hvacServiceIntent.setPackage(Constants.SeatServiceInfo.PACKAGE_NAME);
        hvacServiceIntent.setClassName(Constants.SeatServiceInfo.PACKAGE_NAME,
                Constants.SeatServiceInfo.CLASS_NAME);
        hvacServiceIntent.putExtra(Constants.BINDER_TYPE, Constants.BINDER_TYPE_VALUE);
        if (context.bindService(hvacServiceIntent, this, Context.BIND_AUTO_CREATE)) {
            mIsServiceBinded = true;
            TraceLog.log(Log.WARN, Constants.TAG, "Climate seat Service Binding Successful");
            mLogUtility.info(Constants.LOG_CLIMATE_CLIMATE_BINDING_SUCCESS);
        }
    }

    /**
     * @breif Method will get called on service connection.
     * @param name Connected component name.
     * @param service Binder service instance.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        TraceLog.entryLog();
        try {
            setBinder(service);
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(TAG, remoteException);
        }

        TraceLog.exitLog();
    }

    /**
     * @breif Method will get called on service disconnection.
     * @param name Connected component name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        TraceLog.entryLog();
        mIComfortSeatServiceInterface = null;
        if (mContext != null) {
            bindService(mContext, mIsFromWidget);
        }
        TraceLog.log(Constants.TAG, "Climate seat service connection failed.");
        mLogUtility.info(Constants.LOG_CLIMATE_CLIMATE_SET_SERVICE_CONNECTION_FAILED);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Climate screen visibility.*/
    public void setComfortWidgetVisibility(boolean isAppForGround) {
        TraceLog.entryLog();
        mIsWidgetVisible = isAppForGround;
        TraceLog.log(Log.INFO, TAG, "Hvac Service bindService ComfortWidget " + mIsWidgetVisible);
        mLogUtility.info(Constants.LOG_CLIMATE_SERVICE_INTERFACE_MANAGER,
                "Hvac Service bindService ComfortWidget " + mIsWidgetVisible + "isAppForground " + isAppForGround);

        if (mIComfortSeatServiceInterface != null) {
            TraceLog.log(Log.INFO, TAG, "mHvacServiceInterface is not null ComfortWidget "
                    + mIsWidgetVisible);
            mLogUtility.info(Constants.LOG_CLIMATE_SERVICE_INTERFACE_MANAGER,
                    "mHvacServiceInterface is not null ComfortWidget "
                            + mIsWidgetVisible);
            try {
                mIComfortSeatServiceInterface.setWidgetVisibility(mIsWidgetVisible);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(TAG, e);
            }
        } else {
            mIsWidgetVisibilityUpdateRequired = true;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the binder of the HVAC service and extract the listener of the service
     *        and then subscribe listener.
     * @param service Service binder reference.
     * @throws RemoteException Exception.
     */
    private void setBinder(IBinder service) throws RemoteException {
        mIComfortSeatServiceInterface = IComfortSeatServiceInterface.Stub.asInterface(service);
        mIComfortSeatServiceInterface.subscribe(mSeatServiceListener);
        mComfortServiceInitialState.setComfortServiceInterface(mIComfortSeatServiceInterface);

        if (mIsFromWidget) {
            mIsWidgetVisibilityUpdateRequired = false;
            mIComfortSeatServiceInterface.setWidgetVisibility(mIsWidgetVisible);
        } else {
            mIsWidgetVisibilityUpdateRequired = false;
            mIsWidgetVisible = false;
            mIComfortSeatServiceInterface.setWidgetVisibility(mIsWidgetVisible);
        }
        /*
         * Collecting the initial details.*/
        mComfortServiceInitialState.updateAvailabilityState();
        updateDriverSide();
        updateVehicleModel();
        getCanArchitecture();
        ClimatePropertyPool.getInstance()
                .getSeatObservable(Constants.CLIMATE_SEAT_SERVICE_INITIALIZED)
                .setData(Constants.SERVICE_CONNECTED);

        if (mComfortShortcutModel != null) {
            mComfortShortcutModel.onComfortServiceConnected();
        }
        TraceLog.log(Log.INFO, Constants.TAG,
                "ClimateSeatServiceInterfaceManager setBinder setShortcutScreenVisible " + mShortcutFragmentAvailable);

        mIComfortSeatServiceInterface.setShortcutScreenVisible(mShortcutFragmentAvailable);
    }

    /**
     * @breif Method to get the driver position.
     */
    private void updateDriverSide() {
        TraceLog.entryLog();
        try {
            if (mIComfortSeatServiceInterface != null) {
                int driverSeatZone = mIComfortSeatServiceInterface.getDriverSide();
                int tempZone = mIComfortSeatServiceInterface.getTempDriverSide();
                TraceLog.log(Log.WARN, TAG, "Current driver zone " + driverSeatZone + "temp zone " + tempZone);

                ClimatePropertyPool.getInstance()
                        .getSeatObservable(Constants.CLIMATE_DRIVER_SEAT_ZONE).setData(driverSeatZone);
                ClimatePropertyPool.getInstance()
                        .getSeatObservable(Constants.CLIMATE_DRIVER_TEMP_ZONE).setData(tempZone);
            }

        } catch (RemoteException remoteException) {
            TraceLog.log(TAG, "Error on status get: " + remoteException);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to update vehicle model.
     */
    private void updateVehicleModel() {
        int status = ComfortSeatInterfaceConstants.DEFAULT_SETTING_VALUE;
        try {
            if (mIComfortSeatServiceInterface != null) {
                status = mIComfortSeatServiceInterface.getVehicleModel();
                ScreenConfig.getInstance().setVehicleModel(status);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        TraceLog.log(Log.INFO, Constants.TAG, "Current Vehicle Model in interface manager: " + status);
        mLogUtility.info(Constants.LOG_SHORTCUT_COMFORT_VEHICLE_MODEL_CSSIM, status);
        mLogUtility.info(Constants.GET_LOG_SHORTCUT_COMFORT_VEHICLE_MODEL_CSSIM,
                ScreenConfig.getInstance().getCurrentVehicleModelId());
    }

    /**
     * @brief Method to get Service Binding Status.
     */
    public boolean isServiceBinded() {
        return mIsServiceBinded;
    }

    /**
     * @breif Method to get CAN Architecture
     */
    public int getCanArchitecture() {
        int status = HvacServiceInterfaceConstants.DEFAULT_SETTING_VALUE;
        try {
            if (mIComfortSeatServiceInterface != null) {
                status = mIComfortSeatServiceInterface.getCanArchitecture();
                ScreenConfig.getInstance().setCanArchitectureId(status);
            } else {
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_GET_CAN_ARCHITECTURE_STATUS,
                        "mIComfortSeatServiceInterface is null CAN Arch "
                        + ScreenConfig.getInstance().getCanArchitectureId());
            }

        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return status;
    }

    /**
     * @breif Method to update the current heated seat with given zone.
     */
    public void updateCurrentHeatedSeatStatus(int zone) {
        if (zone == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT
                || zone == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT) {
            ClimateProperty climateProperty = ClimatePropertyPool.getInstance()
                    .getSeatObservable(zone);
            if (climateProperty != null && climateProperty.getAvailability()) {
                TraceLog.log(Constants.TAG,
                        "updateCurrentHeatedSeatStatus " + climateProperty.getAvailability());
                mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_CURRENT_HEATED_SEAT);
                climateProperty.setData(currentHeatedSeatStatus(zone));
            }
        } else {
            TraceLog.log(Log.DEBUG, Constants.TAG, "Heated zone not supported");
        }
    }

    /**
     * @breif Method to update the current heated seat with given zone.
     */
    public void updateCurrentVentedSeatStatus(int zone) {
        if (zone == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT
                || zone == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT) {
            ClimateProperty climateProperty = ClimatePropertyPool.getInstance()
                    .getSeatObservable(zone);
            if (climateProperty != null && climateProperty.getAvailability()) {
                TraceLog.log(Constants.TAG,
                        "updateCurrentHeatedSeatStatus " + climateProperty.getAvailability());
                mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_CURRENT_VENTED_SEAT);
                climateProperty.setData(currentVentedSeatStatus(zone));
            }
        } else {
            TraceLog.log(Log.DEBUG, Constants.TAG, "Heated zone not supported");
        }
    }


    /**
     * @breif Method to update the current heated seat with given zone.
     */
    public void updateCurrentHeatedSteeringStatus() {
        ClimateProperty climateProperty = ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL);
        if (climateProperty != null && climateProperty.getAvailability()) {
            TraceLog.log(Constants.TAG,
                    "updateCurrentHeatedSteeringStatus " + climateProperty.getAvailability());
            mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_CURRENT_HEATED_STEERING);
            climateProperty.setData(currentHeatedSteeringStatus());
        }
    }

    /**
     * @breif Method to update the current heated seat with given zone.
     */
    private int currentHeatedSeatStatus(int zone) {
        int status = Constants.DEFAULT_INDEX_VALUE;
        try {
            if (mIComfortSeatServiceInterface != null) {
                status = mIComfortSeatServiceInterface.getHeatedSeatStatus(zone);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(TAG, e);
        }
        return status;
    }

    /**
     * @breif Method to update the current vented seat with given zone.
     */
    private int currentVentedSeatStatus(int zone) {
        int status = Constants.DEFAULT_INDEX_VALUE;
        try {
            if (mIComfortSeatServiceInterface != null) {
                status = mIComfortSeatServiceInterface.getVentedSeatStatus(zone);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(TAG, e);
        }
        return status;
    }

    /**
     * @breif Method to update the current Steering.
     */
    private int currentHeatedSteeringStatus() {
        int status = Constants.DEFAULT_INDEX_VALUE;
        try {
            if (mIComfortSeatServiceInterface != null) {
                status = mIComfortSeatServiceInterface.getHeatedSteeringStatus();
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(TAG, e);
        }
        return status;
    }

    /**
     * @breif Method to update the current Steering.
     */
    private int getHeatedSeatCurrentLevel()  {
        int status = Constants.DEFAULT_INDEX_VALUE;
        try {
            if (mIComfortSeatServiceInterface != null) {
                status = mIComfortSeatServiceInterface
                        .getHeatedSeatLevels(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return status;
    }

    /**
     * @breif Method to update the current Steering.
     */
    private int getVentedSeatCurrentLevel()  {
        int status = Constants.DEFAULT_INDEX_VALUE;
        try {
            if (mIComfortSeatServiceInterface != null) {
                status = mIComfortSeatServiceInterface
                        .getVentedSeatLevels(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return status;
    }

    /**
     * @breif Method to update the current Steering.
     */
    private int getHeatedSteeringCurrentLevel()  {
        int status = Constants.DEFAULT_INDEX_VALUE;
        try {
            if (mIComfortSeatServiceInterface != null) {
                status = mIComfortSeatServiceInterface.getHeatedSteeringWheelLevels();
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return status;
    }

    /**
     * @brief Method to save the comfort short cut data.
     * @param comfortId : Control Id item
     * @param widgetId : Widget Id of Added shortCut
     */
    public void saveComfortShortCut(int comfortId, int widgetId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, Constants.TAG, "Comfort Id is  : " + comfortId
                + " widget Id : " + widgetId);
        if (mIComfortSeatServiceInterface != null) {
            try {
                mIComfortSeatServiceInterface.saveComfortShortCut(comfortId, widgetId);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(" Exception in saving shortcut data", exception);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the comfort short cut list data.
     */
    public List<ComfortShortcutOption> getComfortShortcutList() {
        TraceLog.entryLog();
        List<ComfortShortcutOption> comfortShortcutOptions = null;
        if (mIComfortSeatServiceInterface != null) {
            try {
                comfortShortcutOptions = mIComfortSeatServiceInterface.getComfortShortcutList();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(" Exception in fetching shortcut data", exception);
            }
        }
        TraceLog.exitLog();
        return comfortShortcutOptions;
    }

    /**
     * @brief Method to get driver distraction status
     */
    public boolean getDriverDistractionStatus() {
        boolean distractionStatus = false;
        if (mIComfortSeatServiceInterface != null) {
            try {
                distractionStatus = mIComfortSeatServiceInterface.getDriverDistractionStatus();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(" Exception in fetching shortcut data", exception);
            }
        }
        return distractionStatus;
    }

    /**
     * Method to set current screen
     * @param screenVisible : Screen visible.
     */
    public void setShortcutScreenVisible(boolean screenVisible) {
        TraceLog.log(Log.INFO, Constants.TAG, "ClimateSeatServiceInterfaceManager setShortcutScreenVisible entry "
                + screenVisible + " " + mIComfortSeatServiceInterface);
        mShortcutFragmentAvailable = screenVisible;
        if (mIComfortSeatServiceInterface != null) {
            try {
                mIComfortSeatServiceInterface.setShortcutScreenVisible(screenVisible);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(" Exception in fetching shortcut data", exception);
            }
        }
    }
}
