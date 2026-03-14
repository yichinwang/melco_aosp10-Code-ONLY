/**
 * @file       LocationTrackerTest.java
 * @brief      This file contains the Junit test cases for LocationTracker class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddare
 */

package com.mitsubishielectric.ahu.appservice.compassservice.data.compass;

import android.content.Context;
import android.location.Criteria;
import android.location.GnssMeasurementsEvent;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.location.LocationProvider;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceConstants;
import com.mitsubishielectric.ahu.appservice.compassservice.data.power.IVehiclePwrBinderReceiver;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

import static android.content.Context.LOCATION_SERVICE;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** 
 * @brief Class contains the JUnit test cases for LocationTracker class.
 * All the test cases for methods in the LocationTracker is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({CompassManager.class, VCString.class,
        LocationTracker.class, LogUtility.class,
        LocationManager.class, LocationListener.class,
        Handler.class})
public class LocationTrackerTest {

    protected CompassManager mCompassManager;

    /**
     * Variable to store mocked object of LocationManager.
     */
    @Mock
    protected LocationManager mLocationManager;

    /**
     * Variable to store mocked object of LocationManager.
     */
    @Mock
    private LocationListener mLocationListener;


    /**
     * Variable to store mocked object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to store mocked object of Location.
     */
    @Mock
    private Location mLocation;

    /**
     * Variable to store mocked object of Criteria.
     */
    private Criteria mCriteria;

    /**
     * Variable to store mocked object of mGpsEnable.
     */
    private boolean mGpsEnable;

    /**
     * Variable to store mocked object of LocationTracker.
     */
    protected LocationTracker locationTracker;


    @Mock
    private Handler mHandler;

    @Mock
    private LogUtility mLogUtility;

