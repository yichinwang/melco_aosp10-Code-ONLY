// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.protocol;

import android.location.Location;
import android.util.Log;
import androidx.annotation.Nullable;
import com.google.android.projection.common.UsedByNative;
import com.google.android.projection.proto.Protos;
import com.google.android.projection.proto.Protos.AccelerometerData;
import com.google.android.projection.proto.Protos.EnvironmentData;
import com.google.android.projection.proto.Protos.EvConnectorType;
import com.google.android.projection.proto.Protos.FuelData;
import com.google.android.projection.proto.Protos.FuelType;
import com.google.android.projection.proto.Protos.Gear;
import com.google.android.projection.proto.Protos.GpsSatellite;
import com.google.android.projection.proto.Protos.GpsSatelliteData;
import com.google.android.projection.proto.Protos.GyroscopeData;
import com.google.android.projection.proto.Protos.HvacData;
import com.google.android.projection.proto.Protos.LocationData;
import com.google.android.projection.proto.Protos.SensorBatch;
import com.google.protobuf.ByteString;

/** {@link CarServiceProvider} providing access to sensor data. */
public class SensorSource implements CarServiceProvider {
  public static final String TAG = AndroidHeadUnitLogging.TAG_SENSOR;
  public static final int GEAR_NEUTRAL = Gear.GEAR_NEUTRAL_VALUE;
  public static final int GEAR_1 = Gear.GEAR_1_VALUE;
  public static final int GEAR_2 = Gear.GEAR_2_VALUE;
  public static final int GEAR_3 = Gear.GEAR_3_VALUE;
  public static final int GEAR_4 = Gear.GEAR_4_VALUE;
  public static final int GEAR_5 = Gear.GEAR_5_VALUE;
  public static final int GEAR_6 = Gear.GEAR_6_VALUE;
  public static final int GEAR_7 = Gear.GEAR_7_VALUE;
  public static final int GEAR_8 = Gear.GEAR_8_VALUE;
  public static final int GEAR_9 = Gear.GEAR_9_VALUE;
  public static final int GEAR_10 = Gear.GEAR_10_VALUE;
  public static final int GEAR_DRIVE = Gear.GEAR_DRIVE_VALUE;
  public static final int GEAR_PARK = Gear.GEAR_PARK_VALUE;
  public static final int GEAR_REVERSE = Gear.GEAR_REVERSE_VALUE;

  public static final int SENSOR_TYPE_LOCATION = Protos.SensorType.SENSOR_LOCATION_VALUE;
  public static final int SENSOR_TYPE_COMPASS = Protos.SensorType.SENSOR_COMPASS_VALUE;
  public static final int SENSOR_TYPE_SPEED = Protos.SensorType.SENSOR_SPEED_VALUE;
  public static final int SENSOR_TYPE_RPM = Protos.SensorType.SENSOR_RPM_VALUE;
  public static final int SENSOR_TYPE_ODOMETER = Protos.SensorType.SENSOR_ODOMETER_VALUE;
  public static final int SENSOR_TYPE_FUEL = Protos.SensorType.SENSOR_FUEL_VALUE;
  public static final int SENSOR_TYPE_PARKING_BRAKE = Protos.SensorType.SENSOR_PARKING_BRAKE_VALUE;
  public static final int SENSOR_TYPE_GEAR = Protos.SensorType.SENSOR_GEAR_VALUE;
  public static final int SENSOR_TYPE_OBDII_DIAGNOSTIC_CODE =
      Protos.SensorType.SENSOR_OBDII_DIAGNOSTIC_CODE_VALUE;
  public static final int SENSOR_TYPE_NIGHT_MODE = Protos.SensorType.SENSOR_NIGHT_MODE_VALUE;
  public static final int SENSOR_TYPE_ENVIRONMENT = Protos.SensorType.SENSOR_ENVIRONMENT_DATA_VALUE;
  public static final int SENSOR_TYPE_HVAC = Protos.SensorType.SENSOR_HVAC_DATA_VALUE;
  public static final int SENSOR_TYPE_DRIVING_STATUS =
      Protos.SensorType.SENSOR_DRIVING_STATUS_DATA_VALUE;
  public static final int SENSOR_TYPE_DEAD_RECKONING_DATA =
      Protos.SensorType.SENSOR_DEAD_RECKONING_DATA_VALUE;
  public static final int SENSOR_TYPE_PASSENGER_DATA =
      Protos.SensorType.SENSOR_PASSENGER_DATA_VALUE;
  public static final int SENSOR_TYPE_DOOR_DATA = Protos.SensorType.SENSOR_DOOR_DATA_VALUE;
  public static final int SENSOR_TYPE_LIGHT_DATA = Protos.SensorType.SENSOR_LIGHT_DATA_VALUE;
  public static final int SENSOR_TYPE_TIRE_PRESSURE_DATA =
      Protos.SensorType.SENSOR_TIRE_PRESSURE_DATA_VALUE;
  public static final int SENSOR_TYPE_ACCELEROMETER_DATA =
      Protos.SensorType.SENSOR_ACCELEROMETER_DATA_VALUE;
  public static final int SENSOR_TYPE_GYROSCOPE_DATA =
      Protos.SensorType.SENSOR_GYROSCOPE_DATA_VALUE;
  public static final int SENSOR_TYPE_GPS_SATELLITE_DATA =
      Protos.SensorType.SENSOR_GPS_SATELLITE_DATA_VALUE;

