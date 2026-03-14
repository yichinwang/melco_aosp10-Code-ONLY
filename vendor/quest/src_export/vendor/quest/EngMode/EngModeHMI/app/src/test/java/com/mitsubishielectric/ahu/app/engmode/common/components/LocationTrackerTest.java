package com.mitsubishielectric.ahu.app.engmode.common.components;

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
import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.engmode.common.components.LocationTracker;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.domain.model.DeviceMirrorInterfaceManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListItem;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModePropertyPool;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;

import static android.content.Context.LOCATION_SERVICE;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for LocationTracker class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LocationTracker.class)
public class LocationTrackerTest {

    /**
     * Member variable to hold contaxt .
     */
    @Mock
    Context mContext;

    /**
     * instance of Location Manager
     */
    @Mock
    LocationManager mLocationManager;

    /**
     * Member variable to hold GnssStatus CallBack.
     */
    @Mock
    private GnssStatus.Callback mGnssStatusCallBack;

    /**
     * Instance of EngModePropertyPool.
     */
    @Mock
    private EngModePropertyPool mEngModePropertyPool;

    /**
     * Instance of EngModeProperty.
     */
    @Mock
    private EngModeProperty mChangedEngModeId;

    /**
     * Member variable to hold the value of Gps Enable.
     */
    private boolean mGpsEnable;

    /**
     * Member variable to hold the value of Location Enable.
     */
    private boolean mLocationEnable;

    /**
     * Member variable to hold the latitude value.
     */
    private double mLatitude;

    /**
     * Member variable to hold the logitude value.
     */
    private double mLongitude;

    /**
     * Member variable to hold the Bearing value .
     */
    private float mBearing;

    /**
     * Member variable to hold the value of Elevation Enable.
     */
    private double mElevation;

    /**
     * Member variable to hold the value of Speed Enable.
     */
    private float mSpeed;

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
      * variable to store object of LocationTracker
     */
    @InjectMocks
    LocationTracker mLocationTracker;

