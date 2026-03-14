/**
 * @file       LocationTracker.java
 * @brief      Location Tracker will gives the location details.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.compassservice.data.compass;

import static android.content.Context.LOCATION_SERVICE;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Criteria;
import android.location.GnssMeasurementsEvent;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.location.LocationProvider;
import android.os.Bundle;
import android.os.Looper;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceConstants;
import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief LocationTracker contains functionality to communicate between Compass service and other
 *        applications.
 */

public class LocationTracker implements LocationListener {

    /**
     * Instance of Compass Manager
     */
    protected CompassManager mCompassManager;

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
     * Member variable to hold the value of Network Enable.
     */
    protected boolean mLocationEnable;

    /**
     * Member variable to hold the instance of location.
     */
    private Location mLocation;

    /**
     * Member variable to hold the latitude value.
     */
    private double mLatitude;

    /**
     * Member variable to hold the logitude value.
     */
    private double mLongitude;

    /**
     * Member variable to hold the logitude value.
     */
    private double mSwitchPoint = CompassServiceConstants.G_CHEROKEE_INITIAL_DEGREE;

    /**
     * Member variable to hold the current date.
     */
    private long mCurrentDate;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Instance to check the status of send request for getting updated location
     */
    private boolean mIsRequestedForUpdate = false;

    /**
     * Variable to hold the reference of GnssMeasurementsEvent.
     */
    private GnssMeasurementsEvent.Callback mGnssMeasurementsEvent = new GnssMeasurementsEvent.Callback() {
        @Override
        public void onGnssMeasurementsReceived(GnssMeasurementsEvent eventArgs) {
            super.onGnssMeasurementsReceived(eventArgs);
            mLogUtility.debug(CompassServiceLogIds.COMPASS_SRV_GNSS_MEASUREMENT_EVENT_RECEIVED);
            getTracker();
        }
    };