  public static final int LOCATION_CHARACTERIZATION_PRIOR_LOCATIONS =
      Protos.LocationCharacterization.PRIOR_LOCATIONS_VALUE;
  public static final int LOCATION_CHARACTERIZATION_GYROSCOPE_FUSION =
      Protos.LocationCharacterization.GYROSCOPE_FUSION_VALUE;
  public static final int LOCATION_CHARACTERIZATION_ACCELEROMETER_FUSION =
      Protos.LocationCharacterization.ACCELEROMETER_FUSION_VALUE;
  public static final int LOCATION_CHARACTERIZATION_COMPASS_FUSION =
      Protos.LocationCharacterization.COMPASS_FUSION_VALUE;
  public static final int LOCATION_CHARACTERIZATION_WHEEL_SPEED_FUSION =
      Protos.LocationCharacterization.WHEEL_SPEED_FUSION_VALUE;
  public static final int LOCATION_CHARACTERIZATION_STEERING_ANGLE_FUSION =
      Protos.LocationCharacterization.STEERING_ANGLE_FUSION_VALUE;
  public static final int LOCATION_CHARACTERIZATION_CAR_SPEED_FUSION =
      Protos.LocationCharacterization.CAR_SPEED_FUSION_VALUE;
  public static final int LOCATION_CHARACTERIZATION_DEAD_RECKONED =
      Protos.LocationCharacterization.DEAD_RECKONED_VALUE;
  public static final int LOCATION_CHARACTERIZATION_RAW_GPS_ONLY =
      Protos.LocationCharacterization.RAW_GPS_ONLY_VALUE;

  private static final int NOT_SET = Integer.MIN_VALUE;

  @UsedByNative private long mNativeSensorSource;

  // Testing specific
  @Nullable private LocationData mLocationOverride;
  private int mOverrideSpeedE3 = NOT_SET;
  private int mOverrideBearingE6 = NOT_SET;
  private int mOverridePitchE6 = NOT_SET;
  private int mOverrideRollE6 = NOT_SET;
  private int mOverrideRpmE3 = NOT_SET;
  private int mOverrideKmsE1 = NOT_SET;
  @Nullable private FuelData mOverrideFuelLevel;
  @Nullable private Boolean mOverrideParkingBrake; // Want nullable type for bools
  @Nullable private Gear mOverrideGear;
  @Nullable private ByteString mOverrideDiagnostics;
  @Nullable private Boolean mOverrideNightMode;
  @Nullable private EnvironmentData mOverrideEnvironmentData;
  @Nullable private HvacData mOverrideHvacData;
  private int mOverrideDrivingStatus = NOT_SET;
  @Nullable private AccelerometerData mOverrideAccelerometerData;
  @Nullable private GyroscopeData mOverrideGyroscopeData;
  @Nullable private GpsSatelliteData mOverrideGpsSatelliteData;
  private final int[] mSupportedSensors;
  private final int[] mDefaultSupportedSensors = {
    SENSOR_TYPE_LOCATION,
    SENSOR_TYPE_SPEED,
    SENSOR_TYPE_COMPASS,
    SENSOR_TYPE_RPM,
    SENSOR_TYPE_ODOMETER,
    SENSOR_TYPE_FUEL,
    SENSOR_TYPE_PARKING_BRAKE,
    SENSOR_TYPE_GEAR,
    // No ODB2 data for now.
    SENSOR_TYPE_NIGHT_MODE,
    SENSOR_TYPE_ENVIRONMENT,
    SENSOR_TYPE_HVAC,
    SENSOR_TYPE_DRIVING_STATUS,
    SENSOR_TYPE_ACCELEROMETER_DATA,
    SENSOR_TYPE_GYROSCOPE_DATA,
    SENSOR_TYPE_GPS_SATELLITE_DATA
  };
  private final int mLocationCharacterization;
  private final int[] mFuelTypes;
  private final int[] mEvConnectorTypes;

