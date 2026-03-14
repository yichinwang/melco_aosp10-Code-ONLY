///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarLifeVehicleDataAdapter.java
/// @brief   CarLife vehicle data adapter.
/// @details CarLife vehicle data adapter.
/// @version 1.0
/// @author  yinyn
/// @date    2019-03-04
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                        NAME                  DESCRIPTION
/// 2019-03-04                  yinyn                 Create.
//////////////////////////////////////////////////////////////////////////////


package com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter;

import java.io.File;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.ProjectionProperties;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleGear;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleGyroscopeData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleAccelerometerData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleFuelData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst.VehicleDrivingStatus;
import android.location.GpsStatus;
import android.location.GpsSatellite;
import android.location.Location;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.ConnectivityManager;

/**
 * vehicle data adapter.
 */
public class CarLifeVehicleDataAdapter implements VehicleDataListener {

    private static final String TAG = "CarLifeVehicleDataAdapter";
    private static CarLifeVehicleDataAdapter mInstance;
    private static VehicleDataProvider mVehicleDataProvider;
    private SendVehicleDataToMdThread mSendVehicleDataToMdThread;
    private SendGpsDataToMdThread mSendGpsDataToMdThread;

    private static final int GYROTYPE_SINGLE_AXIS_GYRO = 1;
    private static final int GYROTYPE_THREE_AXIS_GYRO = 2;
    private static final double GYROTYPE_RAD_TO_DEGREE = 57.29578;
    private static final String PROPERTY_NAME_CAR_DATA_GPS
                                        = "carlife.report.vehicle.data.car_data_gps";
    private static final String PROPERTY_NAME_CAR_DATA_VELOCITY
                                        = "carlife.report.vehicle.data.car_data_velocity";
    private static final String PROPERTY_NAME_CAR_DATA_GYROSCOPE
                                        = "carlife.report.vehicle.data.car_data_gyroscope";
    private static final String PROPERTY_NAME_CAR_DATA_ACCELERATION
                                        = "carlife.report.vehicle.data.car_data_acceleration";
    private static final String PROPERTY_NAME_CAR_DATA_GEAR
                                        = "carlife.report.vehicle.data.car_data_gear";
    private static final String PROPERTY_NAME_CAR_DATA_OIL
                                        = "carlife.report.vehicle.data.car_data_oil";

    private static final int GEAR_NEUTRAL = 1;
    private static final int GEAR_PARK = 2;
    private static final int GEAR_DRIVE = 3;
    private static final int GEAR_LOW = 4;
    private static final int GEAR_REVERSE = 5;

    private static final int LATITUDE_FACTOR = 1000000;
    private static final int LONGITUDE_FACTOR = 1000000;
    private static final int ALTITUDE_FACTOR = 10;
    private static final int SPEED_FACTOR = 100;
    private static final int BEARING_FACTOR = 10;
    private static final int ACCURACY_FACTOR = 10;

    private static final int SLEEP_INTERVAL = 100;
    private static final int SLEEP_INTERVAL_GPS = 1000;
    private static final double METER_TO_KILOMETER = 3.6;
    private static LocationInfo locationInfo;
    private boolean mDebugSensor = false;
    private int mGearLogCount;
    private int mGpsLogCount;
    private int mVelocityLogCount;
    private int mAccelerationLogCount;
    private int mGyroscopeLogCount;
    private static final int SENSOR_LOG_MAX_COUNT = 20;
    private int mVehicleGear = 0;
    private boolean mIsAlreadySendGear = false;

    /**
     * get CarLifeVehicleDataAdapter instance.
     */
    public static CarLifeVehicleDataAdapter getInstance() {
        if (mInstance == null) {
            mInstance = new CarLifeVehicleDataAdapter();
        }
        return mInstance;
    }

    /**
     * init.
     * @param vehicleDataProvider vehicleDataProvider handler
     */
    public void init(VehicleDataProvider vehicleDataProvider) {
        LogUtil.info(TAG, "init vehicleDataProvider:" + vehicleDataProvider);
        mIsAlreadySendGear = false;
        mVehicleGear = 0;
        mGearLogCount = 0;
        mGpsLogCount = 0;
        mVelocityLogCount = 0;
        mAccelerationLogCount = 0;
        mGyroscopeLogCount = 0;
        mVehicleDataProvider = vehicleDataProvider;
        if (mVehicleDataProvider != null) {
            mVehicleDataProvider.registerSensorListener();
            mVehicleDataProvider.addVehicleDataListener(this);
        } else {
            LogUtil.debug(TAG, "init mVehicleDataProvider is null");
        }
        mSendVehicleDataToMdThread = new SendVehicleDataToMdThread();
        mSendVehicleDataToMdThread.start();
        mSendGpsDataToMdThread = new SendGpsDataToMdThread();
        mSendGpsDataToMdThread.start();
        locationInfo = new LocationInfo();
        File sensorFile = new File("/sdcard/debugcarlifesensor");
        if (sensorFile.exists()) {
            LogUtil.debug(TAG, "Open log for debuging Carlife Sensor data");
            mDebugSensor = true;
        } else {
            LogUtil.debug(TAG, "Disable Carlife Sensor data log");
            mDebugSensor = false;
        }
    }

