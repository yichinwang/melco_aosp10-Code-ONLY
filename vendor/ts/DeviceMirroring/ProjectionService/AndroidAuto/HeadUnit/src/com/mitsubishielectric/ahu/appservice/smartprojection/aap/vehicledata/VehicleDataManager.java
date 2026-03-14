/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    VehicleDataManager.java
/// @brief    VehicleDataManager.
/// @details  Report vehicle data to GAL.
/// @version 1.0
/// @author  guoxin
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               guoxin         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.aap.vehicledata;

import com.google.android.projection.protocol.SensorSource;
import com.google.android.projection.proto.Protos.DrivingStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.sink.GalIntegration;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleGear;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleGyroscopeData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleAccelerometerData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleFuelData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst.VehicleDrivingStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.common.AapConfig;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.AapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothController;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.LocationListener;
import android.location.Location;
import android.location.LocationManager;
import android.location.GpsStatus;
import android.location.GpsSatellite;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.math.BigDecimal;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.InputStreamReader;

import static com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst.VehicleDrivingStatus.DRIVING_STATUS_UNDER_THREE_PARKINGBREAK_AND_P;
import static com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst.VehicleDrivingStatus.DRIVING_STATUS_UNDER_THREE;
import static com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst.VehicleDrivingStatus.DRIVING_STATUS_EXCEED_FIVE;

/**
 * Manages several sources of sensor data and triggers periodic updates. Allows subscribers to get
 * this data. Sends sensors to the GAL.
 */
public class VehicleDataManager implements VehicleDataListener {
    private static final String TAG = VehicleDataManager.class.getSimpleName();
    private static final String SIMULATIONLOCATIONPATH = "/sdcard/location.txt";
    public static final String SINK_PROVIDER = "Sink";
    private static final int INVALID_VALUE = -1000;
    private static VehicleDataManager mVehicleDataManager;
    private boolean mIsNeedReportRpm = false;
    private VehicleDataProvider mVehicleDataProvider = null;
    private GalIntegration mGal;
    private Context mContext;
    private final Set<Integer> mSupportedSensors = new HashSet<Integer>();
    private SimulationGuidanceThread mSimulationGuidanceThread = null;
    private SendVehicleThread mSendVehicleThread = null;
    private int mLastGearData = INVALID_VALUE;

    private boolean mIsSendFuel = false;
    private boolean mIsSendOdometer = false;
    private boolean mIsSendParkingBrake = false;
    private boolean mIsSendDoor = false;
    private boolean mIsSendRpm = false;
    private boolean mIsSendEnvironment = false;
    private boolean mIsSendGear = false;
    private AapController mAapController = null;
    /**
     * Get instance of sensor manager.
     */
    public static synchronized VehicleDataManager getInstance() {
        if (mVehicleDataManager == null) {
            mVehicleDataManager = new VehicleDataManager();
        }
        return mVehicleDataManager;
    }