  public SensorSource(
      int[] supportedSensors,
      int locationCharacterization,
      FuelType[] fuelTypes,
      EvConnectorType[] connectorTypes) {
    if (supportedSensors == null) {
      mSupportedSensors = mDefaultSupportedSensors;
    } else {
      mSupportedSensors = supportedSensors;
    }
    mLocationCharacterization = locationCharacterization;
    mFuelTypes = new int[fuelTypes.length];
    for (int i = 0; i < fuelTypes.length; i++) {
      mFuelTypes[i] = fuelTypes[i].getNumber();
    }
    mEvConnectorTypes = new int[connectorTypes.length];
    for (int i = 0; i < connectorTypes.length; i++) {
      mEvConnectorTypes[i] = connectorTypes[i].getNumber();
    }
  }

  @Override
  public boolean create(int id, long nativeGalReceiver) {
    if (nativeInit(id, nativeGalReceiver, mLocationCharacterization, mFuelTypes, mEvConnectorTypes)
        == 0) {
      for (int sensor : mSupportedSensors) {
        nativeRegisterSensor(sensor);
      }
      return true;
    }
    return false;
  }

  @Override
  public void destroy() {
    nativeShutdown();
  }

  @Override
  public long getNativeInstance() {
    return mNativeSensorSource;
  }

  public void reportLocation(@Nullable Location location) {
    int latitude = 0;
    int longitude = 0;
    boolean hasAccuracy = true;
    int accuracy = 0;
    boolean hasAltitude = true;
    int altitude = 0;
    boolean hasSpeed = true;
    int speed = 0;
    boolean hasBearing = true;
    int bearing = 0;
    if (location != null && mLocationOverride == null) {
      latitude = (int) Math.round(location.getLatitude() * 1e7);
      longitude = (int) Math.round(location.getLongitude() * 1e7);
      hasAccuracy = location.hasAccuracy();
      accuracy = (int) Math.round(location.getAccuracy() * 1e3);
      hasAltitude = location.hasAltitude();
      altitude = (int) Math.round(location.getAltitude() * 1e2);
      hasSpeed = location.hasSpeed();
      speed = (int) Math.round(location.getSpeed() * 1e3);
      hasBearing = location.hasBearing();
      bearing = (int) Math.round(location.getBearing() * 1e6);
    } else if (mLocationOverride != null) {
      // Override for tests.
      if (mLocationOverride.hasLatitudeE7()) {
        latitude = mLocationOverride.getLatitudeE7();
      }
      if (mLocationOverride.hasLongitudeE7()) {
        longitude = mLocationOverride.getLongitudeE7();
      }
      hasAccuracy = mLocationOverride.hasAccuracyE3();
      if (mLocationOverride.hasAccuracyE3()) {
        accuracy = mLocationOverride.getAccuracyE3();
      }
      hasAltitude = mLocationOverride.hasAltitudeE2();
      if (mLocationOverride.hasAltitudeE2()) {
        altitude = mLocationOverride.getAltitudeE2();
      }
      hasBearing = mLocationOverride.hasBearingE6();
      if (mLocationOverride.hasBearingE6()) {
        bearing = mLocationOverride.getBearingE6();
      }
      hasSpeed = mLocationOverride.hasSpeedE3();
      if (mLocationOverride.hasSpeedE3()) {
        speed = mLocationOverride.getSpeedE3();
      }
    } else {
      Log.w(TAG, "Location and mGpsOverride are both null.");
      return;
    }

    nativeReportLocation(
        0,
        latitude,
        longitude,
        hasAccuracy,
        accuracy,
        hasAltitude,
        altitude,
        hasSpeed,
        speed,
        hasBearing,
        bearing);
  }

