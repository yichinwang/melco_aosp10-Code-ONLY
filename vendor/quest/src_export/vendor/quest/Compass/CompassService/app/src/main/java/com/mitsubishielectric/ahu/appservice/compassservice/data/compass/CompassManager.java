
/**
 * @file      CompassManager.java
 * @brief     CompassManager contains functionality to communicate between Compass service and
 *            other applications.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sarita
 */


package com.mitsubishielectric.ahu.appservice.compassservice.data.compass;

import static com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceConstants.TIMER_DELAY_RESET_DIRECTION;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.compassservice.R;
import com.mitsubishielectric.ahu.appservice.compassservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceConstants;
import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceLogIds;
import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.DirectionBitMaps;
import com.mitsubishielectric.ahu.appservice.compassservice.data.cpucom.CompassCpuManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.power.IVehiclePwrBinderReceiver;
import com.mitsubishielectric.ahu.appservice.compassservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.compassserviceinterface.CompassDetailsItem;
import com.mitsubishielectric.ahu.lib.compassserviceinterface.ICompassServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;


/**
 * @brief CompassManager contains functionality to communicate between Compass service and other
 *        applications.
 */
public class CompassManager implements ICompassManager, IVehiclePwrBinderReceiver {

    /**
     * Instance of Compass Service Manager
     */
    private static final CompassManager COMPASS_SERVICE_MANAGER = new CompassManager();

    /**
     * Instance of IgnStatus
     */
    private boolean mIsIgnStatus = false;

    /**
     * Default value of compass direction
     */
    private String mCurrentDirection = CompassServiceConstants.DEFAULT_DIR_VAL;

    /**
     * Default value of compass direction
     */
    private String mIpcDirection = CompassServiceConstants.DEFAULT_DIR_VAL;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to hold the proxi value of Cluster Display Type
     */
    private VCString mVehicleModel = new VCString();

    /**
     * Default value of Previous time
     */
    private String mPreviousDate = CompassServiceConstants.DEFAULT_DIR_VAL;

    /**
     * Default value of Latest Day
     */
    private String mLatestDay = CompassServiceConstants.DEFAULT_DIR_VAL;

    /**
     * Default value of Latest Date
     */
    private String mLatestDate = CompassServiceConstants.DEFAULT_DIR_VAL;

    /**
     * Variable to hold Current Locale
     */
    private Locale mCurrentLocale;

    /**
     * Variable to hold initial degree;
     */
    private int mInitialDegree = 0;

    /**
     * Variable to hold current degree;
     */
    private int mCurrentDegree;

    /**
     * Variable to hold the degree value received from LocationManager;
     */
    private double mDegree = 0.0;

    /**
     * Variable to hold the direction value;
     */
    private String mDirection = CompassServiceConstants.SNA_D;

    /**
     * Variable to hold current latitude;
     */
    private double mCurrentLatitude;

    /**
     * Variable to hold current longitude;
     */
    private double mCurrentLongitude;

    /**
     * Variable to hold initial latitude;
     */
    private double mInitialLatitude;

    /**
     * Variable to hold initial latitude;
     */
    private double mInitialLongitude;

    /**
     * Default Simple Date format
     */
    private DateFormat mSimpleDateFormat = new SimpleDateFormat("dd-MMM-yyyy");

    /**
     * Default format for date
     */
    private DateFormat mDateFormat = new SimpleDateFormat(CompassServiceConstants.DAY_NAME_FORMAT);

    /**
     * Default format for year
     */
    private DateFormat mYearFormat = new SimpleDateFormat(CompassServiceConstants.YEAR_NAME_FORMAT);


    private boolean mRetryTimerExecuted = false;

    private Handler mRetryTimer = new Handler(Looper.myLooper());

    /**
     *
     */
    private String mPackageName;