    /**
     * Init sensor manager.
     */
    public void initSensorManager(Context context,
        GalIntegration gal, VehicleDataProvider vehicleDataProvider) {
        LogUtil.info(TAG, "initSensorManager.");
        mVehicleDataProvider = vehicleDataProvider;
        boolean isDt25 = false;
        if (mVehicleDataProvider != null) {
            mVehicleDataProvider.addVehicleDataListener(this);
            String vehicleMode = mVehicleDataProvider.getVehicleMode();
            isDt25 = ((VehicleConst.DT25).equals(vehicleMode)) ? true : false;
            LogUtil.info(TAG, "initSensorManager vehicleMode:" + vehicleMode
                + " isDt25:" + isDt25);
        }
        mGal = gal;
        mContext = context;
        mAapController = AapController.getInstance();
        if (mAapController != null) {
            if (mAapController.getSensorIsAvailable(FeatureSet.FEATURE_RPM.getFeatureId())) {
                mIsSendRpm = true;
                mSupportedSensors.add(SensorSource.SENSOR_TYPE_RPM);
            }
            if (mAapController.getSensorIsAvailable(FeatureSet.FEATURE_CURRENT_GEAR.getFeatureId())) {
                mIsSendGear = true;
                mSupportedSensors.add(SensorSource.SENSOR_TYPE_GEAR);
            }
            if (mAapController.getSensorIsAvailable(FeatureSet.FEATURE_PARKING_BRAKE.getFeatureId())) {
                mIsSendParkingBrake = true;
                mSupportedSensors.add(SensorSource.SENSOR_TYPE_PARKING_BRAKE);
            }
            if (mAapController.getSensorIsAvailable(FeatureSet.FEATURE_ODO_METER.getFeatureId())) {
                mIsSendOdometer = true;
                mSupportedSensors.add(SensorSource.SENSOR_TYPE_ODOMETER);
            }
            if (isDt25) {
                if (mAapController.getSensorIsAvailable(
                    FeatureSet.FEATURE_PROJECTION_FUEL_TYPE.getFeatureId())) {
                    mIsSendFuel = true;
                    mSupportedSensors.add(SensorSource.SENSOR_TYPE_FUEL);
                }
            } else {
                if (mAapController.getSensorIsAvailable(
                    FeatureSet.FEATURE_FUEL_LEVEL_LOW.getFeatureId())) {
                    mIsSendFuel = true;
                    mSupportedSensors.add(SensorSource.SENSOR_TYPE_FUEL);
                }
            }
            if (mAapController.getSensorIsAvailable(FeatureSet.FEATURE_PASSENGER_PRESENCE.getFeatureId())) {
                mSupportedSensors.add(SensorSource.SENSOR_TYPE_PASSENGER_DATA);
            }
            if (mAapController.getSensorIsAvailable(FeatureSet.FEATURE_DOOR_STATUS.getFeatureId())
                || mAapController.getSensorIsAvailable(FeatureSet.FEATURE_TRUNK_STATUS.getFeatureId())
                || mAapController.getSensorIsAvailable(FeatureSet.FEATURE_HOOD_STATUS.getFeatureId())) {
                mIsSendDoor = true;
                mSupportedSensors.add(SensorSource.SENSOR_TYPE_DOOR_DATA);
            }
            if (mAapController.getSensorIsAvailable(FeatureSet.FEATURE_ENVIRONMENT_DATA_TEMPERATURE.getFeatureId())) {
                mIsSendEnvironment = true;
                mSupportedSensors.add(SensorSource.SENSOR_TYPE_ENVIRONMENT);
            }
            if (mAapController.getSensorIsAvailable(FeatureSet.FEATURE_TIRE_PRESSURE.getFeatureId())) {
                mSupportedSensors.add(SensorSource.SENSOR_TYPE_TIRE_PRESSURE_DATA);
            }
            int targetTempFeatureId = FeatureSet.FEATURE_HVAC_DATA_TARGET_TEMPERATURE.getFeatureId();
            int currentTempFeatureId = FeatureSet.FEATURE_HVAC_DATA_CURRENT_TEMPERATURE.getFeatureId();
            if (mAapController.getSensorIsAvailable(targetTempFeatureId)
                || mAapController.getSensorIsAvailable(currentTempFeatureId)) {
                mSupportedSensors.add(SensorSource.SENSOR_TYPE_HVAC);
            }
        }
        mSupportedSensors.add(SensorSource.SENSOR_TYPE_LOCATION);
        mSupportedSensors.add(SensorSource.SENSOR_TYPE_GPS_SATELLITE_DATA);
        mSupportedSensors.add(SensorSource.SENSOR_TYPE_GYROSCOPE_DATA);
        mSupportedSensors.add(SensorSource.SENSOR_TYPE_ACCELEROMETER_DATA);
        mSupportedSensors.add(SensorSource.SENSOR_TYPE_SPEED);
        mSupportedSensors.add(SensorSource.SENSOR_TYPE_DRIVING_STATUS);
        mSupportedSensors.add(SensorSource.SENSOR_TYPE_NIGHT_MODE);
        LogUtil.info(TAG, "mSupportedSensorsAll:" + mSupportedSensors);
        LogUtil.info(TAG, "mIsSendFuel:" + mIsSendFuel + " mIsSendOdometer:" + mIsSendOdometer
            + " mIsSendParkingBrake:" + mIsSendParkingBrake + " mIsSendDoor:" + mIsSendDoor
            + " mIsSendRpm:" + mIsSendRpm + " mIsSendEnvironment:" + mIsSendEnvironment
            + " mIsSendGear:" + mIsSendGear);
        mLastGearData = INVALID_VALUE;
        mSimulationNavi = false;
    }

    @Override
    public void onVehicleNightModeChanged(boolean nightMode) {
        if (isAapConnected()) {
            reportNightModeData(nightMode);
        }
    }

    @Override
    public void onMicMuteHwKeyChanged(boolean status) {
        // todo

    }

    @Override
    public void onVrHwKeyChanged(boolean status) {
        boolean isHasNativeVr = isHasNativeNaviVr();
        int isUniqueCoreSteeringWheel
            = VehicleDataProvider.getInstance(mContext).getUniqueCoreSteeringWheelStatus();
        LogUtil.info(TAG, "onVrHwKeyChanged isHasNativeNaviVr: " + isHasNativeVr
            + " isUniqueCoreSteeringWheel:" + isUniqueCoreSteeringWheel);
        if (isHasNativeVr && isAapConnected()) {
            if (isSpecialHandleMode()) {
                if (isUniqueCoreSteeringWheel == VehicleConst.ABSENT) {
                    AapController.getInstance().onVrHwKeyChanged(status);
                }
            } else {
                AapController.getInstance().onVrHwKeyChanged(status);
            }
        }
    }