  public void reportCompassData(
      int bearing, boolean hasPitch, int pitch, boolean hasRoll, int roll) {
    bearing *= 1e6;
    pitch *= 1e6;
    roll *= 1e6;
    if (mOverrideBearingE6 != NOT_SET) {
      bearing = mOverrideBearingE6;
      hasPitch = mOverridePitchE6 != NOT_SET;
      pitch = mOverridePitchE6;
      hasRoll = mOverrideRollE6 != NOT_SET;
      roll = mOverrideRollE6;
    }

    nativeReportCompassData(bearing, hasPitch, pitch, hasRoll, roll);
  }

  public void reportSpeedData(
      float speed,
      boolean hasCruiseEngaged,
      boolean cruiseEngaged,
      boolean hasCruiseSetSpeed,
      int cruiseSetSpeed) {
    speed *= 1e3;
    if (mOverrideSpeedE3 != NOT_SET) {
      speed = mOverrideSpeedE3;
    }

    nativeReportSpeedData(
        (int) speed, hasCruiseEngaged, cruiseEngaged, hasCruiseSetSpeed, cruiseSetSpeed);
  }

  public void reportRpmData(double rpm) {
    rpm *= 1e3;
    if (mOverrideRpmE3 != NOT_SET) {
      rpm = mOverrideRpmE3;
    }

    nativeReportRpmData((int) rpm);
  }

  public void reportOdometerData(double kms, boolean hasTripKms, double tripKms) {
    double kmsE1 = kms * 1e1;
    tripKms *= 1e1;
    if (mOverrideKmsE1 != NOT_SET) {
      kmsE1 = mOverrideKmsE1;
    }

    nativeReportOdometerData((int) kmsE1, hasTripKms, (int) tripKms);
  }

  public void reportFuelData(
      boolean hasRemaining,
      int fuelRemainingPercent,
      boolean hasRange,
      int rangeKm,
      boolean hasLowLevelWarning,
      boolean lowLevelWarning) {
    if (mOverrideFuelLevel != null) {
      hasRemaining = mOverrideFuelLevel.hasFuelLevel();
      if (hasRemaining) {
        fuelRemainingPercent = mOverrideFuelLevel.getFuelLevel();
      }
      hasRange = mOverrideFuelLevel.hasRange();
      if (hasRange) {
        rangeKm = mOverrideFuelLevel.getRange();
      }
      hasLowLevelWarning = mOverrideFuelLevel.hasLowFuelWarning();
      if (hasLowLevelWarning) {
        lowLevelWarning = mOverrideFuelLevel.getLowFuelWarning();
      }
    }

    nativeReportFuelData(
        hasRemaining, fuelRemainingPercent, hasRange, rangeKm, hasLowLevelWarning, lowLevelWarning);
  }

  public void reportParkingBrakeData(boolean engaged) {
    if (mOverrideParkingBrake != null) {
      engaged = mOverrideParkingBrake;
    }

    nativeReportParkingBrakeData(engaged);
  }

  public void reportGearData(int gear) {
    if (mOverrideGear != null) {
      gear = mOverrideGear.getNumber();
    }

    nativeReportGearData(gear);
  }

  public void reportDiagnosticsData(byte[] data) {
    if (mOverrideDiagnostics != null) {
      data = mOverrideDiagnostics.toByteArray();
    }

    nativeReportDiagnosticsData(data);
  }

  public void reportNightModeData(boolean nightMode) {
    if (mOverrideNightMode != null) {
      nightMode = mOverrideNightMode;
    }
    nativeReportNightModeData(nightMode);
  }

  public void overrideNightModeData(Boolean nightMode) {
    mOverrideNightMode = nightMode;
    if (nightMode != null) {
      nativeReportNightModeData(nightMode);
    }
  }

