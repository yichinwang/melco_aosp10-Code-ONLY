/**
 * @file       LocationTracker.java
 * @brief      Location Tracker will gives the location details.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data;

import static android.content.Context.LOCATION_SERVICE;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Criteria;
import android.location.GnssClock;
import android.location.GnssMeasurementsEvent;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.location.LocationProvider;
import android.os.Bundle;
import android.os.Looper;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.SystemSettingTimer;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * @brief LocationTracker contains functionality to get Location Updates.
 */

public class LocationTracker implements LocationListener {

    /**
     * Instance of SystemSettingManager
     */
    protected SystemSettingManager mSystemSettingMgr;

    /**
     * Instance of Location Manager
     */
    protected LocationManager mLocationManager;

    /**
     * Member variable to hold contaxt .
     */
    protected Context mContext;

    /**
     * Member variable to hold the value of Gps Enable.
     */
    protected boolean mGpsEnable;

    /**
     * Member variable to hold the instance of location.
     */
    private Location mLocation;

    /**
     * Member variable to hold the instance of latitiude.
     */
    private double mLatitude;

    /**
     * Member variable to hold the instance of longitude.
     */
    private double mLongitude;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to hold the reference of GnssClock.
     */
    private GnssClock mGnssClock = null;

    /**
     * Variable to hold the flage status to know Gps time is set.
     */
    private boolean mIsGpsTimeSet = false;

    /**
     * Variable to hold the flag status to know Gps is requested.
     */
    private boolean mIsGpsRequested = false;

