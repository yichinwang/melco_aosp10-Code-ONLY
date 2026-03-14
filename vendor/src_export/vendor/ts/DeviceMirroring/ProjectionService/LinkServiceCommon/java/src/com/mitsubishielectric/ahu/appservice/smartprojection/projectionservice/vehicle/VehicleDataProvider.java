/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    VehicleDataProvider.java
/// @brief    Vehicle data change manager.
/// @details  Vehicle data change manager. Used to manage Vehicle data and notify the listener.
/// @version 1.0
/// @author  xiaoyu-wang
/// @date    2018-07-07
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-07-07            xiaoyu-wang         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle;

import android.annotation.TargetApi;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.LocationListener;
import android.location.Location;
import android.location.LocationManager;
import android.location.OnNmeaMessageListener;
import android.location.GpsStatus;
import android.os.IBinder;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.os.Handler;
import android.os.Message;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import android.view.Display;
import java.math.BigDecimal;
import java.math.RoundingMode;

import java.lang.Math;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst.VehicleDrivingStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst.VehicleFuelType;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.ProjectionProperties;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.decrypt.DecryptKeyManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.alexa.AlexaManager;
import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;
import java.io.File;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComService;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.candatagetter.CanDataGetterFactory;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.candatagetter.ICanDataGetter;


/**
 * Vehicle data change manager.
 */
@TargetApi(Build.VERSION_CODES.CUPCAKE)
public class VehicleDataProvider implements GpsStatus.Listener, SensorEventListener {
    private static final String TAG = VehicleDataProvider.class.getSimpleName();

    private static final boolean DEBUG = false;

    private static final String INVALID = "invalid";
    private static final int POS_0 = 0;
    private static final int POS_1 = 1;
    private static final int POS_2 = 2;
    private static final int POS_3 = 3;
    private static final int POS_4 = 4;
    private static final int POS_6 = 6;

    private static final int INVALID_SPEED_HIGH = 0x14;
    private static final int INVALID_SPEED_LOW = 0x01;
    private static final int INVALID_SPEED_UNUSUAL_LOW = 0x00;

    private static final int PROXI_COUNTRY_CODE_CHINA = 16;

    /**
     * Retry time.
     */
    private static final int RETRY_TIME = 100;

    /**
     * Bind cpucomservice message for handler.
     */
    private static final int BIND_SERVICE = 0;

    /**
     * Bind cpucomservice message for handler when ign on.
     */
    private static final int BIND_SERVICE_STR = 1;

    /**
     * speed 5MPH.
     */
    private static final float SPEED_FIVE_MPS = 2.2352f;

    /**
     * speed 3MPH.
     */
    private static final float SPEED_THREE_MPS = 1.34112f;

    /**
     * speed ratio from km/h to m/s.
     */
    private static final float RATIO_KMPH_TO_MPS = 3.6f;

    /**
     * speed ratio from m/h to m/s.
     */
    private static final float RATIO_MPH_TO_MPS = 0.44704f;

    /**
     * minimum time interval between location updates, in milliseconds.
     */
    private static final int LOCATION_UPDATES_MIN_TIME = 500;

    /**
     * minimum distance between location updates, in meters.
     */
    private static final int LOCATION_UPDATES_MIN_DISTANCE = 0;

    /**
     * when PROXI_MODEL_YEAR >= 22, 226MCA/521 will support EAP session.
     */
    private static final int EAP_YEAR_FOR_226MCA_521 = 2022;

    /**
     * VehicleDataProvider singleton object.
     */
    private static VehicleDataProvider mInstance;

    /**
     * The list of VehicleDataListener.
     */
    private List<VehicleDataListener> mVehicleDataListenerList = null;

    /**
     * Context(Android App object).
     */
    private Context mContext;

    /**
     * The last known location.
     */
    private Location mLocation;

    private Location mRawLocation = new Location(LocationManager.GPS_PROVIDER);
    private Location mBackupLocation = null;

    /**
     * The last known GPS status.
     */
    private GpsStatus mGpsStatus;

    /**
     * The Gyroscope info of the Vehicle.
     */
    private VehicleGyroscopeData mVehicleGyroscopeData;

    /**
     * The Gyroscope info of the Vehicle.
     */
    private VehicleAccelerometerData mVehicleAccelerometerData;

    /**
     * The Fuel info of the Vehicle.
     */
    private VehicleFuelData mVehicleFuelData;

    /**
     * The static info of the Vehicle.
     */
    private VehicleInfo mVehicleInfo;

    /**
     * location manager update location looper.
     */
    private Looper mLooper = null;

    /**
     * The Speed info of the Vehicle.
     */
    private float mSpeed;

    /**
     * The Engine Speed info of the Vehicle.
     */
    private int mEngineSpeed;

    /**
     * The Odometer info of the Vehicle.
     */
    private int mOdometer;

    /**
     * The FuelType info of the Vehicle.
     */
    private VehicleFuelType mFuelType = VehicleFuelType.FUEL_TYPE_OTHER;


    /**
     * The NightMode info of the Vehicle.
     */
    private boolean mIsNightMode = false;

    /**
     * The reverse status of the Vehicle.
     */
    private boolean mIsReverseStatus = false;

    private float mCelsiusTemper = 0;

    private static final int TEMPERATURE_BASE_VALUE = -85;
    private static final float TEMPERATURE_CONVERT_VALUE = 0.5f;
    private static final int TEMPERATURE_MAX_VALUE = 170;
    private static final int TEMPERATURE_MIN_VALUE = -85;

    private static final int DOOR_STATUS_NUMBER = 2;
    private boolean[] mDoorStatus = new boolean[DOOR_STATUS_NUMBER];

    private static final int TYRE_SATUS_NUMBER = 4;
    private float[] mTyreStatus = new float[TYRE_SATUS_NUMBER];

    /**
     * The Gear info of the Vehicle.
     */
    private VehicleGear mVehicleGear = VehicleGear.VEHICLE_GEAR_P;

    /**
     * The Parking Break info of the Vehicle.
     */
    private boolean mIsParkingBreak = true;

    /**
     * The Drive Status info of the Vehicle.
     */
    private VehicleDrivingStatus mDrivingStatus = VehicleDrivingStatus
               .DRIVING_STATUS_UNDER_THREE_PARKINGBREAK_AND_P;

    /**
     * The Ingition Status info of the Vehicle.
     */
    private int mIngitionStatus = VehicleConst.IGNITION_OFF;

    /**
     * The ParkingBreak info of the Vehicle.
     */
    private List<CpuCommand> mCommand = new ArrayList();

    /**
     * The Conversion character.
     */
    public static final int FFH = 0xFF;

    /**
     * The One byte.
     */
    public static final int ONE_BYTE = 8;

    /**
     * The Two byte.
     */
    public static final int TWO_BYTE = 16;

    /**
     * The 23 static define.
     */
    public static final int STATIC_NUMBER_23 = 23;

    /**
     * The 24 static define.
     */
    public static final int STATIC_NUMBER_24 = 24;

    /**
     * The Unit conversion.
     */
    public static final float UNIT_CONVERSION_KM = 10f;

    public static final float UNIT_CONVERSION_M = 10f;

    private CpuComManager mCpuComManager = null;

    private VehicleConfigManager mVehicleConfigManager = null;

    private Map<Byte, String> mHwVersionMap = new HashMap<Byte, String>();

    private Map<Byte, String> mModelMapGen3 = new HashMap<Byte, String>();

    private VCByte mCanArchi = new VCByte();
    private VCString mCpName = new VCString();
    private VCByte mCpHwVersion = new VCByte();
    private VCByte mModel = new VCByte();
    private VCString mAaMake = new VCString();
    private VCString mSerialNumber = new VCString();
    private VCString mHuModel = new VCString();
    private VCString mHuManufacture = new VCString();
    private VCInt mVendorId = new VCInt();
    private VCInt mProductId = new VCInt();
    private VCByte mProxiProjectionMode = new VCByte();
    private static final String SOFTWARE_BUILD = "multi";
    private static final String DISPLAY_NAME = "Uconnect";
    private static final String RO_BUILD_ID = "ro.build.id";
    private String mModifiedSwVersion = null;

    // 14_LIN_button_EMEA (4)
    public static final byte STEERING_WHEEL_COMMAND_TYPE_4 = 4;
    // 14_LIN_button_NAFTA (5)
    public static final byte STEERING_WHEEL_COMMAND_TYPE_5 = 5;

    // HW Key pressed
    public static final byte HW_KEY_MIC_MUTE_PRESSED = 0x4;
    // HW Key release
    public static final byte HW_KEY_MIC_MUTE_RELEASE = 0x0;
    // HW Key Steering wheel musk
    public static final byte SWC_KEY_MIC_MUTE_DATA_MUSK = 0x30;
    // HW Key Steering wheel pressed
    public static final byte SWC_KEY_MIC_MUTE_PRESSED = 0x10;
    //HW Key Steering wheel data
    public static final int  SWC_KEY_MIC_MUTE_DATA = 3;

    public static final int  NAVI_PRESENCE_DEFAULT = -1;

    public static final byte SWC_KEY_VOICE_RECOGNITION_DATA_MUSK = 0x3;
    public static final byte SWC_KEY_VOICE_RECOGNITION_DATA = 5;
    public static final byte SWC_KEY_VOICE_RECOGNITION_PRESSED = 0x1;

    public static final byte SWC_KEY_PHONE_ANSWER_DATA_MUSK = 0x0C;
    public static final byte SWC_KEY_PHONE_ANSWER_DATA = 4;
    public static final byte SWC_KEY_PHONE_ANSWER_PRESSED = 0x4;

    private boolean mDebugGps = false;
    private boolean mDebugGyro = false;
    private boolean mDebugAcceler = false;
    private boolean mDebugVcpu = false;
    private boolean mIsRegister = false;
    private boolean mIsAudioRepetition = false;
    private float speedTemp = 0;
    private boolean mIsPhoneRepetition = false;
    private boolean mIsIgnoreSpeedFailStatus = false;
    private boolean mIsBrowsingRepetetion = false;

    private boolean mVrKeyPressed = false;
    private boolean mHwMicMuteKeyPressed = false;
    private boolean mSwcMicMuteKeyPressed = false;
    private boolean mPhoneAnswerKeyPressed = false;
    ICanDataGetter mICanDataGetter = null;
    // private long currentTime = 0;
    // private long nextTime = 0;
    // private int timeFlag = 0;
    // private static final int TEN_SECOND = 10000;

    //iphone Name or Number.
    private String mIphoneName = "";

    private byte[] mLock = new byte[0];
    private int mNaviPresence = NAVI_PRESENCE_DEFAULT;

    /**
     * VehicleDataProvider Constructor, Because it is a singleton, it is a private method.
     *
     * @param context
     *         context
     */
    @TargetApi(Build.VERSION_CODES.CUPCAKE)
    private VehicleDataProvider(Context context) {
        mContext = context;
        // init System listener.
        registerLocationAndGpsUpdate();
        mVehicleGyroscopeData = new VehicleGyroscopeData();
        mVehicleAccelerometerData = new VehicleAccelerometerData();
        mVehicleFuelData = new VehicleFuelData();
        mVehicleDataListenerList = new Vector<VehicleDataListener>();
        mVehicleInfo = new VehicleInfo();
        bindServices();
        initVehicleDataMaps();
    }

    private static final int SENSOR_UPDATE_PERIOD_US = 5000;

    /**
     * register Accelerometer and Gyroscope Sensor.
     */
    public void registerSensorListener() {
        LogUtil.info(TAG,"registerSensorListener"
            + " " + mIsRegister);
        SensorManager sensorManager =
            (SensorManager) mContext.getSystemService(Context.SENSOR_SERVICE);
        if (!mIsRegister) {
            mIsRegister = true;
            if (sensorManager != null) {
                Sensor gyroscopeSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
                Sensor accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
                LogUtil.info(TAG, "Get gyroscopeSensor is null : " + (gyroscopeSensor == null));
                LogUtil.info(TAG, " accelerometer is null : " + (accelerometer == null));
                sensorManager.registerListener(this,
                    gyroscopeSensor, SENSOR_UPDATE_PERIOD_US);
                sensorManager.registerListener(this,
                    accelerometer, SENSOR_UPDATE_PERIOD_US);
            }
            /*
            if (mLocationManager != null) {
                new Thread() {
                    public void run() {
                        Looper.prepare();
                        mLooper = Looper.myLooper();
                        LogUtil.info(TAG, " mLocationManager requestLocationUpdates");
                        mLocationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER,
                            LOCATION_UPDATES_MIN_TIME,
                            LOCATION_UPDATES_MIN_DISTANCE,
                            mLocationListener);
                        mBackupLocation = getLastLocation();
                        Looper.loop();
                    }
                }.start();
            }
            */
        }
    }


    /**
     * unregister Accelerometer and Gyroscope Sensor.
     */
    public void unregisterSensorListener() {
        LogUtil.info(TAG,"unregisterSensorListener"
            + " " + mIsRegister);
        SensorManager sensorManager =
            (SensorManager) mContext.getSystemService(Context.SENSOR_SERVICE);
        if (mIsRegister) {
            mIsRegister = false;
            if (sensorManager != null) {
                sensorManager.unregisterListener(this);
                sensorManager.unregisterListener(this);
            }
            /*
            if (mLocationManager != nulVehicleDataProviderUpdates(mLocationListener);
            }
            if (mLooper != null) {
                mLooper.quit();
                mLooper = null;
            }
            */
        }
    }

    /**
     * Init model map.
     *
     */
    private void initVehicleDataMaps() {
        if (mHwVersionMap != null) {
            mHwVersionMap.put((byte)0x00, "0");
            mHwVersionMap.put((byte)0x01, "1");
        }
    }

    private void registerLocationAndGpsUpdate() {
        LogUtil.info(TAG, "registerLocationAndGpsUpdate is start!");
        LocationManager locationManager = (LocationManager) mContext.getSystemService(
                Context.LOCATION_SERVICE);
        if (locationManager != null) {
            locationManager.addGpsStatusListener(VehicleDataProvider.this);
        }
        // boolean nmeaRet = mLocationManager.addNmeaListener(mNmeaMessageListener);
        // LogUtil.info(TAG, "addNmeaListener returns: " + nmeaRet);
        // mNmeaMessageListener.onNmeaMessage(NMEA_TEST_STRING, 0);

        /*
        File gpsFile = new File("/sdcard/debuggps");
        if (gpsFile.exists()) {
            LogUtil.debug(TAG, "Open log for debuging GPS data");
            mDebugGps = true;
        } else {
            LogUtil.debug(TAG, "Disable GPS data log");
            mDebugGps = false;
        }
        */
        File gyroFile = new File("/sdcard/debuggyro");
        if (gyroFile.exists()) {
            LogUtil.debug(TAG, "Open log for GYRO sensor data");
            mDebugGyro = true;
        } else {
            LogUtil.debug(TAG, "Disable GYRO data log");
            mDebugGyro = false;
        }
        File accelerFile = new File("/sdcard/debugacce");
        if (accelerFile.exists()) {
            LogUtil.debug(TAG, "Open log for ACCELER sensor data");
            mDebugAcceler = true;
        } else {
            LogUtil.debug(TAG, "Disable ACCELER data log");
            mDebugAcceler = false;
        }
        File vcpuFile = new File("/sdcard/debugvcpu");
        if (vcpuFile.exists()) {
            LogUtil.debug(TAG, "Open log for debuging VCPU data");
            mDebugVcpu = true;
        } else {
            LogUtil.debug(TAG, "Disable VCPU data log");
            mDebugVcpu = false;
        }
    }

    /**
     * Add a callback list.
     *
     * @param listener
     *         VehicleDataListener
     */
    public void addVehicleDataListener(VehicleDataListener listener) {
        synchronized (mLock) {
            if (mVehicleDataListenerList != null && listener != null) {
                if (!mVehicleDataListenerList.contains(listener)) {
                    mVehicleDataListenerList.add(listener);
                    listener.onVehicleNightModeChanged(mIsNightMode);
                }
            }
        }
    }

    /**
     * Remove a callback list.
     *
     * @param listener
     *         VehicleDataListener
     */
    public void removeVehicleDataListener(VehicleDataListener listener) {
        synchronized (mLock) {
            if (mVehicleDataListenerList != null && !mVehicleDataListenerList.isEmpty()
                    && listener != null && mVehicleDataListenerList.contains(listener)) {
                mVehicleDataListenerList.remove(listener);
            }
        }
    }

    /**
     * Clear callback queue.
     */
    public void removeAllVehicleDataListener() {
        synchronized (mLock) {
            if (mVehicleDataListenerList != null && !mVehicleDataListenerList.isEmpty()) {
                mVehicleDataListenerList.clear();
            }
        }
    }

