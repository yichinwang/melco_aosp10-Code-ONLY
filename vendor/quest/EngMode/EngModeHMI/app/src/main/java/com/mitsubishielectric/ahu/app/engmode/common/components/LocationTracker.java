/**
 * @file LocationTracker.java
 * @brief Location Tracker will gives the location details.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.common.components;

import static android.content.Context.LOCATION_SERVICE;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.GnssStatus;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import androidx.core.app.ActivityCompat;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListItem;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModePropertyPool;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.text.DecimalFormat;
import java.util.List;

/**
 * @brief LocationTracker contains functionality to communicate between Compass service and other
 *        applications.
 */
public class LocationTracker implements LocationListener {

    /**
     * Member variable to hold the static instance of LocationTracker.
     */
    private static final LocationTracker LOCATION_TRACKER =
            new LocationTracker();

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * instance of Location Manager
     */
    private LocationManager mLocationManager;

    /**
     * Member variable to hold contaxt .
     */
    private Context mContext;

    /**
     * Member variable to hold the value of Gps Enable.
     */
    private boolean mGpsEnable;

    /**
     * Member variable to hold the value of Network Enable.
     */
    private boolean mLocationEnable;

    /**
     * Member variable to hold the value of Network Enable.
     */
    private double mElevation;

    /**
     * Member variable to hold the value of Network Enable.
     */
    private double mSpeed;

    /**
     * Member variable to hold the instance of distance to updates in meters.
     */
    private float mDistance = 10;

    /**
     * Member variable to hold the instance minimum time between updates in milliseconds for one
     * minute.
     */
    private long mTime = (long) (1000 * 60);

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
     * Member variable to hold the degree value .
     */
    private double mBearing;

    /**
     * Member variable to hold the NumberOfLockedSattelites value .
     */
    private String mNumberOfLockedSattelites = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;

    /**
     * Member variable to hold the SignalStrength value .
     */
    private String mSignalStrength = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;

    /**
     * Instance of EngModePropertyPool.
     */
    private EngModePropertyPool mEngModePropertyPool;

    /**
     * Instance of EngModeProperty.
     */
    private EngModeProperty mChangedEngModeId;

    /**
     * Member variable to hold GnssStatus CallBack.
     */
    private GnssStatus.Callback mGnssStatusCallBack = new GnssStatus.Callback() {

        @Override
        public void onFirstFix(int ttffMillis) {
            super.onFirstFix(ttffMillis);
        }

        @Override
        public void onSatelliteStatusChanged(GnssStatus status) {
            super.onSatelliteStatusChanged(status);
            if (status != null) {
                mNumberOfLockedSattelites = String.valueOf(status.getSatelliteCount());
                int satelliteCount = status.getSatelliteCount();

                int usedSatellites = 0;
                double totalSnr = 0.0;
                for (int i = 0; i < satelliteCount; i++) {
                    if (status.usedInFix(i)) {
                        usedSatellites++;
                        totalSnr += status.getCn0DbHz(i); //this method obtains the signal from each satellite
                    }
                }
                // we calculate the average of the power of the GPS signal
                double avgSnr = (usedSatellites > 0) ?  (totalSnr / usedSatellites) : 0.0;
                DecimalFormat mDecimalFormat = new DecimalFormat("0.00");
                mSignalStrength = mDecimalFormat.format(avgSnr);

                updatePropertyValue(EngModeHmiConstants
                                .EngModeMainList.GPS_INFORMATION_NUMBER_OF_LOCKED_SATELLITES,
                        mNumberOfLockedSattelites);
                updatePropertyValue(EngModeHmiConstants
                                .EngModeMainList.GPS_ANTENNA_SIGNAL_STRENGTH,
                        mSignalStrength);
            }
        }

        /**
         * @brief Method to update Property Pool
         * @param kind : int propertyId
         * @param value : int value of Property
         */
        private void updatePropertyValue(int kind, String value) {
            List<EngModeListItem> detailList = mEngModePropertyPool
                    .getEngModeDetailList();
            for (int i = 0; i < detailList.size(); i++) {
                if (detailList.get(i).getPropertyId() == kind) {
                    detailList.get(i).setPropertyValue(value);
                    break;
                }
            }
            mEngModePropertyPool.setEngModeDetailList(detailList);
            mChangedEngModeId.setPropertyData(kind);
        }
    };


    /**
     * @brief Location tracker  default constructor
     */
    public LocationTracker() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        mEngModePropertyPool = EngModePropertyPool.getInstance();