    @Override
    public void onPickUpHwKeyChanged(boolean status) {
        boolean isHasNativeVr = isHasNativeNaviVr();
        boolean isIncomingStatus = BluetoothController.getInstance().getIsIncomingStatus();
        LogUtil.info(TAG, "isIncomingStatus: " + isIncomingStatus);
        int isUniqueCoreSteeringWheel
            = VehicleDataProvider.getInstance(mContext).getUniqueCoreSteeringWheelStatus();
        LogUtil.info(TAG, "onPickUpHwKeyChanged isHasNativeNaviVr: " + isHasNativeVr
            + " isUniqueCoreSteeringWheel:" + isUniqueCoreSteeringWheel);
        if (isHasNativeVr
            && isAapConnected()) {
            if (isSpecialHandleMode()) {
                if (isUniqueCoreSteeringWheel == VehicleConst.PRESENT) {
                    if (isIncomingStatus) {
                        LogUtil.info(TAG, "Incomming status don't handle pick up key ");
                    } else {
                        AapController.getInstance().onVrHwKeyChanged(status);
                    }
                }
            } else if (isDt25()) {
                AapController.getInstance().onVrHwKeyChanged(status);
            }
        }
    }

    @Override
    public void onReverseChanged(Boolean isReverse) {
        if (mVehicleDataProvider.checkIsUseReverseGearSts()) {
            VehicleGear gear = VehicleGear.VEHICLE_GEAR_P;
            if (isReverse) {
                gear = VehicleGear.VEHICLE_GEAR_R;
            } else {
                gear = VehicleGear.VEHICLE_GEAR_P;
            }
            reportGearData(gear);
        }
    }

    @Override
    public void onVehicleInfoReceived(boolean info, boolean serialNum) {
        // for carplay, donothing.
    }

    @Override
    public void onVehicleGearChanged(VehicleGear gear) {
        if (isAapConnected()) {
            reportGearData(gear);
        }
    }

    @Override
    public void onVehicleParkingBreakChanged(boolean parking) {
        if (isAapConnected()) {
            reportParkingBrakeData(parking);
        }
    }

    @Override
    public void onVehicleDrivingStatusChanged(VehicleDrivingStatus status) {
        if (mVehicleDataProvider.checkIsUpdateDrivingStatusCarlines()
            && (mVehicleDataProvider.getVehicleGear() == VehicleGear.VEHICLE_GEAR_R
            || mVehicleDataProvider.getReverseStatus())) {
            status = VehicleDrivingStatus.DRIVING_STATUS_EXCEED_FIVE;
        }
        if (isAapConnected()) {
            reportDrivingStatusData(status);
        }
    }

    @Override
    public void onVehicleOdometerChanged(int meter) {
        if (isAapConnected()) {
            reportOdometerData((double)meter, false, 0);
        }
    }

    @Override
    public void onVehicleFuelStatusChanged(VehicleFuelData fuelData) {
        if (isAapConnected()) {
            reportFuelData(fuelData);
        }
    }

    @Override
    public void onDoorStatusChanged(boolean[] doorStatus) {
        if (isAapConnected()) {
            reportDoorStatus(doorStatus);
        }
    }

    @Override
    public void onTyreStatusChanged(float[] tyreStatus) {
        if (isAapConnected()) {
            reportTyreStatus(tyreStatus);
        }
    }

    /**
     * Register Sensor Listener.
     */
    public void registerSensorListener() {
        LogUtil.info(TAG,"registerSensorListener is start!");
        if (mVehicleDataProvider != null) {
            mVehicleDataProvider.registerSensorListener();
        }
    }


    /**
     * Unregister Sensor Listener.
     */
    public void unregisterSensorListener() {
        LogUtil.info(TAG,"unregisterSensorListener is start!");
        if (mVehicleDataProvider != null) {
            mVehicleDataProvider.unregisterSensorListener();
        }
    }