  public void reportEnvironmentData(
      boolean hasTemperature,
      float temperature,
      boolean hasPressure,
      float pressure,
      boolean hasRain,
      int rain) {
    int temperatureInt = (int) Math.round(temperature * 1e3);
    int pressureInt = (int) Math.round(pressure * 1e3);

    if (mOverrideEnvironmentData != null) {
      hasTemperature = mOverrideEnvironmentData.hasTemperatureE3();
      if (hasTemperature) {
        temperatureInt = mOverrideEnvironmentData.getTemperatureE3();
      }
      hasPressure = mOverrideEnvironmentData.hasPressureE3();
      if (hasPressure) {
        pressureInt = mOverrideEnvironmentData.getPressureE3();
      }
      hasRain = mOverrideEnvironmentData.hasRain();
      if (hasRain) {
        pressureInt = mOverrideEnvironmentData.getRain();
      }
    }

    nativeReportEnvironmentData(
        hasTemperature, temperatureInt, hasPressure, pressureInt, hasRain, rain);
  }

  public void reportHvacData(
      boolean hasTargetTemperature,
      float targetTemperature,
      boolean hasCurrentTemperature,
      float currentTemperature) {
    int targetTemperatureInt = (int) Math.round(targetTemperature * 1e3);
    int currentTemperatureInt = (int) Math.round(currentTemperature * 1e3);

    if (mOverrideHvacData != null) {
      hasTargetTemperature = mOverrideHvacData.hasTargetTemperatureE3();
      if (hasTargetTemperature) {
        targetTemperatureInt = mOverrideHvacData.getTargetTemperatureE3();
      }
      hasCurrentTemperature = mOverrideHvacData.hasCurrentTemperatureE3();
      if (hasCurrentTemperature) {
        currentTemperatureInt = mOverrideHvacData.getCurrentTemperatureE3();
      }
    }

    nativeReportHvacData(
        hasTargetTemperature, targetTemperatureInt, hasCurrentTemperature, currentTemperatureInt);
  }

  public void reportDrivingStatusData(int drivingStatus) {
    if (mOverrideDrivingStatus != NOT_SET) {
      drivingStatus = mOverrideDrivingStatus;
    }

    nativeReportDrivingStatusData(drivingStatus);
  }

  public void reportAccelerometerData(
      boolean hasAccelerationX,
      float accelerationX,
      boolean hasAccelerationY,
      float accelerationY,
      boolean hasAccelerationZ,
      float accelerationZ) {
    accelerationX *= 1e3;
    accelerationY *= 1e3;
    accelerationZ *= 1e3;
    if (mOverrideAccelerometerData != null) {
      hasAccelerationX = mOverrideAccelerometerData.hasAccelerationXE3();
      if (hasAccelerationX) {
        accelerationX = mOverrideAccelerometerData.getAccelerationXE3();
      }
      hasAccelerationY = mOverrideAccelerometerData.hasAccelerationYE3();
      if (hasAccelerationY) {
        accelerationY = mOverrideAccelerometerData.getAccelerationYE3();
      }
      hasAccelerationZ = mOverrideAccelerometerData.hasAccelerationZE3();
      if (hasAccelerationZ) {
        accelerationZ = mOverrideAccelerometerData.getAccelerationZE3();
      }
    }

    nativeReportAccelerometerData(
        hasAccelerationX,
        (int) accelerationX,
        hasAccelerationY,
        (int) accelerationY,
        hasAccelerationZ,
        (int) accelerationZ);
  }

  public void reportGyroscopeData(
      boolean hasRotationSpeedX,
      float rotationSpeedX,
      boolean hasRotationSpeedY,
      float rotationSpeedY,
      boolean hasRotationSpeedZ,
      float rotationSpeedZ) {
    rotationSpeedX *= 1e3;
    rotationSpeedY *= 1e3;
    rotationSpeedZ *= 1e3;
    if (mOverrideGyroscopeData != null) {
      hasRotationSpeedX = mOverrideGyroscopeData.hasRotationSpeedXE3();
      if (hasRotationSpeedX) {
        rotationSpeedX = mOverrideGyroscopeData.getRotationSpeedXE3();
      }
      hasRotationSpeedY = mOverrideGyroscopeData.hasRotationSpeedYE3();
      if (hasRotationSpeedY) {
        rotationSpeedY = mOverrideGyroscopeData.getRotationSpeedYE3();
      }
      hasRotationSpeedZ = mOverrideGyroscopeData.hasRotationSpeedZE3();
      if (hasRotationSpeedZ) {
        rotationSpeedZ = mOverrideGyroscopeData.getRotationSpeedZE3();
      }
    }

    nativeReportGyroscopeData(
        hasRotationSpeedX,
        (int) rotationSpeedX,
        hasRotationSpeedY,
        (int) rotationSpeedY,
        hasRotationSpeedZ,
        (int) rotationSpeedZ);
  }