    /**
     * unInit.
     */
    public void unInit() {
        LogUtil.info(TAG, "unInit");
        mIsAlreadySendGear = false;
        mVehicleGear = 0;
        mGearLogCount = 0;
        mGpsLogCount = 0;
        mVelocityLogCount = 0;
        mAccelerationLogCount = 0;
        mGyroscopeLogCount = 0;
        mDebugSensor = false;
        if (mSendVehicleDataToMdThread != null) {
            mSendVehicleDataToMdThread.cancel();
            mSendVehicleDataToMdThread = null;
        }
        if (mSendGpsDataToMdThread != null) {
            mSendGpsDataToMdThread.cancel();
            mSendGpsDataToMdThread = null;
        }
        if (mVehicleDataProvider != null) {
            mVehicleDataProvider.unregisterSensorListener();
            mVehicleDataProvider.removeVehicleDataListener(this);
        } else {
            LogUtil.debug(TAG, "unInit mVehicleDataProvider is null");
        }

    }

    private CarLifeVehicleDataAdapter() {

    }

    private boolean isSubscribeStart(String propertyName) {
        int sendFlag = ProjectionProperties.getInstance().getInt(propertyName, 0);
        if (sendFlag == 0) {
            return false;
        } else {
            // LogUtil.verbose(TAG, propertyName + " is 1 start report data");
            return true;
        }
    }

    private class SendVehicleDataToMdThread extends Thread {
        private boolean isRunning = false;

        private void sendVehicleGear() {
            if (!isSubscribeStart(PROPERTY_NAME_CAR_DATA_GEAR)) {
                return;
            }

            if (mVehicleDataProvider == null) {
                LogUtil.debug(TAG, "sendVehicleGear mVehicleDataProvider is null");
                return;
            }
            if (mIsAlreadySendGear) {
                return;
            }
            VehicleGear vehicleGear = mVehicleDataProvider.getVehicleGear();
            LogUtil.debug(TAG, "sendVehicleGear vehicleGear: " + vehicleGear);
            if (VehicleGear.VEHICLE_GEAR_P == vehicleGear) {
                Boolean isReverseStatus = mVehicleDataProvider.getReverseStatus();
                sendGearToMd(isReverseStatus);
            } else {
                if (VehicleGear.VEHICLE_GEAR_R == vehicleGear) {
                    sendGearToMd(true);
                } else {
                    sendGearToMd(false);
                }
            }
            mIsAlreadySendGear = true;
        }

        private void sendVehicleVelocity() {
            if (!isSubscribeStart(PROPERTY_NAME_CAR_DATA_VELOCITY)) {
                return;
            }
            if (mVehicleDataProvider == null) {
                LogUtil.debug(TAG, "sendVehicleVelocity mVehicleDataProvider is null");
                return;
            }
            float velocity = mVehicleDataProvider.getSpeed();
            double speed = velocity * METER_TO_KILOMETER;
            if (mDebugSensor && mVelocityLogCount >= SENSOR_LOG_MAX_COUNT) {
                mVelocityLogCount = 0;
                LogUtil.info(TAG, "sendVehicleVelocity " + velocity);
            }
            mVelocityLogCount++;
            ConnectivityManager.getInstance().sendVehicleVelocity((int)speed);
        }

        private void sendVehicleAcceleration() {
            if (!isSubscribeStart(PROPERTY_NAME_CAR_DATA_ACCELERATION)) {
                return;
            }
            if (mVehicleDataProvider == null) {
                LogUtil.debug(TAG, "sendVehicleAcceleration mVehicleDataProvider is null");
                return;
            }
            VehicleAccelerometerData vehicleAccelerometerData
                = mVehicleDataProvider.getVehicleAccelerometerData();

            if (mDebugSensor && mAccelerationLogCount >= SENSOR_LOG_MAX_COUNT) {
                mAccelerationLogCount = 0;
                LogUtil.info(TAG, "sendVehicleAcceleration "
                            + " " + vehicleAccelerometerData.getAccelerationX()
                            + " " + vehicleAccelerometerData.getAccelerationY()
                            + " " + vehicleAccelerometerData.getAccelerationZ());
            }
            mAccelerationLogCount++;
            ConnectivityManager.getInstance().sendVehicleAcceleration(
                vehicleAccelerometerData.getAccelerationX(),
                vehicleAccelerometerData.getAccelerationY(),
                vehicleAccelerometerData.getAccelerationZ());
        }