    /**
     * Report Vehicle Data for when connecting for the first time.
     */
    public void reportVehicleData() {
        if (mVehicleDataProvider != null) {
            LogUtil.verbose(TAG, "Report Vehicle Data for first time : NightMode:"
                    + mVehicleDataProvider.isNightMode()
                    + " Gear:" + mVehicleDataProvider.getGearPosition().ordinal()
                    + " Parking:" + mVehicleDataProvider.isParkingBreak());
            reportNightModeData(mVehicleDataProvider.isNightMode());
            if (mVehicleDataProvider.checkIsUseReverseGearSts()) {
                VehicleGear vehicleGear = VehicleGear.VEHICLE_GEAR_P;
                if (mVehicleDataProvider.getReverseStatus()) {
                    vehicleGear = VehicleGear.VEHICLE_GEAR_R;
                } else {
                    vehicleGear = VehicleGear.VEHICLE_GEAR_P;
                }
                reportGearData(vehicleGear);
            } else {
                reportGearData(mVehicleDataProvider.getGearPosition());
            }
            reportParkingBrakeData(mVehicleDataProvider.isParkingBreak());
            reportDoorStatus(mVehicleDataProvider.getDoorStatus());
            // reportTyreStatus(mVehicleDataProvider.getTyreStatus());
            reportOdometerData((double)mVehicleDataProvider.getOdometer(), false, 0);
            reportFuelData(mVehicleDataProvider.getVehicleFuelData());
        }
    }

    /**
     * Start Send Driving Status.
     */
    public void startSendDrivingStatus() {
        LogUtil.verbose(TAG, "startSendDrivingStatus is invoke!");
        if (mVehicleDataProvider != null) {
            VehicleDrivingStatus status = mVehicleDataProvider.getDrivingStatus();
            // For AA, when the following conditions are met,
            // limit DRIVING_STATUS_EXCEED_FIVE should be sent instead of DRIVING_STATUS_UNDER_THREE.
            // Refer to CACAQ-16274 and CACDF-104027.
            if (mVehicleDataProvider.checkIsUpdateDrivingStatusCarlines()
                && (mVehicleDataProvider.getVehicleGear() == VehicleGear.VEHICLE_GEAR_R
                || mVehicleDataProvider.getReverseStatus())) {
                status = VehicleDrivingStatus.DRIVING_STATUS_EXCEED_FIVE;
            }
            reportDrivingStatusData(status);
        }
    }

    /**
     * Get supported sensors.
     */
    public List<Integer> getSupportedSensors() {
        return new ArrayList<Integer>(mSupportedSensors);
    }

    /**
     * Report Accelerometer to the GAL.
     */
    private void reportAccelerometerData(float accelerationX,
        float accelerationY, float accelerationZ) {
        // LogUtil.info(TAG, "Report Accelerometer Data to the GAL "
        //     + accelerationX
        //    + " accelerationY:" + accelerationY
        //     + " accelerationZ:" + accelerationZ
        //     + " connect status:" + AapController.getLinkStatus());
        if (isAapConnected()) {
            if (mGal != null && mGal.sensors != null) {
                mGal.sensors.reportAccelerometerData(true, accelerationX,
                        true, accelerationY, true, accelerationZ);
            }
        }
    }

    /**
     * Report Fuel to the GAL.
     */
    private void reportFuelData(VehicleFuelData fuelData) {
        // LogUtil.info(TAG, "Report Fuel Data to the GAL "
        //    + fuelData.getFuelStatus()
        //    + " LowFuelStatus:" + fuelData.getLowFuelStatus()
        //    + " connect status:" + isAapConnected());
        if (isAapConnected() && mIsSendFuel) {
            // LogUtil.info(TAG, "Report sensor status mIsSendFuel" + mIsSendFuel);
            if (mGal != null && mGal.sensors != null) {
                mGal.sensors.reportFuelData(true,fuelData.getFuelStatus(),
                        false, 0, true, fuelData.getLowFuelStatus());
            }
        }
    }

    /**
     * Report Odometer to the GAL.
     */
    private void reportOdometerData(double kmsE1, boolean hasTripKms, double tripKms) {
        // LogUtil.info(TAG, "Report Odometer Data to the GAL "
        //     + kmsE1 + " hasTripKms:" + hasTripKms + " tripKms:" + tripKms
        //     + " connect status:" + isAapConnected());
        if (isAapConnected() && mIsSendOdometer) {
            // LogUtil.info(TAG, "Report sensor status mIsSendOdometer" + mIsSendOdometer);
            if (mGal != null && mGal.sensors != null) {
                mGal.sensors.reportOdometerData(kmsE1, hasTripKms, tripKms);
            }
        }
    }

    /**
     * Report ParkingBrake to the GAL.
     */
    private void reportParkingBrakeData(boolean engaged) {
        if (isAapConnected() && mIsSendParkingBrake) {
            // LogUtil.info(TAG, "Report sensor status mIsSendParkingBrake" + mIsSendParkingBrake);
            if (mGal != null && mGal.sensors != null) {
                mGal.sensors.reportParkingBrakeData(engaged);
            }
        }
    }

