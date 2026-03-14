package com.siriusxm.emma.platform.vehicleinfo;

import android.content.Context;
import android.location.Location;
import android.location.LocationManager;
import android.util.Log;

import java.util.List;

import static android.content.Context.LOCATION_SERVICE;

public class GPSLocation {

    public static final String TAG = GPSLocation.class.getSimpleName();

    private Context mContext;

    // The minimum distance to change Updates in meters
    private static final long MIN_DISTANCE_CHANGE_FOR_UPDATES = 10; // 10 meters

    // The minimum time between updates in milliseconds
    private static final long MIN_TIME_BW_UPDATES = 1000 * 60 * 1; // 1 minute

    private Location getLastKnownLocation() {
        LocationManager locationManager = (LocationManager) mContext.getSystemService(LOCATION_SERVICE);
        List<String> providers = locationManager.getProviders(true);
        Location bestLocation = null;
        for (String provider : providers) {
            Location lastKnownLocation;
            try {
                lastKnownLocation = locationManager.getLastKnownLocation(provider);
            } catch (SecurityException ex) {
                Log.e(TAG, "SecurityException for locationManager.getLastKnownLocation: " + ex.toString());
                continue;
            }
            if (lastKnownLocation == null) {
                continue;
            }
            if (bestLocation == null || lastKnownLocation.getAccuracy() < bestLocation.getAccuracy()) {
                bestLocation = lastKnownLocation;
            }
        }
        return bestLocation;
    }

    public Location getLocation() {

        Location location = null;

        try {
            LocationManager locationManager = (LocationManager) mContext.getSystemService(LOCATION_SERVICE);
            // getting GPS status
            boolean isGPSEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);

            // getting network status
            boolean isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

            if (isGPSEnabled || isNetworkEnabled) {
                location = getLastKnownLocation();
            }

        } catch (Exception e) {
            Log.d("GPSLocation", "getLocation() failed");
            e.printStackTrace();
        }

        return location;
    }

    public GPSLocation(Context context) {
        mContext = context;
    }
}