  @Nullable
  private static int[] convertFloatArray(@Nullable float[] array, float scale) {
    if (array == null) {
      return null;
    }
    int[] result = new int[array.length];
    for (int i = 0; i < array.length; ++i) {
      result[i] = (int) Math.round(array[i] * scale);
    }
    return result;
  }

  public void reportGpsSatelliteData(
      int numberInUse,
      boolean hasNumberInView,
      int numberInView,
      @Nullable int[] prns,
      @Nullable float[] snrs,
      @Nullable boolean[] usedInFix,
      @Nullable float[] azimuths,
      @Nullable float[] elevations) {
    int[] snrsE3 = null;
    int[] azimuthsE3 = null;
    int[] elevationsE3 = null;

    GpsSatelliteData localOverrideGpsSatelliteData = mOverrideGpsSatelliteData;
    if (localOverrideGpsSatelliteData != null) {
      numberInUse = localOverrideGpsSatelliteData.getNumberInUse();
      hasNumberInView = localOverrideGpsSatelliteData.hasNumberInView();
      prns = snrsE3 = azimuthsE3 = elevationsE3 = null;
      usedInFix = null;
      if (hasNumberInView) {
        numberInView = localOverrideGpsSatelliteData.getNumberInView();
        int satellitesCount = localOverrideGpsSatelliteData.getSatellitesCount();
        if (satellitesCount > 0) {
          prns = new int[satellitesCount];
          snrsE3 = new int[satellitesCount];
          usedInFix = new boolean[satellitesCount];
          if (localOverrideGpsSatelliteData.getSatellites(0).hasAzimuthE3()) {
            azimuthsE3 = new int[satellitesCount];
            elevationsE3 = new int[satellitesCount];
          }
          for (int i = 0; i < satellitesCount; ++i) {
            GpsSatellite satellite = localOverrideGpsSatelliteData.getSatellites(i);
            prns[i] = satellite.getPrn();
            snrsE3[i] = satellite.getSnrE3();
            usedInFix[i] = satellite.getUsedInFix();
            if (azimuthsE3 != null && elevationsE3 != null) {
              azimuthsE3[i] = satellite.getAzimuthE3();
              elevationsE3[i] = satellite.getElevationE3();
            }
          }
        }
      }
    } else {
      snrsE3 = convertFloatArray(snrs, 1e3f);
      azimuthsE3 = convertFloatArray(azimuths, 1e3f);
      elevationsE3 = convertFloatArray(elevations, 1e3f);
    }

    nativeReportGpsSatelliteData(
        numberInUse,
        hasNumberInView,
        numberInView,
        prns,
        snrsE3,
        usedInFix,
        azimuthsE3,
        elevationsE3);
  }

  public void reportDeadReckoningData(
      boolean hasSteeringAngle, double steeringAngle, float[] wheelSpeed) {
    steeringAngle *= 1e1;
    int[] wheelSpeedE3 = new int[wheelSpeed != null ? wheelSpeed.length : 0];
    for (int i = 0; i < wheelSpeedE3.length; i++) {
      wheelSpeedE3[i] = (int) Math.round(wheelSpeed[i] * 1e3);
    }
    nativeReportDeadReckoningData(hasSteeringAngle, (int) steeringAngle, wheelSpeedE3);
  }

  public void reportLightData(
      boolean hasHeadLightState,
      int headLightState,
      boolean hasTurnIndicatorState,
      int turnIndicatorState,
      boolean hasHazardLightsOn,
      boolean hazardLightsOn) {
    nativeReportLightData(
        hasHeadLightState,
        headLightState,
        hasTurnIndicatorState,
        turnIndicatorState,
        hasHazardLightsOn,
        hazardLightsOn);
  }

  public void reportPassengerData(boolean passengerPresent) {
    nativeReportPassengerData(passengerPresent);
  }

  public void reportDoorData(
      boolean hasHoodOpen,
      boolean hoodOpen,
      boolean hasTrunkOpen,
      boolean trunkOpen,
      boolean[] doorOpen) {
    nativeReportDoorData(hasHoodOpen, hoodOpen, hasTrunkOpen, trunkOpen, doorOpen);
  }