    /**
     * Report DrivingStatus to the GAL.
     */
    private void reportDrivingStatusData(VehicleDrivingStatus drivingStatus) {
        LogUtil.info(TAG, "Report Driving Status Data to the GAL "
                + drivingStatus + " connect status:" + isAapConnected());
        if (isAapConnected()) {
            if (mGal != null && mGal.sensors != null) {
                switch (drivingStatus) {
                    case DRIVING_STATUS_UNDER_THREE_PARKINGBREAK_AND_P:
                        LogUtil.info(TAG, "report Driving Status 0x00001");
                        mGal.sensors.reportDrivingStatusData(
                            DrivingStatus.DRIVE_STATUS_NO_VIDEO.getNumber());
                        break;
                    case DRIVING_STATUS_UNDER_THREE:
                        LogUtil.info(TAG, "report Driving Status 0x01001");
                        mGal.sensors.reportDrivingStatusData(
                            DrivingStatus.DRIVE_STATUS_NO_VIDEO.getNumber()
                            | DrivingStatus.DRIVE_STATUS_NO_CONFIG.getNumber());
                        break;
                    case DRIVING_STATUS_EXCEED_FIVE:
                        LogUtil.info(TAG, "report Driving Status 0x01011");
                        mGal.sensors.reportDrivingStatusData(
                            DrivingStatus.DRIVE_STATUS_NO_VIDEO.getNumber()
                            | DrivingStatus.DRIVE_STATUS_NO_KEYBOARD_INPUT.getNumber()
                            | DrivingStatus.DRIVE_STATUS_NO_CONFIG.getNumber());
                        break;
                    default:
                        break;
                }
            }
        }
    }

    /**
     * Report GPS location to the GAL.
     */
    private void reportLocation(Location location) {
        // LogUtil.info(TAG, "Report GPS location to the GAL.");
        if (isAapConnected()) {
            if (mGal != null && mGal.sensors != null) {
                mGal.sensors.reportLocation(location);
            }
        }
    }

    /**
     * Report speed to the GAL.
     */
    private void reportSpeedData(float speed) {
        //LogUtil.info(TAG, "Report speed to the GAL. Speed value :" + speed);
        if (isAapConnected()) {
            if (mGal != null && mGal.sensors != null) {
                VehicleGear gear = mVehicleDataProvider.getGearPosition();
                boolean reverseStatus = mVehicleDataProvider.getReverseStatus();
                if (gear == VehicleGear.VEHICLE_GEAR_R || reverseStatus) {
                    float reverSpeed = 
                        BigDecimal.valueOf(speed).multiply(BigDecimal.valueOf(-1)).floatValue();
                    mGal.sensors.reportSpeedData(reverSpeed,
                            /* hasCruiseEnaged */ false, /* cruiseEngaged */ false,
                            /* hasCruiseSetSpeed */ false, /* cruiseSetSpeed */ 0);
                } else {
                    mGal.sensors.reportSpeedData(speed,
                            /* hasCruiseEnaged */ false, /* cruiseEngaged */ false,
                            /* hasCruiseSetSpeed */ false, /* cruiseSetSpeed */ 0);
                }
            }
        }
    }

    /**
     * Report speed to the GAL.
     */
    private void reportEngineSpeedData(double speed) {
        if (isAapConnected() && mIsSendRpm) {
            // LogUtil.info(TAG, "Report sensor status mIsSendRpm" + mIsSendRpm);
            if (mGal != null && mGal.sensors != null) {
                mGal.sensors.reportRpmData(speed);
            }
        }
    }

    /**
     * Report Celsius temperature to the GAL.
     */
    private void reportTemperatureData(float temper) {
        if (isAapConnected() && mIsSendEnvironment) {
            // LogUtil.info(TAG, "Report sensor status mIsSendEnvironment" + mIsSendEnvironment);
            if (mGal != null && mGal.sensors != null) {
                mGal.sensors.reportEnvironmentData(true, temper, false, 0, false, 0);
            }
        }
    }

    /**
     * Report door status to the GAL.
     */
    private void reportDoorStatus(boolean[] doorStatus) {
        if (isAapConnected() && mIsSendDoor) {
            // LogUtil.info(TAG, "Report sensor status mIsSendDoor" + mIsSendDoor);
            if (mGal != null && mGal.sensors != null) {
                mGal.sensors.reportDoorData(false, false, false, false, doorStatus);
            }
        }
    }

    /**
     * Report tyre status to the GAL.
     */
    private void reportTyreStatus(float[] tyreStatus) {
        //LogUtil.info(TAG, "Report tyre status");
        //if (isAapConnected() && (mIs500BevCar || mIsSendDoorAndTemp)) {
            //if (mGal != null && mGal.sensors != null) {
                //mGal.sensors.reportTirePressureData(tyreStatus);
            //}
        //}
    }