    /**
     * Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to test getLocation() method.
     */
    @Test
    public void test_constructor() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
        Assert.assertNotNull(locationTracker);
    }

    /**
     * Method to test getLocation() method.
     */
    @Test
    public void test_getLocation() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
        when(mContext.getSystemService(LOCATION_SERVICE)).thenReturn(mLocationManager);
        locationTracker.getLocation();
    }

    /**
     * Method to test getTracker() method.
     */
    @Test
    public void test_getTracker() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        locationTracker = new LocationTracker(mContext);
        try {
            Field field = locationTracker.getClass().getDeclaredField("mLocationManager");
            field.setAccessible(true);
            field.set(locationTracker, mLocationManager);
            Field gpsEnable = locationTracker.getClass().getDeclaredField("mGpsEnable");
            gpsEnable.setAccessible(true);
            gpsEnable.set(locationTracker, mGpsEnable);
            VCString mVehicleModel = PowerMockito.mock(VCString.class);
            mVehicleModel.value = CompassServiceConstants.VehicleModel.CHEROKEE;
            Field vehicleModel = mCompassManager.getClass().getDeclaredField("mVehicleModel");
            vehicleModel.setAccessible(true);
            vehicleModel.set(mCompassManager, mVehicleModel);
            Field log = mCompassManager.getClass().getDeclaredField("mLogUtility");
            log.setAccessible(true);
            log.set(mCompassManager, mLogUtility);
            Field handler = mCompassManager.getClass().getDeclaredField("mHandler");
            handler.setAccessible(true);
            handler.set(mCompassManager, mHandler);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Bundle bundle = PowerMockito.mock(Bundle.class);
        Message message = PowerMockito.mock(Message.class);
        PowerMockito.when(mHandler.obtainMessage()).thenReturn(message);
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(bundle);
        when(mContext.getSystemService(LOCATION_SERVICE)).thenReturn(mLocationManager);
        locationTracker.getTracker();
        verify(mLocationManager, times(0)).removeUpdates(mLocationListener);
    }


    /**
     * Method to test getLatitude() method.
     */
    @Test
    public void test_getLatitude() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
        Double result = locationTracker.getLatitude();
        Assert.assertEquals(Double.valueOf(0d), result);
    }

    /**
     * Method to test getLongitude() method.
     */
    @Test
    public void test_getLongitude() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
        Double result = locationTracker.getLongitude();
        Assert.assertEquals(Double.valueOf(0d), result);
    }

    /**
     * Method to test getCurrentGpsTime() method.
     */
    @Test
    public void test_getCurrentGpsTime() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
        try {
            Field field = locationTracker.getClass().getDeclaredField("mLocation");
            field.setAccessible(true);
            field.set(locationTracker, mLocation);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        long result = locationTracker.getCurrentGpsTime();
        Assert.assertEquals(0L, result);
        verify(mLocation, times(1)).getTime();
    }

    /**
     * Method to test getCurrentGpsTime() method.
     */
    @Test
    public void test_getCurrentGpsTime_null() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
                long result = locationTracker.getCurrentGpsTime();
        Assert.assertEquals(0L, result);
        verify(mLocation, times(0)).getTime();
    }
    

    /**
     * Method to test getExtra() method.
     */
    @Test
    public void test_getExtra_location() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
        try {
            Field field = locationTracker.getClass().getDeclaredField("mLocation");
            field.setAccessible(true);
            field.set(locationTracker, mLocation);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        long result = (long)locationTracker.getExtra();
        Assert.assertEquals((long)CompassServiceConstants.SNA, result);
    }

    /**
     * Method to test getExtra() method.
     */
    @Test
    public void test_getExtra() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
        long result = (long) locationTracker.getExtra();
        Assert.assertEquals((long)CompassServiceConstants.NA, result);
    }

    /**
     * Method to test getLocationEnable() method.
     */
    @Test
    public void test_getLocationEnable() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
        boolean result = locationTracker.getLocationEnable();
        Assert.assertEquals(false, result);
    }

    /**
     * Method to test onLocationChanged() method.
     */
    @Test
    public void test_onLocationChanged() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
        VCString mVehicleModel = PowerMockito.mock(VCString.class);
        mVehicleModel.value = CompassServiceConstants.VehicleModel.CHEROKEE;
        Field vehicleModel = mCompassManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModel.setAccessible(true);
        vehicleModel.set(mCompassManager, mVehicleModel);
        Field log = mCompassManager.getClass().getDeclaredField("mLogUtility");
        log.setAccessible(true);
        log.set(mCompassManager, mLogUtility);
        Field handler = mCompassManager.getClass().getDeclaredField("mHandler");
        handler.setAccessible(true);
        handler.set(mCompassManager, mHandler);

        Bundle bundle = PowerMockito.mock(Bundle.class);
        Message message = PowerMockito.mock(Message.class);
        PowerMockito.when(mHandler.obtainMessage()).thenReturn(message);
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(bundle);
        locationTracker.onLocationChanged(mLocation);
        Assert.assertNotNull(mCompassManager.obtainMessageFromHandler());
    }

    /**
     * Method to test onStatusChanged() method.
     */
    @Test
    public void test_onStatusChanged() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
        locationTracker.onStatusChanged("provider",
                LocationProvider.TEMPORARILY_UNAVAILABLE, null);
    }

    /**
     * Method to test onStatusChanged() method.
     */
    @Test
    public void test_onStatusChanged_Avaiable() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
        locationTracker.onStatusChanged("provider",
                LocationProvider.AVAILABLE, null);
    }

    /**
     * Method to test onStatusChanged() method.
     */
    @Test
    public void test_onStatusChanged_Default() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
        locationTracker.onStatusChanged("provider", 4, null);
    }

    /**
     * Method to test onStatusChanged() method.
     */
    @Test
    public void test_onStatusChanged_OutOfService() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
        locationTracker.onStatusChanged("provider",
                LocationProvider.OUT_OF_SERVICE, null);
    }

    /**
     * Method to test onProviderEnabled() method.
     */
    @Test
    public void test_onProviderEnabled() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
        String provider = "gps";
        locationTracker.onProviderEnabled(provider);
        Assert.assertEquals(LocationManager.GPS_PROVIDER, provider);

    }

    /**
     * Method to test onProviderDisabled() method.
     */
    @Test
    public void test_onProviderDisabled() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
        String provider = "gps";
        locationTracker.mGpsEnable = true;
        locationTracker.onProviderDisabled(provider);
        Assert.assertEquals(false, locationTracker.mGpsEnable);

    }

    /**
     * Method to test onProviderDisabled() method.
     */
    @Test
    public void test_onProviderDisabled_true() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
        String provider = "xbh";
        locationTracker.mGpsEnable = true;
        locationTracker.onProviderDisabled(provider);
        Assert.assertEquals(true, locationTracker.mGpsEnable);
    }

    /**
     * Method to test notifyLocation method
     */
    @Test
    public void test_notifyLocation() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = mock(CompassManager.class);
        locationTracker = new LocationTracker(mContext);
        try {
            Field compassManager = locationTracker.getClass().getDeclaredField("mCompassManager");
            compassManager.setAccessible(true);
            compassManager.set(locationTracker, mCompassManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Message msg = new Message();
        when(mCompassManager.obtainMessageFromHandler()).thenReturn(msg);
        Whitebox.invokeMethod(locationTracker,"notifyLocation");
        verify(mCompassManager, times(1)).sendMessageToHandler(msg);
    }

    /**
     * Method to verify unRegisterLocationListener method
     */
    @Test
    public void test_unRegisterLocationListener() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
        try {
            Field field = locationTracker.getClass().getDeclaredField("mLocationManager");
            field.setAccessible(true);
            field.set(locationTracker, mLocationManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        locationTracker.unRegisterLocationListener();
    }

    /**
     * Method to verify unRegisterLocationListener with null value of locationmanager getmethod
     */
    @Test
    public void test_unRegisterLocationListener_null() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        mCompassManager = CompassManager.getInstance();
        locationTracker = new LocationTracker(mContext);
        locationTracker.unRegisterLocationListener();
    }

    @Test
    public void test_onGnssMeasurementsReceived() throws Exception {
        GnssMeasurementsEvent mEventArgs = mock(GnssMeasurementsEvent.class);
        locationTracker = new LocationTracker(mContext);
        Field privateField = locationTracker.getClass().getDeclaredField("mGnssMeasurementsEvent");
        privateField.setAccessible(true);
        Object mGnssMeasurementsEventObject =  privateField.get(locationTracker);
        when(mContext.getSystemService(LOCATION_SERVICE)).thenReturn(mLocationManager);
        //Whitebox.setInternalState(locationTracker, "mLocationManager", mLocationManager);
        Whitebox.invokeMethod(mGnssMeasurementsEventObject,"onGnssMeasurementsReceived", mEventArgs);
    }

}