  public void reportTirePressureData(float[] tirePressure) {
    int[] tirePressureE2 = new int[tirePressure != null ? tirePressure.length : 0];
    for (int i = 0; i < tirePressureE2.length; i++) {
      tirePressureE2[i] = (int) Math.round(tirePressure[i] * 1e2);
    }
    nativeReportTirePressureData(tirePressureE2);
  }

  /**
   * Injects sensor values into the sink. Used with the GalVerficiationVendorExtension.
   *
   * @param sensors The SensorBatch object injected during the test.
   */
  public void injectForTest(SensorBatch sensors) {
    if (sensors.getLocationDataCount() == 0) {
      mLocationOverride = null;
    } else {
      mLocationOverride = sensors.getLocationData(0);
      reportLocation(null);
    }

    if (sensors.getSpeedDataCount() == 0 || !sensors.getSpeedData(0).hasSpeedE3()) {
      mOverrideSpeedE3 = NOT_SET;
    } else {
      mOverrideSpeedE3 = sensors.getSpeedData(0).getSpeedE3();
    }

    if (sensors.getCompassDataCount() == 0 || !sensors.getCompassData(0).hasBearingE6()) {
      mOverrideBearingE6 = NOT_SET;
      mOverridePitchE6 = NOT_SET;
      mOverrideRollE6 = NOT_SET;
    } else {
      mOverrideBearingE6 = sensors.getCompassData(0).getBearingE6();
      mOverridePitchE6 = NOT_SET;
      mOverrideRollE6 = NOT_SET;
      if (sensors.getCompassData(0).hasPitchE6()) {
        mOverridePitchE6 = sensors.getCompassData(0).getPitchE6();
      }
      if (sensors.getCompassData(0).hasRollE6()) {
        mOverrideRollE6 = sensors.getCompassData(0).getRollE6();
      }
    }

    if (sensors.getRpmDataCount() == 0 || !sensors.getRpmData(0).hasRpmE3()) {
      mOverrideRpmE3 = NOT_SET;
    } else {
      mOverrideRpmE3 = sensors.getRpmData(0).getRpmE3();
    }

    if (sensors.getOdometerDataCount() == 0 || !sensors.getOdometerData(0).hasKmsE1()) {
      mOverrideKmsE1 = NOT_SET;
    } else {
      mOverrideKmsE1 = sensors.getOdometerData(0).getKmsE1();
    }

    if (sensors.getFuelDataCount() == 0) {
      mOverrideFuelLevel = null;
    } else {
      mOverrideFuelLevel = sensors.getFuelData(0);
    }

    if (sensors.getParkingBrakeDataCount() == 0
        || !sensors.getParkingBrakeData(0).hasParkingBrake()) {
      mOverrideParkingBrake = null;
    } else {
      mOverrideParkingBrake = sensors.getParkingBrakeData(0).getParkingBrake();
    }

    if (sensors.getGearDataCount() == 0 || !sensors.getGearData(0).hasGear()) {
      mOverrideGear = null;
    } else {
      mOverrideGear = sensors.getGearData(0).getGear();
    }

    if (sensors.getDiagnosticsDataCount() == 0 || !sensors.getDiagnosticsData(0).hasDtc()) {
      mOverrideDiagnostics = null;
    } else {
      mOverrideDiagnostics = sensors.getDiagnosticsData(0).getDtc();
    }

    if (sensors.getNightModeDataCount() == 0 || !sensors.getNightModeData(0).hasNightMode()) {
      mOverrideNightMode = null;
    } else {
      mOverrideNightMode = sensors.getNightModeData(0).getNightMode();
    }

    if (sensors.getEnvironmentDataCount() == 0) {
      mOverrideEnvironmentData = null;
    } else {
      mOverrideEnvironmentData = sensors.getEnvironmentData(0);
    }

    if (sensors.getHvacDataCount() == 0) {
      mOverrideHvacData = null;
    } else {
      mOverrideHvacData = sensors.getHvacData(0);
    }

    if (sensors.getDrivingStatusDataCount() == 0 || !sensors.getDrivingStatusData(0).hasStatus()) {
      mOverrideDrivingStatus = NOT_SET;
    } else {
      mOverrideDrivingStatus = sensors.getDrivingStatusData(0).getStatus();
    }

    if (sensors.getAccelerometerDataCount() == 0) {
      mOverrideAccelerometerData = null;
    } else {
      mOverrideAccelerometerData = sensors.getAccelerometerData(0);
    }

    if (sensors.getGyroscopeDataCount() == 0) {
      mOverrideGyroscopeData = null;
    } else {
      mOverrideGyroscopeData = sensors.getGyroscopeData(0);
    }

    if (sensors.getGpsSatelliteDataCount() == 0) {
      mOverrideGpsSatelliteData = null;
    } else {
      mOverrideGpsSatelliteData = sensors.getGpsSatelliteData(0);
    }
  }