    /**
     * Is need report speed to the GAL.
     */
    private boolean isNeedReportRpmData() {
        boolean isNeed = true;
        if (mVehicleDataProvider != null) {
            String vehicleMode = mVehicleDataProvider.getVehicleMode();
            if (vehicleMode != null && vehicleMode.equals(VehicleConst.BEV_332)) {
                isNeed = false;
            }
        }
        return isNeed;
    }

    /**
     * Report gear to the GAL.
     */
    private void reportGearData(VehicleGear gear) {
        LogUtil.info(TAG, "Report gear to the GAL. Gear value :" + gear);
        int aapGear = SensorSource.GEAR_PARK;
        switch (gear) {
            case VEHICLE_GEAR_AVAIABLE:
            case VEHICLE_GEAR_P:
                aapGear = SensorSource.GEAR_PARK;
                break;
            case VEHICLE_GEAR_R:
                aapGear = SensorSource.GEAR_REVERSE;
                break;
            case VEHICLE_GEAR_N:
                aapGear = SensorSource.GEAR_NEUTRAL;
                break;
            case VEHICLE_GEAR_D:
            case VEHICLE_GEAR_L:
            case VEHICLE_GEAR_TIP_AUTOSTICK:
            case VEHICLE_GEAR_PLUS:
            case VEHICLE_GEAR_MINUS:
            case VEHICLE_GEAR_SPORT:
                aapGear = SensorSource.GEAR_DRIVE;
                break;
            default:
                LogUtil.warning(TAG, "Skip gears with no meaning for aap: " + gear);
                break;
        }
        if (mLastGearData == aapGear) {
            LogUtil.warning(TAG, "Don't report the same gear to MD " + gear);
            return;
        }
        if (isAapConnected() && mIsSendGear) {
            // LogUtil.info(TAG, "Report sensor status mIsSendGear" + mIsSendGear);
            if (mGal != null && mGal.sensors != null) {
                mGal.sensors.reportGearData(aapGear);
                mLastGearData = aapGear;
            }
        }
    }

    /**
     * Report day or night  to the GAL.
     */
    private void reportNightModeData(boolean nightMode) {
        LogUtil.info(TAG, "Report night mode  to the GAL. Night mode :" + nightMode
            + " connect Status:" + isAapConnected());
        if (isAapConnected()) {
            if (mGal != null && mGal.sensors != null) {
                mGal.sensors.reportNightModeData(nightMode);
            }
        }
    }

    /**
     * Report gyro data to the GAL.
     */
    private void reportGyroscopeData(
            float rotationSpeedX, float rotationSpeedY, float rotationSpeedZ) {
        // LogUtil.info(TAG, "Report Gyro scope  to the GAL.");
        if (isAapConnected()) {
            if (mGal != null && mGal.sensors != null) {
                mGal.sensors.reportGyroscopeData(true, rotationSpeedX,
                        true, rotationSpeedY, true, rotationSpeedZ);
            }
        }
    }

    /**
     * Report GPS Satellite data to the GAL.
     */
    private void reportGpsSatelliteData(GpsStatus status) {
        // LogUtil.info(TAG, "Report GPS Satellite to the GAL.");
        if (status == null) {
            if (isAapConnected()) {
                int useSatellite = mSimulationNavi ? 1 : 0;
                if (mGal != null && mGal.sensors != null) {
                    mGal.sensors.reportGpsSatelliteData(useSatellite, false,
                            0, null, null, null, null, null);
                }
            }
            return;
        }

        int numberInView = 0;
        int numberInUse = 0;
        for (GpsSatellite satellite : status.getSatellites()) {
            ++numberInView;
            if (satellite.usedInFix()) {
                ++numberInUse;
            }
        }
        int[] prn = new int[numberInView];
        float[] snr = new float[numberInView];
        boolean[] usedInFix = new boolean[numberInView];
        float[] azimuth = new float[numberInView];
        float[] elevation = new float[numberInView];
        int index = 0;
        for (GpsSatellite satellite : status.getSatellites()) {
            prn[index] = satellite.getPrn();
            snr[index] = satellite.getSnr();
            usedInFix[index] = satellite.usedInFix();
            azimuth[index] = satellite.getAzimuth();
            elevation[index] = satellite.getElevation();
            index++;
        }
        if (isAapConnected()) {
            if (mGal != null && mGal.sensors != null) {
                mGal.sensors.reportGpsSatelliteData(numberInUse, true,
                        numberInView, prn, snr, usedInFix, azimuth, elevation);
            }
        }
    }