        private void sendVehicleGyroscope() {
            if (!isSubscribeStart(PROPERTY_NAME_CAR_DATA_GYROSCOPE)) {
                return;
            }
            if (mVehicleDataProvider == null) {
                LogUtil.debug(TAG, "sendVehicleGyroscope mVehicleDataProvider is null");
                return;
            }
            VehicleGyroscopeData vehicleGyroscopeData
                = mVehicleDataProvider.getVehicleGyroscopeData();
            int rotationSpeedX = (int)(vehicleGyroscopeData.getRotationSpeedX() * GYROTYPE_RAD_TO_DEGREE);
            int rotationSpeedY = (int)(vehicleGyroscopeData.getRotationSpeedY() * GYROTYPE_RAD_TO_DEGREE);
            int rotationSpeedZ = (int)(vehicleGyroscopeData.getRotationSpeedZ() * GYROTYPE_RAD_TO_DEGREE);

            if (mDebugSensor && mGyroscopeLogCount >= SENSOR_LOG_MAX_COUNT) {
                mGyroscopeLogCount = 0;
                LogUtil.info(TAG, "sendVehicleGyroscope "
                            + " " + vehicleGyroscopeData.getRotationSpeedX()
                            + " " + vehicleGyroscopeData.getRotationSpeedY()
                            + " " + vehicleGyroscopeData.getRotationSpeedZ());
            }
            mGyroscopeLogCount++;
            ConnectivityManager.getInstance().sendVehicleGyroscope(
                GYROTYPE_THREE_AXIS_GYRO,
                rotationSpeedX,
                rotationSpeedY,
                rotationSpeedZ
            );
        }

        protected void cancel() {
            isRunning = false;
            ProjectionProperties.getInstance().set(PROPERTY_NAME_CAR_DATA_ACCELERATION,"0");
            ProjectionProperties.getInstance().set(PROPERTY_NAME_CAR_DATA_GEAR,"0");
            ProjectionProperties.getInstance().set(PROPERTY_NAME_CAR_DATA_GYROSCOPE,"0");
            ProjectionProperties.getInstance().set(PROPERTY_NAME_CAR_DATA_OIL,"0");
            ProjectionProperties.getInstance().set(PROPERTY_NAME_CAR_DATA_VELOCITY,"0");
            mIsAlreadySendGear = false;
            mVehicleGear = 0;
            LogUtil.info(TAG, "SendVehicleDataToMdThread is cancel");
        }

        @Override
        public void run() {
            isRunning = true;
            LogUtil.verbose(TAG, "SendVehicleDataToMdThread start");
            while (isRunning) {
                try {
                    Thread.sleep(SLEEP_INTERVAL);
                } catch (InterruptedException exception) {
                    LogUtil.verbose(TAG, "InterruptedException1:"
                                    + exception.toString());
                    Thread.currentThread().interrupt();
                }

                sendVehicleGear();
                sendVehicleVelocity();
                sendVehicleAcceleration();
                sendVehicleGyroscope();
            }
        }
    }

    private class SendGpsDataToMdThread extends Thread {
        private boolean isRunning = false;