    /**
     * @brief This Constructor is used for Initialization purpose.
     */
    public LocationTracker(Context context) {
        this.mContext = context;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.COMPASS_SRV_FUNCTION_ID);
        mCompassManager = CompassManager.getInstance();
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
     * @brief Checking Enable condition
     */
    public void getTracker() {
        entryLog();
        if (! mIsRequestedForUpdate) {
            getLocation();
            mLogUtility.info(CompassServiceLogIds.GPS_ENABLE_STATUS, mGpsEnable);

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

                    mLocationManager.requestLocationUpdates(100, 0, criteria,
                            this, Looper.getMainLooper());
                    mIsRequestedForUpdate = true;
                    mLocationEnable = true;
                    mLogUtility.debug(CompassServiceLogIds.COMPASS_SRV_LOCATION_TRACKER_GETTRACKER,
                            "Gps Location Enable status" + mIsRequestedForUpdate);
                } else {
                    mLogUtility.debug(CompassServiceLogIds.LOCATION_MANAGER_IS_NULL);
                }

            } else {
                mLogUtility.debug(CompassServiceLogIds.GPS_IS_DISABLE);
                if (mLocationManager != null) {
                    mLocation = mLocationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                    double degree = getExtra();
                    if (mCompassManager.getVehicleModelName() != null && mCompassManager.getVehicleModelName()
                            .equals(CompassServiceConstants.VehicleModel.CHEROKEE)) {
                        if (mSwitchPoint == CompassServiceConstants.G_CHEROKEE_INITIAL_DEGREE
                                || ((degree - mSwitchPoint) >= CompassServiceConstants.G_CHEROKEE_POSITIVE_DEVIATION)
                                || ((degree - mSwitchPoint) <= CompassServiceConstants
                                .G_CHEROKEE_NEGETIVE_DEVIATION)) {
                            notifyLocation();
                            mLogUtility.debug(CompassServiceLogIds.COMPASS_DEGREE_DEVIATION_IS_LESS,
                                    "switchPoint" + " - "
                                            + mSwitchPoint + " degree- " + degree);
                            mSwitchPoint = degree;
                        } else {
                            mLogUtility.debug(CompassServiceLogIds.COMPASS_DEGREE_DEVIATION_IS_LESS,
                                    "degree deviation is less than 2.5" + " - "
                                            + mSwitchPoint + " degree- " + degree);
                        }

                    } else {
                        notifyLocation();
                    }
                }
            }
        } else {
            mLogUtility.debug(CompassServiceLogIds.LOCATION_TRACKER_ALREADY_REQUESTED);
        }
        exitLog();
    }

    /**
     * @brief  This Method is used to give the Latitude Value
     * @return  Latitude value
     */
    public double getLatitude() {

        entryLog();
        if (mLocation != null) {
            mLatitude = mLocation.getLatitude();
        }
        exitLog();
        return mLatitude;
    }

    /**
     * @brief  This Method is used to give the Longitude Value
     * @return  Longitude value
     */
    public double getLongitude() {

        entryLog();
        if (mLocation != null) {
            mLongitude = mLocation.getLongitude();
        }
        exitLog();
        return mLongitude;
    }

    /**
     * @brief  This Method is used return current time provide by GPS
     * @return  Longitude value
     */
    public long getCurrentGpsTime() {

        entryLog();
        if (mLocation != null) {
            mCurrentDate = mLocation.getTime();
        }
        exitLog();
        return mCurrentDate;
    }


    /**
     * @brief  This Method is used to give the direction in degree
     * @return  Degree Value
     */
    public double getExtra() {
        entryLog();
        double mVehicleHeadingDegree;
        if (mLocation != null && mLocation.getExtras() != null) {
            //We got proper direction
            mVehicleHeadingDegree = mLocation.getExtras()
                    .getFloat("com.mitsubishielectric.location.vehicle:heading_degrees");
        } else if (mLocation != null && mLocation.getExtras() == null) {
            mVehicleHeadingDegree = CompassServiceConstants.SNA;
        } else {
            mLogUtility.debug(CompassServiceLogIds.COMPASS_SRV_LOCATION_TRACKER_GETEXTRA_DEGREE_INVALID);
            mVehicleHeadingDegree = CompassServiceConstants.NA;
        }
        exitLog();
        return mVehicleHeadingDegree;
    }

    /**
     * @brief  This Method is used to check the Enabling location
     * @return  boolean value
     */
    public boolean getLocationEnable() {
        entryLog();
        exitLog();
        return mLocationEnable;
    }

    /**
     * @brief This method will called when location has changed.
     */
    @Override
    public void onLocationChanged(Location location) {
        entryLog();
        mLocation = location;
        double degree = getExtra();
        String vehicleModelName = mCompassManager.getVehicleModelName();
        if (vehicleModelName != null
                && (vehicleModelName.equals(CompassServiceConstants.VehicleModel.CHEROKEE)
                || mCompassManager.isGen3Vehicle(vehicleModelName)
                || mCompassManager.isGen5Vehicle(vehicleModelName))) {
            if (mSwitchPoint == CompassServiceConstants.G_CHEROKEE_INITIAL_DEGREE
                    || ((degree - mSwitchPoint) >= CompassServiceConstants.G_CHEROKEE_POSITIVE_DEVIATION)
                    || ((degree - mSwitchPoint) <= CompassServiceConstants
                    .G_CHEROKEE_NEGETIVE_DEVIATION)) {
                notifyLocation();
                mLogUtility.debug(CompassServiceLogIds.COMPASS_DEGREE_DEVIATION_IS_LESS,
                        "switchPoint" + " - "
                                + mSwitchPoint + " degree- " + degree);
                mSwitchPoint = degree;
            } else {
                mLogUtility.debug(CompassServiceLogIds.COMPASS_DEGREE_DEVIATION_IS_LESS,
                        "degree deviation is less than 2.5" + " - "
                                + mSwitchPoint + " degree- " + degree);
            }

        } else {
            notifyLocation();
        }
        exitLog();
    }

    /**
     * @brief This method to notify Location details
     */
    private void notifyLocation() {
        entryLog();
        Message message = mCompassManager.obtainMessageFromHandler();
        Bundle bundle = new Bundle();
        bundle.putInt(CompassServiceConstants.DATE_ID, CompassServiceConstants.DATE);
        bundle.putInt(CompassServiceConstants.DIRECTION_ID, CompassServiceConstants.DIRECTION);
        message.setData(bundle);
        mCompassManager.sendMessageToHandler(message);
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
                mLogUtility.debug(CompassServiceLogIds
                                .COMPASS_SRV_LOCATION_TRACKER_ONSTATUSCHANGE_AVAILABLE,
                        "nStatusChanged Available");
                break;
            case LocationProvider.OUT_OF_SERVICE:
                mLogUtility.debug(CompassServiceLogIds
                                .COMPASS_SRV_LOCATION_TRACKER_ONSTATUSCHANGE_OUTOFSRV,
                        "onStatusChanged Out Of Service");
                break;
            case LocationProvider.TEMPORARILY_UNAVAILABLE:
                mLogUtility.debug(CompassServiceLogIds
                                .COMPASS_SRV_LOCATION_TRACKER_ONSTATUSCHANGE_TEMPUNAVAILABLE,
                        "onStatusChanged Temporarily Unavailable");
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
        if (provider.equals(LocationManager.GPS_PROVIDER)) {
            mGpsEnable = true;
        }
        exitLog();

    }

    /**
     * @brief This method will called when provider is Disabled.
     */
    @Override
    public void onProviderDisabled(String provider) {
        entryLog();
        if (provider.equals(LocationManager.GPS_PROVIDER)) {
            mGpsEnable = false;
        }
        exitLog();
    }

    /**
     * @brief  This Method is used to unregister location listener
     */
    public void unRegisterLocationListener() {
        entryLog();
        if (mLocationManager != null) {
            mLocationManager.removeUpdates(this);
            mLocationManager = null;
            mLocation = null;
        } else {
            mLogUtility.warn(CompassServiceLogIds
                            .COMPASS_SRV_SERVICE_REMOVELISTENER_NULL,
                    "LocationTracker unRegisterLocationListener() mLocationManager is null");
        }

        mIsRequestedForUpdate = false;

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

        if (mLocationManager != null) {
            mLocationManager.registerGnssMeasurementsCallback(mGnssMeasurementsEvent);
            mLogUtility.info(CompassServiceLogIds.LOCATION_TRACKER_GNSS_CALLBACK_REGISTERED,
                    "Successfully registered");
        } else {
            mLogUtility.info(CompassServiceLogIds.LOCATION_TRACKER_GNSS_CALLBACK_REGISTERED,
                    "Not Successfully registered");
        }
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

        if (mLocationManager != null) {
            mLocationManager.unregisterGnssMeasurementsCallback(mGnssMeasurementsEvent);
            mLogUtility.info(CompassServiceLogIds.LOCATION_TRACKER_GNSS_CALLBACK_UNREGISTERED,
                    "Successfully unregistered");
        } else {
            mLogUtility.info(CompassServiceLogIds.LOCATION_TRACKER_GNSS_CALLBACK_UNREGISTERED,
                    "Not Successfully unregistered");
        }
    }

}