        //Get all observable properties for EngMode front
        if (mEngModePropertyPool != null) {
            mChangedEngModeId = mEngModePropertyPool.getObservable(EngModeHmiConstants
                    .EngModePropertyId.ENG_MODE_CHANGED_ID);
        } else {
            mLogerInstance.info(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_PROPERTYPOOL_NOT_INITIALIZED);
        }
    }

    /**
     * @brief Checking location
     */
    public void getLocation(Context context) {
        entryLog();
        this.mContext = context;
        mLocationManager = (LocationManager) mContext.getSystemService(LOCATION_SERVICE);
        mGpsEnable = mLocationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);

        if (!mGpsEnable) {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_LOCATION_TRACKER_GET_LOCATION_LOCATION_NOT_ENABLE);
        } else {
            mLogerInstance.debug(EngModeLogIds
                    .ENG_MODE_LOCATION_TRACKER_GET_LOCATION_TURN_ON_LOCATION);
            getTracker();
        }
        exitLog();
    }

    /**
     * @brief Method to get static instance of LogDogServiceInterfaceManager.
     * @return LogDogServiceInterfaceManager : Instance of LogDogServiceInterfaceManager.
     */
    public static LocationTracker getInstance() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return LOCATION_TRACKER;
    }

    /**
     * @brief Checking Enable condition
     */
    public void getTracker() {
        if (mGpsEnable) {
            if (mLocation == null) {
                log("Network Location Enable" + mLocation);
                mLocationEnable = true;
                if (mLocationManager != null) {
                    if (ActivityCompat.checkSelfPermission(mContext, Manifest.permission
                            .ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                        removeLocationUpdate();
                        mLocationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, mTime,
                                mDistance, this, Looper.getMainLooper());
                        mLocationManager.registerGnssStatusCallback(mGnssStatusCallBack);
                        mLocation = mLocationManager.getLastKnownLocation(LocationManager
                                .GPS_PROVIDER);
                        getLocationInfo();

                    } else {
                        mLogerInstance.warn(EngModeLogIds
                                .ENG_MODE_LOCATION_TRACKER_GET_TRACKER_ACCESS_FINE_LOCATION_PERMISSION_NOT_GRANTED);
                    }
                } else {
                    String locationManager = "LocationManager is null" + mLocationManager;
                    mLogerInstance.warn(EngModeLogIds
                                    .ENG_MODE_LOCATION_TRACKER_GET_TRACKER_LOCATION_MANAGER_NULL,
                            locationManager);
                }
            } else {
                mLogerInstance.warn(EngModeLogIds
                        .ENG_MODE_LOCATION_TRACKER_GET_TRACKER_GPS_LOCATION_NOT_ENABLE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Location Info
     */
    private void getLocationInfo() {
        if (mLocation != null) {
            mLatitude = mLocation.getLatitude();
            mLongitude = mLocation.getLongitude();
            mBearing = mLocation.getBearing();
            mElevation = mLocation.getAltitude();
            mSpeed = mLocation.getSpeed();
        } else {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_LOCATION_TRACKER_GET_LOCATION_INFO_LOCATION_NULL);
        }
    }

    /**
     * @brief Contain Latitude Value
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
     * @brief Contain Elevation Value
     */
    public double getElevation() {
        entryLog();
        if (mLocation != null) {
            mElevation = mLocation.getAltitude();
        }
        exitLog();
        return mElevation;
    }

    /**
     * @brief Contain Elevation Value
     */
    public double getSpeed() {
        entryLog();
        if (mLocation != null) {
            mSpeed = mLocation.getSpeed();
        }
        exitLog();
        return mSpeed;
    }

    /**
     * @brief Contain Longitude Value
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
     * @brief Contain direction Value
     */
    public double getBearing() {
        entryLog();
        if (mLocation != null) {
            mBearing = mLocation.getBearing();
        }
        exitLog();
        return mBearing;
    }

    /**
     * @brief Contain Latitude Value
     */
    public boolean getLocationEnable() {
        entryLog();
        exitLog();
        return mLocationEnable;
    }


    /**
     * @brief Method to update Location Details.
     * @param location : Location
     */
    @Override
    public void onLocationChanged(Location location) {
        mLocation = location;
    }

    /**
     * @brief Method to update Status.
     * @param provider : string
     * @param status   : int
     * @param extras   : Bundle
     */
    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_LOCATION_TRACKER_ONSTATUS_CHANGED_CALLED);
    }

    /**
     * @brief Method to check status of provider.
     * @param provider : String
     */
    @Override
    public void onProviderEnabled(String provider) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_LOCATION_TRACKER_ONPROVIDER_ENABLED_CALLED);
    }

    /**
     * @brief Method to check status of provider.
     * @param provider : String
     */
    @Override
    public void onProviderDisabled(String provider) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_LOCATION_TRACKER_ONPROVIDER_DISABLED_CALLED);
    }

    /**
     * @brief Method to get NumberOfLockedSatalites.
     * @return mNumberOfLockedSattelites : String
     */
    public String getNumberOfLockedSatalites() {
        return mNumberOfLockedSattelites;
    }

    /**
     * @brief Method to get NumberOfLockedSatalites.
     * @return mNumberOfLockedSattelites : String
     */
    public String getSignalStrength() {
        return mSignalStrength;
    }


    /**
     * @brief Method to remove Location updates
     */
    public void removeLocationUpdate() {
        if (mLocationManager != null) {
            mLocationManager.removeUpdates(this);
        }
    }
}
