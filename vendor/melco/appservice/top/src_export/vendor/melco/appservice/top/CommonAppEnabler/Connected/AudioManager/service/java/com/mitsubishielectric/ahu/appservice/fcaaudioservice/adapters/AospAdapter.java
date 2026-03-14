/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters;

import android.annotation.NonNull;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Binder;
import android.os.Bundle;
import android.os.HandlerThread;
import android.os.Looper;

import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog.MLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.ICaeAdapter;

import java.lang.InterruptedException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import java.util.Date;
import java.util.TimeZone;

public final class AospAdapter implements ICaeAdapter<LocationManager> {

    /**
     * Represents the maximum acceptable age of a location fix (in ms)
     */
    private final long ALLOWED_LOCATION_AGE_MS = 120000;  // 2 minutes

    /**
     * Represents the maximum time for which a location request is being waited for (in ms)
     */
    private final long LOCATION_REQUEST_MAX_WAITING_TIME_MS = 2000;  // 2 seconds

    /**
     * Represents a criteria that is used for looking for the best location provider
     */
    private Criteria mGpsCriteria = null;

    /**
     * Represents an instance that handles system's service - LocationService
     */
    private LocationManager mLocationManager = null;

    /**
     * These concurrency primitives are used to wait for a location request to
     * be completed.
     * They ensure that only one location request is allowed to be pending at once
     * (by submitting a request only if there are no threads that are waiting
     * for a result).
     *
     * Also, they make read/write operations on the
     * {@link #mLastRequestedLocation} variable thread safe.
     */
    private final ReentrantLock mLocationRequestLock = new ReentrantLock();
    private final Condition mLocationRequestCompleted = mLocationRequestLock.newCondition();

    /**
     * Represents a location fix that has been obtained as a result of a location request.
     */
    private Location mLastRequestedLocation = null;

    /**
     * Represents a listener, callback of which will be invoked
     * when the requested location fix is notified by the system.
     */
    private final LocationListener mLocationListener = new LocationListener() {
        @Override
        public void onLocationChanged(Location location) {
            mLocationRequestLock.lock();

            try {
                mLastRequestedLocation = location;
                MLog.i(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_PROVIDED_LOCATION_FIX);

                mLocationRequestCompleted.signalAll();
            } finally {
                mLocationRequestLock.unlock();
            }
        }

        @Override
        public void onProviderEnabled(String provider) {
            // NOT USED
        }

        @Override
        public void onProviderDisabled(String provider) {
            // NOT USED
        }

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {
            // DEPRECATED in API level 29
        }
    };

    /**
     * Represents a HandlerThread that must be started and have an initialized Looper
     */
    private HandlerThread mHandlerThread = null;
    private final String mHandlerThreadName = "fcacarserviceconnected_audiomanager_gps_looper_thread";

    private final static AospAdapter INSTANCE = new AospAdapter();

    private AospAdapter() {}

    public static AospAdapter getInstance() {
        return INSTANCE;
    }

    @Override
    public boolean initializeConnection(@NonNull LocationManager locationManager) {
        if (isAdapterInitialized()) {
            terminateConnection();
        }

        mLocationManager = locationManager;

        // Attempt to request as precise location fix as possible
        // (criteria will be loosened automatically until the available provider is found)
        mGpsCriteria = new Criteria();
        mGpsCriteria.setAccuracy(Criteria.ACCURACY_FINE);

        // create and start a private thread that will contain an initialized Looper object
        mHandlerThread = new HandlerThread(mHandlerThreadName);
        mHandlerThread.setDaemon(true);
        mHandlerThread.start();

        return true;
    }

    @Override
    public boolean terminateConnection() {
        if (isAdapterInitialized()) {
            mLocationManager = null;
            mHandlerThread.quit();
        }

        return true;
    }

    @Override
    public boolean isAdapterInitialized() {
        return mLocationManager != null;
    }

    public long getCurrentUnixTime() {
        return new Date().getTime();
    }

    public String getCurrentTimezone() {
        return TimeZone.getDefault().getID();
    }