  public void reportSensorError(int sensorType, int errorCode) {
    nativeReportSensorError(sensorType, errorCode);
  }

  private native int nativeInit(
      int id,
      long nativeGalReceiver,
      int locationCharacterization,
      int[] fuelTypes,
      int[] evConnectorTypes)
      throws IllegalStateException;

  private native void nativeShutdown();

  private native void nativeRegisterSensor(int type);

  private native int nativeReportLocation(
      long timestamp,
      int latitude,
      int longitude,
      boolean hasAccuracy,
      int accuracy,
      boolean hasAltitude,
      int altitude,
      boolean hasSpeed,
      int speed,
      boolean hasBearing,
      int bearing);

  private native int nativeReportCompassData(
      int bearingE6, boolean hasPitch, int pitchE6, boolean hasRoll, int rollE6);

  private native int nativeReportSpeedData(
      int speedE3,
      boolean hasCruiseEngaged,
      boolean cruiseEngaged,
      boolean hasCruiseSetSpeed,
      int cruiseSpeedSet);

  private native int nativeReportRpmData(int rpmE3);

  private native int nativeReportOdometerData(int kmsE1, boolean hasTripKms, int tripKmsE1);

  private native int nativeReportFuelData(
      boolean hasRemaining,
      int fuelRemainingPercent,
      boolean hasRange,
      int rangeKm,
      boolean hasLowLevelWarning,
      boolean lowLevelWarning);

  private native int nativeReportParkingBrakeData(boolean engaged);

  private native int nativeReportGearData(int gear);

  private native int nativeReportDiagnosticsData(byte[] data);

  private native int nativeReportNightModeData(boolean nightMode);

  private native int nativeReportEnvironmentData(
      boolean hasTemperature,
      int temperature,
      boolean hasPressure,
      int pressure,
      boolean hasRain,
      int rain);

  private native int nativeReportHvacData(
      boolean hasTargetTemperature,
      int targetTemperature,
      boolean hasCurrentTemperature,
      int currentTemperature);

  private native int nativeReportDrivingStatusData(int drivingStatus);

  private native int nativeReportAccelerometerData(
      boolean hasAccelerationX,
      int accelerationXE3,
      boolean hasAccelerationY,
      int accelerationYE3,
      boolean hasAccelerationZ,
      int accelerationZE3);

  private native int nativeReportGyroscopeData(
      boolean hasRotationSpeedX,
      int rotationSpeedXE3,
      boolean hasRotationSpeedY,
      int rotationSpeedYE3,
      boolean hasRotationSpeedZ,
      int rotationSpeedZE3);

  private native int nativeReportGpsSatelliteData(
      int numberInUse,
      boolean hasNumberInView,
      int numberInView,
      @Nullable int[] prns,
      @Nullable int[] snrsE3,
      @Nullable boolean[] usedInFix,
      @Nullable int[] azimuthsE3,
      @Nullable int[] elevationsE3);

  private native int nativeReportDeadReckoningData(
      boolean hasSteeringAngle, int steeringAngle, int[] wheelSpeedE3);

  private native int nativeReportLightData(
      boolean hasHeadLightState,
      int headLightState,
      boolean hasTurnIndicatorState,
      int turnIndicatorState,
      boolean hasHazardLightsOn,
      boolean hazardLightsOn);

  private native int nativeReportPassengerData(boolean passengerPresent);

  private native int nativeReportDoorData(
      boolean hasHoodOpen,
      boolean hoodOpen,
      boolean hasTrunkOpen,
      boolean trunkOpen,
      boolean[] doorOpen);

  private native int nativeReportTirePressureData(int[] tirePressuresE2);

  private native int nativeReportSensorError(int sensorType, int errorCode);
}