    /**
     * Start Send Vehicle Thread thread.
     */
    public void startSendVehicleThread() {
        LogUtil.verbose(TAG, "startSendVehicleThread is invoke!");
        if (mSendVehicleThread != null) {
            stopSendVehicleThread();
        }
        mSendVehicleThread = new SendVehicleThread();
        mSendVehicleThread.start();
    }

    /**
     * Stop SendVehicleThread thread.
     */
    public void stopSendVehicleThread() {
        LogUtil.verbose(TAG, "stopSendVehicleThread is invoke!");
        if (mSendVehicleThread != null) {
            try {
                mSendVehicleThread.finishFocusThread();
                mSendVehicleThread.join();
            } catch (InterruptedException exception) {
                exception.printStackTrace();
                LogUtil.verbose(TAG, "stopSendVehicleThread InterruptedException:"
                    + exception.toString());
                Thread.currentThread().interrupt();
            }
            mSendVehicleThread = null;
        }
    }

    public class SendVehicleThread extends Thread {
        private boolean sendVehicleFlag = true;
        private int count = 0;

        public void finishFocusThread() {
            sendVehicleFlag = false;
            count = 0;
        }

        @Override
        public void run() {
            LogUtil.verbose(TAG, "SendVehicleThread run");
            while (sendVehicleFlag && !Thread.currentThread().isInterrupted()) {
                if (mVehicleDataProvider != null) {
                    VehicleGyroscopeData vehicleGyroscopeData
                        = mVehicleDataProvider.getVehicleGyroscopeData();
                    reportGyroscopeData(vehicleGyroscopeData.getRotationSpeedX(),
                        vehicleGyroscopeData.getRotationSpeedY(),
                        vehicleGyroscopeData.getRotationSpeedZ());
                    reportSpeedData(mVehicleDataProvider.getSpeed());
                    reportEngineSpeedData(mVehicleDataProvider.getEngineSpeed());
                    VehicleAccelerometerData vehicleAccelerometerData
                        = mVehicleDataProvider.getVehicleAccelerometerData();
                    reportAccelerometerData(vehicleAccelerometerData.getAccelerationX(),
                        vehicleAccelerometerData.getAccelerationY(),
                        vehicleAccelerometerData.getAccelerationZ());
                    count++;
                    if (count >= AapConfig.SEND_VEHICLE_COUNT) {
                        count = 0;
                        if (!mSimulationNavi) {
                            reportGpsSatelliteData(mVehicleDataProvider.getVehicleGpsStatus());
                            reportLocation(mVehicleDataProvider.getLastLocation());
                        }
                        reportTemperatureData(mVehicleDataProvider.getCelsiusTemper());
                    }
                }
                try {
                    Thread.sleep(AapConfig.SLEEP_100);
                } catch (InterruptedException exception) {
                    LogUtil.verbose(TAG, "SendVehicleThread InterruptedException:"
                        + exception.toString());
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    /**
     * release sensor.
     */
    public void releaseSensor() {
        if (mVehicleDataProvider != null) {
            mVehicleDataProvider.removeVehicleDataListener(this);
        }
        stopSendVehicleThread();
        stopSimulationGuidance();
        unregisterSensorListener();
        if (mSupportedSensors != null) {
            mSupportedSensors.clear();
        }
        mLastGearData = INVALID_VALUE;
        mSimulationNavi = false;
        mIsNeedReportRpm = false;
    }

    private boolean isAapConnected() {
        return AapController.getInstance().isAapConnected();
    }

    //for test start
    private boolean mSimulationNavi = false;

    /**
     * Start Simulation Guidance thread.
     */
    public void startSimulationGuidance() {
        mSimulationNavi = true;
        LogUtil.verbose(TAG, "Test: startSimulationGuidance is invoke!" + mSimulationNavi);
        if (mSimulationGuidanceThread != null) {
            stopSimulationGuidance();
        }
        mSimulationGuidanceThread = new SimulationGuidanceThread();
        mSimulationGuidanceThread.start();
    }

    /**
     * Stop Simulation Guidance thread.
     */
    public void stopSimulationGuidance() {
        mSimulationNavi = false;
        LogUtil.verbose(TAG, "Test: stopSimulationGuidance is invoke!" + mSimulationNavi);
        if (mSimulationGuidanceThread != null) {
            mSimulationGuidanceThread.finish();
            mSimulationGuidanceThread.interrupted();
            // TODO: Add thread join later.
            mSimulationGuidanceThread = null;
        }
    }

    public class SimulationGuidanceThread extends Thread {
        private boolean simulationFlag = true;

        public void finish() {
            simulationFlag = false;
        }

        @Override
        public void run() {
            LogUtil.verbose(TAG, "SimulationGuidanceThread run");
            while (simulationFlag && !Thread.currentThread().isInterrupted()) {
                // LogUtil.verbose(TAG, "DrivingStatusDataThread reportDrivingStatusData!");
                LogUtil.info(TAG, "Test: readSimulationData");
                readSimulationData(SIMULATIONLOCATIONPATH);
                try {
                    Thread.sleep(AapConfig.SLEEP_1000);
                } catch (InterruptedException exception) {
                    LogUtil.verbose(TAG, "SimulationGuidanceThread InterruptedException:"
                        + exception.toString());
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    /**
     * Read Simulation Data from txt file.
     */
    public String readSimulationData(String strFilePath) {
        String path = strFilePath;
        File file = new File(path);
        if (file.isDirectory()) {
            LogUtil.info(TAG, "The File doesn't not exist.");
        } else {
            try (BufferedReader buffreader = new BufferedReader(new FileReader(file))) {
                String line;
                /// Split the guidance info to get the latitude and longitude
                /// Guidance info format: In one line, the second is longitude
                /// the third is latitude, the other place not in use
                /// Detail data as follow:
                /// 2,113.944937,22.541040,11.250000,183.800003,9.000000,2014:3:17:16:54:11
                /// 2,113.944964,22.540951,10.500000,177.300003,10.000000,2014:3:17:16:54:12
                while ((line = buffreader.readLine()) != null && mSimulationNavi) {
                    // LogUtil.info(TAG, "Test: line  :" + line);
                    String [] data = line.split(",");
                    Location location = new Location(SINK_PROVIDER);
                    BigDecimal minLatitude = new BigDecimal(data[2]);
                    double minlat = minLatitude.doubleValue();
                    BigDecimal maxLongitude = new BigDecimal(data[1]);
                    double minlon = maxLongitude.doubleValue();
                    // LogUtil.verbose(TAG, "SimulationGuidanceThread minlat1:" + minlat
                    //    + " maxlng:" + minlon);
                    location.setLatitude(minlat);
                    location.setLongitude(minlon);
                    reportGpsSatelliteData(null);
                    reportLocation(location);
                    SystemClock.sleep(AapConfig.SLEEP_1000);
                }
                LogUtil.info(TAG, "Test: buffreader.close()");
            } catch (FileNotFoundException exception) {
                LogUtil.info(TAG, "The File doesn't not exist.");
            } catch (IOException exception) {
                LogUtil.info(TAG, exception.getMessage());
            }
        }
        return strFilePath;
    }

    /**
     * check Simulation Data file exist.
     */
    public boolean checkSimulationFileExists() {
        File file = new File(SIMULATIONLOCATIONPATH);
        if (file.exists()) {
            return true;
        } else {
            return false;
        }
    }
    //for test end

    /**
     * Is Has Native Navi vr.
     */
    public boolean isHasNativeNaviVr() {
        // CACDF-90831 for whether the device supports native navi vr, we only judge
        // the value of "PROXI:NAVI_Presence"
        boolean isHasNativeVr = false;
        VehicleDataProvider vehicleDataProvider = VehicleDataProvider.getInstance(mContext);
        if (vehicleDataProvider != null) {
            // CACDF-76152 add check for the presence of VR,
            // if PROXI:NAVI_Presence is "1=Present", then the native VR is effective.
            isHasNativeVr = vehicleDataProvider.isNativeVrPresent();
            LogUtil.info(TAG, "isHasNativeNaviVr isHasNativeNaviPresent:" + isHasNativeVr);
        }
        return isHasNativeVr;
    }

    /**
     * Is special handle mdode(HDCC and DT).
     */
    public boolean isSpecialHandleMode() {
        boolean result = false;
        String vehicleMode = "";
        // get Vehicle Mode
        if (mVehicleDataProvider != null) {
            vehicleMode = mVehicleDataProvider.getVehicleMode();
            if ((vehicleMode != null) && (vehicleMode.equals(VehicleConst.DJ)
                || vehicleMode.equals(VehicleConst.D2)
                || vehicleMode.equals(VehicleConst.DD)
                || vehicleMode.equals(VehicleConst.DP)
                || vehicleMode.equals(VehicleConst.DF)
                || vehicleMode.equals(VehicleConst.DT))) {
                result = true;
            }
        }
        return result;
    }

    /**
     * Is DT25 HU mode.
     */
    public boolean isDt25() {
        boolean result = false;
        if (mVehicleDataProvider != null) {
            String vehicleMode = mVehicleDataProvider.getVehicleMode();
            if ((vehicleMode != null)
                && (vehicleMode.equals(VehicleConst.DT25))) {
                result = true;
            }
        }
        return result;
    }
}