        private void sendVehicleGps() {
            if (!isSubscribeStart(PROPERTY_NAME_CAR_DATA_GPS)) {
                return;
            }
            if (mVehicleDataProvider == null) {
                LogUtil.debug(TAG, "sendVehicleGps mVehicleDataProvider is null");
                return;
            }
            GpsStatus gpsStatus = mVehicleDataProvider.getVehicleGpsStatus();
            if (gpsStatus == null) {
                LogUtil.debug(TAG, "sendVehicleGps gpsStatus is null");
                return;
            }
            int numberInUse = 0;
            for (GpsSatellite satellite : gpsStatus.getSatellites()) {
                ++numberInUse;
            }

            Location location = mVehicleDataProvider.getLastLocation();
            if (location != null) {
                int antennaState = numberInUse > 0 ? 1 : -1;
                int latitude = (int)(location.getLatitude() * LATITUDE_FACTOR);
                int longitude = (int)(location.getLongitude() * LONGITUDE_FACTOR);
                int altitude = (int)(location.getAltitude() * ALTITUDE_FACTOR);
                int speed = (int)(location.getSpeed() * SPEED_FACTOR);
                int heading = (int)(location.getBearing() * BEARING_FACTOR);
                int pdop = (int)(location.getAccuracy() * ACCURACY_FACTOR);
                int satsUsed = numberInUse;
                int statsVisible = numberInUse;

                locationInfo.setAntennaState(antennaState);
                locationInfo.setLatitude(latitude);
                locationInfo.setLongitude(longitude);
                locationInfo.setAltitude(altitude);
                locationInfo.setSpeed(speed);
                locationInfo.setHeading(heading);
                locationInfo.setPdop(pdop);
                locationInfo.setSatsUsed(satsUsed);
                locationInfo.setStatsVisible(statsVisible);

                if (mDebugSensor && mGpsLogCount >= SENSOR_LOG_MAX_COUNT) {
                    mGpsLogCount = 0;
                    LogUtil.info(TAG, "sendVehicleGps antennaState:"
                                + locationInfo.getAntennaState()
                                + " latitude:" + locationInfo.getLatitude()
                                + " longitude:" + locationInfo.getLongitude());
                    LogUtil.info(TAG, "sendVehicleGps altitude:"
                                + locationInfo.getAltitude()
                                + " speed:" + locationInfo.getSpeed()
                                + " heading:" + locationInfo.getHeading());
                    LogUtil.info(TAG, "sendVehicleGps pdop:"
                                + locationInfo.getPdop()
                                + " satsUsed:" + locationInfo.getSatsUsed()
                                + " statsVisible:" + locationInfo.getStatsVisible());
                }
                mGpsLogCount++;
                ConnectivityManager.getInstance().sendVehicleGps(locationInfo);
            } else {
                // LogUtil.info(TAG, "mVehicleDataProvider.getLastLocation() return null");
            }
        }

        protected void cancel() {
            isRunning = false;
            ProjectionProperties.getInstance().set(PROPERTY_NAME_CAR_DATA_GPS,"0");
            LogUtil.info(TAG, "SendGpsDataToMdThread is cancel");
        }

        @Override
        public void run() {
            isRunning = true;
            LogUtil.verbose(TAG, "SendGpsDataToMdThread start");
            while (isRunning) {
                try {
                    Thread.sleep(SLEEP_INTERVAL_GPS);
                } catch (InterruptedException exception) {
                    LogUtil.verbose(TAG, "InterruptedException1:"
                                    + exception.toString());
                    Thread.currentThread().interrupt();
                }

                sendVehicleGps();
            }
        }
    }

    private void sendGearToMd(Boolean isReverse) {
        LogUtil.info(TAG,"sendGearToMd:" + isReverse + " mVehicleGear: " + mVehicleGear);
        if (!isSubscribeStart(PROPERTY_NAME_CAR_DATA_GEAR)) {
            return;
        }
        if (isReverse) {
            if (GEAR_REVERSE != mVehicleGear) {
                ConnectivityManager.getInstance().sendVehicleGear(GEAR_REVERSE);
                mVehicleGear = GEAR_REVERSE;
            }
        } else {
            if (GEAR_DRIVE != mVehicleGear) {
                ConnectivityManager.getInstance().sendVehicleGear(GEAR_DRIVE);
                mVehicleGear = GEAR_DRIVE;
            }
        }
    }

    @Override
    public void onVehicleNightModeChanged(boolean nightMode) {
    }

    @Override
    public void onMicMuteHwKeyChanged(boolean status) {
    }

    @Override
    public void onVrHwKeyChanged(boolean status) {
    }

    @Override
    public void onPickUpHwKeyChanged(boolean status) {
    }

    @Override
    public void onReverseChanged(Boolean isReverse) {
        LogUtil.info(TAG,"onReverseChanged isReverse: " + isReverse);
        sendGearToMd(isReverse);
    }

    @Override
    public void onVehicleInfoReceived(boolean info, boolean serialNum) {
    }

    @Override
    public void onVehicleGearChanged(VehicleGear gear) {
        LogUtil.info(TAG,"onVehicleGearChanged gear: " + gear);
        if (VehicleGear.VEHICLE_GEAR_R == gear) {
            sendGearToMd(true);
        } else {
            sendGearToMd(false);
        }
    }

    @Override
    public void onVehicleParkingBreakChanged(boolean parking) {
    }

    @Override
    public void onVehicleDrivingStatusChanged(VehicleDrivingStatus status) {
    }

    @Override
    public void onVehicleOdometerChanged(int meter) {
    }

    @Override
    public void onVehicleFuelStatusChanged(VehicleFuelData fuelData) {
    }

    @Override
    public void onDoorStatusChanged(boolean[] doorStatus) {
    }

    @Override
    public void onTyreStatusChanged(float[] tyreStatus) {
    }
}
