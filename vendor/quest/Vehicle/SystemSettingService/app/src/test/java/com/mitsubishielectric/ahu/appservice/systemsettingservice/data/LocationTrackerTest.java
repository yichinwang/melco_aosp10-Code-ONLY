/**
 * @file       LocationTrackerTest.java
 * @brief      This file contains the Junit test cases for LocationTracker class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */
package com.mitsubishielectric.ahu.appservice.systemsettingservice.data;

import android.content.Context;
import android.location.GnssMeasurementsEvent;
import android.location.Location;
import android.location.LocationManager;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.audio.AudioControlManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.SystemSettingTimer;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.logging.Handler;

import static android.content.Context.LOCATION_SERVICE;
import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LocationManager.class,SystemSettingTimer.class,LocationTracker.class, Handler.class})
public class LocationTrackerTest {

    /**
     * Variable to store mocked object of Context.
     */
    @Mock
    Context mContext;

    /**
     * Variable to store mocked object of LocationManager.
     */
    @Mock
    LocationManager mLocationManager;

    /**
     * Variable to store mocked object of Location.
     */
    @Mock
    Location mLocation;

    /**
     * Variable to store mocked object of Location.
     */
    @Mock
    SystemSettingTimer mLocationUpdateTimer;


    /**
     * Variable to store mocked object of LocationTracker.
     */
    @Mock
    private LocationTracker mLocationTracker;

    @Mock
    GnssMeasurementsEvent.Callback mGnssMeasurementsEvent;

    /**
     * @brief Private Method used to initialize the data members in LocationTracker class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */

    private void setPrivateField(String fieldName,Object value) throws Exception{
        Field privateField = mLocationTracker.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mLocationTracker, value);

    }

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        when(mContext.getSystemService(LOCATION_SERVICE)).thenReturn(mLocationManager);
        when(mContext.getSystemService(LocationManager.GPS_PROVIDER)).thenReturn(mLocation);
        suppress(constructor(SystemSettingManager.class, new Class[0]));
        mLocationTracker = new LocationTracker(mContext);
    }

    /**
     * Method to test the gps time.
     */
    @Test
    public void testGetGpsTime() throws Exception {
        setPrivateField("mLocation",mLocation);
        mLocationTracker.getGpsTime();
    }

    /**
     * Method to test request for Gps time.
     */
    @Test
    public void test_RequestForGpsTime() {
        mLocationTracker.requestForGpsTime();
    }

    /**
     * Method to test the get location.
     */
    @Test
    public void test_GetLocation() { mLocationTracker.getLocation(); }

    /**
     * Method to test the on status change.
     */
    @Test
    public void test_OnStatusChanged() {
        mLocationTracker.onStatusChanged(LocationManager.GPS_PROVIDER, 0, null);
        mLocationTracker.onStatusChanged(LocationManager.GPS_PROVIDER, 1, null);
        mLocationTracker.onStatusChanged(LocationManager.GPS_PROVIDER, 2, null);
    }

    /**
     * Method to test the on getGpsEnable.
     */
    @Test
    public void test_getGpsEnable() {
       // mLocationTracker.getGpsEnable();
    }

    /**
     * Method to test the on getLatitude.
     */
    @Test
    public void test_getLatitude() {
        mLocationTracker.getLatitude();
    }

    /**
     * Method to test the on getLongitude.
     */
    @Test
    public void test_getLongitude() {
        mLocationTracker.getLongitude();
    }

    /**
     * Method to test the on onLocationChanged.
     */
    @Test
    public void test_onLocationChanged() {
        mLocationTracker.onLocationChanged(mLocation);
    }

    /**
     * Method to test the on onProviderEnabled.
     */
    @Test
    public void test_onProviderEnabled() {
        mLocationTracker.onProviderEnabled(null);
    }

    /**
     * Method to test the on onProviderDisabled.
     */
    @Test
    public void test_onProviderDisabled() {
        mLocationTracker.onProviderDisabled(null);
    }

}