    /**
     * Variable to hold the reference of GnssMeasurementsEvent.
     */
    private GnssMeasurementsEvent.Callback mGnssMeasurementsEvent = new GnssMeasurementsEvent.Callback() {
        @Override
        public void onGnssMeasurementsReceived(GnssMeasurementsEvent eventArgs) {
            super.onGnssMeasurementsReceived(eventArgs);
            log(SystemSettingServiceConstant.GPS_TIME_TAG, "onGnssMeasurementsReceived");
            mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TRACKER_GNSS_CLOCK_INTIALIZED);
            mGnssClock = eventArgs.getClock();
            requestForGpsTime();
        }
    };

    /**
     * Member variable to hold the instance of Location Update Timer.
     */
    private SystemSettingTimer mLocationUpdateTimer
            = new SystemSettingTimer(SystemSettingServiceConstant.LOCATION_UPDATE_TIME_TIMEOUT) {
                @Override
                public void onTimerStopped() {
                    getLocation();
                    mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TIMER_STOPPED);
                    if (mLocationManager != null) {
                        if (mContext.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                                != PackageManager.PERMISSION_GRANTED && mContext
                                .checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                                != PackageManager.PERMISSION_GRANTED) {

                            return;
                        }
                        mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TIMER_STOPPED_PERMISSION_AVAILABLE);
                        mLocation = mLocationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                        if (mLocation != null && isGpsDataValid() && (! mIsGpsTimeSet)) {
                            mLoggerInstance.info(SystemSettingServiceLogId.SYS_GPS_PERIODIC_NOTIFCATION);
                            mSystemSettingMgr.handleGpsTime();
                        } else {
                            mSystemSettingMgr.handleGpsState(false);
                            mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TIMER_STOPPED_LOCATION_NULL);
                        }
                    } else {
                        mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TIMER_STOPPED_LOCATION_MANAGER_NULL);
                        mSystemSettingMgr.handleGpsState(false);
                    }
                }
            };

    /**
     * @brief This Constructor is used for Initialization purpose.
     */
    public LocationTracker(Context context) {
        log(SystemSettingServiceConstant.GPS_TIME_TAG, "LocationTracker constructor");
        this.mContext = context;
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mSystemSettingMgr = SystemSettingManager.getInstance();
        getLocation();
    }

    /**
     * @brief Checking location
     */
    public void getLocation() {
        entryLog();
        mLocationManager = (LocationManager) mContext.getSystemService(LOCATION_SERVICE);
        mGpsEnable = mLocationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        exitLog();
    }

    /**
     * @brief Method to register Gnss callback.
     */
    public void registerGnssStatus() {
        if (mContext.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED && mContext
                .checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        unregisterGnssStatus();
        log(SystemSettingServiceConstant.GPS_TIME_TAG, "registerGnssStatus");
        mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TRACKER_GNSS_CALLBACK_REGISTERED);
        mLocationManager.registerGnssMeasurementsCallback(mGnssMeasurementsEvent);
    }

    /**
     * @brief Method to register Gnss callback.
     */
    public void unregisterGnssStatus() {
        if (mContext.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED && mContext
                .checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TRACKER_GNSS_CALLBACK_UNREGISTERED);
        log(SystemSettingServiceConstant.GPS_TIME_TAG, "unregisterGnssStatus");
        mLocationManager.unregisterGnssMeasurementsCallback(mGnssMeasurementsEvent);
        mGnssClock = null;
    }

    /**
     * @brief Method to request for Location update.
     */
    public void requestForGpsTime() {
        entryLog();
        if (! mIsGpsRequested) {
            getLocation();
            mGpsEnable = mLocationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
            mLoggerInstance.info(SystemSettingServiceLogId.REQUEST_FOR_GPS_TIME_VALUE, mGpsEnable);
            log(SystemSettingServiceConstant.GPS_TIME_TAG, "requestForGpsTime mGpsEnable "
                    + mGpsEnable);
            if (mContext.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED && mContext
                    .checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {

                return;
            }
            if (mGpsEnable) {
                if (mLocationManager != null) {

                    Criteria criteria = new Criteria();
                    criteria.setAccuracy(Criteria.ACCURACY_FINE);
                    criteria.setPowerRequirement(Criteria.NO_REQUIREMENT);
                    criteria.setAltitudeRequired(true);
                    criteria.setBearingRequired(true);
                    criteria.setCostAllowed(true);
                    criteria.setSpeedRequired(true);

                    log(SystemSettingServiceConstant.GPS_TIME_TAG, "request for GPS time");
                    mLoggerInstance.info(SystemSettingServiceLogId.REQUEST_FOR_GPS_TIME);
                    mLocationManager.requestLocationUpdates(100, 0, criteria,
                            this, Looper.getMainLooper());
                    mIsGpsRequested = true;
                } else {
                    mLoggerInstance.info(SystemSettingServiceLogId.REQUEST_FOR_GPS_TIME_LOCATION_MANAGER_NULL);
                }
            } else {
                mLoggerInstance.info(SystemSettingServiceLogId.REQUEST_FOR_GPS_TIME_LOCATION_GPS_DISABLE);
                if (mLocationManager != null) {
                    mLocation = mLocationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                    if (mLocation != null) {
                        if (isGpsDataValid() && (! mIsGpsTimeSet)) {
                            mSystemSettingMgr.handleGpsTime();
                            log(SystemSettingServiceConstant.GPS_TIME_TAG,
                                    "Gps Data is Valid & GPS Time not set already!");
                        }
                        mLoggerInstance.info(SystemSettingServiceLogId.SYS_GPS_REQUESTED);
                    } else {
                        mLoggerInstance.warn(SystemSettingServiceLogId.REQUEST_FOR_GPS_TIME_LAST_LOCATION_NULL);
                    }
                    log(SystemSettingServiceConstant.GPS_TIME_TAG, "request for GPS time not done");
                } else {
                    mLoggerInstance.warn(SystemSettingServiceLogId.REQUEST_FOR_GPS_TIME_LOCATION_MANAGER_NULL);
                }
            }
            mLocationUpdateTimer.start();
        } else {
            mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TRACKER_GPS_ALREADY_REQUESTED);
        }
        exitLog();
    }

    /**
     * @brief  This Method is used to return the latitude value received from gps.
     * @return  double : gps latitude.
     */
    public double getLatitude() {
        entryLog();
        getLocation();
        mGpsEnable = mLocationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        exitLog();
        return mLatitude;
    }

    /**
     * @brief  This Method is used to return the longitude value received from gps.
     * @return  boolean : gps status.
     */
    public double getLongitude() {
        entryLog();
        exitLog();
        return mLongitude;
    }

    /**
     * @brief Method to get GPS time from Location object.
     * @return String : gpstime.
     */
    public String getGpsTime() {
        String gpsTime = SystemSettingServiceConstant.BLANK_STRING;
        if (isGpsDataValid() && ((!mIsGpsTimeSet) || mSystemSettingMgr.getGnssTimeCorrectionStatus()
                == SystemSettingServiceConstant.GNSS_CORRECTION_COMPLETED)) {
            long time = (long) (mGnssClock.getTimeNanos() - (mGnssClock.getFullBiasNanos()
                    + mGnssClock.getBiasNanos()));
            time = time + TimeUnit.SECONDS.toNanos(SystemSettingServiceConstant.UNIX_EPOCH_OFFSET_JAN_6_1980_SECONDS);
            time = time - TimeUnit.SECONDS.toNanos(mGnssClock.getLeapSecond());
            time = TimeUnit.NANOSECONDS.toMillis(time);
            Date date = new Date(time);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            gpsTime = sdf.format(date);
        }
        mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TRACKER_GPS_TIME, gpsTime);
        return gpsTime;
    }

    /**
     * @brief This method will called when location has changed.
     */
    @Override
    public void onLocationChanged(Location location) {
        entryLog();
        mLocationUpdateTimer.stop();
        log(SystemSettingServiceConstant.GPS_TIME_TAG, "onLocationChanged received");
        this.mLocation = location;
        mLatitude = mLocation.getLatitude();
        mLongitude = mLocation.getLongitude();
        if (mSystemSettingMgr.checkGpsEnabled() && isGpsDataValid() && (! mIsGpsTimeSet)) {
            mSystemSettingMgr.handleGpsTime();
        }
        exitLog();
    }

    /**
     * @brief This method will called when status has changed.
     */
    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {
        entryLog();
        switch (status) {
            case LocationProvider.AVAILABLE:
                mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TRACKER_ONSTATUS_CHANGED_CALLED);

                break;
            case LocationProvider.OUT_OF_SERVICE:
                mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TRACKER_ONSTATUS_CHANGED_OUT_OF_SERVICE);

                break;
            case LocationProvider.TEMPORARILY_UNAVAILABLE:
                mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TRACKER_ONSTATUS_CHANGED_UNAVAILABLE);

                break;
            default:
                break;
        }
        exitLog();
    }

    /**
     * @brief This method will called when provider is Enabled.
     */
    @Override
    public void onProviderEnabled(String provider) {
        entryLog();
        log(SystemSettingServiceConstant.GPS_TIME_TAG, "onProviderEnabled " + provider);
        if (provider == LocationManager.GPS_PROVIDER) {
            mGpsEnable = true;
            mSystemSettingMgr.handleGpsState(true);
            mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TRACKER_GPS_PROVIDER_ENABELED);
        }
        log(SystemSettingServiceConstant.GPS_TIME_TAG, "onProviderEnabled mGpsEnable"
                + mGpsEnable);
        exitLog();

    }

    /**
     * @brief This method will called when provider is Disabled.
     */
    @Override
    public void onProviderDisabled(String provider) {
        entryLog();
        log(SystemSettingServiceConstant.GPS_TIME_TAG, "onProviderDisabled " + provider);
        if (provider == LocationManager.GPS_PROVIDER) {
            mGpsEnable = false;
            mSystemSettingMgr.handleGpsState(true);
            mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TRACKER_GPS_PROVIDER_DISABELED);
        }
        log(SystemSettingServiceConstant.GPS_TIME_TAG, "onProviderDisabled mGpsEnable"
                + mGpsEnable);
        exitLog();
    }

    /**
     * @brief Method to check if Gps data is valid.
     */
    private boolean isGpsDataValid() {
        boolean status = false;
        if (mGnssClock != null) {
            if (mGnssClock.hasBiasNanos() && mGnssClock.hasFullBiasNanos()) {
                status = true;
            } else {
                mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TRACKER_GNSS_CONDITION_NA);
            }
        } else {
            mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TRACKER_GNSS_LISTENER_NOT_CALLED);
            registerGnssStatus();
        }
        log(SystemSettingServiceConstant.GPS_TIME_TAG, "isGpsDataValid - " + status);
        mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TRACKER_GNSS_STATUS, status);
        return status;
    }

    /**
     * @brief Method to set the flag to know HU is set with GPS time
     * @param status : Gps time set status
     */
    public void setGpsTime(boolean status) {
        entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TRACKER_GPS_TIME_SET, status);
        mIsGpsTimeSet = status;
        exitLog();
    }

    /**
     * @brief Method to unsubscribe Location updates
     */
    public void unsubscribeLocationUpdates() {
        entryLog();
        mIsGpsRequested = false;
        mLocationManager.removeUpdates(this);
        mLoggerInstance.info(SystemSettingServiceLogId.LOCATION_TRACKER_GPS_UNSUBSCRIBED);
        exitLog();
    }
}