    /**
     * Get the method of the singleton object. For thread safety, so it needs to be synchronized.
     *
     * @param context
     *         context
     *
     * @return VehicleDataProvider
     */
    public static synchronized VehicleDataProvider getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new VehicleDataProvider(context);
        }
        return mInstance;
    }

    private void bindServices() {
        LogUtil.info(TAG,"bind CpuComService and VehicleConfigReader Service!");
        mHandler.sendEmptyMessage(BIND_SERVICE);
    }

    private IBinder getBinder(String name) {
        IBinder binder = null;
        try {
            binder = ExtSrvManager.getInstance().getService(name);
        } catch (Exception ex) {
            if (DEBUG) {
                ex.printStackTrace();
                LogUtil.info(TAG, "Get " + name + "binder failed!");
            }
        }
        return binder;
    }

    private static final int FIND_DOT_NUMBER = 3;

    private String getModifiedSwVersion() {
        String realVersion = ProjectionProperties.getInstance().get(RO_BUILD_ID);
        // realVersion = "FCA_R1L_ARM64_00.06.11.05";
        LogUtil.debug(TAG, "getModifedSwVersion realVersion: " + realVersion);
        // Try to find the third . in the version
        if (realVersion == null) {
            return "R00.00.00";
        }
        int startIndex = 0;
        int endIndex = -1;
        int findTime = 0;
        int firstDotIndex = 0;
        for (findTime = 0; findTime < FIND_DOT_NUMBER; findTime++) {
            endIndex = realVersion.indexOf('.', startIndex);
            if (findTime == 0) {
                firstDotIndex = endIndex + 1;
            }
            // LogUtil.debug(TAG, "Find . at " + endIndex);
            if (endIndex >= startIndex) {
                startIndex = endIndex + 1;
            } else {
                break;
            }
        }
        String modifiedVersion = null;
        if (findTime >= FIND_DOT_NUMBER && endIndex >= 0) {
            // Get modified sw version
            if (realVersion.length() >= (endIndex + 2)) {
                endIndex = endIndex + 2;
            }
            LogUtil.debug(TAG, "getModifedSwVersion: " + firstDotIndex + " " + endIndex);
            modifiedVersion = realVersion.substring(firstDotIndex, endIndex);
        } else {
            modifiedVersion = realVersion;
        }
        modifiedVersion = "R" + modifiedVersion;
        LogUtil.debug(TAG, "getModifedSwVersion modifiedVersion: " + modifiedVersion);
        return modifiedVersion;
    }

    private int enableAndroidAuto() {
        int mode = 0;
        mode += ProjectionAvailableManager.WIRE_AAP_ENABLE;
        mode += ProjectionAvailableManager.WIRELESS_AAP_ENABLE;
        LogUtil.info(TAG, "enable AAP");
        return mode;
    }

    private int enableCarPlay() {
        int mode = 0;
        mode += ProjectionAvailableManager.WIRE_CP_ENABLE;
        mode += ProjectionAvailableManager.WIRELESS_CP_ENABLE;
        LogUtil.info(TAG, "enable CarPlay");
        return mode;
    }

    private int enableCarLife() {
        LogUtil.info(TAG, "enable CarLife");
        return ProjectionAvailableManager.WIRE_CL_ENABLE;
    }

    private void updateConfig(VehicleConfigManager vcm) {
        String model = null;
        if (mICanDataGetter == null) {
            LogUtil.info(TAG, "CAN type error");
            return;
        }
        model = mICanDataGetter.getVehicleLineModel();
        String huMode = mICanDataGetter.getVehicleLineValue();
        DecryptKeyManager.getInstance(mContext).setHuMode(huMode);
        LogUtil.info(TAG, "updateConfig Vehicle model:" + model);
        int projectionMode = 0;
        if (vcm != null && model != null) {
            try {
                //  If the value is "1=Present", Projection Function shall be available based
                // on the config file.
                File file = new File("/sdcard/updateConfig");
                if (file.exists()) {
                    LogUtil.debug(TAG, "used default file, enable CP/CL/AA ");
                    projectionMode += ProjectionAvailableManager.WIRE_IPOD_ENABLE;
                    projectionMode += enableAndroidAuto();
                    projectionMode += enableCarPlay();
                    projectionMode += enableCarLife();
                    ProjectionAvailableManager.updateConfig(projectionMode);
                    return;
                }
                if (model.equals("226") // 226 Toro and 226MCA
                    || model.equals("2810") // 281 Strada
                    || model.equals("332") // 332 500BEV
                    || model.equals("363") // 363 Argox
                    || model.equals("521") // 521 (Renegade)
                    || model.equals("250") // 250 (Ducato)
                    || model.equals("376") // 376 (376)
                    || model.equals("356") // 356 (Tipo)
                    || model.equals("637")) { // Promaster (Gen3)
                    int proxiProjectionMode = mICanDataGetter.getProjectionMode();
                    projectionMode = checkProjectionModeOnly(proxiProjectionMode);
                } else if (model.equals("551/M1") // 551 (M1) (Compass)
                    || model.equals("552/MP") // 552 (MP) (Compass)
                    || model.equals("560/MV") // 560 (MV) (Compass)
                    || model.equals("553/M4") // 553 (M4) (Compass)
                    || model.equals("556/M6") // 556/M6 (Compass)
                    || model.equals("DT") // RAM1500 (Gen3)
                    || model.equals("DJ") // RAM2500 (Gen3)
                    || model.equals("D2") // RAM3500 (Gen3)
                    || model.equals("DS") // RAM-Classic (Gen3)
                    || model.equals("RU") // Voyage (Gen3)
                    || model.equals("DD") // HDCC (Gen3)
                    || model.equals("DP") // HDCC (Gen3)
                    || model.equals("DF")
                    || model.equals("DT25")) { // HDCC (Gen3)
                    int countryCode = mICanDataGetter.getCountryCode();
                    projectionMode = checkCountryCodeOnly(countryCode);
                } else if (model.equals("598")) { // 598 (598)
                    VehicleConst.ProjectionModeSelection proxiProjectionModeSelection
                        = mICanDataGetter.getProjectionModeSelection();
                    projectionMode = checkProjectionModeSelectionOnly(proxiProjectionModeSelection);
                } else if (model.equals("WL")) { //GCherokee
                    projectionMode = checkHuModeOnly();
                } else {
                    LogUtil.debug(TAG, "model does not in support list only support ipod ");
                }
            } catch (Exception ex) {
                if (DEBUG) {
                    ex.printStackTrace();
                }
            }
        } else if (model == null) {
            LogUtil.debug(TAG, "other case only support ipod ");
        }
        projectionMode += ProjectionAvailableManager.WIRE_IPOD_ENABLE;
        ProjectionAvailableManager.updateConfig(projectionMode);
    }

    /**
     * Check projection mode  seletion only.
     *
     * @return projection mode.
     */
    private int checkProjectionModeSelectionOnly(
            VehicleConst.ProjectionModeSelection proxiProjectionModeSelection) {
        int projectionMode = 0;
        switch (proxiProjectionModeSelection) {
            case CARPLAY_AA: {
                projectionMode += enableAndroidAuto();
                projectionMode += enableCarPlay();
                break;
            }
            case CARPLAY_ONLY: {
                projectionMode += enableCarPlay();
                break;
            }
            case AA_ONLY: {
                projectionMode += enableAndroidAuto();
                break;
            }
            case CARLIFE_ONLY: {
                projectionMode += enableCarLife();
                break;
            }
            case CARLIFE_CARPLAY: {
                projectionMode += enableCarPlay();
                projectionMode += enableCarLife();
                break;
            }
            case CARLIFE_AA: {
                projectionMode += enableAndroidAuto();
                projectionMode += enableCarLife();
                break;
            }
            case CARLIFE_AA_CP: {
                projectionMode += enableAndroidAuto();
                projectionMode += enableCarPlay();
                projectionMode += enableCarLife();
                break;
            }
            default:
                projectionMode += 0;
                break;
        }
        return projectionMode;
    }

    /**
     * Check projection mode only.
     *
     * @return projection mode.
     */
    private int checkProjectionModeOnly(int proxiProjectionMode) {
        int projectionMode = 0;
        if (proxiProjectionMode == 0) {
            LogUtil.info(TAG, "checkProjectionModeOnly projectMode is 0, Only support ipod");
        } else if (proxiProjectionMode == 1) {
            projectionMode += enableAndroidAuto();
            projectionMode += enableCarPlay();
        }
        return projectionMode;
    }

    /**
     * Check Hu mode only.
     *
     * @return projection mode.
     */
    private int checkHuModeOnly() {
        int projectionMode = 0;
        projectionMode += enableAndroidAuto();
        projectionMode += enableCarPlay();
        return projectionMode;
    }

    /**
     * Check country code only.
     *
     * @return projection mode.
     */
    private int checkCountryCodeOnly(int countryCode) {
        int projectionMode = 0;
        if (PROXI_COUNTRY_CODE_CHINA != countryCode) {
            projectionMode += enableAndroidAuto();
        } else {
            projectionMode += enableCarLife();
        }
        projectionMode += enableCarPlay();
        return projectionMode;
    }

    /**
     * Get screen width.
     *
     * @return VehicleMode
     */
    public String getVehicleMode() {
        if (mVehicleInfo != null) {
            String mode = mVehicleInfo.getMode();
            if (mode != null) {
                if (mode.equals(VehicleConst.TORO_226)) {
                    return VehicleConst.TORO_226;
                } else if (mode.equals(VehicleConst.BEV_332)) {
                    return VehicleConst.BEV_332;
                } else if (mode.equals("551/M1")
                    || mode.equals("552/MP")
                    || mode.equals("553/M4")
                    || mode.equals("556/M6")
                    || mode.equals("560/MV")) {
                    return VehicleConst.MX;
                } else if (mode.equals("WL")) {
                    return VehicleConst.WL;
                } else if (mode.equals("521")) {
                    return VehicleConst.RENEGADE_521;
                } else if (mode.equals("356")) {
                    return VehicleConst.TIPO_356;
                } else if (mode.equals("250")) {
                    return VehicleConst.DUCATE_250;
                } else if (mode.equals("363")) {
                    return VehicleConst.ARGOX_363;
                } else if (mode.equals("376")) {
                    return VehicleConst.BUV_376;
                } else if (mode.equals("598")) {
                    return VehicleConst.DUV_598;
                } else if (mode.equals("637")) {
                    return VehicleConst.PROMASTER_637;
                } else if (mode.equals("341")) {
                    return VehicleConst.MOBI_341;
                } else if (mode.equals("2810")) {
                    return VehicleConst.STRADA_SW2_2810;
                } else if (mode.equals("DT")) { // Gen3
                    return VehicleConst.DT;
                } else if (mode.equals("DJ")) { // Gen3
                    return VehicleConst.DJ;
                } else if (mode.equals("D2")) { // Gen3
                    return VehicleConst.D2;
                } else if (mode.equals("DS")) { // Gen3
                    return VehicleConst.DS;
                } else if (mode.equals("RU")) { // Gen3
                    return VehicleConst.RU;
                } else if (mode.equals("DD")) {
                    return VehicleConst.DD;
                } else if (mode.equals("DP")) {
                    return VehicleConst.DP;
                } else if (mode.equals("DF")) {
                    return VehicleConst.DF;
                } else if (mode.equals("DT25")) {
                    return VehicleConst.DT25;
                }
            }
        }
        return VehicleConst.OTHERS;
    }

    /**
     * Check if support UiMode Change.
     */
    public boolean checkSupportUiMode() {
        // CACAQ-19857, all vehicle support THEME_MODE
        boolean ret = true;
        LogUtil.info(TAG, "supported ui mode.");
        /*String mode = getVehicleMode();
        if ((mode == VehicleConst.DT)
            || (mode == VehicleConst.D2)
            || (mode == VehicleConst.DJ)
            || (mode == VehicleConst.DS)
            || (mode == VehicleConst.RU)
            || (mode == VehicleConst.PROMASTER_637)) {
            ret = true;
        }*/
        return ret;
    }

    /**
     * check the car model is M1 and Navi Presense proxi is 1.
     */
    public boolean checkIsM1NaviPresense() {
        if (mVehicleInfo != null) {
            String mode = mVehicleInfo.getMode();
            if (mode != null) {
                if (mode.equals("551/M1") && isNativeNaviPresent()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * check support eap or not.
     */
    public boolean checkIsSupportEap() {
        String strVehicleMode = mVehicleInfo.getMode();
        String strVehicleYear = mVehicleInfo.getYear();
        boolean isM1NaviPresense = checkIsM1NaviPresense();
        if (isM1NaviPresense) {
            ProjectionProperties.getInstance().set(
                VehicleConst.DEBUG_HU_SUPPORT_ROUTE_GUIDANCE, VehicleConst.SUPPORT_ROUTE_GUIDANCE);
        } else {
            ProjectionProperties.getInstance().set(
                VehicleConst.DEBUG_HU_SUPPORT_ROUTE_GUIDANCE, VehicleConst.NOT_SUPPORT_ROUTE_GUIDANCE);
        }

        /**
         * CACSS-11594 Add support EAP for Gen4 Carline.
         * CACAQ-20202 Change EAP defination for HDCC23/DT23/RU23 from SUPPORT to NOT SUPPORT.
         */
        if (((strVehicleMode != null) && ((strVehicleMode.equals(VehicleConst.MX))
            || (strVehicleMode.equals(VehicleConst.WL))))) {
            return true;
        } else if (((strVehicleMode != null) && (strVehicleMode.equals(VehicleConst.ARGOX_363)
            || strVehicleMode.equals(VehicleConst.BUV_376)
            || strVehicleMode.equals(VehicleConst.DUV_598)
            || strVehicleMode.equals(VehicleConst.MOBI_341)
            || strVehicleMode.equals(VehicleConst.STRADA_SW2_2810)))
            || isM1NaviPresense) {
            return true;
        } else if (((strVehicleMode != null) && ((strVehicleMode.equals(VehicleConst.TORO_226))
            || strVehicleMode.equals(VehicleConst.RENEGADE_521)))
            && ((strVehicleYear != null)
            && (Integer.parseInt(strVehicleYear) >= EAP_YEAR_FOR_226MCA_521))) {
            return true;
        }
        return false;
    }

    /**
     * check subscribe left right key.
     */
    public boolean checkSubscribeLeftRightKey() {
        String strVehicleMode = getVehicleMode();
        if ((strVehicleMode != null) && (strVehicleMode.equals(VehicleConst.MX)
            || strVehicleMode.equals(VehicleConst.WL)
            || strVehicleMode.equals(VehicleConst.DUV_598)
            || strVehicleMode.equals(VehicleConst.DT25))) {
            return true;
        }
        return false;
    }

    /**
     * check subscribe TUNE_SCROLL key.
     */
    public boolean checkIsNotSubscribeTuneScrollKey() {
        if (mICanDataGetter == null) {
            LogUtil.info(TAG, "CAN type error");
            return false;
        }
        String strVehicleMode =  mVehicleInfo.getMode();
        if ((strVehicleMode != null) && (strVehicleMode.equals(VehicleConst.VEHICLE_LINE_MODE_363)
                || strVehicleMode.equals(VehicleConst.VEHICLE_LINE_MODE_NAME_376)
                || strVehicleMode.equals(VehicleConst.VEHICLE_LINE_MODE_332)
                || strVehicleMode.equals(VehicleConst.VEHICLE_LINE_MODE_250)
                || strVehicleMode.equals(VehicleConst.VEHICLE_LINE_MODE_M189)
                || strVehicleMode.equals(VehicleConst.VEHICLE_LINE_MODE_M182)
                || strVehicleMode.equals(VehicleConst.VEHICLE_LINE_MODE_M240)
                || strVehicleMode.equals(VehicleConst.VEHICLE_LINE_MODE_356) // TIPO
                || strVehicleMode.equals(VehicleConst.VEHICLE_LINE_MODE_952) // Giulia
                || strVehicleMode.equals(VehicleConst.VEHICLE_LINE_MODE_949) // Stelvio
                || strVehicleMode.equals(VehicleConst.VEHICLE_LINE_MODE_965))) { // AR965
            return true;
        }
        return false;
    }

    /**
     * Get screen width.
     *
     * @return screenWidth
     */
    public int getScreenWidth() {
        if (mContext != null) {
            WindowManager wm = (WindowManager) mContext.getSystemService(Context.WINDOW_SERVICE);
            Display display = wm.getDefaultDisplay();
            DisplayMetrics dm = new DisplayMetrics();
            display.getRealMetrics(dm);
            int screenHeight = dm.heightPixels;
            int screenWidth = dm.widthPixels;
            LogUtil.info(TAG, "getHuMetrics screenHeight: " + screenHeight
                + " screenWidth:" + screenWidth);
            return screenWidth;
        }
        return 0;
    }

    /**
     * CACAQ-9413.
     * Set Steer wheel command type.
     */
    private void setSteeringWheelCommandType(byte commandType) {
        if (commandType == STEERING_WHEEL_COMMAND_TYPE_4) {
            LogUtil.info(TAG, "setSteeringWheelCommandType 14_LIN_button_EMEA");

            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_STEERING_WHEEL_COMMAND_TYPE,
                                     "14_LIN_button_EMEA");
        } else if (commandType == STEERING_WHEEL_COMMAND_TYPE_5) {
            LogUtil.info(TAG, "setSteeringWheelCommandType 14_LIN_button_NAFTA");
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_STEERING_WHEEL_COMMAND_TYPE,
                                     "14_LIN_button_NAFTA");
        }
    }

    /**
     * CACDF-40032/CACAQ-9483/CACAQ-9484/CACAQ-12572.
     * Set vehicle type for gen2.
     */
    private void setVehicleType(String huMode) {
        LogUtil.info(TAG, "getHuMetrics huMode:" + huMode);

        if (huMode != null && (huMode.equals("M1")
            || huMode.equals("MP")
            || huMode.equals("M4")
            || huMode.equals("M6")
            || huMode.equals("MV"))) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "CompassMX");
        } else if (huMode != null && huMode.equals("2261")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "TOROMCA");
        } else if (huMode != null &&  huMode.equals("332")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "500BEV");
        } else if (huMode != null &&  huMode.equals("521")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "Renegade");
        } else if (huMode != null &&  huMode.equals("356")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "Tipo");
        } else if (huMode != null &&  huMode.equals("3410")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "Mobi");
        } else if (huMode != null &&  huMode.equals("WL")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "GCherokee");
        } else if (huMode != null &&  huMode.equals("2810")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "Strada");
        } else if (huMode != null &&  huMode.equals("363")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "ArgoX");
        } else if (huMode != null &&  huMode.equals("250")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "Ducato");
        } else if (huMode != null && huMode.equals("376")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "376");
        } else if (huMode != null && huMode.equals("598")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "598");
        } else if (huMode != null && huMode.equals("637")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "Promaster"); // Gen3
        } else if (huMode != null && (huMode.equals("DT") || huMode.equals("DT25"))) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "RAM1500"); // Gen3
        } else if (huMode != null && huMode.equals("DJ")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "RAM2500"); // Gen3
        } else if (huMode != null && huMode.equals("D2")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "RAM3500"); // Gen3
        } else if (huMode != null && huMode.equals("DS")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "RAM-Classic"); // Gen3
        } else if (huMode != null && huMode.equals("RU")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "Voyage"); // Gen3
        } else if (huMode != null && huMode.equals("952")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "Giulia");
        } else if (huMode != null && huMode.equals("949")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "Stelvio");
        } else if (huMode != null && huMode.equals("M189")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "M189"); // Gen3
        } else if (huMode != null && huMode.equals("M240")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "M240"); // Gen3
        } else if (huMode != null && huMode.equals("M182")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "M182"); // Gen3
        } else if (huMode != null && huMode.equals("965")) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "AR965"); // Gen3
        } else if (huMode != null && (huMode.equals("DD")
            || huMode.equals("DP")
            || huMode.equals("DF"))) {
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_TYPE, "HDCC");
        }
    }

    private void setHuMetrics(String huMode) {
        int screenWidth = getScreenWidth();
        LogUtil.info(TAG, "getHuMetrics screenWidth:" + screenWidth
            + " huMode:" + huMode);

        if (huMode != null && screenWidth == VehicleConst.SCREEN_WIDTH_1024
            && (huMode.equals("DT")
            || huMode.equals("DJ") // Gen3
            || huMode.equals("D2") //Gen3
            || huMode.equals("DS") // Gen3
            || huMode.equals("DD") //Gen3 HDCC
            || huMode.equals("DP") //Gen3 HDCC
            || huMode.equals("DF")
            || huMode.equals("DT25"))) { //Gen5 DT25
            // GEN3 8.4ch
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_GEN3_CP_8_4_INCH_CONFIG, "1");
        }

        if (huMode != null && screenWidth == VehicleConst.SCREEN_WIDTH_1024
            && (huMode.equals("552/MP")
            || huMode.equals("226")
            || huMode.equals("521")
            || huMode.equals("553/M4")
            || huMode.equals("560/MV")
            || huMode.equals("556/M6")
            || huMode.equals("551/M1")
            || huMode.equals("552")
            || huMode.equals("WL") // WL75 and WL74
            || huMode.equals("363")
            || huMode.equals("DT") // Gen3
            || huMode.equals("DJ") // Gen3
            || huMode.equals("D2") //Gen3
            || huMode.equals("DD") //Gen3
            || huMode.equals("DP") //Gen3
            || huMode.equals("DF") //Gen3
            || huMode.equals("516")// Gen3
            || huMode.equals("DT25"))) { //Gen5
            // 8.4ch 1024x768
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_HU_CONFIGURATION, "MP_1024");
        } else if (huMode != null && screenWidth == VehicleConst.SCREEN_WIDTH_1280
            && (huMode.equals("226")
            || huMode.equals("332")
            || huMode.equals("2810")
            || huMode.equals("521")
            || huMode.equals("250")
            || huMode.equals("DS") // Gen3
            || huMode.equals("637") // Gen3
            || huMode.equals("RU"))) { // Gen3
            // 7ch 1280x768
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_HU_CONFIGURATION, "TORO_1280");
        } else if (huMode != null && screenWidth == VehicleConst.SCREEN_WIDTH_1920
            && (huMode.equals("332")
            || huMode.equals("356") //Gen3
            || huMode.equals("516"))) { //Gen3 10.25ch 1920x720
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_HU_CONFIGURATION, "500BEV_1920");
        } else if (huMode != null && screenWidth == VehicleConst.SCREEN_WIDTH_1200
             && huMode.equals("226")) { // 10.1ch 1200x1920
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_HU_CONFIGURATION, "TORO_1200");
        } else if (huMode != null && screenWidth == VehicleConst.SCREEN_WIDTH_1920
            && (huMode.equals("551/M1")
            || huMode.equals("552/MP")
            || huMode.equals("560/MV")
            || huMode.equals("556/M6")
            || huMode.equals("363")
            || huMode.equals("376")
            || huMode.equals("598")
            || huMode.equals("WL"))) { // 10.1ch 1920x1200
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_HU_CONFIGURATION, "MP_1920");
        }
    }

    private void saveVehicleConfigInfo(VehicleConfigManager vcm) {
        LogUtil.info(TAG, "saveVehicleConfigInfo is invoke: " + vcm);
        if (vcm != null) {
            vcm.getByte(VehicleConst.CAN_ARCHI, mCanArchi);
            LogUtil.info(TAG, "Can Archi: " + mCanArchi.value);
            CanDataGetterFactory factory = new CanDataGetterFactory();
            mICanDataGetter = factory.createGetter(mCanArchi.value);

            if (mICanDataGetter == null) {
                LogUtil.info(TAG, "CAN type error");
                return;
            }
            mICanDataGetter.setVehicleConfigManager(vcm);
            if (mCanArchi.value == VehicleConst.CAN_PNET) {
                LogUtil.info(TAG, "saveVehicleConfigInfo Gen3 use default");
                mCpName.value = "Audio Unit";
                mCpHwVersion.value = 0;
                // mAaMake.value = "FCA";
                mHuModel.value = "NR-0CC0R49-T";
                mHuManufacture.value = "Mitsubishi Electric Corporation";
                mVendorId.value = 1747;
                mProductId.value = 24816;
            } else {
                vcm.getString(VehicleConst.CP_NAME, mCpName);
                vcm.getByte(VehicleConst.CP_HW_VERSION, mCpHwVersion);
                vcm.getString(VehicleConst.HU_MODEL, mHuModel);
                vcm.getString(VehicleConst.HU_MANUFACTURE, mHuManufacture);
                vcm.getInt(VehicleConst.VENDOR_ID, mVendorId);
                vcm.getInt(VehicleConst.PRODUCT_ID, mProductId);
            }

            vcm.getString(VehicleConst.AA_MAKE, mAaMake);
            vcm.getByte(VehicleConst.PROXI_MODEL, mModel);
            updateConfig(vcm);
            mModifiedSwVersion = getModifiedSwVersion();
            try {
                LogUtil.info(TAG, "Vehicle Make: " + mAaMake.value);
                LogUtil.info(TAG, "Vehicle Accessory name:" + mCpName.value);
                LogUtil.info(TAG, "Vehicle Hu Make:" + mHuManufacture.value);
                LogUtil.info(TAG, "Vehicle Hu Model:" + mHuModel.value);
                LogUtil.info(TAG, "Vehicle Model:" + mModel.value);
                LogUtil.info(TAG, "Vehicle Display Name:" + DISPLAY_NAME);
                LogUtil.info(TAG, "Vehicle HuSoftwareBuild:" + SOFTWARE_BUILD);
                LogUtil.info(TAG, "Vehicle HuHardwareVersion:" + mCpHwVersion.value);
                LogUtil.info(TAG, "Vehicle Vendor ID:" + mVendorId.value);
                LogUtil.info(TAG, "Vehicle Product ID:" + mProductId.value);
            } catch (Exception ex) {
                if (DEBUG) {
                    ex.printStackTrace();
                }
            }
            if (mICanDataGetter.getAudioRepetiton() == VehicleConst.AUDIO_REPETITION_ABSENT) {
                mIsAudioRepetition = false;
                LogUtil.info(TAG, "Vehicle audio mIsAudioRepetition :" + mIsAudioRepetition);
            } else if (mICanDataGetter.getAudioRepetiton() == VehicleConst.AUDIO_REPETITION_PRESENT) {
                mIsAudioRepetition = true;
                LogUtil.info(TAG, "Vehicle audio mIsAudioRepetition :" + mIsAudioRepetition);
            } else {
                mIsAudioRepetition = false;
            }

            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_NAV_PRESENCE,
                    String.valueOf(mICanDataGetter.getNaviPresence()));
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_MODE, String.valueOf(mModel.value));

            if (mICanDataGetter.getPhoneRepetition() == VehicleConst.PHONE_REPETITION_ABSENT) {
                mIsPhoneRepetition = false;
            } else if (mICanDataGetter.getPhoneRepetition() == VehicleConst.PHONE_REPETITION_PRESENT) {
                mIsPhoneRepetition = true;
            } else {
                mIsPhoneRepetition = false;
            }

            if (mICanDataGetter.getBrowsingRepetiton() == VehicleConst.BROWSING_REPETITION_ABSENT) {
                mIsBrowsingRepetetion = false;
            } else if (mICanDataGetter.getBrowsingRepetiton() == VehicleConst.BROWSING_REPETITION_PRESENT) {
                mIsBrowsingRepetetion = true;
            } else {
                mIsBrowsingRepetetion = false;
            }

            mVehicleInfo.setAccessoryName(mCpName.value);
            mVehicleInfo.setHuSoftwareBuild(SOFTWARE_BUILD);
            mVehicleInfo.setHuSoftwareVersion(mModifiedSwVersion);
            mVehicleInfo.setHuHardwareVersion("3");
            LogUtil.info(TAG, "Always set HW version to: " + mVehicleInfo.getHuHardwareVersion());
            setSteeringWheelCommandType(mICanDataGetter.getSteeringWheelCommandType());
            setHuMetrics(mICanDataGetter.getVehicleLineModel());
            mVehicleInfo.setMode(mICanDataGetter.getVehicleLineModel());
            setVehicleType(mICanDataGetter.getVehicleLineModeName());
            mVehicleInfo.setModeName(mICanDataGetter.getVehicleLineModeName());
            LogUtil.info(TAG, "Translate HU model: " + mVehicleInfo.getMode());

            String vehicleMode = getVehicleMode();

            if (mCanArchi.value == VehicleConst.CAN_PNET
                || (vehicleMode != null
                && vehicleMode.equals(VehicleConst.PROMASTER_637))) {
                mVehicleInfo.setManufacturer(mICanDataGetter.getVehicleBrand());
            } else {
                // CACAQ-6727 Use Uconnect for Vehicle Make
                mVehicleInfo.setManufacturer("Uconnect");
            }

            if (vehicleMode != null
                && (vehicleMode.equals(VehicleConst.MX)
                || vehicleMode.equals(VehicleConst.WL)
                || vehicleMode.equals(VehicleConst.ARGOX_363)
                || vehicleMode.equals(VehicleConst.BUV_376)
                || vehicleMode.equals(VehicleConst.DUV_598)
                || vehicleMode.equals(VehicleConst.DT25))) {
                mIsIgnoreSpeedFailStatus = true;
            } else {
                mIsIgnoreSpeedFailStatus = false;
            }

            LogUtil.info(TAG, "vehicleMode : " + vehicleMode
                + " mIsIgnoreSpeedFailStatus:" + mIsIgnoreSpeedFailStatus);

            mVehicleInfo.setYear(String.valueOf(mICanDataGetter.getModelYear()));
            ProjectionProperties.getInstance().set(VehicleConst.DEBUG_VEHICLE_YEAR, mVehicleInfo.getYear());
            // set CPMode
            mVehicleInfo.setCpMode(mICanDataGetter.getVehicleLineModeName());
            mVehicleInfo.setHuMake(mHuManufacture.value);
            mVehicleInfo.setHuMode(mHuModel.value);
            mVehicleInfo.setDisplayName(DISPLAY_NAME);
            // mVehicleInfo.setSerialNumber(mSerialNumber.value);
            mVehicleInfo.setDriverPosition(mICanDataGetter.getDriverSide());
            mVehicleInfo.setFuelType(mICanDataGetter.getFuelType());
            LogUtil.info(TAG, "Translate fuel type: " + mVehicleInfo.getFuelType());
            mVehicleInfo.setGearBoxType(mICanDataGetter.getGearBoxType());
            if (((mICanDataGetter.getGearBoxType() == VehicleConst.GEAR_BOX_TYPE_MTX
                    || mICanDataGetter.getGearBoxType() == VehicleConst.GEAR_BOX_TYPE_MTA)
                    && !checkSendGearIgnoreGearBoxType())
                    || checkIsNotJudgeGearBoxType()) {
                LogUtil.info(TAG, "Invalid Gear box, set gear to P " + mVehicleGear);
                if (mVehicleGear != VehicleGear.VEHICLE_GEAR_P) {
                    mVehicleGear = VehicleGear.VEHICLE_GEAR_P;
                    onGearChanged();
                    updateVehicleDrivingStatus();
                }
            }
            mVehicleInfo.setVendorId(mVendorId.value);
            mVehicleInfo.setProductId(mProductId.value);

            /**
             * CACSS-11809
             * Get PNET_PROXI_UNIQUE_CORE_STEERING_WHEEL value and save into VehicleInfo
             * when Car line is HDCC/DT.
             */
            if ((mCanArchi.value == VehicleConst.CAN_PNET)
                && (VehicleConst.D2.equals(vehicleMode) || VehicleConst.DD.equals(vehicleMode)
                || VehicleConst.DJ.equals(vehicleMode) || VehicleConst.DP.equals(vehicleMode)
                || VehicleConst.DF.equals(vehicleMode) || VehicleConst.DT.equals(vehicleMode))) {
                int absentOrPresent = mICanDataGetter.getUniqueCoreSteeringWheel();
                LogUtil.info(TAG, "HDCC/DT set UniqueCoreSteeringWheel value into VehicleInfo : "
                    + absentOrPresent);
                mVehicleInfo.setUniqueCoreSteeringWheel(absentOrPresent);
            }

            onVehicleInfoReceived(true, false);
        }
        LogUtil.info(TAG, "saveVehicleConfigInfo mVehicleInfo" + mVehicleInfo);
    }

    /**
     * Get clear audio repetition.
     *
     * @return mIsAudioRepetition true:could send data to IPC false: could not send data to IPC.
     */
    public boolean isClearAudioRepetition() {
        String model = mVehicleInfo.getMode();
        // LogUtil.info(TAG, "isClearAudioRepetition Vehicle model:" + model);
        if ((model != null)
            && (model.equals("WL") || model.equals("551/M1") || model.equals("552/MP")
            || model.equals("553/M4") || model.equals("556/M6") || model.equals("560/MV")
            || model.equals("598") || model.equals("DT25"))) {
            // CACDF-76091, cannot send ClearAudio for WL/MX/598.
            return false;
        }

        return true;
    }

    /**
     * Get if carline is 500bev or Ducato or Tipo.
     *
     * @return true:carline is 500bev or Ducato or Tipo false: not 500bev or Ducato or Tipo.
     */
    public boolean isPhoneInfoRepetitionBevDucatoTipoPromaster() {
        String model = mVehicleInfo.getMode();
        if ((model != null)
                && (model.equals("332") || model.equals("250") || model.equals("356")
                || model.equals("637"))) {
            if (mIsPhoneRepetition) {
                return true;
            }
        }

        return false;
    }

    /**
     * Get Phone information repetition.
     *
     * @return If send phone information to IPC
     *          true:could send data to IPC false: could not send data to IPC.
     */
    public boolean isPhoneInfoRepetition(boolean isVehicleIpcSetupPhoneRepetition) {
        String model = mVehicleInfo.getMode();
        if (model != null) {
            LogUtil.info(TAG, "isPhoneInfoRepetition Vehicle model:" + model
                + " " + mIsPhoneRepetition
                + " " + isVehicleIpcSetupPhoneRepetition);
            if (model.equals("226") || model.equals("2810")
                || model.equals("521") || model.equals("226MCA")
                || model.equals("363") || model.equals("376")
                || model.equals("332") || model.equals("250") || model.equals("356")
                || model.equals("637")) {
                if (mIsPhoneRepetition && isVehicleIpcSetupPhoneRepetition) {
                    return true;
                }
            }

            // CACDF-99052 add D2/DJ/DS/DT/RU model to check the corresponding PROXI is set or not.
            // For D2/DJ/DS, the proxi name is PNET_PROXI_SHOW_PHONE_INFORMATION_IN_CLUSTER_ENABLED.
            // For DT/RU, the proxi name is PNET_PROXI_PHONE_INFORMATION_IN_CLUSTER_ENABLED.
            if (model.equals("WL") || model.equals("551/M1") || model.equals("552/MP")
                || model.equals("553/M4") || model.equals("556/M6") || model.equals("560/MV")
                || model.equals("598") || model.equals("D2") || model.equals("DJ")
                || model.equals("DS") || model.equals("DT") || model.equals("RU")
                || model.equals("DD") || model.equals("DP") || model.equals("DF")
                || model.equals("DT25")) {
                if (mIsPhoneRepetition) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Get Phone status information repetition.
     *
     * @return If send phone status information to IPC
     *          true:could send data to IPC false: could not send data to IPC.
     */
    public boolean isPhoneStatusInfoRepetition() {
        String model = mVehicleInfo.getMode();
        if (model != null) {
            LogUtil.info(TAG, "isPhoneStatusInfoRepetition Vehicle model:" + model
                + " " + mIsPhoneRepetition);
            if (model.equals("332") || model.equals("250") || model.equals("356")
                || model.equals("637")) {
                if (mIsPhoneRepetition) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Get Phone browsing repetition.
     *
     * @return If send phone browing information to IPC
     *          true:could send data to IPC false: could not send data to IPC.
     */
    public boolean isPhoneBrowsingRepetition(boolean isVehicleIpcSetupPhoneRepetition) {
        String model = mVehicleInfo.getMode();
        if (model != null) {
            LogUtil.info(TAG, "isPhoneBrowsingRepetition Vehicle model:" + model
                + " " + mIsPhoneRepetition
                + " " + mIsBrowsingRepetetion
                + " " + isVehicleIpcSetupPhoneRepetition);
            // CACDF-140922 Add 637 support browsing list
            if (model.equals("332") || model.equals("250") || model.equals("356")
                || model.equals("637")) {
                if (mIsPhoneRepetition && mIsBrowsingRepetetion
                    && isVehicleIpcSetupPhoneRepetition) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     *  For 363/376,infocode should be set as clear_navigation when the
     *  "IPC_VEHICLE_SETUP.NavRepetition" CAN signal changes from "Active" to
     *  "Not_Active".
     *
     */
    public boolean isClearNavigationRepetition() {
        String model = mVehicleInfo.getMode();
        if (model != null) {
            LogUtil.info(TAG, "isClearNavigationRepetition Vehicle model:" + model);
            if (model.equals("363") || model.equals("376")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get native navigation present or not.
     */
    public boolean isNativeNaviPresent() {
        if (mICanDataGetter == null) {
            LogUtil.info(TAG, "CAN type error");
            return false;
        }
        if (mNaviPresence == NAVI_PRESENCE_DEFAULT) {
            mNaviPresence = mICanDataGetter.getNaviPresence();
        }
        return mNaviPresence != 0x0;
    }

    /**
     * Get native vr present or not.(TomTom or Alexa)
     */
    public boolean isNativeVrPresent() {
        if (AlexaManager.getInstance().IsAlexaAppInstalled() || isNativeNaviPresent()) {
            LogUtil.info(TAG, "isNativeVrPresent native vr true");
            return true;
        }
        return false;
    }

    /**
     * CACSS-11809. Get PNET_PROXI_UNIQUE_CORE_STEERING_WHEEL is Present or Absent.
     *
     * @retval Absent : 0x00, Present : 0x01.
     *
     * @calledBy HardKeyManager.subscribeSmartProjectionKeys().
     */
    public int getUniqueCoreSteeringWheelStatus() {
        int absentOrPresent = mVehicleInfo.getUniqueCoreSteeringWheel();
        LogUtil.info(TAG, "getUniqueCoreSteeringWheelStatus called, absentOrPresent = "
            + absentOrPresent);
        return absentOrPresent;
    }

    private Handler mHandler = new Handler() {

        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case BIND_SERVICE:
                    if (mCpuComManager == null) {
                        VehicleDataProvider.this.getVcpuBinder(true);
                    }
                    if (mVehicleConfigManager == null) {
                        IBinder binder = getBinder(Const.VEHICLE_CONFIG_READER_SERVICE);
                        if (DEBUG) {
                            LogUtil.info(TAG, "VehicleConfigServiceReader iBinder : " + binder);
                        }
                        if (binder != null) {
                            VehicleConfigManager.setReaderBinder(binder);
                            mVehicleConfigManager = VehicleConfigManager.getInstance();
                            saveVehicleConfigInfo(mVehicleConfigManager);
                        }
                    }

                    if (mCpuComManager == null || mVehicleConfigManager == null) {
                        if (DEBUG) {
                            LogUtil.info(TAG, "Retry bind service");
                        }
                        mHandler.sendEmptyMessageDelayed(BIND_SERVICE, RETRY_TIME);
                    }
                    break;
                case BIND_SERVICE_STR:
                    VehicleDataProvider.this.getVcpuBinder(false);
                    if (mCpuComManager == null && mHandler != null) {
                        if (DEBUG) {
                            LogUtil.info(TAG, "Retry bind service when STR");
                        }
                        mHandler.sendEmptyMessageDelayed(BIND_SERVICE_STR, RETRY_TIME);
                    }
                    break;
                default:
                    break;
            }
        }

    };

    /**
     * Get vcpu binder.
     */
    private void getVcpuBinder(boolean isNeedSubscribe) {
        LogUtil.info(TAG, "getVcpuBinder mCpuComManager : " + mCpuComManager);
        if (mCpuComManager == null) {
            IBinder binder = getBinder(Const.CPU_COM_SERVICE);
            if (DEBUG) {
                LogUtil.info(TAG, "CpuComService iBinder : " + binder);
            }
            if (binder != null) {
                CpuComManager.setBinder(binder);
                mCpuComManager = CpuComManager.getInstance();
                registerVcpuManager(isNeedSubscribe);
            }
        } else {
            registerVcpuManager(isNeedSubscribe);
        }
    }

    /**
     * register Vcpu Manager and sent cmd.
     */
    private void registerVcpuManager(boolean isNeedSubscribe) {
        LogUtil.info(TAG, "registerVcpuManager mCpuComManager : " + mCpuComManager);
        LogUtil.info(TAG, "registerVcpuManager isNeedSubscribe : " + isNeedSubscribe);
        if (mCommand == null) {
            LogUtil.info(TAG, "registerVcpuManager mCommand is null");
            return;
        }
        if (mCpuComManager != null) {
            for (int i = 0; i < VehicleConst.SUBSCRIBE_SUBCMD.length; i++) {
                CpuCommand command = new CpuCommand();
                command.cmd = VehicleConst.VEHICLE_CMD;
                command.subCmd = VehicleConst.SUBSCRIBE_SUBCMD[i];
                LogUtil.info(TAG, "registerVcpuManager command.cmd:"
                        + command.cmd + "command.subCmd:" + command.subCmd);
                mCommand.add(command);
            }

            CpuCommand command = new CpuCommand();
            command.cmd = VehicleConst.INTERACTION_CMD;
            command.subCmd = VehicleConst.INTERACTION_SUBCMD;
            mCommand.add(command);

            command = new CpuCommand();
            command.cmd = VehicleConst.INTERACTION_CMD;
            command.subCmd = VehicleConst.BH_BCM2_STATUS_NOTIFY;
            mCommand.add(command);

            command = new CpuCommand();
            command.cmd = VehicleConst.MIC_MUTE_HWKEY_MAP_CMD;
            command.subCmd = VehicleConst.MIC_MUTE_HWKEY_MAP_SUBCMD;
            mCommand.add(command);

            CpuCommand engCmd = new CpuCommand();
            engCmd.cmd = VehicleConst.ENGINEERING_MODE_CMD;
            engCmd.subCmd = VehicleConst.ENGINEERING_MODE_RESPONSE_SUBCMD;
            engCmd.data = new byte[VehicleConst.ENGINEERING_MODE_ID_LENGTH];
            if (engCmd.data != null) {
                engCmd.data[0] = VehicleConst.ENGINEERING_MODE_ID_SERIAL_HIGH;
                engCmd.data[1] = VehicleConst.ENGINEERING_MODE_ID_SERIAL_LOW;
            }
            mCommand.add(engCmd);
            try {
                if (mCpuComManager != null && mCommand != null) {
                    if (isNeedSubscribe) {
                        LogUtil.info(TAG, "registerVcpuManager subscribeListCB cpuCom service ");
                        mCpuComManager.subscribeListCB(
                                mCommand, mCpuComServiceListener);
                    }
                    mCpuComManager.sendCmd(requestCmd(VehicleConst.VEHICLE_CMD,
                            VehicleConst.REQUEST_ODOMETER_SUBCMD));
                    mCpuComManager.sendCmd(requestCmd(VehicleConst.VEHICLE_CMD,
                            VehicleConst.REQUEST_FUELDATA_SUBCMD));
                    mCpuComManager.sendCmd(requestCmd(VehicleConst.VEHICLE_CMD,
                            VehicleConst.REQUEST_PARKING_SUBCMD));
                    mCpuComManager.sendCmd(requestCmd(VehicleConst.VEHICLE_CMD,
                            VehicleConst.REQUEST_NIGHTMODE_SUBCMD));
                    mCpuComManager.sendCmd(requestCmd(VehicleConst.VEHICLE_CMD,
                            VehicleConst.REQUEST_GEAR_SUBCMD));
                    mCpuComManager.sendCmd(requestCmd(VehicleConst.VEHICLE_CMD,
                            VehicleConst.REQUEST_REVERSE_GEAR_STATUS));
                    mCpuComManager.sendCmd(requestCmd(VehicleConst.VEHICLE_CMD,
                            VehicleConst.VEHICLE_DOOR_REQUEST));
                    mCpuComManager.sendCmd(requestCmd(VehicleConst.VEHICLE_CMD,
                            VehicleConst.VEHICLE_FUELTYPE_REQUEST));
                    // mCpuComManager.sendCmd(requestCmd(VehicleConst.VEHICLE_CMD,
                    //         VehicleConst.VEHICLE_TIRE_PRESSURE_REQUEST));
                    mCpuComManager.sendCmd(requestCmd(VehicleConst.INTERACTION_CMD,
                            VehicleConst.REQUEST_INTERACTION_SUBCMD));
                    mCpuComManager.sendCmd(requestCmd(VehicleConst.INTERACTION_CMD,
                            VehicleConst.BH_BCM2_STATUS_REQUEST));
                    // mCpuComManager.sendCmd(requestCmd(VehicleConst.MIC_MUTE_HWKEY_MAP_REQUEST_CMD,
                    //         VehicleConst.MIC_MUTE_HWKEY_MAP_REQUEST_SUBCMD));
                    // mCpuComManager.sendCmd(requestCmd(VehicleConst.VEHICLE_IPC_SETUP_PHONE_AUDIO_REPETITION_CMD,
                    //         VehicleConst.VEHICLE_IPC_SETUP_PHONE_AUDIO_REPETITION_REQUEST));
                    engCmd.subCmd = VehicleConst.ENGINEERING_MODE_REQUEST_SUBCMD;
                    mCpuComManager.sendCmd(engCmd);
                }
            } catch (Exception ex) {
                if (DEBUG) {
                    LogUtil.info(TAG, "CpuComManager subscribe fail!");
                    ex.printStackTrace();
                }
            }

        }
    }

    /**
     * unregister Vcpu Manager Listener.
     */
    private void unRegisterVcpuManager() {
        if (mCpuComManager != null && mCommand != null) {
            mCpuComManager.unsubscribeListCB(mCommand, mCpuComServiceListener);
        }
    }

    /**
     * Reinit Vcpu when sytem str.
     */
    public void reInitVcpu() {
        LogUtil.info(TAG, "reInitVcpu is invoke!");
        if (mHandler != null) {
            mHandler.sendEmptyMessage(BIND_SERVICE_STR);
        }
    }

    /**
     * deinit vehicle data provider.
     */
    public void deinit() {
        LogUtil.info(TAG, "deinit");
        unRegisterVcpuManager();
        unregisterSensorListener();
        LocationManager locationManager = (LocationManager) mContext.getSystemService(
            Context.LOCATION_SERVICE);

        if (locationManager != null) {
            locationManager.removeGpsStatusListener(VehicleDataProvider.this);
        }
    }

    private CpuCommand requestCmd(int cmd,int subcmd) {
        CpuCommand command = new CpuCommand();
        command.cmd = cmd;
        command.subCmd = subcmd;
        return command;
    }

    /**
     * Recieve Command Callback Listener.
     */
    private ICpuComServiceListener.Stub mCpuComServiceListener = new ICpuComServiceListener.Stub() {
        @Override
        public void onReceiveCmd(CpuCommand command) {
            if (DEBUG) {
                LogUtil.info(TAG, "CpuCommand onReceiveCmd command.cmd:"
                        + command.cmd + "command.subCmd:" + command.subCmd);
            }
            synchronized (this) {
                if (command.cmd == VehicleConst.INTERACTION_CMD) {
                    if (DEBUG) {
                        LogUtil.info(TAG, "command.subCmd:" + command.subCmd);
                    }
                    switch (command.subCmd) {
                        case VehicleConst.INTERACTION_SUBCMD:
                            if (mDebugVcpu) {
                                LogUtil.debug(TAG, "VCPU ignition data: "
                                    + Arrays.toString(command.data));
                            }
                            mIngitionStatus = calculateIgnition(command.data);
                            LogUtil.debug(TAG, "mIngitionStatus changes to " + mIngitionStatus);
                            break;
                        case VehicleConst.BH_BCM2_STATUS_NOTIFY:
                            if (mDebugVcpu) {
                                LogUtil.debug(TAG, "BCM2 data: " + Arrays.toString(command.data));
                            }
                            if (command.data[POS_6] == 1) {
                                mCelsiusTemper = 0;
                                return;
                            }
                            try {
                                mCelsiusTemper = new BigDecimal(String.valueOf(
                                        ((command.data[POS_2] & FFH) << ONE_BYTE)
                                        | (command.data[POS_3] & FFH)))
                                    .multiply(new BigDecimal(
                                        String.valueOf(TEMPERATURE_CONVERT_VALUE)))
                                    .add(new BigDecimal(String.valueOf(TEMPERATURE_BASE_VALUE)))
                                    .floatValue();
                            } catch (NumberFormatException ex) {
                                LogUtil.info(TAG, "BCM2 exception:" + ex);
                            } catch (ArithmeticException ariEx) {
                                LogUtil.info(TAG, "BCM2 exception:" + ariEx);
                            }
                            if (mCelsiusTemper < TEMPERATURE_MIN_VALUE) {
                                mCelsiusTemper = TEMPERATURE_MIN_VALUE;
                            } else if (mCelsiusTemper > TEMPERATURE_MAX_VALUE) {
                                mCelsiusTemper = TEMPERATURE_MAX_VALUE;
                            }
                            break;
                        default:
                            break;
                    }
                } else if (command.cmd == VehicleConst.VEHICLE_CMD) {
                    if (DEBUG) {
                        LogUtil.info(TAG, "command.subCmd:" + command.subCmd);
                    }
                    switch (command.subCmd) {
                        case VehicleConst.VEHICLE_SPEED_SUBCMD:
                            if (mDebugVcpu) {
                                LogUtil.debug(TAG, "VCPU car speed data: "
                                    + Arrays.toString(command.data));
                            }
                            if (mIngitionStatus == VehicleConst.IGNITION_OFF
                                    || mIngitionStatus == VehicleConst.IGNITION_PRE_OFF) {
                                if (mDebugVcpu) {
                                    LogUtil.debug(TAG, "Vehicle speed ignition conditions: "
                                            + "Ignition Off or Ignition Pre Off,invalid signal.");
                                }
                                return;
                            } else {
                                /*
                                if (command.data[POS_3] == 0x00) {
                                    mSpeed = calculateSpeed(command.data);
                                } else {
                                    return;
                                }
                                */
                                // CACDF-46426/CACDF-46589 the data 4bit shall ignore.
                                String vehicleMode = getVehicleMode();
                                if (mIsIgnoreSpeedFailStatus) {
                                    if (mDebugVcpu) {
                                        LogUtil.debug(TAG, "vehicleMode is : " + vehicleMode
                                            + " ignore the speed fail status");
                                    }
                                } else {
                                    if (command.data[POS_3] == 0x01) {
                                        return;
                                    }
                                }
                                mSpeed = calculateSpeed(command.data);
                            }
                            if (mDebugVcpu) {
                                LogUtil.info(TAG, "onReceiveCmd mSpeed :" + mSpeed);
                            }
                            updateVehicleDrivingStatus();
                            break;
                        case VehicleConst.VEHICLE_ENGINE_SPEED_SUBCMD:
                            if (mDebugVcpu) {
                                LogUtil.debug(TAG, "VCPU engine speed data: "
                                    + Arrays.toString(command.data));
                            }
                            if (mIngitionStatus == VehicleConst.IGNITION_OFF
                                    || mIngitionStatus == VehicleConst.IGNITION_PRE_OFF) {
                                if (mDebugVcpu) {
                                    LogUtil.debug(TAG, "Engine speed ignition conditions: "
                                            + "Ignition Off or Ignition Pre Off,invalid signal.");
                                }
                                return;
                            } else {
                                if (command.data[POS_2] == 0x00) {
                                    mEngineSpeed = calculateEngineSpeed(command.data);
                                } else {
                                    return;
                                }
                            }
                            if (mDebugVcpu) {
                                LogUtil.info(TAG, "onReceiveCmd mEngineSpeed :" + mEngineSpeed);
                            }
                            break;
                        case VehicleConst.VEHICLE_ODOMETER_SUBCMD:
                            if (mDebugVcpu) {
                                LogUtil.debug(TAG, "VCPU odometer data: "
                                    + Arrays.toString(command.data));
                            }
                            int odometer = calculateOdometer(command.data);
                            if (mDebugVcpu) {
                                LogUtil.debug(TAG, "onReceiveCmd mOdometer :" + mOdometer);
                            }
                            if (mOdometer != odometer) {
                                mOdometer = odometer;
                                onOdometerChanged();
                            }
                            break;
                        case VehicleConst.VEHICLE_FUELDATA_SUBCMD:
                            if (mDebugVcpu) {
                                LogUtil.debug(TAG, "VCPU fuel data: "
                                    + Arrays.toString(command.data));
                            }
                            if (command.data[POS_2] == 0x01) {
                                return;
                            }
                            int fuelStatus = calculateFuelStatus(command.data);
                            if (mDebugVcpu) {
                                LogUtil.debug(TAG, "onReceiveCmd fuelStatus :" + fuelStatus);
                            }
                            if (fuelStatus < 0) {
                                LogUtil.debug(TAG, "fuelStatus is less than 0, make it 0 "
                                    + fuelStatus);
                                fuelStatus = 0;
                            } else if (fuelStatus > VehicleFuelData.MAX_FUEL_STATUS_VALUE) {
                                LogUtil.debug(TAG, "fuelStatus is bigger than 100, make it 100 "
                                    + fuelStatus);
                                fuelStatus = VehicleFuelData.MAX_FUEL_STATUS_VALUE;
                            }
                            VehicleFuelData fuelData = new VehicleFuelData();
                            fuelData.setFuelStatus(fuelStatus);
                            if (command.data[POS_1] == 0x01) {
                                if (DEBUG) {
                                    LogUtil.info(TAG, "onReceiveCmd LowfuelStatus true");
                                }
                                fuelData.setLowFuelStatus(true);
                            } else {
                                if (DEBUG) {
                                    LogUtil.info(TAG, "onReceiveCmd LowfuelStatus false");
                                }
                                fuelData.setLowFuelStatus(false);
                            }
                            if (fuelStatus <= 0) {
                                fuelData.setLowFuelStatus(true);
                            } else if (fuelStatus >= VehicleFuelData.MAX_FUEL_STATUS_VALUE) {
                                fuelData.setLowFuelStatus(false);
                            }
                            if (!mVehicleFuelData.equals(fuelData)) {
                                mVehicleFuelData.setFuelData(fuelData);
                                onFuelStatusChanged();
                            }
                            break;
                        case VehicleConst.VEHICLE_PARKING_SUBCMD:
                            if (mDebugVcpu) {
                                LogUtil.debug(TAG, "VCPU parking break data: "
                                    + Arrays.toString(command.data));
                            }
                            boolean parkingBreak = true;
                            if (command.data[POS_0] == 0x01) {
                                parkingBreak = true;
                                if (DEBUG) {
                                    LogUtil.info(TAG, "onReceiveCmd mIsParkingBreak true");
                                }
                            } else {
                                parkingBreak = false;
                                if (DEBUG) {
                                    LogUtil.info(TAG, "onReceiveCmd mIsParkingBreak false");
                                }
                            }
                            LogUtil.debug(TAG, "parkingBreak changes to " + parkingBreak);
                            if (mIsParkingBreak != parkingBreak) {
                                LogUtil.debug(TAG, "mIsParkingBreak changes to " + parkingBreak);
                                mIsParkingBreak = parkingBreak;
                                onParkingBreakChanged();
                                updateVehicleDrivingStatus();
                            }
                            break;
                        case VehicleConst.VEHICLE_NIGHTMODE_SUBCMD:
                            if (mDebugVcpu) {
                                LogUtil.debug(TAG, "VCPU night mode data: "
                                    + Arrays.toString(command.data));
                            }
                            boolean nightMode = false;
                            if (command.data[POS_0] == 0x01) {
                                if (DEBUG) {
                                    LogUtil.info(TAG, "onReceiveCmd mIsNightMode false");
                                }
                                nightMode = true;
                            } else {
                                if (DEBUG) {
                                    LogUtil.info(TAG, "onReceiveCmd mIsNightMode true");
                                }
                                nightMode = false;
                            }
                            LogUtil.debug(TAG, "mIsNightMode changes to " + nightMode);
                            if (mIsNightMode != nightMode) {
                                mIsNightMode = nightMode;
                                onNightModeChanged();
                            }
                            break;
                        case VehicleConst.VEHICLE_REVERSE_GEAR_STATUS_SUBCMD:
                            if (mDebugVcpu) {
                                LogUtil.debug(TAG, "VCPU reverse gear status data: "
                                    + Arrays.toString(command.data));
                            }
                            if (mVehicleInfo != null) {
                                boolean reverseStatus = false;
                                if (mVehicleInfo.getGearBoxType() == VehicleConst.GEAR_BOX_TYPE_MTX
                                        || mVehicleInfo.getGearBoxType()
                                        == VehicleConst.GEAR_BOX_TYPE_MTA
                                        || checkIsNotJudgeGearBoxType()
                                        || checkIsUpdateDrivingStatusCarlines()
                                        || checkIsUseReverseGearSts()) {
                                    if (command.data[POS_0] == VehicleConst.REVERSE_INSERTED) {
                                        reverseStatus = true;
                                    } else {
                                        reverseStatus = false;
                                    }
                                } else {
                                    reverseStatus = false;
                                }
                                if (mIsReverseStatus != reverseStatus) {
                                    mIsReverseStatus = reverseStatus;
                                    LogUtil.debug(TAG, "mIsReverseStatus changes to " + mIsReverseStatus);
                                    updateVehicleDrivingStatus();
                                    updateReverseStatus();
                                }
                            }
                            break;
                        case VehicleConst.VEHICLE_GEAR_SUBCMD:
                            if (checkIsUseReverseGearSts()) {
                                LogUtil.info(TAG, "It's target carline (250MCA),There is no need to receive this notice");
                                return;
                            }
                            if (mDebugVcpu) {
                                LogUtil.debug(TAG, "VCPU gear data: "
                                        + Arrays.toString(command.data));
                            }
                            if (mVehicleInfo != null) {
                                if (((mVehicleInfo.getGearBoxType() == VehicleConst.GEAR_BOX_TYPE_MTX
                                        || mVehicleInfo.getGearBoxType() == VehicleConst.GEAR_BOX_TYPE_MTA)
                                        && !checkSendGearIgnoreGearBoxType())
                                        || checkIsNotJudgeGearBoxType()) {
                                    LogUtil.info(TAG, "Gear_box_type ("
                                            + mVehicleInfo.getGearBoxType()
                                            + ") invalid, set gear to P");
                                    if (mVehicleGear != VehicleGear.VEHICLE_GEAR_P) {
                                        mVehicleGear = VehicleGear.VEHICLE_GEAR_P;
                                        onGearChanged();
                                        updateVehicleDrivingStatus();
                                    }
                                    return;
                                } else {
                                    if (mIngitionStatus == VehicleConst.IGNITION_OFF
                                            || mIngitionStatus == VehicleConst.IGNITION_PRE_OFF) {
                                        LogUtil.info(TAG, "Change gear in IGN OFF, set it to P");
                                        if (mVehicleGear != VehicleGear.VEHICLE_GEAR_P) {
                                            mVehicleGear = VehicleGear.VEHICLE_GEAR_P;
                                            onGearChanged();
                                            updateVehicleDrivingStatus();
                                        }
                                        return;
                                    }
                                }
                            } else {
                                LogUtil.info(TAG, "Invalid vehicle info, set gear to P");
                                if (mVehicleGear != VehicleGear.VEHICLE_GEAR_P) {
                                    mVehicleGear = VehicleGear.VEHICLE_GEAR_P;
                                    onGearChanged();
                                    updateVehicleDrivingStatus();
                                }
                                return;
                            }
                            int gear = calculateGearLevel(command.data);
                            VehicleGear currentGear = VehicleGear.VEHICLE_GEAR_P;
                            if (checkSendGearIgnoreGearBoxType()) {
                                switch (gear) {
                                    case VehicleConst.PNET_VEHICLE_GEAR_VALUE_P:
                                        currentGear = VehicleGear.VEHICLE_GEAR_P;
                                        break;
                                    case VehicleConst.PNET_VEHICLE_GEAR_VALUE_R:
                                        currentGear = VehicleGear.VEHICLE_GEAR_R;
                                        break;
                                    case VehicleConst.PNET_VEHICLE_GEAR_VALUE_N:
                                        currentGear = VehicleGear.VEHICLE_GEAR_N;
                                        break;
                                    case VehicleConst.PNET_VEHICLE_GEAR_VALUE_D:
                                        currentGear = VehicleGear.VEHICLE_GEAR_D;
                                        break;
                                    case VehicleConst.PNET_VEHICLE_GEAR_VALUE_NOT_R:
                                        currentGear = VehicleGear.VEHICLE_GEAR_P;
                                        break;
                                    case VehicleConst.PNET_VEHICLE_GEAR_VALUE_SNA:
                                        return;
                                    default:
                                        break;
                                }
                            } else {
                                switch (gear) {
                                    case VehicleConst.VEHICLE_GEAR_VALUE_AVAIABLE:
                                        currentGear = VehicleGear.VEHICLE_GEAR_AVAIABLE;
                                        break;
                                    case VehicleConst.VEHICLE_GEAR_VALUE_P:
                                        currentGear = VehicleGear.VEHICLE_GEAR_P;
                                        break;
                                    case VehicleConst.VEHICLE_GEAR_VALUE_R:
                                        currentGear = VehicleGear.VEHICLE_GEAR_R;
                                        break;
                                    case VehicleConst.VEHICLE_GEAR_VALUE_N:
                                        currentGear = VehicleGear.VEHICLE_GEAR_N;
                                        break;
                                    case VehicleConst.VEHICLE_GEAR_VALUE_D:
                                        currentGear = VehicleGear.VEHICLE_GEAR_D;
                                        break;
                                    case VehicleConst.VEHICLE_GEAR_VALUE_L:
                                        currentGear = VehicleGear.VEHICLE_GEAR_L;
                                        break;
                                    case VehicleConst.VEHICLE_GEAR_VALUE_TIP_AUTOSTICK:
                                        currentGear = VehicleGear.VEHICLE_GEAR_TIP_AUTOSTICK;
                                        break;
                                    case VehicleConst.VEHICLE_GEAR_VALUE_PLUS:
                                        currentGear = VehicleGear.VEHICLE_GEAR_PLUS;
                                        break;
                                    case VehicleConst.VEHICLE_GEAR_VALUE_MINUS:
                                        currentGear = VehicleGear.VEHICLE_GEAR_MINUS;
                                        break;
                                    case VehicleConst.VEHICLE_GEAR_VALUE_SPORT:
                                        currentGear = VehicleGear.VEHICLE_GEAR_SPORT;
                                        break;
                                    default:
                                        break;
                                }
                            }
                            LogUtil.debug(TAG, "mVehicleGear changes to " + currentGear
                                    + "(" + gear + ")");
                            if (mVehicleGear != currentGear) {
                                mVehicleGear = currentGear;
                                onGearChanged();
                                updateVehicleDrivingStatus();
                            }
                            break;
                        case VehicleConst.VEHICLE_DOOR_NOTIFY:
                            if (mDebugVcpu) {
                                LogUtil.debug(TAG, "VCPU door data: "
                                    + Arrays.toString(command.data));
                            }
                            if (mDoorStatus != null) {
                                mDoorStatus[POS_0] = command.data[POS_0] == 0x01 ? true : false;
                                mDoorStatus[POS_1] = command.data[POS_1] == 0x01 ? true : false;
                            }
                            onDoorStatusChanged();
                            break;
                        case VehicleConst.VEHICLE_TIRE_PRESSURE_NOTIFY:
                            if (mDebugVcpu) {
                                LogUtil.debug(TAG, "VCPU tyre data: "
                                    + Arrays.toString(command.data));
                            }
                            /*
                            if (mTyreStatus != null) {
                                mTyreStatus[POS_0] = command.data[POS_0] != (byte)0xFF
                                    ? (command.data[POS_0] * 10.0f) : 100.0f;
                                mTyreStatus[POS_3] = command.data[POS_3] != (byte)0xFF
                                    ? (command.data[POS_3] * 10.0f) : 100.0f;
                                mTyreStatus[POS_2] = command.data[POS_2] != (byte)0xFF
                                    ? (command.data[POS_2] * 10.0f) : 100.0f;
                                mTyreStatus[POS_1] = command.data[POS_1] != (byte)0xFF
                                    ? (command.data[POS_1] * 10.0f) : 100.0f;
                            }
                            */
                            onTyreStatusChanged();
                            break;
                        case VehicleConst.VEHICLE_FUELTYPE_NOTIFY:
                            if (mDebugVcpu) {
                                LogUtil.debug(TAG, "VCPU FuelType data: "
                                        + Arrays.toString(command.data));
                            }
                            int fuelType = calculateFuelType(command.data);
                            LogUtil.info(TAG, "FuelType value: " + fuelType);
                            if (fuelType == VehicleConst.VEHICLE_FUELTYPE_UNLEDED) {
                                mFuelType = VehicleFuelType.FUEL_TYPE_GASOLINE;
                            } else if (fuelType == VehicleConst.VEHICLE_FUELTYPE_DIESEL) {
                                mFuelType = VehicleFuelType.FUEL_TYPE_DIESEL;
                            } else if (fuelType == VehicleConst.VEHICLE_FUELTYPE_FLEX) {
                                mFuelType = VehicleFuelType.FUEL_TYPE_FLEX;
                            } else if (fuelType == VehicleConst.VEHICLE_FUELTYPE_CNG) {
                                mFuelType = VehicleFuelType.FUEL_TYPE_CNG;
                            } else if (fuelType == VehicleConst.VEHICLE_FUELTYPE_SNA) {
                                mFuelType = VehicleFuelType.FUEL_TYPE_OTHER;
                            } else {
                                mFuelType = VehicleFuelType.FUEL_TYPE_OTHER;
                            }
                            break;
                        default:
                            break;
                    }
                } else if (command.cmd == VehicleConst.ENGINEERING_MODE_CMD) {
                    // LogUtil.debug(TAG, "Get Engineering Mode cmd, subcmd is " + command.subCmd);
                    if (command.subCmd == VehicleConst.ENGINEERING_MODE_RESPONSE_SUBCMD) {
                        //LogUtil.debug(TAG,
                        //    "Get Engineering Mode sub cmd, data is: "
                        //    + Arrays.toString(command.data));
                        if (command.data != null) {
                            // LogUtil.debug(TAG, "Get Engineering mode data length is "
                            //     + command.data.length);
                            if (command.data.length
                                >= VehicleConst.ENGINEERING_MODE_MIN_SERIAL_LENGTH) {
                                // LogUtil.debug(TAG, "Get Engineering mode ID is 0x"
                                //     + command.data[0] + command.data[1]);
                                if (command.data[0]
                                    == VehicleConst.ENGINEERING_MODE_ID_SERIAL_HIGH
                                    && command.data[1]
                                    == VehicleConst.ENGINEERING_MODE_ID_SERIAL_LOW) {
                                    // LogUtil.debug(TAG, "Get serial number length is "
                                    //     + command.data[2]);
                                    LogUtil.debug(TAG,
                                        "Get Engineering Mode sub cmd, data is: "
                                        + Arrays.toString(command.data));
                                    int length = command.data[2];

                                    int start = VehicleConst.ENGINEERING_MODE_MIN_SERIAL_LENGTH;
                                    if (command.data[VehicleConst.ENGINEERING_MODE_MIN_SERIAL_LENGTH] == 0) {
                                        StringBuffer serialNoBuffer = new StringBuffer();
                                        for (int index = start; index < (start + length); index++) {
                                            serialNoBuffer.append(command.data[index]);
                                        }
                                        String serialNo = serialNoBuffer.toString();
                                        LogUtil.debug(TAG, "Get HU serial number 0: " + serialNo);
                                        mVehicleInfo.setSerialNumber(serialNo);
                                    } else {
                                        int tmpIndex = 0;
                                        byte[] tmpData = new byte[length];
                                        for (int index = start; index < (start + length); index++) {
                                            if (command.data[index] != 0) {
                                                tmpData[tmpIndex] = command.data[index];
                                                tmpIndex++;
                                            }
                                        }
                                        String serialNo = new String(tmpData, 0, tmpIndex);
                                        LogUtil.debug(TAG, "Get HU serial number: " + serialNo);
                                        mVehicleInfo.setSerialNumber(serialNo);
                                    }

                                    // 0324:in heli machine:[0, 2, 0, 15, 0, 0,...]
                                    if (length == 0) {
                                        String serialNo = new String("000000000000000");
                                        LogUtil.debug(TAG, "Get HU serialNumber len0:" + serialNo);
                                        mVehicleInfo.setSerialNumber(serialNo);
                                    }

                                    onVehicleInfoReceived(false, true);
                                }
                            }
                        }
                    }
                } else if (command.cmd == VehicleConst.MIC_MUTE_HWKEY_MAP_CMD) {
                    if (command.subCmd == VehicleConst.MIC_MUTE_HWKEY_MAP_SUBCMD) {
                        // 0:Not pressed
                        // 1:Pressed
                        if ((command.data[0] & HW_KEY_MIC_MUTE_PRESSED)
                            == HW_KEY_MIC_MUTE_PRESSED) {
                            mHwMicMuteKeyPressed = true;
                            onMicMuteHwKeyChanged(true);
                            LogUtil.debug(TAG, "This is ICS mute button");
                        } else {
                            if (mHwMicMuteKeyPressed) {
                                onMicMuteHwKeyChanged(false);
                                mHwMicMuteKeyPressed = false;
                            }
                        }
                        // 0:Not pressed
                        // 1:Pressed
                        // 2:reserve
                        // 3:SNA(Signal not available)
                        // only need process 0 and 1
                        if ((command.data[SWC_KEY_MIC_MUTE_DATA]
                            & SWC_KEY_MIC_MUTE_DATA_MUSK)
                            == SWC_KEY_MIC_MUTE_PRESSED) {
                            mSwcMicMuteKeyPressed = true;
                            onMicMuteHwKeyChanged(true);
                            LogUtil.debug(TAG, "This is steering mute button");
                        } else if ((command.data[SWC_KEY_MIC_MUTE_DATA]
                            & SWC_KEY_MIC_MUTE_DATA_MUSK)
                            == 0) {
                            if (mSwcMicMuteKeyPressed) {
                                onMicMuteHwKeyChanged(false);
                                mSwcMicMuteKeyPressed = false;
                            }
                        }
                        // 0:Not pressed
                        // 1:Pressed
                        // 2:reserve
                        // 3:SNA(Signal not available)
                        // only need process 0 and 1
                        if ((command.data[SWC_KEY_VOICE_RECOGNITION_DATA]
                            & SWC_KEY_VOICE_RECOGNITION_DATA_MUSK)
                            == SWC_KEY_VOICE_RECOGNITION_PRESSED) {
                            mVrKeyPressed = true;
                            onVrHwKeyChanged(true);
                            LogUtil.debug(TAG, "This is steering vr button");
                        } else if ((command.data[SWC_KEY_VOICE_RECOGNITION_DATA]
                            & SWC_KEY_VOICE_RECOGNITION_DATA_MUSK)
                            == 0) {
                            if (mVrKeyPressed) {
                                LogUtil.debug(TAG, "release steering vr button");
                                onVrHwKeyChanged(false);
                                mVrKeyPressed = false;
                            } else {
                                LogUtil.debug(TAG, "release steering vr button without press");
                            }
                        }

                        if ((command.data[SWC_KEY_PHONE_ANSWER_DATA]
                                & SWC_KEY_PHONE_ANSWER_DATA_MUSK)
                                == SWC_KEY_PHONE_ANSWER_PRESSED) {
                            mPhoneAnswerKeyPressed = true;
                            onPickUpHwKeyChanged(true);
                            LogUtil.debug(TAG, "Pressed phone_answer button");
                        } else if ((command.data[SWC_KEY_PHONE_ANSWER_DATA]
                                & SWC_KEY_PHONE_ANSWER_DATA_MUSK)
                                == 0) {
                            if (mPhoneAnswerKeyPressed) {
                                LogUtil.debug(TAG, "Not pressed phone_answer button");
                                onPickUpHwKeyChanged(false);
                                mPhoneAnswerKeyPressed = false;
                            } else {
                                LogUtil.debug(TAG, "release phone_answer button without press");
                            }
                        }
                    }
                }
            }
        }
    };

    private float calculateSpeed(byte[] data) {
        if (data[POS_0] == INVALID_SPEED_HIGH && (data[POS_1] == INVALID_SPEED_LOW
            || data[POS_1] == INVALID_SPEED_UNUSUAL_LOW)) {
            // Invalid data, set speed to 0.
            // LogUtil.info(TAG, "data[POS_0] && data[POS_1]");
            return 0.0f;
        }
        // LogUtil.info(TAG, "data[POS_2] = " + data[POS_2]);
        if (data[POS_2] == 0x01) {
            try {
                speedTemp = new BigDecimal(String.valueOf(
                        ((data[POS_0] & FFH) << ONE_BYTE) | (data[POS_1] & FFH)))
                    .divide(new BigDecimal(String.valueOf(UNIT_CONVERSION_M)),
                        DECIMAL_LENGTH, DECIMAL_MODE)
                    .multiply(new BigDecimal(String.valueOf(RATIO_MPH_TO_MPS)))
                    .floatValue();
            } catch (NumberFormatException ex) {
                LogUtil.info(TAG, "calculateSpeed exception:" + ex);
            } catch (ArithmeticException ariEx) {
                LogUtil.info(TAG, "calculateSpeed exception:" + ariEx);
            }
            return speedTemp;
        }
        try {
            speedTemp = new BigDecimal(String.valueOf(
                    ((data[POS_0] & FFH) << ONE_BYTE) | (data[POS_1] & FFH)))
                .divide(new BigDecimal(String.valueOf(UNIT_CONVERSION_KM))
                    .multiply(new BigDecimal(String.valueOf(RATIO_KMPH_TO_MPS))),
                    DECIMAL_LENGTH, DECIMAL_MODE)
                .floatValue();
        } catch (NumberFormatException ex) {
            LogUtil.info(TAG, "calculateSpeed exception:" + ex);
        } catch (ArithmeticException ariEx) {
            LogUtil.info(TAG, "calculateSpeed exception:" + ariEx);
        }
        /*
        if (timeFlag == 0) {
            currentTime = System.currentTimeMillis();
            timeFlag = 1;
        }
        nextTime = System.currentTimeMillis();
        if ((nextTime - currentTime) >= TEN_SECOND) {
            LogUtil.info(TAG, "calculateSpeed = " + speedTemp);
            timeFlag = 0;
        }
        */
        return speedTemp;


    }

    private int calculateEngineSpeed(byte[] data) {
        if (data[POS_2] != 0x00) {
            return 0;
        }
        return ((data[POS_0] & FFH) << ONE_BYTE) | (data[POS_1] & FFH);
    }

    private int calculateOdometer(byte[] data) {
        return ((data[POS_0] & FFH) << TWO_BYTE)
                | ((data[POS_1] & FFH) << ONE_BYTE)
                | ((data[POS_2] & FFH));
    }

    private int calculateFuelStatus(byte[] data) {
        return (data[POS_0] & FFH);
    }

    private int calculateGearLevel(byte[] data) {
        return (data[POS_0] & FFH);
    }

    private int calculateIgnition(byte[] data) {
        return (data[POS_1] & FFH);
    }

    private int calculateFuelType(byte[] data) {
        LogUtil.info(TAG, "calculateFuelType: " + (data[POS_0] & FFH));
        return (data[POS_0] & FFH);
    }


    /**
     * Location change listener.
     */
    private LocationListener mLocationListener = new LocationListener() {

        @Override
        public void onLocationChanged(Location location) {
            synchronized (this) {
                if (mDebugGps) {
                    // LogUtil.info(TAG, "onLocationChanged is:" + location);
                }
                mBackupLocation = location;
            }
        }

        @Override
        public void onStatusChanged(String s, int i, Bundle bundle) {

        }

        @Override
        public void onProviderEnabled(String s) {

        }

        @Override
        public void onProviderDisabled(String s) {

        }
    };

    private static final String NMEA_TEST_STRING = "$GPGSA,A,3,04,05,,09,12,,,24,,,,,2.5,1.3,"
        + "2.1*39$GPGGA,123519,4807.038,S,01131.000,W,1,08,0.9,545.4,M,46.9,M,,*47$GPGSV,2,1,"
        + "08,01,40,083,46,02,17,308,41,12,07,344,39,14,22,228,45*75$GPRMC,123519,A,4807.038,S,"
        + "01131.000,W,022.4,084.4,230394,003.1,W*6A$GPGLL,4916.45,N,12311.12,W,225444,A,*1D$GPVTG,"
        + "054.7,T,034.4,M,005.5,N,010.2,K*48$GPWPL,4807.038,N,01131.000,E,WPTNME*5C";

    private OnNmeaMessageListener mNmeaMessageListener = new OnNmeaMessageListener() {
        @Override
        public void onNmeaMessage(String message, long timestamp) {
            if (mDebugGps) {
                LogUtil.info(TAG, "onNmeaMessage is:" + message);
            }
            parseGpsLocationData(message);
        }
    };

    private static final int MIN_GPGGA_LENGTH = 14;
    private static final int GPGGA_LATITUDE_INDEX_2 = 2;
    private static final int GPGGA_LATITUDE_INDEX_3 = 3;
    private static final int GPGGA_LONGITUDE_INDEX_4 = 4;
    private static final int GPGGA_LONGITUDE_INDEX_5 = 5;
    private static final int GPGGA_ALTITUDE_INDEX_9 = 9;
    private static final int GPGGA_LATITUDE_LENGTH_3 = 3;
    private static final int GPGGA_LONGITUDE_LENGTH_4 = 4;
    private static final int GPGGA_SUBSTRING_INDEX_2 = 2;
    private static final int GPGGA_SUBSTRING_INDEX_3 = 3;
    private static final int GPGGA_UNIT_CONVERSION_60 = 60;

    private synchronized void parseNmeaGpgga(String gpgga) {
        if (mDebugGps) {
            LogUtil.info(TAG, "parseNmeaGpgga input:" + gpgga);
        }
        if (!gpgga.startsWith("GPGGA")) {
            return;
        }
        String[] field = gpgga.split(",");
        if (field == null) {
            return;
        }
        if (field.length < MIN_GPGGA_LENGTH) {
            LogUtil.info(TAG, "parseNmeaGpgga invalid length: " + field.length);
            return;
        }

        if (field[GPGGA_LATITUDE_INDEX_2].trim().length() > GPGGA_LATITUDE_LENGTH_3) {
            double latitude = 0.0;
            try {
                latitude = Double.valueOf(field[GPGGA_LATITUDE_INDEX_2].substring(0, GPGGA_SUBSTRING_INDEX_2))
                    + Double.valueOf(field[GPGGA_LATITUDE_INDEX_2]
                    .substring(GPGGA_SUBSTRING_INDEX_2)) / GPGGA_UNIT_CONVERSION_60;
            } catch (NumberFormatException ex) {
                LogUtil.info(TAG, "parseNmeaGpgga ex1:" + ex);
            }
            if (field[GPGGA_LATITUDE_INDEX_3].equals("S")) {
                latitude = latitude * -1.0;
            }
            mRawLocation.setLatitude(latitude);
            if (mDebugGps) {
                LogUtil.info(TAG, "parseNmeaGpgga latitude:" + latitude);
            }
        }
        if (field[GPGGA_LONGITUDE_INDEX_4].trim().length() > GPGGA_LONGITUDE_LENGTH_4) {
            double longitude = 0.0;
            try {
                longitude = Double.valueOf(field[GPGGA_LONGITUDE_INDEX_4].substring(0, GPGGA_SUBSTRING_INDEX_3))
                    + Double.valueOf(field[GPGGA_LONGITUDE_INDEX_4]
                    .substring(GPGGA_SUBSTRING_INDEX_3)) / GPGGA_UNIT_CONVERSION_60;
            } catch (NumberFormatException ex) {
                LogUtil.info(TAG, "parseNmeaGpgga ex2:" + ex);
            }
            if (field[GPGGA_LONGITUDE_INDEX_5].equals("W")) {
                longitude = longitude * -1.0;
            }
            mRawLocation.setLongitude(longitude);
            if (mDebugGps) {
                LogUtil.info(TAG, "parseNmeaGpgga longitude:" + longitude);
            }
        }
        if (field[GPGGA_ALTITUDE_INDEX_9].trim().length() > 0) {
            // Has altitude
            double altitude = 0.0;
            try {
                altitude = Double.valueOf(field[GPGGA_ALTITUDE_INDEX_9]);
            } catch (NumberFormatException ex) {
                LogUtil.info(TAG, "parseNmeaGpgga ex3:" + ex);
            }
            mRawLocation.setAltitude(altitude);
        }
    }

    private static final int MIN_GPRMC_LENGTH = 11;
    private static final int GPRMC_LATITUDE_INDEX_3 = 3;
    private static final int GPRMC_LATITUDE_INDEX_4 = 4;
    private static final int GPRMC_LONGITUDE_INDEX_5 = 5;
    private static final int GPRMC_LONGITUDE_INDEX_6 = 6;
    private static final int GPRMC_BEARING_INDEX_8 = 8;
    private static final int GPRMC_LATITUDE_LENGTH_3 = 3;
    private static final int GPRMC_LONGITUDE_LENGTH_4 = 4;
    private static final int GPRMC_SUBSTRING_INDEX_2 = 2;
    private static final int GPRMC_SUBSTRING_INDEX_3 = 3;
    private static final int GPRMC_UNIT_CONVERSION_60 = 60;

    private synchronized void parseNmeaGprmc(String gprmc) {
        if (mDebugGps) {
            LogUtil.info(TAG, "parseNmeaGprmc input:" + gprmc);
        }
        if (!gprmc.startsWith("GPRMC")) {
            return;
        }
        String[] field = gprmc.split(",");
        if (field == null) {
            return;
        }
        if (field.length < MIN_GPRMC_LENGTH) {
            LogUtil.info(TAG, "parseNmeaGprmc invalid length: " + field.length);
            return;
        }
        if (field[GPRMC_LATITUDE_INDEX_3].trim().length() > GPRMC_LATITUDE_LENGTH_3) {
            double latitude = 0.0;
            try {
                latitude = Double.valueOf(field[GPRMC_LATITUDE_INDEX_3].substring(0, GPRMC_SUBSTRING_INDEX_2))
                    + Double.valueOf(field[GPRMC_LATITUDE_INDEX_3]
                    .substring(GPRMC_SUBSTRING_INDEX_2)) / GPRMC_UNIT_CONVERSION_60;
            } catch (NumberFormatException ex) {
                LogUtil.error(TAG, "parseNmeaGprmc ex1:" + ex);
            }
            if (field[GPRMC_LATITUDE_INDEX_4].equals("S")) {
                latitude = latitude * -1.0;
            }
            mRawLocation.setLatitude(latitude);
            if (mDebugGps) {
                LogUtil.info(TAG, "parseNmeaGprmc latitude:" + latitude);
            }
        }
        if (field[GPRMC_LONGITUDE_INDEX_5].trim().length() > GPRMC_LONGITUDE_LENGTH_4) {
            double longitude = 0.0;
            try {
                longitude = Double.valueOf(field[GPRMC_LONGITUDE_INDEX_5].substring(0, GPRMC_SUBSTRING_INDEX_3))
                    + Double.valueOf(field[GPRMC_LONGITUDE_INDEX_5]
                    .substring(GPRMC_SUBSTRING_INDEX_3)) / GPRMC_UNIT_CONVERSION_60;
            } catch (NumberFormatException ex) {
                LogUtil.error(TAG, "parseNmeaGprmc ex2:" + ex);
            }
            if (field[GPRMC_LONGITUDE_INDEX_6].equals("W")) {
                longitude = longitude * -1.0;
            }
            mRawLocation.setLongitude(longitude);
            if (mDebugGps) {
                LogUtil.info(TAG, "parseNmeaGprmc longitude:" + longitude);
            }
        }
        if (field[GPRMC_BEARING_INDEX_8].trim().length() > 0) {
            // Has bearing
            float bearing = 0.0f;
            try {
                bearing = Float.valueOf(field[GPRMC_BEARING_INDEX_8]);
            } catch (NumberFormatException ex) {
                LogUtil.error(TAG, "parseNmeaGprmc ex3:" + ex);
            }
            mRawLocation.setBearing(bearing);
        }
    }

    private static final int MIN_GPVTG_LENGTH = 9;
    private static final int GPVTG_BEARING_INDEX_1 = 1;
    private static final int GPVTG_SPEED_INDEX_7 = 7;
    private static final float GPVTG_UNIT_CONVERSION = 3.6f;
    private static final int DECIMAL_LENGTH = 14;
    private static final RoundingMode DECIMAL_MODE = RoundingMode.HALF_UP;

    private synchronized void parseNmeaGpvtg(String gpvtg) {
        if (mDebugGps) {
            LogUtil.info(TAG, "parseNmeaGpvtg input:" + gpvtg);
        }
        if (!gpvtg.startsWith("GPVTG")) {
            return;
        }
        String[] field = gpvtg.split(",");
        if (field == null) {
            return;
        }
        if (field.length < MIN_GPVTG_LENGTH) {
            LogUtil.info(TAG, "parseNmeaGpvtg invalid length: " + field.length);
            return;
        }
        if (field[GPVTG_BEARING_INDEX_1].trim().length() > 0) {
            // Has bearing
            float bearing = 0.0f;
            try {
                bearing = Float.valueOf(field[GPVTG_BEARING_INDEX_1]);
            } catch (NumberFormatException ex) {
                LogUtil.info(TAG, "parseNmeaGpvtg ex1:" + ex);
            }
            mRawLocation.setBearing(bearing);
        }
        if (field[GPVTG_SPEED_INDEX_7].trim().length() > 0) {
            // Has speed
            float speed = 0.0f;
            try {
                speed = new BigDecimal(field[GPVTG_SPEED_INDEX_7])
                    .divide(new BigDecimal(String.valueOf(GPVTG_UNIT_CONVERSION)),
                        DECIMAL_LENGTH, DECIMAL_MODE)
                    .floatValue(); // Convert to m/s
            } catch (NumberFormatException ex) {
                LogUtil.info(TAG, "parseNmeaGpvtg ex2:" + ex);
            } catch (ArithmeticException ariEx) {
                LogUtil.info(TAG, "parseNmeaGpvtg ex3:" + ariEx);
            }
            mRawLocation.setSpeed(speed);
        }
    }

    private synchronized void parseGpsLocationData(String nmeaMsg) {
        if (nmeaMsg == null) {
            return;
        }
        String[] nmeaStrs = nmeaMsg.split("\\$");
        for (int index = 0; index < nmeaStrs.length; index++) {
            if (mDebugGps) {
                LogUtil.info(TAG, "Get NMEA: " + nmeaStrs[index]);
            }
            if (nmeaStrs[index].startsWith("GPGGA")) {
                parseNmeaGpgga(nmeaStrs[index]);
            } else if (nmeaStrs[index].startsWith("GPRMC")) {
                parseNmeaGprmc(nmeaStrs[index]);
            } else if (nmeaStrs[index].startsWith("GPVTG")) {
                parseNmeaGpvtg(nmeaStrs[index]);
            }
        }
        if (mBackupLocation != null) {
            if (mBackupLocation.hasAccuracy()) {
                mRawLocation.setAccuracy(mBackupLocation.getAccuracy());
            }
        }
    }

    /**
     * Send duck audio request to Vcpu.
     */
    public void sendDuckAudioRequest(boolean isDuck, int audioMode,
        int fadeTime,int volume) {
        LogUtil.info(TAG,"Send duck audio request to Vcpu, isDuck: "
                + isDuck + " fadeTime:" + fadeTime + " volume:" + volume
                + " audioMode: " + audioMode);
        if (mCpuComManager != null) {
            CpuCommand command = new CpuCommand();
            command.data = new byte[POS_4];
            if (command.data != null) {
                command.cmd = VehicleConst.DUCK_AUDIO_CMD;
                if (isDuck) {
                    command.subCmd = VehicleConst.DUCK_AUDIO_SUBCMD;
                    command.data[POS_0] = (byte)((fadeTime >> ONE_BYTE) & FFH);
                    command.data[POS_1] = (byte)(fadeTime & FFH);
                    command.data[POS_2] = (byte)(volume & FFH);
                    command.data[POS_3] = (byte)(audioMode & FFH);
                } else {
                    command.subCmd = VehicleConst.UNDUCK_AUDIO_SUBCMD;
                    command.data[POS_0] = (byte)((fadeTime >> ONE_BYTE) & FFH);
                    command.data[POS_1] = (byte)(fadeTime & FFH);
                    command.data[POS_2] = (byte)(audioMode & FFH);
                }
                LogUtil.error(TAG, "sendDuckAudioRequest command.data:" + Arrays.toString(command.data));
                mCpuComManager.sendCmd(command);
            }
        }
    }

    /**
     * Get the manufacturer info.
     *
     * @return manufacturer info
     */
    public synchronized String getManufacturer() {
        if (mVehicleInfo != null) {
            return mVehicleInfo.getManufacturer();
        }
        return INVALID;
    }

    /**
     * Get the mode info.
     *
     * @return mode info
     */
    public synchronized String getMode() {
        if (mVehicleInfo != null) {
            return mVehicleInfo.getMode();
        }
        return INVALID;
    }

    /**
     * Get the mode info name.
     *
     * @return mode info name
     */
    public synchronized String getModeName() {
        if (mVehicleInfo != null) {
            return mVehicleInfo.getModeName();
        }
        return INVALID;
    }

    /**
     * Get the cp mode info.
     *
     * @return cp mode info
     */
    public synchronized String getCpMode() {
        if (mVehicleInfo != null) {
            return mVehicleInfo.getCpMode();
        }
        return INVALID;
    }

    /**
     * Get the driver position info.
     *
     * @return driver position info
     */
    public synchronized int getDriverPosition() {
        if (mVehicleInfo != null) {
            return mVehicleInfo.getDriverPosition();
        }
        return 0;
    }

    /**
     * Get the year info.
     *
     * @return year info
     */
    public synchronized String getYear() {
        if (mVehicleInfo != null) {
            return mVehicleInfo.getYear();
        }
        return "";
    }

    /**
     * Get the Hu make info.
     *
     * @return HU make info
     */
    public synchronized String getHuMake() {
        if (mVehicleInfo != null) {
            return mVehicleInfo.getHuMake();
        }
        return INVALID;
    }

    /**
     * Get CarPlay Hu mode info.
     *
     * @return HU mode info
     */
    public synchronized String getHuMode() {
        if (mVehicleInfo != null) {
            return mVehicleInfo.getHuMode();
        }
        return INVALID;
    }

    /**
     * Get the software build info.
     *
     * @return software build info
     */
    public synchronized String getHuSoftwareBuild() {
        if (mVehicleInfo != null) {
            return mVehicleInfo.getHuSoftwareBuild();
        }
        return INVALID;
    }

    /**
     * Get the software version info.
     *
     * @return software version info
     */
    public synchronized String getHuSoftwareVersion() {
        if (mVehicleInfo != null) {
            return mVehicleInfo.getHuSoftwareVersion();
        }
        return INVALID;
    }

    /**
     * Get the serial number info.
     *
     * @return serial number info
     */
    public synchronized String getSerialNumber() {
        if (mVehicleInfo != null) {
            return mVehicleInfo.getSerialNumber();
        }
        return INVALID;
    }

    /**
     * Get the display name info.
     *
     * @return display name info
     */
    public synchronized String getDisPlayName() {
        if (mVehicleInfo != null) {
            return mVehicleInfo.getDisPlayName();
        }
        return INVALID;
    }

    /**
     * Get the hardware version info.
     *
     * @return hardware version info
     */
    public synchronized String getHuHardwareVersion() {
        if (mVehicleInfo != null) {
            return mVehicleInfo.getHuHardwareVersion();
        }
        return INVALID;
    }

    /**
     * Get Vendor ID.
     *
     * @return Vendor ID
     */
    public synchronized int getVendorId() {
        if (mVehicleInfo != null) {
            return mVehicleInfo.getVendorId();
        }
        return 0;
    }

    /**
     * Get Product ID.
     *
     * @return Product ID
     */
    public synchronized int getProductId() {
        if (mVehicleInfo != null) {
            return mVehicleInfo.getProductId();
        }
        return 0;
    }

    /**
     * Get the fuel type info.
     *
     * @return fuel type info
     */
    public synchronized VehicleFuelType getFuelType() {
        if (checkFuelTypeIsFromVcpu()) {
            return mFuelType;
        } else {
            if (mVehicleInfo != null) {
                return mVehicleInfo.getFuelType();
            }
            return VehicleFuelType.FUEL_TYPE_OTHER;
        }
    }

    /**
     * Get the gear box type.
     *
     * @return gear box type
     */
    public synchronized int getGearBoxType() {
        if (mVehicleInfo != null) {
            return mVehicleInfo.getGearBoxType();
        }
        return 0;
    }

    /**
     * Get the engine type info.
     *
     * @return engine type info
     */
    public synchronized int getVehicleEngineType() {
        if (mVehicleInfo != null) {
            if (getFuelType() == VehicleFuelType.FUEL_TYPE_GASOLINE) {
                return VehicleConst.ENGINE_TYPE_GASOLINE;
            } else if (getFuelType() == VehicleFuelType.FUEL_TYPE_DIESEL) {
                return VehicleConst.ENGINE_TYPE_DIESEL;
            } else if (getFuelType() == VehicleFuelType.FUEL_TYPE_ELECTRIC) {
                return VehicleConst.ENGINE_TYPE_ELECTRIC;
            } else if (getFuelType() == VehicleFuelType.FUEL_TYPE_CNG) {
                return VehicleConst.ENGINE_TYPE_CNG;
            } else {
                return VehicleConst.ENGINE_TYPE_GASOLINE;
            }
        }
        return VehicleConst.ENGINE_TYPE_GASOLINE;
    }

    /**
     * Get the accessory name info.
     *
     * @return accessory name info
     */
    public synchronized String getAccessoryName() {
        if (mVehicleInfo != null) {
            return mVehicleInfo.getAccessoryName();
        }
        return "Audio Unit";
    }

    /**
     * Get the last known location.
     *
     * @return The last known location, or null if not available
     */
    public synchronized Location getLastLocation() {
        LocationManager locationManager = (LocationManager) mContext.getSystemService(
            Context.LOCATION_SERVICE);
        if (locationManager != null) {
            mLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (mDebugGps) {
                // LogUtil.debug(TAG, "getLastLocation: " + mLocation);
            }
        } else {
            LogUtil.error(TAG, "getLastLocation without LocationManager ");
        }
        return mLocation;
    }

    /**
     * Get the last known raw location.
     *
     * @return The last known location, or null if not available
     */
    public synchronized Location getLastRawLocation() {
        return mRawLocation;
    }

    /**
     * Get the GPS status info of the Vehicle.
     *
     * @return The GPS status info of the Vehicle.
     */
    public synchronized GpsStatus getVehicleGpsStatus() {
        LocationManager locationManager = (LocationManager) mContext.getSystemService(
            Context.LOCATION_SERVICE);
        if (mGpsStatus == null && locationManager != null) {
            mGpsStatus = locationManager.getGpsStatus(null);
        }
        return mGpsStatus;
    }

    @Override
    public void onGpsStatusChanged(int event) {
        synchronized (this) {
            switch (event) {
                // Satellite status changes.
                case GpsStatus.GPS_EVENT_SATELLITE_STATUS:
                    // Get the current status.
                    LocationManager locationManager = (LocationManager) mContext.getSystemService(
                        Context.LOCATION_SERVICE);
                    mGpsStatus = locationManager.getGpsStatus(null);
                    if (mDebugGps) {
                        LogUtil.info(TAG, "onGpsStatusChanged mGpsStatus is:" + mGpsStatus);
                    }
                    break;
                default:
                    break;
            }
        }
    }

    private static final float VEHICLE_INSTALLATION_ANGLE = -0.2618f;
    private static final float SIN_INSTALLATION_ANGLE = (float)Math.sin(
        VEHICLE_INSTALLATION_ANGLE);
    private static final float COS_INSTALLATION_ANGLE = (float)Math.cos(
        VEHICLE_INSTALLATION_ANGLE);

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (DEBUG) {
            LogUtil.info(TAG, "onSensorChanged mSensor is:" + event.sensor.getType());
        }
        synchronized (this) {
            if (event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
                if (mDebugGyro) {
                    LogUtil.debug(TAG, "GYRO data: (" + event.values[0] + ", "
                        + event.values[1] + ", " + event.values[2] + ")");
                }
                /*
                float speedX = event.values[0];
                float speedY = event.values[1];
                float speedZ = event.values[2];
                // CACAQ-3142 transform data with installation angle
                float rotationSpeedX = speedX;
                float rotationSpeedY = COS_INSTALLATION_ANGLE * speedY
                    - SIN_INSTALLATION_ANGLE * speedZ;
                float rotationSpeedZ = COS_INSTALLATION_ANGLE * speedZ
                    + SIN_INSTALLATION_ANGLE * speedY;
                */
                mVehicleGyroscopeData.setRotationSpeedX(event.values[0]);
                mVehicleGyroscopeData.setRotationSpeedY(event.values[1]);
                mVehicleGyroscopeData.setRotationSpeedZ(event.values[2]);
            }
            if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
                if (mDebugAcceler) {
                    LogUtil.debug(TAG, "ACCELER data: (" + event.values[0] + ", "
                        + event.values[1] + ", " + event.values[2] + ")");
                }
                /*
                float accX = event.values[0];
                float accY = event.values[1];
                float accZ = event.values[2];
                // CACAQ-3142 transform data with installation angle
                float accelerationX = accX;
                float accelerationY = COS_INSTALLATION_ANGLE * accY
                    - SIN_INSTALLATION_ANGLE * accZ;
                float accelerationZ = COS_INSTALLATION_ANGLE * accZ
                    + SIN_INSTALLATION_ANGLE * accY;
                // LogUtil.debug(TAG, "ACCELEROMETER data: ("
                //     + accX + ", " + accY + ", " + accZ + "), sin: " + SIN_INSTALLATION_ANGLE
                //     + " cos: " + COS_INSTALLATION_ANGLE + " changed data: ("
                //     + accelerationX + ", " + accelerationY + ", " + accelerationZ + ")");
                */
                mVehicleAccelerometerData.setAccelerationX(event.values[0]);
                mVehicleAccelerometerData.setAccelerationY(event.values[1]);
                mVehicleAccelerometerData.setAccelerationZ(event.values[2]);
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int i) {

    }

    /**
     * Get the Gyroscope info of the Vehicle.
     *
     * @return The Gyroscope info of the Vehicle.
     */
    public synchronized VehicleGyroscopeData getVehicleGyroscopeData() {
        return mVehicleGyroscopeData;
    }

    /**
     * Get the NightMode info of the Vehicle.
     *
     * @return The NightMode info of the Vehicle.
     */
    public synchronized boolean isNightMode() {
        return mIsNightMode;
    }

    /**
     * Get the NightMode info of the Vehicle.
     *
     * @return The NightMode info of the Vehicle.
     */
    public synchronized VehicleGear getGearPosition() {
        return mVehicleGear;
    }

    /**
     * Get the Reverse status of the Vehicle.
     *
     * @return The Reverse Status of the Vehicle.
     */
    public synchronized boolean getReverseStatus() {
        return mIsReverseStatus;
    }

    /**
     * Get the vehicle config info of the Vehicle.
     *
     * @return The vehicle config info of the Vehicle.
     */
    public synchronized VehicleInfo getVehicleInfo() {
        return mVehicleInfo;
    }

    /**
     * Get the ParkingBreak info of the Vehicle.
     *
     * @return The ParkingBreak info of the Vehicle.
     */
    public synchronized boolean isParkingBreak() {
        return mIsParkingBreak;
    }

    /**
     * Get the DrivingState info of the Vehicle.
     *
     * @return The DrivingState info of the Vehicle.
     */
    public synchronized VehicleDrivingStatus getDrivingStatus() {
        return mDrivingStatus;
    }

    /**
     * Get the Speed info of the Vehicle.
     *
     * @return The Speed info of the Vehicle.
     */
    public synchronized float getSpeed() {
        return mSpeed;
    }

    /**
     * Get the Engine Speed info of the Vehicle.
     *
     * @return The Engine Speed info of the Vehicle.
     */
    public synchronized float getEngineSpeed() {
        return mEngineSpeed;
    }

    /**
     * Get the Odometer info of the Vehicle.
     *
     * @return The Odometer info of the Vehicle.
     */
    public synchronized int getOdometer() {
        return mOdometer;
    }

    /**
     * Get door status.
     */
    public synchronized boolean[] getDoorStatus() {
        return mDoorStatus;
    }

    /**
     * Get tyre status.
     */
    public synchronized float[] getTyreStatus() {
        return mTyreStatus;
    }

    /**
     * Get the temperature in celcius.
     */
    public synchronized float getCelsiusTemper() {
        return mCelsiusTemper;
    }


    /**
     * Get the Gear info of the Vehicle.
     *
     * @return The Gear info of the Vehicle.
     */
    public synchronized VehicleGear getVehicleGear() {
        return mVehicleGear;
    }

    /**
     * Get the Fuel info of the Vehicle.
     *
     * @return The Fuel info of the Vehicle.
     */
    public synchronized VehicleFuelData getVehicleFuelData() {
        return mVehicleFuelData;
    }

    /**
     * Get the Accelerometer info of the Vehicle.
     *
     * @return The Accelerometer info of the Vehicle.
     */
    public synchronized VehicleAccelerometerData getVehicleAccelerometerData() {
        return mVehicleAccelerometerData;
    }

    /**
     * Notify the update of the night Mode when the vehicle's night Mode changes.
     */
    private void onNightModeChanged() {
        synchronized (mLock) {
            if (mVehicleDataListenerList != null && !mVehicleDataListenerList.isEmpty()) {
                for (VehicleDataListener listener : mVehicleDataListenerList) {
                    if (listener != null) {
                        listener.onVehicleNightModeChanged(mIsNightMode);
                    }
                }
            }
        }
    }

    /**
     * Notify hw key mic mute status by vcpu.
     */
    private void onMicMuteHwKeyChanged(boolean status) {
        synchronized (mLock) {
            if (mVehicleDataListenerList != null && !mVehicleDataListenerList.isEmpty()) {
                for (VehicleDataListener listener : mVehicleDataListenerList) {
                    if (listener != null) {
                        listener.onMicMuteHwKeyChanged(status);
                    }
                }
            }
        }
    }

    /**
     * Notify hw key  voice recognition status by vcpu.
     */
    private void onVrHwKeyChanged(boolean status) {
        synchronized (mLock) {
            if (mVehicleDataListenerList != null && !mVehicleDataListenerList.isEmpty()) {
                for (VehicleDataListener listener : mVehicleDataListenerList) {
                    if (listener != null) {
                        listener.onVrHwKeyChanged(status);
                    }
                }
            }
        }
    }

    /**
     * Notify hw key  voice recognition status by vcpu.
     */
    private void onPickUpHwKeyChanged(boolean status) {
        synchronized (mLock) {
            if (mVehicleDataListenerList != null && !mVehicleDataListenerList.isEmpty()) {
                for (VehicleDataListener listener : mVehicleDataListenerList) {
                    if (listener != null) {
                        listener.onPickUpHwKeyChanged(status);
                    }
                }
            }
        }
    }

    /**
     * Notify the vehicle info received.
     */
    private void onVehicleInfoReceived(boolean info, boolean serialNum) {
        synchronized (mLock) {
            if (mVehicleDataListenerList != null && !mVehicleDataListenerList.isEmpty()) {
                for (VehicleDataListener listener : mVehicleDataListenerList) {
                    if (listener != null) {
                        listener.onVehicleInfoReceived(info, serialNum);
                    }
                }
            }
        }
    }

    /**
     * Notify the update of the Gear level when the vehicle's Gear level changes.
     */
    private void onGearChanged() {
        synchronized (mLock) {
            if (mVehicleDataListenerList != null && !mVehicleDataListenerList.isEmpty()) {
                for (VehicleDataListener listener : mVehicleDataListenerList) {
                    if (listener != null) {
                        listener.onVehicleGearChanged(mVehicleGear);
                    }
                }
            }
        }
    }

    /**
     * Notify the update of the Reverse Gear.
     */
    private void updateReverseStatus() {
        synchronized (mLock) {
            if (mVehicleDataListenerList != null && !mVehicleDataListenerList.isEmpty()) {
                for (VehicleDataListener listener : mVehicleDataListenerList) {
                    if (listener != null) {
                        listener.onReverseChanged(mIsReverseStatus);
                    }
                }
            }
        }
    }

    /**
     * Notify door status changed.
     */
    private void onDoorStatusChanged() {
        synchronized (mLock) {
            if (mVehicleDataListenerList != null && !mVehicleDataListenerList.isEmpty()) {
                for (VehicleDataListener listener : mVehicleDataListenerList) {
                    if (listener != null) {
                        listener.onDoorStatusChanged(mDoorStatus);
                    }
                }
            }
        }
    }

    /**
     * Notify tyre status changed.
     */
    private void onTyreStatusChanged() {
        synchronized (mLock) {
            if (mVehicleDataListenerList != null && !mVehicleDataListenerList.isEmpty()) {
                for (VehicleDataListener listener : mVehicleDataListenerList) {
                    if (listener != null) {
                        listener.onTyreStatusChanged(mTyreStatus);
                    }
                }
            }
        }
    }

    /**
     * Notify the update of the parking status when the vehicle's parking break changes.
     */
    private void onParkingBreakChanged() {
        synchronized (mLock) {
            if (mVehicleDataListenerList != null && !mVehicleDataListenerList.isEmpty()) {
                for (VehicleDataListener listener : mVehicleDataListenerList) {
                    if (listener != null) {
                        listener.onVehicleParkingBreakChanged(mIsParkingBreak);
                    }
                }
            }
        }
    }

    /**
     * Notify the update of the driving status when the vehicle's driving status changes.
     */
    private void onDrivingStatusChanged() {
        synchronized (mLock) {
            if (mVehicleDataListenerList != null && !mVehicleDataListenerList.isEmpty()) {
                for (VehicleDataListener listener : mVehicleDataListenerList) {
                    if (listener != null) {
                        listener.onVehicleDrivingStatusChanged(mDrivingStatus);
                    }
                }
            }
        }
    }

    /**
     * Notify the update of the engine speed when the vehicle's engine speed changes.
     */
    private void onOdometerChanged() {
        synchronized (mLock) {
            if (mVehicleDataListenerList != null && !mVehicleDataListenerList.isEmpty()) {
                for (VehicleDataListener listener : mVehicleDataListenerList) {
                    if (listener != null) {
                        listener.onVehicleOdometerChanged(mOdometer);
                    }
                }
            }
        }
    }

    /**
     * Notify the update of the engine speed when the vehicle's engine speed changes.
     */
    private void onFuelStatusChanged() {
        synchronized (mLock) {
            if (mVehicleDataListenerList != null && !mVehicleDataListenerList.isEmpty()) {
                for (VehicleDataListener listener : mVehicleDataListenerList) {
                    if (listener != null) {
                        listener.onVehicleFuelStatusChanged(mVehicleFuelData);
                    }
                }
            }
        }
    }

    private void updateVehicleDrivingStatus() {
        VehicleDrivingStatus status = mDrivingStatus;
        if (mSpeed < SPEED_THREE_MPS && mIsParkingBreak
                && (mVehicleGear == VehicleGear.VEHICLE_GEAR_P
                || mVehicleGear == VehicleGear.VEHICLE_GEAR_AVAIABLE)) {
            status = VehicleDrivingStatus.DRIVING_STATUS_UNDER_THREE_PARKINGBREAK_AND_P;
        } else {
            if (mDrivingStatus == VehicleDrivingStatus
                .DRIVING_STATUS_UNDER_THREE_PARKINGBREAK_AND_P) {
                if (mSpeed > SPEED_FIVE_MPS) {
                    status = VehicleDrivingStatus.DRIVING_STATUS_EXCEED_FIVE;
                } else {
                    if (checkIsUpdateDrivingStatusCarlines()) {
                        status = VehicleDrivingStatus.DRIVING_STATUS_UNDER_THREE_PARKINGBREAK_AND_P;
                    } else {
                        status = VehicleDrivingStatus.DRIVING_STATUS_UNDER_THREE;
                    }
                }
            } else if (mDrivingStatus == VehicleDrivingStatus.DRIVING_STATUS_UNDER_THREE) {
                if (mSpeed > SPEED_FIVE_MPS) {
                    status = VehicleDrivingStatus.DRIVING_STATUS_EXCEED_FIVE;
                } else {
                    // For some models, after the reverse gear(or mIsReverseStatus == true),
                    // the AA will be processed inside the AA(VehicleDataManager.java),
                    // and the idle state will be set to "DRIVING_STATUS_EXCEED_FIVE”.
                    // However, mdrivingstatus in this class is still DRIVING_STATUS_UNDER_THREE
                    // After the reverse gear is released, the speed is less than SPEED_FIVE_MPS,
                    // the status should be updated to DRIVING_STATUS_UNDER_THREE_PARKINGBREAK_AND_P.
                    // Refer to CACAQ-16274 and CACDF-104027.
                    if (checkIsUpdateDrivingStatusCarlines()) {
                        status = VehicleDrivingStatus.DRIVING_STATUS_UNDER_THREE_PARKINGBREAK_AND_P;
                    } else {
                        status = VehicleDrivingStatus.DRIVING_STATUS_UNDER_THREE;
                    }
                }
            } else {
                if (mSpeed < SPEED_THREE_MPS) {
                    if (checkIsUpdateDrivingStatusCarlines()) {
                        status = VehicleDrivingStatus.DRIVING_STATUS_UNDER_THREE_PARKINGBREAK_AND_P;
                    } else {
                        status = VehicleDrivingStatus.DRIVING_STATUS_UNDER_THREE;
                    }
                } else {
                    status = VehicleDrivingStatus.DRIVING_STATUS_EXCEED_FIVE;
                }
            }
        }
        // add for CACAQ-13494
        if (mVehicleGear == VehicleGear.VEHICLE_GEAR_R || mIsReverseStatus) {
            status = VehicleDrivingStatus.DRIVING_STATUS_UNDER_THREE;
        }

        if (mDrivingStatus != status) {
            mDrivingStatus = status;
            LogUtil.info(TAG, "mDrivingStatus changes to " + mDrivingStatus);
            onDrivingStatusChanged();
        }
    }

    /**
     * Judge whether Vehicle_line_mode is 250MCA.
     * CACPG-19156 Mobile Application I/O Signals General Management
     */
    public boolean checkIsUseReverseGearSts() {
        String strVehicleMode = mVehicleInfo.getMode();
        if ((strVehicleMode != null)
            && (strVehicleMode.equals(VehicleConst.DUCATE_250)
            || strVehicleMode.equals(VehicleConst.PROMASTER_637)
            || strVehicleMode.equals(VehicleConst.TIPO_356))) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * Judge whether Vehicle_line_mode is 356.
     * CACAQ-15822 [CarPlay/AndroidAuto] Change spec for SR22 about CR15203
     */
    public boolean checkIsNotJudgeGearBoxType() {
        String strVehicleMode =  mVehicleInfo.getMode();
        if ((strVehicleMode != null)
            && strVehicleMode.equals(VehicleConst.VEHICLE_LINE_MODE_356)) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * Judge whether Vehicle_line_mode is DT/RU/HDCC/DS/DD/DP/DF.
     * CACDF-101617/110255 [CarPlay/AndroidAuto] DT/RU/HDCC/DS/DD/DP/DF model ignore GearBoxType,send gear to MD.
     * CACDF-101617 Gear data change for DT、DS、HDCC、RU.
     */
    public boolean checkSendGearIgnoreGearBoxType() {
        String strVehicleMode =  mVehicleInfo.getMode();
        if ((strVehicleMode != null)
            && (strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DS)
            || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DT)
            || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_D2)
            || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DD)
            || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DP)
            || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DF)
            || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DJ)
            || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_RU))) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * Judge whether Vehicle_line_mode is DT/HDCC/DS/RU/Promaster(637).
     * CACAQ-16274 [AndroidAuto][Gen3] Update Driving Status for Gen3 Carlines.
     */
    public boolean checkIsUpdateDrivingStatusCarlines() {
        String strVehicleMode =  mVehicleInfo.getMode();
        if ((strVehicleMode != null)
            && (strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DT)
            || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_D2)
            || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DD)
            || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DP)
            || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DF)
            || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DJ)
            || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DS)
            || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_RU)
            || strVehicleMode.equals(VehicleConst.VEHICLE_LINE_MODE_637)
            || strVehicleMode.equals(VehicleConst.VEHICLE_LINE_MODE_DT25))) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * Judge whether Vehicle_line_mode is DS.
     * CACAQ-15146 Add hard key Back button.
     */
    public boolean checkIsSubscribeBackKey() {
        String strVehicleMode =  mVehicleInfo.getMode();
        if ((strVehicleMode != null)
            && strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DS)) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * CACAQ-15748 Change the method of obtaining fueltype for DT、DS、HDCC.
     */
    public boolean checkFuelTypeIsFromVcpu() {
        if (mVehicleInfo == null) {
            return false;
        }
        String strVehicleMode =  mVehicleInfo.getMode();
        if ((strVehicleMode != null)
                && (strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DS)
                || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DT)
                || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_D2)
                || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DD)
                || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DP)
                || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DF)
                || strVehicleMode.equals(VehicleConst.PNET_VEHICLE_LINE_MODE_DJ))) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * get CountryCode.
     */
    public int getCountryCode() {
        return mICanDataGetter.getCountryCode();
    }

    public void setIphoneName(String iphoneName) {
        mIphoneName = iphoneName;
    }

    /**
     * get iphone Name or Number.
     * @return mIphoneName
     */
    public String getIphoneName() {
        return mIphoneName;
    }

    /**
     * get mIsAudioRepetition.
     * @return mIsAudioRepetition
     */
    public boolean getIsAudioRepetion() {
        return mIsAudioRepetition;
    }

    /**
     * check this car is support carplay with ftp2.
     * @return isSupport
     */
    public boolean checkIsSupportCarPlayUseiPod() {
        boolean ret = false;
        String vehicleType = ProjectionProperties.getInstance()
                .get(VehicleConst.DEBUG_VEHICLE_TYPE, "500BEV");
        String huConfiguration = ProjectionProperties.getInstance()
                .get(VehicleConst.DEBUG_HU_CONFIGURATION, "TORO_1280");
        boolean isGen3Carline = false;
        // CACAQ-15502, add support track list for all Gen3 Carline
        if (vehicleType.equals("Promaster") || vehicleType.equals("RAM1500")
                || vehicleType.equals("RAM2500") || vehicleType.equals("RAM3500")
                || vehicleType.equals("RAM-Classic") || vehicleType.equals("Voyage")
                || vehicleType.equals("HDCC")) {
            isGen3Carline = true;
        }

        if ((vehicleType.equals("TOROMCA") && huConfiguration.equals("TORO_1200"))
                || isGen3Carline) {
            ret = true;
        }

        return ret;
    }

    // CACDF-109103, getVehicleBrand to set OEM Icon
    public String getVehicleBrand() {
        return mICanDataGetter.getVehicleBrand();
    }

    /**
     * CACDF-111487 Judge the model as 5211 by year.
     * and send door and Temperature data for SDR.
     */
    public boolean checkModelThroughYear() {
        String strVehicleMode = mVehicleInfo.getMode();
        String strVehicleYear = mVehicleInfo.getYear();
        if (((strVehicleMode != null) && strVehicleMode.equals(VehicleConst.RENEGADE_521))
            && ((strVehicleYear != null) && (Integer.parseInt(strVehicleYear) >= VehicleConst.VEHICLE_YEAR_2022))) {
            LogUtil.info(TAG, "checkModelThroughYear Year is >= '2022', Model is 5211");
            return true;
        } else {
            return false;
        }
    }
}