    /**
     * variable to store object of Location
     */
    @Mock
    Location mLocation;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);

    }

    /**
     * Method to test the get Location method
     */
    @Test
    public void test_getInstance() {
        Assert.assertNotNull(mLocationTracker.getInstance());
    }


    /**
     * Method to test the get Location method
     */
    @Test
    public void test_getLocation_true() {
        when(mContext.getSystemService(LOCATION_SERVICE)).thenReturn(mLocationManager);
        when(mLocationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)).thenReturn(true);
        mLocationTracker.getLocation(mContext);
    }

    /**
     * Method to test the get Location method
     */
    @Test
    public void test_getLocation_false() throws NoSuchFieldException, IllegalAccessException {

        Field field3 = mLocationTracker.getClass()
                .getDeclaredField("mLocationManager");
        field3.setAccessible(true);
        field3.set(mLocationTracker, mLocationManager);
        when(mLocationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)).thenReturn(false);
        when(mContext.getSystemService(LOCATION_SERVICE)).thenReturn(mLocationManager);

        mLocationTracker.getLocation(mContext);

    }

    /**
     * Method to test the get tracker method
     */
    @Test
    public void test_getTracker_invalid() throws Exception {
        Whitebox.setInternalState(mLocationTracker, "mLocationManager", mLocationManager);
        mLocationTracker.getTracker();
        verify(mLocationManager, times(0)).registerGnssStatusCallback(mGnssStatusCallBack);
        verify(mLocationManager, times(0)).getLastKnownLocation(LocationManager
                .GPS_PROVIDER);
    }

    /**
     * Method to test the get tracker method
     */
    @Test
    public void test_getTracker_valid_input() throws Exception {
        Whitebox.setInternalState(mLocationTracker, "mLocationManager", mLocationManager);
        Whitebox.setInternalState(mLocationTracker, "mGnssStatusCallBack", mGnssStatusCallBack);
        mLocationTracker.onLocationChanged(null);
        when(mContext.getSystemService(LOCATION_SERVICE)).thenReturn(mLocationManager);
        when(mLocationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)).thenReturn(true);
        mLocationTracker.getLocation(mContext);

        mLocationTracker.getTracker();
        verify(mLocationManager, atLeastOnce()).registerGnssStatusCallback(mGnssStatusCallBack);
        verify(mLocationManager, atLeastOnce()).getLastKnownLocation(LocationManager
                .GPS_PROVIDER);
    }

    /**
     * Method to test the get Latitude method
     */
    @Test
    public void test_getLatitude() {
        Assert.assertNotNull(mLocation);
        mLocationTracker.getLatitude();
        when(mLocation.getLatitude()).thenReturn(mLatitude);
    }

    /**
     * Method to test the get Elevation method
     */
    @Test
    public void test_getElevation() {
        Assert.assertNotNull(mLocation);
        mLocationTracker.getElevation();
        when(mLocation.getAltitude()).thenReturn(mElevation);
    }

    /**
     * Method to test the get Speed method
     */
    @Test
    public void test_getSpeed() {
        Assert.assertNotNull(mLocation);
        mLocationTracker.getSpeed();
        when(mLocation.getSpeed()).thenReturn(mSpeed);
    }

    /**
     * Method to test the get Longitude method
     */
    @Test
    public void test_getLongitude() {
        Assert.assertNotNull(mLocation);
        mLocationTracker.getLongitude();
        when(mLocation.getLongitude()).thenReturn(mLongitude);
    }

    /**
     * Method to test the get Location method
     */
    @Test
    public void test_getBearing() {
        Assert.assertNotNull(mLocation);
        mLocationTracker.getBearing();
        when(mLocation.getBearing()).thenReturn(mBearing);
    }

    /**
     * Method to test the get Location Enable method
     */
    @Test
    public void test_getLocationEnable() {
        Assert.assertNotNull(mLocation);
        mLocationTracker.getLocationEnable();
    }

    /**
     * Method to test the get Location changed method
     */
    @Test
    public void test_onLocationChanged() {
        mLocationTracker.onLocationChanged(mLocation);
    }

    /**
     * Method to test the onStatuschanged method
     */
    @Test
    public void test_onStatusChanged() {
        Bundle extras = new Bundle();
        mLocationTracker.onStatusChanged("provider",1,extras);
    }

    /**
     * Method to test the onProviderEnabled method
     */
    @Test
    public void test_onProviderEnabled() {
        mLocationTracker.onProviderEnabled("provider");
    }

    /**
     * Method to test the onProviderDisabled method
     */
    @Test
    public void test_onProviderDisabled() {
        mLocationTracker.onProviderDisabled("provider");
    }

    /**
     * Method to test the getNumberOfLockedSatalites method
     */
    @Test
    public void test_getNumberOfLockedSatalites() {
        String numberOfLockedSat = mLocationTracker.getNumberOfLockedSatalites();
        Assert.assertNotNull(numberOfLockedSat);
    }

    /**
     * Method to test the getSignalStrength method
     */
    @Test
    public void test_getSignalStrength() {
        String signalStrength = mLocationTracker.getSignalStrength();
        Assert.assertNotNull(signalStrength);
    }

    /**
     * Method to test the getSignalStrength method
     */
    @Test
    public void test_getLocationInfo() throws Exception {
        LocationTracker locationTracker = new LocationTracker();
        LocationTracker spy = PowerMockito.spy(locationTracker);
        Whitebox.invokeMethod(spy, "getLocationInfo");
        PowerMockito.verifyPrivate(spy, times(1)).invoke("getLocationInfo");
    }

    /**
     * Method to test removeLocationUpdate
     */
    @Test
    public void test_removeLocationUpdate() {
        Whitebox.setInternalState(mLocationTracker, "mLocationManager", mLocationManager);
        mLocationTracker.removeLocationUpdate();
    }

}