/**
 * @file       ClimateCallPropertyTest.java
 * @brief      ClimateCallPropertyTest class provides all functionality related to HvacService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.os.Handler;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Method;

/**
 * @brief Class to provide the unit test class for the ClimateCallProperty.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
public class ClimateCallPropertyTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Instance of the property class.
     */
    @InjectMocks
    ClimateCallProperty mClimateCallProperty;

    /**
     * Instance of the handler.
     */
    @Mock
    Handler mHandler;

    /**
     * @brief Initial setup.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @throws Exception
     * @brief Method to check the setInitialCall method is setting or not.
     */
    @Test
    public void test_setIsInitialCall() throws Exception {
        boolean isInitial = mClimateCallProperty.ismIsInitialCall();
        Assert.assertFalse(isInitial);
    }

    /**
     * @throws Exception
     * @breif Method to test the Is initial method after setting the initial flag and
     * after {@literal VehicleServiceConstants.CLIMATE_INITIAL_COLLECTION_TIME} time it has to
     * set to default, Means false.
     */
    @Test
    public void test_ismIsInitialCall() throws Exception {

        boolean isInitial = mClimateCallProperty.ismIsInitialCall();
        mHandler.postDelayed(() -> {
            boolean isInitial1 = mClimateCallProperty.ismIsInitialCall();
            Assert.assertFalse(isInitial1);
        }, VehicleServiceConstants.CLIMATE_INITIAL_COLLECTION_TIME);
    }

    /**
     * @brief Method to check the resetTimerDuringIgnition.
     */
    @Test
    public void test_resetTimerDuringIgnition() {
        mClimateCallProperty.resetTimerDuringIgnition();
    }

    /**
     * @brief Method to check the isPopupInitialCall.
     */
    @Test
    public void test_isPopupInitialCall() {
        mClimateCallProperty.isPopupInitialCall();
    }

    /**
     * @brief Method to check the showInScreen.
     */
    @Test
    public void test_showInScreen() {
        mClimateCallProperty.showInScreen();
    }

    /**
     * @brief Method to check the setSeatTabAvailable.
     */
    @Test
    public void test_setSeatTabAvailable() {
        mClimateCallProperty.setSeatTabAvailable(true);
    }

    /**
     * @brief Method to check the setRearTabAvailable.
     */
    @Test
    public void test_setRearTabAvailable() {
        mClimateCallProperty.setRearTabAvailable(true);
    }

    /**
     * @brief Method to check the setUserCurrentIndex.
     */
    @Test
    public void test_setUserCurrentIndex() {
        mClimateCallProperty.setUserCurrentIndex(2);
    }

    /**
     * @brief Method to check the resetSeatInitialCallStatus.
     */
    @Test
    public void test_resetSeatInitialCallStatus() {
        mClimateCallProperty.resetSeatInitialCallStatus();
    }
    /**
     * @brief Method to check the getInstance.
     */
    @Test
    public void test_getInstance() {
        mClimateCallProperty.getInstance();
    }
    /**
     * @brief Method to check the getUpdater.
     */
    @Test
    public void test_getUpdater() {
        mClimateCallProperty.getUpdater();
    }
    /**
     * @brief Method to check the  isSeatInitialCall.
     */
    @Test
    public void test_isSeatInitialCall() {
        mClimateCallProperty. isSeatInitialCall();
    }

    @Test
    public void test_updateInitialCall() throws Exception {
        Method method = mClimateCallProperty.getClass().getDeclaredMethod("updateInitialCall",boolean.class);
        method.setAccessible(true);
        method.invoke(mClimateCallProperty,true);

    }

}