    /**
     * This method provides the current GPS location fix.
     *
     * The most up-to-date GPS fix is attempted to be determined. So, if the system's
     * cached data does not meet the requirements (must be collected not earlier
     * than {@link #ALLOWED_LOCATION_AGE_MS} prior to this request), a location request
     * is sent to the system in order to activate sensors and collect the up-to-date GPS fix.
     *
     * But if a location request fails and cached data contains some valid GPS fix,
     * then this cached data will be returned to a user despite the fact that it is
     * outdated.
     *
     * GPS fix cannot be determined and null will be returned in the following cases:
     * 1) If there are no active location providers;
     * 2) Cached data is unavailable and a request to acquire current GPS fix fails or returns null.
     *
     * @param currentTimestamp represents epoch time on the GPS request event
     * @return Location represents current GPS fix
     *         "null" is returned if a location fix was unable to be determined
     */
    public Location getCurrentLocation(long currentTimestamp) {
        Location res = null;

        if (!isAdapterInitialized()) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_AOSP_ADAPTER_IS_NOT_INITIALIZED);
            return res;
        }

        if (!mLocationManager.isLocationEnabled()) {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_LOCATION_MANAGER_IS_DISABLED);
            return res;
        }

        // Pass "true" as an "enabledOnly" parameter because if no providers are enabled,
        // then the current location cannot be determined.
        String bestGpsProvider = mLocationManager.getBestProvider(mGpsCriteria, true);

        if (bestGpsProvider != null) {
            res = getCurrentLocationFromProvider(bestGpsProvider, currentTimestamp);
        } else {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_NO_ACTIVE_LOCATION_PROVIDERS_AVAILABLE);
        }

        return res;
    }

    private Location getCurrentLocationFromProvider(String activeProvider, long currentTimestamp) {
        Location res = null;

        Location cachedLocation = mLocationManager.getLastKnownLocation(activeProvider);

        // if there is no cached GPS fix or it is outdated, attempt to request it
        if (!isGPSFixValidAndUpToDate(cachedLocation, currentTimestamp)) {

            // NOTE: There is a possibility that this mutex might be in the possession of the
            // mLocationListener's thread. It means that mLastRequestedLocation will be initialized
            // before the current thread takes control. So, the result of a previous location request
            // might be used right away instead of repeating a request if such logic existed.
            // But this omission is acceptable.
            mLocationRequestLock.lock();
            try {
                res = requestLocationFixAndWait();
            } catch (InterruptedException e) {
                MLog.w(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_LOCATION_REQUEST_IS_INTERRUPTED);
                try {
                    /**
                     * Will throw if the current thread is not currently executing
                     * an incoming AIDL transaction.
                     */
                    Binder.getCallingUidOrThrow();
                    // Re-interrupt a thread handled by the system.
                    Thread.currentThread().interrupt();
                } catch (IllegalStateException illStExc) {
                    /**
                     * We are in our own thread hosted by mAidlAudioCallbackEventsHandler of
                     * the FcaAudioService. Therefore it is no need to interrupt it.
                     */
                }
            }
            finally {
                mLocationRequestLock.unlock();
            }

        } else {
            MLog.d(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_LOCATION_FIX_IS_OBTAINED_FROM_SYSTEM_CACHE);
            res = cachedLocation;
        }

        // if a location request fails (res == null),
        // return "outdated" cached data (but it might be null as well)
        return (res == null) ? cachedLocation : res;
    }

    private Location requestLocationFixAndWait() throws InterruptedException {
        Location res = null;

        // make a request only if it has not been submitted by any of the threads
        // that are waiting on the mLocationRequestCompleted right now.
        if (!mLocationRequestLock.hasWaiters(mLocationRequestCompleted)) {
            // the private Looper must be used because users might invoke this code
            // with a thread that has a busy Looper.
            mLocationManager.requestSingleUpdate(mGpsCriteria, mLocationListener,
                    mHandlerThread.getLooper());
            MLog.d(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_LOCATION_REQUEST_SUBMITTED);
        }

        // wait until the location request is completed or the timeout is elapsed
        boolean isRequestCompleted = mLocationRequestCompleted.await(
                LOCATION_REQUEST_MAX_WAITING_TIME_MS,
                TimeUnit.MILLISECONDS);

        if (isRequestCompleted) {
            res = mLastRequestedLocation;

            if (res == null) {
                MLog.w(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_LOCATION_REQUEST_RETURNED_NULL);
            }
        } else {
            MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_LOCATION_REQUEST_TIMEOUT_ELAPSED);
        }

        return res;
    }

    private boolean isGPSFixValidAndUpToDate(Location location, long currentTimestamp) {
        boolean res = false;

        if (location != null) {
            long locationFixTime = location.getTime();
            long elapsedTime = currentTimestamp - locationFixTime;

            res = elapsedTime <= ALLOWED_LOCATION_AGE_MS;
        }

        return res;
    }
}