    /**
     * @brief Handler is used to handle the direction and date value.
     * @param callback The callback interface in which to handle messages.
     */
    private Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {

            entryLog();
            Bundle bundle = msg.getData();

            if (bundle.getInt(CompassServiceConstants.DATE_ID) == CompassServiceConstants.DATE) {
                getDate();
            }
            if (bundle.getInt(CompassServiceConstants.DIRECTION_ID) == CompassServiceConstants
                    .DIRECTION) {
                getLocation();
            }

            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private final VehiclePwrManager mVehiclePwrManager = VehiclePwrManager.getInstance();

    /**
     * Instance of IpcManager
     */
    private IpcManager mIpcManager = null;

    /**
     * mCallbacks is an Instance of RemoteCallbackList is used with communicate with the client
     */
    private final RemoteCallbackList<ICompassServiceListener> mCallbacks = new
            RemoteCallbackList<>();

    /**
     * Instance of Location Tracker
     */
    private LocationTracker mLocaionTracker;

    /**
     * Instance of context
     */
    private Context mContext;

    /**
     * Instance of DirectionsBitMaps
     */
    private DirectionBitMaps mDirectionBitMaps;

    /**
     * Instance of statusBarSupport
     */
    private StatusBarSupport mStatusBarSupport;

    /**
     * Instance of statusBarSupport
     */
    private MenuBarSupport mMenuBarSupport;

    /**
     * variable which holds the status of countdowntimer
     */
    private boolean mIsRunning = false;

    /**
     * variable which holds the status of countdowntimer
     */
    private boolean mIsBroadcasting = false;

    /**
     * Instance of CountDownTimer
     */
    private CountDownTimer mCountDownTimer = null;

    /**
     * Instance of FeatureSetServiceManager
     */
    private final FeatureSetServiceManager mFeatureSetServiceManager = FeatureSetServiceManager.getInstance();

    private boolean mIsAppSelected = false;

    private Runnable mRetryTimerRunnable = new Runnable() {
        @Override
        public void run() {
            mRetryTimerExecuted = true;
            bindIpcService();
        }
    };

    /**
     * Member variable to store instance of ServiceConnection Listener.
     */
    ServiceConnection mServiceConnection = new ServiceConnection() {

        /**
         * @brief Method invokes when service is connected.
         * @param componentName : Component name.
         * @param iBinder : Service object.
         */
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            entryLog();
            mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_BINDIPCSRV_SUCCESS,
                    "onServiceConnected entry ");
            IpcManager.setBinder(iBinder);
            mIpcManager = IpcManager.getInstance();
            if (mIpcManager != null) {
                getLocation();
                mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_BINDIPCSRV_SUCCESS,
                        "onServiceConnected called get location  " + mIpcManager);
            } else {
                mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_BINDIPCSRV_SUCCESS,
                        "onServiceConnected mIpcManager is null  ");
            }
            mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_BINDIPCSRV_SUCCESS,
                    "onServiceConnected exit " + mIpcManager);
            exitLog();

        }

        /**
         * @brief Method invokes when service is disconnected.
         * @param componentName : Component Name.
         */
        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_BINDIPCSRV_SUCCESS,
                    "onServiceDisconnected entry " + mIpcManager);
            entryLog();
            mIpcManager = null;
            mContext.unbindService(this);
            exitLog();
            mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_BINDIPCSRV_SUCCESS,
                    "onServiceDisconnected exit " + mIpcManager);
        }
    };

    /**
     * Member variable to hold the instance of Power Service
     */
    private IVehiclePowerServiceListener mVehiclePowerServiceListener = new
            IVehiclePowerServiceListener.Stub() {
        /**
         * Receive APP_START_COLDBOOT notification
         */
        @Override
        public void onAppStart() {
            entryLog();
            mVehiclePwrManager.notifyStartComplete();
            mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_GET_VEHICLE_MODEL_NAME,
                    getVehicleModelName() + "vehicle model");
            if (mContext != null) {
                mCurrentDirection = CompassServiceConstants.DEFAULT_DIR_VAL;
                mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_COMPASS_MANAGER_ON_APP_START_STATUS_BAR_API_CALL,
                        "Calling status bar API to set default direction");

                setStatusBarIcon(mContext, mDirectionBitMaps.getExtendedBitMap(CompassServiceConstants.DEFAULT_DIR_VAL),
                        mDirectionBitMaps.getBitMap(CompassServiceConstants.DEFAULT_DIR_VAL), true);
                setMenuBarIcon(mContext, CompassServiceConstants.DEFAULT_DIR_VAL);

                getLocation();
            } else {
                mLogUtility.warn(CompassServiceLogIds.COMPASS_SRV_MANAGER_ONAPPSTART_CONTEXT_NULL,
                        "mContext is null");
            }
            exitLog();
        }

        /**
         * Receive APP_RESTART notification
         */
        @Override
        public void onAppRestart() {
            entryLog();
            TraceLog.log("Inside onApp Restart");
            try {
                VehiclePowerServiceManager.getInstance().restartCompleteApp(CompassServiceConstants.CLASS_NAME);
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("App restart exception", remoteException);
            }
            exitLog();
            }

        /**
         * Receive APP_STOP notification
         */
        @Override
        public void onAppStop() {
            entryLog();
            mVehiclePwrManager.stopProcessingComplete();
            exitLog();
        }

        /**
         * Receive APP_RESUME notification
         */
        @Override
        public void onAppResume() {
            entryLog();
            CompassCpuManager.getInstance().onCpuComServiceBinderReceived();
            TraceLog.log("Inside onApp Resume");
            try {
                VehiclePowerServiceManager.getInstance().resumeCompleteApp(CompassServiceConstants.CLASS_NAME);
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("App resume exception", remoteException);
            }
            exitLog();
        }

    };

    /**
     * @brief Default constructor
     */
    private CompassManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.COMPASS_SRV_FUNCTION_ID);
    }

    /**
     * @brief Get instance of CompassManager
     * @return Instance of CompassManager
     */
    public static CompassManager getInstance() {
        return COMPASS_SERVICE_MANAGER;
    }

    /**
     * @brief Method to subscribe the callbacks related to Compass.
     * @param compassServiceListener Instance of compass service listener.
     */
    @Override
    public void subscribe(ICompassServiceListener compassServiceListener) {

        entryLog();
        if (compassServiceListener != null) {

            mCallbacks.register(compassServiceListener);

            Message message = mHandler.obtainMessage();
            Bundle bundle = new Bundle();
            bundle.putInt(CompassServiceConstants.DATE_ID, CompassServiceConstants.DATE);
            bundle.putInt(CompassServiceConstants.DIRECTION_ID, CompassServiceConstants.DIRECTION);
            message.setData(bundle);
            mHandler.sendMessage(message);

        } else {
            mLogUtility.debug(CompassServiceLogIds.COMPASS_SRV_MANAGER_SUBSCRIBE_NULL_DATA,
                    CompassServiceConstants.INVALID_LISTENER);
        }
        exitLog();

    }

    /**
     * @brief Method to unsubscribe the callbacks related to Compass.
     * @param compassServiceListener Instance of compass service listener.
     */
    @Override
    public void unsubscribe(ICompassServiceListener compassServiceListener) {

        entryLog();
        if (compassServiceListener != null) {

            mCallbacks.unregister(compassServiceListener);
            mPreviousDate = CompassServiceConstants.DEFAULT_DIR_VAL;
            mLogUtility.info(CompassServiceLogIds
                            .COMPASS_SRV_COMPASS_MANAGER_UNSUBSCRIBE_SET_PREVIOUS_DATE_TO_NULL,
                    mPreviousDate);
        } else {
            mLogUtility.debug(CompassServiceLogIds.COMPASS_SRV_MANAGER_UNSUBSCRIBE_NULL_DATA,
                    CompassServiceConstants.INVALID_LISTENER);
        }
        exitLog();
    }

    /**
     * @brief get direction details
     * @return CompassDetailsItem : compass details
     */
    @Override
    public CompassDetailsItem getCompassDetails() {
        return new CompassDetailsItem(mCurrentDirection, mCurrentDegree, mCurrentLatitude,
                mCurrentLongitude, mLatestDay, mLatestDate);
    }

    /**
     * @brief Notify the current status
     * @param direction Direction with respect to vehicle movement
     * @param degree    Current degree
     * @param latitude  Latitude with respect to vehicle movement
     * @param longitude Longitude with respect to vehicle movement
     * @param lofcStatus LOFC status
     */
    @Override
    public void notifyStatus(String direction, int degree, double latitude, double longitude, boolean lofcStatus) {
        entryLog();
        int broadcastCount = mCallbacks.beginBroadcast();
        for (int index = 0; index < broadcastCount; index++) {
            try {
                mCallbacks.getBroadcastItem(index).notifyStatus(direction, degree, latitude,
                        longitude, lofcStatus);

            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("RemoteException", remoteException);
                mLogUtility.error(CompassServiceLogIds.COMPASS_SRV_MANAGER_NOTIFYSTATUS_EXCEPTION,
                        CompassServiceConstants.REMOTE_EXCEPTION);
            }
            mCallbacks.finishBroadcast();

        }
        exitLog();
    }

    /**
     * Method to Bind with Ipc Service through intent.
     */
    public void bindIpcService() {

        entryLog();

        mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_BINDIPCSRV_SUCCESS,
                " bindIpcService entry ");
        if (mIpcManager == null) {
            Intent compassServiceIntent = new Intent();
            compassServiceIntent.setClassName(IpcManagerConstants.ServiceInfo.PACKAGE_NAME,
                    IpcManagerConstants.ServiceInfo.CLASS_NAME);
            if (mContext.bindService(compassServiceIntent, mServiceConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_BINDIPCSRV_SUCCESS,
                        "Service binding successful");
            } else {
                mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_BINDIPCSRV_FAIL,
                        "Service binding failed");
            }
            mRetryTimer.postDelayed(mRetryTimerRunnable, CompassServiceConstants.TIMER_DELAY);

        } else {
            mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_BINDIPCSRV_SUCCESS,
                    " bindIpcService mIpcManager is not null  " + mIpcManager);
            mRetryTimer.removeCallbacks(mRetryTimerRunnable);
        }
        exitLog();

    }

    /**
     * Method to Bind with Ipc Service timer.
     */
    public void bindIpcServiceTimer() {
        if (!mRetryTimerExecuted) {
            mRetryTimer.postDelayed(mRetryTimerRunnable, CompassServiceConstants.TIMER_DELAY);
        }
    }

    /**
     * Method to unbind with Ipc Service.
     */
    public void unBindIpcService() {
        mContext.unbindService(mServiceConnection);
    }

    /**
     * @brief This method is used to Notify the current date
     * @param date current date
     */
    @Override
    public void notifyDate(String day, String date) {

        entryLog();
        if (!mIsBroadcasting) {
            int broadcastCount = mCallbacks.beginBroadcast();
            mIsBroadcasting = true;
            mLogUtility.info(CompassServiceLogIds
                    .COMPASS_SRV_COMPASS_MANAGER_BROADCAST_COUNT_INFORMAITON, String.valueOf(broadcastCount));
            for (int index = 0; index < broadcastCount; index++) {
                try {
                    mCallbacks.getBroadcastItem(index).notifyDate(day, date);
                } catch (RemoteException remoteException) {
                    TraceLog.exceptionLog("RemoteException", remoteException);
                    mLogUtility.error(CompassServiceLogIds.COMPASS_SRV_MANAGER_NOTIFYDATE_EXCEPTION,
                            CompassServiceConstants.REMOTE_EXCEPTION);
                }
                mCallbacks.finishBroadcast();
                mIsBroadcasting = false;
            }
        }
        exitLog();
    }

    /**
     * @brief Method to get the current date.
     */
    public void getDate() {

        entryLog();
        Calendar calendar = Calendar.getInstance();
        Date date = calendar.getTime();
        String currentDate = mSimpleDateFormat.format(date);

        if (!mPreviousDate.equals(currentDate)) {
            mLogUtility.info(CompassServiceLogIds
                            .COMPASS_SRV_COMPASS_MANAGER_GET_DATE_CALCULATE_NEW_DATE,
                    mPreviousDate + "," + currentDate + ", " + date);
            TraceLog.log("New Date calculation PreviousDate is: " + mPreviousDate + ", " + date);
            calculateDateNotify(date);
            mPreviousDate = currentDate;
        }

        exitLog();
    }

    /**
     * @brief Method to notify calculated date.
     * @param date current system date.
     */
    private void calculateDateNotify(Date date) {
        entryLog();

        TraceLog.log("System date" + date);
        mLogUtility.info(CompassServiceLogIds
                        .COMPASS_SRV_COMPASS_MANAGER_CALCULATE_DATE_NOTIFY_TIME_IN_MILLISECONDS, date + ":" + date);

        String weekdayName = new SimpleDateFormat(CompassServiceConstants.WEEKDAY_NAME_FORMAT,
                mCurrentLocale).format(date);
        String currentMonth = new SimpleDateFormat(CompassServiceConstants.MONTH_NAME_FORMAT,
                mCurrentLocale).format(date);
        String currentDate = mDateFormat.format(date);
        String currentYear = mYearFormat.format(date);

        mLatestDay = weekdayName + ", " + currentDate;
        mLatestDate = currentMonth + " " + currentYear;
        mLogUtility.info(CompassServiceLogIds
                        .COMPASS_SRV_COMPASS_MANAGER_CALCULATE_DATE_NOTIFY_DATE_INFORMAITON,
                mLatestDay + " " + mLatestDate);
        TraceLog.log("getDate" + mLatestDay + " " + mLatestDate);
        notifyDate(mLatestDay, mLatestDate);
        exitLog();
    }

    /**
     * @brief Method to get the service context.
     * @param context Service context.
     */
    @Override
    public void setContext(Context context) {
        entryLog();
        this.mContext = context;
        StatusBarSupport.init(mContext);
        createMenuBarInstance();
        mLocaionTracker = new LocationTracker(mContext);
        mCurrentLocale = mContext.getResources().getConfiguration().getLocales().get(0);
        mLocaionTracker.getLocation();
        mLocaionTracker.getTracker();
        mLocaionTracker.registerGnssStatus();
        mDirectionBitMaps = DirectionBitMaps.getInstance(mContext);
        exitLog();
    }

    private void createMenuBarInstance() {
        MenuBarSupport.init(mContext);
        MenuBarSupport.getInstance(new MenuBarSupport.OnInitializedListener() {
            @Override
            public void onReady(MenuBarSupport menuBarSupport) {
                TraceLog.entryLog();
                mMenuBarSupport = menuBarSupport;
                mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_MENU_BAR_SUPPORT_STATUS,
                        "MenuBarSupport : " + mMenuBarSupport);
                TraceLog.exitLog();
            }
        });
    }

    /**
     * @brief Interface to notify VehicleCfgServiceManager Binder is received.
     */
    @Override
    public void onVehicleConfigServiceBinderReceived() {
        entryLog();
        mLogUtility.debug(CompassServiceLogIds.COMPASS_VEHICLE_CONFIG_SERVICE_BINDER_RECEIVED);
        exitLog();
    }

    /**
     * @brief Get the location detail from LocationTracker class.
     */
    public void getLocation() {
        entryLog();
        if (mLocaionTracker != null && mLocaionTracker.getLocationEnable()) {
            if (mFeatureSetServiceManager.getLofcStatus()
                    && (mCurrentLatitude != mLocaionTracker.getLatitude()
                    || mCurrentLongitude != mLocaionTracker.getLongitude())) {
                mLogUtility.info(
                        CompassServiceLogIds.COMPASS_SRV_COMPASS_MANAGER_NOTIFY_DIR_DEATAIL_LONG_LAT,
                        String.valueOf(mCurrentLongitude) + "," + mCurrentLatitude
                                + "," + mIpcManager);
            }
            mCurrentLatitude = mLocaionTracker.getLatitude();
            mCurrentLongitude = mLocaionTracker.getLongitude();
        }


        if (mLocaionTracker != null) {
            mDegree = mLocaionTracker.getExtra();
        }
        notifyDirectionBasedOnVehicle(mDegree);
        exitLog();
    }

    /**
     * @brief Method to notify dirction based on vehicleModel
     * @param degree : double value of drgree
     */
    private void notifyDirectionBasedOnVehicle(double degree) {
        entryLog();
        String direction;
        String ipcDirection;
        String vehicleModel = getVehicleModelName();
        if (vehicleModel != null) {
            if (vehicleModel.equals(CompassServiceConstants.VehicleModel.CHEROKEE)
                    || isGen3Vehicle(vehicleModel) || isGen5Vehicle(vehicleModel)) {
                direction = getDirection(degree);
                if (direction.equals(CompassServiceConstants.SNA_D)) {
                    ipcDirection = IpcManagerConstants.GcherokeeDirection.SNA;
                } else {
                    ipcDirection = direction;
                }
                notifyDirectionToIpc(ipcDirection);
                mCurrentDegree = (int) degree;
                notifyStatus(mCurrentDirection, mCurrentDegree, mCurrentLatitude, mCurrentLongitude,
                        mFeatureSetServiceManager.getLofcStatus());
                mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_NOTIFYDIRECTIONALDETAIL_DIRECTION,
                        "direction : " + mCurrentDirection + ", degree: " + mCurrentDegree);
            } else {
                mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_NOTIFYDIRECTIONALDETAIL_DIRECTION,
                        "notifyDirectionBasedOnVehicle else ");
                String degreeBaseDirection = getDirection(degree);
                direction = getDirectionAsPerLocale(degreeBaseDirection);
                mDirection = degreeBaseDirection;
                ipcDirection = degreeBaseDirection;
                notifyDirectionDetails(degree, direction);
                if (ipcDirection.equals(CompassServiceConstants.SNA_D)) {
                    if (vehicleModel.equals(CompassServiceConstants.VehicleModel.BEV)
                            || vehicleModel.equals(CompassServiceConstants.VehicleModel.MX)
                            || vehicleModel.equals(CompassServiceConstants.VehicleModel.TIPO)) {
                        notifyDirectionToIpc(ipcDirection);
                    }

                } else {
                    notifyDirectionToIpc(ipcDirection);
                }
                mIsIgnStatus = false;

            }
        } else {
            mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_GET_VEHICLE_MODEL_NAME,
                    "notifyDirectionBasedOnVehicle else : vehicle model is null");
        }
        exitLog();
    }

    /**
     * @brief notifies the direction details like degree, direction, longitude and latitude.
     * @param degree : value of degree
     * @param direction : value of direction
     */
    private void notifyDirectionDetails(double degree, String direction) {
        exitLog();
        mCurrentDegree = (int) degree;
        if (direction.equals(CompassServiceConstants.SNA_D)) {
            //SNA case
            setStatusBarIcon(mContext, mDirectionBitMaps.getExtendedBitMap(CompassServiceConstants
                    .DEFAULT_DIR_VAL), mDirectionBitMaps.getBitMap(CompassServiceConstants
                    .DEFAULT_DIR_VAL), true);
            setMenuBarIcon(mContext, CompassServiceConstants.DEFAULT_DIR_VAL);
            mLogUtility.info(CompassServiceLogIds
                            .COMPASS_SRV_COMPASS_MANAGER_GET_LOCATION_NOTIFY_DIR_TO_HMI_SNA_CASE,
                    CompassServiceConstants.COMPASS_NOTIFY_DIRETION_TO_COMPASSHMI
                            + "," + degree + "," + mCurrentDegree + "," + mContext + " degree- " + degree);
            notifyStatus(direction, mCurrentDegree, mCurrentLatitude, mCurrentLongitude,
                    mFeatureSetServiceManager.getLofcStatus());
            mInitialDegree = mCurrentDegree;
            mCurrentDirection = direction;
        } else {
            if (mIsIgnStatus || mInitialDegree != mCurrentDegree || mInitialLatitude != mCurrentLatitude
                    || mInitialLongitude != mCurrentLongitude || !mCurrentDirection.equals(direction)) {
                mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_NOTIFYDIRECTIONALDETAIL_DIRECTION,
                        mCurrentDirection + "," + direction + "," + mIsIgnStatus + " degree- "
                                + degree + ", " + mContext);
                notifyStatus(direction, mCurrentDegree, mCurrentLatitude, mCurrentLongitude,
                        mFeatureSetServiceManager.getLofcStatus());
                mInitialDegree = mCurrentDegree;
                mInitialLatitude = mCurrentLatitude;
                mInitialLongitude = mCurrentLongitude;
            }

            if (!mCurrentDirection.equals(direction) || mIsIgnStatus) {

                mLogUtility.info(CompassServiceLogIds
                                .COMPASS_SRV_COMPASS_MANAGER_GET_LOCATION_STATUS_BAR_API_CALL,
                        "Calling status bar API to set direction as "
                                + direction
                                + "," + mIsIgnStatus + "," + mContext + ", theme: " + mContext.getTheme());
                setStatusBarIcon(mContext, mDirectionBitMaps.getExtendedBitMap(direction),
                        mDirectionBitMaps.getBitMap(direction), true);
                setMenuBarIcon(mContext, direction);
                mCurrentDirection = direction;
            }
        }
        exitLog();
    }

    /**
     * @brief notifies the direction details to IpcManager.
     * @param ipcDirection : updated direction value in string
     */
    private void notifyDirectionToIpc(String ipcDirection) {
        entryLog();
        mLogUtility.info(CompassServiceLogIds
                        .COMPASS_SRV_COMPASS_MANAGER_GET_LOCATION_NOTIFY_DIR_TO_IPC, "entered notifyDirectionToIpc");
        if (mIpcManager != null && (!mIpcDirection.equals(ipcDirection) || mIsIgnStatus)) {
            mLogUtility.info(CompassServiceLogIds
                            .COMPASS_SRV_COMPASS_MANAGER_GET_LOCATION_NOTIFY_DIR_TO_IPC,
                    "notifying direction to IPC "
                            + mIpcDirection + " , " + ipcDirection + " , " + mIsIgnStatus);
            mIpcDirection = ipcDirection;
            mIpcManager.notifyCompassDirectionStatus(mIpcDirection);
        } else {
            mLogUtility.info(CompassServiceLogIds
                            .COMPASS_SRV_COMPASS_MANAGER_GET_LOCATION_NOTIFY_DIR_TO_IPC,
                    "notifyDirectionToIpc mIpcManager "
                            + mIpcManager + " , "  + mIpcDirection + " , " + ipcDirection + " , " + mIsIgnStatus);
        }

        exitLog();
    }

    /**
     * @brief Method to get direction in string format.
     * @param degree Degree value.
     * @return direction
     */
    public String getDirection(double degree) {
        entryLog();
        String direction = null;
        if ((degree > 0 && degree <= 22.5) || (degree >= 337.5 && degree <= 360)) {
            direction = IpcManagerConstants.Direction.NORTH;
        } else if ((degree >= 22.5  && degree <= 67.5)) {
            direction = IpcManagerConstants.Direction.NORTH_EAST;
        } else if ((degree >= 67.5  && degree <= 112.5)) {
            direction = IpcManagerConstants.Direction.EAST;
        } else if ((degree >= 112.5  && degree <= 157.5)) {
            direction = IpcManagerConstants.Direction.SOUTH_EAST;
        } else {
            direction = getDirectionSouth(degree);
        }
        exitLog();
        return direction;
    }

    /**
     * @brief Method to get direction in string format.
     * @param degree Degree value.
     * @return direction
     */
    public String getDirectionSouth(double degree) {

        entryLog();
        String direction = null;
        if ((degree >= 157.5  && degree <= 202.5)) {
            direction = IpcManagerConstants.Direction.SOUTH;
        } else if ((degree >= 202.5  && degree <= 247.5)) {
            direction = IpcManagerConstants.Direction.SOUTH_WEST;
        } else if ((degree >= 247.5  && degree <= 292.5)) {
            direction = IpcManagerConstants.Direction.WEST;
        } else if ((degree >= 292.5  && degree <= 337.5)) {
            direction = IpcManagerConstants.Direction.NORTH_WEST;
        } else if (degree == CompassServiceConstants.SNA
                || degree == CompassServiceConstants.NA
                || degree == CompassServiceConstants.ZERO_DEGREE) {
            direction = CompassServiceConstants.SNA_D;
        } else {
            direction = CompassServiceConstants.DEFAULT_DIR_VAL;
        }
        exitLog();
        return direction;
    }


    /**
     * @brief Interface to notify VehiclePowerServiceManager Binder is received.
     */
    @Override
    public void onVehiclePwrManagerBinderReceived() {
        entryLog();
        subscribePowerListener();
        exitLog();
    }

    /**
     * @brief Method to register for VehiclePowerServiceManager Binder notification.
     */
    @Override
    public void registerVehiclePwrManagerBinderReceiver() {
        entryLog();
        mVehiclePwrManager.registerVehiclePwrBinderListener(this);
        exitLog();
    }

    /**
     * @brief This method subscribe to the listeners of VehiclePowerManager.
     */
    public void subscribePowerListener() {
        entryLog();
        mVehiclePwrManager.subscribeService(mVehiclePowerServiceListener);
        exitLog();
    }

    /**
     * @brief Method to access handler to obtain message.
     */
    public Message obtainMessageFromHandler() {
        return mHandler.obtainMessage();
    }

    /**
     * @brief Method to access handler to send message.
     */
    public void sendMessageToHandler(Message message) {
        mHandler.sendMessage(message);
    }

    /**
     * @brief  This Method is used to unregister location listener
     */
    public void unRegisterLocationListener() {

        entryLog();
        if (mLocaionTracker != null) {
            mLocaionTracker.unRegisterLocationListener();
            mLocaionTracker.unregisterGnssStatus();
        } else {
            mLogUtility.warn(CompassServiceLogIds
                            .COMPASS_SRV_MANAGER_REMOVELISTENER_NULL,
                    "CompassManager unRegisterLocationListener() mLocaionTracker is null");
        }
        exitLog();
    }

    /**
     * @brief Method to set profile avatar icon in status bar
     * @param extendedBitMap : instance of Bitmap for extended status bar compass icon
     * @param navIcon  : instance of Bitmap for status bar compass icon
     * @param isPersistent : status of persistence
     */
    private void setStatusBarIcon(Context context, Bitmap extendedBitMap, Bitmap navIcon, boolean isPersistent) {
        entryLog();
        String vehicleModel = getVehicleModelName();

        if (vehicleModel != null) {
            if (vehicleModel.equals(CompassServiceConstants.VehicleModel.CHEROKEE)
                    || vehicleModel.equals(CompassServiceConstants.VehicleModel.MX)
                    || vehicleModel.equals(CompassServiceConstants.VehicleModel.V_598)) {
                updateBasedOnCompassDisplay(context, extendedBitMap, navIcon, isPersistent);
            } else if (isGen3Vehicle(vehicleModel) || isGen5Vehicle(vehicleModel)
                    || vehicleModel.equals(CompassServiceConstants.VehicleModel.V_637)) {
                updateBasedOnCompassHeading(context, extendedBitMap, navIcon, isPersistent);
            } else {
                updateNavInfoInStatusBar(context, extendedBitMap, navIcon, isPersistent);
            }
        }
        exitLog();
    }

    /**
     * @brief Method to display direction in statusbar based on proxy
     * @param context : context
     * @param extendedBitMap : instance of Bitmap for extended status bar compass icon
     * @param navIcon  : instance of Bitmap for status bar compass icon
     * @param isPersistent : status of persistence
     */
    private void updateBasedOnCompassHeading(Context context,
                                             Bitmap extendedBitMap, Bitmap navIcon, boolean isPersistent) {
        mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_GET_VEHICLE_COMPASS_DISPLAY_HEADING,
                mFeatureSetServiceManager.isCompassAvailable() + " compass available"
                        + ", " + context + "," + navIcon + "," + extendedBitMap);

        if (mFeatureSetServiceManager.isCompassAvailable()) {
            updateNavInfoInStatusBar(context, extendedBitMap, navIcon, isPersistent);
        } else {
            mLogUtility.info(CompassServiceLogIds
                            .COMPASS_SRV_COMPASS_MANAGER_STATUS_BAR_API_CALL_NOT_HAPPEN,
                    "Not calling status bar API to set direction for Display Compass");
        }
    }


    /**
     * @brief Method to set the direction in navigation bar
     * @param context : context
     * @param direction : direction value in res format
     */
    private void setMenuBarIcon(Context context, String direction) {
        entryLog();
        boolean isNavPresence = mFeatureSetServiceManager.getNavStatus();
        Bitmap bitmapDirection;
        Bitmap icon;
        mLogUtility.info(CompassServiceLogIds
                .COMPASS_SRV_COMPASS_MANAGER_MENU_BAR_API_CALL_REQUESTED, "nav, direction & mIsAppSelected:"
                + isNavPresence + ", " + direction + ", " + mIsAppSelected);
        if (isNavPresence) {
            if (context != null && mMenuBarSupport == null) {
                createMenuBarInstance();
            }

            bitmapDirection = mDirectionBitMaps.getBitMapOfString(direction, mIsAppSelected);
            icon = mDirectionBitMaps.getBitMapOfDrawable(mIsAppSelected);

            if (mMenuBarSupport != null && direction != null) {
                RemoteViews mMenuBarView = new RemoteViews(mContext.getPackageName(),
                        R.layout.compass_menu_bar_icon);
                if (direction.equalsIgnoreCase(CompassServiceConstants.DEFAULT_DIR_VAL)
                        || direction.equalsIgnoreCase(CompassServiceConstants.SNA_D)) {
                    mMenuBarView.setViewVisibility(R.id.img_direction, View.INVISIBLE);
                } else {
                    mMenuBarView.setViewVisibility(R.id.img_direction, View.VISIBLE);
                }
                mMenuBarView.setImageViewBitmap(R.id.img_navigation, icon);
                mMenuBarView.setImageViewBitmap(R.id.img_direction, bitmapDirection);
                mMenuBarSupport.updateItemView(MenuBarSupport.ITEM_NAVI, mMenuBarView);
            } else {
                mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_MENUBAR_INSTANCE_IS_NULL,
                        "menubar instance is null" + "," + mMenuBarSupport + "," + direction);
            }
        }
        exitLog();
    }

    /**
     * @brief Method to display direction in statusbar based on proxy
     * @param context : context
     * @param extendedBitMap : instance of Bitmap for extended status bar compass icon
     * @param navIcon  : instance of Bitmap for status bar compass icon
     * @param isPersistent : status of persistence
     */
    private void updateBasedOnCompassDisplay(Context context,
                                             Bitmap extendedBitMap, Bitmap navIcon, boolean isPersistent) {
        VCByte compassDisplayByte = new VCByte();
        VehicleCfgManager.getInstance().getByte(
                CompassServiceConstants.VehicleProxy.COMPASS_DISPLAY, compassDisplayByte);
        mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_GET_VEHICLE_COMPASS_DISPLAY,
                String.valueOf(compassDisplayByte.value) + "compass display"
                        + ", " + context + "," + navIcon + "," + extendedBitMap);

        if (compassDisplayByte.value == CompassServiceConstants.CompassDisplay.PRESENT_ON_VP
                || compassDisplayByte.value == CompassServiceConstants.CompassDisplay.PRESENT_ON_IPC_AND_VP) {
            updateNavInfoInStatusBar(context, extendedBitMap, navIcon, isPersistent);

        } else {
            mLogUtility.info(CompassServiceLogIds
                            .COMPASS_SRV_COMPASS_MANAGER_STATUS_BAR_API_CALL_NOT_HAPPEN,
                    "Not calling status bar API to set direction for Compass display 0 and 2");
        }
    }

    /**
     * @brief update direction in to the status bar
     * @param context : Context
     * @param extendedBitMap : direction icon in bitmap format for extended status bar
     * @param navIcon : direction icon in bitmap format
     * @param isPersistent : status of persistent in boolean format
     */
    private void updateNavInfoInStatusBar(Context context,
                                          Bitmap extendedBitMap, Bitmap navIcon, boolean isPersistent) {
        entryLog();
        mLogUtility.info(CompassServiceLogIds
                        .COMPASS_SRV_COMPASS_MANAGER_STATUS_BAR_API_CALL_REQUESTED);
        if (context != null && mStatusBarSupport == null) {
            StatusBarSupport.init(context);
            StatusBarSupport.getInstance(statusBarSupport -> mStatusBarSupport = statusBarSupport);
        }

        if (mStatusBarSupport != null) {
            if (navIcon != null && extendedBitMap != null) {
                try {
                    mStatusBarSupport.setShortcutIcon(
                            StatusBarSupport.STATUS_BAR_SHORTCUT_COMPASS, extendedBitMap, navIcon, isPersistent);
                    mLogUtility.info(CompassServiceLogIds
                            .COMPASS_SRV_COMPASS_MANAGER_STATUS_BAR_API_CALL_REQUESTED);
                } catch (NullPointerException e) {
                    mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_NAV_ICON_INSTANCE_IS_NULL,
                            "Exception" + e.getMessage() + "," + context + "," + navIcon + "," + extendedBitMap);
                }
            } else {
                mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_NAV_ICON_INSTANCE_IS_NULL,
                        "navIcon is null" + "," + context + "," + navIcon + "," + extendedBitMap);
            }
        } else {
            startTimer(context, extendedBitMap, navIcon, isPersistent);
        }

        exitLog();
    }

    /**
     * @brief timer to wait to get insatnce of StatusBarSupport
     * @param context : Context
     * @param extendedBitMap : direction icon in bitmap format
     * @param navIcon : direction icon in bitmap format
     * @param isPersistent : status of persistent in boolean format
     */
    private void startTimer(Context context, final Bitmap extendedBitMap, final Bitmap navIcon, boolean isPersistent) {

        if (!mIsRunning) {
            mIsRunning = true;

            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    mCountDownTimer = new CountDownTimer(
                            CompassServiceConstants.TIME_OUT, CompassServiceConstants.TIMER_INTERVAL) {

                        @Override
                        public void onTick(long millisUntilFinished) {
                            mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_TIMER_ONTICK_CALLED,
                                    String.valueOf(millisUntilFinished));
                            if (mStatusBarSupport != null) {
                                if (navIcon != null && extendedBitMap != null) {
                                    try {
                                        mStatusBarSupport.setShortcutIcon(
                                                StatusBarSupport.STATUS_BAR_SHORTCUT_COMPASS,
                                                extendedBitMap, navIcon, isPersistent);
                                    } catch (NullPointerException e) {
                                        mLogUtility.info(CompassServiceLogIds
                                                        .COMPASS_SRV_MANAGER_NAV_ICON_INSTANCE_IS_NULL,
                                                "Exception " + String.valueOf(e));
                                    }

                                } else {
                                    mLogUtility.info(CompassServiceLogIds
                                                    .COMPASS_SRV_MANAGER_NAV_ICON_INSTANCE_IS_NULL,
                                            "StatusBarSupport instance is null" + ","
                                                    + context + "," + navIcon + "," + extendedBitMap);
                                }
                                mIsRunning = false;
                                mLogUtility.info(CompassServiceLogIds
                                        .COMPASS_SRV_MANAGER_TIMER_GET_CANCLE_AFTER_GETTING_INSTANCE);
                                cancel();
                            }
                        }

                        @Override
                        public void onFinish() {
                            mIsRunning = false;
                            if (mStatusBarSupport == null) {
                                mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_STATUSBARSUPPORT_INSTANCE,
                                        "not getting StatusBarSupport instance within timer timeout");
                            }
                        }
                    }.start();
                }
            });
        } else {
            if (mCountDownTimer != null) {
                mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_MANAGER_TIMER_IS_ALREADY_RUNNING);
                mCountDownTimer.cancel();
                mIsRunning = false;
                mCountDownTimer = null;
                startTimer(context, extendedBitMap, navIcon, isPersistent);
            }
        }
    }

    /**
     * @brief Method to delay reset direction
     */
    public void postDelayOnResetDirection() {
        final Handler postDelayOnDirection = new Handler(Looper.getMainLooper());
        postDelayOnDirection.postDelayed(new Runnable() {
            @Override
            public void run() {
                resetDirections();
            }
        }, TIMER_DELAY_RESET_DIRECTION);
    }

    /**
     * @brief Method to add new directions to Map based on the language
     */
    public void resetDirections() {
        entryLog();
        mCurrentLocale = mContext.getResources().getConfiguration().getLocales().get(0);
        mLogUtility.warn(CompassServiceLogIds.COMPASS_SRV_MANAGER_ONCONFIGURATIONCHANGED,
                mCurrentLocale.toString() + ": resetDirection");
        if (mLocaionTracker != null) {
            calculateDateNotify(Calendar.getInstance().getTime());
        }
        mDirectionBitMaps.clearAndAddNewDirections();
        String resetDirection = getDirectionAsPerLocale(mDirection);
        if (resetDirection.equals(CompassServiceConstants.SNA_D)) {
            //SNA case
            setStatusBarIcon(mContext, mDirectionBitMaps.getExtendedBitMap(CompassServiceConstants.DEFAULT_DIR_VAL),
                    mDirectionBitMaps.getBitMap(CompassServiceConstants.DEFAULT_DIR_VAL), true);
            setMenuBarIcon(mContext, CompassServiceConstants.DEFAULT_DIR_VAL);
        } else {
            setStatusBarIcon(mContext, mDirectionBitMaps.getExtendedBitMap(resetDirection),
                    mDirectionBitMaps.getBitMap(resetDirection), true);
            setMenuBarIcon(mContext, resetDirection);
        }
        notifyStatus(resetDirection, mCurrentDegree, mCurrentLatitude, mCurrentLongitude,
                mFeatureSetServiceManager.getLofcStatus());

        mInitialDegree = mCurrentDegree;
        mCurrentDirection = resetDirection;
        exitLog();
    }

    /**
     * @brief Method to get the vehicle model.
     * @return name of vehicle model.
     */
    public String getVehicleModelName() {
        //CACDF-47837 : Avoid frequent call from VehicleCfgManager by caching vehicle model locally
        if (mVehicleModel.value == null) {
            VehicleCfgManager.getInstance().getString(CompassServiceConstants.VehicleProxy.VEHICLE_MODEL,
                    mVehicleModel);
        }
        return mVehicleModel.value;
    }

    /**
     * @brief  method to notify WL direction details
     * @param  direction : direction string value
     * @param  degree : degree value
     */
    public void notifyDirectionDetailsForWl(String direction, double degree) {
        mDirection = direction;
        String currentDirection = getDirectionAsPerLocale(direction);
        String vehicleModelName = getVehicleModelName();
        if ((vehicleModelName != null)
                && !vehicleModelName.equals(CompassServiceConstants.VehicleModel.CHEROKEE)
                && !isGen3Vehicle(vehicleModelName)
                && !isGen5Vehicle(vehicleModelName)
                && degree == CompassServiceConstants.NA) {
            return;
        }
        notifyDirectionDetails(degree, currentDirection);
    }

    /**
     * @brief  method to convert direction received in ENGLISH to current selected language
     * @param  direction : direction string value
     */
    private String getDirectionAsPerLocale(String direction) {
        entryLog();
        if (direction != null) {
            switch (direction) {
                case CompassServiceConstants.NORTH:
                    direction = getStringResource(mContext,
                            hmi.common.resources.R.string.compass_textview_north);
                    break;
                case CompassServiceConstants.NORTH_EAST:
                    direction = getStringResource(mContext,
                            hmi.common.resources.R.string.compass_textview_north_east);
                    break;
                case CompassServiceConstants.SOUTH_EAST:
                    direction = getStringResource(mContext,
                            hmi.common.resources.R.string.compass_textview_south_east);
                    break;
                case CompassServiceConstants.SOUTH:
                    direction = getStringResource(mContext,
                            hmi.common.resources.R.string.compass_textview_south);
                    break;
                case CompassServiceConstants.SOUTH_WEST:
                    direction = getStringResource(mContext,
                            hmi.common.resources.R.string.compass_textview_south_west);
                    break;
                case CompassServiceConstants.WEST:
                    direction = getStringResource(mContext,
                            hmi.common.resources.R.string.compass_textview_west);
                    break;
                case CompassServiceConstants.NORTH_WEST:
                    direction = getStringResource(mContext,
                            hmi.common.resources.R.string.compass_textview_north_west);
                    break;
                case CompassServiceConstants.EAST:
                    direction = getStringResource(mContext,
                            hmi.common.resources.R.string.compass_textview_east);
                    break;
                case CompassServiceConstants.SNA_D:
                    direction = CompassServiceConstants.SNA_D;
                    break;
                default:
                    direction = CompassServiceConstants.SNA_D;
                    break;
            }
        } else {
            direction = CompassServiceConstants.SNA_D;
        }
        exitLog();
        return direction;
    }

    /**
     * @brief Method to get the name of the string from resource.
     * @param context : context of the class
     * @param resourceValue   id of resource
     * @return string: Name of the constant.
     */
    public String getStringResource(Context context, int resourceValue) {
        TraceLog.entryLog();
        String stringResource = "";
        try {
            stringResource =  context.getResources().getString(resourceValue);
        } catch (NoSuchFieldError noSuchFieldError) {
            TraceLog.exceptionLog("No such field", noSuchFieldError);
        }
        TraceLog.exitLog();
        return stringResource;
    }

    /**
     * @brief Method to provide ignition status
     * @param ignStatus : ignition status in boolean format
     */
    public void setIgnStatus(boolean ignStatus) {
        mIsIgnStatus = ignStatus;
    }


    /**
     * @brief Method to check the given vehicle model belongs to Gen3 or not
     */
    public boolean isGen3Vehicle(String vehicleModelName) {
        boolean isGen3Model;
        if (vehicleModelName.equals(CompassServiceConstants.VehicleModel.DJD2)
                || vehicleModelName.equals(CompassServiceConstants.VehicleModel.DT)
                || vehicleModelName.equals(CompassServiceConstants.VehicleModel.DS)
                || vehicleModelName.equals(CompassServiceConstants.VehicleModel.RU)) {
            isGen3Model = true;
        } else {
            isGen3Model = false;
        }
        return isGen3Model;
    }

    /**
     * @brief Method to check the given vehicle model belongs to Gen5 or not
     */
    public boolean isGen5Vehicle(String vehicleModelName) {
        boolean isGen5Model;
        if (vehicleModelName.equals(CompassServiceConstants.VehicleModel.DT25)) {
            isGen5Model = true;
        } else {
            isGen5Model = false;
        }
        return isGen5Model;
    }

    /**
     * @brief Method to update menu ar icon
     * @param packageName : packageName
     */
    public void updateMenuBarIcon(String packageName) {
        if (packageName.equalsIgnoreCase(CompassServiceConstants.NAVI_PACKAGE_NAME)) {
            mIsAppSelected = true;
        } else {
            mIsAppSelected = false;
        }
        String direction = getDirectionAsPerLocale(mDirection);
        mLogUtility.debug(CompassServiceLogIds.COMPASS_MANAGER_UPDATEMENUBAR,
                "mIsAppSelected" + mIsAppSelected + "direction" + direction);
        if (direction.equals(CompassServiceConstants.SNA_D)) {
            //SNA case
            setStatusBarIcon(mContext, mDirectionBitMaps.getExtendedBitMap(CompassServiceConstants.DEFAULT_DIR_VAL),
                    mDirectionBitMaps.getBitMap(CompassServiceConstants.DEFAULT_DIR_VAL), true);
            setMenuBarIcon(mContext, CompassServiceConstants.DEFAULT_DIR_VAL);
        } else {
            setStatusBarIcon(mContext, mDirectionBitMaps.getExtendedBitMap(direction),
                    mDirectionBitMaps.getBitMap(direction), true);
            setMenuBarIcon(mContext, direction);
        }
        notifyStatus(direction, mCurrentDegree, mCurrentLatitude, mCurrentLongitude,
                mFeatureSetServiceManager.getLofcStatus());

        mInitialDegree = mCurrentDegree;
        mCurrentDirection = direction;

    }

    /**
     * @brief Method to get the degree received from LoactionManager
     * @return value of degree as double
     */
    public double getDegree() {
        return mDegree;
    }
}